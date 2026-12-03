package com.glasstone.offline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val API = "https://glasstone-api-rsak0730-cmyk.vercel.app/api"
private val night = Color(0xFF090B12)
private val glass = Color(0xAA252735)
private val lavender = Color(0xFFC2A8FF)
private data class Track(val id: String, val title: String, val artist: String, val artwork: String, val duration: Long)

private suspend fun requestTracks(path: String): List<Track> = withContext(Dispatchers.IO) {
    val connection = (URL("$API/$path").openConnection() as HttpURLConnection).apply {
        connectTimeout = 12000
        readTimeout = 12000
        requestMethod = "GET"
        setRequestProperty("Accept", "application/json")
    }
    try {
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val data = JSONObject(body).optJSONArray("data") ?: return@withContext emptyList()
        buildList {
            for (i in 0 until data.length()) {
                val item = data.optJSONObject(i) ?: continue
                val user = item.optJSONObject("user")
                val artworkObj = item.optJSONObject("artwork")
                val artwork = artworkObj?.optString("150x150", "")?.takeIf { it.isNotBlank() }
                    ?: artworkObj?.optString("480x480", "")?.takeIf { it.isNotBlank() }.orEmpty()
                val id = item.optString("id")
                if (id.isNotBlank() && id != "null") add(
                    Track(id, item.optString("title", "Untitled"), user?.optString("name", "Unknown artist") ?: "Unknown artist", artwork, item.optLong("duration", 0L))
                )
            }
        }
    } finally { connection.disconnect() }
}

class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
        setContent { GlassToneOnline(player) }
    }
    override fun onDestroy() { player.release(); super.onDestroy() }
}

@Composable
private fun GlassToneOnline(player: ExoPlayer) {
    var tab by remember { mutableStateOf("Home") }
    var search by remember { mutableStateOf("") }
    var tracks by remember { mutableStateOf(emptyList<Track>()) }
    var results by remember { mutableStateOf(emptyList<Track>()) }
    var liked by remember { mutableStateOf(setOf<String>()) }
    var recent by remember { mutableStateOf(emptyList<Track>()) }
    var current by remember { mutableStateOf<Track?>(null) }
    var playing by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        try { tracks = requestTracks("catalog?kind=trending&limit=24") }
        catch (_: Exception) { error = "Music service is temporarily unavailable." }
        loading = false
    }
    LaunchedEffect(search, tab) {
        if (tab == "Search" && search.isNotBlank()) {
            delay(350)
            try { results = requestTracks("catalog?kind=search&q=${java.net.URLEncoder.encode(search, "UTF-8")}&limit=30") }
            catch (_: Exception) { results = emptyList() }
        } else if (tab == "Search") results = emptyList()
    }
    LaunchedEffect(player) {
        while (true) {
            playing = player.isPlaying
            position = player.currentPosition.coerceAtLeast(0L)
            duration = player.duration.takeIf { it > 0 } ?: 0L
            delay(500)
        }
    }

    fun play(track: Track, queue: List<Track>) {
        val index = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        player.setMediaItems(queue.map { MediaItem.fromUri("$API/stream?id=${it.id}") }, index, 0L)
        player.prepare()
        player.play()
        current = track
        recent = (listOf(track) + recent.filterNot { it.id == track.id }).take(12)
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = lavender, background = night, surface = glass)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF292638), Color(0xFF10131B), night)))) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Good evening,", color = Color(0xFFCAC7D5), fontSize = 18.sp)
                        Text("Music lover", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text("GLASSTONE", color = lavender, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    }
                    IconButton(onClick = { loading = true; error = null }) { Icon(Icons.Default.NotificationsNone, null, tint = Color.White) }
                    Box(Modifier.size(46.dp).clip(CircleShape).background(Brush.linearGradient(listOf(lavender, Color(0xFF54436F)))), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, null, tint = Color.White)
                    }
                }

                when (tab) {
                    "Search" -> {
                        OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), placeholder = { Text("Artists, tracks, moods") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, shape = RoundedCornerShape(24.dp))
                        Spacer(Modifier.height(12.dp))
                        TrackList(if (search.isBlank()) emptyList() else results, liked, { liked = if (it.id in liked) liked - it.id else liked + it.id }, { play(it, results) })
                    }
                    "Library" -> {
                        Text("Your Library", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        TrackList(recent + tracks.filter { it.id in liked }, liked, { liked = if (it.id in liked) liked - it.id else liked + it.id }, { play(it, tracks) })
                    }
                    "Premium" -> {
                        Text("GlassTone Premium", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("A future home for optional membership features. Streaming remains free for tracks made available by the provider.", color = Color.LightGray, fontSize = 15.sp)
                    }
                    else -> {
                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(20.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                            item {
                                Box(Modifier.fillMaxWidth().height(285.dp).clip(RoundedCornerShape(34.dp))) {
                                    val hero = tracks.firstOrNull()
                                    if (hero?.artwork?.isNotBlank() == true) AsyncImage(hero.artwork, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x22000000), Color(0xDD080A12)))))
                                    Column(Modifier.align(Alignment.BottomStart).padding(24.dp)) {
                                        Text("MADE FOR YOU", color = lavender, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                        Text("Daily Mix", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                                        Text("Fresh sounds from the open music community.", color = Color.White.copy(alpha = .8f), fontSize = 14.sp)
                                        Spacer(Modifier.height(14.dp))
                                        Button(onClick = { hero?.let { play(it, tracks) } }, shape = RoundedCornerShape(30.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xBBFFFFFF), contentColor = night), enabled = hero != null) {
                                            Icon(Icons.Default.PlayArrow, null); Text("  Play Mix")
                                        }
                                    }
                                }
                            }
                            item { SectionTitle("Recently Played", "See all") }
                            item {
                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    (recent.ifEmpty { tracks.take(8) }).forEach { track ->
                                        Column(Modifier.width(142.dp).clickable { play(track, tracks) }) {
                                            Artwork(track, Modifier.size(142.dp))
                                            Spacer(Modifier.height(8.dp))
                                            Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Text("Track", color = Color.LightGray, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                            item { SectionTitle("For You", "Explore") }
                            items(tracks.take(15), key = { it.id }) { track ->
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(glass).clickable { play(track, tracks) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Artwork(track, Modifier.size(64.dp))
                                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                        Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(track.artist, color = Color.LightGray, fontSize = 12.sp, maxLines = 1)
                                    }
                                    IconButton(onClick = { liked = if (track.id in liked) liked - track.id else liked + track.id }) {
                                        Icon(if (track.id in liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (track.id in liked) lavender else Color.White)
                                    }
                                }
                            }
                            if (loading) item { CircularProgressIndicator(color = lavender) }
                            error?.let { message -> item { Text(message, color = Color(0xFFFFB4AB)) } }
                            if (!loading && tracks.isEmpty()) item { Text("No tracks returned by the provider yet.", color = Color.LightGray) }
                        }
                    }
                }

                current?.let { track ->
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xDD302B40)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Artwork(track, Modifier.size(52.dp))
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text(track.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, color = Color.LightGray, fontSize = 11.sp, maxLines = 1)
                        }
                        IconButton(onClick = { if (player.isPlaying) player.pause() else player.play() }) { Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Color.White) }
                        IconButton(onClick = { player.seekToNextMediaItem() }) { Icon(Icons.Default.SkipNext, null, tint = Color.White) }
                    }
                    Slider(value = if (duration > 0) position.toFloat().coerceIn(0f, duration.toFloat()) else 0f, onValueChange = { position = it.toLong() }, onValueChangeFinished = { player.seekTo(position) }, valueRange = 0f..(duration.coerceAtLeast(1L).toFloat()), modifier = Modifier.height(20.dp))
                }

                Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("Home" to Icons.Default.Home, "Search" to Icons.Default.Search, "Library" to Icons.Default.LibraryMusic, "Premium" to Icons.Default.Diamond).forEach { (label, icon) ->
                        Column(Modifier.clickable { tab = label }.padding(horizontal = 8.dp, vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(icon, null, tint = if (tab == label) lavender else Color.Gray)
                            Text(if (label == "Library") "Your Library" else label, color = if (tab == label) Color.White else Color.Gray, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Artwork(track: Track, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(Color(0xFF51436D), Color(0xFF1C2435)))), contentAlignment = Alignment.Center) {
        if (track.artwork.isNotBlank()) AsyncImage(track.artwork, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(Icons.Default.MusicNote, null, tint = lavender, modifier = Modifier.size(30.dp))
    }
}

@Composable
private fun SectionTitle(title: String, action: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(action, color = Color.LightGray, fontSize = 13.sp)
    }
}

@Composable
private fun TrackList(items: List<Track>, liked: Set<String>, onLike: (Track) -> Unit, onPlay: (Track) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
        items(items, key = { it.id }) { track ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(glass).clickable { onPlay(track) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Artwork(track, Modifier.size(58.dp))
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist, color = Color.LightGray, fontSize = 12.sp)
                }
                IconButton(onClick = { onLike(track) }) { Icon(if (track.id in liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = lavender) }
            }
        }
    }
}
