package com.lingxu.music.ui.screens.comment

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingxu.music.LxApp
import com.lingxu.music.core.model.Comment
import com.lingxu.music.core.model.CommentInfo
import com.lingxu.music.core.model.MusicInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * 评论类型：热门 / 最新（对应原版 Comment/index.tsx 的 hot/new Tab）
 */
enum class CommentTab { HOT, NEW }

/**
 * 评论页 ViewModel（对齐原版 screens/Comment 的 CommentHot / CommentNew）。
 *
 * 原版通过 musicSdk[source].comment.getHotComment / getComment 分别拉取热评与最新评论，
 * 用 PagerView 左右滑动切换 Tab。移植版用顶部 Tab + LazyColumn 实现，交互语言与搜索页一致。
 */
class CommentViewModel : ViewModel() {

    var hotComments by androidx.compose.runtime.mutableStateOf<List<Comment>>(emptyList())
        private set

    var newComments by androidx.compose.runtime.mutableStateOf<List<Comment>>(emptyList())
        private set

    var loading by androidx.compose.runtime.mutableStateOf(false)
        private set

    var errorMessage by androidx.compose.runtime.mutableStateOf<String?>(null)
        private set

    /** 当前 Tab（热门 / 最新） */
    var currentTab by androidx.compose.runtime.mutableStateOf(CommentTab.HOT)
        private set

    /** 热评分页 */
    private var hotPage = 1
    private var hotMaxPage = 1

    /**
     * 热评总数（对齐原版 Comment tab 标签 `热门(${total.hot})`）。
     * 用 mutableStateOf 暴露只读值：Tab 标签在分页/刷新后随之更新。
     */
    var hotTotal by androidx.compose.runtime.mutableStateOf(0)
        private set

    /** 最新评论分页 */
    private var newPage = 1
    private var newMaxPage = 1

    /**
     * 最新评论总数（对齐原版 Comment tab 标签 `最新(${total.new})`）。
     */
    var newTotal by androidx.compose.runtime.mutableStateOf(0)
        private set

    var hasMore by androidx.compose.runtime.mutableStateOf(false)
        private set

    var total by androidx.compose.runtime.mutableStateOf(0)
        private set

    /** 是否已发起过加载：区分「尚未加载」与「加载后无评论」 */
    var hasLoaded by androidx.compose.runtime.mutableStateOf(false)
        private set

    /** 当前请求序号：切歌/切 Tab 时旧请求作废 */
    private var requestSeq = 0
    private var loadJob: Job? = null

    /** 目标歌曲信息（由 CommentScreen 传入） */
    private var targetMusic: MusicInfo? = null

    /**
     * 加载第一页评论（切歌或首次进入时调用）。
     * 对齐原版 handleShowComment：检查 music[source].comment 是否存在，不存在则不展示。
     */
    fun load(music: MusicInfo) {
        if (targetMusic?.id == music.id && hasLoaded) return
        reload(music)
    }

    /**
     * 刷新当前歌曲评论（对齐原版 Comment 页右上角 `available_updates` 刷新按钮）。
     * 与 [load] 的区别：跳过「同一首歌已加载」守卫，强制重新拉取两个 Tab 的第一页。
     * 移植版歌曲由路由固定传入，故刷新语义为「重新拉取当前歌曲」而非原版的「切到正在播放的歌」。
     */
    fun refresh() {
        val music = targetMusic ?: return
        reload(music)
    }

    /** 实际加载逻辑：重置分页与两个 Tab 的数据后拉取第一页，供 [load] 与 [refresh] 共用。 */
    private fun reload(music: MusicInfo) {
        targetMusic = music
        requestSeq++
        hotPage = 1
        newPage = 1
        hotComments = emptyList()
        newComments = emptyList()
        hasLoaded = true
        loading = true
        errorMessage = null
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val seq = requestSeq
            // 热评与最新评论并发拉取（原版两个 Tab 各自独立请求，这里首次进入同时拉取两个 Tab 的第一页）
            val hotResult = runCatching {
                LxApp.app.musicRepository.getHotComment(music, 1)
            }.getOrDefault(CommentInfo(source = music.source))
            if (seq != requestSeq) return@launch
            hotComments = hotResult.comments.distinctBy { it.id }
            hotMaxPage = hotResult.maxPage
            hotTotal = hotResult.total
            val newResult = runCatching {
                LxApp.app.musicRepository.getComment(music, 1)
            }.getOrDefault(CommentInfo(source = music.source))
            if (seq != requestSeq) return@launch
            newComments = newResult.comments.distinctBy { it.id }
            newMaxPage = newResult.maxPage
            newTotal = newResult.total
            // 总评论数取最新评论的 total（热评 total 通常较小）
            total = newTotal.coerceAtLeast(hotTotal)
            updateHasMore()
            loading = false
        }
    }

    /** 切换 Tab */
    fun switchTab(tab: CommentTab) {
        if (currentTab == tab) return
        currentTab = tab
        updateHasMore()
    }

    /** 加载更多 */
    fun loadMore() {
        if (loading || !hasMore) return
        val music = targetMusic ?: return
        val seq = requestSeq
        loading = true
        errorMessage = null
        viewModelScope.launch {
            when (currentTab) {
                CommentTab.HOT -> {
                    val nextPage = hotPage + 1
                    runCatching {
                        LxApp.app.musicRepository.getHotComment(music, nextPage)
                    }.onSuccess { info ->
                        if (seq != requestSeq) return@onSuccess
                        hotComments = (hotComments + info.comments).distinctBy { it.id }
                        hotPage = nextPage
                        hotMaxPage = info.maxPage
                    }.onFailure { e ->
                        if (seq != requestSeq) return@onFailure
                        errorMessage = "加载更多失败：${e.message}"
                    }
                }
                CommentTab.NEW -> {
                    val nextPage = newPage + 1
                    runCatching {
                        LxApp.app.musicRepository.getComment(music, nextPage)
                    }.onSuccess { info ->
                        if (seq != requestSeq) return@onSuccess
                        newComments = (newComments + info.comments).distinctBy { it.id }
                        newPage = nextPage
                        newMaxPage = info.maxPage
                    }.onFailure { e ->
                        if (seq != requestSeq) return@onFailure
                        errorMessage = "加载更多失败：${e.message}"
                    }
                }
            }
            if (seq == requestSeq) {
                updateHasMore()
                loading = false
            }
        }
    }

    private fun updateHasMore() {
        hasMore = when (currentTab) {
            CommentTab.HOT -> hotPage < hotMaxPage
            CommentTab.NEW -> newPage < newMaxPage
        }
    }

    /** 当前 Tab 的评论列表 */
    val currentComments: List<Comment> get() = when (currentTab) {
        CommentTab.HOT -> hotComments
        CommentTab.NEW -> newComments
    }
}
