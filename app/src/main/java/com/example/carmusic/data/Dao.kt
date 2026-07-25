package com.example.carmusic.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao interface MusicDao {
    @Query("SELECT * FROM songs ORDER BY title") fun songs(): Flow<List<SongEntity>>
    @Query("SELECT * FROM songs WHERE lastPlayedAt > 0 ORDER BY lastPlayedAt DESC LIMIT 50") fun recent(): Flow<List<SongEntity>>
    @Query("SELECT * FROM songs WHERE isFavorite = 1 ORDER BY title") fun favorites(): Flow<List<SongEntity>>
    @Query("SELECT * FROM songs WHERE uri = :uri") suspend fun song(uri: String): SongEntity?
    @Upsert suspend fun upsertAll(songs: List<SongEntity>)
    @Query("UPDATE songs SET isFavorite = :favorite WHERE uri = :uri") suspend fun favorite(uri: String, favorite: Boolean)
    @Query("UPDATE songs SET lastPlayedAt = :time WHERE uri = :uri") suspend fun markPlayed(uri: String, time: Long)
}

@Dao interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY name") fun playlists(): Flow<List<PlaylistEntity>>
    @Insert suspend fun create(entity: PlaylistEntity): Long
    @Update suspend fun update(entity: PlaylistEntity)
    @Delete suspend fun delete(entity: PlaylistEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addSong(entity: PlaylistSongEntity)
    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songUri = :songUri") suspend fun removeSong(playlistId: Long, songUri: String)
    @Query("SELECT s.* FROM songs s JOIN playlist_songs ps ON s.uri = ps.songUri WHERE ps.playlistId = :playlistId ORDER BY ps.position") fun playlistSongs(playlistId: Long): Flow<List<SongEntity>>
}

@Dao interface SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 1") fun settings(): Flow<SettingsEntity?>
    @Query("SELECT * FROM settings WHERE id = 1") suspend fun get(): SettingsEntity?
    @Upsert suspend fun save(settings: SettingsEntity)
}
