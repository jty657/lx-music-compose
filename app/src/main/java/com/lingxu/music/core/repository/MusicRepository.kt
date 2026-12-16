package com.lingxu.music.core.repository

import android.util.Log
import com.lingxu.music.LxApp
import com.lingxu.music.core.engine.BuiltinSdkBridge
import com.lingxu.music.core.engine.ScriptEngineManager
import com.lingxu.music.core.engine.toOldMusicInfo
import com.lingxu.music.core.model.CommentInfo
import com.lingxu.music.core.model.LyricInfo
import com.lingxu.music.core.model.MusicInfo
import com.lingxu.music.core.model.SourceConst
import com.lingxu.music.core.request.HttpClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

/**
 * 音乐统一仓库：对应原版 core/music 系列。
 * - 搜索/榜单/热搜/歌词/封面：内置 SDK（kw/kg/tx/wy/mg）
 * - 播放 URL：用户音源脚本（musicUrl）；未导入用户音源时内置源无法取址（与原版一致）
 * - 换源 fallback：取 URL 失败时在其它源搜索同名歌曲并尝试
 */
class MusicRepository(
    private val sdk: BuiltinSdkBridge,
    private val engineManager: ScriptEngineManager,
    private val settings: SettingsRepository,
) {
    companion object {
        private const val TAG = "MusicRepository"
        val JSON = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        /** 歌词有效性校验（原版 existTimeExp） */
        val LRC_TIME_RXP = Regex("\\[\\d{1,2}:.*\\d{1,4}\\]")

        /**
         * 版本 / 演绎标记词，对齐原版 `src/utils/musicSdk/versionChars.ts`（v1.9.0 / de0e69b）。
         * 换源匹配时要求候选与原曲的「版本词有无集合」一致，
         * 避免把「晴天」误配到「晴天 Live」「晴天 伴奏」等不同演绎版本。
         * 覆盖中 / 英 / 日 / 韩，按原版分组顺序原样收录。
         */
        private val VERSION_CHARS: List<String> = listOf(
            // 伴奏 / 无人声
            "instrumental", "inst", "karaoke", "backing track", "minus one", "minus vocal",
            "no vocal", "off vocal", "vocal removed", "伴奏", "伴唱", "卡拉ok", "纯音乐",
            "无人声", "去人声", "消音", "オフボーカル", "インスト", "반주", "노래방",
            // 现场
            "live", "concert", "tour", "festival", "stage", "session", "现场", "演唱会",
            "巡演", "音乐会", "ライブ", "공연", "라이브",
            // 翻唱
            "cover", "tribute", "rendition", "remake", "翻唱", "致敬", "改编", "カバー", "커버",
            // 混音
            "remix", "mix", "club", "dance", "extended", "house", "edm", "dj", "dub", "trap",
            "混音", "重混", "电音", "リミックス", "리믹스",
            // 原声 / 不插电
            "acoustic", "unplugged", "stripped", "原声", "不插电", "アコースティック", "어쿠스틱",
            // Demo
            "demo", "小样", "试听", "デモ", "데모",
            // 速度变化
            "slowed", "slowed reverb", "sped up", "speed up", "nightcore", "慢速", "加速",
            "变速", "ナイトコア",
            // 特殊乐器版
            "piano", "guitar", "orchestra", "symphony", "violin", "钢琴", "吉他", "管弦乐",
            "小提琴", "ピアノ", "ギター", "피아노", "기타",
        )

        /** 原版 filterStr 的等价归一化：去空白与常见标点后转小写，用于跨源歌名宽松比较 */
        private val NAME_FILTER_RXP = Regex("[\\s'.,，&\"、()（）`~\\-<>|/\\[\\]!！]")
        private fun normalizeName(value: String): String =
            NAME_FILTER_RXP.replace(value, "").lowercase()

        /**
         * 原版 isEqualsVersionMusicNameChar：对每个版本词，
         * 候选与原曲「是否包含」必须一致；不一致即视为不同演绎版本，不予换源。
         */
        private fun hasSameVersionChars(candidate: String, origin: String): Boolean {
            val a = candidate.lowercase()
            val b = origin.lowercase()
            return VERSION_CHARS.all { a.contains(it) == b.contains(it) }
        }
    }

    private val _qualityList = MutableStateFlow<Map<String, List<String>>>(
        engineManager.builtinQualityList,
    )
    val qualityList: StateFlow<Map<String, List<String>>> = _qualityList

    /** 源是否可用（原版 assertApiSupport） */
    fun assertApiSupport(source: String): Boolean {
        if (source == SourceConst.LOCAL) return true
        return _qualityList.value.containsKey(source)
    }

    /** 当前全局音源（原版 settingState.setting['common.apiSource']） */
    private var _currentApiSource: String = "kw"

    /** 当前激活的自定义音源 id（没有则为空字符串，与内置音源区分） */
    private fun currentUserApiId(): String {
        val userApi = engineManager.currentApiId()
        return userApi ?: if (SourceConst.isUserApi(_currentApiSource)) _currentApiSource else ""
    }

    /** 设置当前音源（内置或 user_api） */
    fun setApiSource(apiSource: String) {
        _currentApiSource = apiSource
        if (SourceConst.isUserApi(apiSource)) {
            // 用户音源：qualityList 由脚本 inited 事件驱动
            _qualityList.value = emptyMap()
        } else {
            _qualityList.value = engineManager.builtinQualityList
        }
        sdk.setApiSource(apiSource)
    }

    /** 用户音源初始化完成时更新 qualityList（对应 handleInit 过滤逻辑） */
    fun updateUserApiCapabilities(caps: Map<String, JsonObject>) {
        val qualitys = mutableMapOf<String, List<String>>()
        val validQualitys = setOf("128k", "320k", "flac", "flac24bit")
        caps.forEach { (source, cap) ->
            val type = cap["type"]?.jsonPrimitive?.content ?: return@forEach
            if (type != "music") return@forEach
            val qs = (cap["qualitys"] as? JsonArray)
                ?.mapNotNull { (it as? kotlinx.serialization.json.JsonPrimitive)?.content }
                ?.filter { it in validQualitys }
                ?: emptyList()
            qualitys[source] = qs
        }
        _qualityList.value = qualitys
    }

    // ================= 搜索 =================

    suspend fun search(text: String, page: Int, source: String, limit: Int = 30): List<MusicInfo> =
        sdk.search(text, page, source, limit).list

    /**
     * 搜索联想词（对齐原版 musicSdk[source].tipSearch.getList）。
     * "all" 时取当前默认音源（原版联想框也只对单一音源生效）；失败返回空列表静默降级。
     */
    suspend fun getSearchTips(text: String, source: String): List<String> {
        val src = if (source == "all") currentApiSourceForTips() else source
        if (src.startsWith("user_api")) return emptyList()
        return runCatching { sdk.getSearchTips(text, src) }.getOrDefault(emptyList())
    }

    private suspend fun currentApiSourceForTips(): String =
        runCatching { LxApp.app.settings.currentApiSource() }.getOrDefault("kw")
            .let { if (it.startsWith("user_api")) "kw" else it }

    // ================= 榜单 =================

    suspend fun getBoardsList(source: String) = sdk.getBoardsList(source)
    suspend fun getBoardList(source: String, bangId: String, page: Int) =
        sdk.getBoardList(source, bangId, page)

    // ================= 热搜 =================

    suspend fun getHotSearch(source: String) = sdk.getHotSearch(source)

    // ================= 歌单 =================

    /** 歌单排序选项（原版 songlistState.sortList） */
    fun getSongListSorts(source: String) = sdk.getSongListSorts(source)

    /** 歌单标签 */
    suspend fun getSongListTags(source: String) = sdk.getSongListTags(source)

    /** 歌单列表 */
    suspend fun getSongList(source: String, sortId: String, tagId: String, page: Int) =
        sdk.getSongList(source, sortId, tagId, page)

    /** 歌单详情（歌单内歌曲） */
    suspend fun getSongListDetail(source: String, id: String, page: Int) =
        sdk.getSongListDetail(source, id, page)

    /** 搜索歌单（单源） */
    suspend fun searchSongList(text: String, page: Int, source: String, limit: Int = 18) =
        sdk.searchSongList(text, page, source, limit)

    /** 搜索歌单（聚合，对齐原版 core/search/songlist.ts） */
    suspend fun searchSongListAll(text: String, page: Int) = sdk.searchSongListAll(text, page)

    // ================= 歌词 =================

    suspend fun getLyricInfo(musicInfo: MusicInfo, allowToggleSource: Boolean = true): LyricInfo {
        // 命中歌词缓存直接返回：切回上一首 / 换首再回来不再重复取词，
        // 也避免再次触发下面「五源换源」的多次网络请求。只缓存有效歌词，空结果不占用缓存。
        MetaCache.getLyric(musicInfo.source, musicInfo.id)?.let { return it }
        val primary = fetchLyricOnce(musicInfo)
        if (!allowToggleSource || isValidLyric(primary.lyric)) {
            if (isValidLyric(primary.lyric)) MetaCache.putLyric(musicInfo.source, musicInfo.id, primary)
            return primary
        }
        // 当前源没有带时间标签的有效歌词时换源重取（对应原版的换源取词）：
        // 在其它内置源搜同名同歌手，取到第一个有效歌词就返回
        for (source in SourceConst.ONLINE.filter { it != musicInfo.source }) {
            val candidate = runCatching {
                sdk.search(musicInfo.name, 1, source, 5).list
                    .firstOrNull { it.name == musicInfo.name && it.singer == musicInfo.singer }
            }.getOrNull() ?: continue
            val lyric = runCatching { fetchLyricOnce(candidate) }.getOrNull() ?: continue
            if (isValidLyric(lyric.lyric)) {
                // 换源取到的歌词按「原歌曲」的键缓存：下次播放同一首仍能直接命中
                MetaCache.putLyric(musicInfo.source, musicInfo.id, lyric)
                return lyric
            }
        }
        return primary
    }

    /** 从当前生效音源取一次歌词：用户音源优先，失败或未声明时回落内置 SDK */
    private suspend fun fetchLyricOnce(musicInfo: MusicInfo): LyricInfo {
        if (SourceConst.isUserApi(currentUserApiId())) {
            try {
                val oldInfo = musicInfo.toOldMusicInfo()
                val result = engineManager.getLyric(musicInfo.source, oldInfo)
                return LyricInfo(
                    lyric = result["lyric"]?.let { (it as? JsonPrimitive)?.content }
                        ?: throw IllegalStateException("invalid lyric"),
                    tlyric = result["tlyric"]?.let { (it as? JsonPrimitive)?.content },
                    rlyric = result["rlyric"]?.let { (it as? JsonPrimitive)?.content },
                    lxlyric = result["lxlyric"]?.let { (it as? JsonPrimitive)?.content },
                )
            } catch (e: Exception) {
                Log.e(TAG, "user api lyric failed: ${e.message}")
                // fallback 到内置 SDK
                return sdk.getLyric(musicInfo.source, musicInfo.toOldMusicInfo())
            }
        }
        return sdk.getLyric(musicInfo.source, musicInfo.toOldMusicInfo())
    }

    // ================= 封面 =================

    suspend fun getPicUrl(musicInfo: MusicInfo, allowToggleSource: Boolean = true): String {
        musicInfo.meta.picUrl?.let { return it }
        if (SourceConst.isUserApi(currentUserApiId())) {
            // 用户音源可以为 local 提供封面
            try {
                return engineManager.getPic(musicInfo.source, musicInfo.toOldMusicInfo())
            } catch (e: Exception) {
                Log.e(TAG, "user api pic failed: ${e.message}")
            }
        }
        return try {
            sdk.getPic(musicInfo.source, musicInfo.toOldMusicInfo())
        } catch (e: Exception) {
            Log.e(TAG, "sdk pic failed: ${e.message}")
            throw e
        }
    }

    // ================= 播放 URL =================

    suspend fun getMusicUrl(
        musicInfo: MusicInfo,
        quality: String? = null,
        allowToggleSource: Boolean = true,
        onToggleSource: () -> Unit = {},
    ): String {
        if (musicInfo.source == SourceConst.LOCAL) {
            // 本地歌曲：用户音源的 local 分支，type 为 null（原版 apis('local').getMusicUrl(info, null)）
            val oldInfo = musicInfo.toOldMusicInfo()
            return try {
                engineManager.getMusicUrl(SourceConst.LOCAL, oldInfo, null)
            } catch (e: Exception) {
                Log.e(TAG, "local music url failed: ${e.message}")
                throw e
            }
        }

        val preferQuality = quality ?: settings.currentQuality()
        // 原版 handleGetOnlineMusicUrl: quality ?? getPlayQuality(playQuality, musicInfo)
        val targetQuality = getPlayQuality(musicInfo, preferQuality)

        return try {
            getOnlineMusicUrl(musicInfo, targetQuality)
        } catch (e: Exception) {
            Log.e(TAG, "get music url failed: ${e.message}")
            if (!allowToggleSource) throw e
            onToggleSource()
            // 换源 fallback：在其他源搜索同名歌曲
            findAndGetOtherSourceUrl(musicInfo, targetQuality)
                ?: throw e
        }
    }

    private suspend fun getOnlineMusicUrl(musicInfo: MusicInfo, targetQuality: String): String {
        // 命中链接缓存（10 分钟有效）直接返回：反复播放/切回上一首不再重新取址。
        // 本地文件没有签名过期问题，走下面的 local 分支。
        if (musicInfo.source != SourceConst.LOCAL) {
            MetaCache.getUrl(musicInfo.source, musicInfo.id, targetQuality)?.let { return it }
        }
        val url = if (SourceConst.isUserApi(currentUserApiId())) {
            val oldInfo = musicInfo.toOldMusicInfo()
            engineManager.getMusicUrl(musicInfo.source, oldInfo, targetQuality)
        } else {
            // 内置源不提供取址：必须导入用户音源（与原版一致）
            sdk.getMusicUrl(musicInfo.source, musicInfo.toOldMusicInfo(), targetQuality)
        }
        if (musicInfo.source != SourceConst.LOCAL && url.isNotBlank()) {
            MetaCache.putUrl(musicInfo.source, musicInfo.id, targetQuality, url)
        }
        return url
    }

    /**
     * 手动换源候选（对应原版 MusicToggleModal「音乐来源详情」）：在其它内置源搜索同名同歌手
     * 歌曲，去重后返回供 UI 列出由用户挑选。只做搜索，不取链、不改播放状态；自动换源仍走
     * [findAndGetOtherSourceUrl]，两条链路共用同一套筛选条件避免判定漂移。
     */
    suspend fun findOtherSourceCandidates(musicInfo: MusicInfo): List<MusicInfo> {
        if (musicInfo.source == SourceConst.LOCAL) return emptyList()
        val searchText = "${musicInfo.name} ${musicInfo.singer}".trim()
        if (searchText.isEmpty()) return emptyList()
        val otherSources = listOf("kw", "kg", "tx", "wy", "mg").filter { it != musicInfo.source }
        return otherSources.flatMap { source ->
            runCatching { search(searchText, 1, source, 25) }.getOrElse { emptyList() }
        }.filter { candidate ->
            // 歌手必须一致（原版 isIncludesSinger 的严格侧），避免把同名歌手的其它歌当成换源目标。
            if (candidate.singer != musicInfo.singer) return@filter false
            // 曲名：①严格相等（原行为，保留命中路径不变）；
            // ②归一化后相等且版本词有无集合一致——对齐原版 v1.9.0 findMusic 的
            //   filterStr + isEqualsVersionMusicNameChar，提升跨源命中率同时防止
            //   把原曲误配到 Live / 伴奏 / 翻唱等不同演绎版本。
            candidate.name == musicInfo.name ||
                (normalizeName(candidate.name) == normalizeName(musicInfo.name) &&
                    hasSameVersionChars(candidate.name, musicInfo.name))
        }.distinctBy { "${it.source}:${it.id}" }.take(20)
    }

    /** 换源搜索并尝试取 URL（原版 findMusic + getOnlineOtherSourceMusicUrl 简化实现） */
    private suspend fun findAndGetOtherSourceUrl(musicInfo: MusicInfo, quality: String): String? {
        // 复用手动换源的候选筛选，自动换源仍只取前 10 个依次试链，原行为不变。
        for (candidate in findOtherSourceCandidates(musicInfo).take(10)) {
            runCatching {
                return getOnlineMusicUrl(candidate, quality)
            }.onFailure { Log.w(TAG, "other source url failed: ${it.message}") }
        }
        return null
    }

    /** 原版 getPlayQuality：偏好为高音质档位时逐级下降，否则固定 128k */
    private fun getPlayQuality(musicInfo: MusicInfo, preferQuality: String): String {
        val list = _qualityList.value[musicInfo.source] ?: emptyList()
        return sdk.getPlayQuality(preferQuality, musicInfo, list)
    }

    /** 歌词有效性校验（原版 existTimeExp 逻辑） */
    fun isValidLyric(lyric: String): Boolean = LRC_TIME_RXP.containsMatchIn(lyric)

    /** 通用文本 GET（设置页等用） */
    suspend fun fetchText(url: String): String = HttpClient.instance.fetchText(url)

    /**
     * 歌曲在平台的详情页地址（对应原版列表菜单「歌曲详情」→ `musicSdk[source].getMusicDetailPageUrl`）。
     *
     * 本地歌曲、聚合源、用户音源没有平台详情页，直接返回 null，由 UI 隐藏入口。
     * 整个调用包在 runCatching 里：这是**辅助功能**，不能因为某个源未实现而让
     * 长按菜单整体报错或崩溃。
     */
    suspend fun getMusicDetailPageUrl(musicInfo: MusicInfo): String? {
        if (musicInfo.source == SourceConst.LOCAL) return null
        if (!sdk.isReady()) return null
        return runCatching {
            sdk.getMusicDetailPageUrl(musicInfo.source, musicInfo.toOldMusicInfo())
        }.getOrNull()
    }

    // ================= 评论（对齐原版 screens/Comment）=================

    /**
     * 获取热门评论（对应原版 getHotComment）。
     *
     * 本地歌曲、聚合源没有评论接口，返回空结果由 UI 显示「暂无评论」。
     * 用户音源场景下走内置 SDK（comment 模块与 musicUrl 解耦，不依赖 user_api 注入）。
     */
    suspend fun getHotComment(musicInfo: MusicInfo, page: Int, limit: Int = 20): CommentInfo {
        if (musicInfo.source == SourceConst.LOCAL) return CommentInfo(source = musicInfo.source)
        if (!sdk.isReady()) return CommentInfo(source = musicInfo.source)
        return runCatching {
            sdk.getHotComment(musicInfo.source, musicInfo.toOldMusicInfo(), page, limit)
        }.getOrDefault(CommentInfo(source = musicInfo.source))
    }

    /**
     * 获取最新评论（对应原版 getNewComment）。
     */
    suspend fun getComment(musicInfo: MusicInfo, page: Int, limit: Int = 20): CommentInfo {
        if (musicInfo.source == SourceConst.LOCAL) return CommentInfo(source = musicInfo.source)
        if (!sdk.isReady()) return CommentInfo(source = musicInfo.source)
        return runCatching {
            sdk.getComment(musicInfo.source, musicInfo.toOldMusicInfo(), page, limit)
        }.getOrDefault(CommentInfo(source = musicInfo.source))
    }
}
