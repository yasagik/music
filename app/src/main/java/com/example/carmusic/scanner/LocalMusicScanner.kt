package com.example.carmusic.scanner

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import com.example.carmusic.data.SongEntity

class LocalMusicScanner(private val context: Context) {
    fun scan(): List<SongEntity> {
        val collection = if (Build.VERSION.SDK_INT >= 29) MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL) else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST, MediaStore.Audio.Media.ALBUM, MediaStore.Audio.Media.DURATION, MediaStore.Audio.Media.MIME_TYPE)
        val types = arrayOf("audio/mpeg", "audio/flac", "audio/wav", "audio/aac", "audio/mp4")
        val selection = "${MediaStore.Audio.Media.IS_MUSIC}=1 AND ${MediaStore.Audio.Media.MIME_TYPE} IN (${types.joinToString { "?" }})"
        return context.contentResolver.query(collection, projection, selection, types, "${MediaStore.Audio.Media.TITLE} ASC")?.use { c ->
            val id = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID); val title = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artist = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST); val album = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM); val duration = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            buildList { while (c.moveToNext()) { val uri = ContentUris.withAppendedId(collection, c.getLong(id)).toString(); add(SongEntity(uri, c.getString(title) ?: "Unknown", c.getString(artist) ?: "Unknown Artist", c.getString(album) ?: "Unknown Album", null, c.getLong(duration))) } }
        } ?: emptyList()
    }
}
