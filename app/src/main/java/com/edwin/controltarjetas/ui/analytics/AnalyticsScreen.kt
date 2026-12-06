package com.edwin.controltarjetas.ui.analytics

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edwin.controltarjetas.domain.model.ExpenseKind
import com.edwin.controltarjetas.ui.common.asDayMonth
import com.edwin.controltarjetas.ui.common.asMoney
import com.edwin.controltarjetas.ui.components.CategoryBarsChart
import com.edwin.controltarjetas.ui.components.ChartCard
import com.edwin.controltarjetas.ui.components.DailySpendingChart
import com.edwin.controltarjetas.ui.components.IncomeVsExpenseChart
import com.edwin.controltarjetas.ui.components.KindSplitChart
import com.edwin.controltarjetas.ui.components.MonthSelector
import com.edwin.controltarjetas.ui.components.ScreenHeader
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(viewModel: AnalyticsViewModel = viewModel(factory = AnalyticsViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") { ScreenHeader(overline = "Tus patrones", title = "Análisis") }
            item(key = "month") { MonthSelector(state.month, viewModel::previousMonth, viewModel::nextMonth) }

            if (!state.hasExpenses) {
                item(key = "empty") { EmptyAnalytics() }
            } else {
                item(key = "insights") { Insights(state) }
                item(key = "kind") {
                    ChartCard("¿En qué se va tu dinero?", "Necesidades, gustos y otros gastos") {
                        KindSplitChart(state.byKind)
                    }
                }
                item(key = "category") {
                    ChartCard("Por categoría", "Ordenado de mayor a menor") {
                        CategoryBarsChart(state.byCategory)
                    }
                }
                item(key = "daily") {
                    ChartCard("Gasto diario", "La línea punteada es tu promedio diario") {
                        DailySpendingChart(state.month, state.daily, state.summary?.dailyAverage ?: 0.0)
                    }
                }
            }
            if (state.trend.any { it.totalIncome > 0 || it.totalSpent > 0 }) {
                item(key = "trend") {
                    ChartCard("Ingresos vs. gastos", "Últimos ${state.trend.size} meses · toca un mes para ver el detalle") {
                        IncomeVsExpenseChart(state.trend)
                    }
                }
            }
        }
    }
}

@Composable
private fun Insights(state: AnalyticsUiState) {
    val summary = state.summary ?: return
    val total = summary.totalSpent
    val gustoShare = if (total > 0) ((state.byKind[ExpenseKind.GUSTO] ?: 0.0) / total * 100).roundToInt() else 0
    val topCategory = state.byCategory.firstOrNull()
    val messages = buildList {
        add("Gastas en promedio ${summary.dailyAverage.asMoney()} por día.")
        topCategory?.let { add("Tu mayor rubro es ${it.category}: ${it.amount.asMoney()}.") }
        add("El $gustoShare% de tu gasto fue en gustos.")
        state.topDay?.let { (day, amount) ->
            add("Tu día más caro fue el ${state.month.atDay(day).asDayMonth()} con ${amount.asMoney()}.")
        }
    }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(8.dp))
                Text("Lo más importante", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
            messages.forEach { message ->
                Text("•  $message", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    }
}

@Composable
private fun EmptyAnalytics() {
    Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Outlined.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(12.dp))
        Text("Aún no hay datos este mes", style = MaterialTheme.typography.titleLarge)
        Text(
            "Cuando registres gastos verás aquí tus gráficas y patrones.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
