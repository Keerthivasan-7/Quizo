package com.keerthi.quizo.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.keerthi.quizo.ui.components.AnswerOption
import com.keerthi.quizo.ui.components.AnswerVisualState
import com.keerthi.quizo.ui.components.GradientButton
import com.keerthi.quizo.ui.components.QuestionCard
import com.keerthi.quizo.ui.components.QuizoTopBar
import com.keerthi.quizo.ui.theme.QuizoBrushes
import com.keerthi.quizo.ui.theme.Spacing
import com.keerthi.quizo.viewmodel.QuizViewModel

@Composable
fun QuestionScreen(
    categoryId: String,
    onBackClick: () -> Unit,
    onQuizFinished: (String) -> Unit,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    BackHandler { onBackClick() }

    LaunchedEffect(state.isFinished) {
        if (state.isFinished) {
            onQuizFinished(categoryId)
        }
    }

    Scaffold(
        topBar = {
            QuizoTopBar(
                title = state.category?.title ?: "Quiz",
                onBackClick = onBackClick,
                trailingIcon = Icons.Default.Close,
                onTrailingClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(QuizoBrushes.backgroundLight)
                .padding(innerPadding)
                .padding(Spacing.md)
        ) {
            // Progress Bar & Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { state.progressFraction },
                    modifier = Modifier.weight(1f).height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.Gray.copy(alpha = 0.2f),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                Spacer(Modifier.width(Spacing.md))
                Text(
                    text = "${state.secondsLeft}s",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (state.secondsLeft < 5) Color.Red else MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(Modifier.height(Spacing.md))
            
            Text(
                text = "Question ${state.currentIndex + 1} of ${state.questions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            
            Spacer(Modifier.height(Spacing.md))
            
            state.currentQuestion?.let { question ->
                QuestionCard(questionText = question.text)
                
                Spacer(Modifier.height(Spacing.lg))
                
                question.options.forEachIndexed { index, option ->
                    val visualState = when {
                        state.isAnswered && index == question.correctIndex -> AnswerVisualState.CORRECT
                        state.isAnswered && state.selectedOptionIndex == index && index != question.correctIndex -> AnswerVisualState.WRONG
                        state.selectedOptionIndex == index -> AnswerVisualState.SELECTED
                        state.isAnswered -> AnswerVisualState.DISABLED
                        else -> AnswerVisualState.IDLE
                    }
                    
                    AnswerOption(
                        label = ('A' + index),
                        text = option,
                        state = visualState,
                        onClick = { viewModel.selectAnswer(index) }
                    )
                    Spacer(Modifier.height(Spacing.sm))
                }
            }
            
            Spacer(Modifier.weight(1f))
            
            AnimatedVisibility(
                visible = state.isAnswered,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                GradientButton(
                    text = if (state.isLastQuestion) "Finish Quiz" else "Next Question",
                    onClick = { viewModel.nextQuestion() }
                )
            }
        }
    }
}
