package com.blackops.recomp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.blackops.recomp.data.AppState
import com.blackops.recomp.data.Prefs
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { Prefs(context) }
    val s by prefs.state.collectAsState(initial = AppState())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Configurações") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Sensibilidade: ${(s.sensitivity * 100).toInt()}%")
            Slider(value = s.sensitivity, onValueChange = { v -> scope.launch { prefs.setSensitivity(v) } })

            Text("Resolução")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(720, 1080).forEach { r ->
                    FilterChip(selected = s.resolution == r,
                        onClick = { scope.launch { prefs.setResolution(r) } },
                        label = { Text("${r}p") })
                }
            }

            Text("FPS")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 60).forEach { f ->
                    FilterChip(selected = s.fps == f,
                        onClick = { scope.launch { prefs.setFps(f) } },
                        label = { Text("$f") })
                }
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Controles touch")
                Switch(checked = s.touchControls, onCheckedChange = { c -> scope.launch { prefs.setTouch(c) } })
            }
        }
    }
}
