package com.lingxu.music.ui.screens.comment

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lingxu.music.LxApp
import com.lingxu.music.core.model.Comment
import com.lingxu.music.core.model.MusicInfo
import com.lingxu.music.core.model.MusicMeta
import com.lingxu.music.core.model.SourceConst
import com.lingxu.music.ui.components.BackIconButton
import com.lingxu.music.ui.components.CommentPicture
import com.lingxu.music.ui.components.ContentWidthLimit
import com.lingxu.music.ui.components.EmptyHint
import com.lingxu.music.ui.components.FilterChip
import com.lingxu.music.ui.components.GlassSurface
import com.lingxu.music.ui.components.GlassTopBar
import com.lingxu.music.ui.components.ListEndHint
import com.lingxu.music.ui.components.LoadMoreButton
import com.lingxu.music.ui.components.LoadingHint
import com.lingxu.music.ui.components.PullRefresh
import com.lingxu.music.ui.components.RetryHint
import com.lingxu.music.ui.components.ReportScrollForMiniBar
import com.lingxu.music.ui.components.TextActionButton
import com.lingxu.music.ui.components.TrackCover
import com.lingxu.music.ui.navigation.LocalNavigator
import com.lingxu.music.ui.theme.Dimens
import com.lingxu.music.ui.theme.LocalReduceMotion
import com.lingxu.music.ui.theme.Motion
import com.lingxu.music.ui.theme.MotionBaseMs
import com.lingxu.music.ui.theme.MotionIconFadeMs
import com.lingxu.music.ui.theme.animateListItem
import com.lingxu.music.ui.theme.isInDarkTheme
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Messages
import top.yukonga.miuix.kmp.icon.extended.Refresh
import top.yukonga.miuix.kmp.icon.extended.Favorites
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 评论页（对齐原版 screens/Comment/index.tsx）。
 *
 * 原版用 PagerView 左右滑动切换「热门评论 / 最新评论」两个 Tab；
 * 移植版用顶部 FilterChip Tab + LazyColumn 实现，交互语言与搜索页一致。
 *
 * 评论数据通过 musicSdk[source].comment.getHotComment / getComment 拉取，
 * 不是所有源都实现了 comment 模块：未实现时返回空结果，界面显示「暂无评论」。
 *
 * @param music 目标歌曲（由 SongActionMenu / PlayerScreen 传入）
 */

/** 原版 CommentText 的长评论折叠阈值：视觉长度超过 160 截断，达到 192 即停止计数。 */
private const val CommentTextLimit = 160
private const val CommentSubTextLimit = 192

/**
 * 深层回复最大渲染层级：第一层楼中楼 + 两层嵌套。
 * 上游 CommentFloor 无深度上限，但极少数音源会返回异常深的 reply 链；保留与移植版
 * 「默认 3 条 + 可展开」同款的性能折中，避免病态数据把 LazyColumn 撑爆。
 */
private const val MAX_REPLY_LEVELS = 3

/**
 * 复刻原版 `screens/Comment/components/CommentText.tsx` 的「视觉长度」计数，返回应截断到的
 * 字符下标（0 表示无需折叠）。原版把换行按 24 倍权重计入，避免一段长评论在窄屏上撑满整屏；
 * 这里逐字等价移植，只决定「展示多少」，不改评论数据、不碰 ViewModel 与播放内核。
 */
private fun commentFoldIndex(text: String): Int {
    var count = 0
    var bCount = 0
    var subLength = 0
    for (i in text.indices) {
        val ch = text[i]
        if (ch == '\n') {
            count += bCount * 24 + 20
            bCount++
        } else {
            count++
            // 对应原版 `if (char.trim() != '') bCount &&= 0`：连续非空字符时重置换行权重
            if (!ch.isWhitespace()) bCount = 0
        }
        if (subLength == 0 && count > CommentTextLimit) subLength = i
        if (count >= CommentSubTextLimit) return subLength
    }
    return 0
}

@Composable
fun CommentScreen(
    music: MusicInfo,
    viewModel: CommentViewModel = viewModel(),
) {
    val navigator = com.lingxu.music.ui.navigation.LocalNavigator.current
    val scrollState = rememberLazyListState()
    // 评论 Tab 切换淡入需要读取系统「减弱动效」开关（同全站范式）。
    val reduceMotion = LocalReduceMotion.current

    // 首次进入时加载评论
    LaunchedEffect(music.id) { viewModel.load(music) }

    // 滚动上报：向下滚动隐藏迷你播放条
    ReportScrollForMiniBar(scrollState)

    ContentWidthLimit(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            // 顶栏：返回键 + 歌名
            GlassTopBar {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BackIconButton(onClick = { navigator.pop() })
                    Column(Modifier.padding(start = 4.dp)) {
                        // 逐字对齐上游官方 i18n：src/lang/zh-cn.json comment_title
                        // 「「{name}」的评论」（zh-tw「「{name}」的評論」/ en-us「Comments for "{name}"」三语一致），
                        // 由 screens/Comment/components/Header.tsx:35 的标题 Text 真实引用（传入 musicInfo.name）。
                        // 副标题相应收为歌手名，避免歌名在主/副标题重复，同时保留移植版原有的歌手信息展示。
                        // 仅两行 Text 的字面量变化，字号/颜色/省略/间距/布局/动效/heading() 读屏语义全不变。
                        Text(
                            "「${music.name}」的评论",
                            fontSize = MiuixTheme.textStyles.title1.fontSize,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            // 顶栏主标题补 heading() 读屏语义（同第162轮 TopBarTitle / 第164轮音源页分区标题）：
                            // 评论页顶栏为手写 Text、未走共享 TopBarTitle，读屏无法标题导航定位本页主标题。
                            // 纯语义标注；下方歌手副标题仍按普通文本朗读，字号/省略/布局/动效一律不变。
                            modifier = Modifier.semantics { heading() },
                        )
                        Text(
                            music.singer,
                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Tab 切换：热门 / 最新（对齐原版 `热门(${total.hot})` / `最新(${total.new})`，总数为 0 时不显示）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.PageH, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    label = if (viewModel.hotTotal > 0) "热门 (${viewModel.hotTotal})" else "热门",
                    selected = viewModel.currentTab == CommentTab.HOT,
                    onClick = { viewModel.switchTab(CommentTab.HOT) },
                )
                FilterChip(
                    label = if (viewModel.newTotal > 0) "最新 (${viewModel.newTotal})" else "最新",
                    selected = viewModel.currentTab == CommentTab.NEW,
                    onClick = { viewModel.switchTab(CommentTab.NEW) },
                )
                Spacer(Modifier.weight(1f))
                // 刷新键：对齐原版 Comment 页右上角 available_updates 按钮；
                // 48dp 热区 / 按压缩放 / 读屏语义与全站图标键一致。
                CommentRefreshButton(onClick = { viewModel.refresh() })
            }

            // 热门/最新 Tab 切换的内容淡入（对齐上游 PagerView 左右切页的转场观感）：
            // 上游 Comment/index.tsx 用 PagerView 切 Tab 时有明显左右位移/淡变，移植版此前
            // 用 FilterChip 切换时内容瞬间硬切、无过渡。这里以 currentTab 为 key：
            // 每次切 Tab 先把 appeared 置 false（减弱动效时直接 true 静帧），下一帧置 true
            // 触发 alpha 0→1 淡入。只动 alpha 合成层、不触发布局，不改任何评论数据、
            // 分页状态、scrollState 或 ViewModel；同一 Tab 内刷新/加载不重放（key 不变）。
            val comments = viewModel.currentComments
            var tabAppeared by remember(viewModel.currentTab) { mutableStateOf(reduceMotion) }
            LaunchedEffect(viewModel.currentTab) { tabAppeared = true }
            val tabAlpha by animateFloatAsState(
                targetValue = if (tabAppeared) 1f else 0f,
                animationSpec = tween(if (reduceMotion) 0 else MotionBaseMs),
                label = "commentTabFade",
            )
            // 委托属性的 errorMessage 无法智能转换，用局部变量承接后再判空
            val err = viewModel.errorMessage
            // 内容区（alpha 淡入只作用于整个内容子树，不触发布局）
            Box(Modifier.fillMaxSize().graphicsLayer(alpha = tabAlpha)) {
                when {
                    viewModel.loading && comments.isEmpty() -> {
                        LoadingHint(text = "正在加载评论…")
                    }
                    err != null && comments.isEmpty() -> {
                        RetryHint(
                            text = err,
                            onClick = { viewModel.load(music) },
                        )
                    }
                    comments.isEmpty() && viewModel.hasLoaded -> {
                        EmptyHint(
                            icon = MiuixIcons.Messages,
                            // 逐字对齐上游 zh-cn.json:21 `comment_not support`=「该歌曲不支持获取评论」
                            //（zh-tw「該歌曲不支援獲取評論」/ en「Unable to get comments for this song.」三语一致）。
                            // 上游 Comment/index.tsx:168 对 source=='local' 的歌曲即渲染该文案，
                            // 本项目此前写作「本地歌曲暂不支持评论」，语义相近但非官方术语；纯文案对齐，
                            // 图标/EmptyHint 组件/空态动效/读播语义/判断条件（source==LOCAL）均不变。
                            text = if (music.source == SourceConst.LOCAL)
                                "该歌曲不支持获取评论"
                            else "暂无评论",
                        )
                    }
                    else -> {
                        // 下拉刷新（对齐上游 Comment/components/List.tsx 的 RefreshControl：
                        // refreshing = status=='refreshing'、onRefresh 重新拉取第一页）。
                        // 复用公共 PullRefresh（material3 PullToRefreshBox，零新增依赖，指示器接
                        // 全站 Miuix 主题）；onRefresh 走已就绪的 viewModel.refresh()——跳过「同曲
                        // 已加载」守卫，重置分页并并发重拉两个 Tab 的第一页，等价于右上角刷新键。
                        // 只包住有内容的 LazyColumn 分支：加载中/错误/空态各有专门提示，不在其上
                        // 叠加下拉手势；fillMaxSize 让列表占满外层 Box，滚动与下拉手势由容器协调。
                        PullRefresh(
                            isRefreshing = viewModel.loading,
                            onRefresh = { viewModel.refresh() },
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            LazyColumn(
                                state = scrollState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                    horizontal = Dimens.PageH,
                                    vertical = 4.dp,
                                ),
                            ) {
                                items(
                                    items = comments,
                                    key = { it.id },
                                ) { comment ->
                                    CommentItem(
                                        comment = comment,
                                        modifier = animateListItem(),
                                    )
                                }
                                if (viewModel.hasMore) {
                                    item {
                                        LoadMoreButton(
                                            loading = viewModel.loading,
                                            onClick = { viewModel.loadMore() },
                                        )
                                    }
                                }
                                // 列表到底收尾提示（对齐上游 Comment/components/List.tsx:73 的
                                // status=='end' → list_end「到底啦~」）：移植版此前 hasMore=false 时
                                // 列表尾部只有 8dp 空白，用户无法区分「没有更多」与「加载卡住」。
                                // 复用全站公共 ListEndHint（与歌单详情/榜单详情同一收尾语言），
                                // 仅在非加载、无错误、已有评论且无更多页时显示，避免与 LoadMoreButton/
                                // RetryHint 叠加；纯静态文案不启动动画，不改分页逻辑与状态管理。
                                if (!viewModel.hasMore && !viewModel.loading && err == null && comments.isNotEmpty()) {
                                    item { ListEndHint() }
                                }
                                if (err != null && comments.isNotEmpty()) {
                                    item {
                                        RetryHint(
                                            text = err,
                                            onClick = { viewModel.loadMore() },
                                        )
                                    }
                                }
                                // 底部留白：避免最后一条评论被迷你播放条遮挡
                                item { Spacer(Modifier.size(8.dp)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 单条评论卡片：头像 + 用户名 + 时间 + 正文 + 点赞数 + 楼中楼回复。
 *
 * 视觉层级与全站列表项一致：GlassSurface 卡片承载，圆角 [Dimens.CardCorner]，
 * 按压缩放反馈与全站可点元素同一手感。
 */
@Composable
private fun CommentItem(
    comment: Comment,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current
    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.ItemGap),
    ) {
        Column(Modifier.padding(12.dp)) {
            // 头像 + 用户名 + 时间
            Row(verticalAlignment = Alignment.CenterVertically) {
                CommentAvatar(comment.avatar, comment.userName)
                Spacer(Modifier.size(10.dp))
                Column(Modifier.weight(1f)) {
                    // 上游 CommentFloor.tsx:73 的用户名带 selectable（可长按复制）。
                    // 只包住用户名一个 Text，元信息行与卡片点击/滚动均不受影响；
                    // SelectionContainer 不改字号/颜色/布局，长用户名仍单行省略。
                    SelectionContainer {
                        Text(
                            comment.userName.ifBlank { "匿名用户" },
                            fontSize = MiuixTheme.textStyles.body2.fontSize,
                            color = MiuixTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!comment.timeStr.isNullOrBlank() || !comment.location.isNullOrBlank()) {
                        Text(
                            buildString {
                                comment.timeStr?.let { append(it) }
                                if (!comment.timeStr.isNullOrBlank() && !comment.location.isNullOrBlank()) {
                                    append(" · ")
                                }
                                // 对齐原版 zh-cn.json:133 `location`: "来自{location}"：属地前补
                                // 「来自」前缀，用户能明确这是 IP 属地而非其它元信息。此前只显示
                                // 裸属地值（如「上海」），与原版「来自上海」语义不一致。仅补文案，
                                // 不改数据解析（BuiltinSdkBridge.parseCommentItem 的 location 字段）、
                                // 不改布局/字号/颜色/动效，属地为空时零变化。
                                comment.location?.let { append("来自").append(it) }
                            },
                            fontSize = MiuixTheme.textStyles.footnote2.fontSize,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                // 点赞数
                if (comment.likedCount > 0) {
                    // 图标 contentDescription=null（装饰性），但整行补语义：此前读屏只会把
                    // formatCount 的结果当孤立数字念出（如「1.2k」），用户不知是点赞数。
                    // 用 semantics(contentDescription) 覆盖整行的读屏文本，图标与数字仍视觉照旧。
                    // 对齐全站可点/可读元素的读屏语义习惯；纯 a11y，不改布局/数据/交互/动效。
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            contentDescription = "点赞 ${formatCount(comment.likedCount)}"
                        },
                    ) {
                        Icon(
                            MiuixIcons.Favorites,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.6f),
                        )
                        Spacer(Modifier.size(2.dp))
                        Text(
                            formatCount(comment.likedCount),
                            fontSize = MiuixTheme.textStyles.footnote2.fontSize,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }
            }
            // 评论正文（对齐原版 CommentText 的长评论折叠）：
            // 原版按「视觉长度」超过 160 字即截断并给出「展开评论 / 收起评论」，换行权重更高；
            // 移植版此前一律全文显示，一条长评论会把列表撑得很长、把后面的评论挤出屏幕。
            // 这里只决定「展示多少」，不改评论数据、不碰状态管理与播放逻辑。
            if (comment.text.isNotBlank()) {
                Spacer(Modifier.size(8.dp))
                val foldIndex = remember(comment.text) { commentFoldIndex(comment.text) }
                var expanded by remember(comment.text) { mutableStateOf(false) }
                // 折叠态在截断点补「……」。对齐上游 CommentText.tsx:40：正文用正文色，
                // 省略号单独用次要色（原版 c-font-label → Miuix onSurfaceVariantSummary），
                // 让「此处被截断」有视觉提示，而不是与正文糊成一片。
                // 用 AnnotatedString 仅给这 2 个字符换色，不改字号/行高/换行与布局，
                // 展开态与无需折叠态走同一分支（纯 String 包成 AnnotatedString），零视觉突变。
                val foldedText = if (foldIndex > 0 && !expanded) {
                    buildAnnotatedString {
                        append(comment.text.substring(0, foldIndex))
                        withStyle(SpanStyle(color = MiuixTheme.colorScheme.onSurfaceVariantSummary)) {
                            append("……")
                        }
                    }
                } else {
                    AnnotatedString(comment.text)
                }
                // 上游 CommentText.tsx:39/47 正文带 selectable：长按可选中复制评论内容。
                // 只包正文 Text，展开/收起键仍保持独立点击；折叠态与展开态同一分支，
                // 不改变截断算法、字号、行高、颜色与动画，选中行为之外零视觉变化。
                SelectionContainer {
                    Text(
                        foldedText,
                        fontSize = MiuixTheme.textStyles.body1.fontSize,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                }
                if (foldIndex > 0) {
                    // 上游 CommentText.tsx:53 的 toggle 与正文有 marginTop=15 的呼吸间距；
                    // 移植版此前紧贴正文，补 6dp（全站 ItemGap 的一半）做低风险层级区分，
                    // 只加静态间距、不引入动画，不改变 TextActionButton 的点击行为。
                    Spacer(Modifier.size(6.dp))
                    // 展开/收起键复用全站 TextActionButton：48dp 热区、按压缩放（只动
                    // transform）、Role.Button 读屏语义、减弱动效静帧；右对齐与原版 toggle 一致。
                    // 文字直接切换，不叠两层可点区域、不触发布局动画，保持小步低风险。
                    TextActionButton(
                        text = if (expanded) "收起评论" else "展开评论",
                        onClick = { expanded = !expanded },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics {
                                contentDescription = if (expanded) "收起评论" else "展开评论"
                            },
                        fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    )
                }
            }
            // 评论配图（对齐原版 CommentFloor.tsx:84-94 的 comment.images 渲染）：
            // 数据链路此前已完整（SDK 桥已解析 images、模型字段已存在），但 UI 从未渲染，
            // 带图评论的图片对用户完全不可见。这里逐张补上 CommentPicture——默认「显示图片」
            // 虚线占位、点击后才加载（省流量，对齐原版 CommentImage.tsx），按原始宽高比等比
            // 缩放、最大高度 260dp；复用封面 LRU 缓存链路，零新增依赖。纯展示，不改评论数据、
            // 不碰 ViewModel 与播放内核；无图评论不渲染任何节点，老用户观感零变化。
            if (comment.images.isNotEmpty()) {
                Spacer(Modifier.size(8.dp))
                comment.images.forEach { imageUrl ->
                    CommentPicture(url = imageUrl)
                    Spacer(Modifier.size(6.dp))
                }
            }
            // 楼中楼回复：抽为公共 ReplyList，主评论与更深层 reply.reply 共用同一套
            // 「默认 3 条 + 展开全部」与展开/收起按钮（详见 ReplyList 的说明）。
            if (comment.reply.isNotEmpty()) {
                Spacer(Modifier.size(8.dp))
                ReplyList(comment.reply)
            }
        }
    }
}

/**
 * 楼中楼回复列表（可递归渲染更深层 reply）。
 *
 * 上游 `CommentFloor.tsx:34-48` 对 `comment.reply` 每条都递归 `<CommentFloor>`；移植版 SDK 桥
 * `BuiltinSdkBridge.parseCommentItem` 已递归解析任意深度 reply，但 UI 此前只渲染第一层，
 * `reply.reply` 的数据全部被丢弃。这里把主评论原有的「默认 3 条 + 展开全部」抽成公共列表，
 * 供主评论与每层深层回复复用：既保留长回复流的性能折中，也让更深层回复真正可见。
 *
 * 纯 UI 局部状态：不改评论数据、ViewModel、SDK 桥、路由、状态管理与播放内核；不引入新依赖。
 * 展开/收起复用全站 TextActionButton（48dp 热区、按压缩放、Role.Button 读屏语义、
 * LocalReduceMotion 静帧降级），文字直接切换不叠层、不触发布局动画。
 */
@Composable
private fun ReplyList(replies: List<Comment>, depth: Int = 0) {
    if (replies.isEmpty() || depth >= MAX_REPLY_LEVELS) return
    var repliesExpanded by remember(replies) { mutableStateOf(false) }
    val visibleReplies = if (repliesExpanded) replies else replies.take(3)
    visibleReplies.forEach { reply ->
        ReplyItem(reply, depth)
    }
    if (replies.size > 3) {
        TextActionButton(
            text = if (repliesExpanded) "收起回复" else "查看全部 ${replies.size} 条回复",
            onClick = { repliesExpanded = !repliesExpanded },
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = if (repliesExpanded) "收起回复" else "查看全部 ${replies.size} 条回复"
                },
            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            color = MiuixTheme.colorScheme.primary,
        )
    }
}

/**
 * 楼中楼回复项：缩进 + 用户名: 内容。
 *
 * 上游 `CommentFloor` 对每条回复递归使用 `CommentText`，因此长回复同样有折叠/展开；
 * 移植版此前一律 `maxLines=2` 硬截断、无展开入口。这里复用主评论的 [commentFoldIndex]
 * 纯函数与全站 [TextActionButton]，按同一视觉长度阈值折叠，补齐「展开回复 / 收起回复」，
 * 不碰评论数据、ViewModel 与播放内核；短回复（无需折叠）保持原样，零视觉突变。
 */
@Composable
private fun ReplyItem(reply: Comment, depth: Int = 0) {
    val foldIndex = remember(reply.text) { commentFoldIndex(reply.text) }
    var expanded by remember(reply.text) { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
    ) {
        Row {
            Spacer(Modifier.size(12.dp))
            // 与主评论同一处理：折叠省略号用次要色对齐上游 CommentText 的 c-font-label。
            // 楼中楼整行本就是 onSurfaceVariantSummary（次要色），省略号再淡一档以区分
            // 「正文 / 被截断标记」——用 onSurfaceVariantSummary 的 0.65 alpha，深浅色自适应。
            // 上游 CommentFloor 递归渲染的每条回复正文同样来自 selectable 的 CommentText，
            // 这里一并支持长按复制；包住整行（用户名 + 正文）保持与上游一致，不改排版与折叠。
            SelectionContainer {
                Text(
                    buildAnnotatedString {
                        append(reply.userName.ifBlank { "匿名用户" })
                        append("：")
                        if (foldIndex > 0 && !expanded) {
                            append(reply.text.substring(0, foldIndex))
                            withStyle(
                                SpanStyle(
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.65f),
                                ),
                            ) {
                                append("……")
                            }
                        } else {
                            append(reply.text)
                        }
                    },
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    // 长回复的折叠态已由 commentFoldIndex 截断（视觉长度≤192）、展开态显示全文，
                    // 两者都不再限行数，与原版 CommentText 一致；无需折叠的短回复沿用原 2 行截断。
                    maxLines = if (foldIndex > 0) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (foldIndex > 0) {
            // 与主评论同样补 6dp 呼吸间距（上游 CommentText.tsx:53 marginTop=15 的保守折中），
            // 折叠回复与展开键不再贴在一起；静态间距，不改点击/动画/语义。
            Spacer(Modifier.size(6.dp))
            // 展开/收起键复用全站 TextActionButton：48dp 热区、按压缩放（只动 transform）、
            // Role.Button 读屏语义、减弱动效静帧；字号比主评论小一档，右对齐与原版一致。
            TextActionButton(
                text = if (expanded) "收起回复" else "展开回复",
                onClick = { expanded = !expanded },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = if (expanded) "收起回复" else "展开回复"
                    },
                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
            )
        }
        // 楼中楼配图（对齐原版 CommentFloor.tsx:84-94 的递归渲染）：上游对每条回复
        // 递归调用 CommentFloor，因此 reply.images 与主评论一样逐张展示；移植版 SDK 桥
        // parseCommentItem 已递归解析 images、模型字段已存在，此前 ReplyItem 只渲染文字，
        // 带图回复对用户不可见。这里复用主评论的 CommentPicture（点击后才加载、虚线占位、
        // 等比缩放/最大 260dp、纯 alpha 淡入与减弱动效静帧），零新增依赖、不改数据链路。
        // 用 start padding 而非 Row+weight，避免 CommentPicture 内部 fillMaxWidth 在 Row 中
        // 撑破父容器；仅缩进量与回复文字对齐，无图回复不渲染任何节点，老用户观感零变化。
        if (reply.images.isNotEmpty()) {
            Spacer(Modifier.size(6.dp))
            Column(Modifier.padding(start = 12.dp)) {
                reply.images.forEach { imageUrl ->
                    CommentPicture(url = imageUrl)
                    Spacer(Modifier.size(6.dp))
                }
            }
        }
        // 更深层回复（对齐上游 CommentFloor.tsx:34-48 的递归 <CommentFloor>）：
        // 数据链路已完整（parseCommentItem 递归解析 reply.reply），此前 UI 只渲染第一层，
        // 深层回复虽已解析却全部不可见。这里在配图之后递归渲染 ReplyList，逐层再缩进
        // 12dp（Dimens.PageH）与上方回复文字对齐；用 MAX_REPLY_LEVELS 限制病态深度，
        // 每层仍保留「默认 3 条 + 展开全部」的性能折中。无更深层回复时零节点、老用户零变化。
        if (depth + 1 < MAX_REPLY_LEVELS && reply.reply.isNotEmpty()) {
            Spacer(Modifier.size(Dimens.ItemGap))
            Column(Modifier.padding(start = Dimens.PageH)) {
                ReplyList(reply.reply, depth + 1)
            }
        }
    }
}

/** 评论头像：复用 TrackCover 的图片加载链路（HttpClient + LRU 缓存），圆形裁剪 */
@Composable
private fun CommentAvatar(url: String?, userName: String) {
    val dark = isInDarkTheme()
    val placeholder = userName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    // 有 URL 时用 TrackCover 加载（复用全站封面缓存与并发治理，零新增依赖）；
    // 圆形裁剪：corner 传 999dp 等效全圆角。无 URL 时直接显示首字母占位。
    if (!url.isNullOrBlank()) {
        TrackCover(
            url = url,
            size = 36.dp,
            corner = 999.dp,
        )
    } else {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (dark) MiuixTheme.colorScheme.primary.copy(alpha = 0.25f)
                    else MiuixTheme.colorScheme.primary.copy(alpha = 0.15f),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                placeholder,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = MiuixTheme.colorScheme.primary,
            )
        }
    }
}

/**
 * 评论页刷新键：对齐原版 Comment 页右上角 `available_updates` 按钮。
 *
 * 视觉/手感与全站图标键（[BackIconButton] / PlayerIconButton）一致：
 * 图标视觉 20dp、点击热区 48dp（[Dimens.TouchTarget]）、按压缩放 0.9（[Motion.press]）、
 * 无涟漪、减弱动效时静帧；`contentDescription` + `Role.Button` 供读屏播报「刷新评论 按钮」。
 */
@Composable
private fun CommentRefreshButton(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.9f else 1f,
        animationSpec = Motion.press(),
        label = "commentRefreshScale",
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
        Icon(
            MiuixIcons.Refresh,
            contentDescription = "刷新评论",
            modifier = Modifier.size(20.dp),
            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
    }
}

/** 格式化点赞数：> 10000 显示为万 */
private fun formatCount(count: Int): String =
    if (count >= 10000) "${count / 10000}.${(count % 10000) / 1000}万" else count.toString()
