package com.glasstone.offline

import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

private data class Track(val id: Long, val title: String, val artist: String, val uri: Uri, val album: String)
private val ink = Color(0xFF090B14)
private val panel = Color(0xFF171B2B)
private val violet = Color(0xFF9C83FF)

class MainActivity : ComponentActivity() {
    private var player: ExoPlayer? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
        setContent { GlassToneApp() }
    }
    @Composable private fun GlassToneApp() {
        var tracks by remember { mutableStateOf(emptyList<Track>()) }
        var selected by remember { mutableStateOf<Track?>(null) }
        var tab by remember { mutableStateOf("Home") }
        var query by remember { mutableStateOf("") }
        var liked by remember { mutableStateOf(setOf<Long>()) }
        var hasPermission by remember { mutableStateOf(false) }
        val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            hasPermission = granted
            if (granted) tracks = scanTracks()
        }
        LaunchedEffect(Unit) {
            hasPermission = ContextCompat.checkSelfPermission(this@MainActivity, permission) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) tracks = scanTracks()
        }
        MaterialTheme(colorScheme = darkColorScheme(background = ink, surface = panel, primary = violet)) {
            Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF17152D), ink, Color(0xFF080A10)))).padding(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("GLASSTONE", color = violet, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                        Text(when(tab) { "Library" -> "Your Library"; "Search" -> "Find music"; "Liked" -> "Liked Songs"; else -> "Your sound. Offline." }, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { if (hasPermission) tracks = scanTracks() else launcher.launch(permission) }) { Icon(Icons.Default.Refresh, null, tint = Color.White) }
                }
                Spacer(Modifier.height(18.dp))
                if (!hasPermission) {
                    Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(24.dp)) {
                        Column(Modifier.padding(22.dp)) {
                            Text("Your music stays yours", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("Allow audio access to scan songs stored on this device. GlassTone does not stream, download, or include demo tracks.", color = Color.LightGray)
                            Spacer(Modifier.height(14.dp))
                            Button(onClick = { launcher.launch(permission) }) { Text("Scan device music") }
                        }
                    }
                } else {
                    if (tab == "Search") OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Songs, artists, albums") }, singleLine = true)
                    if (tab == "Home") {
                        Card(colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(20.dp)) {
                                Text("YOUR DEVICE. YOUR MUSIC.", color = violet, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("Listen without limits.", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                Text("${tracks.size} local tracks found", color = Color.LightGray)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { tracks.firstOrNull()?.let { play(it, tracks); selected = it } }, enabled = tracks.isNotEmpty()) { Icon(Icons.Default.PlayArrow, null); Text("  Play all") }
                            }
                        }
                    }
                    val visible = when(tab) { "Liked" -> tracks.filter { it.id in liked }; "Search" -> tracks.filter { (it.title + it.artist + it.album).contains(query, true) }; else -> tracks }
                    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if(tab == "Liked") "FAVOURITES" else "ON THIS DEVICE", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Text("${visible.size} tracks", color = violet, fontSize = 12.sp)
                    }
                    if (visible.isEmpty()) Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(if(tracks.isEmpty()) "No audio files found yet." else "No matching songs.", color = Color.LightGray)
                    } else LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(visible, key = { it.id }) { track ->
                            Row(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(16.dp)).clickable { selected = track; play(track, tracks) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(44.dp).background(Color(0xFF30284F), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.MusicNote, null, tint = violet) }
                                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    Text(track.artist, color = Color.LightGray, fontSize = 12.sp, maxLines = 1)
                                }
                                IconButton(onClick = { liked = if(track.id in liked) liked - track.id else liked + track.id }) {
                                    Icon(if(track.id in liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if(track.id in liked) violet else Color.LightGray)
                                }
                            }
                        }
                    }
                }
                selected?.let { track ->
                    Row(Modifier.fillMaxWidth().background(Color(0xFF27233E), RoundedCornerShape(18.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(track.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(track.artist, color = Color.LightGray, fontSize = 11.sp, maxLines = 1)
                        }
                        IconButton(onClick = { player?.let { if(it.isPlaying) it.pause() else it.play() } }) { Icon(if(player?.isPlaying == true) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Color.White) }
                        IconButton(onClick = { player?.seekToNextMediaItem() }) { Icon(Icons.Default.SkipNext, null, tint = Color.White) }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("Home" to Icons.Default.Home, "Search" to Icons.Default.Search, "Library" to Icons.Default.LibraryMusic, "Liked" to Icons.Default.Favorite).forEach { (name, icon) ->
                        Column(Modifier.clickable { tab = name }.padding(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(icon, null, tint = if(tab == name) violet else Color.Gray)
                            Text(name, color = if(tab == name) violet else Color.Gray, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
    private fun scanTracks(): List<Track> {
        val list = mutableListOf<Track>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST, MediaStore.Audio.Media.ALBUM)
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        contentResolver.query(collection, projection, selection, null, "${MediaStore.Audio.Media.TITLE} ASC")?.use { c ->
            val id = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val title = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artist = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val album = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            while(c.moveToNext()) {
                val songId = c.getLong(id)
                list += Track(songId, c.getString(title) ?: "Unknown title", c.getString(artist) ?: "Unknown artist", ContentUris.withAppendedId(collection, songId), c.getString(album) ?: "")
            }
        }
        return list
    }
    private fun play(track: Track, tracks: List<Track>) {
        val p = player ?: return
        p.setMediaItems(tracks.map { MediaItem.fromUri(it.uri) }, tracks.indexOfFirst { it.id == track.id }, 0L)
        p.prepare()
        p.play()
    }
    override fun onDestroy() { player?.release(); player = null; super.onDestroy() }
}
