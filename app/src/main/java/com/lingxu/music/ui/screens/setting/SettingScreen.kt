package com.lingxu.music.ui.screens.setting

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.lingxu.music.ui.components.ContentMaxWidth
import com.lingxu.music.ui.components.dialogOptionClickable
import com.lingxu.music.ui.components.FilterChip
import com.lingxu.music.ui.components.GlassDialog
import com.lingxu.music.ui.components.GlassTopBar
import com.lingxu.music.ui.components.LoadingHint
import com.lingxu.music.ui.components.TextActionButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lingxu.music.LxApp
import com.lingxu.music.core.player.PlayMode
import com.lingxu.music.ui.theme.LocalReduceMotion
import com.lingxu.music.ui.theme.MotionBaseMs
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 设置页：分组对齐原版 Basic / Player / Lyric / Search / List / 液态玻璃 / 自定义音源。
 * 同步备份恢复走系统文件选择器（导出 JSON / 导入 JSON）。
 */
@Composable
fun SettingScreen(
    viewModel: SettingViewModel = viewModel(),
) {
    val scope = rememberCoroutineScope()
    var toast by remember { mutableStateOf<String?>(null) }

    // 检查更新结果（独立弹窗，避免复用「备份」标题）
    var showUpdateDialog by remember { mutableStateOf(false) }
    var updateTitle by remember { mutableStateOf("") }
    var updateBody by remember { mutableStateOf("") }
    var updateUrl by remember { mutableStateOf("") }
    var updateChecking by remember { mutableStateOf(false) }

    // 开源项目信息弹窗（对齐原版「关于」页的开源地址 / 最新版下载 / 常见问题入口）。
    // 纯展示 + 复用全站 GlassDialog / TextActionButton，不引入新依赖、不触碰播放与音源逻辑。
    var showAboutProject by remember { mutableStateOf(false) }

    // 退出应用确认弹窗（对齐原版 DrawerNav.tsx nav_exit → confirmDialog('exit_app_tip')）。
    // 只在用户点「退出应用」后弹出，确认才真正退出，避免误触。
    var showExitConfirm by remember { mutableStateOf(false) }

    val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            LxApp.app.backupRepository.export(uri)
                .onSuccess { count -> toast = "已导出 $count 条" }
                .onFailure { toast = "导出失败：${it.message}" }
        }
    }

    val importLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            LxApp.app.backupRepository.import(uri)
                .onSuccess { count -> toast = "已恢复 $count 条" }
                .onFailure { toast = "恢复失败：${it.message}" }
        }
    }

    // 恢复是覆盖式（备份里没有的列表会被删除），先让用户确认
    var showImportConfirm by remember { mutableStateOf(false) }

    // 不喜欢列表编辑
    var showDislike by remember { mutableStateOf(false) }
    var newDislike by remember { mutableStateOf("") }
    // 不喜欢列表「批量编辑」多行文本（对齐原版 DislikeEditModal）
    var batchDislikeText by remember { mutableStateOf("") }

    val themeMode by viewModel.themeMode.collectAsState(initial = "system")
    val themeColor by viewModel.themeColor.collectAsState(initial = "default")
    val dynamicBg by viewModel.dynamicBg.collectAsState(initial = false)
    val hideBgDark by viewModel.hideBgDark.collectAsState(initial = false)
    val lang by viewModel.lang.collectAsState(initial = "system")
    val fontScale by viewModel.fontScale.collectAsState(initial = 1f)
    val shareType by viewModel.shareType.collectAsState(initial = "system")
    // 原版 download.fileName：分享文案里的歌名拼装格式，默认「歌名 - 歌手」
    val shareNameFormat by viewModel.shareNameFormat.collectAsState(initial = "歌名 - 歌手")
    val autoHidePlayBar by viewModel.autoHidePlayBar.collectAsState(initial = true)
    val allowProgressBarSeek by viewModel.allowProgressBarSeek.collectAsState(initial = true)
    val sourceNameType by viewModel.sourceNameType.collectAsState(initial = "real")
    val showBackBtn by viewModel.showBackBtn.collectAsState(initial = true)
    val showExitBtn by viewModel.showExitBtn.collectAsState(initial = true)

    val quality by viewModel.quality.collectAsState(initial = "128k")
    val playMode by viewModel.playMode.collectAsState(initial = "listLoop")
    val startupAutoPlay by viewModel.startupAutoPlay.collectAsState(initial = false)
    val startupPushPlayDetail by viewModel.startupPushPlayDetail.collectAsState(initial = false)
    val isSavePlayTime by viewModel.isSavePlayTime.collectAsState(initial = false)
    val isHandleAudioFocus by viewModel.isHandleAudioFocus.collectAsState(initial = true)
    val enableAudioOffload by viewModel.enableAudioOffload.collectAsState(initial = false)
    val isShowNotificationImage by viewModel.isShowNotificationImage.collectAsState(initial = true)
    val isClickPlayList by viewModel.isClickPlayList.collectAsState(initial = true)
    val playbackRate by viewModel.playbackRate.collectAsState(initial = 1f)
    val volume by viewModel.volume.collectAsState(initial = 1f)
    // 滑块拖动中的本地值：落盘已节流，拖动时用它驱动显示。
    // 不再用 LaunchedEffect 把节流回写的持久化值灌回来——那会在拖动过程中把滑块拽回旧值造成回弹抖动；
    // 初值取自持久化值，最终值由 onDispose 的 commit* 补写，外部变更在下次进入页面时自然生效。
    var localRate by remember { mutableFloatStateOf(playbackRate) }
    var localVolume by remember { mutableFloatStateOf(volume) }
    val timeoutExitPlayed by viewModel.timeoutExitPlayed.collectAsState(initial = true)
    // 只订阅定时剩余秒数这一个字段，而不是整个 PlayState（positionMs 播放中每 500ms 变化，
    // 订阅整个 state 会让本页几十个 Preference/Slider 每 500ms 全量重组）。
    val timeoutRemaining by remember {
        LxApp.app.playerRepository.state.map { it.timeoutExitRemaining }
    }.collectAsState(initial = -1)
    var showTimeoutExit by remember { mutableStateOf(false) }
    // 定时停止「自定义分钟」输入：对齐原版 TimeoutExitEditModal 的任意分钟数（移植版此前仅固定档位）。
    var customTimeoutMinutes by remember { mutableStateOf("") }

    // ============ 播放缓存（原版 player.cacheSize） ============
    // 当前缓存占用随播放增长，进入设置页与清理后各读一次即可（每次读都要遍历缓存索引，
    // 不做轮询），避免在滚动设置页时反复 IO。
    val playCacheKb by viewModel.playCacheSizeKb.collectAsState(initial = 1024)
    var showPlayCache by remember { mutableStateOf(false) }
    var playCacheUsedBytes by remember { mutableLongStateOf(0L) }
    LaunchedEffect(showPlayCache) {
        if (showPlayCache) playCacheUsedBytes = com.lingxu.music.core.player.PlaybackCache.sizeBytes()
    }

    // ============ 歌词与链接缓存（对齐原版 MetaCache） ============
    // 条数在进入「其他」分区与清理后各读一次：LruCache 快照是 O(n) 拷贝，不做轮询。
    var showMetaCache by remember { mutableStateOf(false) }
    var metaLyricCount by remember { mutableIntStateOf(0) }
    var metaUrlCount by remember { mutableIntStateOf(0) }
    fun refreshMetaCounts() {
        metaLyricCount = com.lingxu.music.core.repository.MetaCache.lyricCount()
        metaUrlCount = com.lingxu.music.core.repository.MetaCache.urlCount()
    }
    LaunchedEffect(showMetaCache) { if (showMetaCache) refreshMetaCounts() }

    // 不喜欢规则条数（对齐原版 DislikeList.tsx:33 的 useRuleNum 展示）：
    // 直接订阅既有 DislikeRepository.rules StateFlow，批量编辑保存后即时刷新，
    // 无需额外 IO 或新状态源；与上游三个 Set 之和（有效规则去重数）等价。
    val dislikeRules by viewModel.dislikeRules.collectAsState()

    // initial 与落盘默认（SettingsRepository）保持一致，避免首帧闪出错误状态再跳变。
    val showLyricTranslation by viewModel.showLyricTranslation.collectAsState(initial = false)
    val showLyricRoma by viewModel.showLyricRoma.collectAsState(initial = false)
    val lyricAlign by viewModel.lyricAlign.collectAsState(initial = "left")
    val lyricFontSize by viewModel.lyricFontSize.collectAsState(initial = 1f)
    val isZoomActiveLrc by viewModel.isZoomActiveLrc.collectAsState(initial = false)
    val lyricFontShadow by viewModel.lyricFontShadow.collectAsState(initial = false)
    val showLyricProgress by viewModel.showLyricProgress.collectAsState(initial = false)
    val isS2t by viewModel.isS2t.collectAsState(initial = false)
    // 桌面歌词（原版 desktopLyric.enable）：字号的本地值用于拖动时即时反馈
    val desktopLyricEnabled by viewModel.desktopLyricEnabled.collectAsState(initial = false)
    val desktopLyricLocked by viewModel.desktopLyricLocked.collectAsState(initial = false)
    val desktopLyricFontSize by viewModel.desktopLyricFontSize.collectAsState(initial = 18f)
    var localLyricFont by remember { mutableFloatStateOf(desktopLyricFontSize) }
    // 持久化字号是异步读出来的：用户尚未拖动前，跟随落盘值回填；
    // 一旦用户开始拖动就不再回灌（否则拖动过程中会被旧值拽回，与倍速/模糊滑块同一约定）。
    var lyricFontTouched by remember { mutableStateOf(false) }
    LaunchedEffect(desktopLyricFontSize) {
        if (!lyricFontTouched) localLyricFont = desktopLyricFontSize
    }
    // 桌面歌词原版样式项：单行 / 切换动画 / 不透明度 / 文字对齐
    val desktopLyricSingleLine by viewModel.desktopLyricSingleLine.collectAsState(initial = false)
    val desktopLyricToggleAnima by viewModel.desktopLyricToggleAnima.collectAsState(initial = true)
    val desktopLyricOpacity by viewModel.desktopLyricOpacity.collectAsState(initial = 100)
    val desktopLyricTextPositionX by viewModel.desktopLyricTextPositionX.collectAsState(initial = "center")
    val desktopLyricTextPositionY by viewModel.desktopLyricTextPositionY.collectAsState(initial = "top")
    var localLyricOpacity by remember { mutableIntStateOf(desktopLyricOpacity) }
    var lyricOpacityTouched by remember { mutableStateOf(false) }
    LaunchedEffect(desktopLyricOpacity) {
        if (!lyricOpacityTouched) localLyricOpacity = desktopLyricOpacity
    }
    // 悬浮歌词显示行数（原版 desktopLyric.maxLineNum）：本地值用于滑块即时反馈
    val desktopLyricMaxLineNum by viewModel.desktopLyricMaxLineNum.collectAsState(initial = 5)
    var localLyricMaxLineNum by remember { mutableIntStateOf(desktopLyricMaxLineNum) }
    var lyricMaxLineTouched by remember { mutableStateOf(false) }
    LaunchedEffect(desktopLyricMaxLineNum) {
        if (!lyricMaxLineTouched) localLyricMaxLineNum = desktopLyricMaxLineNum
    }
    // 悬浮歌词悬浮窗宽度（原版 desktopLyric.width，10~100，默认 100）
    val desktopLyricWidth by viewModel.desktopLyricWidth.collectAsState(initial = 100)
    var localLyricWidth by remember { mutableIntStateOf(desktopLyricWidth) }
    var lyricWidthTouched by remember { mutableStateOf(false) }
    LaunchedEffect(desktopLyricWidth) {
        if (!lyricWidthTouched) localLyricWidth = desktopLyricWidth
    }
    // 桌面歌词当前行颜色（原版 desktopLyric.style.lyricPlayedColor）：null = 跟随主题主色
    val desktopLyricPlayedColor by viewModel.desktopLyricPlayedColor.collectAsState(initial = null)
    // 桌面歌词后续行颜色（原版 desktopLyric.style.lyricUnplayColor）：null = 历史默认次要白
    val desktopLyricUnplayColor by viewModel.desktopLyricUnplayColor.collectAsState(initial = null)
    // 桌面歌词阴影颜色（原版 desktopLyric.style.lyricShadowColor）：null = 按文字亮度自动推导
    val desktopLyricShadowColor by viewModel.desktopLyricShadowColor.collectAsState(initial = null)

    val isShowHotSearch by viewModel.isShowHotSearch.collectAsState(initial = false)
    val isShowHistorySearch by viewModel.isShowHistorySearch.collectAsState(initial = false)

    val isShowSource by viewModel.isShowSource.collectAsState(initial = true)
    val isShowAlbumName by viewModel.isShowAlbumName.collectAsState(initial = false)
    val isShowInterval by viewModel.isShowInterval.collectAsState(initial = true)
    val saveScrollLocation by viewModel.saveScrollLocation.collectAsState(initial = true)
    val addMusicLocation by viewModel.addMusicLocation.collectAsState(initial = "top")

    val blurEnabled by viewModel.blurEnabled.collectAsState(initial = true)
    val blurRadius by viewModel.blurRadius.collectAsState(initial = 24f)
    // 拖动中的本地值：每帧写盘会重建 GlassContext 让整屏 backdrop 重画，落盘已节流
    // 同倍速/音量：不用 LaunchedEffect 回灌持久化值，避免拖动过程中滑块回弹
    var localBlur by remember { mutableFloatStateOf(blurRadius) }
    val userApiLog by viewModel.userApiLog.collectAsState(initial = false)
    // 应用内运行日志（对齐原版设置 → 其他 → 日志）：开关控制是否记录到 logcat，
    // 查看弹窗展示进程内的有界缓冲，音源与搜索出错时可在机内自查，无需连电脑看 logcat。
    var showRuntimeLog by remember { mutableStateOf(false) }
    var runtimeLogText by remember { mutableStateOf("") }

    // 离开设置页时提交倍速/音量节流跳过的最终值，避免拖完立刻返回导致调整丢失
    DisposableEffect(Unit) {
        onDispose {
            viewModel.commitPlaybackRate()
            viewModel.commitVolume()
            viewModel.commitDesktopLyricFontSize()
            viewModel.commitDesktopLyricOpacity()
            viewModel.commitDesktopLyricMaxLineNum()
            viewModel.commitDesktopLyricWidth()
        }
    }

    // 桌面歌词需要「显示在其他应用上层」权限：授权页是独立 Activity，返回时不重建本页，
    // 因此用窗口焦点变化来复检权限（无需引入 lifecycle-compose 依赖）。
    // 授权回来且用户此前点过开关时，自动把开关打开，避免「点了没反应」的观感。
    val overlayContext = androidx.compose.ui.platform.LocalContext.current
    var canDrawOverlay by remember { mutableStateOf(com.lingxu.music.core.system.DesktopLyric.canShow(overlayContext)) }
    var pendingLyricAuth by remember { mutableStateOf(false) }
    val overlayHostView = androidx.compose.ui.platform.LocalView.current
    DisposableEffect(overlayHostView) {
        val listener = android.view.ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
            if (hasFocus) {
                canDrawOverlay = com.lingxu.music.core.system.DesktopLyric.canShow(overlayContext)
            }
        }
        overlayHostView.viewTreeObserver.addOnWindowFocusChangeListener(listener)
        onDispose {
            overlayHostView.viewTreeObserver.removeOnWindowFocusChangeListener(listener)
        }
    }
    LaunchedEffect(canDrawOverlay) {
        if (pendingLyricAuth && canDrawOverlay) {
            pendingLyricAuth = false
            viewModel.setDesktopLyricEnabled(true)
        }
    }

    // 设置页内容很长且是单列偏好项，平板上会拉成一条超宽横线：限制内容宽度并居中。
    // 手机竖屏（<840dp）下 widthIn 不产生任何效果，等价于原布局。
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
        Modifier
            .widthIn(max = ContentMaxWidth)
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
    ) {
        // 与其它二级页统一顶栏样式（此前设置页是唯一用裸 Text 作标题的页面）
        GlassTopBar {
            Text(
                "设置",
                fontSize = MiuixTheme.textStyles.title1.fontSize,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            )
        }
        Spacer(Modifier.size(12.dp))

        // ============ 基本设置 ============
        SectionTitle("基本设置")
        ArrowPreference(
            title = "主题模式",
            summary = when (themeMode) {
                "system" -> "跟随系统"
                "light" -> "浅色"
                "dark" -> "深色"
                "monet" -> "动态取色"
                else -> themeMode
            },
            onClick = { viewModel.cycleTheme() },
        )
        // 主题主色（对齐原版「主题」皮肤）：只换一个主色，明暗与语义色由 Miuix 自动推导，
        // 深浅两套对比度保持一致；「默认」即升级前的外观。
        ArrowPreference(
            title = "主题色",
            summary = com.lingxu.music.ui.theme.themeColorLabel(themeColor) +
                if (themeMode == "monet") "（取色模式下不生效）" else "",
            onClick = { viewModel.cycleThemeColor() },
        )
        // 逐字对齐上游官方 i18n（第 198 轮）：`theme.dynamicBg` 开关标题
        // 「使用动态背景」（zh-tw「使用動態背景」/ en-us「Use dynamic backgrounds」三语一致），
        // 由 src/screens/Home/Views/Setting/settings/Theme/IsDynamicBg.tsx:20 的
        // CheckBoxItem label 真实引用（state=theme.dynamicBg / setIsDynamicBg）。
        // 此前用自译短名「播放页动态背景」，本轮仅对齐 title 字面量；summary 解释性文案保留。
        // 与第 171/174/176/178/180/181/182/183/190/192/193/194/195/196/197 轮同构。
        SwitchPreference(
            title = "使用动态背景",
            summary = "播放页背景跟随当前封面主色，柔和渐变（对齐原版 theme.dynamicBg）",
            checked = dynamicBg,
            onCheckedChange = { viewModel.setDynamicBg(it) },
        )
        // 原版 theme.hideBgDark：深色模式下隐藏背景。移植版背景是封面主色渐变，
        // 与动态背景开关配套——仅在开启动态背景后才有意义，故同样用条件渲染。
        if (dynamicBg) {
            SwitchPreference(
                // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_basic_theme_hide_bg_dark
                // 「隐藏黑色主题背景」（zh-tw「隱藏黑色主題背景」/ en-us「Hide the background of the black theme」三语一致），
                // 由 settings/Theme/IsHideBgDark.tsx:27 的 CheckBoxItem label 真实引用，
                // state=theme.hideBgDark / setter=updateSetting，与移植版 hideBgDark / viewModel.setHideBgDark(it) 语义完全匹配。
                // 仅标题字面量对齐，summary / checked / 回调 / 持久化 / 主题 token 全不变。
                title = "隐藏黑色主题背景",
                summary = "深色模式下不显示播放页渐变背景（对齐原版 theme.hideBgDark）",
                checked = hideBgDark,
                onCheckedChange = { viewModel.setHideBgDark(it) },
            )
        }
        ArrowPreference(
            title = "语言",
            summary = when (lang) {
                "system" -> "跟随系统"
                "zh_cn" -> "简体中文"
                "zh_tw" -> "繁體中文"
                "en" -> "English"
                else -> lang
            } + "（界面文案暂仅简体中文）",
            onClick = { viewModel.cycleLang() },
        )
        // 字体大小用分段选择：滑块每拖一帧都要写 DataStore 并重排整个界面，
        // 而字号本来也只有几档常用值。用 SectionTitle 与周围 Preference 的标题层级统一。
        SectionTitle("字体大小")
        Spacer(Modifier.size(4.dp))
        // 分段选择器：此前选中项被 enabled=false 置灰，与「当前选中」的语义正好相反
        // （用户会以为那一档不可用）。改为 FilterChip 的「选中高亮、其余可点」，
        // 并对当前值额外做语义标记，读屏可播报「已选中」。
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            listOf(0.85f, 1f, 1.15f, 1.3f, 1.5f).forEach { scale ->
                val selected = (fontScale - scale).let { it < 0.06f && it > -0.06f }
                FilterChip(
                    label = "${(scale * 100).toInt()}%",
                    selected = selected,
                    // 点已选中的档位不做任何事，避免无意义的重排
                    onClick = { if (!selected) viewModel.setFontScale(scale) },
                    horizontalPadding = 12,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        // 字号实时预览（对齐原版 FontSize.tsx 的 SizeText）：固定基准字号用 sp，
        // LxTheme 已把 fontScale 注入 LocalDensity，切换档位时这段示例文字会随全站字号即时缩放，
        // 用户点档位当帧即可看到实际大小，不必退出设置页去猜。主色 + 次要色说明，纯展示不参与交互。
        Spacer(Modifier.size(8.dp))
        Text(
            "字体大小预览 Aa 聆序音乐",
            fontSize = 16.sp,
            color = MiuixTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        ArrowPreference(
            title = "分享方式",
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_basic_share_type_system
            // 「使用系统分享」（zh-tw「使用系統分享」/ en-us「Use system sharing」），对应
            // settings/Basic/ShareType.tsx 的 system 项 label；clipboard 项「复制到剪贴板」
            // 已与 setting_basic_share_type_clipboard 一致。仅补「使用」二字，cycleShareType()
            // 切换逻辑与选中态不变。
            summary = when (shareType) {
                "clipboard" -> "复制到剪贴板"
                else -> "使用系统分享"
            },
            onClick = { viewModel.cycleShareType() },
        )
        // 对齐原版 download.fileName：分享/复制曲目时歌名的拼装格式，点击在三档间循环。
        // 用「歌名@歌手」的示例让用户一眼看懂每档的实际效果。
        ArrowPreference(
            title = "分享名称格式",
            summary = when (shareNameFormat) {
                "歌手 - 歌名" -> "歌手 - 歌名（周杰伦 - 晴天）"
                "歌名" -> "仅歌名（晴天）"
                else -> "歌名 - 歌手（晴天 - 周杰伦）"
            },
            onClick = { viewModel.cycleShareNameFormat() },
        )
        // 对齐原版「歌曲来源名称」：切换内置音源显示原名（酷我音乐）或别名（小蜗音乐）。
        // 与主题/语言同一交互语言（点击循环），切换后全站音源名经 Compose State 即时刷新。
        ArrowPreference(
            title = "歌曲来源名称",
            summary = if (sourceNameType == "alias") "别名（小蜗音乐 等）" else "原名（酷我音乐 等）",
            onClick = { viewModel.cycleSourceNameType() },
        )
        SwitchPreference(
            title = "自动隐藏播放条",
            summary = "滚动列表时自动隐藏底部迷你播放条",
            checked = autoHidePlayBar,
            onCheckedChange = { viewModel.setAutoHidePlayBar(it) },
        )
        SwitchPreference(
            title = "进度条可拖动",
            summary = "在底部迷你播放条的进度条上拖动即可跳转播放位置（对齐原版）",
            checked = allowProgressBarSeek,
            onCheckedChange = { viewModel.setAllowProgressBarSeek(it) },
        )
        // 对齐原版 common.showBackBtn：二级页返回按钮显隐。默认开启保持移植版既有手感；
        // 关闭后返回手势/系统返回键仍可用，仅隐藏页面左上角图标（48dp 占位保留，标题不位移）。
        SwitchPreference(
            title = "显示返回按钮",
            summary = "二级页左上角显示返回图标（对齐原版 common.showBackBtn；关闭后仍可用系统返回）",
            checked = showBackBtn,
            onCheckedChange = { viewModel.setShowBackBtn(it) },
        )
        // 对齐原版 common.showExitBtn：控制「关于」分区退出应用入口的显隐。
        // 关闭只隐藏入口，不影响系统返回键与后台播放（对齐原版抽屉导航行为）。
        SwitchPreference(
            title = "显示退出应用按钮",
            summary = "设置页「关于」分区显示退出应用入口（对齐原版 common.showExitBtn）",
            checked = showExitBtn,
            onCheckedChange = { viewModel.setShowExitBtn(it) },
        )

        Spacer(Modifier.size(12.dp))

        // ============ 播放设置 ============
        SectionTitle("播放设置")
        ArrowPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_play_play_quality
            // 「优先播放的音质（如果可用）」（zh-tw「優先播放的音質（如果可用）」/ en-us
            // 「Prioritize Sound Quality for Playback If Available」三语一致），对应
            // settings/Player/PlayHighQuality.tsx 的 SubTitle 标题。原「播放音质」是简写，
            // 丢了「优先…（如果可用）」这一限定——音源未必支持所选音质，该限定对用户有
            // 实际意义。与第171/174/176/178/180/181/182 轮 i18n 对齐同构，仅文案、行为不变。
            title = "优先播放的音质（如果可用）",
            summary = quality,
            onClick = { viewModel.cycleQuality() },
        )
        ArrowPreference(
            title = "播放模式",
            summary = PlayMode.label(playMode),
            onClick = { viewModel.cyclePlayMode() },
        )
        SwitchPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_basic_startup_auto_play
            // 「启动后自动播放音乐」（zh-tw「啟動後自動播放音樂」/ en-us「Automatically play music
            // on startup」三语一致），对应 settings/Basic/IsStartupAutoPlay.tsx 的 CheckBoxItem
            // label。原「启动时自动播放」漏「后」「音乐」二词，与第 171/174/176/178/180/181/
            // 182/183 轮 i18n 对齐同构，仅文案、checked/summary/回调行为不变。
            title = "启动后自动播放音乐",
            summary = "打开 App 后自动开始播放上次的歌曲",
            checked = startupAutoPlay,
            onCheckedChange = { viewModel.setStartupAutoPlay(it) },
        )
        SwitchPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_basic_startup_push_play_detail_screen
            // 「启动后打开播放详情页」（zh-tw「啟動後自動開啟播放詳情頁」/ en-us「Open the
            // playback detail page on startup」三语一致），对应 settings/Basic/
            // IsStartupPushPlayDetailScreen.tsx 的 CheckBoxItem label。原「启动时打开播放详情页」
            // 仅「时/后」一字之差，同构对齐，仅文案、checked/summary/回调行为不变。
            title = "启动后打开播放详情页",
            summary = "有上次播放记录时，打开 App 直接进入播放页",
            checked = startupPushPlayDetail,
            onCheckedChange = { viewModel.setStartupPushPlayDetail(it) },
        )
        SwitchPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_play_save_play_time
            //「记住播放进度」（zh-tw「記住播放進度」/ en-us「Remember playback progress」三语一致），
            // 同 setting_player_save_play_time 亦为「记住播放进度」。原「保存播放进度」为移植版
            // 近义简写，官方术语是「记住播放进度」；summary 已用「记住每首歌的播放位置」，标题对齐后
            // 措辞更统一。与第171/174/176/178/180/181/182/183/184/194/195 轮 i18n 对齐同构，
            // 仅改标题字面量，checked/summary/回调与落盘行为一律不变。
            title = "记住播放进度",
            summary = "记住每首歌的播放位置",
            checked = isSavePlayTime,
            onCheckedChange = { viewModel.setIsSavePlayTime(it) },
        )
        SwitchPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_play_handle_audio_focus
            // 「其他应用播放声音时，自动暂停播放」（zh-tw「其他應用播放聲音時，自動暫停播放」/
            // en-us「Automatically pause playback when other apps playing sound」三语一致），
            // 由 settings/Player/IsHandleAudioFocus.tsx:21 的 CheckBoxItem label 真实引用，
            // state=player.isHandleAudioFocus / setter=setHandleAudioFocus，与移植版
            // isHandleAudioFocus / viewModel.setIsHandleAudioFocus(it) 语义完全匹配。
            // 仅标题字面量对齐，summary / checked / 回调 / 持久化全不变。
            title = "其他应用播放声音时，自动暂停播放",
            summary = "来电或其它 App 播放时自动暂停",
            checked = isHandleAudioFocus,
            onCheckedChange = { viewModel.setIsHandleAudioFocus(it) },
        )
        SwitchPreference(
            title = "启用音频卸载",
            // 对齐原版 zh-cn.json:349 setting_play_audio_offload_tip 的关键恢复指引：
            // 上游 v1.9.3 后默认关闭该选项，并明确告知「关闭后需完全重启应用再试」。
            // 此前 summary 只说副作用与「默认关闭」，用户遇到「音频加载出错」时不知如何恢复；
            // 补入这一句操作指引。保持单行可读长度（不复刻上游含 \n\n 的长文案），
            // 纯文案字面量改动，不改开关读写/播放器下发与重启提示逻辑。
            summary = "由系统 DSP 解码以省电；部分设备可能出现「音频加载出错」或无法完整播放，遇此问题请关闭并重启应用，默认关闭（对齐原版 v1.9.2）",
            checked = enableAudioOffload,
            onCheckedChange = { viewModel.setEnableAudioOffload(it) },
        )
        SwitchPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json:363 setting_play_show_notification_image
            // 「在通知栏显示歌曲专辑封面图片」（zh-tw「在通知欄顯示歌曲專輯封面圖片」/
            // en-us「Show album cover in notification bar」三语一致），由
            // settings/Player/IsShowNotificationImage.tsx:20 的 CheckBoxItem label={t(...)} 真实使用。
            // 此前移植版用口语简写「通知栏显示封面」，同功能与官方术语不一致；仅改 title 字面量，
            // summary 解释性文案、checked/onCheckedChange 回调与播放器下发逻辑一律不变。
            title = "在通知栏显示歌曲专辑封面图片",
            summary = "媒体通知与锁屏界面显示专辑封面（对齐原版）",
            checked = isShowNotificationImage,
            onCheckedChange = { viewModel.setIsShowNotificationImage(it) },
        )
        SliderPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json play_detail_setting_playback_rate
            // 「播放速率」（zh-tw「播放速率」/ en-us「Playback Rate」三语一致），与播放页
            // SettingPopup 同名词条（PlayerScreen.kt「播放速率 ${...}%」）统一术语。
            // 此前设置页写「播放倍速」为移植版口语词，官方术语是「播放速率」；仅改标题用词，
            // 数值 xx%、valueRange、onValueChange 下发逻辑与重启提示一律不变。
            title = "播放速率",
            summary = "${(localRate * 100).toInt()}%",
            value = localRate,
            valueRange = 0.5f..3f,
            onValueChange = {
                localRate = it
                viewModel.setPlaybackRateAndApply(it)
            },
        )
        SliderPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json play_detail_setting_volume
            // 「音量大小」（zh-tw「音量大小」/ en-us「Volume」三语一致），与播放页 SettingPopup
            // 同名词条（PlayerScreen.kt「音量大小 ${...}%」）统一术语。此前设置页写「音量」为
            // 移植版口语简写，官方术语是「音量大小」；仅改标题用词，数值 xx%、valueRange、
            // onValueChange 下发逻辑与重启提示一律不变。
            title = "音量大小",
            summary = "${(localVolume * 100).toInt()}%",
            value = localVolume,
            valueRange = 0f..1f,
            onValueChange = {
                localVolume = it
                viewModel.setVolumeAndApply(it)
            },
        )
        ArrowPreference(
            title = "定时停止播放",
            summary = if (timeoutRemaining > 0) {
                "剩余 ${timeoutRemaining / 60}分${timeoutRemaining % 60}秒"
            } else {
                "未开启"
            },
            onClick = {
                customTimeoutMinutes = "" // 每次打开都从空输入开始，不残留上次值
                showTimeoutExit = true
            },
        )
        ArrowPreference(
            title = "播放缓存",
            summary = if (playCacheKb <= 0) {
                "不缓存：每次播放都从网络重新加载"
            } else {
                if (playCacheUsedBytes > 0) {
                    "已用 ${formatSize(playCacheUsedBytes)} / 上限 ${formatSize(playCacheKb.toLong() * 1024)}"
                } else {
                    "上限 ${formatSize(playCacheKb.toLong() * 1024)}，听过的歌会缓存在本地（点按调整）"
                }
            },
            onClick = { showPlayCache = true },
        )
        // 逐字对齐上游官方 i18n：src/lang/zh-cn.json timeout_exit_label_isPlayed
        // 「等待歌曲播放完毕再停止播放」（zh-tw「等待歌曲播放完畢再停止播放」/ en-us
        // 「Wait for the song to finish playing and then stop playing」三语一致），由
        // src/components/TimeoutExitEditModal.tsx:93 的 CheckBox label 真实引用，绑定同一偏好键
        // player.timeoutExitPlayed。此前自译短名「播完当前歌曲再停」，语义正确但非官方术语；
        // 与第 171/174/176/178/180/181/182/183/190/192/193/194/195/196/197/198/199/200 轮同构。
        // 仅改 title 字面量，summary 解释性文案、checked 读值、下发与持久化逻辑一律不变。
        SwitchPreference(
            title = "等待歌曲播放完毕再停止播放",
            summary = "定时到点后等当前歌曲播完再停止",
            checked = timeoutExitPlayed,
            onCheckedChange = { viewModel.setTimeoutExitPlayed(it) },
        )

        Spacer(Modifier.size(12.dp))

        // ============ 歌词设置 ============
        SectionTitle("歌词设置")
        SwitchPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_play_show_translation
            //「显示歌词翻译（如果可用）」（zh-tw「顯示歌詞翻譯（如果可用）」/ en-us
            //「Show translated lyrics if available」三语一致），对应
            // settings/Player/IsShowLyricTranslation.tsx 的 CheckBoxItem label（state
            // isShowLyricTranslation）。原「显示翻译歌词」词序颠倒且丢了「（如果可用）」限定——
            // 并非所有音源都提供翻译歌词，该限定对用户有实际意义。与第171/174/176/178/180/
            // 181/182/183 轮 i18n 对齐同构，仅文案、行为与 id 不变。
            title = "显示歌词翻译（如果可用）",
            summary = "优先展示 tlyric 翻译",
            checked = showLyricTranslation,
            onCheckedChange = { viewModel.setShowLyricTranslation(it) },
        )
        SwitchPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_play_show_roma
            //「显示歌词罗马音（如果可用）」（zh-tw「顯示歌詞羅馬音（如果可用）」/ en-us
            //「Show romanized lyrics if available」三语一致），对应
            // settings/Player/IsShowLyricRoma.tsx 的 CheckBoxItem label（state isShowLyricRoma）。
            // 原「显示罗马音」为简写，丢了「歌词」主体与「（如果可用）」限定——罗马音同样
            // 依赖音源提供 rlyric，该限定对用户有实际意义。与上方翻译开关同构，仅文案、行为与
            // id 不变。
            title = "显示歌词罗马音（如果可用）",
            summary = "展示 rlyric 罗马音译",
            checked = showLyricRoma,
            onCheckedChange = { viewModel.setShowLyricRoma(it) },
        )
        ArrowPreference(
            // 逐字对齐上游 play_detail_setting_lrc_align「歌词对齐方式」及
            // _left/center/right「居左/居中/居右」（三语一致，非笔误）。
            title = "歌词对齐方式",
            // 对齐原版 playDetail.style.align 的 left/center/right 三档（此前摘要只覆盖两档）
            summary = when (lyricAlign) {
                "center" -> "居中"
                "right" -> "居右"
                else -> "居左"
            },
            onClick = { viewModel.cycleLyricAlign() },
        )
        SliderPreference(
            // 逐字对齐上游 play_detail_setting_lrc_font_size「歌词字体大小」（三语一致）。
            title = "歌词字体大小",
            summary = "${(lyricFontSize * 100).toInt()}%",
            value = lyricFontSize,
            onValueChange = { viewModel.setLyricFontSize(it) },
            valueRange = 0.8f..1.8f,
        )
        SwitchPreference(
            title = "放大当前歌词",
            checked = isZoomActiveLrc,
            onCheckedChange = { viewModel.setIsZoomActiveLrc(it) },
        )
        SwitchPreference(
            // 逐字对齐上游 setting_basic_theme_font_shadow「启用字体阴影」（zh-cn/zh-tw/en 三语一致），
            // 由 settings/Theme/IsFontShadow.tsx:19 的 CheckBoxItem label 真实引用；
            // state=theme.fontShadow / setter=updateSetting，与移植版 lyricFontShadow / setLyricFontShadow 语义一致。
            // 仅改标题字面量；summary 解释文案 / checked / onCheckedChange / 持久化 / 主题 token /
            // 字号 / 颜色 / 间距 / 圆角 / 阴影 / 字体 / 按钮反馈 / 动效参数 / LocalReduceMotion /
            // 深色模式 / 响应式 / 组件结构 / 布局 / ViewModel / 路由 / 状态管理 / 音源协议 / QuickJS / assets/ 全不变。
            title = "启用字体阴影",
            summary = "给歌词文字加一层投影，浅色封面/壁纸下更清晰（对齐原版）",
            checked = lyricFontShadow,
            onCheckedChange = { viewModel.setLyricFontShadow(it) },
        )
        SwitchPreference(
            // 逐字对齐上游 play_detail_setting_show_lyric_progress_setting
            //「允许通过拖拽歌词调整播放进度」（三语一致）；summary 保留移植版解释。
            title = "允许通过拖拽歌词调整播放进度",
            summary = "手动滑动歌词时显示时间刻度线，点播放键跳到该句（对齐原版）",
            checked = showLyricProgress,
            onCheckedChange = { viewModel.setShowLyricProgress(it) },
        )
        SwitchPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_play_s2t
            // 「将播放的中文歌词转换为繁体」（zh-tw「將播放的中文歌詞轉換為繁體」/
            // en-us「Convert Chinese lyrics that are playing to traditional」三语一致），
            // 由 settings/Player/IsS2T.tsx:20 的 CheckBoxItem label 真实引用，
            // state=player.isS2t / setter=setS2T，与移植版 isS2t / viewModel.setIsS2t(it) 语义完全匹配。
            // 仅标题字面量对齐，summary / checked / 回调 / 持久化全不变。
            title = "将播放的中文歌词转换为繁体",
            summary = "把歌词转换为繁体显示，使用系统内置字典，关闭即还原（对齐原版 player.isS2t）",
            checked = isS2t,
            onCheckedChange = { viewModel.setIsS2t(it) },
        )
        // 桌面歌词（对应原版 desktopLyric.enable）：悬浮在其它应用之上显示当前歌词。
        // 未授权时先引导去系统页授权，返回后由窗口焦点复检自动打开开关。
        SwitchPreference(
            title = "桌面歌词",
            summary = when {
                desktopLyricEnabled && desktopLyricLocked -> "已开启：位置已锁定，轻点暂停 / 继续"
                desktopLyricEnabled -> "已开启：上下拖动移动位置，轻点暂停 / 继续"
                !canDrawOverlay -> "需要「显示在其他应用上层」权限，点按前往授权"
                else -> "在其它应用上方悬浮显示当前歌词"
            },
            checked = desktopLyricEnabled,
            onCheckedChange = { checked ->
                if (!checked) {
                    viewModel.setDesktopLyricEnabled(false)
                } else if (canDrawOverlay) {
                    viewModel.setDesktopLyricEnabled(true)
                } else {
                    pendingLyricAuth = true
                    runCatching {
                        overlayContext.startActivity(
                            android.content.Intent(
                                android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                android.net.Uri.parse("package:${overlayContext.packageName}"),
                            ),
                        )
                    }.onFailure { toast = "无法打开授权页，请在系统设置中手动授予悬浮窗权限" }
                }
            },
        )
        if (desktopLyricEnabled) {
            SliderPreference(
                title = "桌面歌词字号",
                summary = "${localLyricFont.toInt()}sp",
                value = localLyricFont,
                valueRange = 12f..28f,
                onValueChange = {
                    lyricFontTouched = true
                    localLyricFont = it
                    viewModel.setDesktopLyricFontSize(it)
                },
            )
            // 位置锁定（原版 desktopLyric.isLock）：锁定后不能拖动位置，防止误触移动，
            // 轻点暂停/继续不受影响。默认关，与原版一致。
            SwitchPreference(
                title = "锁定歌词位置",
                summary = if (desktopLyricLocked) "已锁定：拖动不会移动歌词" else "关闭：可上下拖动调整位置",
                checked = desktopLyricLocked,
                onCheckedChange = { viewModel.setDesktopLyricLocked(it) },
            )
            // 原版桌面歌词样式项（对齐 lx-music-mobile 的 LyricDesktop 设置组）。
            // 本组标题逐字对齐上游 src/lang/zh-cn.json 三语一致的官方 i18n（第181轮）：
            // single_line「使用单行歌词」/ maxlineNum「最大行数」/ view_width「窗口百分比宽度」/
            // toggle_anima「显示歌词切换动画」/ text_opacity「歌词字体透明度」。
            // 「桌面歌词字号」保留不改名：主歌词设置已用官方「歌词字体大小」，同名会混淆；
            // 「锁定歌词位置」保留：播放页同名词，两处保持一致。纯文案，id/回调/落盘/动效全不变。
            SwitchPreference(
                title = "使用单行歌词",
                summary = if (desktopLyricSingleLine) "只显示当前歌词，不显示翻译副行" else "显示歌词与翻译副行",
                checked = desktopLyricSingleLine,
                onCheckedChange = { viewModel.setDesktopLyricSingleLine(it) },
            )
            // 悬浮歌词显示行数（原版 desktopLyric.maxLineNum，1~8，默认 5）：
            // 「单行显示」开启时此值不生效（强制只显示当前行），关闭时按此值显示当前行起的连续歌词。
            SliderPreference(
                title = "最大行数",
                summary = "${localLyricMaxLineNum} 行${if (desktopLyricSingleLine) "（单行显示已开启，暂不生效）" else ""}",
                value = localLyricMaxLineNum.toFloat(),
                valueRange = 1f..8f,
                onValueChange = {
                    lyricMaxLineTouched = true
                    val v = it.toInt().coerceIn(1, 8)
                    localLyricMaxLineNum = v
                    viewModel.setDesktopLyricMaxLineNum(v)
                },
            )
            // 悬浮窗宽度（原版 desktopLyric.width，10~100，默认 100）：
            // 100% 保留屏幕宽减内边距的历史观感，调小可让歌词不遮挡屏幕两侧内容。
            SliderPreference(
                title = "窗口百分比宽度",
                summary = "$localLyricWidth%",
                value = localLyricWidth.toFloat(),
                valueRange = 10f..100f,
                onValueChange = {
                    lyricWidthTouched = true
                    val v = it.toInt().coerceIn(10, 100)
                    localLyricWidth = v
                    viewModel.setDesktopLyricWidth(v)
                },
            )
            SwitchPreference(
                title = "显示歌词切换动画",
                summary = if (desktopLyricToggleAnima) "暂停 / 继续时淡入淡出" else "关闭：状态切换即时生效（省电、减弱动效）",
                checked = desktopLyricToggleAnima,
                onCheckedChange = { viewModel.setDesktopLyricToggleAnima(it) },
            )
            SliderPreference(
                title = "歌词字体透明度",
                summary = "$localLyricOpacity%",
                value = localLyricOpacity.toFloat(),
                valueRange = 10f..100f,
                onValueChange = {
                    lyricOpacityTouched = true
                    val v = it.toInt().coerceIn(10, 100)
                    localLyricOpacity = v
                    viewModel.setDesktopLyricOpacity(v)
                },
            )
            // 此处是「桌面歌词」的水平位置（left/center/right），与上方主歌词页的
            // ArrowPreference「歌词对齐方式」是两个不同设置。原标题同名易让用户误以为是同一项。
            // 分区标题逐字对齐上游 setting_lyric_desktop_text_x「歌词水平对齐方式」
            //（zh-cn「歌词水平对齐方式」/ zh-tw「歌詞水平對齊方式」/ en「Lyric Horizontal Alignment」三语一致），
            // 上游 TextPositionX.tsx:50 的 SubTitle title={t('setting_lyric_desktop_text_x')} 真实使用；
            // 加「水平」二字与主歌词「歌词对齐方式」明确区分。档位文案对齐上游
            // setting_lyric_desktop_text_x_left/center/right「居左/居中/居右」（三语一致，第 178 轮已对齐
            // 主歌词同名词）；此前移植版用「左/居中/右」自译。纯文案：id/回调/结构/动效全不变。
            SectionTitle("歌词水平对齐方式")
            Spacer(Modifier.size(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf("left" to "居左", "center" to "居中", "right" to "居右").forEach { (id, label) ->
                    FilterChip(
                        label = label,
                        selected = desktopLyricTextPositionX == id,
                        onClick = { viewModel.setDesktopLyricTextPositionX(id) },
                    )
                }
            }
            // 垂直对齐（原版 desktopLyric.textPosition.y，top/center/bottom）：与水平对齐组合。
            // 分区标题逐字对齐上游 setting_lyric_desktop_text_y「歌词垂直对齐方式」
            //（zh-cn「歌词垂直对齐方式」/ zh-tw「歌詞垂直對齊方式」/ en「Lyric Vertical Alignment」三语一致），
            // 上游 TextPositionY.tsx:48 的 SubTitle title={t('setting_lyric_desktop_text_y')} 真实使用；
            // 与上一处「歌词水平对齐方式」成对。默认 top 与原版一致；悬浮 TextView 高度贴合内容，单行下与 center 观感无差。
            // 档位文案逐字对齐上游 setting_lyric_desktop_text_y_top/center/bottom
            //「居顶/居中/居底」（三语一致）；此前移植版用「顶部/居中/底部」自译。纯文案：id/回调/结构/动效全不变。
            SectionTitle("歌词垂直对齐方式")
            Spacer(Modifier.size(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf("top" to "居顶", "center" to "居中", "bottom" to "居底").forEach { (id, label) ->
                    FilterChip(
                        label = label,
                        selected = desktopLyricTextPositionY == id,
                        onClick = { viewModel.setDesktopLyricTextPositionY(id) },
                    )
                }
            }
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_lyric_desktop_theme
            //「歌词主题色」（zh-tw「歌詞主題色」/ en-us「Lyric Theme Color」三语一致），
            // 对应 LyricDesktop/Theme.tsx:46 的 SubTitle title={t('setting_lyric_desktop_theme')}。
            // 原自译短名「歌词颜色」非官方术语；与第 189 轮「歌词水平/垂直对齐方式」同构。
            // 注：移植版把上游单组色板拆为「歌词主题色/未播放歌词颜色/阴影颜色」三组，
            // 此处仅对齐分区标题，色板选项、偏好键 id、回调、动效与布局全不变。
            // 原版 LyricDesktop/Theme.tsx 的 9 色色板；额外「跟随主题」为移植版默认，
            // 保证老用户升级零突变。分成两行避免窄屏/大字号把胶囊挤成多行。
            SectionTitle("歌词主题色")
            Spacer(Modifier.size(4.dp))
            listOf(
                listOf<Pair<String?, String>>(null to "跟随主题", "#08E664" to "绿", "#FFFA12" to "黄", "#019CE4" to "蓝", "#FF1222" to "红"),
                listOf<Pair<String?, String>>("#EF6976" to "粉", "#C851D4" to "紫", "#FFA600" to "橙", "#000000" to "黑", "#FFFFFF" to "白"),
            ).forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    row.forEach { (hex, label) ->
                        FilterChip(
                            label = label,
                            selected = desktopLyricPlayedColor == hex,
                            onClick = { if (desktopLyricPlayedColor != hex) viewModel.setDesktopLyricPlayedColor(hex) },
                            horizontalPadding = 8,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.size(6.dp))
            }
            // 原版 LyricDesktop 另提供 lyricUnplayColor（后续行/未播放歌词颜色）。
            // null「默认」沿用历史次要白，保证老用户升级零突变；同样两行排布避免窄屏挤压。
            SectionTitle("未播放歌词颜色")
            Spacer(Modifier.size(4.dp))
            listOf(
                listOf<Pair<String?, String>>(null to "默认", "#FFFFFF" to "白", "#B3B3B3" to "浅灰", "#808080" to "灰", "#4D4D4D" to "深灰"),
                listOf<Pair<String?, String>>("#000000" to "黑", "#08E664" to "绿", "#019CE4" to "蓝", "#FF1222" to "红", "#C851D4" to "紫"),
            ).forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    row.forEach { (hex, label) ->
                        FilterChip(
                            label = label,
                            selected = desktopLyricUnplayColor == hex,
                            onClick = { if (desktopLyricUnplayColor != hex) viewModel.setDesktopLyricUnplayColor(hex) },
                            horizontalPadding = 8,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.size(6.dp))
            }
            // 桌面歌词阴影颜色（原版 desktopLyric.style.lyricShadowColor）：原版色板阴影仅两种
            // （黑字配白阴影、其余配 rgba(0,0,0,0.6) 黑阴影）。默认「自动」沿用按文字亮度推导的
            // 历史行为（老用户升级零突变）；显式选黑/白则覆盖，复用 FilterChip 的按压缩放、48dp
            // 命中区、读屏语义与 LocalReduceMotion 静帧降级，与上方两组颜色色板同一手感。
            SectionTitle("阴影颜色")
            Spacer(Modifier.size(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf<Pair<String?, String>>(
                    null to "自动",
                    "#000000" to "黑",
                    "#FFFFFF" to "白",
                ).forEach { (hex, label) ->
                    FilterChip(
                        label = label,
                        selected = desktopLyricShadowColor == hex,
                        onClick = { if (desktopLyricShadowColor != hex) viewModel.setDesktopLyricShadowColor(hex) },
                        horizontalPadding = 8,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(Modifier.size(12.dp))

        // ============ 搜索设置 ============
        SectionTitle("搜索设置")
        SwitchPreference(
            // 对齐原版 zh-cn.json:370 setting_search_show_hot_search「显示热门搜索」
            title = "显示热门搜索",
            summary = "在首页展示平台热搜词",
            checked = isShowHotSearch,
            onCheckedChange = { viewModel.setIsShowHotSearch(it) },
        )
        SwitchPreference(
            // 对齐原版 zh-cn.json:369 setting_search_show_history_search「显示历史搜索记录」
            title = "显示历史搜索记录",
            checked = isShowHistorySearch,
            onCheckedChange = { viewModel.setIsShowHistorySearch(it) },
        )

        Spacer(Modifier.size(12.dp))

        // ============ 列表设置 ============
        SectionTitle("列表设置")
        SwitchPreference(
            title = "显示音源",
            summary = "歌曲条目展示来源平台",
            checked = isShowSource,
            onCheckedChange = { viewModel.setIsShowSource(it) },
        )
        // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_list_show_album_name
        // =「显示歌曲专辑名」（zh-tw「顯示歌曲專輯」/ en-us「Show song album name」三语一致），
        // 对应 settings/List/IsShowAlbumName.tsx:22 的 CheckBoxItem label={t(...)}。原自译短名
        //「显示专辑名」丢了「歌曲」主体，与官方术语不一致；此处仅对齐标题，id/回调/取值域/落盘全不变。
        SwitchPreference(
            title = "显示歌曲专辑名",
            checked = isShowAlbumName,
            onCheckedChange = { viewModel.setIsShowAlbumName(it) },
        )
        // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_list_show interval（key 含空格，非笔误）
        // =「显示歌曲时长」（zh-tw「顯示歌曲時長」/ en-us「Show song length」三语一致），
        // 对应 settings/List/IsShowInterval.tsx:22 的 CheckBoxItem label={t(...)}。原自译短名
        //「显示时长」丢了「歌曲」主体，与官方术语不一致；此处仅对齐标题，id/回调/取值域/落盘全不变。
        SwitchPreference(
            title = "显示歌曲时长",
            checked = isShowInterval,
            onCheckedChange = { viewModel.setIsShowInterval(it) },
        )
        // 对齐原版 list.isSaveScrollLocation：从二级页返回时保留列表滚动位置（默认开启）
        SwitchPreference(
            title = "记住列表位置",
            summary = "从歌单、榜单等详情页返回时，停在离开前的滚动位置",
            checked = saveScrollLocation,
            onCheckedChange = { viewModel.setSaveScrollLocation(it) },
        )
        // 对齐原版 list.isClickPlayList：点击列表里的歌曲时切到当前列表播放（仅歌单/榜单）
        SwitchPreference(
            title = "点歌切换到当前列表",
            summary = "点击歌单、榜单里的歌曲时，用整个列表作为播放队列；关闭则只播放单曲",
            checked = isClickPlayList,
            onCheckedChange = { viewModel.setIsClickPlayList(it) },
        )
        // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_list_add_music_location_type
        //「添加歌曲到列表时的位置」（zh-tw「添加歌曲到清單時的位置」/ en-us「Position When
        // Adding a Song to the List」三语一致），对应 List/AddMusicLocationType.tsx:30 的
        // SubTitle title={t('setting_list_add_music_location_type')}。原自译短名「添加歌曲位置」
        // 非官方术语。档位 summary「添加到顶部/底部」为移植版 ArrowPreference 循环交互的状态
        // 描述（上游为顶部/底部单选复选框），保留动作语义；此处仅对齐标题，id/回调/动效全不变。
        ArrowPreference(
            title = "添加歌曲到列表时的位置",
            summary = if (addMusicLocation == "top") "添加到顶部" else "添加到底部",
            onClick = { viewModel.cycleAddMusicLocation() },
        )

        Spacer(Modifier.size(12.dp))

        // ============ 液态玻璃 ============
        SectionTitle("液态玻璃")
        SwitchPreference(
            title = "背景模糊层",
            summary = "底部栏使用 Backdrop 液态玻璃（API 31+ 生效）",
            checked = blurEnabled,
            onCheckedChange = { viewModel.setBlurEnabled(it) },
        )
        if (blurEnabled) {
            SliderPreference(
                title = "模糊强度",
                summary = "${localBlur.toInt()}dp",
                value = localBlur,
                onValueChange = {
                    localBlur = it
                    viewModel.setBlurRadius(it)
                },
                valueRange = 8f..32f,
            )
            // 松手后提交最终值
            DisposableEffect(Unit) {
                onDispose { viewModel.commitBlurRadius() }
            }
        }

        Spacer(Modifier.size(12.dp))

        // ============ 自定义音源 ============
        SectionTitle("自定义音源")
        SwitchPreference(
            title = "记录自定义源日志",
            summary = "启用后记录脚本 console 输出",
            checked = userApiLog,
            onCheckedChange = { viewModel.setUserApiLog(it) },
        )

        Spacer(Modifier.size(12.dp))

        // ============ 同步、备份与恢复 ============
        SectionTitle("同步、备份与恢复")
        ArrowPreference(
            title = "导出配置",
            summary = "把收藏与我的列表导出为 JSON 文件（不含设置与音源脚本）",
            onClick = { exportLauncher.launch(LxApp.app.backupRepository.defaultFileName()) },
        )
        ArrowPreference(
            title = "导入配置",
            summary = "从 JSON 文件恢复收藏与我的列表（会覆盖当前数据）",
            onClick = { showImportConfirm = true },
        )

        Spacer(Modifier.size(12.dp))

        // ============ 其他 ============
        SectionTitle("其他")
        // 对齐上游 src/screens/Home/Views/Setting/settings/Other/DislikeList.tsx:32-34
        // 与 src/lang/zh-cn.json setting__other_dislike_list_label「规则数量：{num}」
        //（zh-tw「規則數量：{num}」/ en-us「Number of rules: {num}」三语一致）：
        // 原版在「不喜欢的歌曲」规则分区内单独一行显示当前有效规则条数，移植版此前缺失。
        // 纯展示：订阅既有 DislikeRepository.rules StateFlow，不改规则存储/匹配/编辑弹窗与动效。
        Text(
            "规则数量：${dislikeRules.size}",
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.padding(start = 16.dp, bottom = 2.dp),
        )
        ArrowPreference(
            title = "不喜欢列表",
            summary = "命中的歌曲在切歌时自动跳过（格式：歌曲名@歌手，也可只写歌曲名或 @歌手）",
            onClick = { showDislike = true },
        )
        ArrowPreference(
            // 逐字对齐上游官方 i18n：src/lang/zh-cn.json setting_other_cache_clear_btn
            // 「清理缓存」（zh-tw「清理快取」/ en-us「Clear Cache」），对应 Other/ResourceCache.tsx
            // 的清理按钮 label。此前写「清除缓存」，「清理/清除」一字之差，同构对齐；
            // 摘要、diskCacheSizeBytes/clearDiskCache 逻辑与 toast 文案一律不变。
            title = "清理缓存",
            summary = "清理已缓存的封面图片等网络数据",
            onClick = {
                val size = com.lingxu.music.core.request.HttpClient.instance.diskCacheSizeBytes()
                com.lingxu.music.core.request.HttpClient.instance.clearDiskCache()
                toast = if (size > 0) "已清理 ${formatSize(size)} 缓存" else "没有可清理的缓存"
            },
        )
        ArrowPreference(
            title = "歌词与链接缓存",
            // 对齐原版「元数据缓存」：分别显示歌词/换源地址条数，可分别清理。
            // 移植版这两类缓存都在内存里，清理即时生效，无需重启。
            summary = "歌词 ${metaLyricCount} 条 · 播放链接 ${metaUrlCount} 条",
            onClick = { showMetaCache = true },
        )
        // 对齐原版 setting_other_log：查看/清空运行日志（音源脚本与内置 SDK 的 console）。
        // 副标题带当前条数，用户不看点进去就知道有没有内容；缓冲有上限、仅存内存。
        ArrowPreference(
            title = "运行日志",
            summary = "查看音源与搜索输出（最近 ${com.lingxu.music.core.system.AppLog.size()} 条，重启应用后清空）",
            onClick = {
                runtimeLogText = com.lingxu.music.core.system.AppLog.snapshot()
                showRuntimeLog = true
            },
        )

        // ============ 系统能力（对齐原版 utils / 版本更新源） ============
        SectionTitle("系统")
        val ctx = androidx.compose.ui.platform.LocalContext.current
        val batteryIgnored by viewModel.batteryIgnored.collectAsState(initial = false)
        ArrowPreference(
            title = "忽略电池优化",
            summary = if (batteryIgnored) "已加入白名单，后台播放更稳定" else "加入白名单，避免后台播放被系统冻结",
            onClick = {
                val ok = com.lingxu.music.core.system.BatteryOptimization.requestIgnore(ctx)
                if (!ok) toast = "当前系统不支持该功能"
                viewModel.refreshBatteryIgnored()
            },
        )
        ArrowPreference(
            title = "检查更新",
            summary = "检查是否有新版本",
            onClick = {
                updateChecking = true
                showUpdateDialog = true
                updateTitle = "检查更新中…"
                updateBody = "正在连接更新源"
                updateUrl = ""
                val current = runCatching {
                    ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
                }.getOrNull() ?: ""
                viewModel.checkUpdate(current) { title, body, url ->
                    updateTitle = title
                    updateBody = body
                    updateUrl = url
                    updateChecking = false
                }
            },
        )

        Spacer(Modifier.size(12.dp))

        // ============ 关于 ============
        SectionTitle("关于")
        val appContext = androidx.compose.ui.platform.LocalContext.current
        val versionName = androidx.compose.runtime.remember {
            runCatching {
                appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName
            }.getOrNull() ?: ""
        }
        Text(
            "聆序 $versionName",
            fontSize = MiuixTheme.textStyles.main.fontSize,
        )
        Text(
            "洛雪音乐 v1.9.1 的 Compose 移植版",
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
        Spacer(Modifier.size(8.dp))
        val deviceLines = androidx.compose.runtime.remember {
            val d = com.lingxu.music.core.system.DeviceInfo
            listOf(
                "设备：${d.model()}",
                "系统：${d.androidVersion()}",
                "架构：${d.abi()}",
                "语言：${d.language()}",
            )
        }
        deviceLines.forEach { line ->
            Text(
                line,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
        }

        // 开源项目信息（对齐原版 About.tsx：开源地址 / 最新版下载 / 常见问题）。
        // 原版「关于」页给出四个外链，移植版此前只有版本号与设备信息，用户无从查看项目出处。
        // 这里用一个入口汇总，弹窗内逐条给出，点击经系统浏览器打开（复用检查更新的 ACTION_VIEW 模式）。
        Spacer(Modifier.size(8.dp))
        ArrowPreference(
            title = "开源项目",
            summary = "项目地址、最新版下载与常见问题",
            onClick = { showAboutProject = true },
        )

        // 退出应用入口（对齐原版 nav_exit）：受 common.showExitBtn 控制显隐。
        // 点击先弹确认框（对齐原版「确定要退出应用吗？」），确认后 finishAffinity 回到桌面。
        if (showExitBtn) {
            Spacer(Modifier.size(8.dp))
            ArrowPreference(
                title = "退出应用",
                summary = "结束播放并退出聆序（对齐原版 common.showExitBtn）",
                onClick = { showExitConfirm = true },
            )
        }

        Spacer(Modifier.size(24.dp))
    }
    if (showAboutProject) {
        // 用一份 Link 列表驱动 UI，避免重复代码；每条独立 runCatching，单个链接失败不影响其它项。
        val aboutLinks = listOf(
            "开源地址" to "https://github.com/jty657/lx-music-compose",
            "原版项目" to "https://github.com/lyswhut/lx-music-mobile",
            "最新版下载" to "https://github.com/jty657/lx-music-compose/releases",
            "常见问题" to "https://github.com/lyswhut/lx-music-mobile/wiki",
        )
        val aboutCtx = androidx.compose.ui.platform.LocalContext.current
        GlassDialog(onDismissRequest = { showAboutProject = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("开源项目", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                Text(
                    "聆序是洛雪音乐移动版的 Compose 移植项目，完全免费、开源。使用问题可查阅常见问题或到项目 Issue 反馈。",
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Spacer(Modifier.size(12.dp))
                aboutLinks.forEach { (label, url) ->
                    // 必须显式用 onClick= 命名参数：TextActionButton 的 onClick 不是末位参数
                    // （末位是 maxLines:Int），尾随 lambda 会被错误绑定到 maxLines 导致编译失败。
                    TextActionButton(
                        text = label,
                        onClick = {
                            runCatching {
                                aboutCtx.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse(url),
                                    ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                                )
                            }
                        },
                    )
                    Spacer(Modifier.size(4.dp))
                }
                Spacer(Modifier.size(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { showAboutProject = false }) { Text("关闭") }
                }
            }
        }
    }
    if (showExitConfirm) {
        // 退出确认对齐原版 drawernav 的 confirmDialog('exit_app_tip')：
        // 文案「确定要退出应用吗？」与原版 zh-cn 一致，确认才 finishAffinity（与定时退出同一退出路径）。
        val exitCtx = androidx.compose.ui.platform.LocalContext.current
        GlassDialog(onDismissRequest = { showExitConfirm = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("退出应用", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                Text("确定要退出应用吗？")
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { showExitConfirm = false }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        showExitConfirm = false
                        (exitCtx as? android.app.Activity)?.finishAffinity()
                    }) { Text("退出") }
                }
            }
        }
    }
    if (toast != null) {
        GlassDialog(onDismissRequest = { toast = null }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("提示", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                Text(toast!!)
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { toast = null }) { Text("好") }
                }
            }
        }
    }
    if (showUpdateDialog) {
        val updateCtx = androidx.compose.ui.platform.LocalContext.current
        GlassDialog(onDismissRequest = { showUpdateDialog = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                // 对齐上游 VersionModal.tsx:221 title.textAlign: 'center'，标题居中更聚焦。
                Text(
                    updateTitle,
                    fontSize = MiuixTheme.textStyles.title1.fontSize,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.size(12.dp))
                if (updateChecking) {
                    // 对齐上游 version_tip_checking「检查更新中...」（去 emoji，沿用全站无 emoji 风格）。
                    // 复用全站统一的 LoadingHint 三点呼吸动效：只动 alpha、LocalReduceMotion 静帧降级、
                    // LiveRegion.Polite 礼貌播报，替代此前与「无数据」难区分的静态文本「正在连接更新源」。
                    LoadingHint("检查更新中...", verticalPadding = 16.dp)
                } else {
                    // 对齐上游 VersionModal.tsx:44-71 的 ScrollView 承载更新日志：
                    // 与「运行日志」弹窗同构的 heightIn + verticalScroll，长 changelog 不撑破屏幕。
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(updateBody)
                    }
                }
                Spacer(Modifier.size(16.dp))
                // 检查中同样保留「关闭」按钮（对齐上游 VersionModal.tsx:124-130 checking 状态
                // 仍有 version_btn_close「关闭」），避免按钮区在结果返回时突然出现造成弹窗高度跳变。
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (!updateChecking) {
                        // 发现新版本且拿到下载地址时给出直达入口；此前只显示一句「好」，
                        // 用户即便知道有新版本也无从下载。
                        if (updateUrl.isNotBlank()) {
                            Button(onClick = {
                                runCatching {
                                    updateCtx.startActivity(
                                        android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            android.net.Uri.parse(updateUrl),
                                        ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }
                                showUpdateDialog = false
                            }) { Text("前往下载") }
                            Spacer(Modifier.size(8.dp))
                        }
                    }
                    // 逐字对齐上游 version_btn_close「关闭」。
                    Button(onClick = { showUpdateDialog = false }) { Text("关闭") }
                }
            }
        }
    }
    if (showDislike) {
        val rules by viewModel.dislikeRules.collectAsState()
        // 对齐原版 DislikeEditModal：多行文本一次覆盖全部规则。进入弹窗时用当前规则预填
        // （每行一条，末尾补一个空行方便继续输入）；逐条添加/删除保留，作为渐进增强不破坏原交互。
        LaunchedEffect(showDislike) {
            if (showDislike) batchDislikeText = if (rules.isEmpty()) "" else rules.joinToString("\n") + "\n"
        }
        // 批量输入框淡入：只动 alpha、不触发布局；减弱动效时 tween(0) 静帧到位。
        // 修复：此前直接 targetValue=1f —— animateFloatAsState 首次组合时 Animatable 的
        // 初始值就等于 targetValue，target 恒为 1f 意味着「淡入」从不发生、输入框瞬间出现。
        // 改用全站既有范式（PlayerScreen coverAlpha/textAlpha）：先以 0f（减弱动效时直接 1f
        // 静帧）入组合，LaunchedEffect 再置 shown=true 触发 0→1 的真实淡入。
        val batchReduceMotion = LocalReduceMotion.current
        var batchShown by remember { mutableStateOf(batchReduceMotion) }
        LaunchedEffect(Unit) { batchShown = true }
        val batchAlpha by animateFloatAsState(
            targetValue = if (batchShown) 1f else 0f,
            animationSpec = tween(durationMillis = if (batchReduceMotion) 0 else MotionBaseMs),
            label = "dislikeBatchFade",
        )
        GlassDialog(onDismissRequest = { showDislike = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("不喜欢列表", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = newDislike,
                    onValueChange = { newDislike = it },
                    label = { Text("歌曲名@歌手") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.size(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = {
                        viewModel.addDislike(newDislike)
                        newDislike = ""
                    }) { Text("添加") }
                }
                Spacer(Modifier.size(12.dp))
                // —— 批量编辑（对齐原版多行覆盖）——
                androidx.compose.material3.OutlinedTextField(
                    value = batchDislikeText,
                    onValueChange = { batchDislikeText = it },
                    label = { Text("批量编辑（每行一条，保存后覆盖全部规则）") },
                    placeholder = { Text("歌曲名@歌手\n歌曲名\n@歌手") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp).graphicsLayer(alpha = batchAlpha),
                    maxLines = 6,
                )
                Spacer(Modifier.size(4.dp))
                Text(
                    // 对齐原版 setting_dislike_list_tips 第 1 条：名称中若含分隔符 '@'，需以 '#' 代替，
                    // 与 DislikeRepository.matches 的 '@'→'#' 归一化配套，让用户知道含 '@' 歌曲如何写规则。
                    "格式：歌曲名@歌手（全匹配）/ 歌曲名 / @歌手；名称含 @ 时用 # 代替；空行与重复项会自动忽略。",
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextActionButton(
                        text = "批量保存",
                        onClick = {
                            viewModel.replaceDislikeRules(batchDislikeText)
                            toast = "已保存 ${batchDislikeText.lines().map { it.trim() }.count { it.isNotEmpty() && it != "@" }} 条规则"
                        },
                    )
                }
                Spacer(Modifier.size(8.dp))
                if (rules.isEmpty()) {
                    Text(
                        "暂无规则",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        // 空态出现时礼貌播报一次，与全站 EmptyHint 的读屏语言一致
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                } else {
                    rules.forEach { rule ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            // 规则为「歌名@歌手」，长度不可控：单行省略，避免长规则换行挤压右侧删除按钮。
                            Text(
                                rule,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            // 统一走 TextActionButton：48dp 命中区 + 按压缩放 + Role.Button + 静帧降级
                            TextActionButton(
                                text = "删除",
                                onClick = { viewModel.removeDislike(rule) },
                                color = MiuixTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showImportConfirm) {
        GlassDialog(onDismissRequest = { showImportConfirm = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("导入配置", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                Text(
                    "将用备份文件覆盖当前的收藏与我的列表；备份里没有的列表会被删除。",
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                )
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { showImportConfirm = false }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        showImportConfirm = false
                        importLauncher.launch(arrayOf("application/json", "*/*"))
                    }) { Text("继续") }
                }
            }
        }
    }

    if (showTimeoutExit) {
        GlassDialog(onDismissRequest = { showTimeoutExit = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("定时停止播放", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                listOf(15, 30, 45, 60, 90, 120).forEach { min ->
                    Text(
                        "$min 分钟",
                        modifier = Modifier
                            .fillMaxWidth()
                            .dialogOptionClickable {
                                viewModel.setTimeoutExit(min)
                                showTimeoutExit = false
                            }
                            // 纯文字选项热区补到约 48dp（与搜索页/不喜欢列表同类项一致），字号不变
                            .padding(vertical = 14.dp),
                    )
                }
                // 对齐原版 TimeoutExitEditModal：允许输入任意分钟数，不再局限于固定档位。
                // 底层 setTimeoutExit(Int) 已支持任意分钟并做溢出钳制，这里只做输入解析与范围校验。
                Spacer(Modifier.size(8.dp))
                // 上限 1440 分钟（24 小时），下限 1；错误在输入框内联提示，不额外弹窗、不改动播放状态。
                val customMin = customTimeoutMinutes.trim().toIntOrNull()
                val customMinInvalid = customTimeoutMinutes.isNotEmpty() && (customMin == null || customMin !in 1..1440)
                androidx.compose.material3.OutlinedTextField(
                    value = customTimeoutMinutes,
                    onValueChange = { customTimeoutMinutes = it },
                    // 逐字对齐上游官方 i18n：src/lang/zh-cn.json timeout_exit_input_tip
                    // 「输入倒计时分钟数」（zh-tw「輸入倒數計時分鐘數」/ en-us「Enter countdown
                    // minutes」三语一致），由 src/components/TimeoutExitEditModal.tsx:75 的
                    // Input.placeholder 真实引用，与移植版自定义分钟输入框对应同一 UI 元素。
                    // 此前自译「自定义分钟（1-1440）」语义正确但非官方术语；仅改 label 字面量，
                    // 1..1440 范围校验、supportingText 内联错误提示、数字键盘与下发逻辑一律不变。
                    label = { Text("输入倒计时分钟数") },
                    singleLine = true,
                    isError = customMinInvalid,
                    supportingText = {
                        if (customMinInvalid) Text("请输入 1-1440 之间的分钟数")
                    },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.size(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextActionButton(
                        // 对齐上游 TimeoutExitEditModal.tsx:124（useTimeInfo active=true 时
                        // confirmText = t('timeout_exit_btn_update')）：src/lang/zh-cn.json
                        // 「更新定时」（zh-tw「更新定時」/ en-us「Update timing」三语一致）。
                        // 移植版 timeoutRemaining > 0 与上游 active 等价：已有定时时提示「更新定时」，
                        // 未开启时保持「开始定时」。仅补这一处状态区分文案，onClick 校验与
                        // viewModel.setTimeoutExit(min) 下发逻辑不变。
                        text = if (timeoutRemaining > 0) "更新定时" else "开始定时",
                        // 非法输入时按钮不响应，错误已由输入框内联提示；合法则落盘并关闭弹窗。
                        onClick = {
                            val min = customTimeoutMinutes.trim().toIntOrNull()
                            if (min != null && min in 1..1440) {
                                viewModel.setTimeoutExit(min)
                                showTimeoutExit = false
                            }
                        },
                    )
                }
                if (timeoutRemaining > 0) {
                    Spacer(Modifier.size(8.dp))
                    Text(
                        "取消定时",
                        color = MiuixTheme.colorScheme.error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .dialogOptionClickable {
                                viewModel.setTimeoutExit(0)
                                showTimeoutExit = false
                            }
                            // 同上：热区补到约 48dp
                            .padding(vertical = 14.dp),
                    )
                }
            }
        }
    }
    }

    if (showPlayCache) {
        // 容量档位按 MB 选，不弹键盘输入：原版是数字输入框，但移动端弹一次键盘再校验
        // 反而比点选慢；档位覆盖 1MB~512MB，「关闭」单独作为 0（不缓存）。
        GlassDialog(onDismissRequest = { showPlayCache = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("播放缓存", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(4.dp))
                Text(
                    "已缓存 ${formatSize(playCacheUsedBytes)}" +
                        if (playCacheKb <= 0) "（当前已关闭）"
                        else " / 上限 ${formatSize(playCacheKb.toLong() * 1024)}",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Spacer(Modifier.size(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        label = "关闭",
                        selected = playCacheKb <= 0,
                        onClick = {
                            viewModel.setPlayCacheSizeKb(0)
                            playCacheUsedBytes = 0L
                        },
                    )
                    FilterChip(
                        label = "1 MB",
                        selected = playCacheKb == 1024,
                        onClick = { viewModel.setPlayCacheSizeKb(1024) },
                    )
                    FilterChip(
                        label = "32 MB",
                        selected = playCacheKb == 32 * 1024,
                        onClick = { viewModel.setPlayCacheSizeKb(32 * 1024) },
                    )
                }
                Spacer(Modifier.size(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(64, 128, 256, 512).forEach { mb ->
                        FilterChip(
                            label = "$mb MB",
                            selected = playCacheKb == mb * 1024,
                            onClick = { viewModel.setPlayCacheSizeKb(mb * 1024) },
                        )
                    }
                }
                Spacer(Modifier.size(8.dp))
                Text(
                    "听过的歌会写入本地，重复播放不再重新下载；关闭后每次播放都走网络。",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Spacer(Modifier.size(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = {
                        val cleared = viewModel.clearPlayCache()
                        playCacheUsedBytes = 0L
                        toast = if (cleared > 0) "已清理 ${formatSize(cleared)} 播放缓存" else "没有可清理的播放缓存"
                        showPlayCache = false
                    }) { Text("清空缓存") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = { showPlayCache = false }) { Text("完成") }
                }
            }
        }
    }

    if (showMetaCache) {
        GlassDialog(onDismissRequest = { showMetaCache = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("歌词与链接缓存", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(4.dp))
                Text(
                    "切歌/回上一首时直接复用，命中后不再重复取词与取址。清空后下次播放会重新获取。",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Spacer(Modifier.size(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("歌词", modifier = Modifier.weight(1f))
                    Text(
                        "$metaLyricCount 条",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    Spacer(Modifier.size(12.dp))
                    Button(onClick = {
                        val n = com.lingxu.music.core.repository.MetaCache.clearLyric()
                        refreshMetaCounts()
                        toast = if (n > 0) "已清理 $n 条歌词缓存" else "没有可清理的歌词缓存"
                    }) { Text("清空") }
                }
                Spacer(Modifier.size(8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("播放链接", modifier = Modifier.weight(1f))
                    Text(
                        "$metaUrlCount 条",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    Spacer(Modifier.size(12.dp))
                    Button(onClick = {
                        val n = com.lingxu.music.core.repository.MetaCache.clearUrl()
                        refreshMetaCounts()
                        toast = if (n > 0) "已清理 $n 条链接缓存" else "没有可清理的链接缓存"
                    }) { Text("清空") }
                }
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { showMetaCache = false }) { Text("完成") }
                }
            }
        }
    }

    // 运行日志查看/清空（对齐原版 ConfirmAlert：展示文本 + 清空 + 关闭）。
    // 打开时取一次快照：避免展示期间新日志持续写入导致文本跳动、难以阅读；
    // 清空后重新取快照并就地刷新副标题计数。仅动 alpha 的弹窗进场由 GlassDialog 统一负责。
    if (showRuntimeLog) {
        GlassDialog(onDismissRequest = { showRuntimeLog = false }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("运行日志", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(4.dp))
                Text(
                    "音源脚本与内置 SDK 的最近输出，用于排查导入/搜索失败。仅存于本次运行，重启后清空。",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Spacer(Modifier.size(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        // 限定高度：长日志在弹窗内滚动，不撑破屏幕（斟酌过高度不触发布局抖动）
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (runtimeLogText.isBlank()) {
                        Text(
                            "暂无日志。使用音源或搜索后可在此查看输出。",
                            fontSize = MiuixTheme.textStyles.body2.fontSize,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    } else {
                        Text(
                            runtimeLogText,
                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                        )
                    }
                }
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    // 对齐上游 src/screens/Home/Views/Setting/settings/Other/Log.tsx:65 的
                    // showConfirm={!!logText} 与 src/components/common/ConfirmAlert.tsx:118-122：
                    // 日志为空时不展示「清空」 destructive 按钮，避免空态下点击产生无意义反馈；
                    // 仅有日志时保留既有清空入口与 error 色语义，按钮区仍右对齐、无布局抖动。
                    if (runtimeLogText.isNotBlank()) {
                        TextActionButton(
                            text = "清空",
                            color = MiuixTheme.colorScheme.error,
                            onClick = {
                                com.lingxu.music.core.system.AppLog.clear()
                                runtimeLogText = com.lingxu.music.core.system.AppLog.snapshot()
                                // 对齐上游 src/lang/zh-cn.json setting_other_log_tip_clean_success
                                //「日志清理完成」（zh-tw「日誌清理完成」/ en-us「Log cleanup complete」
                                // 三语一致），由 Log.tsx:39 清空成功后 toast 真实引用。
                                toast = "日志清理完成"
                            },
                        )
                        Spacer(Modifier.size(8.dp))
                    }
                    Button(onClick = { showRuntimeLog = false }) { Text("完成") }
                }
            }
        }
    }
}

/**
 * 字节数转可读大小（与设置页「清除缓存」提示同一口径，保留一位小数）。
 *
 * 对齐上游 `utils/common.ts` 的 `sizeFormate`（提交 16b33c9 / issue #1108，v1.9.2）：
 * 进制本就是 1024（二进制），旧标签 KB/MB/GB 会让用户误以为是 1000 进制；
 * 改用 IEC 标准 KiB/MiB/GiB 并补齐 TiB 档（上游共 B/KiB/MiB/GiB/TiB 五档）。
 * 仅改显示单位标签，数值口径（1024）、精度与所有调用点均不变，纯文案对齐。
 */
private fun formatSize(bytes: Long): String = when {
    bytes <= 0L -> "0 B"
    bytes < 1024L -> "$bytes B"
    bytes < 1024L * 1024L -> String.format("%.1f KiB", bytes / 1024.0)
    bytes < 1024L * 1024L * 1024L -> String.format("%.1f MiB", bytes / 1024.0 / 1024.0)
    bytes < 1024L * 1024L * 1024L * 1024L -> String.format("%.2f GiB", bytes / 1024.0 / 1024.0 / 1024.0)
    else -> String.format("%.2f TiB", bytes / 1024.0 / 1024.0 / 1024.0 / 1024.0)
}

@Composable
private fun SectionTitle(text: String) {
    // 分区标题放大一档并用 primary 色，与正文 summary 拉开层次，便于快速扫读。
    // 读屏语义补齐：设置页是全站最长的单列滚动页（18 个分区），此前这些标题只是普通
    // Text，TalkBack 用户只能从头到尾线性通读，无法用「标题导航」在分区间快速跳转。
    // 这里给每个分区标题补 heading() 语义，读屏可将其识别为标题节点并支持按标题跳转，
    // 与全站读屏语义审计主线（禁用态、Slider、封面音符等，见第 154/151/159/160 轮）一致。
    // 纯语义标注：不改字号/颜色/padding/间距/圆角/阴影/字体/深色模式/响应式/组件结构，
    // 不改动效，不触 backdrop 采样边界，不改任何布局、偏好键与业务逻辑。
    Text(
        text,
        fontSize = MiuixTheme.textStyles.body1.fontSize,
        color = MiuixTheme.colorScheme.primary,
        modifier = Modifier
            .padding(top = 6.dp, bottom = 2.dp)
            .semantics { heading() },
    )
    Spacer(Modifier.size(4.dp))
}
