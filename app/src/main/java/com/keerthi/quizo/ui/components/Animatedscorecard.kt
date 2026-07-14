package com.keerthi.quizo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.keerthi.quizo.ui.theme.QuizoBrushes
import com.keerthi.quizo.ui.theme.Radius
import com.keerthi.quizo.utils.animateCountUp


/** Rounded pill in the top bar showing the animated total score. */
@Composable
fun ScoreChip(score: Int, modifier: Modifier = Modifier) {
    val animated = animateCountUp(score)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(QuizoBrushes.accentButton)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Icon(imageVector = Icons.Filled.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier)
        Text(
            text = " $animated",
            color = Color.White,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}