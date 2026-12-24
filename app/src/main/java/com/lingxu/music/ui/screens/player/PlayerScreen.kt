package com.lingxu.music.ui.screens.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lingxu.music.LxApp
import com.lingxu.music.core.db.Playlist
import com.lingxu.music.core.model.MusicInfo
import com.lingxu.music.core.player.LyricLine
import com.lingxu.music.core.player.PlayMode
import com.lingxu.music.ui.components.EmptyHint
import com.lingxu.music.ui.components.FilterChip
import com.lingxu.music.ui.components.GlassDialog
import com.lingxu.music.ui.components.GlassSurface
import com.lingxu.music.ui.components.TextActionButton
import com.lingxu.music.ui.components.TrackCover
import com.lingxu.music.ui.components.rememberCoverTint
import com.lingxu.music.ui.navigation.LocalNavigator
import com.lingxu.music.ui.navigation.Screen
import com.lingxu.music.ui.theme.ChipShape
import com.lingxu.music.ui.theme.Dimens
import com.lingxu.music.ui.theme.LocalReduceMotion
import com.lingxu.music.ui.theme.isInDarkTheme
import com.lingxu.music.ui.theme.Motion
import com.lingxu.music.ui.theme.MotionFastMs
import com.lingxu.music.ui.theme.MotionIconFadeMs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.AddFolder
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.icon.extended.Favorites
import top.yukonga.miuix.kmp.icon.extended.FavoritesFill
import top.yukonga.miuix.kmp.icon.extended.Forward
import top.yukonga.miuix.kmp.icon.extended.Layers
import top.yukonga.miuix.kmp.icon.extended.Messages
import top.yukonga.miuix.kmp.icon.extended.Notes
import top.yukonga.miuix.kmp.icon.extended.NotesFill
import top.yukonga.miuix.kmp.icon.extended.Pause
import top.yukonga.miuix.kmp.icon.extended.Play
import top.yukonga.miuix.kmp.icon.extended.Share
import top.yukonga.miuix.kmp.icon.extended.Settings
import top.yukonga.miuix.kmp.icon.extended.Timer
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val CoverCorner = 22.dp

/** 播放页：封面、歌词、控制按钮 */
@Composable
fun PlayerScreen(viewModel: PlayerViewModel = viewModel()) {
    val state by LxApp.app.playerRepository.state.collectAsState()
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val lyricFontScale by LxApp.app.settings.lyricFontSize.collectAsState(initial = 1f)
    val zoomActiveLrc by LxApp.app.settings.isZoomActiveLrc.collectAsState(initial = false)
    // initial 与落盘默认（SettingsRepository: false，原版 defaultSetting 亦为 false）一致：
    // 此前写死 true 会让未改过设置的用户冷启动先闪出翻译行、DataStore 读到 false 后再熄灭。
    val showLrcTranslation by LxApp.app.settings.showLyricTranslation.collectAsState(initial = false)
    val showLrcRoma by LxApp.app.settings.showLyricRoma.collectAsState(initial = false)
    val lyricAlign by LxApp.app.settings.lyricAlign.collectAsState(initial = "left")
    // 原版 playDetail.isShowLyricProgressSetting：手动滚动歌词时的逐句定位线
    val showLyricProgress by LxApp.app.settings.showLyricProgress.collectAsState(initial = false)
    // 原版 theme.fontShadow：歌词文字投影
    val lyricFontShadow by LxApp.app.settings.lyricFontShadow.collectAsState(initial = false)
    // 原版 theme.dynamicBg：播放页背景跟随封面主色。默认 false，老用户升级观感零突变。
    val dynamicBg by LxApp.app.settings.dynamicBg.collectAsState(initial = false)
    // 原版 theme.hideBgDark：深色模式下隐藏背景。移植版背景为封面主色渐变，
    // 深色 + 开启时把取色开关关掉，bgColor 随之平滑过渡到透明（下方渐变整层淡出）。
    val hideBgDark by LxApp.app.settings.hideBgDark.collectAsState(initial = false)
    val darkTheme = isInDarkTheme()
    val bgEnabled = dynamicBg && !(hideBgDark && darkTheme)
    val coverTint = rememberCoverTint(
        url = state.coverUrl ?: state.current?.meta?.picUrl,
        enabled = bgEnabled,
    )
    val favoriteIds by LxApp.app.favoritesRepository.favoriteIds.collectAsState(initial = emptySet())
    // 桌面歌词开关状态（对齐原版播放页 MoreBtn/DesktopLyricBtn）：读既有偏好，
    // 驱动次控制行快捷按钮的两态图标与主色高亮；零新增偏好键。
    val desktopLyricEnabled by LxApp.app.settings.desktopLyricEnabled.collectAsState(initial = false)
    val overlayCtx = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    // 封面主色到背景的过渡：切歌时平滑换色，减弱动效时一帧到位。
    // 仅驱动背景渐变，不触碰任何播放/移植逻辑。
    val bgColor by animateColorAsState(
        targetValue = coverTint ?: androidx.compose.ui.graphics.Color.Transparent,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 320),
        label = "dynamicBgColor",
    )
    var showMore by remember { mutableStateOf(false) }
    // 播放页「添加到歌单」弹窗（对齐原版播放页 MusicAddBtn）。
    // 上游播放页标题栏提供把当前曲目加入本地歌单的快捷入口，移植版此前只有收藏/队列/分享，
    // 想加入歌单得离开播放页长按歌曲。这里就近补一个入口，复用 myListsRepository 既有方法。
    var showAddToList by remember { mutableStateOf(false) }
    // 播放页定时退出快捷弹窗（对齐原版播放页 Header 的 TimeoutExitBtn）：
    // 原版把定时入口放在播放页顶栏一键可达，移植版此前只能进「播放设置」弹窗滑到最底部，
    // 且播放页对「定时已开启」没有任何可见反馈。这里补一个顶栏级快捷入口：图标在激活时
    // 主色高亮 + 剩余时间读屏，点击直接弹出定时编辑框。复用 viewModel.setTimeoutExit 既有链路。
    var showTimeoutShortcut by remember { mutableStateOf(false) }
    // 播放页瞬时轻提示（对齐原版 toast 语义）：统一承载两种用户主动操作的反馈——
    // ① 队尾点「下一首」回绕 → "已回到列表开头"；② 切换播放模式 → 当前模式名
    // （原版 PlayModeBtn 的 toggleNextPlayMode 会 toast(t(modeName))，移植版此前只换图标无文字反馈）。
    // 用可空字符串代替原布尔值，复用同一块带 liveRegion 的展示区，不新增组件/协程/偏好键。
    // 仅在用户主动操作时出现，自动切歌不打扰。
    var hintText by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(hintText) {
        if (hintText != null) {
            kotlinx.coroutines.delay(1600)
            hintText = null
        }
    }
    // 下一首统一入口：回绕时给一次轻提示
    val goNext: () -> Unit = {
        if (viewModel.next()) hintText = "已回到列表开头"
    }
    // 播放模式行横向滚动状态：只用于「右侧是否还有内容」的渐隐提示
    val modeScrollState = rememberScrollState()
    // 次控制行横向滚动状态：新增定时 / 桌面歌词后共 7 键，窄屏 / 大字号下会溢出，
    // 同样只用于「右侧是否还有内容」的渐隐提示（与播放模式行一致）。
    val actionScrollState = rememberScrollState()

    // 拖动进度条时，用本地值展示，避免被 500ms 的位置更新覆盖导致回弹
    var dragValue by remember { mutableStateOf<Float?>(null) }
    val duration = state.durationMs.coerceAtLeast(1L).toFloat()
    val shownPosition = dragValue ?: state.positionMs.toFloat()

    // 对齐原版 PlayDetail 的 screenkeepAwake / screenUnkeepAwake
    // （Vertical/index.tsx:40-68、Horizontal/index.tsx:27-49）：播放页停留期间保持屏幕常亮，
    // 避免看歌词时熄屏。声明式 Modifier 随 isPlaying attach/detach，离页或切后台自动释放，
    // 无需手动配对唤醒锁；单页移植版以 isPlaying 为门禁（暂停即恢复自动熄屏省电），
    // 与上游「进页即常亮」略有取舍，详见 ANALYSIS.md 假设与待确认。
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .then(if (state.isPlaying) Modifier.keepScreenOn() else Modifier),
    ) {
        // 原版 theme.dynamicBg：封面主色化作顶部柔和光晕，随切歌平滑过渡。
        // 用低透明度的垂直渐变铺底，前景内容 padding 之上不受影响；
        // 取色失败 / 深色隐藏背景（hideBgDark）时 coverTint 变 null，bgColor 平滑过渡到
        // 透明，渐变整层淡出。只要动态背景开关开启就保留这层以承载淡出动画；
        // 透明渐变不产生可见绘制，低性能设备无额外负担。
        if (dynamicBg) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                bgColor.copy(alpha = 0.18f),
                                androidx.compose.ui.graphics.Color.Transparent,
                            ),
                        ),
                    ),
            )
        }
        // 封面：约屏宽 72%，短屏时按高度收一点，避免把歌词挤没
        val coverSize = (maxWidth * 0.72f).coerceAtMost(maxHeight * 0.42f)

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(12.dp))

            // 切歌时封面淡入 + 轻微缩放，给「换了一首」一个明确的视觉反馈；
            // 用 id 做键，同一首歌刷新封面（如搜索结果 picUrl -> 兜底大图）不会闪一下
            key(state.current?.id) {
                // 减弱动效时初值即为「已显示」，避免首帧先把封面压到透明/缩小再弹回的闪烁
                var coverShown by remember { mutableStateOf(reduceMotion) }
                LaunchedEffect(Unit) { coverShown = true }
                val coverDuration = if (reduceMotion) 0 else 260
                val coverAlpha by animateFloatAsState(
                    targetValue = if (coverShown) 1f else 0f,
                    animationSpec = tween(durationMillis = coverDuration),
                    label = "coverAlpha",
                )
                val coverScale by animateFloatAsState(
                    targetValue = if (coverShown) 1f else 0.94f,
                    animationSpec = tween(durationMillis = coverDuration),
                    label = "coverScale",
                )
                // 播放中封面缓慢呼吸（±1.5%），暂停时用有限动画平滑停在 1.0。
                // 暂停时若仍用 infiniteRepeatable 会一直空转重复，浪费每帧调度；
                // 系统要求减弱动效时同样不做无限循环，直接停在 1.0。
                val breathEnabled = state.isPlaying && !reduceMotion
                val breathScale by animateFloatAsState(
                    targetValue = if (breathEnabled) 1.015f else 1f,
                    animationSpec = if (breathEnabled) {
                        infiniteRepeatable(
                            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse,
                        )
                    } else {
                        tween(durationMillis = 300, easing = FastOutSlowInEasing)
                    },
                    label = "coverBreath",
                )
                TrackCover(
                    // coverUrl 是经 coverLoader 兜底拉到的；未就绪时先用搜索结果里的 picUrl
                    url = state.coverUrl ?: state.current?.meta?.picUrl,
                    size = coverSize,
                    corner = CoverCorner,
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = coverAlpha
                            scaleX = coverScale * breathScale
                            scaleY = coverScale * breathScale
                        }
                        // 阴影颜色跟随主题：黑色 spot 阴影在深色背景上完全不可见，封面像「贴」在
                        // 背景上（注释此前声称「深色下改用主色光晕」，但 spotColor 一直硬编码黑色，
                        // 属注释与实现不符）。这里让 spot 与 ambient 一样在深色下取主色低透明度光晕，
                        // 把封面从暗背景里托起来；浅色保持中性黑阴影，老用户观感零突变。
                        // 只换一个颜色参数，复用作用域内已有的 darkTheme 与主题 token，
                        // 不触发布局、动画与任何播放逻辑。
                        .shadow(
                            elevation = 14.dp,
                            shape = RoundedCornerShape(CoverCorner),
                            ambientColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.35f),
                            spotColor = if (darkTheme) {
                                MiuixTheme.colorScheme.primary.copy(alpha = 0.45f)
                            } else {
                                androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f)
                            },
                        ),
                )
            }

            Spacer(Modifier.height(18.dp))

            // 歌名/歌手：切歌时轻微上移淡入，和封面一起构成一组过渡
            key(state.current?.id) {
                // 同封面：减弱动效时直接呈现最终态，去掉入场位移与延迟
                var textShown by remember { mutableStateOf(reduceMotion) }
                LaunchedEffect(Unit) { textShown = true }
                val textDuration = if (reduceMotion) 0 else 260
                val textDelay = if (reduceMotion) 0 else 40
                val textAlpha by animateFloatAsState(
                    targetValue = if (textShown) 1f else 0f,
                    animationSpec = tween(durationMillis = textDuration, delayMillis = textDelay),
                    label = "textAlpha",
                )
                val textOffsetY by animateDpAsState(
                    targetValue = if (textShown) 0.dp else 10.dp,
                    animationSpec = tween(durationMillis = textDuration, delayMillis = textDelay),
                    label = "textOffsetY",
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .graphicsLayer { alpha = textAlpha }
                        .offset(y = textOffsetY),
                ) {
                    Text(
                        state.current?.name ?: "未在播放",
                        fontSize = MiuixTheme.textStyles.title1.fontSize,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        state.current?.singer ?: "",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 瞬时轻提示：在原位淡入一行小字，1.6s 后自动淡出（只动 alpha/位移，不挤动下方歌词）。
            // 退出动画期间 hintText 已清空，用 lastHint 保留最后文案，避免文字先消失再淡出。
            val lastHint = remember { mutableStateOf("") }
            LaunchedEffect(hintText) { hintText?.let { lastHint.value = it } }
            androidx.compose.animation.AnimatedVisibility(
                visible = hintText != null,
                enter = androidx.compose.animation.fadeIn(
                    // 统一用 MotionIconFadeMs（=180，值与改动前一致，纯记号替换）
                    animationSpec = tween(if (reduceMotion) 0 else MotionIconFadeMs),
                ) + androidx.compose.animation.slideInVertically(
                    animationSpec = tween(if (reduceMotion) 0 else MotionIconFadeMs),
                    initialOffsetY = { -it / 3 },
                ),
                exit = androidx.compose.animation.fadeOut(
                    animationSpec = tween(if (reduceMotion) 0 else 200),
                ),
            ) {
                Text(
                    lastHint.value,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        // 补 liveRegion：这是短暂出现的状态反馈，读屏用户需被主动告知，
                        // 否则只能靠自己扫读才发现提示。与全站空态/加载态一致。
                        .semantics {
                            contentDescription = lastHint.value
                            liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite
                        },
                )
            }

            // 只传歌词视图真正依赖的值，而非整个 PlayState：positionMs 每 500ms 变化，
            // 传整个 state 会让歌词列表每 500ms 全量重组；拆分后只有当行号/歌曲变化时才重组。
            LyricView(
                lyricLines = state.lyricLines,
                currentIndex = state.currentLyricIndex,
                currentId = state.current?.id,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                fontScale = lyricFontScale,
                zoomActive = zoomActiveLrc,
                showTranslation = showLrcTranslation,
                showRoma = showLrcRoma,
                // 对齐原版 playDetail.style.align 的 left/center/right 三档（此前只接了两档）
                align = lyricAlign,
                showPlayLine = showLyricProgress,
                fontShadow = lyricFontShadow,
                reduceMotion = reduceMotion,
                // 手动滚动 3s 自动归位（对齐原版 onScrollEndDrag）：播放中才自动回到当前行，
                // 暂停时保持回看位置不动，让用户能静止阅读歌词。
                isPlaying = state.isPlaying,
                onSeek = { viewModel.seekTo(it) },
            )

            // 原版 Status.tsx 在时间行显示加载/缓冲状态文案（player__buffering「缓冲中...」）。
            // 移植版 state.loading 早已按 Player.STATE_BUFFERING 维护，但 UI 从未展示：
            // 切歌取链接/缓冲时进度条不动、无任何反馈，用户以为卡死。这里在错误提示同一位置
            // 补一行次要色状态（与 error 互斥），淡入淡出、减弱动效静帧到位，只动 alpha 不挤布局。
            androidx.compose.animation.AnimatedVisibility(
                visible = state.loading && state.error == null,
                enter = androidx.compose.animation.fadeIn(
                    animationSpec = tween(if (reduceMotion) 0 else MotionIconFadeMs),
                ),
                exit = androidx.compose.animation.fadeOut(
                    animationSpec = tween(if (reduceMotion) 0 else MotionIconFadeMs),
                ),
            ) {
                Text(
                    "缓冲中…",
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        // 缓冲状态是异步出现/消失的反馈，补 liveRegion 让读屏主动播报，
                        // 与「已回到列表开头」提示采用同一礼貌播报语言。
                        .semantics {
                            contentDescription = "缓冲中"
                            liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite
                        },
                )
            }

            state.error?.let { err ->
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        err,
                        color = MiuixTheme.colorScheme.error,
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        // 播放错误是异步出现的关键反馈，补 liveRegion 让读屏主动播报，
                        // 避免视障用户面对「进度不动」却听不到原因。
                        modifier = Modifier
                            .weight(1f)
                            .semantics {
                                contentDescription = err
                                liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite
                            },
                    )
                    // 统一走 TextActionButton：48dp 命中区 + 按压缩放 + Role.Button + 静帧降级
                    TextActionButton(
                        text = "下一首",
                        onClick = goNext,
                        color = MiuixTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }

            // 进度 + 控制：整块玻璃面板
            GlassSurface(Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .padding(top = 8.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // 时间与滑块同一视觉块
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            viewModel.formatTime(shownPosition.toLong()),
                            fontSize = MiuixTheme.textStyles.body2.fontSize,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                        Slider(
                            value = shownPosition,
                            onValueChange = { dragValue = it },
                            onValueChangeFinished = {
                                dragValue?.let { viewModel.seekTo(it.toLong()) }
                                dragValue = null
                            },
                            valueRange = 0f..duration,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                                // 读屏补齐（第159轮）：Miuix Slider 内部仅设置 progressBarRangeInfo
                                // （播报百分比），setProgress 的 description 传 null，TalkBack 用户
                                // 只听到「xx%」而不知道拖动的是播放进度。这里补内容描述，与 AppRoot
                                // 迷你条进度线的 contentDescription = "播放进度" 范式一致。Slider 内部
                                // 用普通 semantics（非 clearAndSet），本属性与进度语义合并共存，读屏
                                // 仍播报百分比；纯语义标注，不改视觉/动效/布局/拖动 seek 逻辑与任何状态。
                                .semantics { contentDescription = "播放进度" },
                        )
                        Text(
                            viewModel.formatTime(state.durationMs),
                            fontSize = MiuixTheme.textStyles.body2.fontSize,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    // 主控制：上一首 / 播放暂停 / 下一首
                    // 主键改为 64dp 圆形主色底：此前它与其它图标键同形，只靠尺寸区分，
                    // 视觉重量不足以承担「播放页唯一焦点」。
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlayerIconButton(MiuixIcons.Back, 32.dp, "上一首") { viewModel.prev() }
                        Spacer(Modifier.size(20.dp))
                        PlayerMainButton(playing = state.isPlaying) { viewModel.togglePlay() }
                        Spacer(Modifier.size(20.dp))
                        PlayerIconButton(MiuixIcons.Forward, 32.dp, "下一首") { goNext() }
                    }

                    Spacer(Modifier.height(10.dp))

                    // 次控制：收藏 / 添加到歌单 / 队列 / 分享 / 评论 / 定时 / 桌面歌词 / 设置
                    // 图标按钮热区已扩到 48dp（图标居中），故把间距从 28dp 收至 8dp，
                    // 保持与扩大前相近的视觉密度，避免按钮散开。
                    // 新增评论快捷入口后共 8 键：窄屏 / 大字号下裸横排会超出屏宽裁掉末尾按钮，
                    // 与播放模式行、设置页定时行一致改为横向可滚动；正常宽度下不产生滚动，观感不变。
                    Box(Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(actionScrollState),
                    ) {
                        PlayerIconButton(
                            if (state.current?.id in favoriteIds) MiuixIcons.FavoritesFill else MiuixIcons.Favorites,
                            26.dp,
                            if (state.current?.id in favoriteIds) "取消收藏" else "收藏",
                        ) {
                            state.current?.let { music ->
                                scope.launch { LxApp.app.favoritesRepository.toggle(music) }
                            }
                        }
                        // 对齐原版播放页 MusicAddBtn：把当前曲目加入本地歌单。
                        // 无当前曲目（冷启动空态）时按钮仍显示但点击无副作用，与原版拿到空 musicInfo 即 return 一致。
                        PlayerIconButton(MiuixIcons.AddFolder, 26.dp, "添加到歌单") {
                            if (state.current != null) showAddToList = true
                        }
                        PlayerIconButton(MiuixIcons.Layers, 26.dp, "播放队列") {
                            if (navigator.backStack.last() != Screen.PlayQueue) navigator.push(Screen.PlayQueue)
                        }
                        PlayerIconButton(MiuixIcons.Share, 26.dp, "分享") {
                            state.current?.let { music ->
                                scope.launch {
                                    val type = LxApp.app.settings.shareType.first()
                                    val nameFormat = LxApp.app.settings.shareNameFormat.first()
                                    LxApp.app.shareRepository.share(music, type, nameFormat)
                                }
                            }
                        }
                        // 评论快捷入口（对齐原版播放页 CommentBtn：横屏 Header / 竖屏 MoreBtn 常驻）。
                        // 移植版此前评论入口仅藏在歌曲长按菜单里，播放页主界面一步不可达；这里就近补一个
                        // 常驻图标键，点击复用既有 Screen.Comment 导航（AppRoot 已接线）。本地歌曲没有
                        // 评论接口，与原版一致仍显示入口——评论页会自行呈现「暂无评论」，避免用户误以为
                        // 「没有这个功能」。无当前曲目（冷启动空态）时点击无副作用。
                        PlayerIconButton(MiuixIcons.Messages, 26.dp, "查看评论") {
                            state.current?.let { music ->
                                navigator.push(
                                    Screen.Comment(
                                        musicId = music.id,
                                        musicName = music.name,
                                        musicSinger = music.singer,
                                        source = music.source,
                                        songId = music.meta.songId,
                                    ),
                                )
                            }
                        }
                        // 定时退出快捷入口（对齐原版播放页 Header 的 TimeoutExitBtn）：
                        // timeoutExitRemaining >= 0 表示定时进行中——图标主色高亮、读屏播报剩余分钟，
                        // 与原版 timeInfo.active 时按钮高亮的行为一致；未开启时静默默认色。
                        val timeoutActive = state.timeoutExitRemaining >= 0
                        val timeoutDesc = if (timeoutActive) {
                            "定时退出进行中，剩余 ${(state.timeoutExitRemaining + 59) / 60} 分钟，点击调整"
                        } else "定时退出，点击设置"
                        PlayerIconButton(
                            MiuixIcons.Timer,
                            26.dp,
                            timeoutDesc,
                            onClick = { showTimeoutShortcut = true },
                            tint = if (timeoutActive) MiuixTheme.colorScheme.primary else null,
                        )
                        // 桌面歌词快捷开关（对齐原版播放页 MoreBtn/DesktopLyricBtn 的
                        // lyric-on / lyric-off 两态）：开态用 NotesFill + 主色高亮，关态用 Notes
                        // 默认色；读屏播报当前状态。与设置弹窗同源——开启前检查悬浮窗权限，
                        // 未授权时拉起系统授权页，避免写入 true 却看不到悬浮窗。
                        val deskLyricDesc = if (desktopLyricEnabled) {
                            "桌面歌词已开启，点击关闭"
                        } else "桌面歌词已关闭，点击开启"
                        PlayerIconButton(
                            if (desktopLyricEnabled) MiuixIcons.NotesFill else MiuixIcons.Notes,
                            26.dp,
                            deskLyricDesc,
                            tint = if (desktopLyricEnabled) MiuixTheme.colorScheme.primary else null,
                        ) {
                            if (desktopLyricEnabled) {
                                viewModel.setDesktopLyricEnabled(false)
                            } else if (com.lingxu.music.core.system.DesktopLyric.canShow(overlayCtx)) {
                                viewModel.setDesktopLyricEnabled(true)
                            } else {
                                runCatching {
                                    overlayCtx.startActivity(
                                        android.content.Intent(
                                            android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            android.net.Uri.parse("package:${overlayCtx.packageName}"),
                                        ),
                                    )
                                }
                            }
                        }
                        PlayerIconButton(MiuixIcons.Settings, 26.dp, "播放设置") { showMore = true }
                    }
                    // 两侧渐隐：8 键在窄屏 / 大字号下会溢出，暗示「左右还有」。
                    // 与播放模式行同款：只在对应方向还能滚动时出现，滚到端头淡出，避免常驻遮挡端点按钮。
                    // 新增评论键后行更长，向右滚回时左侧首键也可能被裁，故补对称的左侧渐隐。
                    val actionCanScrollForward by remember {
                        derivedStateOf { actionScrollState.canScrollForward }
                    }
                    val actionCanScrollBackward by remember {
                        derivedStateOf { actionScrollState.canScrollBackward }
                    }
                    androidx.compose.animation.AnimatedVisibility(
                        visible = actionCanScrollForward,
                        modifier = Modifier.align(Alignment.CenterEnd),
                        enter = fadeIn(tween(if (reduceMotion) 0 else MotionFastMs)),
                        exit = fadeOut(tween(if (reduceMotion) 0 else MotionFastMs)),
                    ) {
                        Box(
                            Modifier
                                .width(36.dp)
                                .height(48.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        0f to androidx.compose.ui.graphics.Color.Transparent,
                                        1f to MiuixTheme.colorScheme.surface,
                                    ),
                                ),
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(
                        visible = actionCanScrollBackward,
                        modifier = Modifier.align(Alignment.CenterStart),
                        enter = fadeIn(tween(if (reduceMotion) 0 else MotionFastMs)),
                        exit = fadeOut(tween(if (reduceMotion) 0 else MotionFastMs)),
                    ) {
                        Box(
                            Modifier
                                .width(36.dp)
                                .height(48.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        0f to MiuixTheme.colorScheme.surface,
                                        1f to androidx.compose.ui.graphics.Color.Transparent,
                                    ),
                                ),
                        )
                    }
                }

                    Spacer(Modifier.height(8.dp))

                    // 播放模式：5 个长文案（「列表循环播放」「禁用歌曲切换」…）横排总宽明显超过屏宽。
                    // 此前是可横向滚动的 Row，但没有任何「还能往右滑」的视觉提示，用户
                    // 不知道末尾还有「禁用歌曲切换」。这里在右侧叠一层与背景同色的渐隐，
                    // 只有真的能继续滚动时才显示（滚到尽头自动消失），遵循可发现性而无额外操作。
                    Box(Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(modeScrollState),
                        ) {
                            PlayMode.ALL.forEach { mode ->
                                val selected = state.playMode == mode
                                // 与搜索页 FilterChip 一致：按下时底色再加深一档，
                                // 让「已按下」在选中/未选中两种状态下都能被看见。
                                val modeInteraction = remember { MutableInteractionSource() }
                                val modePressed by modeInteraction.collectIsPressedAsState()
                                // 按压缩放：此前模式 chip 是播放页内唯一「按下只有底色变化、无缩放」的可点元素，
                                // 与同页收藏/队列/设置图标键的手感不一致。补一档轻微缩放（0.94），只动 transform，
                                // 幅度比图标键（0.88）更小——chip 横向密集排列，收缩过大会互相牵动显得乱。
                                // 接入 reduceMotion：系统要求减弱动效时退化为静帧，与底色过渡的降级一致。
                                val modeScale by animateFloatAsState(
                                    targetValue = if (modePressed && !reduceMotion) 0.94f else 1f,
                                    animationSpec = Motion.press(),
                                    label = "modeChipPress",
                                )
                                // 选中态底色随模式切换渐变，而不是硬切；按下态叠加一档加深
                                val modeBg by animateColorAsState(
                                    targetValue = when {
                                        selected -> MiuixTheme.colorScheme.primary.copy(
                                            alpha = if (modePressed) 0.24f else 0.14f,
                                        )
                                        modePressed -> MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.10f)
                                        else -> androidx.compose.ui.graphics.Color.Transparent
                                    },
                                    // 减弱动效下选中底色瞬时到位，与同一 Box 内渐隐提示（下方
                                    // canScrollForward 的 fadeIn/fadeOut）的降级保持一致。
                                    animationSpec = tween(durationMillis = if (reduceMotion) 0 else MotionFastMs),
                                    label = "modeBg",
                                )
                                Text(
                                    PlayMode.label(mode),
                                    // 胶囊形：与搜索页的筛选 chip 保持同一形态语言
                                    modifier = Modifier
                                        // 按压缩放放在 clip 之前：缩放整个 chip（底色 + 文字），
                                        // 不被圆角裁剪；只动 transform，不触发重新布局。
                                        .graphicsLayer { scaleX = modeScale; scaleY = modeScale }
                                        // 命中区兜底 48dp：11dp padding 时文字高约 44dp，未达 Material 建议下限；
                                        // 与 FilterChip/RetryHint 一致，视觉仍是紧凑胶囊
                                        .minimumInteractiveComponentSize()
                                        // 用统一胶囊形状（ChipShape）：与搜索页 FilterChip 同一形态语言，
                                        // 兑现上方「胶囊形」注释；此前误用 CornerM(12dp) 显得像小按钮而非可选项。
                                        .clip(ChipShape)
                                        .background(modeBg)
                                        .clickable(
                                            interactionSource = modeInteraction,
                                            indication = null,
                                            role = Role.Tab,
                                            // 对齐原版 PlayModeBtn：切换模式后 toast 当前模式名。
                                            // 复用同页 hintText 轻提示（带读屏），零新增依赖。
                                            onClick = {
                                                viewModel.setMode(mode)
                                                hintText = "已切换：${PlayMode.label(mode)}"
                                            },
                                        )
                                        // 与 FilterChip 对齐：读屏可播报「已选中/未选中」，避免只靠颜色区分选中态
                                        .semantics { this.selected = selected }
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    color = if (selected) MiuixTheme.colorScheme.primary
                                    else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                                )
                            }
                        }
                        // 右侧渐隐：暗示「右边还有」。只在未滚到底时出现，滚到底后淡出，
                        // 避免常驻遮挡最后一个 chip。
                        val canScrollForward by remember {
                            derivedStateOf { modeScrollState.canScrollForward }
                        }
                        // 用 BoxScope 版本：外层是 Column，直接调 ColumnScope 重载会解析失败
                        androidx.compose.animation.AnimatedVisibility(
                            visible = canScrollForward,
                            modifier = Modifier.align(Alignment.CenterEnd),
                            enter = fadeIn(tween(if (reduceMotion) 0 else MotionFastMs)),
                            exit = fadeOut(tween(if (reduceMotion) 0 else MotionFastMs)),
                        ) {
                            Box(
                                Modifier
                                    .width(36.dp)
                                    .height(44.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            0f to androidx.compose.ui.graphics.Color.Transparent,
                                            1f to MiuixTheme.colorScheme.surface,
                                        ),
                                    ),
                            )
                        }
                    }
                }
            }
        }

        // 倍速/音量/定时（对应原版播放页 SettingPopup）
        if (showMore) {
            PlayerMoreSettings(
                onDismiss = { showMore = false },
                onTimeout = { minutes -> viewModel.setTimeoutExit(minutes) },
            )
        }

        // 添加到歌单（对齐原版播放页 MusicAddBtn → MusicAddModal）
        val addTarget = state.current
        if (showAddToList && addTarget != null) {
            AddToListDialog(music = addTarget, onDismiss = { showAddToList = false })
        }

        // 定时退出快捷弹窗（对齐原版播放页 Header 的 TimeoutExitBtn → TimeoutExitEditModal）
        if (showTimeoutShortcut) {
            TimeoutShortcutDialog(
                remainingSeconds = state.timeoutExitRemaining,
                onTimeout = { minutes -> viewModel.setTimeoutExit(minutes) },
                // 取消定时后复用同页 hintText 轻提示（对齐上游 timeout_exit_tip_cancel），
                // 淡入/位移/1.6s 自动淡出与读屏礼貌播报均沿用既有实现，零新增组件。
                onHint = { hintText = it },
                onDismiss = { showTimeoutShortcut = false },
            )
        }
    }
}

/**
 * 播放页「定时退出」快捷弹窗（对齐原版播放页 Header 的 TimeoutExitBtn → TimeoutExitEditModal）。
 *
 * 原版在播放页顶栏提供一键定时入口并实时显示「定时已开启，剩余 mm:ss」；移植版此前定时
 * 只藏在「播放设置」弹窗最底部，播放页对定时状态零反馈。本弹窗复用既有 viewModel.setTimeoutExit
 * （底层已支持任意分钟并做溢出钳制），提供 6 档快捷 + 自定义分钟（1~1440）+ 取消定时：
 * - 档位与自定义范围与设置页 / 原版 TimeoutExitEditModal 一致；
 * - 自定义输入内联校验，非法时「开始定时」不响应；
 * - 状态文案（剩余时间 / 等待播完）礼貌读屏播报。
 * 不改偏好键、路由、状态结构、播放内核与音源协议；GlassDialog 不用 backdrop（遵守采样边界）。
 */
@Composable
private fun TimeoutShortcutDialog(
    remainingSeconds: Int,
    onTimeout: (Int) -> Unit,
    onHint: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var customMinutes by remember { mutableStateOf("") }
    val active = remainingSeconds >= 0
    val timeText = if (active) {
        val h = remainingSeconds / 3600
        val m = (remainingSeconds % 3600) / 60
        val s = remainingSeconds % 60
        if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    } else ""
    val customMin = customMinutes.trim().toIntOrNull()
    val customInvalid = customMinutes.isNotEmpty() && (customMin == null || customMin !in 1..1440)

    GlassDialog(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 4.dp)) {
            Text("定时退出", fontSize = MiuixTheme.textStyles.title1.fontSize)
            Spacer(Modifier.size(6.dp))
            // 状态行：逐字对齐上游官方 i18n：src/lang/zh-cn.json timeout_exit_tip_on
            // 「{time} 后停止播放」（zh-tw「{time} 後停止播放」/ en-us「Stop playing after {time}」
            // 三语一致）与 timeout_exit_tip_off「设置定时停止播放」（zh-tw「設定定時停止播放」/
            // en-us「Set timer to stop playing」三语一致），由 src/components/TimeoutExitEditModal.tsx
            // 第 37/40 行 Status 组件在 exitTimeInfo.time < 0 / >= 0 时真实引用。本弹窗的
            // active = remainingSeconds >= 0 与上游 exitTimeInfo.time >= 0 等价，timeText 格式
            // 与上游 formatTime 同为 h:mm:ss / mm:ss，语义完全对应。此前自译「定时中，剩余 …」/
            // 「当前未设置定时」语义正确但非官方措辞；仅改状态行字面量，Polite liveRegion 读屏、
            // 主色高亮、字号、timeText 计算与倒计时下发逻辑一律不变。
            Text(
                if (active) "$timeText 后停止播放" else "设置定时停止播放",
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = if (active) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite },
            )
            Spacer(Modifier.size(10.dp))
            Text("快捷时长", fontSize = MiuixTheme.textStyles.body2.fontSize)
            // 6 档横滑：窄屏 / 大字号下不裁切末尾按钮，正常宽度不滚动、观感不变。
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                listOf(15, 30, 45, 60, 90, 120).forEach { min ->
                    Button(onClick = { onTimeout(min); onDismiss() }) { Text("${min}分") }
                }
            }
            Spacer(Modifier.size(10.dp))
            // 对齐原版 TimeoutExitEditModal 的任意分钟输入（1~1440），内联校验。
            androidx.compose.material3.OutlinedTextField(
                value = customMinutes,
                onValueChange = { customMinutes = it },
                // 与设置页定时弹窗同步逐字对齐上游官方 i18n：src/lang/zh-cn.json
                // timeout_exit_input_tip「输入倒计时分钟数」（zh-tw「輸入倒數計時分鐘數」/
                // en-us「Enter countdown minutes」三语一致），由 TimeoutExitEditModal.tsx:75
                // 的 Input.placeholder 真实引用。仅改 label 字面量，1..1440 校验与下发不变。
                label = { Text("输入倒计时分钟数") },
                singleLine = true,
                isError = customInvalid,
                // 超出上限时逐字对齐上游官方 i18n：src/lang/zh-cn.json timeout_exit_tip_max
                // 「最多只能设置 {num} 分钟哦」（zh-tw / en-us 三语一致），由
                // src/components/TimeoutExitEditModal.tsx:190 在 parseInt(timeStr) > MAX_MIN 时 toast；
                // 移植版在弹窗内就地回显，用户不必关闭弹窗即可修正输入。非数字输入沿用既有通用提示，
                // 主动排除上游 input_error「不要乱输好吧😡」（调侃口吻与全站风格不符）。
                supportingText = {
                    if (customInvalid) {
                        Text(
                            if (customMin != null && customMin > 1440) "最多只能设置 1440 分钟哦"
                            else "请输入 1-1440 之间的分钟数",
                        )
                    }
                },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.size(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextActionButton(
                    // 对齐上游 TimeoutExitEditModal.tsx:124 useTimeInfo：active=true 时
                    // confirmText = t('timeout_exit_btn_update')「更新定时」（三语一致）；
                    // 本弹窗的 active = remainingSeconds >= 0 与上游 active 等价，未开启时
                    // 保持「开始定时」。onClick 校验与 onTimeout 下发逻辑不变。
                    text = if (active) "更新定时" else "开始定时",
                    onClick = {
                        val min = customMinutes.trim().toIntOrNull()
                        if (min != null && min in 1..1440) {
                            onTimeout(min)
                            onDismiss()
                        }
                    },
                )
            }
            if (active) {
                Spacer(Modifier.size(8.dp))
                TextActionButton(
                    // 对齐上游 TimeoutExitEditModal.tsx:182 的 handleCancel：取消后
                    // toast(t('timeout_exit_tip_cancel'))「已取消定时停止播放」（三语一致）。
                    // 移植版此前静默关闭弹窗，用户无法确认定时是否真的取消；这里复用同页
                    // hintText 轻提示（淡入/位移 + LiveRegion.Polite + reduceMotion 静帧降级），
                    // 先关弹窗再提示，避免提示被 Dialog 遮罩挡住。onTimeout(0) 取消语义不变。
                    text = "取消定时",
                    onClick = {
                        onDismiss()
                        onHint("已取消定时停止播放")
                        onTimeout(0)
                    },
                )
            }
        }
    }
}

/**
 * 「添加到歌单」弹窗（对齐原版播放页 MusicAddBtn → MusicAddModal）。
 *
 * 复用 SongActionMenu 的二级面板同构逻辑：读取本地歌单列表，点击即写入，
 * 只调用既有 myListsRepository.load / addMusics 与 settings.addMusicLocation，
 * 不新增偏好键、状态结构、路由，也不碰播放内核与音源协议。
 *
 * 交互细节沿用全站约定：GlassDialog（不用 backdrop，避免采样边界问题）、
 * 48dp 热区的 TextActionButton（按压缩放 / Role.Button 读屏语义 / 减弱动效静帧）、
 * 空歌单给引导文案。添加结果用两阶段提示——先关列表弹窗，等退出动画走完再弹确认，
 * 避免两层遮罩叠加闪烁（与 SongActionMenu 的处理一致）。
 */
@Composable
private fun AddToListDialog(music: MusicInfo, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    var lists by remember { mutableStateOf<List<Playlist>>(emptyList()) }
    var tip by remember { mutableStateOf<String?>(null) }
    var listVisible by remember { mutableStateOf(true) }
    // 对齐原版 MusicAddModal/CreateUserList：弹窗内直接新建歌单并把当前歌曲写入。
    var showCreateList by remember { mutableStateOf(false) }
    var newListName by remember { mutableStateOf("") }
    // 对齐原版 CreateUserList.tsx：新建歌单同名时先二次确认（list_duplicate_tip），
    // 与「我的列表」页新建入口同一语义。null = 无待确认项。
    var pendingCreateName by remember { mutableStateOf<String?>(null) }

    // 新建歌单并写入当前歌曲的实际落盘逻辑；直接创建与「同名继续创建」两条路径共用，
    // 保证确认前后行为完全一致，不重复协程代码。仅复用既有 repository，零新增依赖。
    fun doCreateAndAdd(name: String) {
        showCreateList = false
        scope.launch {
            val ok = runCatching {
                val list = LxApp.app.myListsRepository.create(name)
                val location = LxApp.app.settings.addMusicLocation.first()
                LxApp.app.myListsRepository.addMusics(list.id, listOf(music), location)
            }.isSuccess
            kotlinx.coroutines.delay(150)
            tip = if (ok) "已新建「$name」并添加歌曲" else "创建失败，请稍后重试"
        }
    }

    LaunchedEffect(Unit) {
        lists = runCatching { LxApp.app.myListsRepository.load() }.getOrDefault(emptyList())
    }

    /** 先关列表弹窗（播退出动画），稍后再弹提示，避免两层遮罩叠加闪烁 */
    fun finishAsync(msg: String, block: suspend () -> Unit) {
        listVisible = false
        scope.launch {
            kotlinx.coroutines.delay(150)
            val ok = runCatching { block() }.isSuccess
            tip = if (ok) msg else "添加失败，请稍后重试"
        }
    }

    if (listVisible) GlassDialog(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 4.dp)) {
            Text("添加到歌单", fontSize = MiuixTheme.textStyles.title1.fontSize)
            Spacer(Modifier.height(10.dp))
            Text(
                "${music.name} — ${music.singer}",
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            if (lists.isEmpty()) {
                Text(
                    "还没有本地歌单，可在下方直接新建",
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                lists.forEach { list ->
                    TextActionButton(
                        text = "${list.name}（${list.musics.size} 首）",
                        onClick = {
                            finishAsync("已添加到「${list.name}」") {
                                val location = LxApp.app.settings.addMusicLocation.first()
                                LxApp.app.myListsRepository.addMusics(list.id, listOf(music), location)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(2.dp))
                }
            }
            // 对齐原版 MusicAddModal/List 的虚线「新建」入口：不必退出到「我的列表」页。
            // 先收起列表弹窗，待退出动画走完再弹输入框，避免两层遮罩叠加闪烁。
            TextActionButton(
                text = "+ 新建歌单并添加",
                onClick = {
                    listVisible = false
                    scope.launch {
                        kotlinx.coroutines.delay(150)
                        newListName = ""
                        showCreateList = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = onDismiss) { Text("关闭") }
            }
        }
    }

    tip?.let { msg ->
        GlassDialog(onDismissRequest = { tip = null; onDismiss() }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text(msg, fontSize = MiuixTheme.textStyles.body1.fontSize)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { tip = null; onDismiss() }) { Text("好") }
                }
            }
        }
    }

    // 弹窗内新建歌单（对齐原版 MusicAddModal/CreateUserList）：
    // 创建成功后立即把当前歌曲写入新列表，比原版「先建再点一次」少一步；
    // 只复用既有 myListsRepository.create/addMusics 与 settings.addMusicLocation，
    // 不新增偏好键、状态结构或路由，也不碰播放内核与音源协议。
    if (showCreateList) {
        GlassDialog(onDismissRequest = { showCreateList = false; onDismiss() }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("新建歌单", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.height(12.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = newListName,
                    onValueChange = { newListName = it },
                    placeholder = { Text("歌单名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "创建后会立即把「${music.name}」加入新歌单",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { showCreateList = false; onDismiss() }) { Text("取消") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        val name = newListName.trim()
                        if (name.isNotBlank()) {
                            // 对齐原版 CreateUserList：同名先二次确认，非同名走原路径零突变。
                            if (lists.any { it.name == name }) {
                                showCreateList = false
                                pendingCreateName = name
                            } else {
                                doCreateAndAdd(name)
                            }
                        }
                    }) { Text("创建并添加") }
                }
            }
        }
    }

    // 同名确认弹窗（对齐原版 CreateUserList.tsx 的 confirmDialog + list_duplicate_tip）。
    // 位于新建弹窗之后：点「创建并添加」时先关 showCreateList 再置 pendingCreateName，
    // 避免两层 Dialog 叠加。确认后走同一 doCreateAndAdd，取消则什么都不做。
    pendingCreateName?.let { name ->
        GlassDialog(onDismissRequest = { pendingCreateName = null; onDismiss() }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("同名列表", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.height(12.dp))
                Text("已存在同名列表「${name}」，是否继续创建并添加？", fontSize = MiuixTheme.textStyles.body1.fontSize)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { pendingCreateName = null; onDismiss() }) { Text("取消") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        pendingCreateName = null
                        doCreateAndAdd(name)
                    }) { Text("继续创建") }
                }
            }
        }
    }
}

/** 逐句定位线的时间戳：与原版 formatPlayTime2 同一语义（M:SS），负时间钳到 0。 */
private fun formatLyricTime(timeMs: Long): String {
    val seconds = timeMs.coerceAtLeast(0L) / 1000L
    return "${seconds / 60L}:${(seconds % 60L).toString().padStart(2, '0')}"
}

/**
 * 歌词视图：LazyColumn 承载，滚动到当前行。
 *
 * 首尾各放一个约为可视高度 40% 的占位 item，让首/末行也能停在居中位置；
 * 滚动时给一个负偏移，使当前行停在距顶部 edgePad 处（≈垂直居中），
 * 而不是被 animateScrollToItem 顶到列表顶部。
 */
@Composable
private fun LyricView(
    lyricLines: List<LyricLine>,
    currentIndex: Int,
    currentId: String?,
    modifier: Modifier = Modifier,
    fontScale: Float = 1f,
    zoomActive: Boolean = false,
    showTranslation: Boolean = true,
    showRoma: Boolean = false,
    // 原版 playDetail.style.align：left/center/right 三档；移植版此前用 Boolean 只能表达两档。
    // 改为直接传偏好值字符串，在此映射为 Alignment.Horizontal，未知值回退 left（老用户零突变）。
    align: String = "left",
    showPlayLine: Boolean = false,
    fontShadow: Boolean = false,
    reduceMotion: Boolean = false,
    // 原版 Lyric.tsx 的 onScrollEndDrag：手动滚动歌词后 3 秒无操作自动回到当前播放行。
    // 移植版此前只有「回到当前歌词」手动按钮，缺少这条自动归位行为。0 表示关闭（预览/测试用）。
    autoReturnMs: Long = 3000L,
    isPlaying: Boolean = false,
    onSeek: (Long) -> Unit = {},
) {
    val horizontal = when (align) {
        "center" -> Alignment.CenterHorizontally
        "right" -> Alignment.End
        else -> Alignment.Start
    }
    if (lyricLines.isEmpty()) {
        // 与全站空态统一：居中 + 占位图标 + 入场淡入上浮；此处是全站最后一处裸文字空态。
        // 图标沿用已导入的 Favorites（歌词/收藏语义相近），减弱动效时静帧。
        EmptyHint(icon = MiuixIcons.Favorites, text = "暂无歌词", modifier = modifier)
        return
    }
    val listState = rememberLazyListState()
    val baseSp = (MiuixTheme.textStyles.body2.fontSize.value * fontScale).sp

    // 自动跟随开关：用户手动触摸歌词列表时暂停跟随，避免每句切换都把正在回看的歌词拽回当前行。
    // 以 currentId 为 key：切到下一首时自动恢复跟随。点「回到当前歌词」也恢复。
    var followCurrent by remember(currentId) { mutableStateOf(true) }
    // 手动滚动计数：每次手指按下 +1，作为归位计时器的 key。用户连续回看时，新的按下会
    // 取消上一次计时并重新开始，保证「最后一次触摸后 3 秒」才归位（对齐原版 onScrollEndDrag
    // 的 clearTimeout + 重新 setTimeout 语义），不会在用户正读歌词时突然把他拽回当前行。
    var manualScrollEpoch by remember(currentId) { mutableIntStateOf(0) }

    // 原版 Lyric.tsx onScrollEndDrag：手动滚动后 3 秒无操作、且正在播放时自动回到当前行，
    // 同时收起定位线与「回到当前歌词」入口（两者都由 followCurrent 派生，归位即自动消失）。
    // 移植版此前只有手动按钮，回看后需用户自己点一下才归位，与原版观感不一致，这里补齐。
    // LaunchedEffect 随 key 变化自动取消旧协程：新触摸/切歌/恢复跟随时不会留下过期定时器。
    // autoReturnMs<=0 表示关闭；暂停时不自动归位（原版 if (!isPlay) return），让用户能静止回看。
    if (autoReturnMs > 0L) {
        LaunchedEffect(followCurrent, manualScrollEpoch, currentId, isPlaying, autoReturnMs) {
            if (!followCurrent && isPlaying) {
                delay(autoReturnMs)
                followCurrent = true
            }
        }
    }

    BoxWithConstraints(modifier) {
        val edgePad = maxHeight * 0.4f
        val edgePadPx = with(LocalDensity.current) { edgePad.roundToPx() }
        // 逐句定位线（对应原版 PlayLine）：手动回看时，取距顶部 40% 视线最近的一句歌词。
        // 只读 LazyList 的布局信息，不额外测量、不拦截手势；跟随自动滚动时不显示。
        val playLineIndex by remember(lyricLines, edgePadPx) {
            derivedStateOf {
                val info = listState.layoutInfo
                val focusY = info.viewportStartOffset + edgePadPx
                info.visibleItemsInfo
                    // LazyColumn 的第 0 项是首部占位，歌词下标 = item.index - 1
                    .filter { it.index in 1..lyricLines.size }
                    .minByOrNull { item -> abs((item.offset + item.size / 2f) - focusY) }
                    ?.index?.minus(1)
            }
        }
        val targetLine = playLineIndex?.takeIf { it in lyricLines.indices }
        // 用弹簧缓动替换默认的瞬时滚动：歌词跟着唱「滑」到位，而不是一格一格跳。
        // followCurrent 作为 key：恢复跟随时立即把当前行滑回居中位置。
        // 注意：animateScrollToItem 是协程动画，不受 Compose「动画时长缩放」影响 —— 系统
        // 开启「移除动画」时它仍会滑动。这里显式短路为瞬时跳转，与前庭无障碍要求一致。
        LaunchedEffect(currentIndex, edgePadPx, currentId, followCurrent) {
            if (currentIndex >= 0 && followCurrent) {
                // +1 跳过首部占位 item
                if (reduceMotion) {
                    listState.scrollToItem(currentIndex + 1, scrollOffset = -edgePadPx)
                } else {
                    listState.animateScrollToItem(currentIndex + 1, scrollOffset = -edgePadPx)
                }
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                // 只观察 touch down、不消费手势，LazyColumn 自身的滚动/点击不受影响。
                // 一旦用户手指按下歌词区，说明想手动回看，暂停自动跟随。
                .pointerInput(currentId) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        followCurrent = false
                        // 每次新的按下都让归位计时器重新计时（LaunchedEffect 随该 key 重启）：
                        // 连续回看时不会在上一次触摸的 3 秒到点后把用户拽回。
                        manualScrollEpoch++
                        // 等本次手势的所有手指抬起，期间不重复置位
                        do {
                            val event = awaitPointerEvent()
                        } while (event.changes.any { it.pressed })
                    }
                },
            horizontalAlignment = horizontal,
        ) {
            item { Spacer(Modifier.height(edgePad)) }
            items(count = lyricLines.size) { index ->
                LyricLineRow(
                    line = lyricLines[index],
                    isCurrent = index == currentIndex,
                    baseSp = baseSp,
                    zoomActive = zoomActive,
                    showRoma = showRoma,
                    showTranslation = showTranslation,
                    horizontal = horizontal,
                    fontShadow = fontShadow,
                    reduceMotion = reduceMotion,
                    onSeek = { timeMs ->
                        // 点歌词跳转是主动定位：恢复自动跟随，让列表跟着新的播放位置继续走
                        followCurrent = true
                        onSeek(timeMs)
                    },
                )
            }
            item { Spacer(Modifier.height(edgePad)) }
        }

        // 原版 Vertical/Lyric.tsx 的 fadingEdgeLength={100}：歌词列表上下缘柔和淡出，
        // 滚出视区的歌词不再在容器边界被硬切断。历史多轮以「Modifier.fadingEdge 为实验性
        // API、本地无法编译验证」为由跳过；这里改用稳定的 Box + verticalGradient 遮罩，
        // 视觉等价且不触碰任何实验 API。
        // - 纯绘制层：无 pointerInput/clickable，点击与滚动照常穿透到 LazyColumn，
        //   点歌词跳转、手动回看、自动跟随均不受影响；
        // - 只覆盖上下缘，中间视区无遮挡；高度取 100dp 并在窄屏收至 25% 视高以内，
        //   避免横屏/小窗下遮住大半歌词（保守低风险）；
        // - 静态视觉遮罩而非动画，无需 LocalReduceMotion 降级；底色取 colorScheme.surface
        //   自适应明暗，与同页次控制行/播放模式行的渐隐语言一致。
        val edgeFadeBg = MiuixTheme.colorScheme.surface
        val edgeFadeH = 100.dp.coerceAtMost(maxHeight * 0.25f)
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(edgeFadeH)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(edgeFadeBg, androidx.compose.ui.graphics.Color.Transparent),
                    ),
                ),
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(edgeFadeH)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(androidx.compose.ui.graphics.Color.Transparent, edgeFadeBg),
                    ),
                ),
        )

        // 原版 PlayLine：手动回看时叠加一条虚线刻度 + 该句时间戳 + 跳转按钮。
        // 只动 alpha 淡入淡出（transform/opacity 类），不触发列表重新布局；
        // 系统要求减弱动效时瞬时到位，避免滚动回看时反复淡变干扰阅读。
        AnimatedVisibility(
            visible = showPlayLine && !followCurrent && targetLine != null,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = edgePad),
            enter = fadeIn(tween(if (reduceMotion) 0 else MotionIconFadeMs)),
            exit = fadeOut(tween(if (reduceMotion) 0 else 120)),
        ) {
            val lineIndex = targetLine
            if (lineIndex != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .padding(horizontal = 12.dp),
                ) {
                    // 虚线：与原版 dashed border 相同的视觉语言，但用 drawBehind 绘制，
                    // 不增加一个占位的布局节点。颜色需在 Composable 作用域先取出，
                    // drawBehind 的绘制 lambda 内不能读 MiuixTheme 的 CompositionLocal。
                    val lineColor = MiuixTheme.colorScheme.primary.copy(alpha = 0.55f)
                    Box(
                        Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth()
                            .height(1.dp)
                            .drawBehind {
                                drawLine(
                                    color = lineColor,
                                    start = androidx.compose.ui.geometry.Offset(0f, size.height / 2f),
                                    end = androidx.compose.ui.geometry.Offset(size.width, size.height / 2f),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                                )
                            },
                    )
                    Row(
                        Modifier.align(Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            formatLyricTime(lyricLines[lineIndex].timeMs),
                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                            color = MiuixTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.size(8.dp))
                        // 点按热区对齐全站 Dimens.TouchTarget（48dp）：此前硬编码 44dp，
                        // 比无障碍最小热区小 4dp，与同页其它可点入口不一致。
                        // 按压反馈：此前这是播放页唯一「按下只有系统方角涟漪、无缩放」的可点图标，
                        // 与同页 PlayerIconButton/BackIconButton/mode chip 的统一手感不一致。补齐
                        // indication=null + 轻微缩放（0.88，与图标按钮同档），只动 transform 不触发布局；
                        // 减弱动效（reduceMotion）时退化为静帧，与全站降级约定一致。
                        val jumpInteraction = remember { MutableInteractionSource() }
                        val jumpPressed by jumpInteraction.collectIsPressedAsState()
                        val jumpScale by animateFloatAsState(
                            targetValue = if (jumpPressed && !reduceMotion) 0.88f else 1f,
                            animationSpec = Motion.press(),
                            label = "lyricJumpPress",
                        )
                        Box(
                            Modifier
                                .size(Dimens.TouchTarget)
                                // 缩放置于 clip/background 之前：整圆（底色 + 图标）一起收缩，
                                // 不被圆形裁剪；只动 transform，不触发重新测量布局。
                                .graphicsLayer { scaleX = jumpScale; scaleY = jumpScale }
                                .clip(CircleShape)
                                .background(MiuixTheme.colorScheme.primary.copy(alpha = 0.14f))
                                .clickable(
                                    interactionSource = jumpInteraction,
                                    indication = null,
                                    role = Role.Button,
                                    onClickLabel = "跳转到该句歌词",
                                ) {
                                    // 与原版 handlePlayLine 一致：跳到该句并恢复自动跟随。
                                    followCurrent = true
                                    onSeek(lyricLines[lineIndex].timeMs)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                MiuixIcons.Play,
                                contentDescription = null,
                                tint = MiuixTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // 手动回看时浮出「回到当前歌词」入口，点击后恢复自动跟随并把当前行滑回居中。
        // 放在 LazyColumn 之后（BoxWithConstraints 内叠层），不占用列表布局、不遮挡歌词。
        // 用 AnimatedVisibility 淡入上浮，避免回看时按钮突然出现打断阅读。
        // 减弱动效时淡入与位移都瞬时到位，避免按钮上浮干扰前庭敏感用户。
        AnimatedVisibility(
            visible = !followCurrent && currentIndex >= 0,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
            enter = fadeIn(tween(if (reduceMotion) 0 else MotionIconFadeMs)) +
                slideInVertically(tween(if (reduceMotion) 0 else MotionIconFadeMs)) { it / 2 },
            exit = fadeOut(tween(if (reduceMotion) 0 else 120)) +
                slideOutVertically(tween(if (reduceMotion) 0 else 120)) { it / 2 },
        ) {
            GlassSurface(
                // 补 Role.Button：该浮层是「回到当前歌词」的可点入口，读屏可识别为按钮。
                // 通过 GlassSurface 的 role 参数传入（而非外部 semantics，避免与内部 clickable
                // 语义节点分离），点击与入场动效均不变。
                role = Role.Button,
                shape = RoundedCornerShape(Dimens.CardCorner),
                onClick = { followCurrent = true },
            ) {
                // 热区对齐全站 Dimens.TouchTarget（48dp）：此前 content 仅 vertical=8dp 内边距，
                // 实测高度约 33dp，低于无障碍最小热区，与紧邻的歌词跳转图标（第152轮已补至 48dp）
                // 不一致。用 heightIn(min) 只抬内容最小高度——不改 GlassSurface 的点击/入场动效，
                // 不触碰 backdrop 采样边界；视觉尺寸几乎不变（仅上下各多约 7dp 留白）。
                Text(
                    "回到当前歌词",
                    modifier = Modifier
                        .heightIn(min = Dimens.TouchTarget)
                        .padding(horizontal = 16.dp),
                    color = MiuixTheme.colorScheme.primary,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                )
            }
        }
    }
}

/** 单行歌词：当前行用动画过渡到高亮色与放大字号 */
@Composable
private fun LyricLineRow(
    line: LyricLine,
    isCurrent: Boolean,
    baseSp: TextUnit,
    zoomActive: Boolean,
    showRoma: Boolean,
    showTranslation: Boolean,
    horizontal: Alignment.Horizontal,
    fontShadow: Boolean = false,
    reduceMotion: Boolean = false,
    onSeek: (Long) -> Unit,
) {
    // 歌词行高亮过渡在减弱动效时瞬时到位：颜色、透明度随系统开关一起降级，
    // 尤其是 1.4x 的当前行缩放（每切一句歌词都会触发、transform 类动画），
    // 对前庭敏感用户是持续可见的位移，应与同文件封面/按钮动画保持一致。
    val lyricDuration = if (reduceMotion) 0 else 260
    val color by animateColorAsState(
        targetValue = if (isCurrent) MiuixTheme.colorScheme.primary
        else MiuixTheme.colorScheme.onSurfaceVariantSummary,
        animationSpec = tween(lyricDuration),
        label = "lyricColor",
    )
    // 非当前行半透明、当前行全亮，配合颜色与缩放形成层次
    val lineAlpha by animateFloatAsState(
        targetValue = if (isCurrent) 1f else 0.55f,
        animationSpec = tween(lyricDuration),
        label = "lyricAlpha",
    )
    // 当前行放大：用 graphicsLayer 的 transform 而不是改 fontSize。
    // 改字号会让行高随动画逐帧变化 → LazyColumn 反复重新测量，切行时整列表抖动，
    // 大字号 + 长歌词下尤其明显。transform 只影响绘制，不触发布局。
    // transformOrigin 跟随对齐方向，避免居/左对齐时放大内容从中心外溢。
    val scale by animateFloatAsState(
        targetValue = if (zoomActive && isCurrent) 1.4f else 1f,
        animationSpec = tween(lyricDuration),
        label = "lyricScale",
    )
    // 变换原点随对齐档位走：左→0、居中→0.5、右→1，放大时文字始终朝远离所在边缘的方向生长，
    // 不会因新增「居右」档而从错误的一侧外溢。用 animateFloatAsState 平滑过渡（纯 transform，
    // 不触发布局），时长复用 lyricDuration：减弱动效时为 0，瞬时到位。
    val originTarget = when (horizontal) {
        Alignment.CenterHorizontally -> 0.5f
        Alignment.End -> 1f
        else -> 0f
    }
    val originX by animateFloatAsState(
        targetValue = originTarget,
        animationSpec = tween(lyricDuration),
        label = "lyricOriginX",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = lineAlpha
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(originX, 0.5f)
            }
            // 点歌词跳到对应时间（对应原版「点歌词调进度」）
            // 补 Role.Button 语义，读屏可识别为可操作的跳转项而非普通文本
            .clickable(role = Role.Button, onClickLabel = "跳转到该句歌词") { onSeek(line.timeMs) }
            .padding(vertical = 5.dp),
        horizontalAlignment = horizontal,
    ) {
        Text(
            line.text,
            fontSize = baseSp,
            color = color,
            // 原版 theme.fontShadow：给歌词文字一层轻投影，浅色封面/壁纸下更清晰。
            // 只改绘制样式，不改字号与行高，因此不会引起列表重新测量。
            style = if (fontShadow) {
                androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.45f),
                        offset = androidx.compose.ui.geometry.Offset(0f, 1f),
                        blurRadius = 4f,
                    ),
                )
            } else {
                androidx.compose.ui.text.TextStyle.Default
            },
        )
        // 罗马音/翻译副行字号随主歌词等比缩放（原版 Lyric.tsx 用 size * 0.8）：
        // 此前固定 footnote1，用户调大「歌词字号」时主行变大、副行不变，层级失衡。
        // 用 baseSp（已含 fontScale）乘 0.8，字号设置对两行一致生效，且不引入新变量。
        val subSp = baseSp * 0.8f
        if (showRoma) {
            line.roma?.let { roma ->
                Text(
                    roma,
                    fontSize = subSp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
        if (showTranslation) {
            line.translation?.let { tr ->
                Text(
                    tr,
                    fontSize = subSp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }
}

/** 播放页图标按钮：去掉水波纹，只保留点击热区；热区最小 48dp，视觉尺寸不变 */
@Composable
private fun PlayerIconButton(
    icon: ImageVector,
    size: Dp,
    contentDescription: String,
    // 可选着色：定时快捷按钮激活时用主色高亮表达「定时进行中」。默认 null 走 Miuix 图标默认色，
    // 对全部既有调用零影响；用 animateColorAsState 让激活/关闭的颜色切换平滑（减弱动效静帧）。
    tint: androidx.compose.ui.graphics.Color? = null,
    // onClick 必须保持在最后：既有调用普遍用尾随 lambda，尾随 lambda 只能对应最后一个参数。
    onClick: () -> Unit,
) {
    // Miuix 的 Icon 没有按压态，这里自己做：按下缩到 0.88，松手弹回，给按钮明确的触感。
    // 与 PlayerMainButton / BackIconButton 一致：减弱动效时退化为静帧，不做缩放。
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.88f else 1f,
        animationSpec = Motion.press(),
        label = "btnScale",
    )
    // 着色：未指定 tint 时保持 Miuix 图标默认样式；指定时平滑过渡（减弱动效静帧）。
    val resolvedTint = tint?.let { target ->
        animateColorAsState(
            targetValue = target,
            animationSpec = tween(durationMillis = if (reduceMotion) 0 else MotionFastMs),
            label = "btnTint",
        ).value
    }
    // 热区至少 48dp（Material 无障碍最小目标）；主播放键本身 64dp 则保持原尺寸。
    // 用 Box 承载点击与缩放动画，Icon 只用 size 控制视觉大小，二者解耦。
    val hitSize = if (size >= 48.dp) size else 48.dp
    Box(
        modifier = Modifier
            .size(hitSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                indication = null,
                interactionSource = interaction,
                // 与 BackIconButton / TextActionButton 一致补 Role.Button：
                // 内层 Icon 的 contentDescription 会被读屏报成「图像」，加 role 后才是「按钮」，
                // 视障用户可正确识别这些播放控制键。仅语义变化，行为不变。
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // 播放/暂停图标淡入淡出切换，避免同一位置硬切造成「闪一下」
        Crossfade(
            targetState = icon,
            // 减弱动效下瞬时切换（静帧降级）；图标淡变是纯装饰，不需要保留
            animationSpec = tween(durationMillis = if (reduceMotion) 0 else MotionIconFadeMs),
            label = "playerIcon",
        ) { shownIcon ->
            Icon(
                shownIcon,
                contentDescription = contentDescription,
                modifier = Modifier.size(size),
                // 未指定时 Color.Unspecified → Icon 走 LocalContentColor 默认行为，零影响。
                tint = resolvedTint ?: androidx.compose.ui.graphics.Color.Unspecified,
            )
        }
    }
}

/**
 * 主播放 / 暂停键：64dp 圆形主色底 + 反色图标，按下时整圆缩放并加深底色。
 *
 * 与次级图标键的 0.88 缩放形成层次（主键幅度更大、底色变深），
 * 系统要求减弱动效时只保留颜色变化，不做缩放。
 */
@Composable
private fun PlayerMainButton(playing: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.92f else 1f,
        // 主播放键属于「低频、明显」档，沿用原 420 刚度的 emphasized（见 Motion.kt 分档定义）
        animationSpec = Motion.emphasized(),
        label = "mainBtnScale",
    )
    val bg by animateColorAsState(
        targetValue = if (pressed) {
            MiuixTheme.colorScheme.primary.copy(alpha = 0.82f)
        } else {
            MiuixTheme.colorScheme.primary
        },
        // 减弱动效下底色瞬时到位，与同函数按压缩放的静帧降级保持一致
        // 160ms 等值收敛到 MotionFastMs（与全站短交互时长统一，数值不变）
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else MotionFastMs),
        label = "mainBtnBg",
    )
    Box(
        modifier = Modifier
            .size(64.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(bg)
            .clickable(
                indication = null,
                interactionSource = interaction,
                // 主播放键同样补 Role.Button，读屏识别为按钮（同 PlayerIconButton）
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(
            targetState = playing,
            // 减弱动效下瞬时切换（静帧降级），与主键缩放/底色的降级一致
            animationSpec = tween(durationMillis = if (reduceMotion) 0 else MotionIconFadeMs),
            label = "mainBtnIcon",
        ) { isPlaying ->
            Icon(
                if (isPlaying) MiuixIcons.Pause else MiuixIcons.Play,
                contentDescription = if (isPlaying) "暂停" else "播放",
                tint = MiuixTheme.colorScheme.onPrimary,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

/** 播放页更多设置：倍速 / 音量 / 定时停止（对应原版播放页 SettingPopup） */
@Composable
private fun PlayerMoreSettings(
    onDismiss: () -> Unit,
    onTimeout: (Int) -> Unit,
) {
    val rate by LxApp.app.settings.playbackRate.collectAsState(initial = 1f)
    val volume by LxApp.app.settings.volume.collectAsState(initial = 1f)
    // 原版播放页 SettingPopup 提供歌词字号/对齐（见 SettingPopup/index.tsx）：
    // 移植版此前只在「设置 → 歌词设置」里可调，播放中要跳出页面。这里就近提供，直读直写既有偏好。
    val lyricFontSize by LxApp.app.settings.lyricFontSize.collectAsState(initial = 1f)
    val lyricAlign by LxApp.app.settings.lyricAlign.collectAsState(initial = "left")
    // 原版播放页 SettingPopup 首项 SettingLyricProgress（playDetail.isShowLyricProgressSetting）：
    // 移植版此前只在「设置 → 歌词设置」提供，播放中想开关需跳出播放页。这里就近补入口，直读直写既有偏好。
    val showLyricProgress by LxApp.app.settings.showLyricProgress.collectAsState(initial = false)
    // 原版播放页 MoreBtn 提供桌面歌词快捷开关（DesktopLyricBtn），移植版此前只能去设置页。
    // 这里就近提供开/关：读既有偏好，开启时复用 ViewModel 的 start（含权限兜底），零新增偏好。
    val desktopLyricEnabled by LxApp.app.settings.desktopLyricEnabled.collectAsState(initial = false)
    // 原版 DesktopLyricBtn 长按切换位置锁定（desktopLyric.isLock），移植版此前只能去设置页。
    // 这里就近提供开/关：读既有偏好，写入由 LxApp 的 Flow 监听实时同步给悬浮窗，零新增偏好键。
    val desktopLyricLocked by LxApp.app.settings.desktopLyricLocked.collectAsState(initial = false)
    val scope = rememberCoroutineScope()
    val viewModel: PlayerViewModel = viewModel()
    // 滑块用本地态：每次 onValueChange 都写 DataStore 会让显示值等回写，拖动时抖动/回弹
    var localRate by remember(rate) { mutableStateOf(rate) }
    var localVolume by remember(volume) { mutableStateOf(volume) }
    var localLyricFontSize by remember(lyricFontSize) { mutableStateOf(lyricFontSize) }
    GlassDialog(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 4.dp)) {
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json play_detail_setting_title
            // 「播放器设置」（zh-tw「播放器設定」/ en-us「Player Options」），对应上游
            // PlayDetail/components/SettingPopup/index.tsx 的 Popup title（本弹窗即其移植）。
            // 注意与设置页分区标题「播放设置」(setting_player) 区分：上游二者是不同文案，
            // 此前误用同一简称，本处只改播放页弹窗标题，设置页分区标题保持不变。
            Text("播放器设置", fontSize = MiuixTheme.textStyles.title1.fontSize)
            Spacer(Modifier.size(12.dp))
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json play_detail_setting_playback_rate
            // 「播放速率」（zh-tw「播放速率」/ en-us「Playback Rate」），对应上游播放页
            // SettingPopup/settings/SettingPlaybackRate.tsx 的标题 t('play_detail_setting_playback_rate')。
            // 移植版此前写「播放倍速」，与官方术语不一致；本处只改标题用词，数值 xx% 保留
            // （移植版把上游独立的数值行合并进标题，属紧凑设计，不动）。
            Text("播放速率 ${(localRate * 100).toInt()}%", fontSize = MiuixTheme.textStyles.body2.fontSize)
            Slider(
                value = localRate,
                onValueChange = { localRate = it },
                onValueChangeFinished = { viewModel.setPlaybackRate(localRate) },
                valueRange = 0.5f..3f,
                // 读屏补齐（第160轮）：同第159轮主进度 Slider，Miuix Slider 内部仅有
                // progressBarRangeInfo（播报百分比）、setProgress(description=null)，TalkBack
                // 只念「xx%」不知对象。补内容描述与上方「播放速率 xx%」标题语义一致；Slider
                // 内部普通 semantics（非 clearAndSet），与进度语义合并共存、不覆盖百分比。
                // 纯语义标注，不改视觉/动效/布局与拖动/setPlaybackRate 逻辑。
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "播放速率" },
            )
            // 对齐原版播放页 SettingPopup 的「重置播放速率」按钮（SettingPlaybackRate.tsx:44-52/69）：
            // 一键回到 1.0x。移植版此前只有滑块，需手动拖回。复用全站 TextActionButton 获得
            // 48dp 热区、按压缩放、Role.Button 读屏语义与减弱动效静帧降级，零新增偏好/依赖。
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json play_detail_setting_playback_rate_reset
            // 「重置」（zh-tw「重設」/ en-us「Reset」三语一致），对应
            // SettingPlaybackRate.tsx:69 的 <ButtonPrimary>{t('...')}</ButtonPrimary>。
            // 移植版此前写「重置为 1.0x」——语义正确但非官方术语；本处只改按钮显示文案，
            // 「回到 1.0x」的含义由紧邻上方的「播放速率 100%」标题与滑块位置承载，不丢信息。
            // 按钮形态（TextActionButton 右对齐紧凑设计，上游为 ButtonPrimary 撑满宽）属移植版
            // 一贯紧凑取舍，历轮保留；onClick 回到 1.0x 的逻辑、滑块/动效/主题/布局全不变。
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextActionButton(
                    text = "重置",
                    onClick = {
                        localRate = 1f
                        viewModel.setPlaybackRate(1f)
                    },
                )
            }
            Spacer(Modifier.size(8.dp))
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json play_detail_setting_volume
            // 「音量大小」（zh-tw「音量大小」/ en-us「Volume」），对应上游播放页
            // SettingPopup/settings/SettingVolume.tsx 的标题 t('play_detail_setting_volume')。
            // 移植版此前写「音量」，与官方术语不一致；本处只改标题用词，数值 xx% 保留
            // （移植版把上游独立的数值行合并进标题，属紧凑设计，不动）。
            Text("音量大小 ${(localVolume * 100).toInt()}%", fontSize = MiuixTheme.textStyles.body2.fontSize)
            Slider(
                value = localVolume,
                onValueChange = { localVolume = it },
                onValueChangeFinished = { viewModel.setVolume(localVolume) },
                valueRange = 0f..1f,
                // 读屏补齐（第160轮）：同第159轮主进度 Slider 范式，TalkBack 只念百分比不知对象，
                // 补内容描述与上方「音量大小 xx%」标题语义一致；普通 semantics 与进度语义合并共存。
                // 纯语义标注，不改视觉/动效/布局与拖动/setVolume 逻辑。
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "音量大小" },
            )
            Spacer(Modifier.size(8.dp))
            // 歌词字体大小（对齐上游 play_detail_setting_lrc_font_size「歌词字体大小」，三语一致；
            // 对应 playDetail.vertical.style.lrcFontSize）：0.8~1.8 档，松手落盘。
            Text("歌词字体大小 ${(localLyricFontSize * 100).toInt()}%", fontSize = MiuixTheme.textStyles.body2.fontSize)
            Slider(
                value = localLyricFontSize,
                onValueChange = { localLyricFontSize = it },
                onValueChangeFinished = {
                    val v = localLyricFontSize.coerceIn(0.8f, 1.8f)
                    scope.launch { LxApp.app.settings.setLyricFontSize(v) }
                },
                valueRange = 0.8f..1.8f,
                // 读屏补齐（第160轮）：同第159轮主进度 Slider 范式，TalkBack 只念百分比不知对象，
                // 补内容描述与上方「歌词字体大小 xx%」标题语义一致；普通 semantics 与进度语义合并共存。
                // 纯语义标注，不改视觉/动效/布局与拖动/setLyricFontSize(coerceIn) 落盘逻辑。
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "歌词字体大小" },
            )
            // 歌词对齐方式（对齐上游 play_detail_setting_lrc_align「歌词对齐方式」及
            // play_detail_setting_lrc_align_left/center/right「居左/居中/居右」，三语一致）。
            // 对应原版 playDetail.style.align 的 left/center/right 三档，与 ALIGN_LIST 对齐。
            // 此前移植版只有两档、用「左对齐/右对齐」自译；本轮补齐居右并逐字对齐官方术语。
            // 沿用全站公共 FilterChip：自带按压缩放、选中态渐变、48dp 热区与读屏「已选中」语义。
            Spacer(Modifier.size(6.dp))
            Text("歌词对齐方式", fontSize = MiuixTheme.textStyles.body2.fontSize)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("left" to "居左", "center" to "居中", "right" to "居右").forEach { (id, label) ->
                    FilterChip(
                        label = label,
                        selected = lyricAlign == id,
                        onClick = { scope.launch { LxApp.app.settings.setLyricAlign(id) } },
                    )
                }
            }
            // 歌词进度定位线（原版播放页 SettingPopup 首项 SettingLyricProgress，
            // 对应偏好 playDetail.isShowLyricProgressSetting，渲染层 LyricView 早已支持）：
            // 标题逐字对齐上游 play_detail_setting_show_lyric_progress_setting
            //「允许通过拖拽歌词调整播放进度」（三语一致）；此前移植版用自译短名。
            // 移植版此前把开关只放在设置页，播放中无法就近切换。这里补开/关两档，
            // 复用全站 FilterChip：48dp 热区、按压缩放、选中态渐变与读屏「已选中」语义，
            // 系统减弱动效时静帧到位；零新增偏好、零新增依赖、不改播放内核。
            Spacer(Modifier.size(6.dp))
            Text("允许通过拖拽歌词调整播放进度", fontSize = MiuixTheme.textStyles.body2.fontSize)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false to "关闭", true to "开启").forEach { (on, label) ->
                    FilterChip(
                        label = label,
                        selected = showLyricProgress == on,
                        onClick = { scope.launch { LxApp.app.settings.setShowLyricProgress(on) } },
                    )
                }
            }
            // 桌面歌词快捷开关（原版播放页 MoreBtn/DesktopLyricBtn）：开/关两档。
            // 开启前检查悬浮窗权限，未授权时拉起系统授权页（与设置页同源），避免写入 true 却看不到悬浮窗。
            Spacer(Modifier.size(6.dp))
            Text("桌面歌词", fontSize = MiuixTheme.textStyles.body2.fontSize)
            val overlayCtx = LocalContext.current
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false to "关闭", true to "开启").forEach { (on, label) ->
                    FilterChip(
                        label = label,
                        selected = desktopLyricEnabled == on,
                        onClick = {
                            if (!on) {
                                viewModel.setDesktopLyricEnabled(false)
                            } else if (com.lingxu.music.core.system.DesktopLyric.canShow(overlayCtx)) {
                                viewModel.setDesktopLyricEnabled(true)
                            } else {
                                runCatching {
                                    overlayCtx.startActivity(
                                        android.content.Intent(
                                            android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            android.net.Uri.parse("package:${overlayCtx.packageName}"),
                                        ),
                                    )
                                }
                            }
                        },
                    )
                }
            }
            // 歌词位置锁定（原版播放页 MoreBtn/DesktopLyricBtn 长按切换 desktopLyric.isLock）：
            // 移植版此前只能去「设置 → 桌面歌词 → 锁定歌词位置」。这里就近补解锁/锁定两档，
            // 读既有偏好、写入由 LxApp 的 Flow 监听实时同步给悬浮窗。锁定时禁止拖动，轻点暂停/继续仍可用。
            Spacer(Modifier.size(6.dp))
            Text("锁定歌词位置", fontSize = MiuixTheme.textStyles.body2.fontSize)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false to "未锁定", true to "已锁定").forEach { (locked, label) ->
                    FilterChip(
                        label = label,
                        selected = desktopLyricLocked == locked,
                        onClick = {
                            scope.launch { LxApp.app.settings.setDesktopLyricLocked(locked) }
                        },
                    )
                }
            }
            Spacer(Modifier.size(8.dp))
            Text("定时停止播放", fontSize = MiuixTheme.textStyles.body2.fontSize)
            // 档位对齐原版 TimeoutExitEditModal 的 15/30/45/60/90/120 六档，与本页顶栏 Timer
            // 快捷弹窗（TimeoutShortcutDialog）、设置页定时入口的档位完全一致。此前本弹窗只有
            // 15/30/60 三档，用户从「播放设置」入口无法选 45/90/120 分钟——同一 App 三处定时
            // 入口档位不一致。这里只补齐缺失的三个预设档位，onTimeout 回调与底层 setPlayback 无关，
            // 仍是既有 viewModel.setTimeoutExit（底层已支持任意分钟与溢出钳制），零新增偏好/依赖。
            // 窄屏 / 大字号下七个按钮裸横排会超出屏宽被裁切，末尾「关闭」无法点到。
            // 与播放模式分段一致改为横向可滚动；正常宽度下不产生滚动，观感不变。
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                listOf(15, 30, 45, 60, 90, 120).forEach { min ->
                    Button(onClick = { onTimeout(min); onDismiss() }) { Text("${min}分") }
                }
                Button(onClick = { onTimeout(0); onDismiss() }) { Text("关闭") }
            }
            Spacer(Modifier.size(12.dp))
            // 原「加入播放队列」把正在播放的歌入队（它本就在队列里，addToQueue 去重后为空操作），
            // 属无效交互。改为「复制歌曲信息」，给用户一个实际有用的操作。
            val ctx = LocalContext.current
            val playerState by LxApp.app.playerRepository.state.collectAsState()
            Button(onClick = {
                playerState.current?.let { music ->
                    val text = "${music.name} - ${music.singer}"
                    val cm = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                    cm?.setPrimaryClip(android.content.ClipData.newPlainText("歌曲信息", text))
                }
                onDismiss()
            }) { Text("复制歌曲信息") }
        }
    }
}
