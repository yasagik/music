package com.example.carmusic.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter fun toMode(value: String) = PlayMode.valueOf(value)
    @TypeConverter fun fromMode(mode: PlayMode) = mode.name
}

@Database(entities = [SongEntity::class, PlaylistEntity::class, PlaylistSongEntity::class, SettingsEntity::class], version = 1)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun musicDao(): MusicDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun settingsDao(): SettingsDao
}
