package com.example.carmusic.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PlayMode { SEQUENTIAL, SHUFFLE, REPEAT_ONE }

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val uri: String,
    val title: String,
    val artist: String,
    val album: String,
    val artworkUri: String?,
    val durationMs: Long,
    val lastPlayedAt: Long = 0,
    val isFavorite: Boolean = false
)

@Entity(tableName = "playlists")
data class PlaylistEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String)

@Entity(tableName = "playlist_songs", primaryKeys = ["playlistId", "songUri"])
data class PlaylistSongEntity(val playlistId: Long, val songUri: String, val position: Int)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val defaultMode: PlayMode = PlayMode.SEQUENTIAL,
    val autoPlayOnStart: Boolean = false,
    val resumeOnBluetooth: Boolean = true,
    val darkMode: Boolean = true,
    val currentQueue: String = "",
    val currentIndex: Int = 0,
    val currentSongUri: String? = null
)
