package com.blackops.recomp.screens

import android.net.Uri
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blackops.recomp.data.AppState
import com.blackops.recomp.data.GameVerifier
import com.blackops.recomp.data.Prefs
import com.blackops.recomp.data.VerifyResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { Prefs(context) }
    val state by prefs.state.collectAsState(initial = AppState())

    var verifying by remember { mutableStateOf(false) }
    var verifyProgress by remember { mutableStateOf(0f) }
    var error by remember { mutableStateOf<String?>(null) }
    var recompRunning by remember { mutableStateOf(false) }
    var recompProgress by remember { mutableStateOf(0) }

    val verified = state.verifiedSha1 != null

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        context.contentResolver.takePersistableUriPermission(
            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
        scope.launch {
            prefs.setFolder(uri.toString())
            error = null
            verifying = true
            verifyProgress = 0f
            val file = GameVerifier.findRvz(context, uri)
            if (file == null) {
                error = "Nenhum arquivo .rvz encontrado na pasta."
            } else {
                when (val r = GameVerifier.verify(context, file) { verifyProgress = it }) {
                    is VerifyResult.Ok -> prefs.setVerified(r.sha1)
                    is VerifyResult.Fail -> { prefs.setVerified(null); error = r.message }
                }
            }
            verifying = false
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, "Configurações", tint = MaterialTheme.colorScheme.primary)
            }
        }
        Text(
            "BlackOps Recomp Launcher",
            fontSize = 28.sp, fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
        Text("Versão suportada: Black Ops (USA) - RVZ")
        Text("Use apenas sua cópia original.", color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(8.dp))

        Button(onClick = { picker.launch(null) }, enabled = !verifying && !recompRunning,
            modifier = Modifier.fillMaxWidth(0.8f)) {
            Text("Selecionar arquivos do jogo")
        }

        if (verifying) {
            Text("Verificando SHA-1… ${(verifyProgress * 100).toInt()}%")
            LinearProgressIndicator(progress = { verifyProgress }, Modifier.fillMaxWidth(0.8f))
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) }
        if (verified) {
            Text("✔ Verificado (USA)", color = MaterialTheme.colorScheme.primary)
            Text("SHA-1: ${state.verifiedSha1}", fontSize = 11.sp)
        }

        Button(
            onClick = {
                scope.launch {
                    recompRunning = true
                    for (i in 0..100) { recompProgress = i; delay(40) }
                    prefs.setRecompStatus("DONE")
                    recompRunning = false
                }
            },
            enabled = verified && !recompRunning && !verifying,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) { Text("Iniciar Recompilação") }

        if (recompRunning || state.recompStatus == "DONE") {
            val p = if (recompRunning) recompProgress else 100
            Text("Recompilação: $p%")
            LinearProgressIndicator(progress = { p / 100f }, Modifier.fillMaxWidth(0.8f))
        }

        Button(
            onClick = {
                Toast.makeText(context, "Recompilação ainda não implementada", Toast.LENGTH_SHORT).show()
            },
            enabled = verified,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) { Text("Jogar") }
    }
}
