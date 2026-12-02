package com.lingxu.music.ui.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 轻量下拉刷新容器（对齐原版列表页的 RefreshControl）。
 *
 * 上游 lx-music-mobile 在歌单广场、榜单详情、评论页等长列表都挂了原生
 * `RefreshControl`（下拉到阈值触发 page=1 重新拉取并替换列表）。移植版此前只能靠
 * 切换标签/排序或「加载更多」间接更新，没有下拉刷新入口。本组件用项目已依赖的
 * `org.jetbrains.compose.material3:material3:1.9.0` 内置的 `PullToRefreshBox` 封装，
 * **零新增依赖**，把指示器配色接到全站 Miuix 主题（primary 图标 + surface 容器），
 * 深浅色随主题自适应，不硬编码颜色。
 *
 * 动效：指示器旋转/回弹由 Material3 内部动画驱动，遵循系统「动画时长缩放」；
 * 系统开启「移除动画 / 减弱动效」时 Compose 动画自动静帧，与全站 LocalReduceMotion
 * 语义一致，无需在这里额外调度逐帧动画。
 *
 * 采样边界：这里只用普通 Compose 绘制，不含 backdrop，不会触碰 Glass 的
 * layerBackdrop/drawBackdrop 采样边界，无自采样递归风险。
 *
 * @param isRefreshing 是否正在刷新（传页面的 loading 态）
 * @param onRefresh 触发刷新的回调（页面通常传 `{ load(1) }`）
 * @param modifier 作用于外层容器
 * @param content 列表内容，处于 BoxScope 中，可用 Modifier.align 等
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PullRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val state = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = MiuixTheme.colorScheme.surface,
                color = MiuixTheme.colorScheme.primary,
            )
        },
        content = content,
    )
}
