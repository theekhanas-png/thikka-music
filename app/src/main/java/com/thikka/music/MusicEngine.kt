package com.thikka.music

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.exoplayer.ExoPlayer
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class SongTrack(
    val id: String,
    val title: String,
    val artist: String,
    val mood: String,
    val qualityLabel: String,
    val streamUrl: String,
    val fallbackLyrics: String = ""
)

object MusicSampleCatalog {
    val tracks: List<SongTrack> = listOf(
        SongTrack(
            id = "1",
            title = "Midnight Waves",
            artist = "Thikka Studio",
            mood = "Chill",
            qualityLabel = "OPUS • 160 kbps • 48 kHz",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            fallbackLyrics = "Late night lights across the bay\nQuiet echoes drift away\nFeel the rhythm pull you slow\nIn the dark where melodies glow"
        ),
        SongTrack(
            id = "2",
            title = "Neon Pulse",
            artist = "Electro Vibe",
            mood = "Workout",
            qualityLabel = "MP3 • 320 kbps • 44.1 kHz",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"
        ),
        SongTrack(
            id = "3",
            title = "Deep Focus Flow",
            artist = "Ambient Lab",
            mood = "Focus",
            qualityLabel = "MP3 • 256 kbps • 48 kHz",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"
        ),
        SongTrack(
            id = "4",
            title = "Afterhours Party",
            artist = "Club Mix",
            mood = "Party",
            qualityLabel = "MP3 • 320 kbps • 48 kHz",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3"
        )
    )
}

object SongSearchEngine {
    fun searchSongs(
        query: String,
        useFallback: Boolean = true,
        onResult: (List<SongTrack>, String?) -> Unit
    ) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) {
            onResult(MusicSampleCatalog.tracks, null)
            return
        }

        Thread {
            try {
                val encoded = URLEncoder.encode(cleanQuery, "UTF-8")
                // Public/open catalog search (Jamendo open API fallback-friendly endpoint)
                val endpoint =
                    "https://api.jamendo.com/v3.0/tracks/?client_id=56d30c95&format=json&limit=20&audioformat=mp32&search=$encoded"

                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("User-Agent", "ThikkaMusic/0.6.0")
                }

                if (conn.responseCode == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    conn.disconnect()

                    val root = JSONObject(body)
                    val resultsArray: JSONArray = root.optJSONArray("results") ?: JSONArray()
                    val parsed = mutableListOf<SongTrack>()

                    for (i in 0 until resultsArray.length()) {
                        val item = resultsArray.optJSONObject(i) ?: continue
                        val audioUrl = item.optString("audio", "")
                        if (audioUrl.isBlank()) continue

                        val id = item.optString("id", "live_$i")
                        val name = item.optString("name", "Unknown Track")
                        val artistName = item.optString("artist_name", "Unknown Artist")
                        parsed.add(
                            SongTrack(
                                id = "jm_$id",
                                title = name,
                                artist = artistName,
                                mood = "Search",
                                qualityLabel = "MP3 • Stream • Live Search",
                                streamUrl = audioUrl
                            )
                        )
                    }

                    val localMatches = MusicSampleCatalog.tracks.filter {
                        it.title.contains(cleanQuery, ignoreCase = true) ||
                            it.artist.contains(cleanQuery, ignoreCase = true) ||
                            it.mood.contains(cleanQuery, ignoreCase = true)
                    }

                    val combined = (parsed + localMatches).distinctBy { it.streamUrl }
                    if (combined.isNotEmpty()) {
                        onResult(combined, null)
                    } else if (useFallback) {
                        onResult(MusicSampleCatalog.tracks, "No live matches for \"$cleanQuery\"; showing catalog.")
                    } else {
                        onResult(emptyList(), "No songs found for \"$cleanQuery\".")
                    }
                } else {
                    conn.disconnect()
                    if (useFallback) {
                        val fallbackList = MusicSampleCatalog.tracks.filter {
                            it.title.contains(cleanQuery, ignoreCase = true) ||
                                it.artist.contains(cleanQuery, ignoreCase = true)
                        }.ifEmpty { MusicSampleCatalog.tracks }
                        onResult(fallbackList, "Search fallback active (HTTP ${conn.responseCode}).")
                    } else {
                        onResult(emptyList(), "Search failed (HTTP ${conn.responseCode}).")
                    }
                }
            } catch (_: Exception) {
                if (useFallback) {
                    val fallbackList = MusicSampleCatalog.tracks.filter {
                        it.title.contains(cleanQuery, ignoreCase = true) ||
                            it.artist.contains(cleanQuery, ignoreCase = true)
                    }.ifEmpty { MusicSampleCatalog.tracks }
                    onResult(fallbackList, "Offline/fallback catalog active.")
                } else {
                    onResult(emptyList(), "Network error while searching.")
                }
            }
        }.start()
    }
}

class MusicPlayerController(context: Context) {
    private val appContext = context.applicationContext
    val player: ExoPlayer = ExoPlayer.Builder(appContext).build()

    var selectedPreset by mutableStateOf("Normal")
    var eqEnabled by mutableStateOf(true)
    var bassGain by mutableFloatStateOf(0.6f)
    var playbackSpeed by mutableFloatStateOf(1.0f)
    var playbackPitch by mutableFloatStateOf(1.0f)
    var vpnFallbackEnabled by mutableStateOf(true)

    val savedTracks = mutableStateListOf<SongTrack>()
    val importedPlaylists = mutableStateListOf<String>()

    fun applyAudioEffectPreset(preset: String) {
        selectedPreset = preset
        when (preset) {
            "Slowed" -> {
                playbackSpeed = 0.82f
                playbackPitch = 0.88f
                bassGain = 0.72f
            }
            "Sped up" -> {
                playbackSpeed = 1.22f
                playbackPitch = 1.12f
                bassGain = 0.55f
            }
            "Nightcore" -> {
                playbackSpeed = 1.32f
                playbackPitch = 1.25f
                bassGain = 0.65f
            }
            "Bass boost" -> {
                playbackSpeed = 1.0f
                playbackPitch = 1.0f
                bassGain = 0.95f
            }
            "Reverb" -> {
                playbackSpeed = 0.94f
                playbackPitch = 0.98f
                bassGain = 0.68f
            }
            else -> {
                playbackSpeed = 1.0f
                playbackPitch = 1.0f
                bassGain = 0.50f
            }
        }
        applyPlaybackParameters()
    }

    fun applyPlaybackParameters() {
        player.playbackParameters = PlaybackParameters(
            playbackSpeed.coerceIn(0.5f, 2.0f),
            playbackPitch.coerceIn(0.5f, 2.0f)
        )
    }

    fun toggleFavorite(track: SongTrack) {
        val existingIndex = savedTracks.indexOfFirst { it.id == track.id }
        if (existingIndex >= 0) {
            savedTracks.removeAt(existingIndex)
        } else {
            savedTracks.add(0, track)
        }
    }

    fun isFavorite(track: SongTrack): Boolean {
        return savedTracks.any { it.id == track.id }
    }

    fun playTrack(track: SongTrack) {
        if (track.streamUrl.isBlank()) return
        val mediaItem = MediaItem.fromUri(track.streamUrl)
        player.setMediaItem(mediaItem)
        applyPlaybackParameters()
        player.prepare()
        player.play()
    }

    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    fun release() {
        player.release()
    }
}

object LyricsFetcher {
    fun fetchLyrics(
        track: SongTrack,
        onResult: (String) -> Unit
    ) {
        Thread {
            try {
                val qTitle = URLEncoder.encode(track.title, "UTF-8")
                val qArtist = URLEncoder.encode(track.artist, "UTF-8")
                val urlStr = "https://lrclib.net/api/get?track_name=$qTitle&artist_name=$qArtist"

                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("User-Agent", "ThikkaMusic/0.6.0")
                }

                if (conn.responseCode == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    conn.disconnect()
                    val json = JSONObject(body)
                    val plain = json.optString("plainLyrics", "")
                    val synced = json.optString("syncedLyrics", "")
                    val finalLyrics = when {
                        plain.isNotBlank() -> plain.trim()
                        synced.isNotBlank() -> synced.trim()
                        track.fallbackLyrics.isNotBlank() -> track.fallbackLyrics
                        else -> "No lyrics found for this song."
                    }
                    onResult(finalLyrics)
                } else {
                    conn.disconnect()
                    onResult(
                        if (track.fallbackLyrics.isNotBlank()) track.fallbackLyrics
                        else "No lyrics found for this song."
                    )
                }
            } catch (_: Exception) {
                onResult(
                    if (track.fallbackLyrics.isNotBlank()) track.fallbackLyrics
                    else "No lyrics found for this song."
                )
            }
        }.start()
    }
}
