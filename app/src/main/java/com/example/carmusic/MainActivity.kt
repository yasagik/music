package com.example.carmusic

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carmusic.data.PlayMode
import com.example.carmusic.data.SongEntity
import com.example.carmusic.ui.theme.CarMusicTheme
import com.example.carmusic.viewmodel.MusicViewModel

class MainActivity : ComponentActivity() {
    private val vm: MusicViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val permissions = buildList { add(if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE); if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS) }
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { vm.scan() }.launch(permissions.toTypedArray())
        setContent { CarMusicTheme { CarMusicAppUi(vm) } }
    }
}

@Composable fun CarMusicAppUi(vm: MusicViewModel) {
    var tab by remember { mutableIntStateOf(0) }
    Scaffold(bottomBar = { NavigationBar { listOf("播放" to Icons.Default.PlayArrow, "音乐库" to Icons.Default.LibraryMusic, "歌单" to Icons.Default.QueueMusic, "设置" to Icons.Default.Settings).forEachIndexed { i, item -> NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(item.second, null) }, label = { Text(item.first) }) } } }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) { when (tab) { 0 -> PlayerScreen(vm); 1 -> LibraryScreen(vm); 2 -> PlaylistsScreen(vm); else -> SettingsScreen(vm) } }
    }
}

@Composable fun PlayerScreen(vm: MusicViewModel) {
    val now by vm.nowPlaying.collectAsState(); val recent by vm.recent.collectAsState(); val mode by vm.mode.collectAsState()
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceEvenly) {
        Surface(Modifier.size(260.dp), color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.extraLarge) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Album, null, Modifier.size(120.dp)) } }
        Text(now?.title ?: "准备继续播放", fontSize = 30.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(now?.artist ?: "连接车载蓝牙后可使用方向盘控制", fontSize = 20.sp)
        LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth().height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(26.dp), verticalAlignment = Alignment.CenterVertically) {
            LargeIconButton(Icons.Default.SkipPrevious) { vm.previous() }
            FilledIconButton(onClick = { if (now == null) recent.firstOrNull()?.let { vm.play(it) } else vm.togglePlay() }, modifier = Modifier.size(88.dp)) { Icon(Icons.Default.PlayArrow, null, Modifier.size(54.dp)) }
            LargeIconButton(Icons.Default.SkipNext) { vm.next() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { Button(onClick = { recent.firstOrNull()?.let { vm.play(it) } }) { Text("一键继续播放", fontSize = 18.sp) }; OutlinedButton(onClick = vm::cycleMode) { Text(if (mode == PlayMode.SHUFFLE) "随机" else if (mode == PlayMode.REPEAT_ONE) "单曲" else "顺序") } }
    }
}

@Composable fun LargeIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) = FilledTonalIconButton(onClick = onClick, modifier = Modifier.size(72.dp)) { Icon(icon, null, Modifier.size(42.dp)) }

@Composable fun LibraryScreen(vm: MusicViewModel) { val songs by vm.songs.collectAsState(); SongList(songs) { vm.play(it, songs) } }
@Composable fun SongList(songs: List<SongEntity>, onClick: (SongEntity) -> Unit) = LazyColumn(Modifier.fillMaxSize().padding(12.dp)) { items(songs) { song -> ListItem(headlineContent = { Text(song.title, fontSize = 20.sp, maxLines = 1) }, supportingContent = { Text("${song.artist} · ${song.album}") }, leadingContent = { Icon(Icons.Default.MusicNote, null) }, modifier = Modifier.clickable { onClick(song) }.padding(vertical = 6.dp)) } }
@Composable fun PlaylistsScreen(vm: MusicViewModel) { val playlists by vm.playlists.collectAsState(); var name by remember { mutableStateOf("") }; Column(Modifier.padding(16.dp)) { Row { OutlinedTextField(name, { name = it }, Modifier.weight(1f), label = { Text("新歌单") }); Button(onClick = { if (name.isNotBlank()) { vm.createPlaylist(name); name = "" } }, modifier = Modifier.padding(start = 8.dp)) { Text("创建") } }; playlists.forEach { ListItem(headlineContent = { Text(it.name, fontSize = 22.sp) }, leadingContent = { Icon(Icons.Default.QueueMusic, null) }) } } }
@Composable fun SettingsScreen(vm: MusicViewModel) = Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) { Text("设置", fontSize = 30.sp, fontWeight = FontWeight.Bold); Button(onClick = { vm.scan() }, modifier = Modifier.fillMaxWidth().height(64.dp)) { Text("扫描音乐", fontSize = 20.sp) }; Text("默认深色主题 · 蓝牙重连可恢复 · 本地播放无联网功能") }
