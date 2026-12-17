package com.lingxu.music.ui.screens.source

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingxu.music.LxApp
import com.lingxu.music.core.model.ApiSourceInfo
import com.lingxu.music.core.model.SourceConst
import com.lingxu.music.core.repository.ApiSourceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class SourceViewModel : ViewModel() {

    private val repo: ApiSourceRepository = LxApp.app.apiSourceRepository

    val userApis: StateFlow<List<ApiSourceInfo>> = repo.list.let { flow ->
        MutableStateFlow(emptyList<ApiSourceInfo>()).also { state ->
            viewModelScope.launch {
                flow.collect { state.value = it }
            }
        }
    }

    var currentSource by mutableStateOf("kw")
        private set

    /**
     * 当前音源的初始化状态（直接暴露引擎 StateFlow，零新增协程/偏好键）。
     *
     * 原版 Source.tsx 的 useStatus + getApiStatus 会把「当前启用的自定义音源」
     * 名字后拼一个 [初始化成功/初始化中/初始化失败] 常驻标签；移植版此前状态只在
     * 页尾 statusMessage 瞬时闪现，切换完成后无从回看。这里把引擎状态暴露给 UI，
     * 仅展示，不触碰 switchSource/导入/删除任何逻辑。
     */
    val apiStatus = LxApp.app.engineManager.status

    var statusMessage by mutableStateOf<String?>(null)
        private set

    /** 状态提示是失败还是成功/进行中（此前一律按 error 色渲染，导入成功也显示成红字） */
    var statusIsError by mutableStateOf(false)
        private set

    /**
     * 网络导入是否进行中（对齐原版 ScriptImportOnline 下载期间禁用确认键）。
     * 防止连点「导入」重复下载/重复入库；UI 据此禁用按钮并改文案为「导入中…」。
     */
    var importing by mutableStateOf(false)
        private set

    /**
     * 结果提示自动消失的序号。对齐原版 toast：导入/导出/删除等一次性结果短暂显示后即消失，
     * 不再永久挂在页尾；seq 保证后一条提示不会被上一条的延时任务误清。
     * 过程态（「正在…」）传 persistent=true 保持常驻，直到被最终结果替换。
     */
    private var statusSeq = 0

    private fun setStatus(message: String?, isError: Boolean = false, persistent: Boolean = false) {
        val seq = ++statusSeq
        statusMessage = message
        statusIsError = isError
        if (message != null && !persistent) {
            viewModelScope.launch {
                delay(STATUS_AUTO_DISMISS_MS)
                if (seq == statusSeq) statusMessage = null
            }
        }
    }

    private companion object {
        /** 结果提示停留时长：对齐上游 toast（LONG ≈ 3.5s），取 3s 兼顾可读与不遮挡 */
        const val STATUS_AUTO_DISMISS_MS = 3000L

        /**
         * 音源数量达上限时的提示：对齐原版 zh-cn.json:490 user_api_max_tip 的两行文案。
         *
         * 此前移植版缩为单行「最多只能添加 20 个自定义音源」，且 3 处 throw 写死「20」
         * 与 ApiSourceRepository.MAX_COUNT 脱钩（若上限调整，文案会失真）。这里统一用
         * MAX_COUNT 插值：前置拦截（网络/文件导入）用完整两行文案——页尾 statusMessage
         * 为 maxLines=2 恰好容纳两行、在线导入弹窗错误回显无行数限制，能给出原版
         * 「先移除旧源腾位置」的后续指引；throw 的并发兜底校验保持单行（见下方说明）。
         */
        val MAX_COUNT_TIP: String =
            "最多只能同时存在 ${ApiSourceRepository.MAX_COUNT} 个源哦🤪\n" +
                "想要继续导入的话，请先移除一些旧的源腾出位置吧"
    }

    init {
        viewModelScope.launch {
            currentSource = LxApp.app.settings.currentApiSource()
        }
    }

    fun switchSource(apiId: String) {
        currentSource = apiId
        LxApp.app.setApiSource(apiId)
        setStatus(if (apiId.startsWith("user_api")) "正在初始化音源…" else null, persistent = true)
        if (apiId.startsWith("user_api")) {
            viewModelScope.launch {
                // 注意不能在这里直接 awaitInit()：setApiSource 只是往 Main 队列里派发，此时
                // engineManager 还是「上一个音源」的状态（内置源时 currentApiId==null → 直接返回 true）。
                // 改为等状态离开「initing」并给出最终结果。
                val result = LxApp.app.engineManager.status.first { s ->
                    when {
                        s.status -> true
                        s.message == "initing" -> false
                        else -> s.message.isNotEmpty()
                    }
                }
                // 对齐上游 user_api__init_failed_alert「自定义源「{name}」初始化失败：\n${errorMessage}」：
                // 失败提示带上音源名称，多个自定义源时能立刻识别是哪一路失败（原版带 name 的用意）。
                // name 从已在内存中的 userApis 取（零新增 IO/依赖）；拿不到时回退到原泛化文案，
                // 保证「删除后又收到迟到失败事件」等边界场景零突变、不显示空的「「」」。
                val failText = if (result.status) null else {
                    val name = userApis.value.firstOrNull { it.id == apiId }?.name
                    if (name.isNullOrBlank()) "音源初始化失败：${result.message}"
                    else "自定义源「$name」初始化失败：\n${result.message}"
                }
                setStatus(failText, isError = !result.status)
            }
        }
    }

    /**
     * 网络导入（对应原版 ScriptImportOnline.handleImport）。
     *
     * 对齐原版「失败保留 URL、可改后重试；仅成功才关窗」的行为：本函数通过 [onResult]
     * 把每次导入的最终结果回传给 UI（成功为 (true, null)，失败为 (false, 原因文案)），
     * 由 UI 决定关窗时机。默认空实现保证剪贴板导入等其它调用方行为完全不变。
     */
    fun importFromUrl(
        url: String,
        onResult: (Boolean, String?) -> Unit = { _, _ -> },
    ) {
        if (importing) return
        // 对齐原版 ScriptImportOnline 的 `getText(): text.trim()`：用户从聊天/网页复制
        // 链接时经常带上首尾空格或换行，此前直接 startsWith 判断会被误判为「无效的 URL」。
        // trim 只作用于本次请求，不改输入框状态，避免用户正在编辑时文字被突然改写。
        val targetUrl = url.trim()
        if (!targetUrl.startsWith("http://") && !targetUrl.startsWith("https://")) {
            setStatus("无效的 URL", isError = true)
            onResult(false, "无效的 URL")
            return
        }
        importing = true
        viewModelScope.launch {
            // 对齐原版 ImportBtn：达到上限立即拦截，不做无谓的网络下载
            if (repo.count() >= ApiSourceRepository.MAX_COUNT) {
                val message = MAX_COUNT_TIP
                setStatus(message, isError = true)
                importing = false
                onResult(false, message)
                return@launch
            }
            setStatus("正在下载脚本…", persistent = true)
            runCatching {
                withContext(Dispatchers.IO) {
                    val client = OkHttpClient()
                    val request = Request.Builder().url(targetUrl).build()
                    client.newCall(request).execute().use { resp ->
                        if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                        val body = resp.body?.string() ?: throw IllegalStateException("empty body")
                        if (body.length > ApiSourceRepository.MAX_SCRIPT_SIZE) {
                            throw IllegalStateException("脚本过大（超过 9MB）")
                        }
                        body
                    }
                }
            }.onSuccess { script ->
                runCatching {
                    if (repo.count() >= ApiSourceRepository.MAX_COUNT) {
                        throw IllegalStateException("最多只能添加 ${ApiSourceRepository.MAX_COUNT} 个自定义音源")
                    }
                    repo.importScript(script)
                }.onSuccess { info ->
                    setStatus("导入成功：${info.name}")
                    onResult(true, null)
                }.onFailure { e ->
                    val message = "导入失败：${e.message}"
                    setStatus(message, isError = true)
                    onResult(false, message)
                }
            }.onFailure { e ->
                val message = "下载失败：${e.message}"
                setStatus(message, isError = true)
                onResult(false, message)
            }
            importing = false
        }
    }

    /** 文件导入（对应原版 ScriptImportExport） */
    fun importFromFile(uri: Uri) {
        viewModelScope.launch {
            // 对齐原版 ImportBtn：达到上限立即拦截，不做无谓的文件读取
            if (repo.count() >= ApiSourceRepository.MAX_COUNT) {
                setStatus(MAX_COUNT_TIP, isError = true)
                return@launch
            }
            setStatus("正在读取文件…", persistent = true)
            runCatching {
                withContext(Dispatchers.IO) {
                    val resolver = LxApp.app.contentResolver
                    resolver.openInputStream(uri)?.use { input ->
                        val script = input.readBytes().toString(Charsets.UTF_8)
                        if (script.length > ApiSourceRepository.MAX_SCRIPT_SIZE) {
                            throw IllegalStateException("脚本过大（超过 9MB）")
                        }
                        script
                    } ?: throw IllegalStateException("读取文件失败")
                }
            }.onSuccess { script ->
                runCatching {
                    if (repo.count() >= ApiSourceRepository.MAX_COUNT) {
                        throw IllegalStateException("最多只能添加 ${ApiSourceRepository.MAX_COUNT} 个自定义音源")
                    }
                    repo.importScript(script)
                }.onSuccess { info ->
                    setStatus("导入成功：${info.name}")
                }.onFailure { e ->
                    setStatus("导入失败：${e.message}", isError = true)
                }
            }.onFailure { e ->
                setStatus("读取文件失败：${e.message}", isError = true)
            }
        }
    }

    /**
     * 剪贴板导入（对齐 LX Music 手机版「复制音源链接/脚本后一键导入」习惯）。
     * 剪贴板内容以 http(s) 开头时按网络 URL 处理，否则按脚本文本处理；
     * 落库统一走 [commitScript]，与文件/网络导入共享数量与大小校验。
     */
    fun importFromClipboard() {
        val text = runCatching {
            val cm = LxApp.app.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.primaryClip?.getItemAt(0)?.text?.toString()?.trim()
        }.getOrNull()
        if (text.isNullOrEmpty()) {
            setStatus("剪贴板中没有可导入的内容", isError = true)
            return
        }
        if (text.startsWith("http://") || text.startsWith("https://")) {
            importFromUrl(text)
        } else {
            commitScript(text)
        }
    }

    /** 脚本落库：大小/数量校验 + 导入，供剪贴板导入复用（与文件/网络导入同规则） */
    private fun commitScript(script: String) {
        if (script.length > ApiSourceRepository.MAX_SCRIPT_SIZE) {
            setStatus("脚本过大（超过 9MB）", isError = true)
            return
        }
        viewModelScope.launch {
            runCatching {
                if (repo.count() >= ApiSourceRepository.MAX_COUNT) {
                    throw IllegalStateException("最多只能添加 ${ApiSourceRepository.MAX_COUNT} 个自定义音源")
                }
                repo.importScript(script)
            }.onSuccess { info ->
                setStatus("导入成功：${info.name}")
            }.onFailure { e ->
                setStatus("导入失败：${e.message}", isError = true)
            }
        }
    }

    /** 切换单个音源的「更新提示」开关（原版 List.tsx 的 update alert 开关） */
    fun setAllowShowUpdateAlert(id: String, enable: Boolean) {
        viewModelScope.launch {
            repo.setAllowShowUpdateAlert(id, enable)
        }
    }

    /**
     * 导出自定义音源脚本（对齐原版 ScriptImportExport 的导出能力）。
     *
     * [uri] 由调用方通过 SAF CreateDocument 取得，这里只负责把已落库的脚本文本写出去：
     * 复用仓库既有的 [ApiSourceRepository.getScript]，不新增数据源、不改动数据结构；
     * 全部 IO 走 Dispatchers.IO，结果只更新状态提示，不触碰播放/列表状态。
     */
    fun exportScript(id: String, uri: Uri) {
        viewModelScope.launch {
            setStatus("正在导出音源…", persistent = true)
            runCatching {
                withContext(Dispatchers.IO) {
                    val script = repo.getScript(id)
                        ?: throw IllegalStateException("脚本文本不存在")
                    val out = LxApp.app.contentResolver.openOutputStream(uri)
                        ?: throw IllegalStateException("无法写入目标文件")
                    out.use { it.write(script.toByteArray(Charsets.UTF_8)) }
                }
            }.onSuccess {
                setStatus("导出成功")
            }.onFailure { e ->
                setStatus("导出失败：${e.message}", isError = true)
            }
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            val wasCurrent = currentSource == id
            // 对齐原版 UserApiEditModal/List.tsx 的 handleRemove「删当前音源后选一个可用的」：
            // 原版在内置源不可用时回退到首个剩余用户音源；移植版内置源常驻可用，此前无论用户
            // 之前用的是 kg/wy 还是自定义源，一律跳回 kw，会打断自定义音源的连续使用。
            // 这里优先留在用户音源域（首个剩余自定义音源），没有其它自定义音源时再回退内置首项。
            // 注意 repo.remove 之前计算回退目标，避免读到「已删除但仍在列表里」的旧状态。
            val fallback = if (wasCurrent) {
                repo.getAll().firstOrNull { it.id != id }?.id
                    ?: SourceConst.ONLINE.firstOrNull()
                    ?: SourceConst.KW
            } else {
                null
            }
            repo.remove(listOf(id))
            if (wasCurrent && fallback != null) {
                switchSource(fallback)
            }
            setStatus("已删除")
        }
    }
}
