package com.keerthi.quizo.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.keerthi.quizo.data.CategoryCatalog
import com.keerthi.quizo.ui.components.CategoryCard
import com.keerthi.quizo.ui.components.QuizoTopBar
import com.keerthi.quizo.ui.theme.QuizoBrushes
import com.keerthi.quizo.ui.theme.Spacing
import com.keerthi.quizo.viewmodel.HomeViewModel

@Composable
fun CategoriesScreen(
    onCategoryClick: (String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            QuizoTopBar(
                title = "All Categories",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(QuizoBrushes.backgroundLight)
                .padding(innerPadding)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(CategoryCatalog.categories) { index, category ->
                    CategoryCard(
                        category = category,
                        categoryIndex = index,
                        isCompleted = state.completedIds.contains(category.id),
                        onClick = { onCategoryClick(category.id) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
