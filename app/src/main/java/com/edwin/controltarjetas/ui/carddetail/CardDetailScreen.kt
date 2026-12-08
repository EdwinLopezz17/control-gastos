package com.edwin.controltarjetas.ui.carddetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edwin.controltarjetas.domain.model.CreditCard
import com.edwin.controltarjetas.domain.model.Expense
import com.edwin.controltarjetas.domain.usecase.membershipDate
import com.edwin.controltarjetas.ui.common.asDayMonth
import com.edwin.controltarjetas.ui.common.asMoney
import com.edwin.controltarjetas.ui.common.asShortDate
import com.edwin.controltarjetas.domain.model.ExpenseCatalog
import com.edwin.controltarjetas.ui.components.CardFooterValue
import com.edwin.controltarjetas.ui.components.CategoryAvatar
import com.edwin.controltarjetas.ui.components.CreditCardVisual
import com.edwin.controltarjetas.ui.theme.CardTone
import com.edwin.controltarjetas.ui.theme.Champagne
import com.edwin.controltarjetas.ui.theme.Ink
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onAddExpense: (String) -> Unit,
    onOpenExpense: (String) -> Unit,
    viewModel: CardDetailViewModel = viewModel(factory = CardDetailViewModel.Factory),
) {
    val card by viewModel.card.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val currentMonth = YearMonth.now()
    val spentThisMonth = expenses.filter { YearMonth.from(it.date) == currentMonth }.sumOf { it.amount }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalle", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    card?.let { current ->
                        IconButton(onClick = { onEdit(current.id) }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Eliminar tarjeta")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { card?.let { onAddExpense(it.id) } },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Registrar gasto") },
                containerColor = Ink,
                contentColor = Champagne,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            card?.let { current ->
                item(key = "hero") { CardHero(current) }
                item(key = "stats") { CardStats(current, spentThisMonth) }
                item(key = "movements") {
                    Text(
                        "Movimientos",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 14.dp, bottom = 2.dp),
                    )
                }
            }
            if (expenses.isEmpty()) {
                item(key = "empty") { EmptyMovements() }
            }
            items(expenses, key = { it.id }) { expense ->
                ExpenseRow(
                    expense = expense,
                    onClick = { onOpenExpense(expense.id) },
                    onDelete = {
                        viewModel.deleteExpense(expense)
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val result = snackbarHostState.showSnackbar("Gasto eliminado", actionLabel = "Deshacer")
                            if (result == SnackbarResult.ActionPerformed) viewModel.restoreExpense(expense)
                        }
                    },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            icon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null) },
            title = { Text("¿Eliminar tarjeta?") },
            text = { Text("Sus gastos se conservarán en tu historial como pagos sin tarjeta. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.deleteCard(onBack)
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun CardHero(card: CreditCard) {
    val tone = when {
        card.requiresMonthlyUse -> CardTone.Pending
        else -> CardTone.Neutral
    }
    CreditCardVisual(
        alias = card.alias,
        bank = card.bank,
        lastDigits = card.lastDigits,
        tone = tone,
        height = 204.dp,
    ) {
        Row(Modifier.fillMaxWidth()) {
            CardFooterValue("Corte", "Día ${card.statementDay}")
            Spacer(Modifier.size(24.dp))
            CardFooterValue("Pago", "Día ${card.paymentDueDay}")
            Spacer(Modifier.weight(1f))
            CardFooterValue("Aviso", "${card.reminderDaysBefore} días antes", alignEnd = true)
        }
    }
}

@Composable
private fun CardStats(card: CreditCard, spentThisMonth: Double) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatTile("Este mes", spentThisMonth.asMoney(), Modifier.weight(1f))
        StatTile("Disponible", (card.creditLimit - spentThisMonth).coerceAtLeast(0.0).asMoney(), Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatTile("Línea de crédito", card.creditLimit.asMoney(), Modifier.weight(1f))
        StatTile(
            "Membresía",
            card.membershipDate(LocalDate.now())?.asDayMonth() ?: "Sin cobro",
            Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 1.dp,
        modifier = modifier,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1)
        }
    }
}

@Composable
private fun ExpenseRow(expense: Expense, onClick: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val category = expense.category.ifBlank { ExpenseCatalog.UNCATEGORIZED }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            CategoryAvatar(category)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(
                    expense.description.ifBlank { expense.subcategory.ifBlank { category } },
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                )
                Text(
                    "${expense.date.asShortDate()} · ${expense.kind.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(expense.amount.asMoney(), style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "Eliminar gasto",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyMovements() {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.AutoMirrored.Outlined.ReceiptLong,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text("Aún no hay movimientos", style = MaterialTheme.typography.titleMedium)
        Text(
            "Los gastos que pagues con esta tarjeta aparecerán aquí.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
