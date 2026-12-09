package com.blackops.recomp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.blackops.recomp.screens.HomeScreen
import com.blackops.recomp.screens.SettingsScreen

val BoOrange = Color(0xFFFF6A00)
val BoBlack = Color(0xFF0A0A0A)
val BoSurface = Color(0xFF1A1A1A)

private val BoColors = darkColorScheme(
    primary = BoOrange,
    onPrimary = Color.Black,
    secondary = Color(0xFFFFA040),
    background = BoBlack,
    onBackground = Color(0xFFEEEEEE),
    surface = BoSurface,
    onSurface = Color(0xFFEEEEEE),
    surfaceVariant = Color(0xFF262626),
    error = Color(0xFFFF5252)
)

@Composable
fun BlackOpsTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = BoColors, content = content)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BlackOpsTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    var showSettings by remember { mutableStateOf(false) }
                    BackHandler(showSettings) { showSettings = false }
                    if (showSettings) SettingsScreen(onBack = { showSettings = false })
                    else HomeScreen(onOpenSettings = { showSettings = true })
                }
            }
        }
    }
}
