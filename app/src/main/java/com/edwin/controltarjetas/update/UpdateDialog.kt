package com.edwin.controltarjetas.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

@Composable
fun UpdateDialog(
    state: UpdateState,
    currentVersion: String,
    onDownload: (AppRelease) -> Unit,
    onInstall: (UpdateState.ReadyToInstall) -> Unit,
    onDismiss: () -> Unit,
) {
    when (state) {
        UpdateState.Idle -> Unit
        UpdateState.Checking -> AlertDialog(
            onDismissRequest = onDismiss,
            icon = { CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary) },
            title = { Text("Buscando actualizaciones…") },
            confirmButton = {},
        )
        UpdateState.UpToDate -> AlertDialog(
            onDismissRequest = onDismiss,
            icon = { Icon(Icons.Outlined.CheckCircle, contentDescription = null) },
            title = { Text("Estás al día") },
            text = { Text("Tienes la última versión ($currentVersion).") },
            confirmButton = { TextButton(onClick = onDismiss) { Text("Listo") } },
        )
        is UpdateState.Available -> AlertDialog(
            onDismissRequest = onDismiss,
            icon = { Icon(Icons.Outlined.SystemUpdate, contentDescription = null) },
            title = { Text("Nueva versión ${state.release.versionName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tienes la $currentVersion. Tus tarjetas y gastos se conservan al actualizar.")
                    if (state.release.notes.isNotBlank()) {
                        Text(
                            state.release.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.heightIn(max = 180.dp).verticalScroll(rememberScrollState()),
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { onDownload(state.release) }) { Text("Actualizar") } },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Más tarde") } },
        )
        is UpdateState.Downloading -> AlertDialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = false),
            icon = { Icon(Icons.Outlined.SystemUpdate, contentDescription = null) },
            title = { Text("Descargando ${state.release.versionName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(
                        progress = { state.progress },
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("${(state.progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                }
            },
            confirmButton = {},
        )
        is UpdateState.ReadyToInstall -> AlertDialog(
            onDismissRequest = onDismiss,
            icon = { Icon(Icons.Outlined.SystemUpdate, contentDescription = null) },
            title = { Text("Lista para instalar") },
            text = {
                Text("Si Android te pide permiso para instalar apps de esta fuente, actívalo, vuelve y toca Instalar.")
            },
            confirmButton = { TextButton(onClick = { onInstall(state) }) { Text("Instalar") } },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        )
        is UpdateState.Failed -> AlertDialog(
            onDismissRequest = onDismiss,
            icon = { Icon(Icons.Outlined.CloudOff, contentDescription = null) },
            title = { Text("No se pudo actualizar") },
            text = { Text(state.message) },
            confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } },
        )
    }
}
