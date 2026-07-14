package com.keerthi.quizo.model

import kotlinx.serialization.Serializable

@Serializable
data class Question(
    val id: Int,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

@Serializable
data class QuestionSet(
    val categoryId: String,
    val questions: List<Question>,
)

enum class Difficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
}

data class Category(
    val id: String,
    val title: String,
    val icon: String, // maps to an icon key resolved by CategoryIcons
    val jsonFile: String,
    val difficulty: Difficulty,
    val estimatedMinutes: Int,
    val questionCount: Int = 20,
    val pointsPerQuestion: Int = 10,
) {
    val maxScore: Int get() = questionCount * pointsPerQuestion
}