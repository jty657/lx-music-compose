package com.lingxu.music.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 列表加载到底的收尾提示（对齐原版 OnlineList 的 `list_end`「到底啦~」）。
 *
 * ### 为什么收口到公共组件
 * 上游凡是用 `OnlineList` 的分页列表（搜索音乐 / 搜索歌单 / 歌单详情 / 榜单详情）在
 * `status == 'end'`（`maxPage <= page`）时都由同一个 `Footer` 渲染 `list_end`「到底啦~」。
 * 移植版此前只有搜索页两个列表各自内联了同款提示，歌单详情、榜单详情在加载到最后一页时
 * 列表尾部一片空白，用户无从判断「没有更多」还是「加载卡住」。这里把提示抽成公共组件，
 * 让所有分页列表共用同一处定义：一处改文案/样式即全站生效，避免各页内联副本漂移。
 *
 * ### 设计约束
 * - 纯静态次要色文案（footnote1，居中，vertical 16dp），不启动任何动画，避免在长列表
 *   底部制造无意义逐帧调度；与 [EmptyHint] / [LoadingHint] 的静态收尾语言一致；
 * - [liveRegion] 礼貌播报：「到底啦~」是异步出现的反馈，读屏用户需要被动获知已到末页，
 *   与全站空态/状态反馈一致；
 * - 颜色取 Miuix 语义 token（onSurfaceVariantSummary），深浅色自适应，无硬编码色；
 * - 不改任何分页逻辑、加载状态、播放/路由/持久化；仅承担「已到最后一页」的视觉与读屏反馈。
 */
@Composable
fun ListEndHint(modifier: Modifier = Modifier) {
    Text(
        "到底啦~",
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        fontSize = MiuixTheme.textStyles.footnote1.fontSize,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        textAlign = TextAlign.Center,
    )
}
