package com.lingxu.music.core.repository

import com.lingxu.music.LxApp
import com.lingxu.music.core.db.AppDatabase
import com.lingxu.music.core.db.Playlist
import com.lingxu.music.core.db.PlaylistMusic
import com.lingxu.music.core.model.MusicInfo
import com.lingxu.music.core.model.SongListInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * 我的列表仓库：对应原版「我的列表」（utils/data.ts 的 @user_list + @list__{id}）。
 * - 本地列表：纯用户创建，存在本 JSON 文件
 * - 在线列表：收藏平台歌单/榜单得到，带 source + sourceListId，可同步远端内容
 */
class MyListsRepository(private val db: AppDatabase) {

    private val _lists = MutableStateFlow<List<Playlist>>(emptyList())
    val lists: StateFlow<List<Playlist>> = _lists.asStateFlow()

    /** 当前激活列表 id（对应原版 list_prev_select_id） */
    private val _activeListId = MutableStateFlow(LOVE_ID)
    val activeListId: StateFlow<String> = _activeListId.asStateFlow()

    private val mutex = Mutex()
    private var loaded = false

    private suspend fun ensureLoaded() {
        if (!loaded) {
            _lists.value = db.loadPlaylists()
            loaded = true
        }
    }

    suspend fun load(): List<Playlist> = mutex.withLock {
        ensureLoaded()
        _lists.value
    }

    /** 外部（如备份恢复）改动后强制重读：否则下一次写操作会 upsert 旧列表并删掉刚恢复的列表 */
    suspend fun reload(): List<Playlist> = mutex.withLock {
        _lists.value = db.loadPlaylists()
        loaded = true
        _lists.value
    }

    fun setActiveList(id: String) {
        _activeListId.value = id
    }


    /** 新建列表（对应原版 createUserList） */
    suspend fun create(name: String): Playlist = mutex.withLock {
        ensureLoaded()
        // 加随机后缀：仅用毫秒时间戳时，同毫秒连续新建两个歌单会撞 id，后者覆盖前者导致歌单静默丢失
        // （与 collectSongList / collectBoard 两处保持一致的 id 生成策略）
        val list = Playlist(id = "userlist_${System.currentTimeMillis()}_${(0..999).random()}", name = name, createTime = System.currentTimeMillis())
        persist(_lists.value + list)
        list
    }

    /** 重命名（对应原版 updateUserList） */
    suspend fun rename(id: String, name: String) = mutex.withLock {
        ensureLoaded()
        persist(_lists.value.map { if (it.id == id) it.copy(name = name, locationUpdateTime = System.currentTimeMillis()) else it })
    }

    /** 删除列表（对应原版 removeUserList） */
    suspend fun remove(id: String) = mutex.withLock {
        ensureLoaded()
        persist(_lists.value.filterNot { it.id == id })
        db.deletePlaylistMusics(id)
        if (_activeListId.value == id) _activeListId.value = LOVE_ID
        Unit
    }

    /** 列表排序（对应原版 updateUserListPosition） */
    suspend fun move(id: String, position: Int) = mutex.withLock {
        ensureLoaded()
        val current = _lists.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index < 0) return@withLock
        val item = current.removeAt(index)
        current.add(position.coerceIn(0, current.size), item.copy(locationUpdateTime = System.currentTimeMillis()))
        persist(current)
    }

    /** 收藏平台歌单到「我的列表」（对应原版 collectList） */
    suspend fun collectSongList(info: SongListInfo): Playlist = mutex.withLock {
        ensureLoaded()
        val existing = _lists.value.firstOrNull { it.sourceListId == info.id && it.source == info.source }
        if (existing != null) return@withLock existing
        val list = Playlist(
            // 加随机后缀：仅用毫秒时间戳时，同毫秒连续创建/收藏会撞 id，后者覆盖前者导致列表丢失
            id = "userlist_${System.currentTimeMillis()}_${(0..999).random()}",
            name = info.name,
            createTime = System.currentTimeMillis(),
            source = info.source,
            sourceListId = info.id,
            locationUpdateTime = System.currentTimeMillis(),
        )
        persist(_lists.value + list)
        list
    }

    /** 收藏榜单到「我的列表」（对应原版 board__ 前缀约定） */
    suspend fun collectBoard(source: String, bangId: String, name: String): Playlist = mutex.withLock {
        ensureLoaded()
        val sourceListId = "board__${source}__$bangId"
        val existing = _lists.value.firstOrNull { it.sourceListId == sourceListId }
        if (existing != null) return@withLock existing
        val list = Playlist(
            // 加随机后缀：仅用毫秒时间戳时，同毫秒连续创建/收藏会撞 id，后者覆盖前者导致列表丢失
            id = "userlist_${System.currentTimeMillis()}_${(0..999).random()}",
            name = name,
            createTime = System.currentTimeMillis(),
            source = source,
            sourceListId = sourceListId,
            locationUpdateTime = System.currentTimeMillis(),
        )
        persist(_lists.value + list)
        list
    }

    /**
     * 拉取在线列表（或榜单）的全部歌曲，按 SDK 返回的 maxPage 翻页。
     *
     * 各源行为差异很大：wy/kg 的 getListDetail 一次返回整张歌单（maxPage=1），
     * tx 的 getListDetail 第 2 个参数是 tryNum 而不是页码（翻到第 3 页必然报错），
     * 所以必须由 SDK 的分页信息决定翻多少页，不能按固定次数或返回条数猜。
     */
    suspend fun pullOnlineMusics(
        source: String,
        sourceListId: String,
        onProgress: (Int) -> Unit = {},
    ): List<MusicInfo> {
        val collected = mutableListOf<MusicInfo>()
        // id 集合只在追加时查一次（O(1)），替代 per-item 线性扫 collected（原 O(N²)，
        // 大歌单翻页到上万首时会明显卡顿）；同时去掉批次内部的重复 id。
        val seenIds = HashSet<String>()
        var page = 1
        var maxPage = 1
        while (page <= maxPage.coerceAtMost(500)) {
            val (list, pageMax) = if (sourceListId.startsWith("board__")) {
                val bangId = sourceListId.removePrefix("board__").substringAfter("__", "")
                val bd = LxApp.app.musicRepository.getBoardList(source, bangId, page)
                bd.list to bd.maxPage
            } else {
                val sd = LxApp.app.musicRepository.getSongListDetail(source, sourceListId, page)
                sd.list to sd.maxPage
            }
            if (page == 1) maxPage = pageMax.coerceAtLeast(1)
            if (list.isEmpty()) break
            list.forEach { m -> if (seenIds.add(m.id)) collected += m }
            onProgress(collected.size)
            page += 1
        }
        return collected
    }

    /** 收藏后立刻同步内容：否则收藏完打开是空列表，还要用户自己点「同步到最新」 */
    suspend fun syncOnlineList(list: Playlist, onProgress: (Int) -> Unit = {}): Int {
        val source = list.source ?: return 0
        val sourceListId = list.sourceListId ?: return 0
        val musics = pullOnlineMusics(source, sourceListId, onProgress)
        return overwriteOnlineMusics(list.id, musics)
    }

    suspend fun getMusics(listId: String): List<MusicInfo> =
        db.getPlaylistMusics(listId).sortedBy { it.sort }.map { it.music }

    /**
     * 覆盖写入在线列表的同步结果并刷新更新时间（对应原版 core/syncSourceList.ts）
     */
    /**
     * 覆盖写入在线列表的同步结果并刷新更新时间（对应原版 core/syncSourceList.ts）。
     *
     * 允许写入空结果：平台侧把歌单清空/删除时同步完成却留着旧歌，比误清空更糟；
     * 「请求失败」由异常路径承担，不需要再用空守卫去防。
     */
    suspend fun overwriteOnlineMusics(listId: String, musics: List<MusicInfo>): Int = mutex.withLock {
        val filtered = ListTransfer.filterMusicList(musics)
        ensureLoaded()
        val existingById = db.getPlaylistMusics(listId).associateBy { it.id }
        val items = filtered.mapIndexed { index, music ->
            val old = existingById[music.id]
            if (old != null) old.copy(sort = index, listId = listId) else PlaylistMusic(id = music.id, music = music, sort = index, listId = listId)
        }
        db.savePlaylistMusics(listId, items)
        // 歌曲 id 列表与同步时间合并为一次内存更新 + 一次落盘（原先 saveMusicsLocked + persist
        // 各写一遍 playlist.json，同步一个大列表会产生约 2N 次全文件写盘）
        persist(_lists.value.map {
            if (it.id == listId) it.copy(musics = filtered.map { m -> m.id }, locationUpdateTime = System.currentTimeMillis())
            else it
        })
        // 返回实际写入的条数（过滤后），避免进度/提示大于真实写入数
        filtered.size
    }

    suspend fun saveMusics(listId: String, musics: List<MusicInfo>) = mutex.withLock {
        saveMusicsLocked(listId, musics)
    }

    /** 不带锁的实现：调用方必须已持有 mutex（Mutex 不可重入） */
    private suspend fun saveMusicsLocked(listId: String, musics: List<MusicInfo>) {
        ensureLoaded()
        val existingById = db.getPlaylistMusics(listId).associateBy { it.id }
        val items = musics.mapIndexed { index, music ->
            val old = existingById[music.id]
            if (old != null) old.copy(sort = index, listId = listId) else PlaylistMusic(id = music.id, music = music, sort = index, listId = listId)
        }
        db.savePlaylistMusics(listId, items)
        persist(_lists.value.map { if (it.id == listId) it.copy(musics = musics.map { it.id }) else it })
    }

    /** 追加歌曲（'top' 置顶，否则追加到末尾；按 id 去重，对应原版 listMusicAdd） */
    suspend fun addMusics(listId: String, musics: List<MusicInfo>, location: String = "bottom") = mutex.withLock {
        ensureLoaded()
        val current = getMusics(listId).toMutableList()
        val existingIds = current.map { it.id }.toSet()
        val fresh = musics.filterNot { it.id in existingIds }
        if (location == "top") current.addAll(0, fresh) else current.addAll(fresh)
        saveMusicsLocked(listId, current)
    }

    suspend fun removeMusics(listId: String, ids: List<String>) = mutex.withLock {
        ensureLoaded()
        val next = getMusics(listId).filterNot { it.id in ids }
        saveMusicsLocked(listId, next)
    }

    suspend fun clearMusics(listId: String) = mutex.withLock {
        ensureLoaded()
        saveMusicsLocked(listId, emptyList())
    }

    /** 列表内歌曲移动位置（对应原版 updateListMusicPosition） */
    suspend fun moveMusic(listId: String, id: String, position: Int) = mutex.withLock {
        ensureLoaded()
        val current = getMusics(listId).toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index < 0) return@withLock
        val item = current.removeAt(index)
        current.add(position.coerceIn(0, current.size), item)
        saveMusicsLocked(listId, current)
    }

    /**
     * 多选批量调整位置（对应原版 src/screens/Home/Views/Mylist/MusicList/listAction.ts:43-51
     * handleUpdateMusicPosition 的 updateListMusicPosition(listId, position, ids)）。
     * 按列表原有相对顺序抽出所选歌曲，一次性插入到目标位置并只落盘一次，避免逐首移动打乱顺序或反复写盘。
     */
    suspend fun moveMusics(listId: String, ids: Set<String>, position: Int) = mutex.withLock {
        ensureLoaded()
        val current = getMusics(listId)
        val picked = current.filter { it.id in ids }
        if (picked.isEmpty()) return@withLock
        val remaining = current.filterNot { it.id in ids }.toMutableList()
        remaining.addAll(position.coerceIn(0, remaining.size), picked)
        saveMusicsLocked(listId, remaining)
    }

    private suspend fun persist(list: List<Playlist>) {
        _lists.value = list
        // 批量覆盖一次落盘：原先逐条 upsertPlaylist 每次都全量重写 playlist.json，
        // N 个列表 = N 次写盘；replacePlaylists 一次写完并同步数据库内存缓存。
        db.replacePlaylists(list)
    }

    companion object {
        /** 固定列表 id，对齐原版 LIST_IDS */
        const val LOVE_ID = "love"
        const val DEFAULT_ID = "default"
    }
}
