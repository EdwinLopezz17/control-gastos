package com.edwin.controltarjetas.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edwin.controltarjetas.ui.theme.AlertRed
import com.edwin.controltarjetas.ui.theme.Emerald
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val syncTimeFormat = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.forLanguageTag("es-PE"))

@Composable
fun AccountDialog(
    onDismiss: () -> Unit,
    viewModel: AccountViewModel = viewModel(factory = AccountViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmLogout by remember { mutableStateOf(false) }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("¿Cerrar sesión?") },
            text = {
                Text(
                    if (state.pendingChanges > 0) {
                        "Tienes ${state.pendingChanges} cambios que aún no se subieron a la nube. Si cierras sesión ahora se perderán. Conéctate a internet y sincroniza antes."
                    } else {
                        "Tus datos están guardados en la nube. Se borrarán de este teléfono y volverán al iniciar sesión."
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.logout(); onDismiss() }) {
                    Text("Cerrar sesión", color = AlertRed)
                }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Cancelar") } },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.AccountCircle, contentDescription = null) },
        title = { Text(state.email) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SyncLine(state)
                state.sync.lastSuccessAt?.let {
                    Text(
                        "Última sincronización: ${syncTimeFormat.format(Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    "Puedes registrar gastos sin internet; se suben solos cuando vuelvas a tener conexión.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { viewModel.syncNow() }, enabled = !state.sync.isSyncing) { Text("Sincronizar ahora") }
        },
        dismissButton = {
            TextButton(onClick = { confirmLogout = true }) { Text("Cerrar sesión", color = AlertRed) }
        },
    )
}

@Composable
private fun SyncLine(state: AccountUiState) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        when {
            state.sync.isSyncing -> CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            state.sync.lastError != null -> Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = AlertRed)
            state.pendingChanges > 0 -> Icon(Icons.Outlined.CloudSync, contentDescription = null)
            else -> Icon(Icons.Outlined.CloudDone, contentDescription = null, tint = Emerald)
        }
        Spacer(Modifier.size(10.dp))
        Text(
            text = when {
                state.sync.isSyncing -> "Sincronizando…"
                state.sync.lastError != null && state.pendingChanges > 0 ->
                    "${state.pendingChanges} cambios pendientes · ${state.sync.lastError}"
                state.sync.lastError != null -> state.sync.lastError
                state.pendingChanges > 0 -> "${state.pendingChanges} cambios por subir"
                else -> "Todo sincronizado con la nube"
            },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
