package com.lingxu.music.ui.screens.songlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.lingxu.music.core.model.SongListInfo
import com.lingxu.music.core.model.SongListTag
import com.lingxu.music.ui.components.BackIconButton
import com.lingxu.music.ui.components.ContentMaxWidth
import com.lingxu.music.ui.components.EmptyHint
import com.lingxu.music.ui.components.FilterChip
import com.lingxu.music.ui.components.GlassDialog
import com.lingxu.music.ui.components.GlassSurface
import com.lingxu.music.ui.components.GlassTopBar
import com.lingxu.music.ui.components.LoadingHint
import com.lingxu.music.ui.components.LoadMoreButton
import com.lingxu.music.ui.components.PullRefresh
import com.lingxu.music.ui.components.RetryHint
import com.lingxu.music.ui.components.TextActionButton
import com.lingxu.music.ui.components.TopBarTitle
import com.lingxu.music.ui.components.rememberSavedLazyListState
import com.lingxu.music.ui.navigation.LocalNavigator
import com.lingxu.music.ui.navigation.LocalSaveScrollLocation
import com.lingxu.music.ui.theme.Dimens
import com.lingxu.music.ui.theme.Motion
import com.lingxu.music.ui.theme.animateListItem
import com.lingxu.music.ui.navigation.Screen
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Favorites
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/**
 * 歌单广场：按平台展示歌单列表（对应原版 screens/Home/Views/Songlist）
 * 支持排序切换、标签筛选、搜索、收藏到「我的列表」
 */
@Composable
fun SongListScreen(
    source: String,
    viewModel: SongListViewModel = viewModel(),
) {
    val navigator = LocalNavigator.current
    var list by remember { mutableStateOf<List<SongListInfo>>(emptyList()) }
    var tags by remember { mutableStateOf<List<SongListTag>>(emptyList()) }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var sorts by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var sortIndex by remember { mutableStateOf(0) }
    var page by remember { mutableStateOf(1) }
    var hasMore by remember { mutableStateOf(true) }
    // 请求代次：切标签/排序时旧请求的结果会被丢弃，且不再用 loading 早退（那样会吞掉新请求）
    var requestId by remember { mutableStateOf(0) }
    // 「打开歌单」（对齐原版 SongList/HeaderBar/OpenList）：输入歌单链接或 ID，用当前音源直达详情。
    // 原版不支持跨源打开，故沿用当前页 source，与 Chip 选中的来源一致。
    var showOpenList by remember { mutableStateOf(false) }
    var openListText by remember { mutableStateOf("") }

    fun load(next: Int) {
        val reqId = ++requestId
        loading = true
        error = null
        viewModel.load(source, sorts.getOrNull(sortIndex)?.second ?: "", selectedTag, next) { result, message ->
            if (reqId != requestId) return@load
            error = message
            list = if (next == 1) result else list.appendDistinctById(result) { it.id }
            hasMore = result.isNotEmpty()
            if (message == null) page = next
            loading = false
        }
    }

    LaunchedEffect(source, sortIndex, selectedTag) {
        page = 1
        hasMore = true
        load(1)
    }

    LaunchedEffect(source) {
        sorts = viewModel.sorts(source)
        viewModel.loadTags(source) { info ->
            tags = (info.hotTag + info.tags.flatMap { it.list }).distinctBy { it.id }
        }
    }

    Column(Modifier.fillMaxSize()) {
        GlassTopBar {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = Dimens.PageH, vertical = 10.dp)) {
                BackIconButton(onClick = { navigator.pop() })
                // 对齐榜单/歌单详情页：顶栏标题用 TopBarTitle 做 weight + 单行省略，
                // 长来源名不再换行撑高顶栏（其余顶栏项仍始终可见）。
                TopBarTitle(com.lingxu.music.core.model.SourceConst.displayName(source) + " 歌单")
                // 对齐原版 SongList/HeaderBar/OpenList：顶栏常驻「打开」入口，
                // 输入歌单链接或 ID 直达详情（不支持跨源，沿用当前 source）。
                TextActionButton(text = "打开", onClick = { showOpenList = true })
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

        // 排序：与搜索页音源/类型 chip 同一套「选中 = 主色淡底 + 描边 + 读屏 selected」语言。
        // 此前是裸 Button 只靠文字颜色区分选中态，圆角形态与筛选语义都不一致。
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(sorts) { (name, _) ->
                val idx = sorts.indexOfFirst { it.first == name }
                FilterChip(
                    label = name,
                    selected = sortIndex == idx,
                    // 排序 chip 淡入，与全站列表动效一致（减弱动效时静帧）
                    modifier = animateListItem(),
                    onClick = { sortIndex = idx },
                )
            }
        }

        Spacer(Modifier.size(6.dp))

        // 标签
        if (tags.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        label = "全部",
                        selected = selectedTag == null,
                        modifier = animateListItem(),
                        onClick = { selectedTag = null },
                    )
                }
                items(tags) { tag ->
                    FilterChip(
                        label = tag.name,
                        selected = selectedTag == tag.id,
                        modifier = animateListItem(),
                        onClick = { selectedTag = tag.id },
                    )
                }
            }
            Spacer(Modifier.size(8.dp))
        }

        // 长按收藏此前无任何提示，用户无从发现（与音源页「长按音源可删除」同类）
        if (list.isNotEmpty()) {
            Text(
                "长按歌单可收藏到我的列表",
                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(start = 4.dp),
            )
            Spacer(Modifier.size(4.dp))
        }

        // 首次加载（列表尚空且无错误）：此前这一状态既不进空态分支（要求 !loading），
        // 也没有任何加载提示，是一整块空白，慢网络上与「卡死」无异。补全站统一的
        // LoadingHint（与榜单详情/歌单详情一致），有数据时仍走下方 LazyColumn 的加载更多。
        if (list.isEmpty() && loading && error == null) {
            LoadingHint(text = "正在加载歌单…")
            return@Column
        }

        // 错误提示统一由下方空态分支的 RetryHint 展示，此处不再单独渲染红字，
        // 避免加载失败且列表为空时同一句错误文案出现两遍。

        if (list.isEmpty() && !loading) {
            if (error != null) {
                RetryHint(text = "加载失败，点击重试", onClick = { load(1) })
            } else {
                // 与全站空态统一：居中 + 占位图标 + 留白，替代原左对齐的一行小字
                EmptyHint(icon = MiuixIcons.Favorites, text = "暂无歌单")
            }
            return@Column
        }
        // 列表滚动上报，供迷你播放条自动隐藏（设置项 common.autoHidePlayBar）
        // 滚动位置记忆（原版 list.isSaveScrollLocation）：按音源隔离
        val saveScroll = LocalSaveScrollLocation.current
        val listState = rememberSavedLazyListState(if (saveScroll) "songListSquare:$source" else null)
        com.lingxu.music.ui.components.ReportScrollForMiniBar(listState)

        // 下拉刷新（对齐原版 Songlist/List.tsx 的 handleRefresh：page=1 重新拉取并替换列表）。
        // 用公共 PullRefresh 封装现有 material3 的 PullToRefreshBox，零新增依赖；weight 提到外层，
        // LazyColumn fillMaxSize 占满容器，滚动与下拉手势由 PullToRefreshBox 协调。
        PullRefresh(
            isRefreshing = loading,
            onRefresh = { load(1) },
            modifier = Modifier.weight(1f),
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(list, key = { "${it.source}_${it.id}" }) { item ->
                GlassSurface(
                    modifier = animateListItem().fillMaxWidth().padding(vertical = Dimens.ItemGap),
                    onClick = {
                        navigator.push(Screen.SongListDetail(item.source, item.id, item.name))
                    },
                    onLongClick = { viewModel.collect(item) },
                    // 歌单广场长按是「收藏歌单」，非歌曲操作，读屏需如实播报。
                    onLongClickLabel = "收藏歌单",
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        top.yukonga.miuix.kmp.basic.Icon(
                            MiuixIcons.Favorites,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                        )
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            // 长歌单名单行省略：与全站列表项一致，避免超长名称换行撑高卡片、把副标题挤出可视区
                            Text(
                                item.name,
                                fontSize = MiuixTheme.textStyles.main.fontSize,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "${item.author} · ${item.playCount ?: ""}",
                                fontSize = MiuixTheme.textStyles.body2.fontSize,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            if (hasMore) {
                item(key = "__songlist_more__") {
                    LoadMoreButton(
                        loading = loading,
                        onClick = { load(page + 1) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    )
                }
            }
        }
        }
        }
    }

    // 「打开歌单」弹窗（对齐原版 OpenList/Modal）：复用全站 GlassDialog + OutlinedTextField
    // + TextActionButton，零新增依赖、不改路由结构/播放内核/音源协议。原版把输入原样作为
    // id 交给详情页，链接解析由内置 SDK bundle 负责，移植版同样沿用 Screen.SongListDetail 的
    // 既有加载链路，行为与原版一致。空值不响应、最多 500 字（与原版 handleConfirm 一致）。
    if (showOpenList) {
        GlassDialog(onDismissRequest = { showOpenList = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("打开歌单", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(4.dp))
                Text(
                    com.lingxu.music.core.model.SourceConst.displayName(source) + " 源 · 输入歌单链接或 ID",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Spacer(Modifier.size(10.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = openListText,
                    onValueChange = { if (it.length <= 500) openListText = it },
                    // 对齐上游 zh-cn.json:398 songlist_open_input_placeholder「输入歌单链接或歌单 ID」
                    // （zh-tw「輸入歌單連結或歌單 ID」/ en-us「Enter a playlist link/ID」三语一致），
                    // 由 OpenList/Modal.tsx:38 的 Input placeholder 真实使用。移植版此前漏「输入」二字，
                    // 与第 171/174/176/178/180/181/182/183/190/192/193/194 轮同构的官方术语逐字对齐。
                    // 纯字符串字面量：value/onValueChange（含 500 字截断）、singleLine、Modifier、
                    // 弹窗结构、按钮、导航、主题 token、字号/颜色/间距/圆角/阴影、动效参数、
                    // LocalReduceMotion、深色模式、响应式、ViewModel、播放内核、路由、音源协议、
                    // QuickJS、assets/ 全不变；读屏播报的输入框提示随之与官方术语一致。
                    label = { Text("输入歌单链接或歌单 ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.size(10.dp))
                Text(
                    "1. 不支持跨源打开，请确认歌单与当前来源一致\n" +
                        "2. 酷狗源不支持用 ID 或概念版链接打开，可用普通版链接或酷狗码\n" +
                        "3. 网易「私人雷达」需 Token，企鹅个人歌单需公开主页",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Spacer(Modifier.size(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextActionButton(text = "取消", onClick = { showOpenList = false })
                    Spacer(Modifier.size(8.dp))
                    TextActionButton(
                        text = "打开",
                        onClick = {
                            val id = openListText.trim()
                            if (id.isNotEmpty()) {
                                showOpenList = false
                                openListText = ""
                                navigator.push(Screen.SongListDetail(source, id, ""))
                            }
                        },
                    )
                }
            }
        }
    }
}

class SongListViewModel : ViewModel() {
    fun sorts(source: String) = LxApp.app.musicRepository.getSongListSorts(source)

    fun loadTags(source: String, onResult: (com.lingxu.music.core.model.SongListTagInfo) -> Unit) {
        viewModelScope.launch {
            runCatching { LxApp.app.musicRepository.getSongListTags(source) }
                .onSuccess(onResult)
                .onFailure { onResult(com.lingxu.music.core.model.SongListTagInfo(source = source)) }
        }
    }

    fun load(
        source: String,
        sortId: String,
        tag: String?,
        page: Int,
        onResult: (List<SongListInfo>, String?) -> Unit,
    ) {
        viewModelScope.launch {
            runCatching {
                LxApp.app.musicRepository.getSongList(source, sortId, tag ?: "", page).list
            }.onSuccess { onResult(it, null) }
                .onFailure { onResult(emptyList(), it.message ?: "加载失败") }
        }
    }

    /**
     * 长按歌单 = 收藏到「我的列表」（对应原版 collectList）。
     * 收藏后立刻拉一次内容：否则收藏完打开是空列表，还要用户自己点「同步到最新」。
     */
    fun collect(item: SongListInfo) {
        viewModelScope.launch {
            runCatching {
                val list = LxApp.app.myListsRepository.collectSongList(item)
                LxApp.app.myListsRepository.syncOnlineList(list)
            }
        }
    }
}
