package com.edwin.controltarjetas.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.edwin.controltarjetas.ui.theme.CardNumberStyle
import com.edwin.controltarjetas.ui.theme.CardTone

@Composable
fun CreditCardVisual(
    alias: String,
    bank: String,
    lastDigits: String,
    tone: CardTone,
    modifier: Modifier = Modifier,
    height: Dp = 188.dp,
    badge: @Composable (() -> Unit)? = null,
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(Brush.linearGradient(tone.gradient, start = Offset.Zero, end = Offset.Infinite))
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.06f), radius = size.height * 0.95f, center = Offset(size.width * 1.02f, -size.height * 0.1f))
            drawCircle(Color.White.copy(alpha = 0.04f), radius = size.height * 0.7f, center = Offset(size.width * 0.82f, size.height * 1.15f))
        }
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = bank.ifBlank { "Tarjeta" }.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                badge?.invoke()
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = alias.ifBlank { "Mi tarjeta" },
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CardChip()
                Text(
                    text = "••••  ${lastDigits.ifBlank { "0000" }}",
                    style = CardNumberStyle,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }
            Spacer(Modifier.weight(1f))
            footer()
        }
    }
}

@Composable
private fun CardChip() {
    Box(
        Modifier
            .size(width = 30.dp, height = 22.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.2f))))
            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(5.dp)),
    )
}

@Composable
fun CardFooterValue(label: String, value: String, modifier: Modifier = Modifier, alignEnd: Boolean = false) {
    Column(modifier, horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
        Text(value, style = MaterialTheme.typography.titleSmall, color = Color.White)
    }
}
