package com.lingxu.music.ui.screens.mylist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lingxu.music.LxApp
import com.lingxu.music.core.db.Playlist
import com.lingxu.music.core.model.MusicInfo
import com.lingxu.music.core.model.SourceConst
import com.lingxu.music.ui.components.BackIconButton
import com.lingxu.music.ui.components.PlayingIndicator
import com.lingxu.music.ui.components.dialogOptionClickable
import com.lingxu.music.ui.components.GlassDialog
import com.lingxu.music.ui.components.ContentMaxWidth
import com.lingxu.music.ui.components.EmptyHint
import com.lingxu.music.ui.components.GlassSurface
import com.lingxu.music.ui.components.GlassTopBar
import com.lingxu.music.ui.components.LoadingHint
import com.lingxu.music.ui.components.MoreActionIcon
import com.lingxu.music.ui.components.QualityBadge
import com.lingxu.music.ui.components.FilterChip
import com.lingxu.music.ui.components.TextActionButton
import com.lingxu.music.ui.components.rememberSavedLazyListState
import com.lingxu.music.ui.navigation.LocalNavigator
import com.lingxu.music.ui.navigation.LocalSaveScrollLocation
import com.lingxu.music.ui.theme.Dimens
import com.lingxu.music.ui.theme.LocalReduceMotion
import com.lingxu.music.ui.theme.Motion
import com.lingxu.music.ui.theme.animateListItem
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Delete
import top.yukonga.miuix.kmp.icon.extended.Favorites
import top.yukonga.miuix.kmp.icon.extended.Play
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 我的列表：本地歌单管理（新建/重命名/删除）与歌单内歌曲（搜索/多选批量操作） */
@Composable
fun MyListsScreen(viewModel: MyListsViewModel = viewModel()) {
    val navigator = LocalNavigator.current
    val lists by viewModel.lists.collectAsState()
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalReduceMotion.current

    // 列表副标题字段开关：对齐原版 list.isShowSource / isShowInterval / isShowAlbumName。
    // 原版《我的列表》歌曲行（Mylist/MusicList/ListItem.tsx）会按 isShowAlbumName 追加专辑名、
    // 按 isShowInterval 显示时长；此前移植版该页副标题固定只有歌手名，三项开关在此页无效。
    // 组装方式与收藏页 FavoriteCard / 歌单详情一致，歌手恒显示，空片段过滤后无悬空「 · 」。
    val showSource by LxApp.app.settings.isShowSource.collectAsState(initial = true)
    val showInterval by LxApp.app.settings.isShowInterval.collectAsState(initial = true)
    val showAlbumName by LxApp.app.settings.isShowAlbumName.collectAsState(initial = false)
    // 当前播放曲目 id 与播放态：派生为 Pair 只订阅这两个字段，避免播放进度每秒变化触发整页重组。
    // 对齐原版《我的列表》activeIndex 高亮 —— 当前曲目用播放态音柱 + 主色歌名标识。
    val playingInfo: Pair<String?, Boolean> by LxApp.app.playerRepository.state
        .map { Pair(it.current?.id, it.isPlaying) }
        .collectAsState(initial = Pair(null, false))
    val currentPlayingId = playingInfo.first
    val isCurrentlyPlaying = playingInfo.second

    var showCreate by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    // 新建列表同名确认：对齐原版 CreateUserList.tsx 的 confirmDialog（list_duplicate_tip
    // 「已存在同名列表，是否继续创建？」）。此前移植版点「创建」无条件落盘，与现有列表同名时
    // 静默生成第二个同名歌单，用户难以区分；这里在重名时先关新建弹窗、弹二次确认，确认后才创建。
    // null = 无待确认项。仓库 create 本身允许同名（生成随机 id），故「继续创建」沿用原调用不变。
    var pendingCreateName by remember { mutableStateOf<String?>(null) }
    var renaming by remember { mutableStateOf<Playlist?>(null) }
    var openList by remember { mutableStateOf<String?>(null) }
    // 长按歌曲弹出的操作菜单目标（null = 未打开）
    var actionTarget by remember { mutableStateOf<MusicInfo?>(null) }
    var musics by remember { mutableStateOf<List<MusicInfo>>(emptyList()) }
    // 调整位置：目标歌曲与输入的目标序号（对齐原版 MusicPositionModal）。
    // 只有点长按菜单「调整位置」才赋值；仓库 moveMusic 早已实现，此前无 UI 入口。
    var positionTarget by remember { mutableStateOf<MusicInfo?>(null) }
    var positionText by remember { mutableStateOf("") }
    // 多选批量调整位置：对齐上游 MusicPositionModal.tsx:16-24 的 change_position_music_multi_title
    // 与 listAction.ts:43-51 的 handleUpdateMusicPosition。null = 单曲模式；非空 = 选中 id 快照。
    var positionBatch by remember { mutableStateOf<Set<String>?>(null) }

    // 歌曲内搜索
    val searchState = remember { androidx.compose.foundation.text.input.TextFieldState() }
    val keyword = searchState.text.toString()
    // 多选模式
    var selectMode by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    // 多选方式：false=逐项点选（原版 list_select_single），true=范围选（原版 list_select_range）。
    // 范围选下点击一行会把「锚点行 → 当前行」之间的所有歌曲一次性选中，适合长列表批量操作；
    // 这是原版多选底栏的两种模式之一，移植版此前只有逐项点选。纯 UI 层状态，不碰播放/持久化逻辑。
    var selectRange by remember { mutableStateOf(false) }
    // 范围选锚点（shownMusics 中的下标）。只有范围选会用到；单选切回时清空，
    // 避免出现「模式已切回单选、锚点却残留」导致下次进入范围选的第一击选中一大段。
    var rangeAnchor by remember { mutableStateOf<Int?>(null) }
    // 批量移动到其它列表
    var moveTargets by remember { mutableStateOf(false) }
    // 多选批量移除的二次确认：对齐原版 src/screens/Home/Views/Mylist/MusicList/listAction.ts:28-39
    // 的 handleRemove（selectedList 非空时先 confirmDialog，确认后才 removeListMusics + onCancelSelect）。
    // 批量移除不可撤销，保存选中 id 快照，避免误触直接清空所选歌曲。
    var pendingRemoveIds by remember { mutableStateOf<Set<String>?>(null) }
    // 目标列表对话框的模式：false=移动（加后从源移除），true=复制添加（只加不移除）。
    // 原版多选底栏同时提供「移动」与「添加」，移植版此前只有移动；复用同一对话框，仅切换落库行为。
    var targetModeAdd by remember { mutableStateOf(false) }
    // 列表内排序 / 去重
    var showSort by remember { mutableStateOf(false) }
    // 在线列表同步（进度弹窗）
    var showSync by remember { mutableStateOf(false) }
    // 在线列表「同步到最新」的二次确认：对齐原版 src/screens/Home/Views/Mylist/MyList/listAction.ts:81-93
    // 的 handleSync（confirmDialog 后才 syncSourceList + 成功/失败 toast）。同步会用远端歌曲整体覆盖
    // 本地列表，属于破坏性操作，写入前必须先确认。null = 无待确认列表。
    var pendingSync by remember { mutableStateOf<Playlist?>(null) }
    // 列表内歌曲加载的代次（丢弃过期回调）
    var listLoadToken by remember { mutableStateOf(0) }
    var syncCount by remember { mutableStateOf(0) }
    var toast by remember { mutableStateOf<String?>(null) }
    val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    // 单列表导出
    val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val target = lists.firstOrNull { it.id == openList } ?: return@rememberLauncherForActivityResult
        scope.launch {
            com.lingxu.music.core.repository.ListTransfer.export(appContext, uri, target.name, musics)
                .onSuccess { toast = "已导出 $it 首" }
                .onFailure { toast = "导出失败：${it.message}" }
        }
    }
    // 单列表导入
    val importLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            com.lingxu.music.core.repository.ListTransfer.read(appContext, uri)
                .onSuccess { data -> viewModel.importList(data.name, data.musics) { toast = it } }
                .onFailure { toast = "导入失败：${it.message}" }
        }
    }

    // 列表内搜索结果：对齐原版 searchListMusic（三字段包含匹配 + 模糊子序列 + 相似度排序）。
    // 改前仅 name/singer 简单 contains，专辑名搜不到、跳字输入也搜不到，且结果顺序与原版不同。
    val shownMusics = remember(musics, keyword) { searchListMusic(musics, keyword) }

    fun exitSelect() {
        selectMode = false
        selected = emptySet()
        rangeAnchor = null
        // 每次进入多选都从「单选」开始，对齐原版 MultipleModeBar 的初始 state('single')
        selectRange = false
    }

    /**
     * 多选点击：对齐原版 OnlineList/List.tsx 的 handleSelect。
     * - 单选：记录锚点（原版 prevSelectIndexRef），逐项增删；
     * - 范围选：已有锚点且已选中时，把 [锚点, 当前] 区间整体替换选中；点同一行清空；
     *   首次点击（无锚点/无选中）只选当前行并设为新锚点。
     * 用 shownMusics（搜索过滤后的可见列表）求下标，与用户看到的行序一致；
     * 搜索词变化导致锚点越界时按「无锚点」处理，不会因旧下标选错区间。
     */
    fun toggleSelect(music: MusicInfo) {
        val index = shownMusics.indexOfFirst { it.id == music.id }
        if (!selectRange) {
            // 单选：即使取消勾选也更新锚点（与原版 prevSelectIndexRef 一致），
            // 这样切到范围选后第一击就能从刚点过的位置开始圈选。
            rangeAnchor = index.takeIf { it >= 0 }
            selected = if (music.id in selected) selected - music.id else selected + music.id
            return
        }
        val anchor = rangeAnchor
        if (index >= 0 && anchor != null && anchor in shownMusics.indices && selected.isNotEmpty()) {
            if (anchor == index) {
                // 点回锚点：整体取消，与原版范围选「prevIndex == currentIndex -> newList = []」一致
                selected = emptySet()
            } else {
                val from = minOf(anchor, index)
                val to = maxOf(anchor, index)
                selected = shownMusics.subList(from, to + 1).map { it.id }.toSet()
            }
        } else {
            selected = setOf(music.id)
            rangeAnchor = index.takeIf { it >= 0 }
        }
    }

    // 系统返回键：优先退出多选 / 退出列表内层，与顶部返回箭头行为一致
    androidx.activity.compose.BackHandler(enabled = selectMode || openList != null) {
        when {
            selectMode -> exitSelect()
            openList != null -> {
                openList = null
                musics = emptyList()
                searchState.setTextAndPlaceCursorAtEnd("")
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        GlassTopBar {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.PageH, vertical = 10.dp),
            ) {
                BackIconButton(
                    onClick = {
                        when {
                            selectMode -> exitSelect()
                            openList != null -> {
                                openList = null
                                musics = emptyList()
                                searchState.setTextAndPlaceCursorAtEnd("")
                            }
                            else -> navigator.pop()
                        }
                    },
                )
                Text(
                    openList?.let { id -> lists.firstOrNull { it.id == id }?.name } ?: "我的列表",
                    fontSize = MiuixTheme.textStyles.title1.fontSize,
                    // 超长自定义列表名单行省略，避免换行把顶栏撑高、挤掉右侧「新建/导入/排序」按钮。
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    // 顶栏主标题补 heading() 读屏语义（同第162轮 TopBarTitle / 第164轮音源页分区标题）：
                    // 我的列表页顶栏为手写 Text、未走共享 TopBarTitle，读屏无法标题导航定位本页主标题。
                    // 纯语义标注，字号/省略/weight/padding/布局/动效一律不变。
                    modifier = Modifier.weight(1f).padding(start = 12.dp).semantics { heading() },
                )
                if (openList == null) {
                    Button(onClick = { showCreate = true }) { Text("新建") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = { importLauncher.launch(arrayOf("application/json")) }) { Text("导入") }
                } else {
                    Button(onClick = { showSort = true }) { Text("排序") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = { if (selectMode) exitSelect() else selectMode = true }) {
                        Text(if (selectMode) "完成" else "多选")
                    }
                }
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
        // 列表滚动上报，供迷你播放条自动隐藏（设置项 common.autoHidePlayBar）
        // 滚动位置记忆（原版 list.isSaveScrollLocation）：我的列表用固定 key
        val saveScroll = LocalSaveScrollLocation.current
        val listState = rememberSavedLazyListState(if (saveScroll) "myLists" else null)
        com.lingxu.music.ui.components.ReportScrollForMiniBar(listState)

        if (openList == null) {
            ListOfLists(
                lists = lists,
                listState = listState,
                onOpen = { list ->
                    openList = list.id
                    searchState.setTextAndPlaceCursorAtEnd("")
                    // 代次：快速返回再进另一个列表时，先发的响应会被丢弃，避免显示上一个列表的歌
                    val token = ++listLoadToken
                    viewModel.loadMusics(list.id) { loaded ->
                        if (token == listLoadToken) musics = loaded
                    }
                },
                onRename = { renaming = it },
                onDelete = { scope.launch { viewModel.remove(it.id) } },
            )
        } else {
            val listId = openList!!
            // 搜索词变化时管理滚动位置：进入搜索态瞬时回到结果顶部（就地过滤若沿用旧位置，
            // 用户会看到结果中段甚至空白）；清空搜索后恢复到搜索前的位置，保留用户在长列表
            // 中的阅读进度——此前清空后停在过滤结果的顶部，等于丢失了原来的浏览位置。
            // 恢复点只在「非搜索态」持续记录（此时列表是完整的，位置可信）；搜索态不更新，
            // 清空瞬间用已保存的恢复点还原，避免被过滤结果的顶部位置覆盖。
            // 瞬时定位（非 animateScrollToItem）避免逐帧滚动与过滤重排叠加抖动；减弱动效
            // 设置下同样无动画，天然一致。
            var preSearchScroll by remember { mutableStateOf<Pair<Int, Int>?>(null) }
            var previousKeyword by remember { mutableStateOf("") }
            androidx.compose.runtime.LaunchedEffect(keyword) {
                if (keyword.isBlank()) {
                    if (previousKeyword.isNotBlank()) {
                        // 刚从搜索态清空：用搜索前保存的位置还原，不覆盖恢复点
                        preSearchScroll?.let { (index, offset) ->
                            listState.scrollToItem(index, offset)
                        }
                    } else {
                        // 一直处于非搜索态：持续记录完整列表的当前位置作为恢复点
                        preSearchScroll = listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
                    }
                } else {
                    // 进入/更新搜索态：瞬时回顶，不更新恢复点
                    listState.scrollToItem(0)
                }
                previousKeyword = keyword
            }
            // 搜索框（列表内搜索）
            if (musics.isNotEmpty()) {
                TextField(
                    state = searchState,
                    label = "在此列表内搜索",
                    useLabelAsPlaceholder = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.size(8.dp))
            }

            // 列表内搜索无匹配/列表空时提前收口：此前这里只画一个不占剩余空间的 EmptyHint，
            // 随后仍渲染一个空的 LazyColumn(weight(1f)) 抢占剩余空间——空态被挤在搜索框正下方、
            // 下方留一大片空白，与「我喜欢」页（第 136 轮）、播放队列页（第 137 轮）搜索无匹配
            // 观感不一致。对齐两页同款写法：EmptyHint 用 weight(1f) 居中承接剩余空间、跳过空列表。
            // 与那两页不同的是本页空态之后还有多选操作栏，故用 if/else 只跳过 LazyColumn 而非
            // return@Column——多选底栏仍需常驻供退出/取消全选。不改过滤算法/播放数据/ViewModel/
            // 滚动位置记忆/多选底栏/路由/音源协议，纯 UI 分支调整；weight 位于 ColumnScope 内。
            if (shownMusics.isEmpty()) {
                EmptyHint(
                    icon = MiuixIcons.Favorites,
                    text = if (musics.isEmpty()) "这个列表还没有歌曲" else "没有匹配的歌曲",
                    modifier = Modifier.weight(1f),
                )
            } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
            ) {
                items(shownMusics, key = { it.id }) { music ->
                    val checked = music.id in selected
                    GlassSurface(
                        modifier = animateListItem().fillMaxWidth().padding(vertical = Dimens.ItemGap),
                        onClick = {
                            if (selectMode) {
                                toggleSelect(music)
                            } else {
                                viewModel.play(musics, music)
                            }
                        },
                        // 多选态下不弹菜单：否则长按与多选点击语义冲突
                        onLongClick = if (selectMode) null else ({ actionTarget = music }),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                            val isCurrent = !selectMode && music.id == currentPlayingId
                            if (isCurrent) {
                                // 当前曲目：三条律动音柱（暂停时静帧），与播放队列页一致；
                                // 多选态下让位给选中/未选中图标，避免语义冲突。
                                PlayingIndicator(
                                    playing = isCurrentlyPlaying,
                                    modifier = Modifier.size(28.dp),
                                )
                            } else {
                                Icon(
                                    if (selectMode) {
                                        if (checked) MiuixIcons.Favorites else MiuixIcons.Play
                                    } else {
                                        MiuixIcons.Play
                                    },
                                    // 多选态下选中/未选中此前只靠颜色与图标区分，读屏用户无法感知
                                    contentDescription = if (selectMode) (if (checked) "已选中" else "未选中") else null,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        music.name,
                                        fontSize = MiuixTheme.textStyles.main.fontSize,
                                        color = if (isCurrent) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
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
                            if (!selectMode) {
                                Box(
                                    Modifier
                                        // 热区复用全站无障碍最小目标 token（原硬编码 48.dp），零视觉变化。
                                        .size(Dimens.TouchTarget)
                                        .deletePressClickable {
                                            scope.launch {
                                                viewModel.removeMusic(listId, music.id)
                                                musics = musics.filterNot { it.id == music.id }
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        MiuixIcons.Delete,
                                        contentDescription = "移除",
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                // 行尾独立「更多」按钮：对齐原版 Mylist/MusicList/ListItem.tsx 的
                                // dots-vertical，单击直达与长按相同的 SongActionMenu（读屏可发现、
                                // 新用户无需猜长按手势）。复用共享 MoreActionIcon：48dp 热区 +
                                // 按压缩放 + Role.Button + 读屏描述 + 减弱动效静帧；与搜索/歌单/
                                // 榜单页逐页对齐路线一致。保留原一键移除入口不破坏现有功能，
                                // 删除在前、「更多」置最右（与原版行尾位置一致）。
                                MoreActionIcon(onClick = { actionTarget = music })
                            }
                        }
                    }
                }
            }
            }

            // 多选操作栏：进入/退出多选时淡入并展开，避免底栏突然把列表顶短一截；
            // 窄屏 + 大字号下 4 个按钮会挤出屏幕，横向可滚动保证「移除」始终可达。
            // 减弱动效时淡入与展开都瞬时到位，避免高度变化干扰前庭敏感用户。
            AnimatedVisibility(
                visible = selectMode,
                enter = fadeIn(tween(if (reduceMotion) 0 else 160)) +
                    expandVertically(tween(if (reduceMotion) 0 else 200)),
                exit = fadeOut(tween(if (reduceMotion) 0 else 120)) +
                    shrinkVertically(tween(if (reduceMotion) 0 else 160)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 8.dp),
                ) {
                    // 原版多选底栏提供「单选 / 范围选」两种模式（list_select_single / list_select_range），
                    // 移植版此前只有逐项点选。这里用全站公共 FilterChip 承载模式切换：
                    // 选中态主色淡底 + 按压缩放 + Role.Tab 读屏 + 减弱动效静帧，与搜索页/播放页 chip 同语言。
                    FilterChip(
                        label = "单选",
                        selected = !selectRange,
                        onClick = {
                            if (selectRange) {
                                selectRange = false
                                rangeAnchor = null
                            }
                        },
                        horizontalPadding = 10,
                    )
                    Spacer(Modifier.size(6.dp))
                    FilterChip(
                        label = "范围选",
                        selected = selectRange,
                        onClick = {
                            if (!selectRange) {
                                selectRange = true
                                rangeAnchor = null
                            }
                        },
                        horizontalPadding = 10,
                    )
                    Spacer(Modifier.size(8.dp))
                    // 批量操作按钮统一为 TextActionButton：48dp 热区 + 按压缩放 + Role.Button
                    // + 减弱动效静帧，与设置页/播放页/搜索页弹窗语言一致（原为裸 Button）。
                    // 全选按钮文案对齐上游 MultipleModeBar.tsx:127 的 isSelectAll 二元切换：
                    // list_select_all「全选」/ list_select_unall「反选」。上游在「已全选」态显示
                    // 「反选」（英文 Select none，语义即取消当前全选），点击 onSelectAll(false)
                    // 清空选择；移植版下方 onClick 在 selected.size==shownMusics.size 时置 emptySet()
                    // 与上游 handleSelectAll 的 !isSelectAll 分支逐字等价，仅文案此前写作「取消全选」，
                    // 本轮对齐为上游用词「反选」。逻辑/热区/动效一律不变。
                    TextActionButton(
                        text = if (selected.size == shownMusics.size) "反选" else "全选",
                        onClick = {
                            selected = if (selected.size == shownMusics.size) emptySet()
                            else shownMusics.map { it.id }.toSet()
                            // 全选/取消全选后锚点失去意义，清掉，避免下次范围选第一击误圈
                            rangeAnchor = null
                        },
                    )
                    Spacer(Modifier.size(8.dp))
                    TextActionButton(
                        text = "播放(${selected.size})",
                        onClick = {
                            val queue = shownMusics.filter { it.id in selected }
                            if (queue.isNotEmpty()) viewModel.play(queue, queue.first())
                        },
                    )
                    Spacer(Modifier.size(8.dp))
                    TextActionButton(
                        text = "添加",
                        onClick = { if (selected.isNotEmpty()) { targetModeAdd = true; moveTargets = true } },
                    )
                    Spacer(Modifier.size(8.dp))
                    TextActionButton(
                        text = "移动",
                        onClick = { if (selected.isNotEmpty()) { targetModeAdd = false; moveTargets = true } },
                    )
                    Spacer(Modifier.size(8.dp))
                    // 多选批量调整位置：对齐上游 MusicPositionModal 的 Title（selectedList 非空时
                    // 显示「将已选的 {num} 首歌曲的位置调整到」）与 handleUpdateMusicPosition。
                    // 复制选中 id 快照，避免弹窗期间选中集合变化造成错位；沿用单曲的 GlassDialog 与输入校验。
                    TextActionButton(
                        text = "调整位置",
                        onClick = {
                            if (selected.isNotEmpty()) {
                                positionBatch = selected
                                positionTarget = shownMusics.firstOrNull { it.id in selected }
                                positionText = ""
                            }
                        },
                    )
                    Spacer(Modifier.size(8.dp))
                    TextActionButton(
                        text = "移除",
                        onClick = {
                            // 对齐上游 handleRemove：多选移除先二次确认，确认后才落库并退出多选；
                            // 取消或点外部时保持多选态与选中集合，方便继续操作。
                            if (selected.isNotEmpty()) pendingRemoveIds = selected
                        },
                    )
                }
            }
        }
        }
    }

    // 长按弹出的歌曲操作菜单（播放走与点击同一条 viewModel.play，队列为本列表）
    actionTarget?.let { music ->
        com.lingxu.music.ui.components.SongActionMenu(
            music = music,
            onPlay = { viewModel.play(musics, music) },
            onDismiss = { actionTarget = null },
            onChangePosition = {
                // 菜单在 SongActionMenu 内部已延迟关闭，这里只设置目标并打开输入框
                positionTarget = music
                positionText = (musics.indexOfFirst { it.id == music.id } + 1).toString()
            },
            onMove = {
                // 单曲「移动到其它列表」（对齐原版 MusicList/ListMenu 的 move_to）。
                // 菜单在 SongActionMenu 内部已延迟关闭：这里只选中当前这首、设为「移动」模式，
                // 复用底部多选已有的「移动到」对话框（targetLists 已排除当前列表）。
                // 关键：不置 selectMode=true，避免单曲移动误显示多选底栏；对话框完成后
                // exitSelect() 会把 selected 清空、selectMode 复位，无残留状态。
                selected = setOf(music.id)
                targetModeAdd = false
                moveTargets = true
            },
        )
    }

    if (showCreate) {
        GlassDialog(onDismissRequest = { showCreate = false; newName = "" }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("新建列表", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("列表名称") },
                    singleLine = true,
                )
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { showCreate = false; newName = "" }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        val trimmed = newName.trim()
                        if (trimmed.isNotBlank()) {
                            // 对齐原版 CreateUserList：同名先二次确认，确认后才创建；
                            // 非同名保持原路径（直接创建），老用户零突变。名字比较用 trim 后结果，
                            // 与写入仓库的值一致（仓库 create 不再自行 trim）。
                            if (lists.any { it.name == trimmed }) {
                                pendingCreateName = trimmed
                            } else {
                                viewModel.create(trimmed)
                            }
                        }
                        newName = ""
                        showCreate = false
                    }) { Text("创建") }
                }
            }
        }
    }

    // 同名确认弹窗（对齐原版 CreateUserList.tsx 的 confirmDialog + list_duplicate_tip）。
    // 位于新建弹窗之后：点「创建」时先关 showCreate 再置 pendingCreateName，避免两层 Dialog 叠加。
    // 复用全站 GlassDialog/Button 视觉语言，文案沿用上游 zh-cn「已存在同名列表，是否继续创建？」。
    pendingCreateName?.let { name ->
        GlassDialog(onDismissRequest = { pendingCreateName = null }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("同名列表", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                Text("已存在同名列表「${name}」，是否继续创建？", fontSize = MiuixTheme.textStyles.body1.fontSize)
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { pendingCreateName = null }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        viewModel.create(name)
                        pendingCreateName = null
                    }) { Text("继续创建") }
                }
            }
        }
    }

    renaming?.let { list ->
        var name by remember(list.id) { mutableStateOf(list.name) }
        GlassDialog(onDismissRequest = { renaming = null }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("重命名", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                )
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { renaming = null }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        if (name.isNotBlank()) viewModel.rename(list.id, name.trim())
                        renaming = null
                    }) { Text("保存") }
                }
            }
        }
    }

    if (showSort) {
        data class SortOption(val label: String, val key: String, val desc: Boolean)
        // 对齐原版 ListMusicSort 的 fieldNames = ['name','singer','album','time','source']，
        // 每个字段都支持 up/down 两向（random 单独一项）。此前移植版「专辑」只有升序、
        // 且完全没有「音源」字段，用户无法按来源分组整理本地列表。这里补齐
        // 「专辑 降序」「音源 升序/降序」三项，与既有选项同构、零新依赖、不改持久化逻辑。
        val options = listOf(
            SortOption("歌曲名 升序", "name", false),
            SortOption("歌曲名 降序", "name", true),
            SortOption("歌手 升序", "singer", false),
            SortOption("歌手 降序", "singer", true),
            SortOption("专辑 升序", "album", false),
            SortOption("专辑 降序", "album", true),
            SortOption("音源 升序", "source", false),
            SortOption("音源 降序", "source", true),
            SortOption("时长 升序", "interval", false),
            SortOption("时长 降序", "interval", true),
            SortOption("随机打乱", "random", false),
        )
        GlassDialog(onDismissRequest = { showSort = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("列表操作", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                val currentList = lists.firstOrNull { it.id == openList }
                if (currentList?.sourceListId != null) {
                    Text(
                        "同步到最新",
                        color = MiuixTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .dialogOptionClickable {
                                val target = currentList
                                // 两阶段关闭：先关「列表操作」菜单，等 GlassDialog 退出动画走完再弹确认框，
                                // 避免两层遮罩叠加与闪烁（与 pendingRemoveIds 同构，150ms > 120ms 退出动画）。
                                showSort = false
                                scope.launch {
                                    kotlinx.coroutines.delay(150)
                                    pendingSync = target
                                }
                            }
                            // 纯文字选项热区补到约 48dp（可达性下限），字号与视觉不变
                            .padding(vertical = 14.dp),
                    )
                    Spacer(Modifier.size(4.dp))
                }
                options.forEach { opt ->
                    Text(
                        opt.label,
                        modifier = Modifier
                            .fillMaxWidth()
                            .dialogOptionClickable {
                                val sorted = when (opt.key) {
                                    "name" -> musics.sortedBy { it.name }
                                    "singer" -> musics.sortedBy { it.singer }
                                    "album" -> musics.sortedBy { it.meta.albumName }
                                    // 音源按原始 source id 排序（与原版 sortListMusicInfo 的
                                    // a[fieldName].localeCompare 一致）；降序由下方 reversed 统一处理。
                                    "source" -> musics.sortedBy { it.source }
                                    "interval" -> musics.sortedBy { parseIntervalSeconds(it.interval) }
                                    else -> musics.shuffled()
                                }.let { if (opt.desc) it.reversed() else it }
                                musics = sorted
                                scope.launch { viewModel.setMusics(openList!!, sorted) }
                                showSort = false
                            }
                            // 排序选项热区补到约 48dp（可达性下限），字号与视觉不变
                            .padding(vertical = 14.dp),
                    )
                }
                Spacer(Modifier.size(8.dp))
                Text(
                    "导出此歌单",
                    modifier = Modifier
                        .fillMaxWidth()
                        .dialogOptionClickable {
                            val target = lists.firstOrNull { it.id == openList }
                            showSort = false
                            // 列表名可以直接含路径分隔符，导出前净化（原版 utils.filterFileName）
                            if (target != null) exportLauncher.launch("${sanitizeFileName(target.name)}.json")
                        }
                        // 热区补到约 48dp（可达性下限），字号与视觉不变
                        .padding(vertical = 14.dp),
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    "去除重复歌曲",
                    color = MiuixTheme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .dialogOptionClickable {
                            // 同名同歌手视为重复，保留首次出现
                            val seen = mutableSetOf<String>()
                            val deduped = musics.filter { seen.add("${it.name}\u0000${it.singer}") }
                            if (deduped.size != musics.size) {
                                musics = deduped
                                scope.launch { viewModel.setMusics(openList!!, deduped) }
                            }
                            showSort = false
                        }
                        // 热区补到约 48dp（可达性下限），字号与视觉不变
                        .padding(vertical = 14.dp),
                )
            }
        }
    }

    // 调整位置输入框（对齐原版 MusicPositionModal）：输入 1 起的序号，校验后写入。
    // 单曲模式标题逐字对齐上游 zh-cn.json change_position_music_title「将「{name}」的位置调整到」，
    // 输入框 placeholder 对齐 change_position_tip「请输入新的位置」；多选批量模式对齐
    // change_position_music_multi_title「将已选的 {num} 首歌曲的位置调整到」，
    // 选中歌曲按原相对顺序整体插入到目标序号。
    positionTarget?.let { target ->
        val batch = positionBatch
        val num = positionText.toIntOrNull()
        val inRange = num != null && num in 1..musics.size
        fun closePositionDialog() {
            positionTarget = null
            positionBatch = null
            positionText = ""
            actionTarget = null
        }
        GlassDialog(onDismissRequest = { closePositionDialog() }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text(
                    if (batch != null) "将已选的 ${batch.size} 首歌曲的位置调整到"
                    else "将「${target.name}」的位置调整到",
                    fontSize = MiuixTheme.textStyles.title1.fontSize,
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    if (batch != null) "所选 ${batch.size} 首歌曲将按原顺序整体插入，共 ${musics.size} 首"
                    else "当前第 ${musics.indexOfFirst { it.id == target.id } + 1} 首，共 ${musics.size} 首",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(12.dp))
                OutlinedTextField(
                    value = positionText,
                    onValueChange = { positionText = it },
                    placeholder = { Text("请输入新的位置") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                    ),
                )
                if (positionText.isNotEmpty() && !inRange) {
                    Spacer(Modifier.size(4.dp))
                    Text(
                        "请输入 1 ~ ${musics.size} 之间的序号",
                        fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                        color = MiuixTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { closePositionDialog() }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(
                        enabled = inRange,
                        onClick = {
                            val listId = openList
                            val targetNum = num
                            if (listId != null && targetNum != null && targetNum in 1..musics.size) {
                                if (batch != null) {
                                    viewModel.moveMusics(listId, batch, targetNum - 1) { refreshed ->
                                        musics = refreshed
                                        exitSelect()
                                        toast = "已将 ${batch.size} 首歌曲移到第 $targetNum 首"
                                    }
                                } else {
                                    viewModel.moveMusic(listId, target.id, targetNum - 1) { refreshed ->
                                        musics = refreshed
                                        toast = "已将「${target.name}」移到第 $targetNum 首"
                                    }
                                }
                                closePositionDialog()
                            }
                        },
                    ) { Text("确定") }
                }
            }
        }
    }

    if (showSync) {
        GlassDialog(onDismissRequest = {
            // 弱网下逐页拉取可能很久，必须能让用户取消（否则连返回键都被 Dialog 吃掉）
            viewModel.cancelSync()
            showSync = false
            syncCount = 0
            toast = "已取消同步"
        }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                // 弹窗标题居中 + heading 读屏语义（同第 216 轮检查更新弹窗）：
                // 标题与按钮对齐同一视觉中轴，弱网长等待时层次更清楚。
                Text(
                    "正在同步",
                    fontSize = MiuixTheme.textStyles.title1.fontSize,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().semantics { heading() },
                )
                // 复用全站统一的三点呼吸加载动效（LoadingHint，仅 alpha 合成层、不触发布局）：
                // 此前同步弹窗只有静态「正在同步」+ 数字，弱网逐页拉取时与卡死难以区分；
                // 与检查更新弹窗、歌单/榜单加载态共享同一动效语言。verticalPadding=12.dp
                // 适配紧凑弹窗；LocalReduceMotion 开启时三点等亮静帧、不启动无限动画。
                // 进度数字仍由 LoadingHint 内 Text 的 LiveRegion.Polite 礼貌播报，读屏行为不变。
                LoadingHint(
                    text = "已拉取 $syncCount 首…",
                    verticalPadding = 12.dp,
                )
                Spacer(Modifier.size(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = {
                        viewModel.cancelSync()
                        showSync = false
                        syncCount = 0
                        toast = "已取消同步"
                    }) { Text("取消同步") }
                }
            }
        }
    }

    if (toast != null) {
        GlassDialog(onDismissRequest = { toast = null }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text(toast!!, fontSize = MiuixTheme.textStyles.body1.fontSize)
                Spacer(Modifier.size(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { toast = null }) { Text("好") }
                }
            }
        }
    }

    if (moveTargets) {
        val targetLists = lists.filter { it.id != openList }
        GlassDialog(onDismissRequest = { moveTargets = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                // 逐字对齐上游官方 i18n 与目标列表弹窗标题：
                // - 多选：MusicMultiAddModal/Title.tsx:14 → list_multi_add_title_first_add/move
                //   「添加/移动已选的」+ 数量 + list_multi_add_title_last「首歌曲到...」
                // - 单曲移动：MusicAddModal/Title.tsx:14 → list_add_title_first_move「移动」
                //   + 歌名 + list_add_title_last「到...」
                // 数量/歌名用主题主色强调（原版 c-primary-font），标题居中、限 2 行省略，
                // 避免超长歌名把弹窗撑出屏幕；字号/动效/交互逻辑一律不变。
                val singleTargetName = musics.firstOrNull { it.id == selected.singleOrNull() }?.name
                val isSingleMove = !selectMode && singleTargetName != null
                val actionLabel = if (targetModeAdd) "添加" else "移动"
                val targetTitle = buildAnnotatedString {
                    append(if (isSingleMove) "$actionLabel " else "$actionLabel 已选的 ")
                    withStyle(SpanStyle(color = MiuixTheme.colorScheme.primary)) {
                        append(if (isSingleMove) singleTargetName.orEmpty() else "${selected.size}")
                    }
                    append(if (isSingleMove) " 到..." else " 首歌曲到...")
                }
                Text(
                    targetTitle,
                    fontSize = MiuixTheme.textStyles.title1.fontSize,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.size(12.dp))
                if (targetLists.isEmpty()) {
                    Text("没有其它列表")
                } else {
                    targetLists.forEach { target ->
                        Text(
                            target.name,
                            // 列表名用户可自定义、长度不可控：单行省略，避免超长名字撑高
                            // 选项行、把对话框顶出屏幕（与收藏页「加入列表」对话框一致）。
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .dialogOptionClickable {
                                    val moved = musics.filter { it.id in selected }
                                    val moveCount = moved.size
                                    val targetName = target.name
                                    scope.launch {
                                        if (targetModeAdd) {
                                            // 复制模式：只写入目标列表，源列表歌曲保留
                                            viewModel.addMusics(target.id, moved)
                                            moveTargets = false
                                            exitSelect()
                                            // 对齐原版 MusicMultiAddModal：操作完成后 toast 反馈成功与数量，
                                            // 原版从「静默关窗」变为明确告知，消除「是否已写入」的不确定感。
                                            toast = "已添加 $moveCount 首到「$targetName」"
                                        } else {
                                            // 跨列表移动是「写入目标 + 移除来源」两步，此前 ViewModel 用
                                            // runCatching 吞掉异常，UI 无论成败都报「已移动」并退出多选，
                                            // 失败时用户既看不到错误也丢失了选中态。对齐上游
                                            // src/components/MusicAddModal/MusicAddModal.tsx:61-63 与
                                            // MusicMultiAddModal.tsx:61 的 list_edit_action_tip_move_failed
                                            // 「移动失败」：仅在两步全部成功时移除源歌曲并提示成功；失败只提示
                                            // 错误、保留多选，方便用户重试。仓库与持久化逻辑不变。
                                            viewModel.moveMusics(openList!!, target.id, moved) { ok ->
                                                moveTargets = false
                                                if (ok) {
                                                    musics = musics.filterNot { it.id in selected }
                                                    exitSelect()
                                                    toast = "已移动 $moveCount 首到「$targetName」"
                                                } else {
                                                    toast = "移动失败"
                                                }
                                            }
                                        }
                                    }
                                }
                                // 目标列表项热区补到约 48dp（可达性下限），字号与视觉不变
                                .padding(vertical = 14.dp),
                        )
                    }
                }
            }
        }
    }

    // 多选批量移除确认弹窗：对齐上游 listAction.ts:31 的 confirmDialog，
    // 消息 list_remove_music_multi_tip「你真的想要移除所选的 {num} 首歌曲吗？」
    // / zh-tw「你真的想要移除所選的 {num} 首歌曲嗎？」/ en-us「Do you really want to remove
    // the selected {num} songs?」三语一致；确认按钮 list_remove_tip_button「是的，没错」。
    // 取消沿用移植版全站统一「取消」（上游 dialog_cancel 为「我不」，语义等价）。
    pendingRemoveIds?.let { ids ->
        GlassDialog(onDismissRequest = { pendingRemoveIds = null }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("移除歌曲", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                Text("你真的想要移除所选的 ${ids.size} 首歌曲吗？", fontSize = MiuixTheme.textStyles.body1.fontSize)
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { pendingRemoveIds = null }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        openList?.let { currentListId ->
                            scope.launch {
                                viewModel.removeMusics(currentListId, ids.toList())
                                musics = musics.filterNot { it.id in ids }
                                exitSelect()
                                pendingRemoveIds = null
                            }
                        }
                    }) { Text("是的，没错") }
                }
            }
        }
    }

    // 在线列表「同步到最新」二次确认弹窗：对齐上游 handleSync 的 confirmDialog，
    // 正文逐字对齐 zh-cn.json list_sync_confirm_tip「这将会把「{name}」内的歌曲替换成在线列表的歌曲，
    // 你确认要更新吗？」（zh-tw / en-us 三语一致），确认按钮 list_remove_tip_button「是的，没错」，
    // 取消沿用移植版全站统一「取消」（上游 dialog_cancel 为「我不」，语义等价）。
    // 复用 GlassDialog：淡入/缩放进出、MotionFastMs、LocalReduceMotion 静帧降级、深浅主题与
    // 48dp 按钮热区全部沿用；确认后才执行原 viewModel.syncList 与进度弹窗，零行为变化。
    pendingSync?.let { target ->
        GlassDialog(onDismissRequest = { pendingSync = null }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("同步到最新", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                Text(
                    "这将会把「${target.name}」内的歌曲替换成在线列表的歌曲，你确认要更新吗？",
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                )
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { pendingSync = null }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        pendingSync = null
                        showSync = true
                        viewModel.syncList(
                            target,
                            onProgress = { syncCount = it },
                            onDone = {
                                showSync = false
                                syncCount = 0
                                toast = it
                                viewModel.loadMusics(target.id) { musics = it }
                            },
                        )
                    }) { Text("是的，没错") }
                }
            }
        }
    }
}

/** 列表清单（未进入某个列表时） */
@Composable
private fun androidx.compose.foundation.layout.ColumnScope.ListOfLists(
    lists: List<Playlist>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onOpen: (Playlist) -> Unit,
    onRename: (Playlist) -> Unit,
    onDelete: (Playlist) -> Unit,
) {
    if (lists.isEmpty()) {
        // 与列表内空态、收藏页统一视觉语言：复用 EmptyHint（含入场淡入与减弱动效降级）
        EmptyHint(icon = MiuixIcons.Favorites, text = "还没有列表，点右上角「新建」或去歌单广场收藏")
        return
    }
    // 长按重命名此前无任何提示，用户无从发现（与音源页「长按音源可删除」同类）
    Text(
        "长按列表可重命名",
        fontSize = MiuixTheme.textStyles.footnote1.fontSize,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        modifier = Modifier.padding(start = 4.dp),
    )
    Spacer(Modifier.size(4.dp))
    LazyColumn(
        state = listState,
    ) {
        items(lists, key = { it.id }) { list ->
            GlassSurface(
                modifier = animateListItem().fillMaxWidth().padding(vertical = Dimens.ItemGap),
                onClick = { onOpen(list) },
                onLongClick = { onRename(list) },
                // 我的列表长按是「重命名列表」，非歌曲操作，读屏需如实播报。
                onLongClickLabel = "重命名列表",
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                    Icon(
                        if (list.sourceListId != null) MiuixIcons.Favorites else MiuixIcons.Play,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(
                            list.name,
                            fontSize = MiuixTheme.textStyles.main.fontSize,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            if (list.sourceListId != null) "在线列表 · ${list.source}" else "本地列表",
                            fontSize = MiuixTheme.textStyles.body2.fontSize,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        Modifier
                            // 热区复用全站无障碍最小目标 token（原硬编码 48.dp），零视觉变化。
                            .size(Dimens.TouchTarget)
                            .deletePressClickable { onDelete(list) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            MiuixIcons.Delete,
                            contentDescription = "删除",
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }
    }
}

/** 去掉文件名里非法/危险的字符（对应原版 utils.filterFileName） */
private fun sanitizeFileName(name: String): String =
    name.replace(Regex("[\\\\/:*?\"<>|\\u0000-\\u001f]"), "_")
        .trim()
        .takeIf { it.isNotBlank() } ?: "歌单"

class MyListsViewModel : ViewModel() {
    val lists = LxApp.app.myListsRepository.lists

    fun loadMusics(listId: String, onResult: (List<MusicInfo>) -> Unit) {
        viewModelScope.launch { runCatching { LxApp.app.myListsRepository.getMusics(listId) }.onSuccess(onResult) }
    }

    /** 取消正在进行的在线列表同步（弱网下逐页拉取可能很久） */
    fun cancelSync() {
        syncJob?.cancel()
        syncJob = null
    }

    private var syncJob: kotlinx.coroutines.Job? = null

    fun create(name: String) {
        viewModelScope.launch { runCatching { LxApp.app.myListsRepository.create(name) } }
    }

    fun rename(id: String, name: String) {
        viewModelScope.launch { runCatching { LxApp.app.myListsRepository.rename(id, name) } }
    }

    fun remove(id: String) {
        viewModelScope.launch { runCatching { LxApp.app.myListsRepository.remove(id) } }
    }

    fun removeMusic(listId: String, musicId: String) {
        viewModelScope.launch { runCatching { LxApp.app.myListsRepository.removeMusics(listId, listOf(musicId)) } }
    }

    fun removeMusics(listId: String, musicIds: List<String>) {
        viewModelScope.launch { runCatching { LxApp.app.myListsRepository.removeMusics(listId, musicIds) } }
    }

    /** 覆盖写入整个列表（排序/去重后使用） */
    fun setMusics(listId: String, musics: List<MusicInfo>) {
        viewModelScope.launch { runCatching { LxApp.app.myListsRepository.saveMusics(listId, musics) } }
    }

    /**
     * 调整单曲在列表中的位置（对齐原版 updateListMusicPosition）。
     * [position] 为 0 起目标下标；仓库 moveMusic 内部已做边界钳制与落盘。
     * 完成后回调刷新 UI 列表，让顺序与磁盘一致。
     */
    fun moveMusic(listId: String, musicId: String, position: Int, onDone: (List<MusicInfo>) -> Unit) {
        viewModelScope.launch {
            val ok = runCatching { LxApp.app.myListsRepository.moveMusic(listId, musicId, position) }.isSuccess
            if (ok) runCatching { LxApp.app.myListsRepository.getMusics(listId) }.onSuccess(onDone)
        }
    }

    /** 多选批量调整位置（对齐上游 handleUpdateMusicPosition → updateListMusicPosition） */
    fun moveMusics(listId: String, ids: Set<String>, position: Int, onDone: (List<MusicInfo>) -> Unit) {
        viewModelScope.launch {
            val ok = runCatching { LxApp.app.myListsRepository.moveMusics(listId, ids, position) }.isSuccess
            if (ok) runCatching { LxApp.app.myListsRepository.getMusics(listId) }.onSuccess(onDone)
        }
    }

    /** 导入单个歌单（新建一个本地列表并写入歌曲） */
    fun importList(name: String, musics: List<MusicInfo>, onDone: (String) -> Unit) {
        viewModelScope.launch {
            // 按 id 过滤空条目与重复项（导入的重复 id 会让列表页 LazyColumn 因重复 key 崩溃）
            val cleaned = com.lingxu.music.core.repository.ListTransfer.filterMusicList(musics)
            runCatching {
                val list = LxApp.app.myListsRepository.create(name.ifBlank { "导入的歌单" })
                LxApp.app.myListsRepository.addMusics(list.id, cleaned)
            }.onSuccess { onDone("已导入 ${cleaned.size} 首") }
                .onFailure { e ->
                    // 序列化异常对使用者毫无意义，翻译成人话
                    val msg = if (e is IllegalArgumentException) {
                        "导入失败：文件不是有效的歌单数据"
                    } else {
                        "导入失败：${e.message}"
                    }
                    onDone(msg)
                }
        }
    }

    /**
     * 同步在线列表（对应原版 core/syncSourceList.ts）：逐页拉全远端后覆盖本地。
     * @param onProgress 已拉取数量
     * @param onDone 完成回调（结果描述）
     */
    fun syncList(list: Playlist, onProgress: (Int) -> Unit, onDone: (String) -> Unit) {
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            val source = list.source
            val sourceListId = list.sourceListId
            if (source == null || sourceListId == null) {
                onDone("该列表不是在线列表")
                return@launch
            }
            try {
                val collected = LxApp.app.myListsRepository.pullOnlineMusics(
                    source = source,
                    sourceListId = sourceListId,
                    onProgress = { onProgress(it) },
                )
                LxApp.app.myListsRepository.overwriteOnlineMusics(list.id, collected)
                // 成功 toast 对齐上游 zh-cn.json list_update_success「「{name}」更新成功」
                onDone("「${list.name}」更新成功")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                // 失败 toast 对齐上游 list_update_error「「{name}」更新失败」；具体原因写入运行日志便于排查
                com.lingxu.music.core.system.AppLog.append("error", "更新在线列表「${list.name}」失败：${e.message}")
                onDone("「${list.name}」更新失败")
            }
        }
    }

    /** 把若干首歌从 fromId 移到 toId，回调返回两步是否全部成功（供 UI 反馈「移动失败」） */
    fun moveMusics(fromId: String, toId: String, musics: List<MusicInfo>, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = runCatching {
                val repo = LxApp.app.myListsRepository
                repo.addMusics(toId, musics)
                repo.removeMusics(fromId, musics.map { it.id })
            }.isSuccess
            onDone(ok)
        }
    }

    /**
     * 把若干首歌复制添加到 toId（原版多选「添加」，不改动源列表）。
     * repository.addMusics 内部已按 id 去重，无需调用方再过滤。
     */
    fun addMusics(toId: String, musics: List<MusicInfo>) {
        viewModelScope.launch {
            runCatching { LxApp.app.myListsRepository.addMusics(toId, musics) }
        }
    }

    fun play(queue: List<MusicInfo>, music: MusicInfo) {
        viewModelScope.launch {
            runCatching {
                val index = queue.indexOfFirst { it.id == music.id }.coerceAtLeast(0)
                // URL 由 playQueue 按需解析
                LxApp.app.playerRepository.playQueue(queue, index)
            }
        }
    }
}

/**
 * 列表内搜索：对齐上游 `Mylist/MusicList/listAction.ts:76-113` 的 `searchListMusic`。
 * 1. 歌名 / 歌手 / 专辑名 包含匹配，按该优先级分组（保持列表内原顺序，Set 去重）；
 * 2. 其余歌曲用「字符按顺序出现」的子序列模糊匹配，按编辑距离相似度降序；
 * 3. 纯函数、不改入参；关键词为空时原样返回（调用点已 remember 缓存）。
 *
 * 与改前的差别：改前只搜歌名/歌手且不支持跳字输入，专辑名搜不到、结果顺序也与原版不同。
 * 不触碰 ViewModel / 播放 / 持久化，只是把过滤结果换成与原版一致的实现。
 */
private fun searchListMusic(list: List<MusicInfo>, text: String): List<MusicInfo> {
    val keyword = text.trim()
    if (keyword.isEmpty()) return list
    val needle = keyword.lowercase()
    val nameHits = LinkedHashSet<MusicInfo>()
    val singerHits = LinkedHashSet<MusicInfo>()
    val albumHits = LinkedHashSet<MusicInfo>()
    for (music in list) {
        when {
            music.name.lowercase().contains(needle) -> nameHits.add(music)
            music.singer.lowercase().contains(needle) -> singerHits.add(music)
            music.meta.albumName.lowercase().contains(needle) -> albumHits.add(music)
        }
    }
    val fuzzy = ArrayList<Pair<Double, MusicInfo>>()
    for (music in list) {
        if (music in nameHits || music in singerHits || music in albumHits) continue
        val haystack = buildString {
            append(music.name).append(music.singer)
            if (music.meta.albumName.isNotBlank()) append(music.meta.albumName)
        }.lowercase()
        if (isSubsequence(needle, haystack)) {
            fuzzy.add(similarity(needle, haystack) to music)
        }
    }
    return nameHits.toList() + singerHits.toList() + albumHits.toList() +
        fuzzy.sortedByDescending { it.first }.map { it.second }
}

/** 子序列匹配：等价上游正则 `text.split('').join('.*') + '.*'`（跳字但顺序一致）。 */
private fun isSubsequence(needle: String, haystack: String): Boolean {
    if (needle.isEmpty()) return true
    var i = 0
    for (ch in haystack) {
        if (ch == needle[i]) {
            i++
            if (i == needle.length) return true
        }
    }
    return false
}

/** 编辑距离相似度（上游 `utils/common.ts:137-160` similar）：1 - distance / maxLen。 */
private fun similarity(a: String, b: String): Double {
    if (a.isEmpty() || b.isEmpty()) return 0.0
    val (short, long) = if (a.length <= b.length) a to b else b to a
    val prev = IntArray(short.length + 1) { it }
    val cur = IntArray(short.length + 1)
    for (j in long.indices) {
        cur[0] = j + 1
        for (i in short.indices) {
            val cost = if (short[i] == long[j]) 0 else 1
            cur[i + 1] = minOf(cur[i] + 1, prev[i + 1] + 1, prev[i] + cost)
        }
        for (i in prev.indices) prev[i] = cur[i]
    }
    return 1.0 - prev[short.length].toDouble() / long.length
}

/** "mm:ss" / "hh:mm:ss" → 秒；解析失败按 0（用于按时长排序，字符串比较会把 10:00 排在 2:00 前面） */
private fun parseIntervalSeconds(value: String?): Long {
    if (value.isNullOrBlank()) return 0L
    val parts = value.split(":").mapNotNull { it.trim().toLongOrNull() }
    if (parts.isEmpty()) return 0L
    var seconds = 0L
    for (p in parts) seconds = seconds * 60 + p
    return seconds
}

/**
 * 删除/移除图标的点击修饰：48dp 热区由调用点的 size 提供，这里补按压缩放反馈。
 * 与收藏页删除按钮及全站 BackIconButton 同一手感：
 * 只动 transform（不触发重新布局），减弱动效时退化为静帧。
 */
@Composable
private fun Modifier.deletePressClickable(onClick: () -> Unit): Modifier {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.85f else 1f,
        animationSpec = Motion.press(),
        label = "deletePress",
    )
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        // 与全站图标按钮一致补 Role.Button：
        // 内层 Icon 的 contentDescription（删除/移除）读屏会报成「图像」，加 role 后才是「按钮」。
        .clickable(
            indication = null,
            interactionSource = interactionSource,
            role = Role.Button,
            onClick = onClick,
        )
}
