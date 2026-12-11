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
import com.lingxu.music.core.player.PlaybackService
import com.lingxu.music.ui.AppRoot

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
     * 解析 lxmusic://player/<action>：togglePlay / skipNext / skipPrev。
     * 与原版 src/core/init/deeplink/playerAction.ts 的 togglePlay / skipNext / skipPrev
     * 三个动作一一对应；其余 action（collect/dislike 等）依赖列表上下文，
     * 按默认「小步、低风险」策略暂不开放并记录为待确认项。
     */
    private fun handleScheme(intent: Intent?) {
        val uri = intent?.data ?: return
        if (!"lxmusic".equals(uri.scheme, ignoreCase = true)) return
        val segments = uri.pathSegments
        if (segments.size < 2 || segments[0] != "player") return
        when (segments[1]) {
            "togglePlay" -> LxApp.app.playerRepository.togglePlay()
            "skipNext" -> LxApp.app.playerRepository.next()
            "skipPrev" -> LxApp.app.playerRepository.prev()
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
