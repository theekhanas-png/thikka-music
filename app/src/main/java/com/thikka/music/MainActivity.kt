package com.thikka.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.thikka.music.ui.screens.EffectsAndDownloadsScreen
import com.thikka.music.ui.screens.HomeAndMixesScreen
import com.thikka.music.ui.screens.LibraryAndLinksScreen
import com.thikka.music.ui.screens.SettingsAndAboutScreen

private data class NavTab(
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ThikkaMusicApp()
                }
            }
        }
    }
}

@Composable
fun ThikkaMusicApp() {
    val context = LocalContext.current
    val controller = remember { MusicPlayerController(context) }

    DisposableEffect(Unit) {
        onDispose { controller.release() }
    }

    val tabs = listOf(
        NavTab("Home", Icons.Default.Home),
        NavTab("Effects", Icons.Default.GraphicEq),
        NavTab("Library", Icons.Default.LibraryMusic),
        NavTab("Settings", Icons.Default.Settings)
    )
    var selectedIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedIndex == index,
                        onClick = { selectedIndex = index },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        val screenModifier = Modifier.padding(innerPadding)
        when (selectedIndex) {
            0 -> HomeAndMixesScreen(modifier = screenModifier, controller = controller)
            1 -> EffectsAndDownloadsScreen(modifier = screenModifier, controller = controller)
            2 -> LibraryAndLinksScreen(
                modifier = screenModifier,
                controller = controller,
                onSwitchToHome = { selectedIndex = 0 }
            )
            else -> SettingsAndAboutScreen(modifier = screenModifier, controller = controller)
        }
    }
}
