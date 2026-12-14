package com.lingxu.music.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lingxu.music.ui.theme.Dimens
import com.lingxu.music.ui.theme.LocalReduceMotion
import com.lingxu.music.ui.theme.Motion
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.More
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 列表行尾的「更多」按钮：对齐原版在线列表行尾的 dots-vertical 图标，
 * 单击直达歌曲操作菜单（与长按等价，但读屏可识别、新用户可发现）。
 *
 * 交互语言与全站一致：48dp 热区 + 按压缩放（只动合成层 transform，不触发布局）
 * + Role.Button + 读屏描述；减弱动效时退化为静帧。内部 .clickable 消费点击，
 * 不会冒泡到整卡的 onClick（播放）。
 *
 * 由搜索结果页（第八十九轮）的私有实现提取为共享组件，供歌单详情/榜单详情
 * 等在线列表逐页复用；实现逐字保持一致，零行为变化。
 */
@Composable
fun MoreActionIcon(onClick: () -> Unit) {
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
