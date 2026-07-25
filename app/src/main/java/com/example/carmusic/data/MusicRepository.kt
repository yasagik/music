package com.example.carmusic.data

import android.content.Context
import com.example.carmusic.scanner.LocalMusicScanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class MusicRepository(private val context: Context, private val musicDao: MusicDao, val playlistDao: PlaylistDao, private val settingsDao: SettingsDao) {
    val songs: Flow<List<SongEntity>> = musicDao.songs()
    val recent: Flow<List<SongEntity>> = musicDao.recent()
    val favorites: Flow<List<SongEntity>> = musicDao.favorites()
    val playlists: Flow<List<PlaylistEntity>> = playlistDao.playlists()
    val settings: Flow<SettingsEntity?> = settingsDao.settings()

    suspend fun scanLibrary() = withContext(Dispatchers.IO) { musicDao.upsertAll(LocalMusicScanner(context).scan()) }
    suspend fun toggleFavorite(song: SongEntity) = musicDao.favorite(song.uri, !song.isFavorite)
    suspend fun markPlayed(uri: String) = musicDao.markPlayed(uri, System.currentTimeMillis())
    suspend fun createPlaylist(name: String) = playlistDao.create(PlaylistEntity(name = name))
    suspend fun updateSettings(settings: SettingsEntity) = settingsDao.save(settings)
    suspend fun effectiveSettings() = settingsDao.get() ?: SettingsEntity().also { settingsDao.save(it) }
    suspend fun smartQueue(current: SongEntity?, library: List<SongEntity>): List<SongEntity> {
        if (library.size <= 2) return library.shuffled()
        return library.filter { it.uri != current?.uri }.shuffled().let { if (current == null) it else listOf(current) + it }
    }
    suspend fun restoreQueue(): List<SongEntity> {
        val settings = effectiveSettings(); val all = songs.first().associateBy { it.uri }
        return settings.currentQueue.split('|').mapNotNull { all[it] }
    }
}
