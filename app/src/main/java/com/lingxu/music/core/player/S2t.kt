package com.lingxu.music.core.player

import android.icu.text.Transliterator

/**
 * 简体转繁体（对齐原版 `player.isS2t`）。
 *
 * 原版用 `langS2T` 对歌词与桌面歌词做转换；移植版改在 [PlayerRepository] 的歌词
 * 解析层统一转换，播放页与桌面歌词共享同一份 `state.lyricLines`，天然一致。
 * 使用 Android 系统自带 ICU，零新增依赖；API 24 起可用。少数裁剪 ROM 若缺少
 * 该 transform，runCatching 原样降级（用户看不到差异，但不会崩溃）。
 */
object S2t {
    private val transliterator: Transliterator? by lazy {
        for (id in arrayOf("Simplified-Traditional", "Hans-Hant")) {
            val t = runCatching { Transliterator.getInstance(id) }.getOrNull()
            if (t != null) return@lazy t
        }
        null
    }

    /** ICU Transliterator 非线程安全，统一加同步；空串与降级路径直接原样返回。 */
    @Synchronized
    fun convert(text: String): String {
        if (text.isEmpty()) return text
        val t = transliterator ?: return text
        return runCatching { t.transliterate(text) }.getOrDefault(text)
    }

    /** 转换单行歌词；文本未变化时返回原对象，避免无谓重组。 */
    fun convertLine(line: LyricLine): LyricLine {
        val text = convert(line.text)
        val translation = line.translation?.let(::convert)
        val roma = line.roma?.let(::convert)
        if (text == line.text && translation == line.translation && roma == line.roma) return line
        return line.copy(text = text, translation = translation, roma = roma)
    }
}
