package com.edwin.controltarjetas.ui.cardform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edwin.controltarjetas.ui.components.CardFooterValue
import com.edwin.controltarjetas.ui.components.CreditCardVisual
import com.edwin.controltarjetas.ui.common.asDayMonth
import com.edwin.controltarjetas.ui.components.DatePickerField
import com.edwin.controltarjetas.ui.components.FormSection
import com.edwin.controltarjetas.ui.theme.CardTone
import com.edwin.controltarjetas.ui.theme.Champagne
import com.edwin.controltarjetas.ui.theme.Emerald
import com.edwin.controltarjetas.ui.theme.Ink

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardFormScreen(
    onDone: () -> Unit,
    viewModel: CardFormViewModel = viewModel(factory = CardFormViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) { if (state.saved) onDone() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (viewModel.isEditing) "Editar tarjeta" else "Nueva tarjeta",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Button(
                    onClick = viewModel::save,
                    enabled = state.isValid,
                    colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Champagne),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(if (viewModel.isEditing) "Guardar cambios" else "Guardar tarjeta")
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            CreditCardVisual(
                alias = state.alias,
                bank = state.bank,
                lastDigits = state.lastDigits,
                tone = if (state.requiresMonthlyUse) CardTone.Pending else CardTone.Neutral,
            ) {
                Row(Modifier.fillMaxWidth()) {
                    CardFooterValue("Corte", state.statementDay.ifBlank { "—" }.let { "Día $it" })
                    Spacer(Modifier.size(24.dp))
                    CardFooterValue("Pago", state.paymentDueDay.ifBlank { "—" }.let { "Día $it" })
                }
            }

            FormSection("Identificación") {
                FormField("Alias", state.alias, capitalize = true) { v -> viewModel.update { it.copy(alias = v) } }
                FormField("Banco", state.bank, capitalize = true) { v -> viewModel.update { it.copy(bank = v) } }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FormField("Últimos 4", state.lastDigits, KeyboardType.Number, Modifier.weight(1f)) { v ->
                        viewModel.update { it.copy(lastDigits = v.filter(Char::isDigit).take(4)) }
                    }
                    FormField("Línea de crédito", state.creditLimit, KeyboardType.Decimal, Modifier.weight(1.4f)) { v ->
                        viewModel.update { it.copy(creditLimit = v.filter { c -> c.isDigit() || c == '.' }) }
                    }
                }
            }

            FormSection("Ciclo de facturación") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DayField("Día de corte", state.statementDay, Modifier.weight(1f)) { v ->
                        viewModel.update { it.copy(statementDay = v) }
                    }
                    DayField("Día de pago", state.paymentDueDay, Modifier.weight(1f)) { v ->
                        viewModel.update { it.copy(paymentDueDay = v) }
                    }
                }
            }

            FormSection("Recordatorios") {
                FormField(
                    label = "Días de anticipación",
                    value = state.reminderDaysBefore,
                    keyboardType = KeyboardType.Number,
                    supporting = "Aviso diario a las 11:00 antes del corte y del pago",
                ) { v -> viewModel.update { it.copy(reminderDaysBefore = v.filter(Char::isDigit).take(2)) } }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Consumo mensual obligatorio", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Te avisaremos cada día a las 11:00 hasta que la marques como consumida",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.requiresMonthlyUse,
                        onCheckedChange = { checked -> viewModel.update { it.copy(requiresMonthlyUse = checked) } },
                        colors = SwitchDefaults.colors(checkedTrackColor = Emerald),
                    )
                }
            }
            FormSection("Membresía anual") {
                DatePickerField(
                    label = "Fecha de cobro",
                    date = state.membershipDate,
                    onDateChange = { date -> viewModel.update { it.copy(membershipDate = date) } },
                    placeholder = "Sin configurar",
                    showYear = false,
                )
                val membershipDate = state.membershipDate
                if (membershipDate == null) {
                    Text(
                        "Agrégala si tu tarjeta cobra membresía para recordarte llamar al banco.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    FormField(
                        label = "Avisarme con días de anticipación",
                        value = state.membershipReminderDays,
                        keyboardType = KeyboardType.Number,
                        supporting = "Aviso diario a las 11:00 hasta el ${membershipDate.asDayMonth()}, " +
                            "aunque la tarjeta esté consumida o pagada",
                    ) { v -> viewModel.update { it.copy(membershipReminderDays = v.filter(Char::isDigit).take(2)) } }
                    TextButton(
                        onClick = { viewModel.update { it.copy(membershipDate = null) } },
                        contentPadding = PaddingValues(horizontal = 4.dp),
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Quitar membresía", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DayField(label: String, value: String, modifier: Modifier = Modifier, onValueChange: (String) -> Unit) {
    val day = value.toIntOrNull()
    val isError = value.isNotEmpty() && (day == null || day !in 1..31)
    FormField(
        label = label,
        value = value,
        keyboardType = KeyboardType.Number,
        modifier = modifier,
        supporting = if (isError) "Entre 1 y 31" else null,
        isError = isError,
    ) { onValueChange(it.filter(Char::isDigit).take(2)) }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier.fillMaxWidth(),
    supporting: String? = null,
    isError: Boolean = false,
    capitalize: Boolean = false,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        supportingText = supporting?.let { { Text(it) } },
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = if (capitalize) KeyboardCapitalization.Words else KeyboardCapitalization.None,
            imeAction = ImeAction.Next,
        ),
        modifier = modifier,
    )
}
