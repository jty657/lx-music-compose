package com.lingxu.music.core.engine

import android.content.Context
import android.util.Log
import com.lingxu.music.core.engine.QuickJSEngine.EngineState
import com.lingxu.music.core.model.ApiSourceInfo
import com.lingxu.music.core.system.AppLog
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * 音源引擎管理器。对应原版 core/userApi.ts + core/init/userApi/index.ts：
 * - 维护当前 QuickJS 引擎实例（切换音源时销毁重建）
 * - 维护 scriptRequestMap（脚本发起的外部 HTTP 请求）
 * - 维护 userApiRequestMap（App 发起的 musicUrl/lyric/pic 请求，20 秒超时）
 * - apiInitPromise 门控：取 URL/歌词/封面先等初始化完成
 */
class ScriptEngineManager(private val context: Context) {

    companion object {
        private const val TAG = "ScriptEngineManager"
        private const val REQUEST_TIMEOUT_MS = 20_000L
        private const val INIT_TIMEOUT_MS = 15_000L
    }

    // 会被 JS 线程与主线程同时读写（守卫比对、Failed 状态回传），加 @Volatile
    @Volatile
    private var engine: QuickJSEngine? = null

    /** 设置项 player.enableUserApiLog：是否把自定义音源的日志打到 logcat */
    @Volatile
    var scriptLogEnabled: Boolean = true
    private var currentApiId: String? = null

    /** 音源初始化状态（对齐原版 setUserApiStatus） */
    data class ApiStatus(
        val status: Boolean = false,
        val message: String = "",
    )

    private val _status = MutableStateFlow(ApiStatus(false, ""))
    val status: StateFlow<ApiStatus> = _status

    /**
     * 自定义脚本发现新版本时的一次性提示事件（对齐原版 core/init/userApi/index.ts 的
     * showUpdateAlert → confirmDialog / tipDialog）。此前脚本虽已解析出 showUpdateAlert
     * action（QuickJSEngine），但这里只 Log.i，导致音源页「更新提示」开关形同虚设：
     * 用户开了开关也永远看不到任何更新弹窗。这里把事件转发给 UI 弹窗，纯旁路展示，
     * 不触碰引擎初始化/取链/歌词/封面任何链路。
     *
     * 用 SharedFlow 而非 StateFlow：这是一次性事件、消费即弃，重组/切页不应重复弹出。
     * extraBufferCapacity + DROP_OLDEST 保证 UI 尚未订阅时也不阻塞脚本回调线程，
     * 且只保留最新一条，避免后台脚本刷屏堆积多个弹窗。
     */
    data class ScriptUpdateAlert(
        val name: String,
        val log: String,
        val updateUrl: String?,
    )

    private val _updateAlert = MutableSharedFlow<ScriptUpdateAlert>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val updateAlert: SharedFlow<ScriptUpdateAlert> = _updateAlert

    /** 当前脚本是否允许显示更新弹窗（对齐原版 nativeModules/userApi.ts 的 allowShowUpdateAlert 门控） */
    @Volatile
    private var currentAllowShowUpdateAlert: Boolean = true
    /** 当前脚本名，用于更新弹窗文案「自定义源「{name}」发现新版本」 */
    @Volatile
    private var currentApiName: String = ""

    private var _initDeferred: CompletableDeferred<Boolean> = CompletableDeferred()
    private val _initInfo = MutableStateFlow<JsonObject?>(null)

    /** 当前音源声明的源能力：source -> actions/qualitys（对齐 global.lx.qualityList + apis） */
    private val _capabilities = MutableStateFlow<Map<String, JsonObject>>(emptyMap())
    val capabilities: StateFlow<Map<String, JsonObject>> = _capabilities

    /** 挂起的 App 请求（musicUrl/lyric/pic） */
    private val pendingAppRequests = ConcurrentHashMap<String, CompletableDeferred<JsonObject?>>()

    private val preloadScript: String by lazy {
        context.assets.open("scripts/user-api-preload.js").use { input ->
            input.readBytes().toString(Charsets.UTF_8)
        }
    }

    /** 预加载的默认能力（内置 SDK 源的 qualityList 由 SDK 自身提供，用户音源由脚本声明） */
    val builtinQualityList: Map<String, List<String>> = mapOf(
        "kw" to listOf("128k", "320k", "flac", "flac24bit"),
        "kg" to listOf("128k", "320k", "flac", "flac24bit"),
        "tx" to listOf("128k", "320k", "flac", "flac24bit"),
        "wy" to listOf("128k", "320k", "flac", "flac24bit"),
        "mg" to listOf("128k", "320k", "flac", "flac24bit"),
    )

    /** 加载并初始化自定义音源脚本（对应 setUserApi） */
    fun loadScript(info: ApiSourceInfo, script: String) {
        destroyScript()
        currentApiId = info.id
        currentApiName = info.name
        currentAllowShowUpdateAlert = info.allowShowUpdateAlert
        val initDeferred = CompletableDeferred<Boolean>()
        _initDeferred = initDeferred
        _status.value = ApiStatus(false, "initing")
        _capabilities.value = emptyMap()

        // 旧引擎的迟到回调（init / action 都会 post 回主线程）可能在换源之后才到达；
        // 闭包若直接读写 Manager 字段，旧脚本的 Ready 会把新引擎的初始化结果提前置位，
        // 并用旧脚本的能力覆盖 _status/_capabilities。这里用引擎身份比对丢弃过期回调。
        val holder = arrayOfNulls<QuickJSEngine>(1)
        holder[0] = QuickJSEngine(
            scriptInfo = QuickJSEngine.ScriptInfo(
                id = info.id,
                name = info.name,
                description = info.description,
                version = info.version,
                author = info.author,
                homepage = info.homepage,
            ),
            scriptText = script,
            preloadScript = preloadScript,
            onAction = { action ->
                if (holder[0] === engine) {
                    when (action) {
                        is ScriptAction.Request -> {
                            // 脚本发起 HTTP 请求：直接由引擎内部执行
                            engine?.executeScriptRequest(action.requestKey, action.url, action.options)
                        }
                        is ScriptAction.CancelRequest -> {
                            // 实际取消在引擎侧（pendingRequests）；这里原先操作的 scriptRequests 从未被写入，是死代码
                            Unit
                        }
                        is ScriptAction.Response -> {
                            // 脚本对 App 请求的响应：完成挂起的 Deferred
                            handleScriptResponse(
                                action.requestKey,
                                action.status,
                                action.errorMessage,
                                action.result,
                            )
                        }
                        is ScriptAction.Log -> {
                            // 设置项「记录自定义源日志」：之前该开关没有任何消费方，永远不生效
                            if (scriptLogEnabled) Log.d(TAG, "[${action.level}] ${action.message}")
                            // 应用内运行日志（对齐原版 getLogs）：在原有 logcat 之外，把同一条
                            // 顺带留一份到有界内存缓冲，供设置页查看/清空，方便排查音源与搜索问题。
                            // 旁路且可失败：runCatching 保证日志设施异常绝不影响音源引擎。
                            runCatching { AppLog.append(action.level, action.message) }
                        }
                        is ScriptAction.ShowUpdateAlert -> {
                            Log.i(TAG, "script update alert: ${action.log}")
                            // 对齐原版 showUpdateAlert：受「更新提示」开关门控（原版在 native 层
                            // 用 loadScriptInfo.allowShowUpdateAlert 过滤）。用户关闭后脚本即便发来
                            // 更新事件也不弹窗；开启则转发给 UI，由 AppRoot 统一弹 GlassDialog。
                            // tryEmit 与 SharedFlow 的 DROP_OLDEST 保证不阻塞脚本回调线程。
                            if (currentAllowShowUpdateAlert) {
                                _updateAlert.tryEmit(
                                    ScriptUpdateAlert(currentApiName, action.log, action.updateUrl),
                                )
                            }
                        }
                        is ScriptAction.Init -> Unit
                    }
                }
            },
            onState = { state ->
                if (holder[0] === engine) {
                    when (state) {
                        is EngineState.Ready -> {
                            _status.value = ApiStatus(true, "")
                            _initInfo.value = state.initInfo
                            val caps = mutableMapOf<String, JsonObject>()
                            (state.initInfo?.get("sources") as? JsonObject)?.let { sources ->
                                sources.entries.forEach { (source, v) ->
                                    val obj = v as? JsonObject
                                    if (obj?.get("type")?.jsonPrimitive?.content == "music") {
                                        caps[source] = obj
                                    }
                                }
                            }
                            _capabilities.value = caps
                            if (!initDeferred.isCompleted) initDeferred.complete(true)
                        }
                        is EngineState.Failed -> {
                            _status.value = ApiStatus(false, state.errorMessage)
                            if (!initDeferred.isCompleted) initDeferred.complete(false)
                        }
                        is EngineState.Loading -> Unit
                        is EngineState.Destroyed -> Unit
                    }
                }
            },
        )
        engine = holder[0]
        holder[0]?.start()
    }

    /** 销毁脚本引擎（对应 destroyUserApi） */
    fun destroyScript() {
        engine?.destroy()
        engine = null
        currentApiId = null
        _capabilities.value = emptyMap()
        _status.value = ApiStatus(false, "")
        pendingAppRequests.values.forEach { it.completeExceptionally(Exception("api destroyed")) }
        pendingAppRequests.clear()
        // 唤醒正在 awaitInit 的调用方，避免它们挂满整个初始化超时
        _initDeferred.complete(false)
    }

    /** 等待当前音源初始化完成（对应 global.lx.apiInitPromise[0]） */
    suspend fun awaitInit(): Boolean {
        // 内置音源无需等待
        if (currentApiId == null) return true
        if (_status.value.status) return true
        // 脚本可能加载成功却从不 send(inited)；没有超时会让取链/歌词永久挂起
        return withTimeoutOrNull(INIT_TIMEOUT_MS) { _initDeferred.await() } ?: run {
            _status.value = ApiStatus(false, "音源初始化超时")
            false
        }
    }

    /** 源是否可用（对应 assertApiSupport） */
    fun isSourceSupported(source: String): Boolean {
        if (source == "local") return true
        if (currentApiId == null) return builtinQualityList.containsKey(source)
        return _capabilities.value.containsKey(source)
    }

    /** 获取源支持的音质列表 */
    fun getSourceQualitys(source: String): List<String> {
        if (currentApiId == null) return builtinQualityList[source] ?: emptyList()
        val cap = _capabilities.value[source] ?: return emptyList()
        return (cap.get("qualitys") as? kotlinx.serialization.json.JsonArray)
            ?.mapNotNull { (it as? kotlinx.serialization.json.JsonPrimitive)?.content } ?: emptyList()
    }

    /**
     * 请求音源脚本：musicUrl / lyric / pic
     * 返回 Promise 风格结果（对齐原版 handleUserApiResponse）
     */
    suspend fun requestScriptApi(
        source: String,
        action: String,
        info: JsonObject,
    ): JsonObject {
        // 初始化失败/超时就不要再发请求，否则还会白等一个 REQUEST_TIMEOUT_MS；
        // 直接抛错让上层快速失败并给出准确提示。
        if (!awaitInit()) throw IllegalStateException("音源未就绪")
        val eng = engine ?: throw IllegalStateException("script not loaded")
        val requestKey = "request__${UUID.randomUUID()}"
        val deferred = CompletableDeferred<JsonObject?>()
        pendingAppRequests[requestKey] = deferred

        eng.request(source, action, info, requestKey)

        return try {
            val result = kotlinx.coroutines.withTimeout(REQUEST_TIMEOUT_MS) {
                deferred.await()
            } ?: throw IllegalStateException("no result")
            result
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            throw IllegalStateException("request timeout")
        } finally {
            pendingAppRequests.remove(requestKey)
        }
    }

    /** 引擎回调：脚本对 App 请求的响应（musicUrl/lyric/pic 结果） */
    fun handleScriptResponse(requestKey: String, status: Boolean, errorMessage: String?, result: JsonObject?) {
        val deferred = pendingAppRequests.remove(requestKey) ?: return
        if (status) {
            deferred.complete(result)
        } else {
            deferred.completeExceptionally(IllegalStateException(errorMessage ?: "failed"))
        }
    }

    /** 便捷方法：获取歌曲播放 URL（返回 url 字符串）；type 为 null 时对应原版 local 分支 */
    suspend fun getMusicUrl(source: String, musicInfoJson: JsonObject, type: String?): String {
        val result = requestScriptApi(
            source,
            "musicUrl",
            buildJsonObject {
                put("type", type?.let { JsonPrimitive(it) } ?: kotlinx.serialization.json.JsonNull)
                put("musicInfo", musicInfoJson)
            },
        )
        val data = result.get("data") as? JsonObject ?: throw IllegalStateException("invalid response")
        return data.get("url")?.jsonPrimitive?.content ?: throw IllegalStateException("invalid url")
    }

    /** 便捷方法：获取歌词 */
    suspend fun getLyric(source: String, musicInfoJson: JsonObject): JsonObject {
        val result = requestScriptApi(
            source,
            "lyric",
            buildJsonObject {
                put("type", kotlinx.serialization.json.JsonNull)
                put("musicInfo", musicInfoJson)
            },
        )
        return (result.get("data") as? JsonObject) ?: throw IllegalStateException("invalid lyric response")
    }

    /** 便捷方法：获取封面 */
    suspend fun getPic(source: String, musicInfoJson: JsonObject): String {
        val result = requestScriptApi(
            source,
            "pic",
            buildJsonObject {
                put("type", kotlinx.serialization.json.JsonNull)
                put("musicInfo", musicInfoJson)
            },
        )
        val data = result.get("data")
        return data?.jsonPrimitive?.content ?: throw IllegalStateException("invalid pic response")
    }

    fun currentApiId(): String? = currentApiId
}
