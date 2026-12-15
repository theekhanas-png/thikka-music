package com.thikka.music

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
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

class MusicPlayerController(context: Context) {
    private val appContext = context.applicationContext
    val player: ExoPlayer = ExoPlayer.Builder(appContext).build()

    fun playTrack(track: SongTrack) {
        if (track.streamUrl.isBlank()) return
        val mediaItem = MediaItem.fromUri(track.streamUrl)
        player.setMediaItem(mediaItem)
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
                    setRequestProperty("User-Agent", "ThikkaMusic/0.5.0")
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
