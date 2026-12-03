package com.aura.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090B12)
private val Panel = Color(0xFF171B27)
private val Muted = Color(0xFF9BA4B7)
private val Mint = Color(0xFF9AF4D1)
private val Violet = Color(0xFF9B8CFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Ink,
                surface = Panel,
                primary = Mint,
                secondary = Violet,
                onBackground = Color.White,
                onSurface = Color.White
            )) {
                AuraMusicApp()
            }
        }
    }
}

private data class Track(val title: String, val artist: String, val source: String, val tint: Color)

private val demoTracks = listOf(
    Track("Midnight City", "M83", "DEMO · NOT STREAMABLE", Color(0xFF5B4B9A)),
    Track("Ocean Drive", "Duke Dumont", "DEMO · NOT STREAMABLE", Color(0xFF246B75)),
    Track("After Hours", "The Weeknd", "DEMO · NOT STREAMABLE", Color(0xFF8B4058)),
    Track("Sunset Lover", "Petit Biscuit", "DEMO · NOT STREAMABLE", Color(0xFFB36D45))
)

@Composable
private fun AuraMusicApp() {
    var selectedTab by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var isPlaying by remember { mutableStateOf(false) }
    var selectedTrack by remember { mutableStateOf(demoTracks.first()) }

    Box(modifier = Modifier.fillMaxSize().background(Ink)) {
        LiquidBackdrop()
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("AURA", color = Mint, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Text("Music, in your atmosphere.", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.09f)),
                    contentAlignment = Alignment.Center
                ) { Text("A", color = Mint, fontWeight = FontWeight.Bold) }
            }

            Spacer(Modifier.height(22.dp))

            AnimatedContent(targetState = selectedTab, label = "tab-content") { tab ->
                when (tab) {
                    "Search" -> SearchScreen(
                        query = query,
                        onQueryChange = { query = it },
                        onTrackClick = { selectedTrack = it }
                    )
                    "Library" -> LibraryScreen()
                    else -> HomeScreen(onTrackClick = { selectedTrack = it })
                }
            }

            Spacer(Modifier.weight(1f))
            MiniPlayer(
                track = selectedTrack,
                isPlaying = isPlaying,
                onPlayPause = { isPlaying = !isPlaying }
            )
            Spacer(Modifier.height(12.dp))
            NavigationBar(selected = selectedTab, onSelect = { selectedTab = it })
        }
    }
}

@Composable
private fun LiquidBackdrop() {
    val transition = rememberInfiniteTransition(label = "liquid")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )
    Box(Modifier.fillMaxSize().background(
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF111A27),
                Color(0xFF10101B),
                Color(0xFF171329),
                Color(0xFF090B12)
            ),
            start = androidx.compose.ui.geometry.Offset(0f, drift * 700f),
            end = androidx.compose.ui.geometry.Offset(900f, 1400f - drift * 500f)
        )
    ))
}

@Composable
private fun HomeScreen(onTrackClick: (Track) -> Unit) {
    Column {
        Text("GOOD EVENING", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Text("Find your flow.", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ServicePill("Spotify", "Connect")
            ServicePill("YouTube Music", "Open")
        }
        Spacer(Modifier.height(24.dp))
        Text("Made for your mood", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            items(demoTracks) { track -> TrackRow(track, onClick = { onTrackClick(track) }) }
        }
    }
}

@Composable
private fun SearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onTrackClick: (Track) -> Unit
) {
    Column {
        Text("SEARCH", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Text("What do you want to hear?", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Songs, artists, albums…", color = Muted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(18.dp)
        )
        Spacer(Modifier.height(14.dp))
        Text(
            if (query.isBlank()) "Connect a provider to search its live catalogue."
            else "Live provider search will be added after Spotify authorization.",
            color = Muted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(12.dp))
        if (query.isBlank()) {
            Text("Popular in your library", color = Color.White, fontWeight = FontWeight.SemiBold)
            demoTracks.take(2).forEach { TrackRow(it, onClick = { onTrackClick(it) }) }
        }
    }
}

@Composable
private fun LibraryScreen() {
    Column {
        Text("YOUR LIBRARY", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
        Text("Keep it close.", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        ServicePill("Saved music", "On this device")
        Spacer(Modifier.height(10.dp))
        ServicePill("Spotify library", "Connect account")
        Spacer(Modifier.height(10.dp))
        ServicePill("YouTube Music", "Open service")
    }
}

@Composable
private fun ServicePill(name: String, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.07f)).padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(status, color = Mint, fontSize = 12.sp)
    }
}

@Composable
private fun TrackRow(track: Track, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
            .background(Color.White.copy(alpha = 0.055f))
            .clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(13.dp))
                .background(Brush.linearGradient(listOf(track.tint, track.tint.copy(alpha = 0.35f)))),
            contentAlignment = Alignment.Center
        ) { Text("♪", color = Color.White, fontSize = 25.sp) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = Muted, fontSize = 12.sp)
        }
        Text("•••", color = Muted, modifier = Modifier.padding(horizontal = 8.dp))
    }
}

@Composable
private fun MiniPlayer(track: Track, isPlaying: Boolean, onPlayPause: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF263447), Color(0xFF242039))))
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(43.dp).clip(RoundedCornerShape(11.dp)).background(track.tint),
            contentAlignment = Alignment.Center
        ) { Text("♪", color = Color.White, fontSize = 22.sp) }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text("Preview UI · provider not connected", color = Muted, fontSize = 10.sp)
        }
        Icon(
            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isPlaying) "Pause demo state" else "Play demo state",
            tint = Mint,
            modifier = Modifier.size(32.dp).clickable(onClick = onPlayPause)
        )
    }
}

@Composable
private fun NavigationBar(selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.075f)).padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NavItem("Home", Icons.Default.Home, selected, onSelect)
        NavItem("Search", Icons.Default.Search, selected, onSelect)
        NavItem("Library", Icons.Default.LibraryMusic, selected, onSelect)
    }
}

@Composable
private fun NavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { onSelect(label) }.padding(horizontal = 20.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (selected == label) Mint else Muted)
        Text(label, color = if (selected == label) Mint else Muted, fontSize = 10.sp)
    }
}
