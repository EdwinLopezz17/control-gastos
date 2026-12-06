package com.edwin.controltarjetas.ui.summary

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edwin.controltarjetas.domain.model.Income
import com.edwin.controltarjetas.domain.usecase.MonthSummary
import com.edwin.controltarjetas.ui.common.asMoney
import com.edwin.controltarjetas.ui.common.asMonthTitle
import com.edwin.controltarjetas.ui.common.asPercent
import com.edwin.controltarjetas.ui.common.asShortDate
import com.edwin.controltarjetas.ui.components.DatePickerField
import com.edwin.controltarjetas.ui.components.MonthSelector
import com.edwin.controltarjetas.ui.components.ScreenHeader
import com.edwin.controltarjetas.ui.theme.Coral
import com.edwin.controltarjetas.ui.theme.Emerald
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.abs

private val incomeSources = listOf("Sueldo", "Freelance", "Bono", "Ventas", "Otro")

@Composable
fun SummaryScreen(viewModel: SummaryViewModel = viewModel(factory = SummaryViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddIncome by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "header") { ScreenHeader(overline = "Balance mensual", title = "Resumen") }
            item(key = "month") { MonthSelector(state.month, viewModel::previousMonth, viewModel::nextMonth) }
            state.summary?.let { summary ->
                item(key = "metrics") { MetricsGrid(summary) }
                item(key = "savings") { SavingsBar(summary) }
            }
            item(key = "incomes") {
                IncomesCard(
                    incomes = state.incomes,
                    onAdd = { showAddIncome = true },
                    onDelete = { income ->
                        viewModel.deleteIncome(income)
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val result = snackbarHostState.showSnackbar("Ingreso eliminado", actionLabel = "Deshacer")
                            if (result == SnackbarResult.ActionPerformed) viewModel.restoreIncome(income)
                        }
                    },
                )
            }
            if (state.history.isNotEmpty()) {
                item(key = "history-title") {
                    Column(Modifier.padding(top = 10.dp)) {
                        Text("Mes a mes", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Toca un mes para ver su detalle",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(state.history, key = { "history-${it.month}" }) { summary ->
                    HistoryRow(
                        summary = summary,
                        selected = summary.month == state.month,
                        onClick = {
                            viewModel.selectMonth(summary.month)
                            scope.launch { listState.animateScrollToItem(0) }
                        },
                    )
                }
            }
        }
    }

    if (showAddIncome) {
        AddIncomeDialog(
            month = state.month,
            onDismiss = { showAddIncome = false },
            onConfirm = { amount, source, date ->
                viewModel.addIncome(amount, source, date)
                showAddIncome = false
            },
        )
    }
}

@Composable
private fun MetricsGrid(summary: MonthSummary) {
    val positive = summary.saved >= 0
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Consumo total", summary.totalSpent.asMoney(), Icons.Outlined.ShoppingCart, Modifier.weight(1f))
            MetricTile(
                "Promedio diario",
                summary.dailyAverage.asMoney(),
                Icons.Outlined.CalendarToday,
                Modifier.weight(1f),
                caption = "sobre ${summary.daysCounted} días del mes",
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Ingresos", summary.totalIncome.asMoney(), Icons.Outlined.Payments, Modifier.weight(1f))
            MetricTile(
                label = if (positive) "Ahorrado" else "Déficit",
                value = abs(summary.saved).asMoney(),
                icon = if (positive) Icons.AutoMirrored.Outlined.TrendingUp else Icons.AutoMirrored.Outlined.TrendingDown,
                modifier = Modifier.weight(1f),
                accent = if (positive) Emerald else Coral,
            )
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    caption: String? = null,
    accent: Color? = null,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 1.dp,
        modifier = modifier,
    ) {
        Column(Modifier.padding(16.dp)) {
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent?.copy(alpha = 0.14f) ?: MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent ?: MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent ?: MaterialTheme.colorScheme.onSurface, maxLines = 1)
            caption?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SavingsBar(summary: MonthSummary) {
    val rate = summary.savingsRate
    val fraction by animateFloatAsState((rate ?: 0.0).coerceIn(0.0, 1.0).toFloat(), tween(700), label = "savings")
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Savings, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(10.dp))
                Text(
                    text = when {
                        rate == null -> "Registra tus ingresos para calcular tu ahorro"
                        rate >= 0 -> "Ahorraste el ${rate.asPercent()} de tus ingresos"
                        else -> "Gastaste ${(-summary.saved).asMoney()} más de lo que ingresó"
                    },
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            if (rate != null) {
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(if (rate < 0) Coral.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceContainer),
                ) {
                    Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(CircleShape).background(Emerald))
                }
            }
        }
    }
}

@Composable
private fun IncomesCard(incomes: List<Income>, onAdd: () -> Unit, onDelete: (Income) -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(vertical = 8.dp)) {
            Row(Modifier.padding(start = 18.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Ingresos del mes", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = onAdd) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Agregar")
                }
            }
            if (incomes.isEmpty()) {
                Text(
                    "Aún no registras ingresos este mes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }
            incomes.forEachIndexed { index, income ->
                if (index > 0) HorizontalDivider(Modifier.padding(start = 18.dp), color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.padding(start = 18.dp, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                        Text(income.source.ifBlank { "Ingreso" }, style = MaterialTheme.typography.titleSmall)
                        Text(income.date.asShortDate(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(income.amount.asMoney(), style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { onDelete(income) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Eliminar ingreso", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(summary: MonthSummary, selected: Boolean, onClick: () -> Unit) {
    val positive = summary.saved >= 0
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(summary.month.asMonthTitle(), style = MaterialTheme.typography.titleMedium)
                Text(
                    "Gasto ${summary.totalSpent.asMoney()} · Ingreso ${summary.totalIncome.asMoney()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "Promedio ${summary.dailyAverage.asMoney()}/día",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (positive) Icons.AutoMirrored.Outlined.TrendingUp else Icons.AutoMirrored.Outlined.TrendingDown,
                        contentDescription = null,
                        tint = if (positive) Emerald else Coral,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(
                        abs(summary.saved).asMoney(),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (positive) Emerald else Coral,
                    )
                }
                Text(
                    if (positive) "ahorrado" else "déficit",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AddIncomeDialog(month: YearMonth, onDismiss: () -> Unit, onConfirm: (Double, String, LocalDate) -> Unit) {
    var amount by rememberSaveable { mutableStateOf("") }
    var source by rememberSaveable { mutableStateOf("Sueldo") }
    var date by remember { mutableStateOf(if (month == YearMonth.now()) LocalDate.now() else month.atDay(1)) }
    val parsedAmount = amount.replace(',', '.').toDoubleOrNull()
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.Payments, contentDescription = null) },
        title = { Text("Registrar ingreso") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { input -> amount = input.filter { it.isDigit() || it == '.' || it == ',' } },
                    label = { Text("Monto") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    incomeSources.forEach { option ->
                        FilterChip(selected = source == option, onClick = { source = option }, label = { Text(option) })
                    }
                }
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text("Fuente") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
                DatePickerField("Fecha", date, { date = it })
            }
        },
        confirmButton = {
            TextButton(
                onClick = { parsedAmount?.let { onConfirm(it, source.trim(), date) } },
                enabled = parsedAmount != null && parsedAmount > 0,
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
