package com.lingxu.music.ui.screens.board

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lingxu.music.LxApp
import com.lingxu.music.core.model.appendDistinctById
import com.lingxu.music.core.model.MusicInfo
import com.lingxu.music.core.model.SourceConst
import com.lingxu.music.ui.components.BackIconButton
import com.lingxu.music.ui.components.GlassDialog
import com.lingxu.music.ui.components.ContentMaxWidth
import com.lingxu.music.ui.components.EmptyHint
import com.lingxu.music.ui.components.GlassSurface
import com.lingxu.music.ui.components.GlassTopBar
import com.lingxu.music.ui.components.searchListMusic
import com.lingxu.music.ui.components.QualityBadge
import com.lingxu.music.ui.components.ListEndHint
import com.lingxu.music.ui.components.LoadMoreButton
import com.lingxu.music.ui.components.LoadingHint
import com.lingxu.music.ui.components.MoreActionIcon
import com.lingxu.music.ui.components.PullRefresh
import com.lingxu.music.ui.components.RetryHint
import com.lingxu.music.ui.components.TopBarTitle
import com.lingxu.music.ui.components.TrackCover
import com.lingxu.music.ui.components.rememberSavedLazyListState
import com.lingxu.music.ui.navigation.LocalNavigator
import com.lingxu.music.ui.navigation.LocalSaveScrollLocation
import com.lingxu.music.ui.theme.Dimens
import com.lingxu.music.ui.theme.Motion
import com.lingxu.music.ui.theme.animateListItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Favorites
import top.yukonga.miuix.kmp.icon.extended.Play
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 榜单详情页：展示某榜单的歌曲列表，支持播放与加载更多 */
@Composable
fun BoardDetailScreen(
    source: String,
    bangId: String,
    name: String,
    viewModel: BoardDetailViewModel = viewModel(),
) {
    val navigator = LocalNavigator.current
    var musicList by remember { mutableStateOf<List<MusicInfo>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var hasMore by remember { mutableStateOf(true) }
    var page by remember { mutableStateOf(1) }
    var error by remember { mutableStateOf<String?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }
    // 长按歌曲弹出的操作菜单目标（null = 未打开）
    var actionTarget by remember { mutableStateOf<MusicInfo?>(null) }
    // 列表副标题字段开关：对齐原版 list.isShowSource / isShowInterval / isShowAlbumName，
    // 与收藏页/歌单详情/搜索结果/我的列表四处保持同一视觉语言（最后一页对齐）
    val showSource by LxApp.app.settings.isShowSource.collectAsState(initial = true)
    val showInterval by LxApp.app.settings.isShowInterval.collectAsState(initial = true)
    val showAlbumName by LxApp.app.settings.isShowAlbumName.collectAsState(initial = false)
    val searchState = remember { androidx.compose.foundation.text.input.TextFieldState() }
    val keyword = searchState.text.toString()
    // 复用全站统一 searchListMusic（歌名/歌手/专辑名 + 跳字模糊 + 相关度排序），对齐原版。
    val shownMusic = remember(musicList, keyword) { searchListMusic(musicList, keyword) }

    // 请求代次：旧请求的结果会被丢弃，且不再用 loading 早退（那样会吞掉新请求）
    var requestId by remember { mutableStateOf(0) }

    fun load(next: Int) {
        val reqId = ++requestId
        loading = true
        error = null
        viewModel.load(source, bangId, next) { list, message ->
            if (reqId != requestId) return@load
            error = message
            musicList = if (next == 1) list else musicList.appendDistinctById(list) { it.id }
            hasMore = list.isNotEmpty()
            if (message == null) page = next
            loading = false
        }
    }

    LaunchedEffect(source, bangId) {
        load(1)
    }

    Column(
        Modifier
            .fillMaxSize(),
    ) {
        GlassTopBar {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = Dimens.PageH, vertical = 10.dp)) {
            BackIconButton(onClick = { navigator.pop() })
            // 单行省略 + weight：长榜单名不再把下面的操作按钮挤出版面
            TopBarTitle(name)
        }
        }
        Column(
            Modifier
                .fillMaxSize()
                // 大屏宽度上限：内容不再被拉伸到 1000dp+，手机端完全无变化
                .widthIn(max = ContentMaxWidth)
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        ) {
        Spacer(Modifier.size(8.dp))

        if (musicList.isEmpty() && !loading) {
            if (error != null) {
                RetryHint(text = "加载失败，点击重试", onClick = { load(1) })
            } else {
                // 与全站空态统一：居中 + 占位图标 + 留白，替代原左对齐的一行小字
                EmptyHint(icon = MiuixIcons.Favorites, text = "暂无歌曲")
            }
            return@Column
        }

        if (musicList.isNotEmpty()) {
            Row {
                Button(onClick = { viewModel.playAll(musicList) }) {
                    Text("播放全部")
                }
                Spacer(Modifier.size(8.dp))
                Button(onClick = {
                    viewModel.collectBoard(source, bangId, name) { toast = it }
                }) {
                    Text("收藏榜单")
                }
                Spacer(Modifier.weight(1f))
                // 长按菜单此前无任何可发现性提示（与收藏页/歌单页同类问题）
                Text(
                    "长按歌曲可查看更多操作",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.size(8.dp))
            TextField(
                state = searchState,
                label = "在此榜单内搜索",
                useLabelAsPlaceholder = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.size(8.dp))
        }
        // 列表滚动上报，供迷你播放条自动隐藏（设置项 common.autoHidePlayBar）
        // 滚动位置记忆（原版 list.isSaveScrollLocation）：按 源+榜单id 隔离
        val saveScroll = LocalSaveScrollLocation.current
        val listState = rememberSavedLazyListState(if (saveScroll) "boardDetail:$source:$bangId" else null)
        com.lingxu.music.ui.components.ReportScrollForMiniBar(listState)
        // 搜索词变化时瞬时回到结果顶部：就地过滤若沿用旧滚动位置，用户会看到结果中段甚至空白。
        // 与「我的列表」页搜索交互保持一致；瞬时定位避免逐帧滚动与过滤重排叠加抖动。
        androidx.compose.runtime.LaunchedEffect(keyword) {
            if (keyword.isNotBlank()) listState.scrollToItem(0)
        }

        // 下拉刷新（对齐原版 Leaderboard/MusicList.tsx 的 handleRefresh：page=1 重新拉取并替换列表）。
        // 复用歌单广场同一公共组件，零新增依赖；weight 提到外层，LazyColumn 占满容器。
        PullRefresh(
            isRefreshing = loading,
            onRefresh = { load(1) },
            modifier = Modifier.weight(1f),
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
        ) {
            // 首次加载中且暂无内容：给出明确的进度提示，避免分不清「加载中」还是「无数据」
            if (loading && musicList.isEmpty() && error == null) {
                item(key = "__board_loading__") {
                    // 统一加载态：三点流水灯呼吸替代此前的静态死文本，慢网络上明确表达「进行中」，
                    // 与首页骨架、加载更多 Crossfade 全站语言一致；减弱动效时静帧。
                    LoadingHint(text = "正在加载榜单…")
                }
            }
            // 搜索关键词无匹配：给出专属空态，避免过滤后一片空白
            if (!loading && error == null && musicList.isNotEmpty() && shownMusic.isEmpty()) {
                item(key = "__board_search_empty__") {
                    EmptyHint(icon = MiuixIcons.Favorites, text = "没有匹配的歌曲")
                }
            }
            items(shownMusic, key = { it.id }) { music ->
                GlassSurface(
                    modifier = animateListItem()
                        .fillMaxWidth()
                        .padding(vertical = Dimens.ItemGap),
                    onClick = { viewModel.play(musicList, music) },
                    // 长按弹出歌曲操作菜单（对齐原版榜单详情长按 Menu）
                    onLongClick = { actionTarget = music },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        // 整卡已可点且读屏会播报歌名/歌手，这里只是装饰图标；描述置空避免重复播报「播放」
                        Icon(MiuixIcons.Play, contentDescription = null, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.size(10.dp))
                        TrackCover(url = music.meta.picUrl, size = Dimens.CoverRow, corner = Dimens.CornerS)
                        Spacer(Modifier.size(10.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    music.name,
                                    fontSize = MiuixTheme.textStyles.main.fontSize,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                // 音质角标（对齐原版）：紧跟歌名，歌名过长时优先压缩歌名
                                QualityBadge(music, Modifier.padding(start = 6.dp))
                            }
                            // 副标题字段由设置开关决定，组装方式与收藏页 FavoriteCard 及
                            // 歌单详情/搜索结果/我的列表一致：歌手恒显示，专辑名/来源/时长按需拼接，
                            // 空片段过滤后不会出现悬空的「 · 」。
                            val subtitle = buildList {
                                add(music.singer)
                                if (showAlbumName) music.meta.albumName.takeIf { it.isNotBlank() }?.let { add(it) }
                                if (showSource) add(SourceConst.displayName(music.source))
                                if (showInterval) music.interval?.let { add(it) }
                            }.filter { it.isNotBlank() }
                            Text(
                                subtitle.joinToString(" · "),
                                fontSize = MiuixTheme.textStyles.body2.fontSize,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        // 行尾独立「更多」按钮：对齐原版在线列表行尾的 dots-vertical，
                        // 单击直达同一歌曲操作菜单（与长按等价，但读屏可发现）。
                        // 复用共享 MoreActionIcon：48dp 热区 + 按压缩放 + Role.Button + 减弱动效静帧。
                        // 与搜索结果页行为一致；整卡点击仍为播放，内部 clickable 消费点击不冒泡。
                        Spacer(Modifier.size(4.dp))
                        MoreActionIcon(onClick = { actionTarget = music })
                    }
                }
            }
            if (hasMore) {
                item(key = "__board_more__") {
                    LoadMoreButton(
                        loading = loading,
                        onClick = { load(page + 1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    )
                }
            } else if (!loading && error == null && musicList.isNotEmpty()) {
                // 对齐原版 OnlineList 的 list_end（status=='end'）：加载到最后一页时给一句
                // 「到底啦~」收尾，避免用户误以为列表中断。复用公共 ListEndHint，与搜索页/歌单详情
                // 同一定义；有内容、无更多、非加载中且无错误才展示，搜索无匹配时空态已单独处理。
                item(key = "__board_list_end__") { ListEndHint() }
            }
        }
        }
        }
    }

    // 长按弹出的歌曲操作菜单：播放带上当前榜单队列，与点击播放一致
    actionTarget?.let { music ->
        com.lingxu.music.ui.components.SongActionMenu(
            music = music,
            onPlay = { viewModel.play(musicList, music) },
            onDismiss = { actionTarget = null },
        )
    }

    toast?.let { msg ->
        com.lingxu.music.ui.components.GlassDialog(onDismissRequest = { toast = null }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text(msg, fontSize = MiuixTheme.textStyles.body1.fontSize)
                Spacer(Modifier.size(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { toast = null }) { Text("好") }
                }
            }
        }
    }
}

class BoardDetailViewModel : ViewModel() {

    fun load(source: String, bangId: String, page: Int, onResult: (List<MusicInfo>, String?) -> Unit) {
        viewModelScope.launch {
            runCatching {
                LxApp.app.musicRepository.getBoardList(source, bangId, page).list
            }.onSuccess { onResult(it, null) }
                .onFailure { onResult(emptyList(), it.message ?: "加载失败") }
        }
    }

    fun play(queue: List<MusicInfo>, music: MusicInfo) {
        viewModelScope.launch {
            runCatching {
                // 原版 list.isClickPlayList：关闭时点歌只播放单曲，开启（默认）才切到当前列表队列
                if (!LxApp.app.settings.isClickPlayList.first()) {
                    LxApp.app.playerRepository.playSingle(music)
                    return@runCatching
                }
                val index = queue.indexOfFirst { it.id == music.id }.coerceAtLeast(0)
                // URL 由 playQueue 按需解析（只解析当前这首再开播）
                LxApp.app.playerRepository.playQueue(queue, index)
            }
        }
    }

    fun playAll(queue: List<MusicInfo>) {
        if (queue.isEmpty()) return
        // 「播放全部」始终用整队列，不受 list.isClickPlayList 影响
        viewModelScope.launch {
            runCatching { LxApp.app.playerRepository.playQueue(queue, 0) }
        }
    }

    /** 收藏榜单为「我的列表」（对应原版 Leaderboard 的收藏） */
    fun collectBoard(source: String, bangId: String, name: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            runCatching { LxApp.app.myListsRepository.collectBoard(source, bangId, name) }
                .onSuccess { onDone("已收藏到我的列表") }
                .onFailure { onDone("收藏失败：${it.message}") }
        }
    }
}
