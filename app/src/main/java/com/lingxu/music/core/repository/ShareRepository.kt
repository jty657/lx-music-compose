package com.lingxu.music.core.repository

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.lingxu.music.core.model.MusicInfo
import com.lingxu.music.core.model.SourceConst

/**
 * 分享仓库（对应原版 common.shareType）。
 * - system：系统分享（内容含歌曲信息 + 平台链接）
 * - clipboard：复制到剪贴板
 */
class ShareRepository(private val context: Context) {

    /**
     * 分享曲目。
     * @param nameFormat 歌名拼装模板（原版 download.fileName），含「歌名」「歌手」占位符，
     *   例如「歌名 - 歌手」。传 null 或空时回退到默认的「歌名 - 歌手」。
     */
    fun share(musicInfo: MusicInfo, type: String, nameFormat: String? = null) {
        val musicTitle = formatMusicName(nameFormat, musicInfo.name, musicInfo.singer)
        val detailUrl = songPageUrl(musicInfo)
        // 与原文一致：detailUrl 为空时不产生换行（local 歌曲无详情页）。
        // 此前用 trimEnd() 去掉尾随换行达到同样效果，这里显式按段拼装，便于两条分支各自复用。
        val text = "$musicTitle${if (detailUrl.isBlank()) "" else "\n$detailUrl"}"
        if (type == "clipboard") {
            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
            if (manager == null) {
                Toast.makeText(context, "复制失败：无法访问剪贴板", Toast.LENGTH_SHORT).show()
                return
            }
            // clipboard 分支保留曲名模板中的空格（对齐原版 shareMusic 的 clipboard 分支）。
            manager.setPrimaryClip(ClipData.newPlainText(musicInfo.name, text))
            Toast.makeText(context, "已复制到剪贴板", Toast.LENGTH_SHORT).show()
            return
        }
        // 对齐原版 shareMusic 的 system 分支：`musicTitle.replace(/\s/g, '')` 去掉曲名模板中的
        // 所有空白字符后再拼详情页链接，避免部分分享目标把空格分隔的文本误判、影响链接识别；
        // 仅作用于 system 分享，不影响复制分支与本地歌曲（无详情页时仍只有去空格后的曲名）。
        val systemText = "${
            musicTitle.replace(Regex("""\s"""), "")
        }${if (detailUrl.isBlank()) "" else "\n$detailUrl"}"
        val intent = Intent(Intent.ACTION_SEND).apply {
            this.type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, musicInfo.name)
            putExtra(Intent.EXTRA_TEXT, systemText)
        }
        // 设备上没有任何能处理 text/plain 的应用时 createChooser 会抛 ActivityNotFoundException
        // 选择器标题逐字对齐上游官方 i18n：src/lang/zh-cn.json share_card_title_music
        // 「将「{name}」分享到...」（zh-tw「將「{name}」分享到...」/ en-us「Share "{name}" to...」
        // 三语一致），由 src/utils/tools.ts:344 的 shareMusic 作为 shareText 第一参数传入；
        // 此前泛化写「分享歌曲」，多首歌轮流分享时系统面板无法区分目标曲目。纯标题字面量变化，
        // 分享文案/模板/链接/clipboard 分支全部不变。
        val result = runCatching {
            context.startActivity(
                Intent.createChooser(intent, "将「${musicInfo.name}」分享到...").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
        if (result.isFailure) {
            Toast.makeText(context, "分享失败：没有可用的分享目标", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 按模板拼装分享文案里的曲目名，对齐原版 `formatMusicName`：
     * `format.replace('歌手', singer).replace('歌名', name)`。
     * 只做字面替换，不做正则，用户可在模板里写任意分隔符。
     */
    private fun formatMusicName(format: String?, name: String, singer: String): String {
        val template = format?.takeIf { it.isNotBlank() } ?: "歌名 - 歌手"
        return template.replace("歌手", singer).replace("歌名", name)
    }

    /** 各平台歌曲详情页（用于 link 分享 / 列表菜单「歌曲详情」） */
    fun songPageUrl(musicInfo: MusicInfo): String {
        // 注意：kg 的 meta.songId 是 audio_id，不是 hash；mg 需要 copyrightId。
        // 用错字段拼出来的链接是死页（原版 kg/mg 分别用 songInfo.hash / copyrightId）。
        return when (musicInfo.source) {
            SourceConst.KG -> {
                val hash = musicInfo.hash?.takeIf { it.isNotBlank() } ?: return ""
                val albumId = musicInfo.meta.albumId.orEmpty()
                "https://www.kugou.com/song/#hash=$hash" +
                    if (albumId.isNotBlank()) "&album_id=$albumId" else ""
            }
            SourceConst.KW -> "https://www.kuwo.cn/play_detail/${musicInfo.meta.songId}"
            SourceConst.WY -> "https://music.163.com/#/song?id=${musicInfo.meta.songId}"
            SourceConst.TX -> "https://y.qq.com/n/ryqq/songDetail/${musicInfo.meta.songId}"
            SourceConst.MG -> {
                val copyrightId = musicInfo.copyrightId?.takeIf { it.isNotBlank() } ?: return ""
                "https://music.migu.cn/v3/music/song/$copyrightId"
            }
            else -> ""
        }
    }
}
