package com.edwin.controltarjetas.ui.expenseform

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edwin.controltarjetas.domain.model.ExpenseCatalog
import com.edwin.controltarjetas.domain.model.ExpenseKind
import com.edwin.controltarjetas.ui.components.DatePickerField
import com.edwin.controltarjetas.ui.components.FormSection
import com.edwin.controltarjetas.ui.components.categoryIcon
import com.edwin.controltarjetas.ui.theme.Champagne
import com.edwin.controltarjetas.ui.theme.Ink
import com.edwin.controltarjetas.ui.theme.chartPalette
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormScreen(
    onDone: () -> Unit,
    viewModel: ExpenseFormViewModel = viewModel(factory = ExpenseFormViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val cards by viewModel.cards.collectAsStateWithLifecycle()
    val customCategories by viewModel.customCategories.collectAsStateWithLifecycle()
    var showNewCategory by rememberSaveable { mutableStateOf(false) }
    var categoryToDelete by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.done) { if (state.done) onDone() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(if (viewModel.isEditing) "Editar gasto" else "Nuevo gasto", style = MaterialTheme.typography.titleMedium)
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (viewModel.isEditing) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Eliminar gasto")
                        }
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
                    Text(
                        when {
                            viewModel.isEditing -> "Guardar cambios"
                            state.category.isBlank() -> "Elige una categoría"
                            else -> "Registrar gasto"
                        },
                    )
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
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            AmountInput(
                value = state.amount,
                autoFocus = !viewModel.isEditing,
                onValueChange = { input ->
                    viewModel.update { it.copy(amount = input.filter { c -> c.isDigit() || c == '.' || c == ',' }) }
                },
            )

            FormSection("Tipo de gasto") {
                KindSelector(state.kind) { kind -> viewModel.update { it.copy(kind = kind) } }
            }

            FormSection("Categoría") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val known = ExpenseCatalog.categories.keys + customCategories
                    val orphan = state.category.takeIf { it.isNotBlank() && it !in known }
                    (known + listOfNotNull(orphan)).forEach { category ->
                        FilterChip(
                            selected = state.category == category,
                            onClick = { viewModel.selectCategory(category) },
                            label = { Text(category) },
                            leadingIcon = { Icon(categoryIcon(category), contentDescription = null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                    AssistChip(
                        onClick = { showNewCategory = true },
                        label = { Text("Nueva") },
                        leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                }
                if (state.category in customCategories) {
                    TextButton(
                        onClick = { categoryToDelete = state.category },
                        contentPadding = PaddingValues(horizontal = 4.dp),
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Eliminar categoría «${state.category}»", style = MaterialTheme.typography.labelMedium)
                    }
                }
                val suggestions = ExpenseCatalog.subcategoriesOf(state.category)
                if (suggestions.isNotEmpty()) {
                    Text("Subcategoría", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        suggestions.forEach { subcategory ->
                            FilterChip(
                                selected = state.subcategory == subcategory,
                                onClick = {
                                    viewModel.update { it.copy(subcategory = if (it.subcategory == subcategory) "" else subcategory) }
                                },
                                label = { Text(subcategory) },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = state.subcategory,
                    onValueChange = { v -> viewModel.update { it.copy(subcategory = v) } },
                    label = { Text(if (suggestions.isEmpty()) "Subcategoría" else "Otra subcategoría") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            FormSection("Detalle") {
                OutlinedTextField(
                    value = state.description,
                    onValueChange = { v -> viewModel.update { it.copy(description = v) } },
                    label = { Text("Descripción (opcional)") },
                    placeholder = { Text("Ej. Almuerzo con el equipo") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth(),
                )
                DatePickerField("Fecha", state.date, { date -> viewModel.update { it.copy(date = date) } })
            }

            FormSection("Medio de pago") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(
                        selected = state.cardId == null,
                        onClick = { viewModel.update { it.copy(cardId = null) } },
                        label = { Text("Efectivo / débito") },
                        leadingIcon = { Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    )
                    cards.forEach { card ->
                        FilterChip(
                            selected = state.cardId == card.id,
                            onClick = { viewModel.update { it.copy(cardId = card.id) } },
                            label = { Text("${card.alias} ·${card.lastDigits}") },
                            leadingIcon = { Icon(Icons.Outlined.CreditCard, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                }
                if (state.cardId != null) {
                    Text(
                        "Este gasto cuenta como consumo del mes de la tarjeta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showNewCategory) {
        NewCategoryDialog(
            validate = viewModel::categoryNameError,
            onDismiss = { showNewCategory = false },
            onConfirm = { name ->
                viewModel.addCategory(name)
                showNewCategory = false
            },
        )
    }

    categoryToDelete?.let { name ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            icon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null) },
            title = { Text("¿Eliminar «$name»?") },
            text = { Text("Dejará de aparecer como opción. Los gastos que ya registraste con ella la conservan.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCategory(name)
                    categoryToDelete = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { categoryToDelete = null }) { Text("Cancelar") } },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            icon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null) },
            title = { Text("¿Eliminar gasto?") },
            text = { Text("Se quitará de tus registros y de los análisis del mes.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete()
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun NewCategoryDialog(validate: (String) -> String?, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var touched by rememberSaveable { mutableStateOf(false) }
    val error = validate(name)
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(categoryIcon(name), contentDescription = null) },
        title = { Text("Nueva categoría") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    touched = true
                },
                label = { Text("Nombre") },
                placeholder = { Text("Ej. Hijos, Negocio, Auto") },
                singleLine = true,
                isError = touched && error != null,
                supportingText = { if (touched && error != null) Text(error) },
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (error == null) onConfirm(name) }),
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }, enabled = error == null) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun AmountInput(value: String, autoFocus: Boolean, onValueChange: (String) -> Unit) {
    val focusRequester = remember { FocusRequester() }
    val currencySymbol = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()).currency?.symbol.orEmpty() }
    LaunchedEffect(autoFocus) { if (autoFocus) focusRequester.requestFocus() }

    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("MONTO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                currencySymbol,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.size(8.dp))
            Box(contentAlignment = Alignment.Center) {
                if (value.isEmpty()) {
                    Text("0.00", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.outline)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.displaySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.secondary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    modifier = Modifier.focusRequester(focusRequester),
                )
            }
        }
    }
}

@Composable
private fun KindSelector(selected: ExpenseKind, onSelect: (ExpenseKind) -> Unit) {
    val palette = chartPalette
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        ExpenseKind.entries.forEachIndexed { index, kind ->
            SegmentedButton(
                selected = selected == kind,
                onClick = { onSelect(kind) },
                shape = SegmentedButtonDefaults.itemShape(index, ExpenseKind.entries.size),
                icon = {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(palette.kind(kind)))
                },
                label = { Text(kind.label) },
            )
        }
    }
    Text(
        text = when (selected) {
            ExpenseKind.NECESIDAD -> "Lo indispensable: comida, vivienda, salud, transporte."
            ExpenseKind.GUSTO -> "Lo que disfrutas pero podrías evitar."
            ExpenseKind.OTRO -> "Imprevistos, regalos u otros movimientos."
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
