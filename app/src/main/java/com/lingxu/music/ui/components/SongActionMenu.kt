package com.lingxu.music.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lingxu.music.LxApp
import com.lingxu.music.core.db.Playlist
import com.lingxu.music.core.model.MusicInfo
import com.lingxu.music.core.model.SourceConst
import com.lingxu.music.ui.navigation.LocalNavigator
import com.lingxu.music.ui.navigation.Screen
import com.lingxu.music.ui.theme.Dimens
import com.lingxu.music.ui.theme.LocalReduceMotion
import com.lingxu.music.ui.theme.MotionFastMs
import com.lingxu.music.ui.theme.isInDarkTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Add
import top.yukonga.miuix.kmp.icon.extended.AddFolder
import top.yukonga.miuix.kmp.icon.extended.Blocklist
import top.yukonga.miuix.kmp.icon.extended.Copy
import top.yukonga.miuix.kmp.icon.extended.Layers
import top.yukonga.miuix.kmp.icon.extended.Link
import top.yukonga.miuix.kmp.icon.extended.Messages
import top.yukonga.miuix.kmp.icon.extended.MoveFile
import top.yukonga.miuix.kmp.icon.extended.Play
import top.yukonga.miuix.kmp.icon.extended.Playlist
import top.yukonga.miuix.kmp.icon.extended.Reset
import top.yukonga.miuix.kmp.icon.extended.Share
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 歌曲更多操作菜单（对应原版列表项长按弹出的 Menu）。
 *
 * ### 为什么要有它
 * 原版任意列表（搜索 / 榜单 / 歌单 / 我的列表）长按歌曲会弹出「播放 / 稍后播放 / 添加到 /
 * 复制歌名 / 歌曲详情 / 不喜欢」。移植版此前每行只有一个「收藏」图标，
 * 用户无法在不播放的情况下「稍后播放」「复制歌名」「查看歌曲详情」，也无法把当前正在听的
 * 歌加入「不喜欢」——只能在设置页手打规则，体验与原版差距最明显。
 *
 * ### 为什么用 GlassDialog 而不是 Miuix DropdownMenu
 * 原版是弹在长按位置附近的浮层。Miuix 的 `WindowDropdownMenu` 用 value class（Dp）做参数，
 * 在 Kotlin 侧调用依赖精确的参数名，且本项目从未使用过；手写 Popup + 位置计算又要处理
 * 边界翻转、点外部关闭、返回键等一堆细节，属于「为样式引入新风险」。
 * 这里复用全站既有的 [GlassDialog]（同样的 scrim、圆角、进出场动画、深色适配与
 * 减弱动效降级），零新增依赖、零新 API 猜测，视觉与其他弹窗完全同语言。
 *
 * ### 与核心逻辑的边界
 * - 只调用既有仓库方法（player.playQueue / playNext / addToQueue、myLists.addMusics、
 *   dislike.add、share.share），不新增状态结构、不动路由；
 * - 「添加到我的列表」在弹窗内切二级面板，选完即关闭并回调提示，不影响页面层级。
 *
 * @param music 目标歌曲
 * @param onPlay 点「播放」时回调（各页面自己知道当前的上下文队列，交给页面播放才不会丢队列）
 * @param onDismiss 关闭菜单
 * @param onChangePosition 点「调整位置」时回调（仅本地歌单页传入，对齐原版 changePosition）。
 *   为 null 时不显示该菜单行，故搜索/榜单/歌单/播放队列等调用点零变化。
 * @param onMove 点「移动到其它列表」时回调（仅本地歌单页传入，对齐原版 MusicList/ListMenu 的 move_to）。
 *   为 null 时不显示该菜单行；页面复用既有「移动到」对话框，只选中当前这首，不进入多选模式。
 */
@Composable
fun SongActionMenu(
    music: MusicInfo,
    onPlay: () -> Unit,
    onDismiss: () -> Unit,
    onChangePosition: (() -> Unit)? = null,
    onMove: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val app = LxApp.app
    val navigator = LocalNavigator.current
    // 二级面板：pickingList = 「添加到我的列表」歌单选择；pickingSource = 「更换音源」候选列表
    var pickingList by remember { mutableStateOf(false) }
    var pickingSource by remember { mutableStateOf(false) }
    var sourceCandidates by remember { mutableStateOf<List<MusicInfo>>(emptyList()) }
    var sourceSearching by remember { mutableStateOf(false) }
    var lists by remember { mutableStateOf<List<Playlist>>(emptyList()) }
    // 对齐原版 MusicAddModal/CreateUserList：在「添加到歌单」二级面板内直接新建歌单，
    // 成功后立即把当前歌曲写进去，省去退出到「我的列表」再手动新建的两步操作。
    var showCreateList by remember { mutableStateOf(false) }
    var newListName by remember { mutableStateOf("") }
    // 对齐原版 CreateUserList.tsx：新建歌单同名时先二次确认（list_duplicate_tip），
    // 与「我的列表」页新建入口同一语义。null = 无待确认项。
    var pendingCreateName by remember { mutableStateOf<String?>(null) }
    // 对齐上游 handleDislikeMusic（src/screens/Home/Views/Mylist/MusicList/listAction.ts:131-145、
    // src/components/OnlineList/listAction.ts:49-63）：加入「不喜欢的歌曲」会写入自动跳过规则，
    // 且正在播放该曲时立即切歌，属于破坏性操作，写入前必须先二次确认。null/false = 无待确认项。
    var pendingDislike by remember { mutableStateOf(false) }
    // 两阶段关闭：直接同时弹「菜单」与「提示」两个 Dialog 会让遮罩叠两层、
    // 关一个开一个时闪烁。这里先关菜单，等 GlassDialog 的退出动画走完（约 120ms）
    // 再弹提示；提示关闭即回调 onDismiss。用 150ms 略长于退出动画，保证不重叠。
    var tip by remember { mutableStateOf<String?>(null) }
    var menuVisible by remember { mutableStateOf(true) }
    // 新建歌单并写入当前歌曲的实际落盘逻辑；直接创建与「同名继续创建」两条路径共用，
    // 保证确认前后行为完全一致，不重复协程代码。仅复用既有 repository，零新增依赖。
    fun doCreateAndAdd(name: String) {
        showCreateList = false
        scope.launch {
            val ok = runCatching {
                val list = app.myListsRepository.create(name)
                val location = app.settings.addMusicLocation.first()
                app.myListsRepository.addMusics(list.id, listOf(music), location)
            }.isSuccess
            kotlinx.coroutines.delay(150)
            tip = if (ok) "已新建「$name」并添加歌曲" else "创建失败，请稍后重试"
        }
    }
    val isLocal = music.source == SourceConst.LOCAL
    val disliked = remember(music.id) { runCatching { app.dislikeRepository.isDisliked(music) }.getOrDefault(false) }
    // 是否已缓存播放链接：决定「清除链接缓存」是否可用。
    // 订阅队列并在每次变化时重算（链接解析完成后菜单会立刻变为可用），
    // 但只保留布尔值，不会因播放进度变化反复重组。
    // 对齐原版 hasMusicUrlByMusic：除队列里已解析的 filePath，还须查真实 urlCache——
    // 否则「队列里没这首歌但 urlCache 有命中」时按钮被错误置灰，清不了旧链。
    val hasCachedUrl by remember(music.id, music.source) {
        app.playerRepository.state.map { st ->
            st.queue.any { it.id == music.id && !it.meta.filePath.isNullOrBlank() } ||
                com.lingxu.music.core.repository.MetaCache.hasUrl(music.source, music.id)
        }.distinctUntilChanged()
    }.collectAsState(initial = false)
    // 缓存的封面在磁盘 OkHttp 缓存里，与「链接缓存」是两件事；
    // 原版的「清除缓存」也只清链接，这里保持一致。

    // 只在需要展示歌单选择时才读一次磁盘：避免每次打开菜单都做 IO
    LaunchedEffect(pickingList) {
        if (pickingList) lists = runCatching { app.myListsRepository.load() }.getOrDefault(emptyList())
    }

    /** 先关菜单（播退出动画），稍后再弹提示，避免两层遮罩叠加闪烁 */
    fun showTip(text: String) {
        menuVisible = false
        scope.launch {
            kotlinx.coroutines.delay(150)
            tip = text
        }
    }

    /**
     * 统一的「执行 → 提示」收尾；成功/失败都给反馈，不再静默。
     * [failPrefix] 供个别操作对齐上游官方失败文案（如「清理失败：{msg}」），默认不变。
     */
    fun finishAsync(tipText: String, failPrefix: String = "操作失败", block: suspend () -> Unit) {
        scope.launch {
            val result = runCatching { block() }
            showTip(result.exceptionOrNull()?.let { "$failPrefix：${it.message}" } ?: tipText)
        }
    }

    if (menuVisible) GlassDialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .padding(horizontal = 4.dp)
        ) {
            Text("歌曲操作", fontSize = MiuixTheme.textStyles.title1.fontSize)
            Spacer(Modifier.size(4.dp))
            // 无歌手时去掉尾随「 - 」，避免副标题出现「歌名 - 」的悬空分隔符
            Text(
                if (music.singer.isBlank()) music.name else "${music.name} - ${music.singer}",
                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // 音质与来源一行：原版列表项的音质角标在长按菜单里补上，
            // 让用户在做「复制 / 分享 / 看详情」决策前先知道这条结果是什么档次
            val qualities = remember(music.id) {
                music.qualitys.mapNotNull { it.type }.distinct()
            }
            if (qualities.isNotEmpty() || isLocal) {
                Text(
                    if (isLocal) "本地文件" else "可用音质：" + qualities.joinToString(" / "),
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.size(8.dp))

            if (!pickingList && !pickingSource) {
                MenuRow(MiuixIcons.Play, "播放") {
                    onPlay()
                    onDismiss()
                }
                // 逐字对齐上游 zh-cn.json:199 play_later「稍后播放」（zh-tw「稍後播放」/ en「Play Later」）：
                // 上游 onPlayLater（OnlineList/ListMenu.tsx:87、Mylist/ListMenu.tsx:112）把歌曲插到当前
                // 播放之后，与本项目 playNext「插到下一首、不打断当前」行为一致，仅此前中文用词不同。
                MenuRow(MiuixIcons.Playlist, "稍后播放") {
                    app.playerRepository.playNext(music)
                    showTip("已添加到稍后播放")
                }
                // 图标与「稍后播放」区分：加入队列是「添加」语义，用 Add；
                // 稍后播放仍是 Playlist（队列位置语义），避免两个相邻操作同图标难以分辨。
                MenuRow(MiuixIcons.Add, "加入播放队列") {
                    app.playerRepository.addToQueue(music)
                    showTip("已加入播放队列")
                }
                MenuDivider()
                MenuRow(MiuixIcons.Copy, "复制歌名") {
                    val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                        as? android.content.ClipboardManager
                    cm?.setPrimaryClip(
                        android.content.ClipData.newPlainText(
                            "歌曲信息",
                            "${music.name} - ${music.singer}",
                        ),
                    )
                    showTip("已复制歌名")
                }
                // 逐字对齐上游 zh-cn.json:162 music_source_detail「歌曲详情页」（zh-tw「歌曲詳情頁」/ en「Song Detail」）：
                // 上游 OnlineList/Mylist 两个 ListMenu 的 musicSourceDetail 项即用该三语官方术语打开平台歌曲详情页，
                // 本项目 getMusicDetailPageUrl 行为一致，仅此前中文 label/toast 少了「页」字。纯文案，图标/回调/行为不变。
                MenuRow(MiuixIcons.Link, "歌曲详情页") {
                    finishAsync("已打开歌曲详情页") {
                        // 优先用内置 SDK 的平台详情页地址（与原版 getMusicDetailPageUrl 一致）；
                        // 拿不到时退回本地的链接拼装，保证离线/用户音源场景也有入口
                        val url = app.musicRepository.getMusicDetailPageUrl(music)
                            ?: app.shareRepository.songPageUrl(music).takeIf { it.isNotBlank() }
                            ?: throw IllegalStateException("该音源没有歌曲详情页")
                        context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(url),
                            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                }
                // 手动换源（对齐原版 MusicToggleModal「音乐来源详情」）：自动 fallback 只在取链
                // 失败时静默替用户选源，用户无法主动比较。这里搜索其它内置源的同名歌曲并列出，
                // 由用户挑一个立即替换当前播放项。本地歌曲没有平台源，不显示该入口。
                if (!isLocal) {
                    MenuRow(
                        MiuixIcons.Reset,
                        "更换音源",
                        summary = SourceConst.displayName(music.source),
                    ) {
                        pickingSource = true
                        sourceCandidates = emptyList()
                        scope.launch {
                            sourceSearching = true
                            sourceCandidates = runCatching {
                                app.musicRepository.findOtherSourceCandidates(music)
                            }.getOrDefault(emptyList())
                            sourceSearching = false
                        }
                    }
                }
                // 查看评论（对齐原版 PlayDetail 的评论入口）：
                // 原版在播放页「更多」按钮里提供评论入口，移植版在此前完全缺失该功能。
                // 本地歌曲和聚合源没有评论接口，入口仍显示（点击后评论页会显示「暂无评论」），
                // 避免用户不知道是"没有这个功能"还是"这首歌没评论"。
                if (!isLocal) {
                    MenuRow(MiuixIcons.Messages, "查看评论") {
                        onDismiss()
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
                MenuRow(MiuixIcons.AddFolder, "添加到我的列表") {
                    pickingList = true
                }
                // 单曲移动到其它列表（对齐原版 MusicList/ListMenu 的 move_to）：
                // 与上方「添加到我的列表」的区别是「移动」会先从当前列表移除再写入目标列表。
                // 只有「我的列表」页传入回调；其它页面为 null，此行不显示，零视觉变化。
                // 与「调整位置」一致：先关菜单（播退出动画），稍后让页面复用既有移动对话框，
                // 避免两层遮罩叠加闪烁。页面侧只选中当前这首，不会进入多选模式。
                if (onMove != null) {
                    MenuRow(MiuixIcons.Layers, "移动到其它列表") {
                        menuVisible = false
                        scope.launch {
                            kotlinx.coroutines.delay(150)
                            onMove()
                        }
                    }
                }
                // 调整歌曲在列表中的位置（对齐原版 MusicList/ListMenu 的 changePosition）。
                // 只有「我的列表」页传入回调；其它页面为 null，此行不显示，零视觉变化。
                if (onChangePosition != null) {
                    // 图标与「移动到其它列表」区分：调整位置是「在列表内挪动」语义，用 MoveFile；
                    // 移动到其它列表仍是 Layers（跨列表语义），避免两个相邻操作同图标难以分辨。
                    MenuRow(MiuixIcons.MoveFile, "调整位置") {
                        // 先关菜单（播退出动画），稍后让页面弹出位置输入框，避免两层遮罩叠加闪烁
                        menuVisible = false
                        scope.launch {
                            kotlinx.coroutines.delay(150)
                            onChangePosition()
                        }
                    }
                }
                // 本地歌曲的「分享」没有平台链接，仍可用（只分享歌名-歌手），与原版一致
                MenuRow(MiuixIcons.Share, "分享") {
                    finishAsync("已打开分享") {
                        val type = app.settings.shareType.first()
                        val nameFormat = app.settings.shareNameFormat.first()
                        app.shareRepository.share(music, type, nameFormat)
                    }
                }
                MenuDivider()
                if (!isLocal) {
                    MenuRow(
                        MiuixIcons.Reset,
                        "清除链接缓存",
                        summary = if (hasCachedUrl) null else "无缓存",
                        enabled = hasCachedUrl,
                    ) {
                        // 对齐上游 listAction.ts:125 的 list_remove_cache_fail_tip「清理失败：{msg}」
                        finishAsync(
                            "已清除播放链接缓存，下次播放将重新取链",
                            failPrefix = "清理失败",
                        ) {
                            if (!app.playerRepository.clearMusicUrl(music.id, music.source)) {
                                throw IllegalStateException("没有可清除的链接缓存")
                            }
                        }
                    }
                }
                if (!isLocal) {
                    MenuRow(
                        MiuixIcons.Blocklist,
                        if (disliked) "已在不喜欢列表" else "不喜欢这首歌",
                        enabled = !disliked,
                    ) {
                        // 对齐上游 handleDislikeMusic：先弹二次确认，取消不改动规则与播放状态。
                        // 与「同名确认」一致先关菜单，等退出动画走完再弹确认框，避免两层遮罩叠加。
                        menuVisible = false
                        scope.launch {
                            kotlinx.coroutines.delay(150)
                            pendingDislike = true
                        }
                    }
                }
                Spacer(Modifier.size(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = onDismiss) { Text("关闭") }
                }
            } else if (pickingSource) {
                // ---- 二级面板：手动换源候选列表（对齐原版 MusicToggleModal） ----
                Text("更换音源", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(4.dp))
                Text(
                    "${music.name} - ${music.singer}",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(8.dp))
                when {
                    sourceSearching -> Text(
                        "正在搜索其它音源…",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    sourceCandidates.isEmpty() -> Text(
                        "没有找到其它音源的同名歌曲",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    else -> {
                        // 候选列表加载完成后淡入：只动 alpha，不触发布局；减弱动效静帧降级。
                        val reduceMotion = LocalReduceMotion.current
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(if (reduceMotion) 0 else MotionFastMs)),
                        ) {
                            Column(
                                Modifier
                                    .heightIn(max = 420.dp)
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                sourceCandidates.forEach { candidate ->
                                    MenuRow(
                                        MiuixIcons.Play,
                                        "${SourceConst.displayName(candidate.source)} · ${candidate.name}",
                                        summary = candidate.interval,
                                    ) {
                                        // 对齐原版 handleToggleSource：替换队列里的同一首歌；若这首歌
                                        // 并不在队列里（如在搜索结果里长按），退化为直接播放候选单曲，
                                        // 不打断用户当前正在听的队列。
                                        val st = app.playerRepository.state.value
                                        val idx = st.queue.indexOfFirst {
                                            it.id == music.id && it.source == music.source
                                        }
                                        val newQueue = if (idx >= 0) {
                                            st.queue.toMutableList().also { it[idx] = candidate }
                                        } else listOf(candidate)
                                        finishAsync("已切换到${SourceConst.displayName(candidate.source)}") {
                                            if (idx >= 0) {
                                                app.playerRepository.playQueue(newQueue, idx)
                                            } else {
                                                app.playerRepository.playSingle(candidate)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.size(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { pickingSource = false }) { Text("返回") }
                }
            } else {
                // ---- 二级面板：选择要添加到的本地歌单 ----
                if (lists.isEmpty()) {
                    Text(
                        "还没有本地歌单，可在下方直接新建",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
                lists.forEach { list ->
                    // 对齐上游 components/MusicAddModal/ListItem.tsx:16-24 与
                    // src/lang/zh-cn.json list_add_tip_exists「列表已经存在这首歌啦，不要再点我啦~😡」：
                    // 已包含当前歌曲的目标列表按 opacity 0.4 置灰，点击只提示而不重复落盘，
                    // 避免「已添加到「X」」的空反馈。判重口径与 MyListsRepository.addMusics
                    // 的 id 去重一致，不改仓库/播放/路由/状态管理。
                    val exists = music.id in list.musics
                    MenuRow(
                        MiuixIcons.Playlist,
                        list.name,
                        summary = if (exists) "已包含" else "${list.musics.size} 首",
                        dimmed = exists,
                    ) {
                        if (exists) {
                            showTip("列表已经存在这首歌")
                        } else {
                            finishAsync("已添加到「${list.name}」") {
                                val location = app.settings.addMusicLocation.first()
                                app.myListsRepository.addMusics(list.id, listOf(music), location)
                            }
                        }
                    }
                }
                // 对齐原版 MusicAddModal/List 的虚线「新建」入口：不用退出到「我的列表」页。
                // 先收起菜单（让退出动画走完），再弹输入框，避免两层遮罩叠加闪烁。
                MenuRow(MiuixIcons.AddFolder, "新建歌单并添加") {
                    menuVisible = false
                    scope.launch {
                        kotlinx.coroutines.delay(150)
                        newListName = ""
                        showCreateList = true
                    }
                }
                Spacer(Modifier.size(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { pickingList = false }) { Text("返回") }
                }
            }
        }
    }

    // 操作完成的轻提示：复用统一弹窗，不引入 Snackbar/Toast 两套提示体系
    tip?.let { msg ->
        GlassDialog(onDismissRequest = { tip = null; onDismiss() }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text(msg, fontSize = MiuixTheme.textStyles.body1.fontSize)
                Spacer(Modifier.size(12.dp))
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
                Spacer(Modifier.size(12.dp))
                OutlinedTextField(
                    value = newListName,
                    onValueChange = { newListName = it },
                    placeholder = { Text("歌单名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.size(16.dp))
                Text(
                    "创建后会立即把「${music.name}」加入新歌单",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { showCreateList = false; onDismiss() }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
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
                Spacer(Modifier.size(12.dp))
                Text("已存在同名列表「${name}」，是否继续创建并添加？", fontSize = MiuixTheme.textStyles.body1.fontSize)
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { pendingCreateName = null; onDismiss() }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        pendingCreateName = null
                        doCreateAndAdd(name)
                    }) { Text("继续创建") }
                }
            }
        }
    }

    // 「不喜欢这首歌」二次确认弹窗（对齐上游 handleDislikeMusic 的 confirmDialog）：
    // 正文逐字对齐 zh-cn.json lists_dislike_music_singer_tip「你真的不喜欢「{singer}」的「{name}」吗？」
    // / lists_dislike_music_tip「你真的不喜欢「{name}」吗？」（zh-tw / en-us 三语一致），
    // 确认按钮对齐 confirm_button_text「是的」，取消沿用全站统一「取消」
    //（上游 cancel_button_text_2「不不不，点错了」为调侃口吻，与移植版全站措辞风格不符）。
    // 复用 GlassDialog：淡入/缩放进出、MotionFastMs、LocalReduceMotion 静帧降级、深浅主题与
    // 48dp 按钮热区全部沿用；确认后才执行原 dislikeRepository.add + 正在播放时 next()，零行为变化。
    if (pendingDislike) {
        GlassDialog(onDismissRequest = { pendingDislike = false; onDismiss() }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("不喜欢这首歌", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                Text(
                    if (music.singer.isBlank()) "你真的不喜欢「${music.name}」吗？"
                    else "你真的不喜欢「${music.singer}」的「${music.name}」吗？",
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                )
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = { pendingDislike = false; onDismiss() }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        pendingDislike = false
                        val rule = if (music.singer.isBlank()) music.name else "${music.name}@${music.singer}"
                        finishAsync("已加入不喜欢列表，之后会自动跳过") {
                            app.dislikeRepository.add(rule)
                            // 正在播的就是这首时立即跳到下一首（对齐原版 handleDislikeMusic → playNext）
                            if (app.playerRepository.state.value.current?.id == music.id) {
                                app.playerRepository.next()
                            }
                        }
                    }) { Text("是的") }
                }
            }
        }
    }
}

/**
 * 菜单内分组细分隔：只画一条 0.5dp 的弱色线（深浅两套极性），
 * 让「播放/入队」与「复制/详情/分享/管理」在视觉上分成两组，
 * 长菜单不再是一整片等权重的文字列表。
 */
@Composable
private fun MenuDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .height(Dimens.Hairline)
            .background(
                if (isInDarkTheme()) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.08f)
                else androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.06f),
            ),
    )
}

/**
 * 菜单行：左图标 + 文案（+ 可选副标题）。
 *
 * 用 [dialogOptionClickable] 与其他弹窗选项共享手感（按压缩放、无方角涟漪、Role.Button、
 * 减弱动效静帧），热区整行 48dp 以上，符合无障碍最小点击区。
 *
 * 禁用态（如「清除链接缓存」无缓存、「不喜欢这首歌」已不喜欢）此前走 `else Modifier`，
 * 整行既无 clickable 也无任何语义，TalkBack 只把它当普通文本，既不播报「按钮」也无法
 * 得知「当前不可用」——与 [FilterChip] 禁用态保留 Role.Tab + selected 的全站语言不一致。
 * 本轮给禁用分支补 `Role.Button` + `disabled` 语义：读屏能识别这是按钮并播报「已禁用」，
 * 视觉（置灰由 contentColor 承担）、点击行为（禁用态本就不响应）、热区一律不变；纯语义。
 */
@Composable
private fun MenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    summary: String? = null,
    enabled: Boolean = true,
    // 可点击的弱化态：对齐上游 MusicAddModal/ListItem 的 opacity: isExists ? 0.4 : 1，
    // 与 enabled=false（不可点击、Disabled 语义）区分；默认 false 对既有调用零影响。
    dimmed: Boolean = false,
    onClick: () -> Unit,
) {
    // 可用/禁用/弱化态颜色平滑过渡：清除链接缓存后按钮从可用变灰时不再硬切。
    // 同时统一 summary 也走 contentColor——此前 summary 恒用 onSurfaceVariantSummary（不置灰），
    // 禁用态下正文已淡、副标题却仍亮，视觉层级倒挂。
    val reduceMotion = LocalReduceMotion.current
    val contentColor by animateColorAsState(
        targetValue = when {
            !enabled -> MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.5f)
            dimmed -> MiuixTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            else -> MiuixTheme.colorScheme.onSurface
        },
        animationSpec = tween(if (reduceMotion) 0 else MotionFastMs),
        label = "menuRowContent",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            // 禁用态补按钮语义：与启用态（dialogOptionClickable 已带 Role.Button）一致，
            // TalkBack 能播报「按钮，已禁用」而非把它当普通文本。只加语义，不改视觉/点击/热区。
            .then(
                if (enabled) {
                    Modifier.dialogOptionClickable(onClick)
                } else {
                    Modifier.semantics {
                        role = Role.Button
                        // 用底层 key 设置，避免 `disabled` 扩展属性名与本仓/依赖同名函数歧义
                        set(SemanticsProperties.Disabled, Unit)
                    }
                },
            )
            .padding(vertical = 12.dp, horizontal = 4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(22.dp))
        Text(
            text,
            fontSize = MiuixTheme.textStyles.body1.fontSize,
            color = contentColor,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (summary != null) {
            Text(
                summary,
                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                color = contentColor,
            )
        }
    }
}
