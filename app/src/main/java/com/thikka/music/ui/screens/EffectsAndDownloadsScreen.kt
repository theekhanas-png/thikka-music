  package com.thikka.music.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.thikka.music.MusicPlayerController

@Composable
fun EffectsAndDownloadsScreen(
    modifier: Modifier = Modifier,
    controller: MusicPlayerController
) {
    val presets = listOf("Normal", "Slowed", "Sped up", "Reverb", "Nightcore", "Bass boost")
    var inAppDownloadsOnly by remember { mutableStateOf(true) }
    var eqEnabled by remember { mutableStateOf(controller.eqEnabled) }
    var bassGain by remember { mutableFloatStateOf(controller.bassGain) }

    val bands = remember {
        mutableStateListOf(
            "60Hz" to 0.55f,
            "170Hz" to 0.50f,
            "310Hz" to 0.48f,
            "600Hz" to 0.52f,
            "1kHz" to 0.54f,
            "3kHz" to 0.56f,
            "6kHz" to 0.55f,
            "12kHz" to 0.53f,
            "14kHz" to 0.52f,
            "16kHz" to 0.50f
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = "Sound Effects & 10-Band EQ", style = MaterialTheme.typography.headlineLarge)
            Text(
                text = "Preset: ${controller.selectedPreset} • Speed ${"%.2f".format(controller.playbackSpeed)}x • Pitch ${"%.2f".format(controller.playbackPitch)}x",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(presets) { preset ->
                    FilterChip(
                        selected = controller.selectedPreset == preset,
                        onClick = {
                            controller.applyAudioEffectPreset(preset)
                            bassGain = controller.bassGain
                        },
                        label = { Text(preset) }
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "10-Band Equalizer & Tempo", style = MaterialTheme.typography.titleLarge)
                        Switch(
                            checked = eqEnabled,
                            onCheckedChange = {
                                eqEnabled = it
                                controller.eqEnabled = it
                            }
                        )
                    }

                    Text(
                        text = "Playback Speed (${"%.2f".format(controller.playbackSpeed)}x)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = controller.playbackSpeed,
                        onValueChange = {
                            controller.playbackSpeed = it
                            controller.applyPlaybackParameters()
                        },
                        valueRange = 0.5f..2.0f,
                        enabled = eqEnabled
                    )

                    Text(
                        text = "Pitch (${"%.2f".format(controller.playbackPitch)}x)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = controller.playbackPitch,
                        onValueChange = {
                            controller.playbackPitch = it
                            controller.applyPlaybackParameters()
                        },
                        valueRange = 0.5f..2.0f,
                        enabled = eqEnabled
                    )

                    Text(
                        text = "Bass Boost (${(bassGain * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = bassGain,
                        onValueChange = {
                            bassGain = it
                            controller.bassGain = it
                        },
                        enabled = eqEnabled
                    )

                    bands.forEachIndexed { idx, (band, level) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = band, style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = level,
                                onValueChange = { newVal -> bands[idx] = band to newVal },
                                enabled = eqEnabled,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Downloads inside the app", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Keep downloaded tracks safely stored inside Thikka Music",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = inAppDownloadsOnly, onCheckedChange = { inAppDownloadsOnly = it })
                }
            }
        }
    }
}
