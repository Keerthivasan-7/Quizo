package com.keerthi.quizo.model

import kotlinx.serialization.Serializable

@Serializable
data class QuizAttemptResult(
    val categoryId: String,
    val correctCount: Int,
    val wrongCount: Int,
    val totalQuestions: Int,
    val pointsEarned: Int,
    val timeTakenSeconds: Int,
    val completedAtEpochMillis: Long,
) {
    val accuracyPercent: Int
        get() = if (totalQuestions == 0) 0 else ((correctCount.toFloat() / totalQuestions) * 100).toInt()

    val performanceMessage: String
        get() = when {
            accuracyPercent >= 90 -> "Excellent!"
            accuracyPercent >= 70 -> "Great Job!"
            accuracyPercent >= 50 -> "Good Effort!"
            else -> "Keep Practicing!"
        }

    val starCount: Int
        get() = when {
            accuracyPercent >= 90 -> 3
            accuracyPercent >= 60 -> 2
            accuracyPercent >= 30 -> 1
            else -> 0
        }
}

data class CategoryProgress(
    val categoryId: String,
    val isCompleted: Boolean = false,
    val bestScore: Int = 0,
    val lastPlayedEpochMillis: Long? = null,
    val isFavorite: Boolean = false,
)

data class OverallProgress(
    val totalCategories: Int,
    val completedCategories: Int,
) {
    val remaining: Int get() = totalCategories - completedCategories
    val percent: Float
        get() = if (totalCategories == 0) 0f else completedCategories.toFloat() / totalCategories
}
