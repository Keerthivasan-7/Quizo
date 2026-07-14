package com.keerthi.quizo.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.keerthi.quizo.data.CategoryCatalog
import com.keerthi.quizo.ui.components.CategoryIcons
import com.keerthi.quizo.ui.components.DifficultyPill
import com.keerthi.quizo.ui.components.GradientButton
import com.keerthi.quizo.ui.components.QuizoTopBar
import com.keerthi.quizo.ui.theme.QuizoBrushes
import com.keerthi.quizo.ui.theme.Spacing
import com.keerthi.quizo.viewmodel.HomeViewModel

@Composable
fun QuizDetailScreen(
    categoryId: String,
    onBackClick: () -> Unit,
    onStartQuiz: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val category = CategoryCatalog.byId(categoryId) ?: return
    val state by viewModel.uiState.collectAsState()
    val isFavorite = state.favoriteIds.contains(categoryId)
    val categoryIndex = CategoryCatalog.categories.indexOf(category)

    Scaffold(
        topBar = {
            QuizoTopBar(
                title = "Quiz Detail",
                onBackClick = onBackClick,
                trailingIcon = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                onTrailingClick = { viewModel.toggleFavorite(categoryId) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(QuizoBrushes.backgroundLight)
                .padding(innerPadding)
                .padding(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(Spacing.lg))
            
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(QuizoBrushes.categoryTint(categoryIndex)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = CategoryIcons.emojiFor(category.icon),
                    style = MaterialTheme.typography.displayLarge
                )
            }
            
            Spacer(Modifier.height(Spacing.lg))
            
            Text(
                text = category.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(Modifier.height(Spacing.xs))
            
            DifficultyPill(category.difficulty)
            
            Spacer(Modifier.height(Spacing.xl))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DetailStat(
                    label = "Questions",
                    value = "${category.questionCount} Qs",
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color.Gray.copy(alpha = 0.2f)))
                DetailStat(
                    label = "Duration",
                    value = "${category.estimatedMinutes} min",
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color.Gray.copy(alpha = 0.2f)))
                DetailStat(
                    label = "Total Points",
                    value = "${category.maxScore} pts",
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(Modifier.weight(1f))
            
            Text(
                text = "Are you ready to test your knowledge in ${category.title}? You'll have ${category.questionCount} questions to answer.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(horizontal = Spacing.md),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Spacer(Modifier.height(Spacing.xl))
            
            GradientButton(
                text = "Start Quiz",
                onClick = { onStartQuiz(categoryId) }
            )
            
            Spacer(Modifier.height(Spacing.lg))
        }
    }
}

@Composable
private fun DetailStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
