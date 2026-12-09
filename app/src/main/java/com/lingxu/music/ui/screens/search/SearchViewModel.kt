package com.lingxu.music.ui.screens.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingxu.music.LxApp
import com.lingxu.music.core.model.MusicInfo
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** 搜索类型：音乐 / 歌单（对应原版 search.type） */
enum class SearchType { MUSIC, SONGLIST }

/**
 * 搜索历史上限：对齐上游 store/search/action.ts 的 15 条（长度 >= 15 时截断到 14 再 unshift）。
 * 提取为具名常量，让实现与 UI 注释共享同一数值来源，避免注释与 take(N) 再次漂移。
 */
const val SEARCH_HISTORY_LIMIT = 15

class SearchViewModel : ViewModel() {

    var results by mutableStateOf<List<MusicInfo>>(emptyList())
        private set

    var loading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** 已收藏的歌曲 id 集合 */
    var favoriteIds by mutableStateOf<Set<String>>(emptySet())
        private set

    /** 搜索类型：音乐 / 歌单（对应原版 search.type） */
    var searchType by mutableStateOf(SearchType.MUSIC)
        private set

    /**
     * 持久化的搜索音源（对应原版 search.source）。null = 冷启动尚未读到。
     * 与 searchType 同属原版 getSearchSetting/saveSearchSetting：切源即落盘、冷启动恢复。
     * 移植版此前 selectedSource 仅 rememberSaveable，进程死亡后回到 "all"，重启丢失用户选择。
     */
    var persistedSource by mutableStateOf<String?>(null)
        private set

    /** 搜索历史（最近在前，最多 [SEARCH_HISTORY_LIMIT] 条） */
    var history by mutableStateOf<List<String>>(emptyList())
        private set

    /** 热搜词（对齐原版搜索页空态热搜；失败时为空，界面回退到其它空态） */
    var hotWords by mutableStateOf<List<String>>(emptyList())
        private set

    /** 热搜请求序号：切源时并发拉取，只认最新一次的结果，避免旧源词覆盖新源 */
    private var hotSeq: Int = 0

    /** 歌单搜索结果 */
    var songLists by mutableStateOf<List<com.lingxu.music.core.model.SongListInfo>>(emptyList())
        private set

    private var lastQuery: String = ""
    private var lastSource: String = "all"
    private var page: Int = 1
    /**
     * 搜索请求序号：每次发起新搜索/换源/切换类型都递增，只有最新请求的结果允许写入状态。
     * 快速连点搜索或切换音源时，旧请求可能后于新请求返回；没有守卫会用过期结果覆盖当前列表，
     * 表现为「搜了 B 却显示 A 的结果」。以序号作轻量版本锁，避免为每次请求引入协程取消的复杂度。
     */
    private var requestSeq: Int = 0
    var hasMore by mutableStateOf(false)
        private set

    /** 是否已发起过搜索：用于区分「尚未搜索」与「搜索后无结果」，避免首屏误显空态 */
    var hasSearched by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            LxApp.app.favoritesRepository.favoriteIds.collect { favoriteIds = it }
        }
        viewModelScope.launch {
            history = LxApp.app.database.loadSearchHistory()
        }
        // 对齐原版 getSearchSetting：冷启动恢复上次的搜索类型（音乐/歌单）
        viewModelScope.launch {
            val saved = LxApp.app.settings.searchType.first()
            searchType = if (saved == "songlist") SearchType.SONGLIST else SearchType.MUSIC
        }
        // 对齐原版 getSearchSetting 的 source 字段：冷启动恢复上次搜索音源
        viewModelScope.launch {
            persistedSource = LxApp.app.settings.searchSource.first()
        }
    }

    /**
     * 按音源拉取热搜（对齐原版 BlankView 的切源刷新热搜行为）。
     * 热搜词来自内置 SDK，用户音源不提供：user_api 回落到 kw，与原版默认一致。
     * all 聚合对齐原版 core/hotSearch.ts + store/hotSearch/action.ts：并发取全部内置源，
     * 按词频合并、同频按字典序、降序取 sources*10（5*10=50）条，单源仍取前 20 条。
     * 首次进入由 SearchScreen 的 selectedSource effect 触发，切源时再次触发，失败静默为空由界面回退。
     */
    fun refreshHot(source: String) {
        val seq = ++hotSeq
        viewModelScope.launch {
            val words: List<String> = if (source == "all") {
                // 并发取 5 个内置源，单源失败按空列表降级（对齐原版 Promise.all + catch）
                val perSource: List<List<String>> = coroutineScope {
                    listOf("kw", "kg", "tx", "wy", "mg").map { s ->
                        async<List<String>> {
                            runCatching { LxApp.app.musicRepository.getHotSearch(s) }
                                .getOrDefault(emptyList<String>())
                        }
                    }.awaitAll()
                }
                // 词频合并：trim 后统计出现次数；同频按字典序（对齐上游两次 sort）
                val freq = LinkedHashMap<String, Int>()
                perSource.forEach { list ->
                    list.forEach { raw ->
                        val word = raw.trim()
                        if (word.isNotEmpty()) freq[word] = (freq[word] ?: 0) + 1
                    }
                }
                freq.entries
                    .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
                    .take(HOT_ALL_LIMIT)
                    .map { it.key }
            } else {
                val s = if (source.startsWith("user_api")) "kw" else source
                runCatching { LxApp.app.musicRepository.getHotSearch(s) }
                    .getOrDefault(emptyList())
                    .take(HOT_SOURCE_LIMIT)
            }
            if (seq == hotSeq) hotWords = words
        }
    }

    companion object {
        /** 聚合热搜条数上限：对齐原版 sources.length * 10（5 源 = 50） */
        const val HOT_ALL_LIMIT = 50
        /** 单源热搜条数上限：对齐原版 slice(0, 20) */
        const val HOT_SOURCE_LIMIT = 20
    }

    /** 搜索联想词（对齐原版搜索框输入下拉；空列表时界面不展示） */
    var suggestions by mutableStateOf<List<String>>(emptyList())
        private set

    private var tipJob: kotlinx.coroutines.Job? = null
    private var tipSeq: Int = 0
    /**
     * 联想词固定音源。对齐原版 store/search/state.ts 的 `temp_source: 'kw'`（类型被注释为字面量 'kw'）
     * 及 tipListInfo.source: 'kw'：只有 kw 源提供 tipSearch 模块，联想与搜索 chip 音源解耦。
     * 此前移植版把 tipSource 设为当前 chip 源，选 kg/tx/wy/mg 时 bridge 取不到 tipSearch → 联想恒空。
     */
    private val tipSource: String = "kw"

    /**
     * 输入变化时拉取联想词（防抖 250ms，对齐原版 debounceTipSearch 200ms）。
     * 文案不变或为空时直接清空；联想固定走 kw 源，[source] 参数保留仅为兼容调用点，不再影响联想源。
     */
    fun suggest(text: String, source: String, immediate: Boolean = false) {
        tipJob?.cancel()
        // 代次号在取消之后立即递增：被取消的旧协程即使已越过挂起点也无法回写
        val seq = ++tipSeq
        // 对齐上游 SearchInput.tsx:41 onChangeText(text.trim())：输入文本带首尾空格时，
        // 联想查询用 trim 后的词（用户从聊天/网页复制关键词常带首尾空格），否则查不到联想。
        // 仅规范化联想查询词——不改输入框显示文本、不改 search()/recordHistory() 的数据链路，
        // 正常无空格文本 trim 后逐字不变，对既有行为零影响。
        val keyword = text.trim()
        if (keyword.isBlank()) {
            suggestions = emptyList()
            return
        }
        tipJob = viewModelScope.launch {
            if (!immediate) kotlinx.coroutines.delay(250)
            val list = LxApp.app.musicRepository.getSearchTips(keyword, tipSource)
            if (seq == tipSeq) suggestions = list
        }
    }

    /**
     * 音源切换后重取联想（保留调用点兼容）。
     * 联想源恒为 kw，与上游 temp_source 解耦语义一致；此处仅在输入框有字时由 SearchScreen 触发重取，
     * 不再改动 tipSource。保留空实现避免改动 UI 调用签名。
     */
    fun setTipSource(source: String) {
        // no-op：tipSource 固定 kw；SearchScreen 切源时会另行调用 suggest() 按当前文本重取
    }

    /** 联想词被点击/搜索确认后收起下拉 */
    fun clearSuggestions() {
        tipJob?.cancel()
        suggestions = emptyList()
    }

    /**
     * 输入框清空后回到搜索引导页（对齐原版 SearchInput.handleClearText → onSubmit('') →
     * Search/index.tsx 的 loadList('')：清空即丢弃旧结果、回到热搜/历史空态）。
     *
     * 此前移植版文本变空只清联想词，results / hasSearched 仍保留，用户会停留在上一次的
     * 结果列表（即便输入框已空），与原版行为不一致。这里重置搜索态并让在途请求作废：
     * requestSeq++ 使正在进行的 search/loadMore 回调因代号过期而被丢弃，避免旧结果回填。
     */
    fun resetForBlank() {
        requestSeq++
        tipJob?.cancel()
        suggestions = emptyList()
        results = emptyList()
        songLists = emptyList()
        hasSearched = false
        errorMessage = null
        hasMore = false
        page = 1
        // 在途 search/loadMore 因代号过期不会再执行其 `if (seq == requestSeq) loading = false`，
        // 这里必须显式复位，否则清空后会卡在 loading=true，引导页/加载态都不正常。
        loading = false
    }

    /**
     * 编辑距离相似度（对齐原版 utils/common.ts 的 similar()：1 - 编辑距离 / 较长串长度）。
     * 仅用于「all」聚合搜索结果的相关性排序，纯内存计算、不触碰网络/SDK/播放链路。
     */
    private fun similarity(a: String, b: String): Float {
        if (a.isEmpty() || b.isEmpty()) return 0f
        // 原版保证 a 为较短串；Kotlin 这里用局部变量交换，语义一致。
        val short: String
        val long: String
        if (a.length <= b.length) {
            short = a
            long = b
        } else {
            short = b
            long = a
        }
        val al = short.length
        val bl = long.length
        // dp 滚动数组：mp[j] 表示处理到当前短串字符时，到长串第 j 位的最小编辑距离。
        val mp = IntArray(bl + 1) { it }
        for (i in 1..al) {
            val ai = short[i - 1]
            var lt = mp[0]
            mp[0] = mp[0] + 1
            for (j in 1..bl) {
                val cost = if (ai == long[j - 1]) 0 else 1
                val tmp = minOf(mp[j] + 1, mp[j - 1] + 1, lt + cost)
                lt = mp[j]
                mp[j] = tmp
            }
        }
        // 与 JS 版一致返回 1 - 距离/较长串长度；bl 一定 > 0（上面已排除空串）。
        return 1f - mp[bl].toFloat() / bl
    }

    /**
     * 对齐原版 store/search/music/action.ts 的 handleSortList：聚合（all）搜索按
     * `similarity(keyword, "歌名 歌手")` 降序排列，最相关的结果排在最前。
     * 仅对 all 源生效；单源搜索保持 SDK 返回顺序，与原版 setList（不排序）一致。
     */
    private fun sortBySimilarity(list: List<MusicInfo>, keyword: String, source: String): List<MusicInfo> {
        if (source != "all" || keyword.isBlank() || list.size < 2) return list
        return list.sortedByDescending { similarity(keyword, "${it.name} ${it.singer}") }
    }

    fun search(text: String, source: String) {
        val seq = ++requestSeq
        lastQuery = text
        lastSource = source
        page = 1
        hasSearched = true
        // 搜索确认后收起联想下拉（对齐原版：按下搜索键立即隐藏 TipList）
        clearSuggestions()
        // 同步置位：让翻页守卫能立即感知「正在搜索」，避免 launch 异步执行前 loadMore 插队重复请求
        loading = true
        errorMessage = null
        viewModelScope.launch {
            // 对齐原版 handleSearch（Search/index.tsx:90）：确认搜索即记录历史，与请求成败无关。
            // 此前 recordHistory 只在两处 onSuccess 内调用，断网/音源报错时词条丢失；
            // 现在移到请求发出前无条件记录（recordHistory 内部按设置开关门控 + 去重 + 上限），
            // 不改变搜索链路、队列与播放逻辑。
            recordHistory(text)
            when (searchType) {
                SearchType.MUSIC -> runCatching {
                    LxApp.app.musicRepository.search(text, page, source)
                }.onSuccess { list ->
                    if (seq != requestSeq) return@onSuccess
                    // 对齐原版 handleSortList：all 聚合结果按关键词相关性降序，单源保持 SDK 原序。
                    results = sortBySimilarity(list, text, source).distinctBy { it.id }
                    songLists = emptyList()
                    hasMore = list.isNotEmpty()
                }.onFailure { e ->
                    if (seq != requestSeq) return@onFailure
                    errorMessage = e.message
                    results = emptyList()
                    hasMore = false
                }
                SearchType.SONGLIST -> runCatching {
                    LxApp.app.musicRepository.searchSongListAll(text, page)
                }.onSuccess { pageResult ->
                    if (seq != requestSeq) return@onSuccess
                    songLists = pageResult.list.distinctBy { "${it.source}_${it.id}" }
                    results = emptyList()
                    hasMore = pageResult.list.isNotEmpty()
                }.onFailure { e ->
                    if (seq != requestSeq) return@onFailure
                    errorMessage = e.message
                    songLists = emptyList()
                    hasMore = false
                }
            }
            // 只有最新请求有权结束 loading；过期请求不能把新请求的进行中状态清掉
            if (seq == requestSeq) loading = false
        }
    }

    /**
     * 下拉刷新（对齐原版 MusicList/SonglistList 的 handleRefresh：page=1 重新拉取并替换列表）。
     * 复用 [search] 的全部守卫（requestSeq 版本锁、loading 同步置位、历史记录、重置到第 1 页），
     * 使用最近一次搜索的词/源，避免把用户正在输入但未提交的字当成刷新条件。未搜索过时为 no-op。
     */
    fun refresh() {
        if (lastQuery.isBlank()) return
        search(lastQuery, lastSource)
    }

    fun setType(type: SearchType) {
        if (searchType == type) return
        searchType = type
        // 对齐原版 saveSearchSetting：类型选择即时落盘，冷启动恢复
        viewModelScope.launch {
            LxApp.app.settings.setSearchType(if (type == SearchType.SONGLIST) "songlist" else "music")
        }
        // 切换类型后旧结果不再适用，清空并重搜（否则会显示出另一类的旧列表）
        results = emptyList()
        songLists = emptyList()
        hasMore = false
        if (lastQuery.isNotBlank()) search(lastQuery, lastSource)
    }

    /** 对齐原版 saveSearchSetting({source})：切源即时落盘，冷启动恢复（白名单由调用方校验） */
    fun saveSource(source: String) {
        viewModelScope.launch {
            LxApp.app.settings.setSearchSource(source)
        }
    }

    private suspend fun recordHistory(text: String) {
        // 对齐原版 core/search/search.ts:25 addHistoryWord 的两道前置门控：
        //   ① `|| !word`：空词不记录（JS 真值判断仅拦空串，纯空格串为 truthy 会放行；
        //      这里用 isEmpty 逐字对齐，UI 层 submitSearch 另以 isNotBlank 拦纯空格提交）；
        //   ② 未开启「显示搜索历史」时不记录，避免用户在设置里关掉后仍被悄悄保存。
        // 上游把两者放在同一个 if 里短路，这里拆成两条等价守卫，读起来更直观。
        if (text.isEmpty()) return
        if (!LxApp.app.settings.isShowHistorySearch.first()) return
        // 对齐原版 store/search/action.ts:50-51 `if (index == 0) return`：
        // 词条已在历史首位（即刚搜过同一个词）时原版直接返回 undefined，
        // 外层 addHistoryWord 因 `if (!list) return` 不再落盘。移植版此前每次都重排并写盘，
        // 重复搜索同一词（反复点热词/历史词、下拉刷新、切回同类型）会造成多余的 DataStore 写入。
        // 结果集合本就与上游一致（去重 + 置顶 + 上限），这里只省掉一次无变化的写盘，
        // 不改变历史内容、顺序、上限与去重逻辑。
        if (history.firstOrNull() == text) return
        // 原版历史上限 15 条（store/search/action.ts：长度 >= 15 时截断到 14 再 unshift）
        val next = (listOf(text) + history.filterNot { it == text }).take(SEARCH_HISTORY_LIMIT)
        history = next
        LxApp.app.database.saveSearchHistory(next)
    }

    fun clearHistory() {
        viewModelScope.launch {
            history = emptyList()
            LxApp.app.database.saveSearchHistory(emptyList())
        }
    }

    /** 删除单条搜索历史 */
    fun removeHistory(word: String) {
        viewModelScope.launch {
            val next = history.filterNot { it == word }
            history = next
            LxApp.app.database.saveSearchHistory(next)
        }
    }

    /** 加载下一页 */
    fun loadMore() {
        if (!hasMore || loading) return
        // 捕获当前批次序号：翻页属于当前这次搜索，期间若发起新搜索则本页结果作废，
        // 否则「加载更多」的迟到响应会把上一批的旧结果追加到新搜索的列表里。
        val seq = requestSeq
        val nextPage = page + 1
        // 同步置位，封住两次快速触发 loadMore 之间的竞态窗口（原来 loading 在 launch 内才置 true）
        loading = true
        errorMessage = null
        viewModelScope.launch {
            when (searchType) {
                SearchType.MUSIC -> runCatching {
                    LxApp.app.musicRepository.search(lastQuery, nextPage, lastSource)
                }.onSuccess { list ->
                    if (seq != requestSeq) return@onSuccess
                    // 与原版一致：只对新一页按相关性排序后追加，不重排已加载的页。
                    results = (results + sortBySimilarity(list, lastQuery, lastSource)).distinctBy { it.id }
                    hasMore = list.isNotEmpty()
                    page = nextPage
                }.onFailure { e ->
                    if (seq != requestSeq) return@onFailure
                    // 保留 hasMore，让用户可以重试，而不是永久失去「加载更多」
                    errorMessage = "加载更多失败：${e.message}"
                }
                SearchType.SONGLIST -> runCatching {
                    LxApp.app.musicRepository.searchSongListAll(lastQuery, nextPage)
                }.onSuccess { pageResult ->
                    if (seq != requestSeq) return@onSuccess
                    val merged = (songLists + pageResult.list).distinctBy { "${it.source}_${it.id}" }
                    songLists = merged
                    hasMore = pageResult.list.isNotEmpty()
                    page = nextPage
                }.onFailure { e ->
                    if (seq != requestSeq) return@onFailure
                    errorMessage = "加载更多失败：${e.message}"
                }
            }
            if (seq == requestSeq) loading = false
        }
    }

    fun toggleFavorite(music: MusicInfo) {
        viewModelScope.launch {
            LxApp.app.favoritesRepository.toggle(music)
        }
    }

    /** 播放搜索结果里的一首：整段结果作为队列，保留前后切歌能力（URL 由 playQueue 按需解析） */
    fun play(music: MusicInfo) {
        val index = results.indexOfFirst { it.id == music.id }
        if (index < 0) {
            LxApp.app.playerRepository.playSingle(music)
        } else {
            LxApp.app.playerRepository.playQueue(results, index)
        }
    }
}
