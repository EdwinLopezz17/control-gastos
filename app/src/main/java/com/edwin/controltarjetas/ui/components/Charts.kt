package com.edwin.controltarjetas.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edwin.controltarjetas.domain.model.ExpenseKind
import com.edwin.controltarjetas.domain.usecase.CategoryTotal
import com.edwin.controltarjetas.domain.usecase.MonthSummary
import com.edwin.controltarjetas.ui.common.AppLocale
import com.edwin.controltarjetas.ui.common.asDayMonth
import com.edwin.controltarjetas.ui.common.asMoney
import com.edwin.controltarjetas.ui.common.asMonthTitle
import com.edwin.controltarjetas.ui.theme.chartPalette
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlin.math.min
import kotlin.math.roundToInt

private val shortMonthFormat = DateTimeFormatter.ofPattern("MMM", AppLocale)

@Composable
fun ChartCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(18.dp))
            content()
        }
    }
}

@Composable
fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun KindSplitChart(totals: Map<ExpenseKind, Double>) {
    val palette = chartPalette
    val total = totals.values.sum()
    val description = totals.entries.joinToString { "${it.key.label} ${it.value.asMoney()}" }

    Canvas(
        Modifier
            .fillMaxWidth()
            .height(14.dp)
            .semantics { contentDescription = "Distribución por tipo: $description" },
    ) {
        val radius = CornerRadius(4.dp.toPx())
        val parts = totals.filterValues { it > 0 }
        if (total <= 0 || parts.isEmpty()) {
            drawRoundRect(palette.track, cornerRadius = radius)
            return@Canvas
        }
        val gap = 2.dp.toPx()
        val available = size.width - gap * (parts.size - 1)
        var x = 0f
        parts.forEach { (kind, value) ->
            val width = available * (value / total).toFloat()
            drawRoundRect(
                color = palette.kind(kind),
                topLeft = Offset(x, 0f),
                size = Size(width, size.height),
                cornerRadius = radius,
            )
            x += width + gap
        }
    }
    Spacer(Modifier.height(16.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        totals.forEach { (kind, amount) ->
            val percent = if (total > 0) (amount / total * 100).roundToInt() else 0
            Row(verticalAlignment = Alignment.CenterVertically) {
                LegendDot(palette.kind(kind), kind.label)
                Spacer(Modifier.weight(1f))
                Text("$percent%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(12.dp))
                Text(amount.asMoney(), style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
fun CategoryBarsChart(items: List<CategoryTotal>) {
    val palette = chartPalette
    val max = items.maxOfOrNull { it.amount }?.takeIf { it > 0 } ?: 1.0
    val total = items.sumOf { it.amount }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        items.forEach { item ->
            val fraction by animateFloatAsState((item.amount / max).toFloat(), tween(600), label = "bar")
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryAvatar(item.category, size = 34.dp)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Row {
                        Text(item.category, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Text(item.amount.asMoney(), style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(palette.track),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(fraction)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(palette.series1),
                            )
                        }
                        Text(
                            text = "${if (total > 0) (item.amount / total * 100).roundToInt() else 0}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(44.dp).padding(start = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailySpendingChart(month: YearMonth, values: List<Double>, average: Double) {
    val palette = chartPalette
    val measurer = rememberTextMeasurer()
    val axisStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 0.sp,
    )
    val referenceColor = MaterialTheme.colorScheme.onSurfaceVariant
    var selected by remember(values) { mutableStateOf<Int?>(null) }

    val current = selected
    Text(
        text = if (current != null) "${month.atDay(current + 1).asDayMonth()} · ${values[current].asMoney()}"
        else "Toca una barra para ver el gasto del día",
        style = MaterialTheme.typography.labelLarge,
        color = if (current != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(12.dp))
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(170.dp)
            .semantics { contentDescription = "Gasto diario de ${month.asMonthTitle()}, promedio ${average.asMoney()}" }
            .pointerInput(values) {
                detectTapGestures { offset ->
                    val index = (offset.x / (size.width / values.size.toFloat())).toInt().coerceIn(values.indices)
                    selected = if (selected == index) null else index
                }
            },
    ) {
        val labelSpace = 20.dp.toPx()
        val chartHeight = size.height - labelSpace
        val max = maxOf(values.maxOrNull() ?: 0.0, average).takeIf { it > 0 } ?: 1.0
        val slot = size.width / values.size
        val gap = 2.dp.toPx()
        val barWidth = (slot - gap).coerceAtLeast(1f)

        drawLine(palette.grid, Offset(0f, chartHeight), Offset(size.width, chartHeight), 1.dp.toPx())
        values.forEachIndexed { index, value ->
            if (value <= 0) return@forEachIndexed
            val height = (value / max * chartHeight).toFloat().coerceAtLeast(2.dp.toPx())
            val dimmed = current != null && current != index
            drawBar(
                color = if (dimmed) palette.series1.copy(alpha = 0.3f) else palette.series1,
                left = index * slot + gap / 2,
                bottom = chartHeight,
                width = barWidth,
                height = height,
                radius = 4.dp.toPx(),
            )
        }
        if (average > 0) {
            val y = chartHeight - (average / max * chartHeight).toFloat()
            drawLine(
                color = referenceColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
            )
            val label = measurer.measure("Promedio", axisStyle)
            drawText(label, topLeft = Offset(size.width - label.size.width, (y - label.size.height - 2.dp.toPx()).coerceAtLeast(0f)))
        }
        listOf(1, 8, 15, 22, values.size).forEach { day ->
            drawAxisLabel(measurer, day.toString(), axisStyle, centerX = (day - 1) * slot + slot / 2, top = chartHeight + 4.dp.toPx())
        }
    }
}

@Composable
fun IncomeVsExpenseChart(months: List<MonthSummary>) {
    val palette = chartPalette
    val measurer = rememberTextMeasurer()
    val axisStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 0.sp,
    )
    var selected by remember(months) { mutableStateOf(months.lastIndex) }
    val current = months.getOrNull(selected)

    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LegendDot(palette.income, "Ingresos")
        LegendDot(palette.expense, "Gastos")
    }
    Spacer(Modifier.height(10.dp))
    if (current != null) {
        Text(current.month.asMonthTitle(), style = MaterialTheme.typography.labelLarge)
        Text(
            text = "Ingresos ${current.totalIncome.asMoney()} · Gastos ${current.totalSpent.asMoney()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Spacer(Modifier.height(12.dp))
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(170.dp)
            .semantics { contentDescription = "Ingresos y gastos de los últimos ${months.size} meses" }
            .pointerInput(months) {
                detectTapGestures { offset ->
                    selected = (offset.x / (size.width / months.size.toFloat())).toInt().coerceIn(months.indices)
                }
            },
    ) {
        val labelSpace = 20.dp.toPx()
        val chartHeight = size.height - labelSpace
        val max = months.maxOfOrNull { maxOf(it.totalIncome, it.totalSpent) }?.takeIf { it > 0 } ?: 1.0
        val slot = size.width / months.size
        val gap = 2.dp.toPx()
        val barWidth = min(slot * 0.3f, 22.dp.toPx())

        drawLine(palette.grid, Offset(0f, chartHeight), Offset(size.width, chartHeight), 1.dp.toPx())
        months.forEachIndexed { index, summary ->
            val alpha = if (index == selected) 1f else 0.35f
            val groupLeft = index * slot + (slot - barWidth * 2 - gap) / 2
            listOf(summary.totalIncome to palette.income, summary.totalSpent to palette.expense)
                .forEachIndexed { position, (value, color) ->
                    if (value <= 0) return@forEachIndexed
                    drawBar(
                        color = color.copy(alpha = alpha),
                        left = groupLeft + position * (barWidth + gap),
                        bottom = chartHeight,
                        width = barWidth,
                        height = (value / max * chartHeight).toFloat().coerceAtLeast(2.dp.toPx()),
                        radius = 4.dp.toPx(),
                    )
                }
            drawAxisLabel(
                measurer,
                summary.month.format(shortMonthFormat).replace(".", ""),
                axisStyle,
                centerX = index * slot + slot / 2,
                top = chartHeight + 4.dp.toPx(),
            )
        }
    }
}

private fun DrawScope.drawBar(color: Color, left: Float, bottom: Float, width: Float, height: Float, radius: Float) {
    val corner = CornerRadius(min(radius, width / 2))
    val path = Path().apply {
        addRoundRect(
            RoundRect(
                left = left,
                top = bottom - height,
                right = left + width,
                bottom = bottom,
                topLeftCornerRadius = corner,
                topRightCornerRadius = corner,
                bottomRightCornerRadius = CornerRadius.Zero,
                bottomLeftCornerRadius = CornerRadius.Zero,
            ),
        )
    }
    drawPath(path, color)
}

private fun DrawScope.drawAxisLabel(measurer: TextMeasurer, text: String, style: TextStyle, centerX: Float, top: Float) {
    val layout = measurer.measure(text, style)
    val x = (centerX - layout.size.width / 2).coerceIn(0f, size.width - layout.size.width)
    drawText(layout, topLeft = Offset(x, top))
}
