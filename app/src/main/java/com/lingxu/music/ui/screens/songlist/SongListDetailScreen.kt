package com.lingxu.music.ui.screens.songlist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lingxu.music.LxApp
import com.lingxu.music.core.model.appendDistinctById
import com.lingxu.music.core.model.MusicInfo
import com.lingxu.music.core.model.SongListDetail
import com.lingxu.music.core.model.SourceConst
import com.lingxu.music.ui.components.BackIconButton
import com.lingxu.music.ui.components.ContentMaxWidth
import com.lingxu.music.ui.components.EmptyHint
import com.lingxu.music.ui.components.GlassDialog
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
import com.lingxu.music.ui.theme.LocalReduceMotion
import com.lingxu.music.ui.theme.Motion
import com.lingxu.music.ui.theme.MotionBaseMs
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

/** 歌单详情页：歌单内歌曲列表，支持播放与收藏到我的列表 */
@Composable
fun SongListDetailScreen(
    source: String,
    id: String,
    name: String,
    viewModel: SongListDetailViewModel = viewModel(),
) {
    val navigator = LocalNavigator.current
    // 列表副标题字段开关：对齐原版 list.isShowSource / isShowInterval / isShowAlbumName。
    // 此前本页固定显示「歌手 · 来源」，用户在设置里的三项开关歌单详情里全部无效。
    val showSource by LxApp.app.settings.isShowSource.collectAsState(initial = true)
    val showInterval by LxApp.app.settings.isShowInterval.collectAsState(initial = true)
    val showAlbumName by LxApp.app.settings.isShowAlbumName.collectAsState(initial = false)
    var musicList by remember { mutableStateOf<List<MusicInfo>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var hasMore by remember { mutableStateOf(true) }
    var page by remember { mutableStateOf(1) }
    var error by remember { mutableStateOf<String?>(null) }
    // 歌单头部信息（封面/简介/作者/播放量）：上游 Header 完整展示，移植版此前只回传 .list 把头部丢弃。
    // 仅 UI 展示用，翻页时不覆盖首屏已拿到的头部（listInfo 只由 page 1 的结果写入）。
    var listInfo by remember { mutableStateOf<SongListDetail?>(null) }
    // 收藏状态：收藏成功后立即变为「已收藏」，避免用户重复点击反复走一次全量同步。
    // 以 myListsRepository 的列表快照为准（同一歌单已有对应 sourceListId 的本地列表即视为已收藏）。
    val myLists by LxApp.app.myListsRepository.lists.collectAsState()
    val collected = remember(myLists, source, id) {
        myLists.any { it.source == source && it.sourceListId == id }
    }
    var collecting by remember { mutableStateOf(false) }
    var collectTip by remember { mutableStateOf<String?>(null) }
    // 重复收藏确认框（对齐上游 listAction.ts handleCollect 的 duplicate_list_tip）：
    // 上游对已收藏歌单再点收藏会弹「你之前已收藏过列表「{name}」，是否需要更新里面的歌曲？」，
    // 确认后 syncSourceList 更新全部歌曲。移植版此前把「已收藏」做成禁用按钮，用户无法更新
    // 已收藏列表的歌曲（底层 collect() 其实已支持：查 existing 复用 + syncOnlineList）。
    // 这里把已收藏态改为可点 → 弹确认 → 确认走同一个 collect()，取消则无操作。
    var showCollectConfirm by remember { mutableStateOf(false) }
    // 长按歌曲弹出的操作菜单目标（null = 未打开）
    var actionTarget by remember { mutableStateOf<MusicInfo?>(null) }
    val searchState = remember { androidx.compose.foundation.text.input.TextFieldState() }
    val keyword = searchState.text.toString()
    // 复用全站统一 searchListMusic（歌名/歌手/专辑名 + 跳字模糊 + 相关度排序），对齐原版。
    val shownMusic = remember(musicList, keyword) { searchListMusic(musicList, keyword) }

    // 请求代次：旧请求的结果会被丢弃，且不再用 loading 早退（那样会吞掉新请求）
    var requestId by remember { mutableStateOf(0) }

    fun load(next: Int) {
        // 不要命名为 id：会遮蔽本页的 id（歌单标识）参数
        val reqId = ++requestId
        loading = true
        error = null
        viewModel.load(source, id, next) { detail, message ->
            if (reqId != requestId) return@load
            error = message
            // 头部只在首屏写入，避免翻页返回的首页级信息覆盖或重复触发渐显。
            if (next == 1 && message == null) listInfo = detail
            val list = detail.list
            musicList = if (next == 1) list else musicList.appendDistinctById(list) { it.id }
            hasMore = list.isNotEmpty()
            if (message == null) page = next
            loading = false
        }
    }

    LaunchedEffect(source, id) { load(1) }

    Column(Modifier.fillMaxSize()) {
        GlassTopBar {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = Dimens.PageH, vertical = 10.dp)) {
            BackIconButton(onClick = { navigator.pop() })
            // 单行省略 + weight：歌单名可能很长（「2024 华语年度热歌 TOP500」），
            // 此前无 maxLines，长标题会让顶栏行高翻倍并挤掉右侧空间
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

        // 歌单头部（对齐上游 SonglistDetail/Header.tsx）：70dp 封面 + 播放量角标 + 歌单名 + 简介。
        // 数据来自 getSongListDetail，首屏成功后写入 listInfo；加载中/失败时不渲染，不阻塞列表。
        listInfo?.let { SongListDetailHeader(info = it, fallbackName = name) }

        Row {
            // 列表尚未加载完成时禁用「播放全部」，避免空列表点击无任何反馈
            Button(
                onClick = { if (musicList.isNotEmpty()) viewModel.playAll(musicList) },
                enabled = musicList.isNotEmpty(),
            ) {
                Text("播放全部")
            }
            Spacer(Modifier.size(8.dp))
            // 收藏按钮：未收藏时直接收藏；已收藏时弹确认框询问是否更新里面的歌曲
            //（对齐上游 listAction.ts handleCollect 的 duplicate_list_tip 三语官方文案）。
            // 两种路径最终都走同一个 viewModel.collect()——底层已支持「查 existing 复用 +
            // syncOnlineList 同步全部歌曲」，因此确认更新无需改动任何 ViewModel/仓库核心逻辑。
            Button(
                onClick = {
                    if (collecting) return@Button
                    if (collected) {
                        showCollectConfirm = true
                    } else {
                        collecting = true
                        collectTip = null
                        viewModel.collect(source, id, name, musicList.size) { ok ->
                            collecting = false
                            collectTip = if (ok) "已收藏到「我的列表」" else "收藏失败，请检查网络后重试"
                        }
                    }
                },
                enabled = !collecting,
            ) {
                Text(if (collected) "已收藏" else "收藏歌单")
            }
            Spacer(Modifier.weight(1f))
            // 长按菜单的可发现性提示（与收藏页、榜单详情保持一致）
            Text(
                "长按歌曲可查看更多操作",
                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        // 收藏结果轻提示：仅在页内展示一行文字，不引入 Snackbar 依赖
        collectTip?.let { tip ->
            Spacer(Modifier.size(6.dp))
            Text(
                tip,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = if (collected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                // 收藏结果是异步轻提示，补 liveRegion 让读屏主动播报（与全站空态/状态反馈一致）。
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }

        // 重复收藏确认框：对齐上游 src/lang/zh-cn.json:48 duplicate_list_tip
        //「你之前已收藏过列表「{name}」，是否需要更新里面的歌曲？」（zh-tw「你之前已收藏過清單…」/
        // en「You have collected this list ... do you need to update the songs in it?」三语一致），
        // 对应上游 SonglistDetail/listAction.ts:34-46 handleCollect 的 confirmDialog。确认后走与首次
        // 收藏同一条 viewModel.collect()（底层 existing 复用 + syncOnlineList 更新全部歌曲），
        // 取消则保持原状。复用 GlassDialog 既有入场/退出动效与减弱动效静帧降级，零新增依赖。
        if (showCollectConfirm) {
            GlassDialog(onDismissRequest = { showCollectConfirm = false }) {
                Column(Modifier.padding(horizontal = 4.dp)) {
                    Text("更新收藏", fontSize = MiuixTheme.textStyles.title1.fontSize)
                    Spacer(Modifier.size(12.dp))
                    Text("你之前已收藏过列表「$name」，是否需要更新里面的歌曲？")
                    Spacer(Modifier.size(16.dp))
                    Row(Modifier.fillMaxWidth()) {
                        Spacer(Modifier.weight(1f))
                        Button(onClick = { showCollectConfirm = false }) { Text("取消") }
                        Spacer(Modifier.size(8.dp))
                        Button(onClick = {
                            showCollectConfirm = false
                            collecting = true
                            collectTip = null
                            viewModel.collect(source, id, name, musicList.size) { ok ->
                                collecting = false
                                collectTip = if (ok) "已更新「我的列表」中的歌曲" else "更新失败，请检查网络后重试"
                            }
                        }) { Text("更新") }
                    }
                }
            }
        }

        Spacer(Modifier.size(8.dp))

        if (musicList.isNotEmpty()) {
            TextField(
                state = searchState,
                label = "在此歌单内搜索",
                useLabelAsPlaceholder = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.size(8.dp))
        }

        error?.let {
            RetryHint(text = "$it（点击重试）", onClick = { load(1) })
        }
        // 列表滚动上报，供迷你播放条自动隐藏（设置项 common.autoHidePlayBar）
        // 滚动位置记忆（原版 list.isSaveScrollLocation）：按 源+歌单id 隔离，关闭时传 null 不记忆
        val saveScroll = LocalSaveScrollLocation.current
        val listState = rememberSavedLazyListState(if (saveScroll) "songListDetail:$source:$id" else null)
        com.lingxu.music.ui.components.ReportScrollForMiniBar(listState)
        // 搜索词变化时瞬时回到结果顶部：就地过滤若沿用旧滚动位置，用户会看到结果中段甚至空白。
        // 与「我的列表」页搜索交互保持一致；瞬时定位避免逐帧滚动与过滤重排叠加抖动。
        androidx.compose.runtime.LaunchedEffect(keyword) {
            if (keyword.isNotBlank()) listState.scrollToItem(0)
        }

        // 下拉刷新（对齐原版 SonglistDetail/MusicList.tsx 的 handleRefresh：page=1 重新拉取并替换列表）。
        // 上游该页在在线列表挂了 RefreshControl，移植版此前只能靠「加载更多」或退出重进更新，
        // 与已接入下拉刷新的榜单详情/歌单广场/搜索结果/评论页观感不一致。这里复用全站公共
        // PullRefresh（material3 PullToRefreshBox，零新增依赖），onRefresh 复用本页已有的 load(1)
        // ——它按 reqId 守卫丢弃旧请求、page=1 时替换列表并重写头部，与 handleRefresh 语义一致。
        // 指示器接 Miuix 主题（深浅色自适应，无硬编码色），旋转回弹由 Material3 驱动、遵循系统
        // 动画时长与 LocalReduceMotion；weight 移到外层、LazyColumn fillMaxSize，滚动与下拉手势
        // 由容器协调。不改 ViewModel/播放/路由/状态管理/音源协议与 Glass 采样边界。
        PullRefresh(
            isRefreshing = loading,
            onRefresh = { load(1) },
            modifier = Modifier.weight(1f),
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
        ) {
            // 首次加载中且暂无内容：给出明确的进度提示，避免用户分不清是加载中还是无数据
            if (loading && musicList.isEmpty() && error == null) {
                item(key = "__songlist_loading__") {
                    // 统一加载态：三点流水灯呼吸替代此前的静态死文本，慢网络上明确表达「进行中」，
                    // 与首页骨架、加载更多 Crossfade 全站语言一致；减弱动效时静帧。
                    LoadingHint(text = "正在加载歌单…")
                }
            }
            // 加载完成、无错误、且（含筛选后）无歌曲：显示空态
            if (!loading && error == null && shownMusic.isEmpty()) {
                item(key = "__songlist_empty__") {
                    EmptyHint(
                        icon = MiuixIcons.Favorites,
                        text = if (keyword.isBlank()) "这个歌单暂时没有歌曲" else "没有匹配的歌曲",
                    )
                }
            }
            items(shownMusic, key = { it.id }) { music ->
                GlassSurface(
                    modifier = animateListItem().fillMaxWidth().padding(vertical = Dimens.ItemGap),
                    onClick = { viewModel.play(musicList, music) },
                    // 长按弹出歌曲操作菜单（对齐原版歌单详情长按 Menu）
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
                            // 副标题字段由设置开关决定，组装方式与收藏页 FavoriteCard 一致：
                            // 歌手恒显示，专辑名/来源/时长按开关按需拼接；空片段过滤后不会出现悬空的「 · 」。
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
                item(key = "__songlist_detail_more__") {
                    LoadMoreButton(
                        loading = loading,
                        onClick = { load(page + 1) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    )
                }
            } else if (!loading && error == null && musicList.isNotEmpty()) {
                // 对齐原版 OnlineList 的 list_end（status=='end'）：加载到最后一页时给一句
                // 「到底啦~」收尾，避免用户误以为列表中断。复用公共 ListEndHint，与搜索页/榜单详情
                // 同一定义；有内容、无更多、非加载中且无错误才展示，搜索无匹配时空态已单独处理。
                item(key = "__songlist_detail_list_end__") { ListEndHint() }
            }
        }
        }
        }
    }

    // 长按弹出的歌曲操作菜单：播放带上当前歌单队列，与点击播放一致
    actionTarget?.let { music ->
        com.lingxu.music.ui.components.SongActionMenu(
            music = music,
            onPlay = { viewModel.play(musicList, music) },
            onDismiss = { actionTarget = null },
        )
    }
}

/**
 * 歌单详情头部（对齐上游 SonglistDetail/Header.tsx）：
 * 70dp 封面 + 播放量角标（黑底半透明、底部圆角、白字）+ 歌单名 + 简介（最多 4 行）。
 *
 * 播放量角标复刻上游 CountText 的 opacity 0→1 入场：250ms（MotionBaseMs），
 * 只动 alpha（合成层），不触发布局；系统「减弱动效」时 tween(0) 静帧到位。
 * 角标用 info 作为 key 的 remember 只在首屏数据到位时起播一次，翻页不重播。
 *
 * 数据安全性：img/desc/playCount 均为用户/上游不可控文本，统一单行或最多 4 行省略，
 * 避免长文本撑高列表；纯 UI 展示，不参与播放/路由/状态管理。
 */
@Composable
private fun SongListDetailHeader(info: SongListDetail, fallbackName: String) {
    val reduceMotion = LocalReduceMotion.current
    val playCount = info.playCount
    // 角标渐显：本 Composable 只在首屏 listInfo 到位后由调用点渲染一次，
    // 用 key 为 info 的 remember 保证动画只起播一次，减弱动效时静帧。
    // 修复：此前初值恒为 false，减弱动效时首帧 alpha=0（透明）仍会闪一下再经 tween(0)
    // 瞬间到位，与全站「静帧直达、无首帧闪烁」约定不符。改用项目既有范式
    // （PlayerScreen coverAlpha / EmptyHint / 第148轮 SearchScreen guideShown）：
    // 减弱动效时初值即为「已显示」，从组合第一帧起就是终态，根本不闪。
    var appeared by remember(info) { mutableStateOf(reduceMotion) }
    LaunchedEffect(info) { appeared = true }
    val alpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(if (reduceMotion) 0 else MotionBaseMs),
        label = "songlistHeaderFade",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        // 封面：TrackCover 自带 LRU 缓存/并发门控/淡入，url 为空时渲染占位音符。
        Box(modifier = Modifier.size(70.dp)) {
            TrackCover(url = info.img, size = 70.dp, corner = Dimens.CornerS)
            if (!playCount.isNullOrBlank()) {
                Text(
                    playCount,
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .graphicsLayer(alpha = alpha)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 3.dp, vertical = 1.dp)
                        // 读屏播报「播放量 N」，与视觉文案一致。
                        .semantics { contentDescription = "播放量 $playCount" },
                )
            }
        }
        Spacer(Modifier.size(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                info.name.ifBlank { fallbackName },
                fontSize = MiuixTheme.textStyles.body1.fontSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val desc = info.desc
            if (!desc.isNullOrBlank()) {
                Spacer(Modifier.size(2.dp))
                Text(
                    desc,
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    // 对齐上游 numberOfLines=4：简介可能很长，限 4 行省略避免撑高列表。
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

class SongListDetailViewModel : ViewModel() {
    fun load(source: String, id: String, page: Int, onResult: (SongListDetail, String?) -> Unit) {
        viewModelScope.launch {
            runCatching {
                // 回传完整详情（含 img/desc/author/playCount 头部字段），不再只取 .list 丢弃头部。
                LxApp.app.musicRepository.getSongListDetail(source, id, page)
            }.onSuccess { onResult(it, null) }
                .onFailure { onResult(SongListDetail(source = source, id = id), it.message ?: "加载失败") }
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
                // URL 由 playQueue 按需解析（只解析当前这首再开播），不要在这里解析整列表
                LxApp.app.playerRepository.playQueue(queue, index)
            }
        }
    }

    fun playAll(queue: List<MusicInfo>) {
        viewModelScope.launch {
            runCatching {
                LxApp.app.playerRepository.playQueue(queue, 0)
            }
        }
    }

    fun collect(source: String, id: String, name: String, knownSize: Int = 0, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = runCatching {
                val existing = LxApp.app.myListsRepository.lists.value
                    .firstOrNull { it.source == source && it.sourceListId == id }
                val list = existing ?: LxApp.app.myListsRepository.collectSongList(
                    com.lingxu.music.core.model.SongListInfo(id = id, name = name, source = source),
                )
                // 对齐原版 handleCollect：收藏即同步全部歌曲。首屏已有内容时不必等同步完成即可反馈
                LxApp.app.myListsRepository.syncOnlineList(list)
                true
            }.getOrDefault(false)
            onDone(ok)
        }
    }
}
