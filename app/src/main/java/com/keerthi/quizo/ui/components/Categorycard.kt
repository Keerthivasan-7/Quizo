package com.keerthi.quizo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.keerthi.quizo.model.Category
import com.keerthi.quizo.model.Difficulty
import com.keerthi.quizo.ui.theme.DifficultyEasy
import com.keerthi.quizo.ui.theme.DifficultyHard
import com.keerthi.quizo.ui.theme.DifficultyMedium
import com.keerthi.quizo.ui.theme.QuizoBrushes
import com.keerthi.quizo.ui.theme.Radius
import com.keerthi.quizo.utils.pressScale


fun difficultyColor(difficulty: Difficulty): Color = when (difficulty) {
    Difficulty.EASY -> DifficultyEasy
    Difficulty.MEDIUM -> DifficultyMedium
    Difficulty.HARD -> DifficultyHard
}

/** Vertical category tile used in the horizontal home-screen carousel. */
@Composable
fun CategoryCard(
    category: Category,
    categoryIndex: Int,
    isCompleted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .width(148.dp)
            .pressScale(interactionSource = interactionSource)
            .clip(RoundedCornerShape(Radius.card))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(QuizoBrushes.categoryTint(categoryIndex)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = CategoryIcons.emojiFor(category.icon), style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = category.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${category.questionCount} Qs • ${category.estimatedMinutes} min",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            DifficultyPill(category.difficulty)
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Completed",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun DifficultyPill(difficulty: Difficulty) {
    val color = difficultyColor(difficulty)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(text = difficulty.label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Medium)
    }
}

/** Maps a semantic icon key to an emoji glyph, avoiding a large custom icon-asset pipeline
 * while still giving each category a distinct, colorful visual identity. */
object CategoryIcons {
    private val map = mapOf(
        "science" to "🔬",
        "football" to "⚽",
        "space" to "🚀",
        "technology" to "💻",
        "movies" to "🎬",
        "history" to "🏛️",
        "geography" to "🌍",
        "programming" to "👨‍💻",
        "mathematics" to "➗",
        "nature" to "🌿",
        "music" to "🎵",
        "general_knowledge" to "🧠",
    )

    fun emojiFor(key: String): String = map[key] ?: "❓"
}