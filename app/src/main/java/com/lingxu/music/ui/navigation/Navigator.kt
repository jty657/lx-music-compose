package com.lingxu.music.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/** 页面路由 */
sealed class Screen(val route: String) {
    object Home : Screen("home")

    /** 搜索页（可携带初始关键词，供热搜/历史直接进入） */
    data class Search(val keyword: String = "") : Screen("search")
    object Source : Screen("source")
    object Setting : Screen("setting")
    object Player : Screen("player")
    object Favorite : Screen("favorite")

    /** 榜单详情页（携带源/榜单 id/名称） */
    data class BoardList(
        val source: String,
        val bangId: String,
        val name: String,
    ) : Screen("boardList")

    /** 歌单列表页（平台歌单广场） */
    data class SongList(
        val source: String,
    ) : Screen("songList")

    /** 歌单详情页（歌单内歌曲） */
    data class SongListDetail(
        val source: String,
        val id: String,
        val name: String,
    ) : Screen("songListDetail")

    /** 我的列表（本地歌单管理） */
    object MyLists : Screen("myLists")

    /** 播放队列 */
    object PlayQueue : Screen("playQueue")

    /** 评论页（携带目标歌曲信息） */
    data class Comment(val musicId: String, val musicName: String, val musicSinger: String, val source: String, val songId: String) :
        Screen("comment")
}

val LocalNavigator = staticCompositionLocalOf<Navigator> { error("No navigator found") }

/**
 * 列表滚动状态上报：列表向下滚动时写入正数、回顶部写 0，
 * 供 AppRoot 决定是否隐藏迷你播放条（对应原版 common.autoHidePlayBar）
 */
val LocalMiniBarScroll = staticCompositionLocalOf<androidx.compose.runtime.MutableState<Int>> {
    androidx.compose.runtime.mutableStateOf(0)
}

/** 简单导航器（Navigation3 的 backStack 驱动） */
class Navigator(
    val backStack: MutableList<Screen>,
) {
    /**
     * 最近一次导航是否为「返回」。
     *
     * 仅用于页面转场方向：返回时新页面应从左侧滑入、旧页面向右滑出，
     * 与「前进」方向相反。用普通 var（非 snapshot state）即可——转场开始时读一次，
     * 不需要触发重组。
     */
    var lastWasPop: Boolean = false
        private set

    fun push(screen: Screen) {
        lastWasPop = false
        backStack.add(screen)
    }

    fun pop() {
        if (backStack.size > 1) {
            lastWasPop = true
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun replace(screen: Screen) {
        lastWasPop = false
        if (backStack.isNotEmpty()) {
            backStack[backStack.lastIndex] = screen
        } else {
            backStack.add(screen)
        }
    }

    /** 一次性重置为单个根页面：切换 tab 时用，避免 clear()+add() 触发两次快照变更与多余重组 */
    fun setRoot(screen: Screen) {
        if (backStack.size == 1 && backStack[0] == screen) return
        lastWasPop = false
        backStack.clear()
        backStack.add(screen)
    }
}

@Composable
fun rememberNavigator(): Navigator {
    val backStack = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateListOf<Screen>(Screen.Home)
    }
    return androidx.compose.runtime.remember { Navigator(backStack) }
}

/**
 * 底栏与迷你播放条的**实测高度**。
 *
 * Miuix 的 `NavigationBar` 高度随字体缩放变化（本 App 允许 1.5x），迷你条内容
 * （歌名 + 歌手两行 + 进度线）也会撑高。此前 `AppRoot` 用固定 76dp / 132dp 预留底部空间，
 * 大字号下最后一条列表项会被底栏遮住。改为由底栏/迷你条自己把测得高度写回这两个 Local。
 */
val LocalBottomBarHeight = androidx.compose.runtime.compositionLocalOf { 0.dp }
val LocalMiniBarHeight = androidx.compose.runtime.compositionLocalOf { 0.dp }

/**
 * 是否记住列表滚动位置（原版 list.isSaveScrollLocation，默认 true）。
 * 在 AppRoot 收集一次设置后下发，各列表页据此决定给 rememberSavedLazyListState
 * 传真实 key（记忆）还是 null（不记忆），避免每个页面各自订阅设置流。
 */
val LocalSaveScrollLocation = androidx.compose.runtime.compositionLocalOf { true }
