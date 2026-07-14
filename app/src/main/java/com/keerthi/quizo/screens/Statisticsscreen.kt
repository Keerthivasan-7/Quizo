package com.keerthi.quizo.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import com.keerthi.quizo.ui.components.StatCard
import com.keerthi.quizo.ui.theme.ErrorRed
import com.keerthi.quizo.ui.theme.QuizoBrushes
import com.keerthi.quizo.ui.theme.Spacing
import com.keerthi.quizo.ui.theme.SuccessGreen
import com.keerthi.quizo.viewmodel.HomeViewModel

@Composable
fun StatisticsScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(QuizoBrushes.backgroundLight)
            .padding(Spacing.md)
    ) {
        Text(
            text = "Statistics",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = Spacing.md)
        )
        
        Spacer(Modifier.height(Spacing.md))
        
        StatCard(
            label = "Total Points",
            value = state.totalScore,
            accentColor = MaterialTheme.colorScheme.primary
        )
        
        Spacer(Modifier.height(Spacing.md))
        
        Row(modifier = Modifier.fillMaxWidth()) {
            StatCard(
                label = "Completed",
                value = state.completedIds.size,
                accentColor = SuccessGreen,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.padding(horizontal = Spacing.sm))
            StatCard(
                label = "Favorites",
                value = state.favoriteIds.size,
                accentColor = ErrorRed,
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(Modifier.height(Spacing.lg))
        
        Text(
            text = "Quiz History",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        
        // Add more detailed stats if needed
    }
}
