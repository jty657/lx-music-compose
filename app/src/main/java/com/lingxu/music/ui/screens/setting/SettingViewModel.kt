package com.lingxu.music.ui.screens.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingxu.music.LxApp
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * 设置页 ViewModel。分组对齐原版 screens/Home/Views/Setting/settings：
 * Basic（基本）/ Player（播放）/ Lyric（歌词）/ Search（搜索）/ List（列表）/ Sync（同步备份）
 */
class SettingViewModel : ViewModel() {

    private val settings get() = LxApp.app.settings

    // 滑块每帧回调都要落盘，各设置项独立的节流时间戳
    private val throttleMarks = java.util.concurrent.ConcurrentHashMap<String, Long>()

    /** 距上次通过不足 intervalMs 则跳过；否则更新时间戳并返回 true */
    private fun throttle(key: String, intervalMs: Long): Boolean {
        val now = System.currentTimeMillis()
        val last = throttleMarks.put(key, now) ?: 0L
        return now - last >= intervalMs
    }

    private fun clearThrottle(key: String) {
        throttleMarks.remove(key)
    }

    private fun <T> state(flow: kotlinx.coroutines.flow.Flow<T>, initial: T): StateFlow<T> =
        MutableStateFlow(initial).also { s ->
            viewModelScope.launch { flow.collect { s.value = it } }
        }

    // ============ 基本 ============
    val themeMode: StateFlow<String> = state(settings.theme, "system")
    val themeColor: StateFlow<String> = state(settings.themeColor, "default")
    // 原版 theme.dynamicBg：播放页背景跟随封面主色，默认 false
    val dynamicBg: StateFlow<Boolean> = state(settings.dynamicBg, false)
    // 原版 theme.hideBgDark：深色模式下隐藏播放页背景，默认 false
    val hideBgDark: StateFlow<Boolean> = state(settings.hideBgDark, false)
    val lang: StateFlow<String> = state(settings.lang, "system")
    val fontScale: StateFlow<Float> = state(settings.fontScale, 1f)
    val shareType: StateFlow<String> = state(settings.shareType, "system")
    // 原版 download.fileName：分享名称格式三档，默认「歌名 - 歌手」
    val shareNameFormat: StateFlow<String> = state(settings.shareNameFormat, "歌名 - 歌手")
    val autoHidePlayBar: StateFlow<Boolean> = state(settings.autoHidePlayBar, true)
    val allowProgressBarSeek: StateFlow<Boolean> = state(settings.allowProgressBarSeek, true)
    val sourceNameType: StateFlow<String> = state(settings.sourceNameType, "real")
    // 原版 common.showBackBtn：二级页返回键显隐，默认 true 保持移植版既有手感
    val showBackBtn: StateFlow<Boolean> = state(settings.showBackBtn, true)
    // 原版 common.showExitBtn：退出应用入口显隐，默认 true 对齐原版
    val showExitBtn: StateFlow<Boolean> = state(settings.showExitBtn, true)

    // ============ 播放 ============
    val quality: StateFlow<String> = state(settings.quality, "128k")
    val playMode: StateFlow<String> = state(settings.playMode, "listLoop")
    val startupAutoPlay: StateFlow<Boolean> = state(settings.startupAutoPlay, false)
    val startupPushPlayDetail: StateFlow<Boolean> = state(settings.startupPushPlayDetail, false)
    val isSavePlayTime: StateFlow<Boolean> = state(settings.isSavePlayTime, false)
    val isHandleAudioFocus: StateFlow<Boolean> = state(settings.isHandleAudioFocus, true)
    // 原版 player.isEnableAudioOffload：音频卸载（省电），默认 false（v1.9.2 起禁用）
    val enableAudioOffload: StateFlow<Boolean> = state(settings.enableAudioOffload, false)
    // 原版 player.isShowNotificationImage：媒体通知/锁屏是否显示专辑封面
    val isShowNotificationImage: StateFlow<Boolean> = state(settings.isShowNotificationImage, true)

    // ============ 不喜欢列表 ============
    val dislikeRules: StateFlow<List<String>> = state(LxApp.app.dislikeRepository.rules, emptyList())

    fun addDislike(rule: String) {
        viewModelScope.launch { LxApp.app.dislikeRepository.add(rule) }
    }

    fun removeDislike(rule: String) {
        viewModelScope.launch { LxApp.app.dislikeRepository.remove(rule) }
    }

    /** 全量覆盖不喜欢规则（对齐原版 DislikeEditModal 的多行批量编辑） */
    fun replaceDislikeRules(text: String) {
        viewModelScope.launch { LxApp.app.dislikeRepository.replaceAll(text) }
    }

    // ============ 歌词 ============
    val showLyricTranslation: StateFlow<Boolean> = state(settings.showLyricTranslation, false)
    val showLyricRoma: StateFlow<Boolean> = state(settings.showLyricRoma, false)
    val lyricAlign: StateFlow<String> = state(settings.lyricAlign, "left")
    val lyricFontSize: StateFlow<Float> = state(settings.lyricFontSize, 1f)
    val isZoomActiveLrc: StateFlow<Boolean> = state(settings.isZoomActiveLrc, false)
    val lyricFontShadow: StateFlow<Boolean> = state(settings.lyricFontShadow, false)
    // 原版 playDetail.isShowLyricProgressSetting：滚动歌词时显示逐句定位线
    val showLyricProgress: StateFlow<Boolean> = state(settings.showLyricProgress, false)
    // 原版 player.isS2t：歌词简繁转换
    val isS2t: StateFlow<Boolean> = state(settings.isS2t, false)
    // 原版 desktopLyric.enable：桌面歌词悬浮窗
    val desktopLyricEnabled: StateFlow<Boolean> = state(settings.desktopLyricEnabled, false)
    // 原版 desktopLyric.isLock：位置锁定（写入后由 LxApp 的 Flow 监听同步给悬浮窗）
    val desktopLyricLocked: StateFlow<Boolean> = state(settings.desktopLyricLocked, false)
    val desktopLyricFontSize: StateFlow<Float> = state(settings.desktopLyricFontSize, 18f)
    // 对齐原版桌面歌词样式项：写入后由 LxApp 的 Flow 监听同步给原生悬浮窗
    val desktopLyricSingleLine: StateFlow<Boolean> = state(settings.desktopLyricSingleLine, false)
    val desktopLyricToggleAnima: StateFlow<Boolean> = state(settings.desktopLyricToggleAnima, true)
    val desktopLyricOpacity: StateFlow<Int> = state(settings.desktopLyricOpacity, 100)
    val desktopLyricTextPositionX: StateFlow<String> = state(settings.desktopLyricTextPositionX, "center")
    val desktopLyricTextPositionY: StateFlow<String> = state(settings.desktopLyricTextPositionY, "top")
    // 原版 desktopLyric.maxLineNum：悬浮歌词显示行数 1~8，默认 5
    val desktopLyricMaxLineNum: StateFlow<Int> = state(settings.desktopLyricMaxLineNum, 5)
    // 原版 desktopLyric.width：悬浮窗宽度百分比 10~100，默认 100
    val desktopLyricWidth: StateFlow<Int> = state(settings.desktopLyricWidth, 100)
    // 原版 desktopLyric.style.lyricPlayedColor：null = 跟随主题主色（老用户默认）
    val desktopLyricPlayedColor: StateFlow<String?> = state(settings.desktopLyricPlayedColor, null)
    // 原版 desktopLyric.style.lyricUnplayColor：null = 沿用历史次要白（老用户默认）
    val desktopLyricUnplayColor: StateFlow<String?> = state(settings.desktopLyricUnplayColor, null)
    // 原版 desktopLyric.style.lyricShadowColor：null = 按文字亮度自动推导（老用户默认）
    val desktopLyricShadowColor: StateFlow<String?> = state(settings.desktopLyricShadowColor, null)

    // ============ 搜索 ============
    val isShowHotSearch: StateFlow<Boolean> = state(settings.isShowHotSearch, false)
    val isShowHistorySearch: StateFlow<Boolean> = state(settings.isShowHistorySearch, false)

    // ============ 列表 ============
    val isShowSource: StateFlow<Boolean> = state(settings.isShowSource, true)
    val isShowAlbumName: StateFlow<Boolean> = state(settings.isShowAlbumName, false)
    val isShowInterval: StateFlow<Boolean> = state(settings.isShowInterval, true)
    val addMusicLocation: StateFlow<String> = state(settings.addMusicLocation, "top")
    // 原版 list.isSaveScrollLocation：返回列表时记住滚动位置
    val saveScrollLocation: StateFlow<Boolean> = state(settings.saveScrollLocation, true)
    // 原版 list.isClickPlayList：点击列表歌曲切到当前列表播放，默认 true（保持移植版既有行为）
    val isClickPlayList: StateFlow<Boolean> = state(settings.isClickPlayList, true)

    // ============ 液态玻璃 ============
    val blurEnabled: StateFlow<Boolean> = state(settings.blurEnabled, true)
    val blurRadius: StateFlow<Float> = state(settings.blurRadius, 24f)

    // ============ 播放增强 ============
    val playbackRate: StateFlow<Float> = state(settings.playbackRate, 1f)
    val volume: StateFlow<Float> = state(settings.volume, 1f)
    // 原版 player.cacheSize：播放缓存上限（KB）。0 = 不缓存。
    val playCacheSizeKb: StateFlow<Int> = state(settings.playCacheSizeKb, 1024)
    val timeoutExitPlayed: StateFlow<Boolean> = state(settings.timeoutExitPlayed, true)

    fun setPlayCacheSizeKb(kb: Int) {
        viewModelScope.launch { settings.setPlayCacheSizeKb(kb.coerceAtLeast(0)) }
    }

    /** 清空播放缓存，返回清理前的占用字节数（供 UI 提示） */
    fun clearPlayCache(): Long = com.lingxu.music.core.player.PlaybackCache.clear()

    // ============ 自定义音源 ============
    val userApiLog: StateFlow<Boolean> = state(settings.enableUserApiLog, false)

    // ============ 系统能力（对齐原版 utils / 版本更新） ============
    /** 电池优化白名单状态：true 表示已忽略优化（后台播放更稳）。 */
    private val _batteryIgnored = MutableStateFlow(
        com.lingxu.music.core.system.BatteryOptimization.isIgnoring(LxApp.app.applicationContext)
    )
    val batteryIgnored: StateFlow<Boolean> = _batteryIgnored

    fun refreshBatteryIgnored() {
        _batteryIgnored.value =
            com.lingxu.music.core.system.BatteryOptimization.isIgnoring(LxApp.app.applicationContext)
    }

    /**
     * 检查更新：返回版本名、更新日志与下载地址。
     * 结果通过回调交给 UI，避免 ViewModel 持有 Activity 上下文。
     */
    private var updateJob: Job? = null

    fun checkUpdate(currentVersion: String, onResult: (title: String, body: String, downloadUrl: String) -> Unit) {
        // 连点时取消上一次在途请求：否则多个请求并发，先返回的旧结果可能覆盖后一次，
        // 且 UI 会在已有结果后又被迟到的响应改写。
        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            val latest = runCatching { LxApp.app.updateRepository.checkLatest() }.getOrNull()
            if (latest == null) {
                onResult("检查失败", "无法连接更新源，请稍后重试", "")
                return@launch
            }
            if (com.lingxu.music.core.repository.UpdateRepository.compareVersion(
                    latest.versionName, currentVersion
                ) <= 0
            ) {
                // 逐字对齐上游官方 i18n：src/lang/zh-cn.json version_title_latest
                //「🎉 当前版本已是最新 🎊」（zh-tw「🎉 目前版本已是最新 🎊」/ en-us
                //「🎉 The current version is already the latest 🎊」三语核心措辞一致），由
                // src/navigation/components/VersionModal.tsx:93 在 versionInfo.isLatest 时作为
                // 更新弹窗标题真实引用。此前自译「已是最新版本」语义正确但非官方措辞；仅采用
                // 官方核心措辞「当前版本已是最新」，保留移植版弹窗标题（检查更新中/发现新版本/
                // 检查失败）统一的无 emoji 风格，不引入上游 emoji 装饰。body 的「当前版本 X」
                // 与 downloadUrl 判断一律不变。
                onResult("当前版本已是最新", "当前版本 $currentVersion", "")
                return@launch
            }
            val log = latest.changelog.ifBlank { "发现新版本 ${latest.versionName}" }
            onResult("发现新版本 ${latest.versionName}", log, latest.downloadUrl)
        }
    }

    fun cycleTheme() = launch { settings.setTheme(next(themeMode.value, listOf("system", "light", "dark", "monet"))) }

    fun setDynamicBg(value: Boolean) = launch { settings.setDynamicBg(value) }

    fun setHideBgDark(value: Boolean) = launch { settings.setHideBgDark(value) }

    fun cycleThemeColor() = launch {
        settings.setThemeColor(next(themeColor.value, com.lingxu.music.ui.theme.ThemeColors.keys.toList()))
    }

    fun cycleLang() = launch { settings.setLang(next(lang.value, listOf("system", "zh_cn", "zh_tw", "en"))) }

    fun setFontScale(value: Float) = launch { settings.setFontScale(value.coerceIn(0.8f, 1.6f)) }

    fun cycleShareType() = launch { settings.setShareType(next(shareType.value, listOf("system", "clipboard"))) }

    /** 分享名称格式（原版 download.fileName）：歌名 - 歌手 → 歌手 - 歌名 → 歌名，循环 */
    fun cycleShareNameFormat() = launch {
        settings.setShareNameFormat(
            next(shareNameFormat.value, listOf("歌名 - 歌手", "歌手 - 歌名", "歌名")),
        )
    }

    fun setAutoHidePlayBar(value: Boolean) = launch { settings.setAutoHidePlayBar(value) }
    fun setAllowProgressBarSeek(value: Boolean) = launch { settings.setAllowProgressBarSeek(value) }

    /** 音源显示名类型：real 原名 / alias 别名，与原版 common.sourceNameType 一致 */
    fun cycleSourceNameType() = launch {
        val nextValue = if (sourceNameType.value == "real") "alias" else "real"
        settings.setSourceNameType(nextValue)
    }

    /** 二级页返回按钮显隐（原版 common.showBackBtn），写盘后由 AppRoot 下发到全站返回键 */
    fun setShowBackBtn(value: Boolean) = launch { settings.setShowBackBtn(value) }

    /** 退出应用入口显隐（原版 common.showExitBtn） */
    fun setShowExitBtn(value: Boolean) = launch { settings.setShowExitBtn(value) }

    fun cycleQuality() = launch { settings.setQuality(next(quality.value, listOf("128k", "192k", "320k", "flac", "flac24bit"))) }

    fun cyclePlayMode() = launch {
        val options = com.lingxu.music.core.player.PlayMode.ALL
        settings.setPlayMode(next(playMode.value, options))
    }

    fun setStartupAutoPlay(value: Boolean) = launch { settings.setStartupAutoPlay(value) }
    fun setStartupPushPlayDetail(value: Boolean) = launch { settings.setStartupPushPlayDetail(value) }
    fun setIsSavePlayTime(value: Boolean) = launch { settings.setIsSavePlayTime(value) }
    fun setIsHandleAudioFocus(value: Boolean) = launch { settings.setIsHandleAudioFocus(value) }
    /** 音频卸载开关（原版 player.isEnableAudioOffload），写盘后由 LxApp 下发到播放器 */
    fun setEnableAudioOffload(value: Boolean) = launch { settings.setEnableAudioOffload(value) }
    fun setIsShowNotificationImage(value: Boolean) = launch { settings.setIsShowNotificationImage(value) }
    fun setPlaybackRate(value: Float) = launch { settings.setPlaybackRate(value.coerceIn(0.5f, 3f)) }
    fun setVolume(value: Float) = launch { settings.setVolume(value.coerceIn(0f, 1f)) }
    /**
     * 倍速/音量：滑块每帧都会回调，拖动中只更新播放器，落盘节流到 120ms 一次。
     * 节流跳过的最后一次值存入 pending，离开页面时由 [commitPlaybackRate]/[commitVolume] 补写，
     * 否则用户拖完就退出的最终值会丢失（此前这两个 commit 定义了却从未被调用）。
     */
    private var pendingRate: Float? = null
    private var pendingVolume: Float? = null

    fun setPlaybackRateAndApply(value: Float) {
        val rate = value.coerceIn(0.5f, 3f)
        pendingRate = rate
        LxApp.app.playerRepository.setPlaybackRate(rate)
        if (throttle("rate", 120)) {
            pendingRate = null
            launch { settings.setPlaybackRate(rate) }
        }
    }

    fun setVolumeAndApply(value: Float) {
        val vol = value.coerceIn(0f, 1f)
        pendingVolume = vol
        LxApp.app.playerRepository.setVolume(vol)
        if (throttle("volume", 120)) {
            pendingVolume = null
            launch { settings.setVolume(vol) }
        }
    }

    /** 离开设置页时补写节流跳过的最终值，确保最后调整的倍速不丢失 */
    fun commitPlaybackRate() {
        val value = pendingRate ?: return
        pendingRate = null
        clearThrottle("rate")
        launch { settings.setPlaybackRate(value) }
    }

    fun commitVolume() {
        val value = pendingVolume ?: return
        pendingVolume = null
        clearThrottle("volume")
        launch { settings.setVolume(value) }
    }

    fun setTimeoutExit(minutes: Int) = launch {
        settings.setTimeoutExitMinutes(minutes)
        LxApp.app.playerRepository.startTimeoutExit(minutes, settings.timeoutExitPlayed.first())
    }

    fun setTimeoutExitPlayed(value: Boolean) = launch {
        settings.setTimeoutExitPlayed(value)
        val current = settings.timeoutExitMinutes.first()
        if (current > 0) LxApp.app.playerRepository.startTimeoutExit(current, value)
    }

    fun setShowLyricTranslation(value: Boolean) = launch { settings.setShowLyricTranslation(value) }
    fun setShowLyricRoma(value: Boolean) = launch { settings.setShowLyricRoma(value) }
    // 对齐原版 playDetail.style.align 的 left/center/right 三档循环（此前只循环两档）
    fun cycleLyricAlign() = launch { settings.setLyricAlign(next(lyricAlign.value, listOf("left", "center", "right"))) }
    fun setLyricFontSize(value: Float) = launch { settings.setLyricFontSize(value.coerceIn(0.8f, 1.8f)) }
    fun setIsZoomActiveLrc(value: Boolean) = launch { settings.setIsZoomActiveLrc(value) }
    fun setLyricFontShadow(value: Boolean) = launch { settings.setLyricFontShadow(value) }
    fun setShowLyricProgress(value: Boolean) = launch { settings.setShowLyricProgress(value) }
    fun setIsS2t(value: Boolean) = launch { settings.setIsS2t(value) }

    /**
     * 桌面歌词开关：写设置的同时立即建/拆悬浮窗。
     * 权限不足时由 UI 负责引导授权，这里只做「有权限才真正显示」的兜底，
     * 避免用户在系统设置里撤销权限后再次打开开关时抛异常。
     */
    fun setDesktopLyricEnabled(value: Boolean) = launch {
        settings.setDesktopLyricEnabled(value)
        if (value) {
            val context = LxApp.app
            if (com.lingxu.music.core.system.DesktopLyric.canShow(context)) {
                com.lingxu.music.core.system.DesktopLyric.start(context)
            }
        } else {
            com.lingxu.music.core.system.DesktopLyric.stop()
        }
    }

    /** 桌面歌词位置锁定（原版 desktopLyric.isLock）：只写设置，实时生效由 LxApp 的 Flow 监听负责 */
    fun setDesktopLyricLocked(value: Boolean) = launch { settings.setDesktopLyricLocked(value) }

    /** 桌面歌词单行 / 切换动画 / 文字对齐：低频开关，只写设置，由 LxApp 监听同步 */
    fun setDesktopLyricSingleLine(value: Boolean) = launch { settings.setDesktopLyricSingleLine(value) }
    fun setDesktopLyricToggleAnima(value: Boolean) = launch { settings.setDesktopLyricToggleAnima(value) }
    fun setDesktopLyricTextPositionX(value: String) = launch { settings.setDesktopLyricTextPositionX(value) }
    fun setDesktopLyricTextPositionY(value: String) = launch { settings.setDesktopLyricTextPositionY(value) }
    /** 桌面歌词主题色（原版 lyricPlayedColor）：只写设置，实时生效由 LxApp 监听同步 */
    fun setDesktopLyricPlayedColor(value: String?) = launch { settings.setDesktopLyricPlayedColor(value) }
    /** 桌面歌词未播放行颜色（原版 lyricUnplayColor）：只写设置，实时生效由 LxApp 监听同步 */
    fun setDesktopLyricUnplayColor(value: String?) = launch { settings.setDesktopLyricUnplayColor(value) }
    /** 桌面歌词阴影颜色（原版 lyricShadowColor）：只写设置，实时生效由 LxApp 监听同步 */
    fun setDesktopLyricShadowColor(value: String?) = launch { settings.setDesktopLyricShadowColor(value) }

    /** 桌面歌词显示行数（原版 maxLineNum）：滑块回调即时生效，节流写盘，离开页面补写 */
    private var pendingDesktopLyricMaxLineNum: Int? = null

    fun setDesktopLyricMaxLineNum(value: Int) {
        val v = value.coerceIn(1, 8)
        pendingDesktopLyricMaxLineNum = v
        com.lingxu.music.core.system.DesktopLyric.setMaxLineNum(v)
        if (throttle("desktopLyricMaxLineNum", 150)) {
            pendingDesktopLyricMaxLineNum = null
            launch { settings.setDesktopLyricMaxLineNum(v) }
        }
    }

    fun commitDesktopLyricMaxLineNum() {
        val value = pendingDesktopLyricMaxLineNum ?: return
        pendingDesktopLyricMaxLineNum = null
        clearThrottle("desktopLyricMaxLineNum")
        launch { settings.setDesktopLyricMaxLineNum(value) }
    }

    /** 桌面歌词宽度（原版 width）：滑块回调即时生效，节流写盘，离开页面补写 */
    private var pendingDesktopLyricWidth: Int? = null

    fun setDesktopLyricWidth(value: Int) {
        val v = value.coerceIn(10, 100)
        pendingDesktopLyricWidth = v
        com.lingxu.music.core.system.DesktopLyric.setWidthPercent(v)
        if (throttle("desktopLyricWidth", 150)) {
            pendingDesktopLyricWidth = null
            launch { settings.setDesktopLyricWidth(v) }
        }
    }

    fun commitDesktopLyricWidth() {
        val value = pendingDesktopLyricWidth ?: return
        pendingDesktopLyricWidth = null
        clearThrottle("desktopLyricWidth")
        launch { settings.setDesktopLyricWidth(value) }
    }

    /** 桌面歌词不透明度：滑块高频回调，立即生效 + 节流写盘（同字号），离开页面补写 */
    private var pendingDesktopLyricOpacity: Int? = null

    fun setDesktopLyricOpacity(value: Int) {
        val v = value.coerceIn(10, 100)
        pendingDesktopLyricOpacity = v
        com.lingxu.music.core.system.DesktopLyric.setTextOpacity(v)
        if (throttle("desktopLyricOpacity", 150)) {
            pendingDesktopLyricOpacity = null
            launch { settings.setDesktopLyricOpacity(v) }
        }
    }

    fun commitDesktopLyricOpacity() {
        val value = pendingDesktopLyricOpacity ?: return
        pendingDesktopLyricOpacity = null
        clearThrottle("desktopLyricOpacity")
        launch { settings.setDesktopLyricOpacity(value) }
    }

    /** 桌面歌词字号：悬浮窗存在时实时生效，落盘节流避免滑块每帧写 DataStore */
    private var pendingDesktopLyricFont: Float? = null

    fun setDesktopLyricFontSize(value: Float) {
        val sp = value.coerceIn(12f, 30f)
        pendingDesktopLyricFont = sp
        com.lingxu.music.core.system.DesktopLyric.setFontSize(sp)
        if (throttle("desktopLyricFont", 150)) {
            pendingDesktopLyricFont = null
            launch { settings.setDesktopLyricFontSize(sp) }
        }
    }

    /** 离开设置页时补写节流跳过的最终字号，避免拖完即返回导致设置丢失 */
    fun commitDesktopLyricFontSize() {
        val value = pendingDesktopLyricFont ?: return
        pendingDesktopLyricFont = null
        clearThrottle("desktopLyricFont")
        launch { settings.setDesktopLyricFontSize(value) }
    }

    fun setIsShowHotSearch(value: Boolean) = launch { settings.setIsShowHotSearch(value) }
    fun setIsShowHistorySearch(value: Boolean) = launch { settings.setIsShowHistorySearch(value) }

    fun setIsShowSource(value: Boolean) = launch { settings.setIsShowSource(value) }
    fun setIsShowAlbumName(value: Boolean) = launch { settings.setIsShowAlbumName(value) }
    fun setIsShowInterval(value: Boolean) = launch { settings.setIsShowInterval(value) }
    fun cycleAddMusicLocation() = launch { settings.setAddMusicLocation(next(addMusicLocation.value, listOf("bottom", "top"))) }
    fun setSaveScrollLocation(value: Boolean) = launch { settings.setSaveScrollLocation(value) }
    fun setIsClickPlayList(value: Boolean) = launch { settings.setIsClickPlayList(value) }

    fun setBlurEnabled(value: Boolean) = launch { settings.setBlurEnabled(value) }
    private var pendingBlurRadius: Float? = null

    /**
     * 模糊强度滑块每帧回调都会写 DataStore 并重建 GlassContext（整屏 backdrop 重画）。
     * 落盘节流到 200ms 一次：拖动时仍有视觉反馈，但不再每帧重画整屏。
     */
    fun setBlurRadius(value: Float) {
        pendingBlurRadius = value
        if (throttle("blur", 200)) launch { settings.setBlurRadius(value) }
    }

    /** 拖动结束时补一次落盘，确保最终值被保存 */
    fun commitBlurRadius() {
        val value = pendingBlurRadius ?: return
        pendingBlurRadius = null
        clearThrottle("blur")
        launch { settings.setBlurRadius(value) }
    }

    fun setUserApiLog(value: Boolean) = launch { settings.setEnableUserApiLog(value) }

    private fun next(current: String, options: List<String>): String =
        options[(options.indexOf(current) + 1) % options.size]

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}
