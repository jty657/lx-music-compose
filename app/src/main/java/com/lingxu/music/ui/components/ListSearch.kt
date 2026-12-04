package com.lingxu.music.ui.components

import com.lingxu.music.core.model.MusicInfo

/**
 * 全站「列表内搜索」统一算法：对齐上游
 * `src/screens/Home/Views/Mylist/MusicList/listAction.ts:76-113` 的 `searchListMusic`
 * 与 `src/utils/common.ts:137-160` 的 `similar`。
 *
 * 移植版各正式列表页（收藏 / 歌单详情 / 榜单详情 / 我的列表）此前各自实现：
 * 有的只匹配歌名/歌手，有的已含专辑名与跳字模糊。把算法收敛到本文件，让所有
 * 正式列表的搜索行为一致——这是同一条对齐路线（第 104 轮「我的列表」升级，
 * 第 105 轮「播放队列」因临时队列快速定位场景刻意保留简单匹配）的自然延续。
 *
 * 规则：
 * 1. 歌名 / 歌手 / 专辑名包含匹配，按该优先级分组（保持列表原顺序，Set 去重）；
 * 2. 其余歌曲用「字符按顺序出现」的子序列模糊匹配，按编辑距离相似度降序；
 * 3. 纯函数、不改入参；关键词为空时原样返回（调用点已用 remember 缓存）。
 *
 * 不触碰 ViewModel / 播放 / 持久化 / 路由，只是把过滤结果换成与原版一致的实现。
 */
fun searchListMusic(list: List<MusicInfo>, text: String): List<MusicInfo> {
    val keyword = text.trim()
    if (keyword.isEmpty()) return list
    val needle = keyword.lowercase()
    val nameHits = LinkedHashSet<MusicInfo>()
    val singerHits = LinkedHashSet<MusicInfo>()
    val albumHits = LinkedHashSet<MusicInfo>()
    for (music in list) {
        when {
            music.name.lowercase().contains(needle) -> nameHits.add(music)
            music.singer.lowercase().contains(needle) -> singerHits.add(music)
            music.meta.albumName.lowercase().contains(needle) -> albumHits.add(music)
        }
    }
    val fuzzy = ArrayList<Pair<Double, MusicInfo>>()
    for (music in list) {
        if (music in nameHits || music in singerHits || music in albumHits) continue
        val haystack = buildString {
            append(music.name).append(music.singer)
            if (music.meta.albumName.isNotBlank()) append(music.meta.albumName)
        }.lowercase()
        if (isSubsequence(needle, haystack)) {
            fuzzy.add(similarity(needle, haystack) to music)
        }
    }
    return nameHits.toList() + singerHits.toList() + albumHits.toList() +
        fuzzy.sortedByDescending { it.first }.map { it.second }
}

/** 子序列匹配：等价上游正则 `text.split('').join('.*') + '.*'`（跳字但顺序一致）。 */
private fun isSubsequence(needle: String, haystack: String): Boolean {
    if (needle.isEmpty()) return true
    var i = 0
    for (ch in haystack) {
        if (ch == needle[i]) {
            i++
            if (i == needle.length) return true
        }
    }
    return false
}

/** 编辑距离相似度（上游 `utils/common.ts:137-160` similar）：1 - distance / maxLen。 */
private fun similarity(a: String, b: String): Double {
    if (a.isEmpty() || b.isEmpty()) return 0.0
    val (short, long) = if (a.length <= b.length) a to b else b to a
    val prev = IntArray(short.length + 1) { it }
    val cur = IntArray(short.length + 1)
    for (j in long.indices) {
        cur[0] = j + 1
        for (i in short.indices) {
            val cost = if (short[i] == long[j]) 0 else 1
            cur[i + 1] = minOf(cur[i] + 1, prev[i + 1] + 1, prev[i] + cost)
        }
        for (i in prev.indices) prev[i] = cur[i]
    }
    return 1.0 - prev[short.length].toDouble() / long.length
}
