package com.keerthi.quizo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.keerthi.quizo.data.CategoryCatalog
import com.keerthi.quizo.data.UserPreferencesRepository
import com.keerthi.quizo.model.Category
import com.keerthi.quizo.model.OverallProgress
import com.keerthi.quizo.model.QuizAttemptResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.take

data class HomeUiState(
    val userName: String = "Keerthi",
    val totalScore: Int = 0,
    val categories: List<Category> = CategoryCatalog.categories,
    val completedIds: Set<String> = emptySet(),
    val favoriteIds: Set<String> = emptySet(),
    val progress: OverallProgress = OverallProgress(CategoryCatalog.categories.size, 0),
    val continueCategory: Category? = null,
    val recentlyCompleted: List<QuizAttemptResult> = emptyList(),
    val dailyChallengeCategory: Category = CategoryCatalog.categories.first(),
    val isLoading: Boolean = false,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val prefsRepository: UserPreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        prefsRepository.totalScore,
        prefsRepository.completedCategoryIds,
        prefsRepository.favoriteCategoryIds,
        prefsRepository.continueCategoryId,
        prefsRepository.history,
    ) { score, completed, favorites, continueId, history ->
        val categories = CategoryCatalog.categories
        val dayIndex = (System.currentTimeMillis() / 86_400_000L).toInt()
        HomeUiState(
            totalScore = score,
            categories = categories,
            completedIds = completed,
            favoriteIds = favorites,
            progress = OverallProgress(categories.size, completed.size),
            continueCategory = continueId?.let { id -> categories.find { it.id == id } },
            recentlyCompleted = history.take(5),
            dailyChallengeCategory = categories[dayIndex.mod(categories.size)],
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true),
    )

    fun toggleFavorite(categoryId: String) {
        viewModelScope.launch {
            prefsRepository.toggleFavorite(categoryId)
        }
    }
}