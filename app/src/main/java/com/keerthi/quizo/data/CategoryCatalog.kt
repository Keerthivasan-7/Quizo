package com.keerthi.quizo.data

import com.keerthi.quizo.model.Category
import com.keerthi.quizo.model.Difficulty
import kotlin.collections.find

/**
 * Single source of truth for the categories shown across Home / Categories screens.
 * Each entry maps to a bundled JSON file in assets/questions/ with exactly 20 questions.
 */
object CategoryCatalog {

    // Every category ships exactly 20 questions worth 10 points each (200pts max per quiz).
    val categories: List<Category> = listOf(
        Category("science", "Science", "science", "science.json", Difficulty.MEDIUM, 8),
        Category("football", "Football", "football", "football.json", Difficulty.EASY, 7),
        Category("space", "Space", "space", "space.json", Difficulty.MEDIUM, 8),
        Category("technology", "Technology", "technology", "technology.json", Difficulty.MEDIUM, 8),
        Category("movies", "Movies", "movies", "movies.json", Difficulty.EASY, 7),
        Category("history", "History", "history", "history.json", Difficulty.HARD, 9),
        Category("geography", "Geography", "geography", "geography.json", Difficulty.MEDIUM, 8),
        Category("programming", "Programming", "programming", "programming.json", Difficulty.HARD, 9),
        Category("mathematics", "Mathematics", "mathematics", "mathematics.json", Difficulty.HARD, 8),
        Category("nature", "Nature", "nature", "nature.json", Difficulty.EASY, 7),
        Category("music", "Music", "music", "music.json", Difficulty.EASY, 7),
        Category("general_knowledge", "General Knowledge", "general_knowledge", "general_knowledge.json", Difficulty.MEDIUM, 9),
    )

    fun byId(id: String): Category? = categories.find { it.id == id }
}