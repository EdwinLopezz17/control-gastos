package com.edwin.controltarjetas.ui.theme

import androidx.compose.ui.graphics.Color

enum class CardTone(val gradient: List<Color>, val accent: Color, val soft: Color) {
    Urgent(listOf(Oxblood, AlertRedBright), AlertRedBright, AlertRedSoft),
    Pending(listOf(Wine, Garnet), AlertRed, AlertRedSoft),
    Consumed(listOf(EmeraldDeep, Emerald), Emerald, EmeraldSoft),
    Neutral(listOf(Ink, Midnight), Champagne, ChampagneMist),
}
