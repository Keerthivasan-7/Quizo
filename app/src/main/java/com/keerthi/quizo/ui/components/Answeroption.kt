package com.keerthi.quizo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.keerthi.quizo.ui.theme.CardWhite
import com.keerthi.quizo.ui.theme.ErrorRed
import com.keerthi.quizo.ui.theme.ErrorRedLight
import com.keerthi.quizo.ui.theme.Primary
import com.keerthi.quizo.ui.theme.Radius
import com.keerthi.quizo.ui.theme.SuccessGreen
import com.keerthi.quizo.ui.theme.SuccessGreenLight

enum class AnswerVisualState { IDLE, SELECTED, CORRECT, WRONG, DISABLED }

@Composable
fun AnswerOption(
    label: Char,
    text: String,
    state: AnswerVisualState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }

    val backgroundColor by animateColorAsState(
        targetValue = when (state) {
            AnswerVisualState.CORRECT -> SuccessGreenLight
            AnswerVisualState.WRONG -> ErrorRedLight
            AnswerVisualState.SELECTED -> Primary.copy(alpha = 0.12f)
            else -> CardWhite
        },
        label = "answerBg",
    )
    val borderColor by animateColorAsState(
        targetValue = when (state) {
            AnswerVisualState.CORRECT -> SuccessGreen
            AnswerVisualState.WRONG -> ErrorRed
            AnswerVisualState.SELECTED -> Primary
            else -> Color.Transparent
        },
        label = "answerBorder",
    )
    val scale by animateFloatAsState(
        targetValue = if (state == AnswerVisualState.SELECTED || state == AnswerVisualState.CORRECT) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.5f),
        label = "answerScale",
    )
    val elevation by animateDpAsState(
        targetValue = if (state == AnswerVisualState.IDLE) 2.dp else 6.dp,
        label = "answerElevation",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(Radius.md))
            .background(backgroundColor)
            .border(width = 1.5.dp, color = borderColor, shape = RoundedCornerShape(Radius.md))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = state == AnswerVisualState.IDLE || state == AnswerVisualState.SELECTED,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    when (state) {
                        AnswerVisualState.CORRECT -> SuccessGreen
                        AnswerVisualState.WRONG -> ErrorRed
                        AnswerVisualState.SELECTED -> Primary
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label.toString(),
                color = if (state == AnswerVisualState.IDLE) MaterialTheme.colorScheme.onSurface else Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Box(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
            Text(text = text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        }
        if (state == AnswerVisualState.CORRECT) {
            Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = SuccessGreen)
        } else if (state == AnswerVisualState.WRONG) {
            Icon(Icons.Filled.Cancel, contentDescription = "Wrong", tint = ErrorRed)
        }
    }
}