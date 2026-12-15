package com.lingxu.music.ui.screens.search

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lingxu.music.LxApp
import com.lingxu.music.core.model.MusicInfo
import com.lingxu.music.core.model.SongListInfo
import com.lingxu.music.core.model.SourceConst
import com.lingxu.music.ui.components.ContentMaxWidth
import com.lingxu.music.ui.components.EmptyHint
import com.lingxu.music.ui.components.FilterChip
import com.lingxu.music.ui.components.GlassSurface
import com.lingxu.music.ui.components.GlassTopBar
import com.lingxu.music.ui.components.QualityBadge
import com.lingxu.music.ui.components.LoadMoreButton
import com.lingxu.music.ui.components.LoadingHint
import com.lingxu.music.ui.components.PullRefresh
import com.lingxu.music.ui.components.RetryHint
import com.lingxu.music.ui.components.TextActionButton
import com.lingxu.music.ui.components.TrackCover
import com.lingxu.music.ui.navigation.LocalNavigator
import com.lingxu.music.ui.navigation.Screen
import com.lingxu.music.ui.theme.Dimens
import com.lingxu.music.ui.theme.LocalReduceMotion
import com.lingxu.music.ui.theme.Motion
import com.lingxu.music.ui.theme.MotionBaseMs
import com.lingxu.music.ui.theme.MotionIconFadeMs
import com.lingxu.music.ui.theme.animateListItem
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Search
import top.yukonga.miuix.kmp.icon.extended.Play
import top.yukonga.miuix.kmp.icon.extended.Favorites
import top.yukonga.miuix.kmp.icon.extended.FavoritesFill
import top.yukonga.miuix.kmp.icon.extended.More
import top.yukonga.miuix.kmp.icon.extended.Layers
import top.yukonga.miuix.kmp.icon.extended.Clear
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.TextField

@Composable
fun SearchScreen(initialKeyword: String = "", viewModel: SearchViewModel = viewModel()) {
    val scope = rememberCoroutineScope()
    // 软键盘控制器：对齐原版 Search/index.tsx handleSearch 提交后 headerBarRef.blur() 收起键盘，
    // 让用户提交后立即看到搜索结果，而不是被软键盘遮住结果列表。零新增依赖（Compose Foundation
    // 既有 API），只影响键盘显隐、不改任何搜索/联想/历史数据链路；hide() 为幂等操作。
    val keyboardController = LocalSoftwareKeyboardController.current
    // 联想下拉的最大高度：对齐上游 SearchTipList 的 maxHeight:'80%'（父容器占比）。
    // 用保守的固定 dp 上限替代百分比，避免为取父容器高度引入 BoxWithConstraints 嵌套测量；
    // 约容纳 6~7 行联想词，超出部分滚动，词少时观感零变化。
    val suggestionMaxHeight = 320.dp
    val navigator = LocalNavigator.current
    val textFieldState = remember { TextFieldState() }
    val sources = listOf("all") + SourceConst.ONLINE
    var selectedSource by rememberSaveable { mutableStateOf("all") }
    val sourceRowState = rememberLazyListState()
    // 音源 chip 行的减弱动效开关：在 Composable 作用域读取一次（compositionLocal 不能在
    // LaunchedEffect lambda 内读）。animateScrollToItem 是协程动画，不受 Compose「动画时长缩放」
    // 影响 —— 系统开启「移除动画」时仍会滑动，与全站前庭无障碍约定冲突。与 PlayQueueScreen
    // 的 topBarReduceMotion、PlayerScreen 歌词自动滚动同一处理：减弱动效时瞬时定位。
    val chipRowReduceMotion = LocalReduceMotion.current
    // 对齐原版 getSearchSetting 的 source：冷启动恢复上次选择的搜索音源。
    // 持久化值可能来自旧版本/自定义源，做白名单校验，非法值一律回落 "all"，避免选中态落空。
    val persistedSource = viewModel.persistedSource
    androidx.compose.runtime.LaunchedEffect(persistedSource) {
        val saved = persistedSource
        if (saved != null && saved in sources && selectedSource == "all") {
            selectedSource = saved
        }
    }
    // 恢复的音源（如 wy/mg）在 chip 行较靠后，自动滚到选中项，避免选中态停在可视区外。
    // 减弱动效时瞬时 scrollToItem，与 PlayQueueScreen/PlayerScreen 的滚动降级保持一致：
    // 系统「移除动画」开启时不再逐帧滑动，仍能把选中项带入可视区（可访问性不回退）。
    androidx.compose.runtime.LaunchedEffect(selectedSource) {
        val idx = sources.indexOf(selectedSource)
        if (idx >= 0) {
            if (chipRowReduceMotion) sourceRowState.scrollToItem(idx)
            else sourceRowState.animateScrollToItem(idx)
        }
    }
    // 长按歌曲弹出的操作菜单目标（null = 未打开）
    var actionTarget by remember { mutableStateOf<MusicInfo?>(null) }
    // 搜索结果副标题字段开关：对齐原版 list.isShowSource / isShowInterval / isShowAlbumName。
    // 此前本页固定显示「歌手 · 时长」，三项开关在搜索结果里全部无效。
    val showSource by LxApp.app.settings.isShowSource.collectAsState(initial = true)
    val showInterval by LxApp.app.settings.isShowInterval.collectAsState(initial = true)
    val showAlbumName by LxApp.app.settings.isShowAlbumName.collectAsState(initial = false)

    // 搜素联想（对齐原版搜索框输入下拉）：输入变化防抖 250ms 取当前音源联想词。
    // 只在「还没搜索」时展示，按下搜索后立即收起，避免下拉盖住结果。
    androidx.compose.runtime.LaunchedEffect(Unit) {
        snapshotFlow { textFieldState.text.toString() }
            .collect { text ->
                if (text.isBlank()) {
                    // 对齐原版：清空输入框即回到引导页（丢弃旧结果），而非停留在上次搜索结果。
                    // resetForBlank 内含 clearSuggestions，无需重复调用。
                    viewModel.resetForBlank()
                } else if (!viewModel.loading) {
                    viewModel.suggest(text, selectedSource)
                }
            }
    }
    // 音源切换后：热搜按新音源刷新（对齐原版切源重取热搜），联想词也按新音源重取，
    // 保证下拉与热搜都与 chip 选中项一致。首次组合同样触发一次（selectedSource="all"→回落 kw），
    // 因此 ViewModel 的 init 里不再单独加载热搜，避免首屏重复请求。
    androidx.compose.runtime.LaunchedEffect(selectedSource) {
        viewModel.refreshHot(selectedSource)
        viewModel.setTipSource(selectedSource)
        val text = textFieldState.text.toString()
        if (text.isNotBlank() && !viewModel.loading) viewModel.suggest(text, selectedSource)
    }

    // 由热词/历史进入时自动搜索
    androidx.compose.runtime.LaunchedEffect(initialKeyword) {
        if (initialKeyword.isNotBlank()) {
            textFieldState.setTextAndPlaceCursorAtEnd(initialKeyword)
            viewModel.search(initialKeyword, selectedSource)
        }
    }

    // 搜索提交入口：右侧搜索按钮与软键盘「搜索」键共用同一条逻辑，避免两处行为不一致。
    // 对齐原版 SearchInput.tsx:50-52 handleSubmit（onSubmitEditing）与 Search/index.tsx:64 handleSearch：
    // 非空白词先收起联想、再走同一个 viewModel.search 链路；空白词不发起搜索（与原版一致）。
    fun submitSearch() {
        val text = textFieldState.text.toString()
        if (text.isNotBlank()) {
            viewModel.clearSuggestions()
            // 对齐原版 handleSearch 的 headerBarRef.blur()：提交后收起软键盘，露出下方结果。
            // hide() 幂等、失败静默，不影响搜索链路；从热词/联想词进入的搜索由各自入口处理。
            keyboardController?.hide()
            scope.launch {
                viewModel.search(text, selectedSource)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize(),
    ) {
        // 搜索输入框（磨砂玻璃条）
        GlassTopBar {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.PageH, vertical = 8.dp),
            ) {
                TextField(
                    state = textFieldState,
                    label = "搜索歌曲、歌手",
                    useLabelAsPlaceholder = true,
                    modifier = Modifier.weight(1f),
                    // 对齐原版 SearchInput.tsx:62 onSubmitEditing：软键盘回车/搜索键直接触发搜索。
                    // 键盘动作 IME 设为 Search（搜索图标），点击后走与右侧按钮同一条 submitSearch 链路，
                    // 避免「按键盘搜索没反应、必须点按钮」的体验断层。零新增依赖：KeyboardOptions /
                    // ImeAction / KeyboardActionHandler 均为现有 Compose Foundation API，与 Miuix
                    // TextField(state=...) 重载原生参数，不改变输入文本监听与联想逻辑。
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    onKeyboardAction = KeyboardActionHandler { submitSearch() },
                    // 对齐原版 SearchInput 的 clearBtn（Input.tsx:124-127 / SearchInput.tsx:44-48）：
                    // 输入非空时在框尾显示一键清除，点击清空文本。清空后已有的 snapshotFlow 监听
                    // 会走 resetForBlank() 回到引导页，与原版 handleClearText 的 onSubmit('') 等价。
                    // 使用 Miuix TextField 官方 trailingIcon 槽位，避免 Box 叠加遮字；只放图标、
                    // 48dp 命中区 + 按压缩放（只动 transform）+ 静帧降级，读屏 Role.Button 语义。
                    trailingIcon = {
                        if (textFieldState.text.isNotEmpty()) {
                            val clearInteraction = remember { MutableInteractionSource() }
                            val clearPressed by clearInteraction.collectIsPressedAsState()
                            val clearReduceMotion = LocalReduceMotion.current
                            val clearScale by animateFloatAsState(
                                targetValue = if (clearPressed && !clearReduceMotion) 0.85f else 1f,
                                animationSpec = Motion.press(),
                                label = "searchClearPress",
                            )
                            Box(
                                Modifier
                                    .size(Dimens.TouchTarget)
                                    .graphicsLayer { scaleX = clearScale; scaleY = clearScale }
                                    .clickable(
                                        interactionSource = clearInteraction,
                                        indication = null,
                                        role = Role.Button,
                                        onClick = { textFieldState.setTextAndPlaceCursorAtEnd("") },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    MiuixIcons.Clear,
                                    contentDescription = "清空搜索词",
                                    tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    },
                )
                Spacer(Modifier.size(8.dp))
                Button(
                    // 与软键盘搜索键共用 submitSearch：单一逻辑来源，避免两处行为漂移。
                    onClick = { submitSearch() },
                ) {
                    Icon(MiuixIcons.Search, contentDescription = "搜索")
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
        Spacer(Modifier.height(8.dp))

        // 音源选择（横向滚动：6 个按钮挤在固定 Row 里会溢出屏幕）
        LazyRow(
            state = sourceRowState,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(sources) { source ->
                // 统一走 FilterChip：胶囊形 + 选中主色描边 + 168ms 底色渐变 + 读屏 selected 语义
                FilterChip(
                    label = SourceConst.displayName(source),
                    selected = selectedSource == source,
                    // 与全站歌曲列表同一套淡入：音源就绪后 chip 逐个淡入，减弱动效时静帧
                    modifier = animateListItem(),
                    onClick = {
                        if (selectedSource == source) return@FilterChip
                        // 对齐原版 handleSourceChange：切源后若已有搜索词，立即按新源重搜，
                        // 结果不再停留在旧音源（此前只改选中态，非要再点一次搜索才刷新）。
                        selectedSource = source
                        // 对齐原版 handleSourceChange：切源即时落盘，冷启动恢复（原版 saveSearchSetting({source})）
                        viewModel.saveSource(source)
                        val query = textFieldState.text.toString().trim()
                        if (viewModel.hasSearched && query.isNotBlank()) {
                            viewModel.search(query, source)
                        }
                    },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // 搜索类型切换（对齐原版 SearchTypeSelector，标签取上游 zh-cn.json:221/222
        // search_type_music「歌曲」/ search_type_songlist「歌单」；此前音乐标签误写为「音乐」）。
        // 原先两个 Button 容器相同，只靠文字颜色区分选中态，扫视时看不出当前在哪一栏；
        // 改为与上方音源 chip 同一套「选中 = 主色淡底 + 主色文字」的玻璃胶囊。
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(SearchType.MUSIC to "歌曲", SearchType.SONGLIST to "歌单").forEach { (type, label) ->
                FilterChip(
                    label = label,
                    selected = viewModel.searchType == type,
                    onClick = { viewModel.setType(type) },
                    horizontalPadding = 18,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // 搜索联想下拉：位于输入框下方、结果列表之上；只在未搜索状态下出现。
        // 对齐原版 SearchTipList/index.tsx 的 handleShow/handleHide：入场从顶部展开
        // （translateY=-h/2 → 0、scaleY 0→1，300ms），退场反向收起。这里用合成层等价实现：
        // transformOrigin 置顶 + scaleY 0→1 复刻「从输入框下缘垂落展开」，translateY 由
        // 「置顶缩放」天然覆盖（无需测量高度），只动 transform/alpha、不触发布局；退出/进场
        // 统一交给 AnimatedVisibility，减弱动效时 0ms 静帧到位。退场期间 suggestions 通常
        // 已被清空，保留最后一版非空词条，让收起的是真实内容而不是一张空卡片。
        val suggestions = viewModel.suggestions
        val showSuggestions = suggestions.isNotEmpty() && !viewModel.hasSearched
        val reduceMotion = LocalReduceMotion.current
        val suggestionTransitionMs = if (reduceMotion) 0 else MotionBaseMs
        val lastSuggestions = remember { mutableStateOf<List<String>>(emptyList()) }
        if (showSuggestions) lastSuggestions.value = suggestions
        val suggestionScale by animateFloatAsState(
            targetValue = if (showSuggestions) 1f else 0f,
            animationSpec = tween(durationMillis = suggestionTransitionMs),
            label = "suggestionExpand",
        )
        AnimatedVisibility(
            visible = showSuggestions,
            enter = fadeIn(tween(durationMillis = suggestionTransitionMs)),
            exit = fadeOut(tween(durationMillis = suggestionTransitionMs)),
        ) {
            Column(
                Modifier.graphicsLayer {
                    scaleY = suggestionScale
                    transformOrigin = TransformOrigin(0f, 0f)
                }
            ) {
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    // 对齐上游 SearchTipList/index.tsx 的 styles.container `maxHeight: '80%'`
                    // + List.tsx 的 FlatList（可滚动）：联想词多时不能让卡片无限撑高、把下方热搜/
                    // 历史/结果挤出屏幕。移植版联想此前是无上限 Column，词一多就会挤占下方内容。
                    // 用语义化的固定上限（不依赖父容器百分比，避免嵌套测量复杂度），超出部分
                    // verticalScroll 滚动；「收起联想」放在滚动区外常驻，始终可点。
                    // 只加布局约束，不改任何点击回调/词条内容/ViewModel；滚动是系统手势、
                    // 无逐帧动画，与 LocalReduceMotion 静帧语义一致。
                    Column(Modifier.padding(vertical = 2.dp)) {
                        Column(
                            Modifier
                                .heightIn(max = suggestionMaxHeight)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            lastSuggestions.value.forEach { word ->
                                TextActionButton(
                                    text = word,
                                    onClick = {
                                        textFieldState.setTextAndPlaceCursorAtEnd(word)
                                        viewModel.clearSuggestions()
                                        // 对齐原版 TipList onSearch → handleSearch 的 blur()：点联想词后收起键盘露出结果。
                                        keyboardController?.hide()
                                        scope.launch { viewModel.search(word, selectedSource) }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics { contentDescription = "联想搜索：$word" },
                                    color = MiuixTheme.colorScheme.onSurface,
                                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                                    // 对齐原版 TipList 的 numberOfLines={1}：超长联想词单行省略，
                                    // 避免换行撑高下拉、挤动下方结果列表。
                                    maxLines = 1,
                                )
                            }
                        }
                        // 对齐原版 SearchTipList 的 onPressBg「点击空白收起联想」：原版联想是
                        // 绝对定位覆盖层，点联动图外空白即 setList([]) 收起；移植版联想是内嵌
                        // 在内容 Column 中的卡片，加全屏拦截层会牵动下方热搜/历史/结果列表的点击，
                        // 属布局结构调整。这里用更保守的等价做法：在卡片末尾常驻一行明确的
                        // 「收起联想」动作，用户点它即可关闭下拉、露出下方内容，语义与原版一致，
                        // 但不改任何布局结构、不碰 ViewModel，也不影响任何已有子项点击。
                        // 仅用次要色 + 脚注字号与词条拉开层级，复用全站 TextActionButton 的
                        // 48dp 热区 / 按压缩放（只动 transform）/ Role.Button / 静帧降级。
                        TextActionButton(
                            text = "收起联想",
                            onClick = { viewModel.clearSuggestions() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { contentDescription = "收起联想" },
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        // 错误提示统一放在结果列表底部的可点「重试项」展示（见下方两个分支），
        // 这里不再单独渲染红字，避免加载失败时同一句错误文案出现两遍。

        // ===== 空态引导区（对齐原版 BlankView）=====
        // 原版在「热搜」「历史」两个开关任一开启、且未搜索/无结果时显示引导页，
        // 热搜在上、历史在下，两者并列。移植版此前因两块各自 return 导致互斥
        // （历史优先），两开关同开时热搜被吞掉。本轮统一为一次判断、并列渲染，
        // 两块各自的触发条件逐字保留，仅把互斥 return 收拢到统一出口。
        // initial 与落盘默认（SettingsRepository: false）一致，避免首帧先闪出再消失。
        val showHistory by LxApp.app.settings.isShowHistorySearch.collectAsState(initial = false)
        // 热搜同样受设置开关门控（对齐原版 BlankView 的 isShowHotSearch）：
        // 关掉「显示热搜」后热搜不再展示。
        val showHot by LxApp.app.settings.isShowHotSearch.collectAsState(initial = false)
        // 必须加「输入框为空」判断：搜索后输入框仍保留关键词，若只判结果为空，
        // 任意无结果的搜索都会命中引导分支并 return，导致「没有找到相关音乐」空态永远不显示。
        val inputIsBlank = textFieldState.text.toString().isBlank()
        val blankNoResults = inputIsBlank && viewModel.results.isEmpty() && viewModel.songLists.isEmpty()
        // 历史条目最多 15 条（recordHistory 的 take(SEARCH_HISTORY_LIMIT)），非空才有内容可展示；热搜同理。条件与改动前逐字等价。
        val showHistoryBlock = showHistory && blankNoResults && viewModel.history.isNotEmpty()
        val showHotBlock = showHot && blankNoResults && !viewModel.hasSearched && viewModel.hotWords.isNotEmpty()

        if (showHotBlock || showHistoryBlock) {
            // 进场淡入：只动 alpha（不触发布局），减弱动效时 0ms 到位，与全站列表项淡入同一语言。
            // 热搜与历史共用同一条淡入曲线，并列入场观感一致。
            // 修复：此前直接 targetValue=1f —— animateFloatAsState 首次组合时 Animatable 的
            // 初始值就等于 targetValue，target 恒为 1f 意味着「淡入」从不发生、引导区瞬间出现。
            // 改用全站既有范式（PlayerScreen coverAlpha/textAlpha）：先以 0f（减弱动效时直接 1f
            // 静帧）入组合，LaunchedEffect 再置 shown=true 触发 0→1 的真实淡入。
            val reduceMotion = LocalReduceMotion.current
            var guideShown by remember { mutableStateOf(reduceMotion) }
            LaunchedEffect(Unit) { guideShown = true }
            val guideAlpha by animateFloatAsState(
                targetValue = if (guideShown) 1f else 0f,
                animationSpec = tween(durationMillis = if (reduceMotion) 0 else MotionBaseMs),
                label = "searchGuideFade",
            )

            // 热搜在上（对齐原版 BlankView：HotSearch 位于 HistorySearch 之前）
            if (showHotBlock) {
                Column(Modifier.graphicsLayer { alpha = guideAlpha }) {
                    // 对齐原版 zh-cn.json:220 search_hot_search「热门搜索」（此前移植版简写为「热搜」）
                    // 分区标题补 heading() 读屏语义（同第161轮设置页分区标题）：搜索引导页的可滚动
                    // 区块标题，TalkBack 用户可用标题导航定位。纯语义标注，不改字号/颜色/间距/布局。
                    Text(
                        "热门搜索",
                        fontSize = MiuixTheme.textStyles.title1.fontSize,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(8.dp))
                    // 对齐原版 BlankView 的 flexWrap 换行：聚合后最多 50 词（原仅 12），
                    // 单行 LazyRow 横向滚动难以纵览，改 FlowRow 自动换行、纵占更省。
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        viewModel.hotWords.forEach { word ->
                            FilterChip(
                                label = word,
                                selected = false,
                                // FlowRow 非 LazyList，无 LazyItemScope 列表项动画；
                                // 热搜整体淡入（外层 guideAlpha）已保留，与全站入场观感一致。
                                onClick = {
                                    textFieldState.setTextAndPlaceCursorAtEnd(word)
                                    viewModel.clearSuggestions()
                                    // 对齐原版 HotSearch onSearch → handleSearch 的 blur()：点热词后收起键盘露出结果。
                                    keyboardController?.hide()
                                    scope.launch { viewModel.search(word, selectedSource) }
                                },
                            )
                        }
                    }
                }
                // 两块并列时留出层级间距；仅一块显示时不产生多余空白
                if (showHistoryBlock) Spacer(Modifier.height(12.dp))
            }

            // 历史在下（对齐原版 HistorySearch）；占据剩余空间滚动，兼容最多 15 条
            if (showHistoryBlock) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    // 对齐原版 zh-cn.json:219 search_history_search「历史搜索」（此前移植版写作「搜索历史」）
                    // 与「热门搜索」同属引导页分区标题，补 heading() 支持标题导航。
                    Text(
                        "历史搜索",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "长按删除单条",
                        fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    Spacer(Modifier.size(8.dp))
                    // 统一走 TextActionButton：48dp 命中区 + 按压缩放 + Role.Button + 静帧降级，
                    // 取代此前裸 clickable 的方角涟漪（字号/颜色/视觉位置保持原样）
                    TextActionButton(
                        text = "清空",
                        onClick = { viewModel.clearHistory() },
                        color = MiuixTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(4.dp))
                // 历史最多 15 条，小屏上平铺会超出屏幕且下方条目不可见；用 weight + 滚动承载
                Column(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .graphicsLayer { alpha = guideAlpha }
                        .verticalScroll(rememberScrollState()),
                ) {
                    viewModel.history.forEach { word ->
                        Text(
                            word,
                            fontSize = MiuixTheme.textStyles.body1.fontSize,
                            // 历史搜索词单行省略，避免超长词换行改变行高、挤掉下方条目。
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                // 与全站 unified 交互语言一致：indication=null 去掉方角涟漪 +
                                // 轻微按压缩放 + Role.Button + 读屏描述（含长按删除提示）+ 静帧降级。
                                // 此前是全站唯一一处裸 combinedClickable 的历史词条，与
                                // BackIconButton / TextActionButton / 各列表操作键手感不一致。
                                .historyRowClickable(
                                    description = "搜索历史：$word，长按删除",
                                    onClick = {
                                        textFieldState.setTextAndPlaceCursorAtEnd(word)
                                        viewModel.clearSuggestions()
                                        // 对齐原版 HistorySearch onSearch → handleSearch 的 blur()：点历史词后收起键盘露出结果。
                                        keyboardController?.hide()
                                        scope.launch { viewModel.search(word, selectedSource) }
                                    },
                                    onLongClick = { viewModel.removeHistory(word) },
                                )
                                .padding(vertical = 6.dp),
                        )
                    }
                }
            }
            return@Column
        }

        // 欢迎引导语（对齐原版 BlankView 的 search__welcome）：原版在历史、热搜两个
        // 设置开关都关闭时显示「搜我所想~~😉」，移植版此前该场景一路落到空结果列表、
        // 整页空白，让用户误以为加载失败。复用 EmptyHint 沿用全站空态的居中布局与
        // 淡入上浮动效（减弱动效时静帧呈现）。仅命中「两个开关都关 + 未搜索 + 输入空 +
        // 无结果」这一初始空白态，不影响任何已有分支。
        if (!showHistory && !showHot && inputIsBlank && !viewModel.hasSearched
            && viewModel.results.isEmpty() && viewModel.songLists.isEmpty()
        ) {
            EmptyHint(
                icon = MiuixIcons.Search,
                text = "搜我所想~~😉",
                modifier = Modifier.weight(1f),
            )
            return@Column
        }

        Spacer(Modifier.height(8.dp))

        // 结果列表
        val results = viewModel.results
        val songLists = viewModel.songLists
        if (songLists.isNotEmpty()) {
            val songListState = rememberLazyListState()
            // 与音乐结果分支一致：歌单结果滚动也要上报，迷你播放条才会随滚动隐藏
            com.lingxu.music.ui.components.ReportScrollForMiniBar(songListState)
            // 滚到接近底部时自动加载下一页（留 4 项余量，用户不必伸手点按钮）
            AutoLoadMore(songListState, viewModel.hasMore, viewModel.loading) { viewModel.loadMore() }
            // 下拉刷新（对齐原版 SonglistList.tsx handleRefresh：page=1 重新拉取并替换列表）。
            // 复用公共 PullRefresh（material3 PullToRefreshBox，零新增依赖，指示器接全站 Miuix 主题），
            // onRefresh 走 viewModel.refresh()（用上次搜索的词/源重搜，不用输入框当前值）。
            // weight 提到外层容器，LazyColumn fillMaxSize 占满，滚动与下拉手势由容器协调。
            PullRefresh(
                isRefreshing = viewModel.loading,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.weight(1f),
            ) {
            LazyColumn(state = songListState, modifier = Modifier.fillMaxSize()) {
                items(songLists, key = { "${it.source}_${it.id}" }) { item ->
                    GlassSurface(
                        modifier = animateListItem().fillMaxWidth().padding(vertical = Dimens.ItemGap),
                        onClick = {
                            navigator.push(Screen.SongListDetail(item.source, item.id, item.name))
                        },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                            // 歌单结果此前用「收藏」图标做占位，语义上完全不相关（点了也不会收藏）。
                            // 换成 Layers（歌单/合集），与首页「我的列表」「歌单广场」同一图标语言，
                            // 并用柔和的次要色圆底托住，避免和右侧可点的收藏按钮混淆。
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(Dimens.CornerM))
                                    .background(MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    MiuixIcons.Layers,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                    tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(
                                    item.name,
                                    fontSize = MiuixTheme.textStyles.main.fontSize,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${item.author} · ${SourceConst.displayName(item.source)}",
                                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                if (viewModel.hasMore) {
                    item(key = "__load_more__") {
                        LoadMoreButton(
                            loading = viewModel.loading,
                            onClick = { viewModel.loadMore() },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        )
                    }
                }
                // 自动加载失败时给一个可点的重试入口，否则用户会一直卡在列表底部
                viewModel.errorMessage?.let { err ->
                    item(key = "__load_error__") {
                        RetryHint(text = err, onClick = { viewModel.loadMore() }, modifier = Modifier.fillMaxWidth())
                    }
                }
                // 对齐原版 OnlineList 的 list_end（「到底啦~」）：已加载到最后一页时给一句收尾反馈，
                // 避免用户误以为加载中断。仅在有结果、无更多、非加载中且无错误时展示，纯静态文本。
                if (!viewModel.hasMore && !viewModel.loading && viewModel.errorMessage == null && songLists.isNotEmpty()) {
                    item(key = "__list_end__") { ListEndHint() }
                }
            }
            }
            return@Column
        } else if (viewModel.searchType == SearchType.SONGLIST &&
            !viewModel.loading && viewModel.hasSearched && viewModel.errorMessage == null
        ) {
            // 歌单搜索无结果：此前会 fall through 到音乐分支误显「没有找到相关音乐」，
            // 这里给出对应歌单的空态后直接返回，避免误导。
            EmptyHint(icon = MiuixIcons.Favorites, text = "没有找到相关歌单")
            return@Column
        }

        val resultState = rememberLazyListState()
        com.lingxu.music.ui.components.ReportScrollForMiniBar(resultState)
        AutoLoadMore(resultState, viewModel.hasMore, viewModel.loading) { viewModel.loadMore() }
        // 首次搜索的空窗期（hasSearched 且 loading 且结果/歌单均为空且无错误）此前是一片空白：
        // musicEmpty 因 !loading 被排除、歌单空态分支也被 !loading 排除，用户会误以为搜索没反应。
        // 这里补上与全站一致的 LoadingHint（三点流水灯，减弱动效时静帧），并在拿到结果后自然消失。
        // 只动显隐、不改 viewModel.search 的任何链路；已有旧结果时（换源/二次搜索）不显示，避免列表闪动。
        if (viewModel.loading && !viewModel.hasMore && viewModel.errorMessage == null &&
            results.isEmpty() && songLists.isEmpty() && viewModel.hasSearched
        ) {
            LoadingHint("正在搜索…")
        }
        // 搜索后无结果：给出明确空态，避免只剩一片空白让用户以为卡住。
        // 同时在空态下补「换源重搜」出口：原版用户遇到单源无结果时习惯切到聚合源，
        // 但此前空态只是一行字，用户得自己往上滚回音源 chip 再点一次搜索。
        // 这里把「一次点击换到另一个源并立即重搜」直接放到空态下方，属于纯交互增强，
        // 不改搜索流程本身（仍走同一个 viewModel.search）。
        val musicEmpty = results.isEmpty() && !viewModel.loading &&
            viewModel.hasSearched && viewModel.errorMessage == null
        if (musicEmpty) {
            val lastQuery = textFieldState.text.toString().trim()
            // 候选源：单源搜不到时优先聚合搜索；已在聚合源则提示换单个源
            val fallbackSource = if (selectedSource == "all") {
                sources.firstOrNull { it != "all" }
            } else {
                "all"
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                EmptyHint(icon = MiuixIcons.Search, text = "没有找到相关音乐")
                if (lastQuery.isNotBlank() && fallbackSource != null) {
                    TextActionButton(
                        text = if (fallbackSource == "all") {
                            "在聚合搜索中重试"
                        } else {
                            "换到「${SourceConst.displayName(fallbackSource)}」重试"
                        },
                        onClick = {
                            selectedSource = fallbackSource
                            scope.launch { viewModel.search(lastQuery, fallbackSource) }
                        },
                        modifier = Modifier.padding(bottom = 24.dp),
                    )
                }
            }
        }
        // 下拉刷新（对齐原版 MusicList.tsx handleRefresh：page=1 重新拉取并替换列表）。
        // 与歌单结果分支、歌单广场/榜单详情共用公共 PullRefresh（material3 PullToRefreshBox，
        // 零新增依赖，指示器接全站 Miuix 主题，深浅色自适应）；onRefresh 走 viewModel.refresh()
        // 复用上次搜索的词/源与既有 requestSeq 守卫，只动合成层、不改搜索/播放内核。
        PullRefresh(
            isRefreshing = viewModel.loading,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.weight(1f),
        ) {
        LazyColumn(state = resultState, modifier = Modifier.fillMaxSize()) {
            items(results, key = { it.id }) { music ->
                SearchResultCard(
                    modifier = animateListItem(),
                    music = music,
                    isFavorite = music.id in viewModel.favoriteIds,
                    showSource = showSource,
                    showInterval = showInterval,
                    showAlbumName = showAlbumName,
                    onClick = {
                        scope.launch {
                            viewModel.play(music)
                        }
                    },
                    onToggleFavorite = { viewModel.toggleFavorite(music) },
                    // 长按弹出歌曲操作菜单（对齐原版列表长按 Menu）：
                    // 此前搜索结果只有「点击播放」与「收藏」两个入口，无法稍后播放/复制歌名/看歌曲详情/不喜欢
                    onLongClick = { actionTarget = music },
                    // 行尾独立「更多」按钮单击直达同一菜单（对齐原版 OnlineList/ListItem.tsx
                    // 的 dots-vertical moreButton）。长按是隐藏手势，读屏/新用户难发现；
                    // 显式按钮提升入口可发现性。二者共用 actionTarget，行为完全一致。
                    onShowMenu = { actionTarget = music },
                )
            }
            if (viewModel.hasMore) {
                item(key = "__load_more__") {
                    LoadMoreButton(
                        loading = viewModel.loading,
                        onClick = { viewModel.loadMore() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    )
                }
            }
            viewModel.errorMessage?.let { err ->
                item(key = "__load_error__") {
                    RetryHint(text = err, onClick = { viewModel.loadMore() }, modifier = Modifier.fillMaxWidth())
                }
            }
            // 同上：音乐结果加载到底的「到底啦~」收尾提示（对齐原版 list_end）。
            if (!viewModel.hasMore && !viewModel.loading && viewModel.errorMessage == null && results.isNotEmpty()) {
                item(key = "__list_end__") { ListEndHint() }
            }
        }
        }
        }
    }

    // 长按弹出的歌曲操作菜单。播放仍走 viewModel.play，保证与点击播放同一条解析路径
    actionTarget?.let { music ->
        com.lingxu.music.ui.components.SongActionMenu(
            music = music,
            onPlay = { scope.launch { viewModel.play(music) } },
            onDismiss = { actionTarget = null },
        )
    }
}

@Composable
private fun SearchResultCard(
    music: MusicInfo,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    showSource: Boolean = true,
    showInterval: Boolean = true,
    showAlbumName: Boolean = false,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onShowMenu: (() -> Unit)? = null,
) {
    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        onLongClick = onLongClick,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp),
        ) {
            // 整卡已可点且读屏会播报歌名/歌手，这里只是装饰图标；描述置空避免重复播报「播放」
            Icon(MiuixIcons.Play, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(Modifier.size(10.dp))
            TrackCover(url = music.meta.picUrl, size = Dimens.CoverRow, corner = Dimens.CornerS)
            Spacer(Modifier.size(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        music.name,
                        fontSize = MiuixTheme.textStyles.main.fontSize,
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
                // 音质信息由紧跟歌名的 QualityBadge 角标统一表达（对齐原版 ListItem 的角标），
                // 此前这里另有一行纯文字音质标签，与角标重复展示——全站仅搜索页有此双重标注，
                // 副标题下方多出一行还把卡片撑高、压缩了长列表的可见条数，故去重、只保留角标。
            }
            // 与播放页收藏键一致：48dp 热区 + 按压缩放反馈 + 收藏/取消图标淡变，
            // 消除此前「点下去毫无变化、图标硬切」的不一致。减弱动效时退化为静帧。
            FavoriteToggleIcon(isFavorite = isFavorite, onClick = onToggleFavorite)
            // 行尾独立「更多」按钮：对齐原版 OnlineList/ListItem.tsx 的 dots-vertical
            // moreButton，单击直达歌曲操作菜单。与长按共用 actionTarget、行为一致，
            // 但显式图标可被读屏识别、新用户也能发现。复用收藏键同一交互模式。
            if (onShowMenu != null) {
                MoreActionIcon(onClick = onShowMenu)
            }
        }
    }
}

/**
 * 搜索结果行尾的「更多」按钮：对齐原版在线列表行尾的 dots-vertical 图标，
 * 单击直达歌曲操作菜单（与长按等价，但可发现性更好）。
 *
 * 复用 [FavoriteToggleIcon] 的同一交互语言：48dp 热区 + 按压缩放（只动
 * 合成层 transform，不触发布局）+ Role.Button + 读屏描述；减弱动效时退化为静帧。
 * 内部 `.clickable` 消费点击，不会冒泡到 GlassSurface 整卡的 onClick（播放）。
 */
@Composable
private fun MoreActionIcon(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.85f else 1f,
        animationSpec = Motion.press(),
        label = "moreActionPress",
    )
    Box(
        Modifier
            // 热区复用全站无障碍最小目标 token（原硬编码 48.dp），零视觉变化。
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
            MiuixIcons.More,
            contentDescription = "更多操作",
            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * 搜索结果的收藏/取消收藏图标：48dp 热区 + 按压缩放 + 图标淡变。
 * 与播放页 PlayerIconButton 的收藏键同一手感，此前本按钮是最后一处「无反馈 + 图标硬切」的可点收藏图标。
 * 减弱动效时缩放退化为静帧、图标瞬时切换。
 */
@Composable
private fun FavoriteToggleIcon(isFavorite: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.85f else 1f,
        animationSpec = Motion.press(),
        label = "favoriteTogglePress",
    )
    Box(
        Modifier
            // 热区复用全站无障碍最小目标 token（原硬编码 48.dp），零视觉变化。
            .size(Dimens.TouchTarget)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(
                indication = null,
                interactionSource = interaction,
                // 与 BackIconButton / PlayerIconButton 一致补 Role.Button：
                // 内层 Icon 的 contentDescription（收藏/取消收藏）读屏会报成「图像」，加 role 后才是「按钮」。
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(
            targetState = isFavorite,
            animationSpec = tween(durationMillis = if (reduceMotion) 0 else MotionIconFadeMs),
            label = "favoriteToggleIcon",
        ) { fav ->
            Icon(
                if (fav) MiuixIcons.FavoritesFill else MiuixIcons.Favorites,
                contentDescription = if (fav) "取消收藏" else "收藏",
                tint = if (fav) MiuixTheme.colorScheme.primary
                else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

/**
 * 搜索历史词条的点击修饰：与全站交互语言统一。
 *
 * 此前历史词条是全站最后一处裸 [combinedClickable]——系统方角涟漪铺满整行、按下无任何
 * 缩放反馈、读屏只当普通文本且不知可长按删除。这里与 [BackIconButton]、[TextActionButton]
 * 及各页操作键对齐：`indication=null` 去掉方角涟漪、轻微按压缩放（只动 transform）、
 * `Role.Button` + 读屏描述、减弱动效时退化为静帧。onClick/onLongClick 行为完全不变。
 */
@Composable
private fun Modifier.historyRowClickable(
    description: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.98f else 1f,
        animationSpec = Motion.press(),
        label = "historyRowPress",
    )
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .combinedClickable(
            interactionSource = interaction,
            indication = null,
            role = Role.Button,
            onClick = onClick,
            onLongClick = onLongClick,
        )
        .semantics { contentDescription = description }
}

/**
 * 列表加载到底的收尾提示（对齐原版 OnlineList 的 list_end「到底啦~」）。
 * 纯静态次要色文案，承担「已到最后一页」的反馈；不启动任何动画，避免在长列表底部
 * 制造无意义逐帧调度。音乐结果与歌单结果两个列表共用，保持全站一致的收尾语言。
 */
@Composable
private fun ListEndHint() {
    Text(
        "到底啦~",
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
            // 分页到底的收尾提示是异步出现的反馈，补 liveRegion 让读屏主动播报，
            // 与全站空态/状态反馈一致（纯静态文案，不引入额外动画）。
            .semantics { liveRegion = LiveRegionMode.Polite },
        fontSize = MiuixTheme.textStyles.footnote1.fontSize,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
}

/** 滚到接近底部（留 4 项余量）时自动触发加载下一页 */
@Composable
private fun AutoLoadMore(
    listState: androidx.compose.foundation.lazy.LazyListState,
    hasMore: Boolean,
    loading: Boolean,
    onLoadMore: () -> Unit,
) {
    LaunchedEffect(listState, hasMore, loading) {
        snapshotFlow {
            val visible = listState.layoutInfo.visibleItemsInfo
            val last = visible.lastOrNull()?.index ?: 0
            last to listState.layoutInfo.totalItemsCount
        }.collect { (last, total) ->
            if (hasMore && !loading && total > 0 && last >= total - 4) {
                onLoadMore()
            }
        }
    }
}
