package com.edwin.controltarjetas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.edwin.controltarjetas.domain.model.ExpenseCatalog

fun categoryIcon(category: String): ImageVector = when (category) {
    "Alimentación" -> Icons.Outlined.Restaurant
    "Transporte" -> Icons.Outlined.DirectionsCar
    "Vivienda" -> Icons.Outlined.Home
    "Salud" -> Icons.Outlined.HealthAndSafety
    "Entretenimiento" -> Icons.Outlined.TheaterComedy
    "Compras" -> Icons.Outlined.ShoppingBag
    "Educación" -> Icons.Outlined.School
    "Servicios" -> Icons.Outlined.Wifi
    "Viajes" -> Icons.Outlined.Flight
    "Otros", ExpenseCatalog.UNCATEGORIZED, "Resto" -> Icons.AutoMirrored.Outlined.ReceiptLong
    else -> Icons.AutoMirrored.Outlined.Label
}

@Composable
fun CategoryAvatar(category: String, size: Dp = 42.dp) {
    Box(
        Modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            categoryIcon(category),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(size * 0.48f),
        )
    }
}
