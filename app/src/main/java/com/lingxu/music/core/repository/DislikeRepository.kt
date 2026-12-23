package com.lingxu.music.core.repository

import android.content.Context
import com.lingxu.music.core.model.MusicInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * 不喜欢列表（对应原版 core/dislikeList.ts）。
 *
 * 规则格式：
 * - `歌曲名@歌手`：名称与歌手都匹配才命中
 * - `歌曲名`：只匹配名称
 * - `@歌手`：只匹配歌手
 * - `#` 为 `@` 的转义别名：若歌曲名/歌手本身含 `@`，规则中用 `#` 代替（对齐原版
 *   `src/config/constant.ts:5-8` `SPLIT_CHAR.DISLIKE_NAME_ALIAS` 与
 *   `src/lang/zh-cn.json` `setting_dislike_list_tips` 第 1 条说明）。
 * 命中的歌曲在切歌时会被自动跳过。
 */
class DislikeRepository(private val context: Context) {

    private val file = java.io.File(context.filesDir, "dislike_list.json")
    private val json = Json { ignoreUnknownKeys = true }

    private val _rules = MutableStateFlow<List<String>>(emptyList())
    val rules: StateFlow<List<String>> = _rules.asStateFlow()

    /** 读写都在同一临界区，避免 load 未完成时 add 用空规则覆盖磁盘已有数据、以及并发 add 丢更新 */
    private val mutex = Mutex()
    private var loaded = false

    /** 从磁盘读取一次（调用方需持有 mutex 或确保单线程初始化） */
    private fun loadLocked() {
        _rules.value = if (file.exists()) {
            val text = runCatching { file.readText() }.getOrNull()
            val parsed = text?.let { t -> runCatching { json.decodeFromString<List<String>>(t) }.getOrNull() }
            if (parsed != null) {
                parsed
            } else {
                // 损坏文件隔离：解析失败时改名保留现场，绝不原地留着——否则下次 add/persist
                // 会把「空规则 + 新规则」写回，用户原有不喜欢列表无声丢失（与 AppDatabase 同类修复）
                runCatching {
                    file.renameTo(java.io.File(file.parentFile, "${file.name}.corrupt.${System.currentTimeMillis()}"))
                }
                emptyList()
            }
        } else emptyList()
    }

    suspend fun load() = withContext(Dispatchers.IO) {
        mutex.withLock {
            loadLocked()
            loaded = true
        }
    }

    suspend fun add(rule: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            // 冷启动时 load() 走异步 IO，用户可能在此之前就添加规则；先补一次读盘，
            // 否则会用「空列表 + 新规则」覆盖磁盘已有规则（与 FavoritesRepository 守卫一致）
            if (!loaded) {
                loadLocked()
                loaded = true
            }
            val trimmed = rule.trim()
            if (trimmed.isEmpty() || trimmed == "@") return@withLock
            persist((_rules.value + trimmed).distinct())
        }
    }

    suspend fun remove(rule: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (!loaded) {
                loadLocked()
                loaded = true
            }
            persist(_rules.value.filterNot { it == rule })
        }
    }

    /**
     * 全量覆盖规则（对齐原版 core/dislikeList.ts 的 overwirteDislikeInfo）。
     * 入参为多行文本，每行一条规则：去重、去首尾空白、丢弃空行与单独的 '@'。
     * 供设置页「批量编辑」一次保存多条规则使用；同样走持久化失败不更新内存的守卫。
     */
    suspend fun replaceAll(text: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (!loaded) {
                loadLocked()
                loaded = true
            }
            val list = text.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && it != "@" }
                .distinct()
            persist(list)
        }
    }

    fun isDisliked(music: MusicInfo): Boolean {
        val name = music.name
        val singer = music.singer
        return _rules.value.any { matches(it, name, singer) }
    }

    private fun persist(list: List<String>) {
        val encoded = json.encodeToString(list)
        // 临时名带 UUID：与 AppDatabase 一致，避免并发写共用固定 .tmp 互相覆盖出残缺 JSON。
        val tmp = java.io.File(file.parentFile, "${file.name}.${java.util.UUID.randomUUID()}.tmp")
        val written = runCatching {
            tmp.writeText(encoded)
            if (!tmp.renameTo(file)) file.writeText(encoded)
            true
        }.getOrDefault(false)
        runCatching { if (tmp.exists()) tmp.delete() }
        // 仅在落盘成功后更新内存：旧写法先赋 _rules.value 再吞掉写盘异常，
        // 会造成「界面显示已保存、重启后规则丢失」的内存/磁盘不一致。
        if (written) _rules.value = list
    }

    private fun matches(rule: String, name: String, singer: String): Boolean {
        // 对齐原版 utils/dislikeManage.ts + store/dislikeList/action.ts：
        // 1. 规则与歌曲名/歌手统一转小写后比较，否则英文歌名「Hello」与规则「hello」漏判；
        // 2. 原版把歌曲名/歌手中的 '@' 全部替换为 '#' 再与规则集匹配（'@' 是规则分隔符，
        //    '#' 是字面 '@' 的别名，见 config/constant.ts SPLIT_CHAR.DISLIKE_NAME_ALIAS）。
        //    移植版此前漏掉这层归一化，导致含 '@' 的歌名/歌手（如「A@B」）即便按官方提示
        //    写成「A#B」也无法命中；这里补上等价归一化，纯匹配逻辑、不改规则存储格式。
        val r = rule.lowercase()
        val n = name.replace('@', '#').lowercase().trim()
        val s = singer.replace('@', '#').lowercase().trim()
        val sep = r.indexOf('@')
        return when {
            sep < 0 -> n == r
            sep == 0 -> s == r.substring(1)
            else -> n == r.substring(0, sep) && s == r.substring(sep + 1)
        }
    }
}
