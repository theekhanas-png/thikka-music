package com.thikka.music.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.thikka.music.LyricsFetcher
import com.thikka.music.MusicPlayerController
import com.thikka.music.MusicSampleCatalog
import com.thikka.music.R
import com.thikka.music.SongSearchEngine
import com.thikka.music.SongTrack

@Composable
fun HomeAndMixesScreen(
    modifier: Modifier = Modifier,
    controller: MusicPlayerController
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf("All") }
    var catalogList by remember { mutableStateOf(MusicSampleCatalog.tracks) }
    var isSearching by remember { mutableStateOf(false) }
    var searchNotice by remember { mutableStateOf<String?>(null) }

    var currentTrack by remember { mutableStateOf<SongTrack?>(MusicSampleCatalog.tracks.firstOrNull()) }
    var isPlaying by remember { mutableStateOf(false) }
    var showLyricsDialog by remember { mutableStateOf(false) }
    var lyricsText by remember { mutableStateOf("Tap Lyrics to load lyrics...") }

    val moods = listOf("All", "Chill", "Focus", "Workout", "Party", "Search")

    LaunchedEffect(searchQuery) {
        val trimmed = searchQuery.trim()
        if (trimmed.length < 2) {
            catalogList = MusicSampleCatalog.tracks
            searchNotice = null
            isSearching = false
        } else {
            isSearching = true
            SongSearchEngine.searchSongs(
                query = trimmed,
                useFallback = controller.vpnFallbackEnabled
            ) { results, notice ->
                catalogList = results
                searchNotice = notice
                isSearching = false
            }
        }
    }

    val filteredTracks = remember(catalogList, searchQuery, selectedMood) {
        catalogList.filter { track ->
            val moodOk = selectedMood == "All" || track.mood.equals(selectedMood, ignoreCase = true)
            val queryOk = searchQuery.isBlank() ||
                track.title.contains(searchQuery, ignoreCase = true) ||
                track.artist.contains(searchQuery, ignoreCase = true) ||
                track.mood.contains(searchQuery, ignoreCase = true)
            moodOk && queryOk
        }
    }

    LaunchedEffect(currentTrack, showLyricsDialog) {
        val active = currentTrack
        if (showLyricsDialog && active != null) {
            lyricsText = "Searching lyrics..."
            LyricsFetcher.fetchLyrics(active) { result ->
                lyricsText = result
            }
        }
    }

    fun startTrack(track: SongTrack) {
        currentTrack = track
        controller.playTrack(track)
        isPlaying = true
    }

    fun playNextTrack() {
        val list = filteredTracks.ifEmpty { MusicSampleCatalog.tracks }
        val currentIdx = list.indexOfFirst { it.id == currentTrack?.id }
        val nextTrack = list[(currentIdx + 1) % list.size]
        startTrack(nextTrack)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D12))
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.nimaa),
                            contentDescription = "Thikka Music Cover",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Thikka Music",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Search Any Song • Stream • Lyrics",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF9AA4B2)
                            )
                        }
                    }
                    Image(
                        painter = painterResource(id = R.drawable.ic_20),
                        contentDescription = "Badge",
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = Color(0xFF9AA4B2)
                        )
                    },
                    placeholder = { Text("Search any song, artist, mood...", color = Color(0xFF7D8794)) }
                )
                if (isSearching) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                searchNotice?.let { note ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = note,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF7DD3FC)
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(moods) { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = mood },
                            label = { Text(mood) }
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Tracks (${filteredTracks.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(filteredTracks, key = { it.id }) { track ->
                val isSelected = currentTrack?.id == track.id
                val liked = controller.isFavorite(track)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { startTrack(track) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF1D2436) else Color(0xFF141822)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.nimaa),
                                contentDescription = track.title,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${track.artist} • ${track.mood}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF9AA4B2),
                                    maxLines = 1
                                )
                                Text(
                                    text = track.qualityLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF7DD3FC),
                                    maxLines = 1
                                )
                            }
                        }

                        IconButton(onClick = { controller.toggleFavorite(track) }) {
                            Icon(
                                imageVector = if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (liked) Color(0xFFF43F5E) else Color(0xFF9AA4B2)
                            )
                        }

                        IconButton(onClick = { startTrack(track) }) {
                            Icon(
                                imageVector = if (isSelected && isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }

        currentTrack?.let { active ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF161B28),
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = active.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "${active.artist} • ${controller.selectedPreset} (${controller.playbackSpeed}x)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9AA4B2),
                            maxLines = 1
                        )
                    }

                    IconButton(onClick = { showLyricsDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Lyrics,
                            contentDescription = "Lyrics",
                            tint = Color(0xFFA5B4FC)
                        )
                    }

                    IconButton(onClick = {
                        if (isPlaying) {
                            controller.player.pause()
                            isPlaying = false
                        } else {
                            controller.playTrack(active)
                            isPlaying = true
                        }
                    }) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Toggle Play",
                            tint = Color.White
                        )
                    }

                    IconButton(onClick = { playNextTrack() }) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }

    if (showLyricsDialog && currentTrack != null) {
        Dialog(onDismissRequest = { showLyricsDialog = false }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF141925),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = currentTrack!!.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentTrack!!.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF9AA4B2)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = lyricsText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }
    }
}
