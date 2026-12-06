package com.edwin.controltarjetas.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.edwin.controltarjetas.domain.model.ExpenseKind

data class ChartPalette(
    val series1: Color,
    val series2: Color,
    val series3: Color,
    val track: Color,
    val grid: Color,
) {
    fun kind(kind: ExpenseKind): Color = when (kind) {
        ExpenseKind.NECESIDAD -> series1
        ExpenseKind.GUSTO -> series2
        ExpenseKind.OTRO -> series3
    }

    val income: Color get() = series1
    val expense: Color get() = series2
}

private val LightChart = ChartPalette(
    series1 = Color(0xFF257DE0),
    series2 = Color(0xFFF47230),
    series3 = Color(0xFF00B894),
    track = Color(0xFFEFEAE0),
    grid = Color(0xFFE6DFD2),
)

private val DarkChart = ChartPalette(
    series1 = Color(0xFF338CED),
    series2 = Color(0xFFE76624),
    series3 = Color(0xFF00A888),
    track = Color(0xFF1D293E),
    grid = Color(0xFF283247),
)

val chartPalette: ChartPalette
    @Composable
    @ReadOnlyComposable
    get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) DarkChart else LightChart
