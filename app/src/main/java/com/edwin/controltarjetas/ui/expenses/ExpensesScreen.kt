package com.edwin.controltarjetas.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edwin.controltarjetas.domain.model.ExpenseCatalog
import com.edwin.controltarjetas.domain.model.ExpenseKind
import com.edwin.controltarjetas.ui.common.asDayLabel
import com.edwin.controltarjetas.ui.common.asMoney
import com.edwin.controltarjetas.ui.components.CategoryAvatar
import com.edwin.controltarjetas.ui.components.MonthSelector
import com.edwin.controltarjetas.ui.components.ScreenHeader
import com.edwin.controltarjetas.ui.theme.Champagne
import com.edwin.controltarjetas.ui.theme.Ink
import com.edwin.controltarjetas.ui.theme.chartPalette

@Composable
fun ExpensesScreen(
    onAddExpense: () -> Unit,
    onOpenExpense: (String) -> Unit,
    viewModel: ExpensesViewModel = viewModel(factory = ExpensesViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddExpense,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Registrar gasto") },
                containerColor = Ink,
                contentColor = Champagne,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header") {
                ScreenHeader(overline = "Registro diario", title = "Gastos")
            }
            item(key = "month") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MonthSelector(state.month, viewModel::previousMonth, viewModel::nextMonth)
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(state.monthTotal.asMoney(), style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${state.count} ${if (state.count == 1) "movimiento" else "movimientos"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item(key = "filters") { KindFilters(state.filter, viewModel::setFilter) }

            when {
                state.isLoading -> item(key = "loading") {
                    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                    }
                }
                state.days.isEmpty() -> item(key = "empty") { EmptyExpenses(filtered = state.filter != null) }
                else -> state.days.forEach { day ->
                    item(key = "day-${day.date}") {
                        DayCard(day, onOpenExpense, Modifier.animateItem())
                    }
                }
            }
        }
    }
}

@Composable
private fun KindFilters(selected: ExpenseKind?, onSelect: (ExpenseKind?) -> Unit) {
    val palette = chartPalette
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text("Todos") })
        }
        items(ExpenseKind.entries) { kind ->
            FilterChip(
                selected = selected == kind,
                onClick = { onSelect(if (selected == kind) null else kind) },
                label = { Text(kind.label) },
                leadingIcon = { Box(Modifier.size(10.dp).clip(CircleShape).background(palette.kind(kind))) },
            )
        }
    }
}

@Composable
private fun DayCard(day: DayGroup, onOpenExpense: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(Modifier.padding(horizontal = 4.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                day.date.asDayLabel().uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
            Text(day.total.asMoney(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 1.dp,
        ) {
            Column {
                day.items.forEachIndexed { index, item ->
                    if (index > 0) HorizontalDivider(Modifier.padding(start = 70.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    ExpenseRow(item, onClick = { onOpenExpense(item.expense.id) })
                }
            }
        }
    }
}

@Composable
private fun ExpenseRow(item: ExpenseItem, onClick: () -> Unit) {
    val expense = item.expense
    val palette = chartPalette
    val category = expense.category.ifBlank { ExpenseCatalog.UNCATEGORIZED }
    val title = expense.description.ifBlank { expense.subcategory.ifBlank { category } }
    val detail = listOf(category, expense.subcategory).filter { it.isNotBlank() && it != title }.joinToString(" · ")

    Surface(onClick = onClick, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            CategoryAvatar(category)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOf(detail, item.paymentLabel).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(expense.amount.asMoney(), style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(palette.kind(expense.kind)))
                    Spacer(Modifier.width(4.dp))
                    Text(expense.kind.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun EmptyExpenses(filtered: Boolean) {
    Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            Icons.AutoMirrored.Outlined.ReceiptLong,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            if (filtered) "Nada de este tipo este mes" else "Sin gastos este mes",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            "Registra cada gasto para ver tu análisis y cuánto ahorras.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
