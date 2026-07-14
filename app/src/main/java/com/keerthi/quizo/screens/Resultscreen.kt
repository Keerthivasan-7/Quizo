package com.keerthi.quizo.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.keerthi.quizo.ui.components.GradientButton
import com.keerthi.quizo.ui.components.SecondaryButton
import com.keerthi.quizo.ui.components.StatCard
import com.keerthi.quizo.ui.theme.QuizoBrushes
import com.keerthi.quizo.ui.theme.Spacing
import com.keerthi.quizo.ui.theme.SuccessGreen
import com.keerthi.quizo.ui.theme.ErrorRed
import com.keerthi.quizo.viewmodel.QuizViewModel

@Composable
fun ResultScreen(
    onHomeClick: () -> Unit,
    onReplayClick: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val result = state.result ?: return

    BackHandler { onHomeClick() }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(QuizoBrushes.backgroundLight)
                .padding(innerPadding)
                .padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(Spacing.xl))
            
            Text(
                text = "Quiz Completed!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(Modifier.height(Spacing.md))
            
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${result.pointsEarned}",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Points",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
                }
            }
            
            Spacer(Modifier.height(Spacing.xl))
            
            Text(
                text = "You answered ${result.correctCount} questions correctly out of ${result.totalQuestions}",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            Spacer(Modifier.height(Spacing.xl))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                StatCard(
                    label = "Correct",
                    value = result.correctCount,
                    accentColor = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Wrong",
                    value = result.wrongCount,
                    accentColor = ErrorRed,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(Modifier.height(Spacing.md))
            
            StatCard(
                label = "Accuracy",
                value = result.accuracyPercent,
                accentColor = MaterialTheme.colorScheme.secondary,
                suffix = "%"
            )
            
            Spacer(Modifier.weight(1f))
            
            GradientButton(
                text = "Back to Home",
                onClick = onHomeClick
            )
            
            Spacer(Modifier.height(Spacing.sm))
            
            SecondaryButton(
                text = "Play Again",
                onClick = {
                    viewModel.replayQuiz()
                    onReplayClick()
                }
            )
            
            Spacer(Modifier.height(Spacing.md))
        }
    }
}
