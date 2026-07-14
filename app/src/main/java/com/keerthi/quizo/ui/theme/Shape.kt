package com.keerthi.quizo.ui.theme


import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
// 8dp spacing system used across the app
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 40.dp
}

// Corner radii per spec (20-30dp) plus a couple of small helpers
object Radius {
    val sm = 12.dp
    val md = 16.dp
    val card = 24.dp
    val cardLarge = 28.dp
    val pill = 100.dp
}

val QuizoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(Radius.md),
    large = RoundedCornerShape(Radius.card),
    extraLarge = RoundedCornerShape(Radius.cardLarge),
)