package com.keerthi.quizo.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.keerthi.quizo.data.CategoryCatalog
import com.keerthi.quizo.ui.components.CategoryCard
import com.keerthi.quizo.ui.components.ContinueQuizCard
import com.keerthi.quizo.ui.components.DailyChallengeCard
import com.keerthi.quizo.ui.components.ProgressCard
import com.keerthi.quizo.ui.components.RecentlyCompletedRow
import com.keerthi.quizo.ui.components.ScoreChip
import com.keerthi.quizo.ui.theme.QuizoBrushes
import com.keerthi.quizo.ui.theme.Spacing
import com.keerthi.quizo.viewmodel.HomeViewModel


@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onCategoryClick: (String) -> Unit,
    onSeeAllCategories: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(QuizoBrushes.backgroundLight)
            .padding(horizontal = Spacing.md),
    ) {
        Spacer(Modifier.height(Spacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    "Hello, ${state.userName} \uD83D\uDC4B",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Ready for today's quiz?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                )
            }
            ScoreChip(score = state.totalScore)
        }

        Spacer(Modifier.height(Spacing.lg))

        androidx.compose.foundation.lazy.LazyColumn(
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            contentPadding = PaddingValues(bottom = 120.dp),
        ) {
            item {
                ProgressCard(progress = state.progress)
            }

            state.continueCategory?.let { category ->
                item {
                    val index = state.categories.indexOf(category).coerceAtLeast(0)
                    ContinueQuizCard(category = category, categoryIndex = index, onClick = { onCategoryClick(category.id) })
                }
            }

            item {
                DailyChallengeCard(
                    category = state.dailyChallengeCategory,
                    categoryIndex = state.categories.indexOf(state.dailyChallengeCategory).coerceAtLeast(0),
                    onClick = { onCategoryClick(state.dailyChallengeCategory.id) },
                )
            }

            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Quiz Categories", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "View All",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .clickable { onSeeAllCategories() },
                        )
                    }
                    Spacer(Modifier.height(Spacing.sm))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        items(state.categories) { category ->
                            val index = state.categories.indexOf(category)
                            CategoryCard(
                                category = category,
                                categoryIndex = index,
                                isCompleted = state.completedIds.contains(category.id),
                                onClick = { onCategoryClick(category.id) },
                            )
                        }
                    }
                }
            }

            if (state.recentlyCompleted.isNotEmpty()) {
                item {
                    Column {
                        Text("Recently Completed", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(Spacing.sm))
                        RecentlyCompletedRow(
                            results = state.recentlyCompleted,
                            categoryLookup = { id -> CategoryCatalog.byId(id) },
                        )
                    }
                }
            }
        }
    }
}