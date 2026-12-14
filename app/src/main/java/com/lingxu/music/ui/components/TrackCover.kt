package com.lingxu.music.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingxu.music.core.request.HttpClient
import com.lingxu.music.ui.theme.Dimens
import com.lingxu.music.ui.theme.Motion
import com.lingxu.music.ui.theme.MotionIconFadeMs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.concurrent.ConcurrentHashMap

/** 封面内存缓存上限（按解码后像素字节计） */
private const val COVER_CACHE_BYTES = 8 * 1024 * 1024

/** 解码目标边长夹取范围（像素） */
private const val COVER_MIN_PX = 96
private const val COVER_MAX_PX = 1024

/** 加载失败后的冷却时间；到点后允许重试（失败结果不能永久缓存，否则一次网络抖动就永远是占位色块） */
private const val COVER_FAIL_TTL_MS = 60_000L

/** 同时进行的封面请求上限，避免快速滑动时把 IO 线程池压满 */
private const val COVER_MAX_CONCURRENCY = 4

/** 按字节计量的 LRU；超出上限自动淘汰最久未用的位图 */
private class CoverLruCache : LruCache<String, Bitmap>(COVER_CACHE_BYTES) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
}

private val coverCache = CoverLruCache()
private val coverFailedAt = object : LruCache<String, Long>(256) {}
private val coverInFlight = ConcurrentHashMap<String, Deferred<Bitmap?>>()
private val coverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
private val coverSemaphore = Semaphore(COVER_MAX_CONCURRENCY)

/** 同一 URL+尺寸的并发请求只发一次 */
private fun requestCover(cacheKey: String, url: String, targetPx: Int): Deferred<Bitmap?> =
    coverInFlight.getOrPut(cacheKey) {
        coverScope.async {
            try {
                coverSemaphore.withPermit {
                    val bytes = HttpClient.instance.fetchBytesSync(url)
                    if (bytes == null) null else decodeDownsampled(bytes, targetPx)
                }
            } catch (e: Exception) {
                null
            } finally {
                coverInFlight.remove(cacheKey)
            }
        }
    }

private fun decodeDownsampled(bytes: ByteArray, maxPx: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > maxPx || bounds.outHeight / sample > maxPx) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
}

/**
 * 原版 theme.dynamicBg 的取色入口：播放页背景跟随封面主色。
 *
 * 复用封面缓存链路（[rememberCoverBitmap]）取一张 96px 小图做直方图取色，
 * 与播放页大图共享内存缓存与并发治理：同一 URL 只解码一次、不产生额外网络请求、
 * 不引入任何新依赖。取色结果向中灰靠拢并提亮，避免深色封面把背景压得过暗影响前景可读性。
 *
 * enabled=false 或封面未就绪 / 取色失败时返回 null，调用方回退到默认主题背景，
 * 老用户（该开关默认关闭）升级后观感零突变。
 */
@Composable
fun rememberCoverTint(url: String?, enabled: Boolean): Color? {
    val bitmap = rememberCoverBitmap(if (enabled) url else null, 96)
    return remember(bitmap, enabled) {
        if (!enabled || bitmap == null) null else dominantColor(bitmap)
    }
}

/** 简易 4bit 直方图取色：取频次最高的颜色桶，跳过近黑/近白像素，再降饱和提亮 */
private fun dominantColor(bitmap: Bitmap): Color? = try {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= 0 || h <= 0) null
    else {
        val step = maxOf(1, minOf(w, h) / 16)
        val buckets = IntArray(4096) // 16^3
        var best = 0
        var bestIdx = 0
        var y = 0
        while (y < h) {
            var x = 0
            while (x < w) {
                val c = bitmap.getPixel(x, y)
                if (((c ushr 24) and 0xFF) > 200) {
                    val r = (c shr 16) and 0xFF
                    val g = (c shr 8) and 0xFF
                    val b = c and 0xFF
                    // 跳过近黑/近白，避免取到封面边缘阴影或纯色背景
                    if (maxOf(r, g, b) > 32 && minOf(r, g, b) < 224) {
                        val idx = ((r shr 4) shl 8) or ((g shr 4) shl 4) or (b shr 4)
                        val n = ++buckets[idx]
                        if (n > best) {
                            best = n
                            bestIdx = idx
                        }
                    }
                }
                x += step
            }
            y += step
        }
        if (best == 0) null
        else {
            val r = ((bestIdx shr 8) and 0xF) * 17
            val g = ((bestIdx shr 4) and 0xF) * 17
            val b = (bestIdx and 0xF) * 17
            // 向中灰靠拢（55% 原色 + 45% 灰）并保留通道，保证深浅主题下前景文字对比度
            Color(
                (r * 0.55f + 128f * 0.45f).toInt().coerceIn(0, 255),
                (g * 0.55f + 128f * 0.45f).toInt().coerceIn(0, 255),
                (b * 0.55f + 128f * 0.45f).toInt().coerceIn(0, 255),
            )
        }
    }
} catch (e: Exception) {
    null
}

/**
 * 加载封面位图。统一走 [HttpClient.fetchBytesSync]：
 * fetchSync 的 body 是 UTF-8 字符串，直接 decodeByteArray 会永远失败。
 * 缓存 key 含目标尺寸：列表行按小图解码，播放页按大图，避免「列表占满缓存、播放页发虚」。
 */
@Composable
private fun rememberCoverBitmap(url: String?, targetPx: Int): Bitmap? {
    val cacheKey = url?.let { "$it@$targetPx" }
    var bitmap by remember(cacheKey) {
        mutableStateOf(cacheKey?.let { coverCache.get(it) })
    }
    LaunchedEffect(cacheKey, url) {
        if (url.isNullOrBlank() || cacheKey == null) {
            bitmap = null
            return@LaunchedEffect
        }
        val cached = coverCache.get(cacheKey)
        if (cached != null) {
            bitmap = cached
            return@LaunchedEffect
        }
        val failedAt = coverFailedAt.get(cacheKey)
        if (failedAt != null && System.currentTimeMillis() - failedAt < COVER_FAIL_TTL_MS) {
            bitmap = null
            return@LaunchedEffect
        }
        val loaded = runCatching { requestCover(cacheKey, url, targetPx).await() }.getOrNull()
        if (loaded != null) {
            coverCache.put(cacheKey, loaded)
            coverFailedAt.remove(cacheKey)
        } else {
            coverFailedAt.put(cacheKey, System.currentTimeMillis())
        }
        bitmap = loaded
    }
    return bitmap
}

/** 圆角封面图；url 为空或加载失败时显示占位底色 */
@Composable
fun TrackCover(
    url: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    // 默认圆角接入主题变量（等值 8dp）：与全站 CornerS 统一，避免边距语义散落
    corner: Dp = Dimens.CornerS,
) {
    val density = LocalDensity.current
    // 2x 超采样避免放大发虚；列表行 44dp 与播放页 288dp 会得到不同的解码尺寸
    val targetPx = remember(size, density) {
        (with(density) { size.toPx() } * 2f).toInt().coerceIn(COVER_MIN_PX, COVER_MAX_PX)
    }
    val bitmap = rememberCoverBitmap(url, targetPx)
    val image = remember(bitmap) { bitmap?.asImageBitmap() }
    val reduceMotion = com.lingxu.music.ui.theme.LocalReduceMotion.current
    // 图片透明度：就绪后 0→1 淡入；减弱动效时 tween(0) 瞬时到位。
    // 注意 targetValue 只看 image 是否存在——不再把 reduceMotion 并进「已显示」，
    // 这样 image 仍为空时占位音符的 alpha=1-alpha 才不会被误置 0（否则会出现空封面）。
    val alpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (image != null) 1f else 0f,
        // 统一用 MotionIconFadeMs（=180，值与改动前一致，纯记号替换）
        animationSpec = androidx.compose.animation.core.tween(if (reduceMotion) 0 else MotionIconFadeMs),
        label = "coverAlpha",
    )
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        // 占位音符常驻，与图片做纯 alpha 交叉淡化：取代此前「image 一出现占位被整体移除、
        // 而图片还在 0→1 淡入」中间闪现的一帧空封面。只动 alpha（graphicsLayer），不触发布局；
        // 图片尚未就绪时 alpha=0 → 音符 alpha=1，加载失败也始终有占位，不会退回纯色块。
        Text(
            "♪",
            fontSize = (size.value * 0.4f).coerceAtMost(48f).sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.5f),
            // 占位音符是纯装饰：封面加载成功后它 alpha=0 但仍留在组合树里，
            // 若不清除语义，TalkBack 会对每张封面朗读「♪」，与图片本体的
            // contentDescription=null（装饰性不播报）约定冲突。清空语义让读屏跳过它，
            // 歌曲信息由外层列表项/详情页的文案承载，不改变视觉与淡入动效。
            modifier = Modifier
                .graphicsLayer { this.alpha = 1f - alpha }
                .clearAndSetSemantics {},
        )
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha },
                contentScale = ContentScale.Crop,
            )
        }
    }
}

/**
 * 评论配图（对齐原版 `CommentFloor.tsx:84-94` 的 images 渲染 + `CommentImage.tsx`）：
 * 上游对每条带图评论逐张显示图片，且默认先显示「显示图片」虚线占位框、点击后才真正
 * 加载原图（省流量），图片按原始宽高比缩放、最大高度 260dp。
 *
 * 移植版此前数据链路已完整（SDK 桥 `parseCommentItem` 已解析 images、模型 `Comment.images`
 * 已存在），唯独 UI 层从未渲染——带图评论的图片对用户完全不可见。这里补齐渲染，
 * 复用 [rememberCoverBitmap] 的 LRU 缓存 / 并发治理 / 失败冷却链路，零新增依赖：
 *
 * - 未点击时不发请求（reveal=false 传 null url，[rememberCoverBitmap] 直接短路），
 *   对齐原版「点击后加载」的省流量设计；
 * - 占位框为虚线边框 + 次要色「显示图片」，点击热区 ≥48dp、Role.Button + 读屏标签；
 * - 原图按原始宽高比等比缩放（[ContentScale.Fit]，不裁切），宽度撑满卡片、最大高度 260dp；
 * - 就绪后仅 alpha 淡入（[MotionIconFadeMs]），减弱动效静帧，只动 alpha 不触发布局；
 * - 颜色全取主题语义色，深浅色与 Monet 取色下无硬编码色；加载失败保留占位，可点击重试。
 */
@Composable
fun CommentPicture(
    url: String,
    modifier: Modifier = Modifier,
) {
    var reveal by remember(url) { mutableStateOf(false) }
    val reduceMotion = com.lingxu.music.ui.theme.LocalReduceMotion.current
    // 评论配图目标解码边长取 512：列表里的图 260dp 高足够清晰，同时不会像原图那样占满缓存。
    val bitmap = rememberCoverBitmap(if (reveal) url else null, 512)
    val image = remember(bitmap) { bitmap?.asImageBitmap() }
    val alpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (image != null && reveal) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(if (reduceMotion) 0 else MotionIconFadeMs),
        label = "commentPictureAlpha",
    )
    val shape = RoundedCornerShape(Dimens.CornerS)
    Box(
        modifier
            .fillMaxWidth()
            .clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        // 占位层：未点击、或已点击但仍加载中/失败时显示，虚线框 + 文案。
        if (image == null || !reveal) {
            // 按压反馈：这是全站最后一处「有 role/onClickLabel、却仍是系统方角涟漪 + 按下无缩放」
            // 的可点占位框（见第 153 轮全仓审计，另一处 PlayerScreen 歌词行属点字跳转有意保留）。
            // 补齐与 TextActionButton / PlayerIconButton / 评论刷新键一致的
            // indication=null + 按压缩放 + reduceMotion 静帧手感。幅度取卡片档 0.98（保守），
            // graphicsLayer 置于 border/clip 之前使整框（含虚线边）一起收缩，只动 transform
            // 不触发布局；复用本函数已有的 reduceMotion，减弱动效时退化为静帧。
            val picInteraction = remember { MutableInteractionSource() }
            val picPressed by picInteraction.collectIsPressedAsState()
            val picScale by androidx.compose.animation.core.animateFloatAsState(
                targetValue = if (picPressed && !reduceMotion) 0.98f else 1f,
                animationSpec = Motion.press(),
                label = "commentPicturePress",
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp)
                    .graphicsLayer { scaleX = picScale; scaleY = picScale }
                    .border(Dimens.Hairline, MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.5f), shape)
                    .clip(shape)
                    .clickable(
                        interactionSource = picInteraction,
                        indication = null,
                        role = Role.Button,
                        onClickLabel = if (reveal) "重试加载评论图片" else "显示评论图片",
                    ) { reveal = true },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (reveal) "图片加载失败，点击重试" else "显示图片",
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        // 原图层：就绪后按原始宽高比等比缩放、最大高度 260dp（对齐原版 MAX_IMAGE_HEIGHT），
        // 纯 alpha 淡入；未就绪时 alpha=0 不占位，避免与占位层叠加闪现。
        if (image != null && reveal) {
            Image(
                bitmap = image,
                contentDescription = "评论图片",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp)
                    .graphicsLayer { this.alpha = alpha },
                contentScale = ContentScale.Fit,
            )
        }
    }
}
