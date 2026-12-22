package com.lingxu.music.ui.screens.source

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import com.lingxu.music.ui.components.BackIconButton
import com.lingxu.music.ui.components.ContentMaxWidth
import com.lingxu.music.ui.components.EmptyHint
import com.lingxu.music.ui.components.GlassSurface
import com.lingxu.music.ui.components.GlassTopBar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import com.lingxu.music.ui.components.GlassDialog
import com.lingxu.music.ui.components.TextActionButton
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lingxu.music.core.model.SourceConst
import com.lingxu.music.core.repository.ApiSourceRepository
import com.lingxu.music.ui.theme.Dimens
import com.lingxu.music.ui.theme.LocalReduceMotion
import com.lingxu.music.ui.theme.MotionFastMs
import com.lingxu.music.ui.theme.animateListItem
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.File
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import com.lingxu.music.ui.navigation.LocalNavigator

/** 音源管理页：内置音源 + 自定义音源，支持网络导入与文件导入 */
@Composable
fun SourceScreen(viewModel: SourceViewModel = viewModel()) {
    val userApis by viewModel.userApis.collectAsState()
    val currentSource = viewModel.currentSource
    // 当前音源初始化状态（对齐原版 Source.tsx 的 useStatus + getApiStatus）：
    // 对当前启用的自定义音源常驻展示 [初始化成功/初始化中/初始化失败] 标签。
    val apiStatus by viewModel.apiStatus.collectAsState()

    val navigator = LocalNavigator.current
    var importUrl by remember { mutableStateOf("") }
    var showUrlInput by remember { mutableStateOf(false) }
    // 网络导入失败原因：对齐原版 ScriptImportOnline 失败后 toast 提示、保留 URL 可改后重试。
    // 移植版此前点「导入」无条件关窗并清空输入，失败信息只在被弹窗遮挡的页尾一闪而过，
    // 用户无法在不离开弹窗的情况下看到原因、更无法就地改链接重试。这里把结果回显在弹窗内。
    var urlImportError by remember { mutableStateOf<String?>(null) }
    // 网络导入输入框焦点：对齐原版 ScriptImportOnline 打开弹窗后自动聚焦输入框，
    // 用户粘贴链接后可直接点「导入」，不必先点一下输入框。用 remember 保证重组后
    // 仍是同一个 FocusRequester；短延时等 Dialog 窗口完成组合，失败静默不影响导入。
    val urlFocusRequester = remember { FocusRequester() }
    // 提交在线导入时收起软键盘（对齐上一轮搜索页 submitSearch 的 hide() 同类交互）：
    // 上游 ScriptImportOnline 成功即关窗、失败用 toast（浮层不被键盘遮挡）；移植版失败时
    // 保留弹窗并在输入框下方就地回显错误，若键盘仍停留会挡住原因。提交前 hide() 让回显
    // 与结果立刻可见；幂等、失败静默、不改任何校验/下载/导入逻辑。
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(showUrlInput) {
        if (showUrlInput) {
            kotlinx.coroutines.delay(80)
            runCatching { urlFocusRequester.requestFocus() }
        }
    }
    // 长按音源打开「管理音源」对话框（导出/删除）的目标 id
    var managingId by remember { mutableStateOf<String?>(null) }
    // 待导出的音源 id：点击「导出脚本」时先记下，SAF 选好保存位置后再写文件
    var exportingId by remember { mutableStateOf<String?>(null) }
    // 待删除音源 id：对齐原版 user_api_remove_tip 的二次确认，删除不可撤销，误触代价高。
    // 点「删除」只记下 id 并弹出确认框，确认后才真正调用 delete（删除逻辑本身不变）。
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    // 状态提示进出场：跟随全站「减弱动效」开关，系统关动画时瞬时到位。
    val reduceMotion = LocalReduceMotion.current

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        uri?.let { viewModel.importFromFile(it) }
    }

    // 导出脚本文本到用户选择的位置（对齐原版 ScriptImportExport 的导出方向）。
    // CreateDocument 是 AndroidX Activity 契约，项目已依赖 activity-compose，无需新增依赖。
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/javascript"),
    ) { uri: Uri? ->
        if (uri != null) {
            exportingId?.let { viewModel.exportScript(it, uri) }
        }
        exportingId = null
    }

    Column(Modifier.fillMaxSize()) {
        GlassTopBar {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = Dimens.PageH, vertical = 10.dp),
            ) {
                // 从首页卡片 push 进来时是二级页，需要可见的返回入口
                if (navigator.backStack.size > 1) {
                    BackIconButton(onClick = { navigator.pop() })
                    Spacer(Modifier.size(8.dp))
                }
                // 顶栏主标题补 heading() 读屏语义（同第162轮 TopBarTitle / 第164轮音源页分区标题 /
                // 第165轮收藏·播放队列·我的列表·评论顶栏）：音源管理页是唯一顶栏仍用手写 Text、
                // 未走共享 TopBarTitle、也未补 heading 的页面，TalkBack 用户无法用「标题导航」
                // 定位本页主标题。给这最后一块拼图补 heading，完成全站顶栏标题语义覆盖。
                // 纯语义标注，字号/padding/布局/动效一律不变；heading/semantics 两个 import
                // 本文件已因分区标题存在，零新增依赖、不触 backdrop 采样边界、不改任何业务逻辑。
                Text(
                    "音源管理",
                    fontSize = MiuixTheme.textStyles.title1.fontSize,
                    modifier = Modifier.semantics { heading() },
                )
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

        // 三个导入按钮改横向可滚动：系统大字号或窄屏下，固定 Row 会把「剪贴板导入」挤出屏幕，
        // 与搜索页音源 chip、多选底栏一致改 LazyRow，按钮既不压缩也不裁切，超出部分可横滑。
        LazyRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Button(onClick = {
                    urlImportError = null
                    showUrlInput = true
                }) {
                    // 对齐原版 zh-cn.json:482 user_api_btn_import_online「在线导入」
                    Text("在线导入")
                }
            }
            item {
                Button(onClick = { filePicker.launch(arrayOf("text/*", "application/javascript")) }) {
                    // 对齐原版 zh-cn.json:481 user_api_btn_import_local「本地导入」
                    // （zh-tw「從本機匯入」/ en-us「From Local」三语一致；对应 ImportBtn.tsx
                    // 的 action='local' → scriptImportExport.import() 即文件选择器导入）。
                    // 与上方「在线导入」同构，仅文案逐字对齐，filePicker 行为不变。
                    Text("本地导入")
                }
            }
            // 剪贴板导入：对齐手机版「复制音源链接或脚本文本后一键导入」的习惯
            item {
                Button(onClick = { viewModel.importFromClipboard() }) {
                    Text("剪贴板导入")
                }
            }
        }

        Spacer(Modifier.size(8.dp))

        // 音源说明与 FAQ 入口（对齐原版 UserApiEditModal 底部的 user_api_readme + FAQ + user_api_note）。
        // 新用户往往不知道自定义音源脚本从哪来，这里给一句话说明与可点的编写文档入口；
        // 用 TextActionButton 复用全站统一热区/按压反馈，Intent 打开外部浏览器沿用设置页既有写法。
        val faqContext = LocalContext.current
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                "音源脚本编写说明：",
                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                // 与右侧 FAQ 按钮同处一行：大字号下允许前缀收缩省略，避免把按钮挤出屏幕
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TextActionButton(
                text = "FAQ",
                color = MiuixTheme.colorScheme.primary,
                onClick = {
                    runCatching {
                        faqContext.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("https://lyswhut.github.io/lx-music-doc/mobile/custom-source"),
                            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                },
            )
        }

        // 安全提示：1:1 复刻原版 user_api_note（UserApiEditModal/index.tsx:117-119，
        // 文案见 lang/zh-cn.json:491）。此前本页注释声称对齐 readme+FAQ+note，实际漏实现
        // note——用户导入第三方脚本时看不到「恶意脚本可能影响系统」的风险警示，与原版不一致。
        // 补齐该提示，字号/次要色沿用与上方 readme 相同的设计语言；一次性淡入复用全站
        // reduceMotion 开关（关动画时静帧直达），只动 alpha、不触发布局，不改任何导入逻辑。
        // 修复：此前初值恒为 false，减弱动效时 AnimatedVisibility 首帧仍为 invisible，
        // 会先隐藏一帧再经 tween(0) 瞬间出现，与全站「静帧直达、无首帧闪烁」约定不符。
        // 改用项目既有范式（EmptyHint / 第148轮 guideShown）：减弱动效时初值即为可见，
        // 从组合第一帧起就是终态，根本不闪。
        var noteAppeared by remember { mutableStateOf(reduceMotion) }
        LaunchedEffect(Unit) { noteAppeared = true }
        AnimatedVisibility(
            visible = noteAppeared,
            enter = fadeIn(tween(if (reduceMotion) 0 else MotionFastMs)),
        ) {
            Text(
                "提示：虽然我们已经尽可能地隔离了脚本的运行环境，但导入包含恶意行为的脚本仍可能会影响你的系统，请谨慎导入。",
                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.size(8.dp))

        // 分区标题补 heading() 读屏语义（同第161轮设置页/第163轮首页·搜索页分区标题）：音源页为
        // 可滚动长内容页，TalkBack 用户可用「标题导航」在「内置音源」「自定义音源」两区块间跳转。
        // 纯语义标注，不改字号/颜色/间距/布局与动效，不触 Glass 采样边界。
        Text(
            "内置音源",
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.size(4.dp))

        SourceConst.ONLINE.forEach { source ->
            // 当前启用音源整卡主色淡染，与播放队列「正在播放」、搜索音源 chip 的选中态同一设计语言。
            // GlassSurface 内部对 tint 走 animateColorAsState，切换音源时底色平滑淡入淡出（静帧降级已内置）。
            // 仅视觉反馈，switchSource 的切换逻辑完全不变。
            val inUse = currentSource == source
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    // 读屏播报「按钮 + 已选中/未选中」：此前选中态只有文字「✓ 使用中」，
                    // TalkBack 用户无法在切换前得知哪一路音源正在使用。
                    .semantics { selected = inUse },
                tint = if (inUse) MiuixTheme.colorScheme.primary.copy(alpha = 0.10f) else null,
                onClick = { viewModel.switchSource(source) },
                role = Role.Button,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                    Text(
                        SourceConst.displayName(source),
                        modifier = Modifier.weight(1f),
                        color = if (inUse) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
                    )
                    if (inUse) {
                        Text("✓ 使用中", color = MiuixTheme.colorScheme.primary)
                    }
                }
            }
        }

        Spacer(Modifier.size(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            // 上限数取仓库常量 MAX_COUNT，与 ViewModel 的 MAX_COUNT_TIP 同源：此前这里写死「20」，
            // 一旦调整上限，UI 计数会与导入拦截/提示文案脱钩（第 116 轮已统一 ViewModel 侧）。
            // 纯等值字面量替换，数值仍为 20，老用户观感零变化。
            // 与「内置音源」同属音源页分区标题，补 heading() 支持 TalkBack 标题导航。
            Text(
                "自定义音源（${userApis.size}/${ApiSourceRepository.MAX_COUNT}）",
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.weight(1f))
            // 管理入口（导出/删除）是长按，缺少发现性提示，用户往往不知道长按可导出已导入音源。
            // 大字号下补单行省略，避免提示换行把计数行撑高。
            Text(
                "长按音源可导出或删除",
                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.size(4.dp))

        if (userApis.isEmpty()) {
            // 空态：首次进入、零导入时不再是一整块空白（全站其它列表页均有空态）
            EmptyHint(icon = MiuixIcons.File, text = "还没有自定义音源，点上方按钮导入")
        } else {
            LazyColumn(Modifier.weight(1f)) {
                items(userApis, key = { it.id }) { api ->
                    // 动画/间距挂在外层 Column：卡片与其下方的「更新提示」设置行作为一个整体让位。
                    Column(
                        modifier = animateListItem().fillMaxWidth().padding(vertical = Dimens.ItemGap),
                    ) {
                        // 与内置音源一致的选中态主色淡染：当前启用的自定义音源整卡淡染，
                        // 长列表中扫视定位更快；切换时由 GlassSurface 的 tint 过渡平滑淡变。
                        val inUse = currentSource == api.id
                        GlassSurface(
                            // 与上方内置音源卡一致的读屏语义：Role.Button + selected 选中态。
                            // 此前自定义卡缺这两项，TalkBack 用户既听不出「可点击」，也听不出
                            // 哪一路自定义音源正在使用（选中态此前只有文字「✓ 使用中」）。
                            modifier = Modifier.fillMaxWidth().semantics { selected = inUse },
                            tint = if (inUse) MiuixTheme.colorScheme.primary.copy(alpha = 0.10f) else null,
                            onClick = { viewModel.switchSource(api.id) },
                            onLongClick = {
                                managingId = api.id
                            },
                            // 这里的长按是「管理音源」（导出/删除）而非歌曲操作，读屏必须如实播报，
                            // 否则 TalkBack 用户会听到错误的「长按，打开歌曲操作」。
                            onLongClickLabel = "管理音源",
                            role = Role.Button,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                                Column(Modifier.weight(1f)) {
                                    // 脚本名来自用户导入、完全不可控：补单行省略，避免长名把右侧
                                    // 「✓ 使用中」挤出屏幕（与首页榜单/歌单项同一省略语言）。
                                    Text(
                                        api.name,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = if (inUse) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
                                    )
                                    // 对齐原版 Source.tsx 的 useStatus + getApiStatus：对「当前启用的
                                    // 自定义音源」在名字附近常驻展示 [初始化成功/初始化中/初始化失败]。
                                    // 移植版此前状态只在页尾 statusMessage 瞬时闪现，切换完成后无从回看。
                                    // 状态取自引擎已有的 status StateFlow，纯展示、不触碰切换/导入逻辑；
                                    // 状态变化经 liveRegion 礼貌播报，字号/次要色沿用卡片内既有语言。
                                    if (inUse) {
                                        val statusLabel = when {
                                            apiStatus.status -> "初始化成功"
                                            apiStatus.message == "initing" -> "初始化中"
                                            else -> "初始化失败"
                                        }
                                        val statusTint = when {
                                            apiStatus.status -> MiuixTheme.colorScheme.primary
                                            else -> MiuixTheme.colorScheme.onSurfaceVariantSummary
                                        }
                                        Text(
                                            "[$statusLabel]",
                                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                                            color = statusTint,
                                            maxLines = 1,
                                            modifier = Modifier.semantics {
                                                liveRegion = LiveRegionMode.Polite
                                                contentDescription = "音源状态：$statusLabel"
                                            },
                                        )
                                    }
                                    // 对齐原版 List.tsx：版本号纯数字时补 v 前缀（formatVersionName），
                                    // 并把脚本头部的 @description 单独一行展示。description 早已由
                                    // ApiSourceRepository.matchInfo 解析入库，但 UI 此前只显示作者+版本，
                                    // 用户在音源列表里看不到该脚本的用途说明。
                                    Text(
                                        listOfNotNull(
                                            api.version.takeIf { it.isNotBlank() }?.let { formatVersionName(it) },
                                            api.author.takeIf { it.isNotBlank() },
                                        ).joinToString("  "),
                                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (api.description.isNotBlank()) {
                                        Text(
                                            api.description,
                                            fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                            // 描述至多两行：脚本头部注释已限制 36 字符 + "...",
                                            // 两行足够完整展示，超长仍省略以免撑高列表行。
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                if (currentSource == api.id) {
                                    Text("✓ 使用中", color = MiuixTheme.colorScheme.primary)
                                }
                            }
                        }
                        // 「更新提示」开关放在卡片外侧：若嵌在卡片内，点击开关会冒泡触发卡片的
                        // 切换音源 onClick（Compose 父子 clickable 会同帧响应），故独立成行。
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "更新提示",
                                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                            Spacer(Modifier.size(4.dp))
                            TextActionButton(
                                text = if (api.allowShowUpdateAlert) "开" else "关",
                                color = if (api.allowShowUpdateAlert) MiuixTheme.colorScheme.primary
                                else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                // 视觉上只有「开/关」一个字，读屏脱离左侧「更新提示」标签后
                                // 无法判断操作对象；补完整标签，与 LoadingHint / EmptyHint 的
                                // 读屏语义补齐语言一致，不改变视觉与点击行为。
                                modifier = Modifier.semantics {
                                    contentDescription = if (api.allowShowUpdateAlert) {
                                        "更新提示已开启，点击关闭"
                                    } else {
                                        "更新提示已关闭，点击开启"
                                    }
                                },
                                onClick = {
                                    viewModel.setAllowShowUpdateAlert(api.id, !api.allowShowUpdateAlert)
                                },
                            )
                        }
                    }
                }
            }
        }

        // 状态提示（成功/进行中用次要色，只有失败才是红字）
        // 此前是硬切出现/消失，与全站玻璃弹窗、搜索联想下拉的淡变语言不一致；
        // 补一层只动 alpha 的淡入淡出（MotionFastMs，纯 transform/opacity 家族，
        // 不改布局高度），系统要求减弱动效时时长归零，与 GlassDialog 的降级保持一致。
        AnimatedVisibility(
            visible = viewModel.statusMessage != null,
            enter = fadeIn(tween(if (reduceMotion) 0 else MotionFastMs)),
            exit = fadeOut(tween(if (reduceMotion) 0 else MotionFastMs)),
        ) {
            viewModel.statusMessage?.let { msg ->
                // 导入失败的长异常信息限制两行并省略，避免撑高底部、压缩上方音源列表。
                Text(
                    msg,
                    color = if (viewModel.statusIsError) MiuixTheme.colorScheme.error
                    else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    // 导入/导出/删除结果此前只以文字呈现，读屏用户关掉弹窗后听不到任何反馈；
                    // 与全站加载态/空态一致用礼貌播报，状态变化时读一次，不打断正在进行的朗读。
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
        }
    }

    // 网络导入对话框
    if (showUrlInput) {
        GlassDialog(
            onDismissRequest = {
                showUrlInput = false
                importUrl = ""
                urlImportError = null
            },
        ) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text(
                    // 对齐原版 zh-cn.json:482 user_api_btn_import_online「在线导入」
                    "在线导入音源",
                    fontSize = MiuixTheme.textStyles.title1.fontSize,
                )
                Spacer(Modifier.size(12.dp))
                Column {
                    Text("输入音源脚本 URL（http/https）", fontSize = MiuixTheme.textStyles.body2.fontSize)
                    Spacer(Modifier.size(8.dp))
                    OutlinedTextField(
                        value = importUrl,
                        // 用户重新编辑 URL 时立即清除上一次的失败提示：否则改了链接后旧错误仍挂在
                        // 输入框下方，用户误以为新链接也失败。只清 UI 提示态，不碰 URL 与导入逻辑。
                        onValueChange = {
                            importUrl = it
                            if (urlImportError != null) urlImportError = null
                        },
                        placeholder = { Text("https://example.com/source.js") },
                        singleLine = true,
                        // 失败时输入框进入 Material 错误态（边框/标签着 error 色），与下方错误文案
                        // 形成同一反馈链，读屏聚焦输入框时也能感知「此处有误」。纯视觉状态，不改
                        // 校验/下载/导入逻辑；错误文案由下方 AnimatedVisibility 承载，此处不重复文本。
                        isError = urlImportError != null,
                        // 手机上弹出网址键盘（含斜杠与 .com），复制粘贴链接更顺手；
                        // 纯视觉/输入体验调整，导入校验与请求链路完全不变（URL trim 在 ViewModel 完成）。
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.focusRequester(urlFocusRequester),
                    )
                    // 对齐原版 ScriptImportOnline：失败仅 toast 提示、不关窗、保留 URL 可改后重试。
                    // 移植版此前失败信息只在被弹窗遮挡的页尾闪现，用户无从得知失败原因。这里在
                    // 输入框下方就地回显原因；纯 alpha 淡入/淡出（复用全站 reduceMotion 静帧降级），
                    // 只动合成层、不触发布局，不改任何校验/下载/导入逻辑。
                    AnimatedVisibility(
                        visible = urlImportError != null,
                        enter = fadeIn(tween(if (reduceMotion) 0 else MotionFastMs)),
                        // 补对称的淡出：重新输入清除错误时，提示平滑退场而非硬切消失，
                        // 与同文件其它 AnimatedVisibility（进出成对）及 GlassDialog 的约定一致。
                        exit = fadeOut(tween(if (reduceMotion) 0 else MotionFastMs)),
                    ) {
                        val message = urlImportError
                        if (message != null) {
                            Spacer(Modifier.size(8.dp))
                            Text(
                                message,
                                fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                                color = MiuixTheme.colorScheme.error,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                    }
                }
                Spacer(Modifier.size(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(onClick = {
                        showUrlInput = false
                        importUrl = ""
                        urlImportError = null
                    }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(
                        enabled = !viewModel.importing,
                        onClick = {
                            // 对齐原版 handleImport：导入进行中禁用确认键、失败保留 URL 就地改后重试，
                            // 仅成功才关窗并清空。此前无条件关窗+清空，失败后必须重新打开、重新粘贴链接。
                            // 与搜索页提交同构：先收起键盘再导入，让失败回显/成功状态不被遮挡。
                            keyboardController?.hide()
                            viewModel.importFromUrl(importUrl) { ok, message ->
                                if (ok) {
                                    showUrlInput = false
                                    importUrl = ""
                                    urlImportError = null
                                } else {
                                    urlImportError = message
                                }
                            }
                        },
                    ) { Text(if (viewModel.importing) "导入中…" else "导入") }
                }
            }
        }
    }

    // 管理音源（导出 / 删除）
    managingId?.let { id ->
        // 对齐原版 user_api_remove_tip（文案带 {name}）：让用户在操作时看清针对的是哪个音源，
        // 避免多个脚本时误删；从已收集的 userApis 按 id 取 name，找不到时回退到泛化文案。
        val managingName = userApis.find { it.id == id }?.name
        GlassDialog(onDismissRequest = { managingId = null }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("管理音源", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                Text(
                    if (managingName.isNullOrBlank()) "选择对该自定义音源的操作"
                    else "音源「$managingName」",
                )
                Spacer(Modifier.size(16.dp))
                // 三按钮改为横向可滚动：窄屏 + 大字号下「删除」不再被裁掉。
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(onClick = { managingId = null }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    // 导出脚本（原版 ScriptImportExport 的导出方向）：SAF 选择保存位置后写入，
                    // 未选位置（取消）时 exportLauncher 回调 uri=null，不会触发写入。
                    Button(onClick = {
                        exportingId = id
                        managingId = null
                        exportLauncher.launch("${managingName ?: "lx-music-source"}.js")
                    }) { Text("导出脚本") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        // 对齐原版 handleRemove：删除前先确认（带音源名），确认后才真正移除。
                        pendingDeleteId = id
                        managingId = null
                    }) { Text("删除") }
                }
            }
        }
    }

    // 删除二次确认（对齐原版 UserApiEditModal/List.tsx 的 confirmDialog + user_api_remove_tip）。
    // 文案带音源名，用户在多个脚本中能看清针对的是哪一个，避免误删；取消保持原状。
    pendingDeleteId?.let { id ->
        val deleteName = userApis.find { it.id == id }?.name
        GlassDialog(onDismissRequest = { pendingDeleteId = null }) {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("删除音源", fontSize = MiuixTheme.textStyles.title1.fontSize)
                Spacer(Modifier.size(12.dp))
                Text(
                    if (deleteName.isNullOrBlank()) "你真的要移除这个音源吗？"
                    else "你真的要移除「$deleteName」吗？",
                )
                Spacer(Modifier.size(16.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(onClick = { pendingDeleteId = null }) { Text("取消") }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        viewModel.delete(id)
                        pendingDeleteId = null
                    }) { Text("删除") }
                }
            }
        }
    }
}

/**
 * 对齐原版 formatVersionName：版本号以数字开头时补 v 前缀（如 1.2.3 → v1.2.3），
 * 已是 v 开头或非数字开头（如日期型）则原样显示。空串由调用方 takeIf 过滤，不进这里。
 */
private fun formatVersionName(version: String): String =
    if (version.firstOrNull()?.isDigit() == true) "v$version" else version
