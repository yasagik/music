package com.example.carmusic.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.carmusic.CarMusicApp
import com.example.carmusic.data.PlayMode
import com.example.carmusic.data.SongEntity
import com.example.carmusic.playback.MusicPlaybackService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch

class MusicViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as CarMusicApp).repository
    val songs = repo.songs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val recent = repo.recent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val favorites = repo.favorites.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val playlists = repo.playlists.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _mode = MutableStateFlow(PlayMode.SEQUENTIAL); val mode = _mode.asStateFlow()
    private val _nowPlaying = MutableStateFlow<SongEntity?>(null); val nowPlaying = _nowPlaying.asStateFlow()
    private var controller: MediaController? = null

    init { viewModelScope.launch { repo.scanLibrary(); val token = SessionToken(app, android.content.ComponentName(app, MusicPlaybackService::class.java)); controller = MediaController.Builder(app, token).buildAsync().await() } }
    fun scan() = viewModelScope.launch { repo.scanLibrary() }
    fun play(song: SongEntity, queue: List<SongEntity> = songs.value) = viewModelScope.launch {
        _nowPlaying.value = song; repo.markPlayed(song.uri)
        val ordered = if (_mode.value == PlayMode.SHUFFLE) repo.smartQueue(song, queue) else queue
        controller?.setMediaItems(ordered.map { MediaItem.fromUri(it.uri) }, ordered.indexOfFirst { it.uri == song.uri }.coerceAtLeast(0), 0)
        controller?.prepare(); controller?.play()
        repo.updateSettings(repo.effectiveSettings().copy(currentQueue = ordered.joinToString("|") { it.uri }, currentSongUri = song.uri, currentIndex = ordered.indexOf(song), defaultMode = _mode.value))
    }
    fun togglePlay() { controller?.let { if (it.isPlaying) it.pause() else it.play() } }
    fun next() { controller?.seekToNextMediaItem() }
    fun previous() { controller?.seekToPreviousMediaItem() }
    fun cycleMode() { _mode.value = PlayMode.entries[(_mode.value.ordinal + 1) % PlayMode.entries.size]; controller?.repeatMode = if (_mode.value == PlayMode.REPEAT_ONE) androidx.media3.common.Player.REPEAT_MODE_ONE else androidx.media3.common.Player.REPEAT_MODE_OFF }
    fun favorite() = _nowPlaying.value?.let { viewModelScope.launch { repo.toggleFavorite(it) } }
    fun createPlaylist(name: String) = viewModelScope.launch { repo.createPlaylist(name) }
    override fun onCleared() { controller?.release() }
}
