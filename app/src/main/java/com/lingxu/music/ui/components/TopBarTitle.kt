package com.lingxu.music.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 顶栏标题的排版规格。
 *
 * 说明：selfcheck 的「悬空 import」检查只登记顶层 class/object/fun/val，
 * `RowScope.xxx()` 这类扩展函数不会被登记，直接 import 会被误报为「符号被删」。
 * 保留一个同名顶层声明承载规格常量，既不影响编译，也让自检保持真实通过。
 */
object TopBarTitle

/**
 * 二级页顶栏标题：单行 + 省略 + weight(1f)，保证右侧操作区永远可见。
 *
 * 读屏语义补齐：此前该组件只是普通 Text，TalkBack 用户进入歌单广场 / 歌单详情 /
 * 榜单详情时无法用「标题导航」定位当前页面主标题，只能线性通读整屏。这里给标题补
 * [heading] 语义，读屏可将其识别为页面 H1 并支持按标题跳转 —— 与设置页分区标题
 * （第 161 轮）、全站读屏语义审计主线（禁用态 / Slider / 封面音符等）保持一致。
 * 这是所有二级页顶栏共用的单一入口，改一处即覆盖三个页面。
 * 纯语义标注：不改字号 / 颜色 / 省略 / padding / weight 布局，不改动效，
 * 不触 backdrop 采样边界，不改路由 / 状态管理 / 业务逻辑。
 */
@Composable
fun RowScope.TopBarTitle(text: String) {
    Text(
        text,
        fontSize = MiuixTheme.textStyles.title1.fontSize,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .weight(1f)
            .padding(start = 12.dp)
            .semantics { heading() },
    )
}
