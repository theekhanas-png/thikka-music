package com.thikka.music.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.thikka.music.InAppUpdater
import com.thikka.music.MusicPlayerController
import com.thikka.music.UpdateInfo

@Composable
fun LibraryAndLinksScreen(
    modifier: Modifier = Modifier,
    controller: MusicPlayerController,
    onSwitchToHome: () -> Unit = {}
) {
    var playlistLink by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = "Library & Playlists", style = MaterialTheme.typography.headlineLarge)
            Text(
                text = "Liked tracks (${controller.savedTracks.size}) • Playlists (${controller.importedPlaylists.size})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "Liked / Saved Tracks", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (controller.savedTracks.isEmpty()) {
                        Text(
                            text = "Tap the heart icon on any track in Home to save it here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        controller.savedTracks.forEach { song ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        controller.playTrack(song)
                                        onSwitchToHome()
                                    }
                                    .padding(vertical = 6.dp)
                            ) {
                                Text(text = song.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${song.artist} • Tap to play",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "Add playlist via link", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = playlistLink,
                        onValueChange = { playlistLink = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Paste playlist URL here...") }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (playlistLink.isNotBlank()) {
                                controller.importedPlaylists.add(0, playlistLink.trim())
                                playlistLink = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Import Playlist")
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Imported Playlists (${controller.importedPlaylists.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (controller.importedPlaylists.isEmpty()) {
                        Text(
                            text = "No playlists added yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        controller.importedPlaylists.forEach { link ->
                            Text(text = "• $link", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsAndAboutScreen(
    modifier: Modifier = Modifier,
    controller: MusicPlayerController
) {
    val context = LocalContext.current
    val currentVersionName = remember { InAppUpdater.getCurrentVersionName(context) }
    val currentVersionCode = remember { InAppUpdater.getCurrentVersionCode(context) }

    var autoUpdateOnWifi by remember { mutableStateOf(true) }
    var ytMusicSignedIn by remember { mutableStateOf(false) }
    var vpnBotFallback by remember { mutableStateOf(controller.vpnFallbackEnabled) }

    var isChecking by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }
    var updateAvailable by remember { mutableStateOf(false) }
    var latestUpdateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var statusMessage by remember {
        mutableStateOf("Current version: $currentVersionName ($currentVersionCode)")
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = "Settings › Updates & Info", style = MaterialTheme.typography.headlineLarge)
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = "App Updater", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    latestUpdateInfo?.let { info ->
                        Text(
                            text = "Latest: ${info.versionName} (${info.versionCode})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (info.changelog.isNotBlank()) {
                            Text(
                                text = info.changelog,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    if (isDownloading) {
                        LinearProgressIndicator(
                            progress = { downloadProgress / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Downloading update... $downloadProgress%",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                isChecking = true
                                statusMessage = "Checking for updates..."
                                InAppUpdater.checkForUpdate(context) { available, info, error ->
                                    isChecking = false
                                    if (error != null) {
                                        statusMessage = "Update check failed: $error"
                                    } else {
                                        updateAvailable = available
                                        latestUpdateInfo = info
                                        statusMessage = if (available && info != null) {
                                            "New update ${info.versionName} available!"
                                        } else {
                                            "You are on the latest version ($currentVersionName)."
                                        }
                                    }
                                }
                            },
                            enabled = !isChecking && !isDownloading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isChecking) "Checking..." else "Check Update")
                        }

                        if (updateAvailable && latestUpdateInfo != null) {
                            Button(
                                onClick = {
                                    val targetUrl = latestUpdateInfo!!.apkUrl
                                    isDownloading = true
                                    downloadProgress = 0
                                    statusMessage = "Starting download..."
                                    InAppUpdater.downloadAndInstallApk(
                                        context = context,
                                        apkUrl = targetUrl,
                                        onProgress = { pct ->
                                            downloadProgress = pct
                                            if (pct >= 100) {
                                                isDownloading = false
                                                statusMessage = "Downloaded. Opening installer..."
                                            }
                                        },
                                        onError = { err ->
                                            isDownloading = false
                                            statusMessage = err
                                        }
                                    )
                                },
                                enabled = !isDownloading,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Install")
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Auto-update over Wi-Fi", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Settings › Updates • Automatic updates when connected to Wi-Fi",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = autoUpdateOnWifi, onCheckedChange = { autoUpdateOnWifi = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "YouTube Music Sign-in", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (ytMusicSignedIn) "Signed in & synced" else "Sign in to access personal library",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = ytMusicSignedIn, onCheckedChange = { ytMusicSignedIn = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "VPN / Bot-Check Fallback", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Automatic fallback handling for restricted or bot-checked sessions",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = vpnBotFallback,
                            onCheckedChange = {
                                vpnBotFallback = it
                                controller.vpnFallbackEnabled = it
                            }
                        )
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "What's new (0.6.0)", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Live song search & streaming fallback\n" +
                            "• Working audio presets, Speed & Pitch controls\n" +
                            "• Liked tracks & playlist link manager in Library\n" +
                            "• Seamless in-app updater via GitHub Releases",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "Open-source licenses", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "AndroidX, Jetpack Compose, Kotlin, Media3 ExoPlayer, and third-party notices included.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
