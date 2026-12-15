package com.lingxu.music.ui.screens.playqueue

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lingxu.music.LxApp
import com.lingxu.music.core.model.MusicInfo
import com.lingxu.music.core.model.SourceConst
import com.lingxu.music.ui.components.BackIconButton
import com.lingxu.music.ui.components.ContentMaxWidth
import com.lingxu.music.ui.components.EmptyHint
import com.lingxu.music.ui.components.GlassSurface
import com.lingxu.music.ui.components.GlassTopBar
import com.lingxu.music.ui.components.PlayingIndicator
import com.lingxu.music.ui.components.TrackCover
import com.lingxu.music.ui.components.TextActionButton
import com.lingxu.music.ui.components.rememberSavedLazyListState
import com.lingxu.music.ui.components.searchListMusic
import com.lingxu.music.ui.navigation.LocalNavigator
import com.lingxu.music.ui.navigation.LocalSaveScrollLocation
import com.lingxu.music.ui.theme.Dimens
import com.lingxu.music.ui.theme.LocalReduceMotion
import com.lingxu.music.ui.theme.Motion
import com.lingxu.music.ui.theme.MotionBaseMs
import com.lingxu.music.ui.theme.animateListItem
import com.lingxu.music.ui.theme.motionMs
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.icon.extended.Play
import top.yukonga.miuix.kmp.icon.extended.Playlist
import top.yukonga.miuix.kmp.icon.extended.Delete
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 播放队列：展示当前队列，点击切歌，可移除 */
@Composable
fun PlayQueueScreen(viewModel: PlayQueueViewModel = viewModel()) {
    val navigator = LocalNavigator.current
    // 只订阅本页真正用到的三项（队列 / 当前下标 / 是否播放中），而不是整个 PlayState。
    // 整对象订阅会让本页所有行在播放时每 500ms（positionMs 轮询）重组一次，
    // 包括每行的 TrackCover 与图标 —— 队列长时滚动明显掉帧。
    // 拆成三项后，只有切歌/播放暂停/队列变化才会重组。
    val queue by remember { LxApp.app.playerRepository.state.map { it.queue }.distinctUntilChanged() }
        .collectAsState(initial = LxApp.app.playerRepository.state.value.queue)
    val currentIndex by remember { LxApp.app.playerRepository.state.map { it.queueIndex }.distinctUntilChanged() }
        .collectAsState(initial = LxApp.app.playerRepository.state.value.queueIndex)
    val isPlaying by remember { LxApp.app.playerRepository.state.map { it.isPlaying }.distinctUntilChanged() }
        .collectAsState(initial = LxApp.app.playerRepository.state.value.isPlaying)
    var showClearConfirm by remember { mutableStateOf(false) }
    // 长按歌曲弹出的操作菜单目标（null = 未打开）
    var actionTarget by remember { mutableStateOf<MusicInfo?>(null) }
    // 列表内搜索（对齐原版 ListSearchBar 与全站收藏页/歌单详情/我的列表三处同款交互）：
    // 播放队列此前是唯一没有搜索框的列表页，曲库一大就找不到想跳转的曲目。这里复用
    // TextFieldState + 纯本地内存过滤，零 IO、零新增依赖、不改队列数据本身。
    // 关键：保留每首歌在完整队列中的原始下标（shown 携带原始 index，而非过滤后的序号），
    // 否则搜索态下点「播放/上移/下移/移除」会作用到错误位置的行——队列操作全部按 index 定位。
    val searchState = remember { androidx.compose.foundation.text.input.TextFieldState() }
    val keyword = searchState.text.toString()
    // 搜索算法在第 110 轮收敛到全站统一的 searchListMusic：歌名/歌手/专辑名包含匹配 +
    // 跳字模糊子序列 + 相似度排序（对齐原版 searchListMusic）。相比此前只匹配歌名/歌手，
    // 现在按专辑名、"周林"搜"周杰伦"式跳字也能命中，与收藏页/歌单详情/榜单/我的列表一致。
    // 与页面对齐原版的唯一取舍：队列 shown 必须保持完整队列的原始顺序（index 即操作定位），
    // 所以这里用强算法求出命中集合，再按队列原序过滤，而非直接采用其重排结果——
    // 若照搬重排顺序，上移/下移/移除与"正在播放"高亮会错位（队列顺序是用户排的，不可打乱）。
    val shown = remember(queue, keyword) {
        if (keyword.isBlank()) {
            queue.mapIndexed { idx, music -> idx to music }
        } else {
            val matched = searchListMusic(queue, keyword)
            val matchedIds = matched.map { it.id }.toSet()
            queue.mapIndexed { idx, music -> idx to music }.filter { (_, music) -> music.id in matchedIds }
        }
    }
    // 副标题字段由设置开关决定（对齐原版 list.isShowSource / isShowInterval / isShowAlbumName），
    // 与收藏页/搜索页等其它列表页一致。此前本页固定显示「歌手 · 来源」，
    // 用户在设置里关掉「显示来源/时长/专辑名」后队列页仍强制显示，属全站唯一未接入该设置的列表页。
    val showSource by LxApp.app.settings.isShowSource.collectAsState(initial = true)
    val showInterval by LxApp.app.settings.isShowInterval.collectAsState(initial = true)
    val showAlbumName by LxApp.app.settings.isShowAlbumName.collectAsState(initial = false)
    // 滚动位置记忆（原版 list.isSaveScrollLocation）：播放队列用固定 key。
    // 提到顶栏可见作用域，供「定位当前播放」按钮共用同一个 LazyListState。
    val saveScroll = LocalSaveScrollLocation.current
    val listState = rememberSavedLazyListState(if (saveScroll) "playQueue" else null)
    val scope = rememberCoroutineScope()
    // 在 Composable 作用域读取一次，供协程 lambda 捕获（composition local 不能在协程内直接读）
    val topBarReduceMotion = LocalReduceMotion.current

    Column(Modifier.fillMaxSize()) {
        GlassTopBar {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = Dimens.PageH, vertical = 10.dp)) {
            BackIconButton(onClick = { navigator.pop() })
            Text(
                "播放队列（${queue.size}）",
                fontSize = MiuixTheme.textStyles.title1.fontSize,
                // 顶栏主标题补 heading() 读屏语义（同第162轮 TopBarTitle / 第164轮音源页分区标题）：
                // 播放队列页顶栏为手写 Text、未走共享 TopBarTitle，读屏无法标题导航定位本页主标题。
                // 纯语义标注，字号/padding/布局/动效一律不变。
                modifier = Modifier
                    .padding(start = 12.dp)
                    .semantics { heading() },
            )
            Spacer(Modifier.weight(1f))
            // 定位当前播放（对齐原版 Mylist 列表 scrollToIndex 到 playIndex 的交互）：
            // 队列较长时正在播放的曲目可能已滚出视口，一键滑回并居中。
            // 只动列表滚动位置不触发布局；减弱动效时瞬时到位，与全站降级策略一致。
            if (currentIndex >= 0 && queue.isNotEmpty()) {
                Box(
                    Modifier
                        .size(Dimens.TouchTarget)
                        .queueActionClickable {
                            scope.launch {
                                // 搜索态下 shown 只含匹配项，currentIndex 是完整队列下标，
                                // 直接 scrollToItem(currentIndex) 会错位/越界。先算当前歌曲在
                                // 可见列表中的位置：能在 shown 中找到就用该可见位置；
                                // 找不到（被搜索过滤掉）则清空搜索恢复全表，此时目标就是原始下标。
                                // 目标在协程内一次算定，不依赖 delay 后重组的 shown 快照。
                                val visiblePos = shown.indexOfFirst { it.first == currentIndex }
                                val target: Int
                                if (visiblePos >= 0) {
                                    target = visiblePos
                                } else {
                                    if (keyword.isNotBlank()) {
                                        searchState.edit { replace(0, length, "") }
                                    }
                                    target = currentIndex
                                }
                                if (target < 0) return@launch
                                // 用可视区偏移让当前行落在屏幕中部，而非贴着顶栏
                                val offset = -listState.layoutInfo.viewportSize.height / 3
                                if (topBarReduceMotion) {
                                    listState.scrollToItem(target, offset)
                                } else {
                                    listState.animateScrollToItem(target, offset)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        MiuixIcons.Playlist,
                        contentDescription = "定位正在播放的歌曲",
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            if (queue.isNotEmpty()) {
                ClearQueueButton(onClick = { showClearConfirm = true })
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

        if (queue.isEmpty()) {
            EmptyHint(icon = MiuixIcons.Play, text = "队列是空的")
            return@Column
        }

        // 列表内搜索框（与收藏页/歌单详情/我的列表三处一致的入口位置与文案风格，
        // 全站唯一的例外——播放队列——在此补齐）。队列为空时不显示，与收藏页同规则。
        TextField(
            state = searchState,
            label = "在播放队列内搜索",
            useLabelAsPlaceholder = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.size(8.dp))

        // 搜索无结果：复用全站空态组件（含入场淡入与减弱动效降级），文案与其它列表页一致。
        // 此时仍保留搜索框，用户可直接改词重试。
        // 空态用 weight(1f) 承接搜索框下方的剩余空间：此前裸 EmptyHint 只占自身高度、被挤在
        // 搜索框正下方，下方留一大片空白，与「我喜欢」页搜索无匹配（第 136 轮已修为
        // EmptyHint(Modifier.weight(1f)) + return@Column）观感不一致。两页结构完全相同
        // （Column fillMaxSize + Spacer + TextField + 搜索空态 + return@Column + LazyColumn weight(1f)），
        // 此处对齐同款写法：空态居中承接剩余空间、搜索框仍常驻可改词。不改过滤算法/播放数据/
        // ViewModel/路由/音源协议，纯 UI 分支调整。weight 位于 ColumnScope 内，云端编译安全。
        if (shown.isEmpty()) {
            EmptyHint(
                icon = MiuixIcons.Play,
                text = "没有匹配的歌曲",
                modifier = Modifier.weight(1f),
            )
            return@Column
        }

        // 列表滚动上报，供迷你播放条自动隐藏（设置项 common.autoHidePlayBar）
        // listState / saveScroll 已提升到顶栏作用域，供「定位当前播放」按钮共用
        com.lingxu.music.ui.components.ReportScrollForMiniBar(listState)
        // 搜索词变化时瞬时回到结果顶部：就地过滤若沿用旧滚动位置，用户会看到结果中段甚至空白。
        // 与收藏页/歌单详情/我的列表三处同款交互（队列页是最后一块遗漏）；瞬时定位避免逐帧滚动
        // 与过滤重排叠加抖动，天然兼容减弱动效。队列按原序过滤，位置即可见结果顶部。
        androidx.compose.runtime.LaunchedEffect(keyword) {
            if (keyword.isNotBlank()) listState.scrollToItem(0)
        }
        LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
            // key 只用稳定的歌曲 id：带上 index 会在排序/移除后导致整表重组与封面重载。
            // shown 携带原始下标，故 filter 后 index 仍是完整队列中的真实位置。
            items(shown, key = { it.second.id }) { (index, music) ->
                // 切歌时「正在播放」的视觉反馈（卡片淡染、歌名着色、左侧图标）统一做平滑过渡，
                // 与全站色值切换同一语言。此前卡片底色由 GlassSurface 内部 tween 淡入淡出，
                // 但歌名颜色与左侧图标仍是硬切——两处不同步，切歌瞬间会看到文字/图标「跳变」。
                // 这里把文字颜色与图标切换也接到同一时长与减弱动效降级上：只动 color/opacity，
                // 不触发布局；LocalReduceMotion 下均为静帧。
                val reduceMotion = LocalReduceMotion.current
                val transitionMs = MotionBaseMs.motionMs(reduceMotion)
                val nameColor by animateColorAsState(
                    targetValue = if (index == currentIndex) {
                        MiuixTheme.colorScheme.primary
                    } else {
                        MiuixTheme.colorScheme.onSurface
                    },
                    animationSpec = tween(transitionMs),
                    label = "queueNameColor",
                )
                GlassSurface(
                    // animateItem：上移/下移/移除时条目平滑让位，而不是瞬移
                    modifier = animateListItem().fillMaxWidth().padding(vertical = Dimens.ItemGap),
                    // 当前曲目整卡用主色淡染 + 主色描边（对应原版播放列表的「正在播放」底色），
                    // 此前只把歌名染成主色，一行里 3 个元素都是黑色文字，扫视时很难定位。
                    tint = if (index == currentIndex) {
                        MiuixTheme.colorScheme.primary.copy(alpha = 0.10f)
                    } else {
                        null
                    },
                    onClick = { viewModel.playAt(index) },
                    // 长按弹出歌曲操作菜单：补上「复制歌名」「歌曲详情」等队列页缺失的入口
                    onLongClick = { actionTarget = music },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        // 左侧指示图标：普通播放三角 ↔ 当前曲目律动音柱用 Crossfade 淡入淡出，
                        // 与卡片底色/歌名颜色同步过渡，避免切歌瞬间图标硬切。
                        Crossfade(
                            targetState = index == currentIndex,
                            animationSpec = tween(transitionMs),
                            label = "queuePlayingIcon",
                        ) { isCurrent ->
                            if (isCurrent) {
                                // 当前曲目：三条律动音柱（暂停时静帧），比单纯染色更易识别
                                PlayingIndicator(
                                    playing = isPlaying,
                                    modifier = Modifier.size(24.dp),
                                )
                            } else {
                                Icon(
                                    MiuixIcons.Play,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                        }
                        Spacer(Modifier.size(10.dp))
                        TrackCover(url = music.meta.picUrl, size = Dimens.CoverRow, corner = Dimens.CornerS)
                        Spacer(Modifier.size(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                music.name,
                                fontSize = MiuixTheme.textStyles.main.fontSize,
                                // 切歌时颜色平滑过渡，与卡片底色、左侧图标同一时长/降级策略
                                color = nameColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            // 副标题组装与收藏页 FavoriteCard / 搜索页 SearchResultCard 完全一致：
                            // 歌手恒显示，专辑名/来源/时长按设置开关按需拼接，空片段过滤掉悬空的「 · 」。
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
                        // 上移/下移：用旋转的 Back 箭头替代裸文字，图标化后触摸区更大、语义更清晰
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // 图标本身保持 20dp，点击热区统一到 48dp（Material 无障碍最小目标）
                            Box(
                                Modifier
                                    .size(Dimens.TouchTarget)
                                    .queueActionClickable(enabled = index > 0) { viewModel.moveUp(index) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    MiuixIcons.Back,
                                    contentDescription = "上移",
                                    tint = if (index > 0) MiuixTheme.colorScheme.primary
                                    else MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.4f),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .graphicsLayer { rotationZ = 90f },
                                )
                            }
                            Box(
                                Modifier
                                    .size(Dimens.TouchTarget)
                                    .queueActionClickable(enabled = index < queue.lastIndex) { viewModel.moveDown(index) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    MiuixIcons.Back,
                                    contentDescription = "下移",
                                    tint = if (index < queue.lastIndex) MiuixTheme.colorScheme.primary
                                    else MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.4f),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .graphicsLayer { rotationZ = -90f },
                                )
                            }
                        }
                        Spacer(Modifier.size(4.dp))
                        Box(
                            Modifier
                                .size(Dimens.TouchTarget)
                                .queueActionClickable { viewModel.removeAt(index) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                MiuixIcons.Delete,
                                contentDescription = "移除",
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }
        }
        }

        // 长按弹出的歌曲操作菜单：播放走 playAt(当前下标)，与点击行为一致
        actionTarget?.let { music ->
            com.lingxu.music.ui.components.SongActionMenu(
                music = music,
                onPlay = { viewModel.playAt(queue.indexOfFirst { it.id == music.id }.coerceAtLeast(0)) },
                onDismiss = { actionTarget = null },
            )
        }

        if (showClearConfirm) {
            com.lingxu.music.ui.components.GlassDialog(onDismissRequest = { showClearConfirm = false }) {
                Column(Modifier.padding(horizontal = 4.dp)) {
                    Text("清空播放队列", fontSize = MiuixTheme.textStyles.title1.fontSize)
                    Spacer(Modifier.size(12.dp))
                    Text("将停止播放并清空当前队列", fontSize = MiuixTheme.textStyles.body2.fontSize)
                    Spacer(Modifier.size(16.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
                    ) {
                        // 统一到全站 TextActionButton：48dp 热区 + 按压缩放 + Role.Button + 读屏语义
                        // + 减弱动效静帧，与设置页/搜索页/播放页的弹窗按钮语言一致。
                        TextActionButton(text = "取消", onClick = { showClearConfirm = false })
                        Spacer(Modifier.size(8.dp))
                        TextActionButton(
                            text = "清空",
                            color = MiuixTheme.colorScheme.error,
                            onClick = {
                                viewModel.clearQueue()
                                showClearConfirm = false
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 顶栏「清空」文字键：与全站图标键同一手感——48dp 命中区 + 按压缩放反馈。
 *
 * 此前这里是裸 [clickable]（默认涟漪在 48dp 方形热区里会画成方角，和文字不搭），
 * 且是全站唯一「点下去无缩放反馈」的可点元素。改为 indication=null + 轻微缩放，
 * 对齐 [BackIconButton] / [queueActionClickable] 的语言；减弱动效时退化为静帧。
 * 同时补 Role.Button 语义，读屏可识别为按钮（原先只是一段可点文字）。
 */
@Composable
private fun ClearQueueButton(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.9f else 1f,
        animationSpec = Motion.press(),
        label = "clearQueuePress",
    )
    Box(
        modifier = Modifier
            .size(Dimens.TouchTarget)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(
                indication = null,
                interactionSource = interaction,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "清空",
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            color = MiuixTheme.colorScheme.error,
        )
    }
}

/**
 * 队列操作图标（上移/下移/移除）的点击修饰：48dp 热区由调用点的 size 提供，这里补按压缩放反馈。
 * 与收藏页删除键、我的列表删除键、全站 BackIconButton 同一手感：只动 transform（不触发重新布局），
 * 禁用态（首项上移/末项下移）不给出反馈，减弱动效时退化为静帧。
 * 此前本页三个操作图标是全站唯一「点下去毫无变化」的可点元素，其它同类按钮已在 ac3b207 补齐。
 */
@Composable
private fun Modifier.queueActionClickable(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduceMotion) 0.85f else 1f,
        animationSpec = Motion.press(),
        label = "queueActionPress",
    )
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        // 与 ClearQueueButton / BackIconButton 一致补 Role.Button：
        // 内层 Icon 的 contentDescription（上移/下移/移除）读屏会报成「图像」，加 role 后才是「按钮」。
        .clickable(
            enabled = enabled,
            indication = null,
            interactionSource = interactionSource,
            role = Role.Button,
            onClick = onClick,
        )
        // 禁用态（队列首项「上移」/末项「下移」）补读屏语义：Modifier.clickable(enabled=false)
        // 会把整个 clickable 语义节点连同 Role.Button 一起移除，TalkBack 将按钮当普通图像，
        // 用户不知道它为何点不动。与 SongActionMenu.MenuRow 禁用态一致补 Role.Button + Disabled，
        // 播报「按钮，已禁用」。用底层 key 设置，避开 `disabled` 同名扩展函数的符号歧义；
        // 只加语义、不改视觉/点击/热区/动效，启用态走上面的 clickable 语义不变。
        .then(
            if (enabled) Modifier else Modifier.semantics {
                role = Role.Button
                set(SemanticsProperties.Disabled, Unit)
            },
        )
}

class PlayQueueViewModel : ViewModel() {
    fun playAt(index: Int) {
        viewModelScope.launch {
            runCatching { LxApp.app.playerRepository.playAt(index) }
        }
    }

    fun removeAt(index: Int) {
        viewModelScope.launch {
            runCatching { LxApp.app.playerRepository.removeFromQueue(index) }
        }
    }

    fun moveUp(index: Int) {
        LxApp.app.playerRepository.moveInQueue(index, index - 1)
    }

    fun moveDown(index: Int) {
        LxApp.app.playerRepository.moveInQueue(index, index + 1)
    }

    fun clearQueue() {
        viewModelScope.launch {
            runCatching { LxApp.app.playerRepository.clear() }
        }
    }
}
