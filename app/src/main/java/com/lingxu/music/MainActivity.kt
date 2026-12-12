package com.lingxu.music

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.lingxu.music.core.player.PlaybackService
import com.lingxu.music.ui.AppRoot
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNeededPermissions()
        // 启动播放服务（MediaSession 接管播放，提供后台播放与媒体通知）
        startService(Intent(this, PlaybackService::class.java))
        // 外部 Scheme 调用：对齐原版 v1.4.0 的 lxmusic:// deeplink（playerAction）。
        // 只解析播放控制这一个最小子集，复用既有 PlayerRepository 接口，
        // 不新增 Activity、不改路由/状态管理/播放内核。
        handleScheme(intent)
        setContent {
            AppRoot()
        }
    }

    /**
     * singleTask 模式下 App 已在后台时，新的 deeplink 走 onNewIntent 而非 onCreate。
     * 这里把新 Intent 设为当前并同样解析，保证「已在后台时点外部链接」也生效。
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleScheme(intent)
    }

    /**
     * 解析 lxmusic://player/<action>：play / pause / togglePlay / skipNext / skipPrev /
     * collect / uncollect / dislike。
     * 与原版 src/core/init/deeplink/playerAction.ts 的八个动作一一对应：
     * - play / pause 为「确保播放 / 确保暂停」的幂等精确控制（原版 play() / pause()）；
     * - togglePlay 为反转当前播放态；skipNext / skipPrev 为切歌；
     * - collect / uncollect / dislike 作用于「当前播放曲目」，对齐原版 collectMusic /
     *   uncollectMusic / dislikeMusic（均先判空音乐项，空则 no-op）。
     *
     * 三个新动作只复用既有 FavoritesRepository / DislikeRepository 的 suspend 方法与
     * PlayerRepository 的当前曲目状态，经 lifecycleScope 启动协程（Activity 销毁自动取消），
     * 不碰路由 / 状态管理结构 / 播放内核 / 音源协议 / Glass 采样边界。
     */
    private fun handleScheme(intent: Intent?) {
        val uri = intent?.data ?: return
        if (!"lxmusic".equals(uri.scheme, ignoreCase = true)) return
        val segments = uri.pathSegments
        if (segments.size < 2 || segments[0] != "player") return
        when (segments[1]) {
            "play" -> LxApp.app.playerRepository.play()
            "pause" -> LxApp.app.playerRepository.pause()
            "togglePlay" -> LxApp.app.playerRepository.togglePlay()
            "skipNext" -> LxApp.app.playerRepository.next()
            "skipPrev" -> LxApp.app.playerRepository.prev()
            "collect" -> handleCollect()
            "uncollect" -> handleUncollect()
            "dislike" -> handleDislike()
        }
    }

    /**
     * 收藏当前播放曲目（对齐原版 collectMusic → addListMusics(LOVE, ..., addMusicLocationType)）。
     * 原版是「加入」语义而非反转，故先用 isFavorite 判重，仅未收藏时 toggle 加入，幂等安全；
     * 当前曲目为空时 no-op（对齐原版 `if (!musicInfo) return`）。
     */
    private fun handleCollect() {
        val app = LxApp.app
        val current = app.playerRepository.state.value.current ?: return
        lifecycleScope.launch {
            if (!app.favoritesRepository.isFavorite(current.id)) {
                app.favoritesRepository.toggle(current)
            }
        }
    }

    /** 取消收藏当前播放曲目（对齐原版 uncollectMusic → removeListMusics(LOVE, [id])），幂等。 */
    private fun handleUncollect() {
        val app = LxApp.app
        val current = app.playerRepository.state.value.current ?: return
        lifecycleScope.launch {
            app.favoritesRepository.remove(current.id)
        }
    }

    /**
     * 不喜欢当前播放曲目（对齐原版 dislikeMusic：addDislikeInfo([{name, singer}]) + playNext）。
     * 规则用「名称@歌手」——与原版 SPLIT_CHAR.DISLIKE_NAME='@' 及 DislikeRepository.matches 一致；
     * 加入规则后立即切下一首，命中规则由既有的切歌跳过逻辑接管。
     */
    private fun handleDislike() {
        val app = LxApp.app
        val current = app.playerRepository.state.value.current ?: return
        lifecycleScope.launch {
            app.dislikeRepository.add("${current.name}@${current.singer}")
            app.playerRepository.next()
        }
    }

    override fun onResume() {
        super.onResume()
        // 定时退出到点：对齐原版 timeoutExit.exit() 的 exitApp 分支——直接退出应用回到桌面，
        // 而不是仅暂停播放。每次回到前台刷新引用，避免持有已销毁的 Activity。
        LxApp.app.playerRepository.onTimeoutExit = { finishAffinity() }
    }

    private fun requestNeededPermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (permissions.isNotEmpty()) {
            permissionLauncher.launch(permissions.toTypedArray())
        }
    }
}
