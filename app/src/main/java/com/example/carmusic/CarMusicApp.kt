package com.example.carmusic

import android.app.Application
import androidx.room.Room
import com.example.carmusic.data.AppDatabase
import com.example.carmusic.data.MusicRepository

class CarMusicApp : Application() {
    val database by lazy { Room.databaseBuilder(this, AppDatabase::class.java, "car-music.db").build() }
    val repository by lazy { MusicRepository(this, database.musicDao(), database.playlistDao(), database.settingsDao()) }
}
