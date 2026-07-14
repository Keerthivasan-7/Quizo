package com.keerthi.quizo.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.keerthi.quizo.model.QuizAttemptResult
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "quizo_prefs")

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val TOTAL_SCORE = intPreferencesKey("total_score")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val COMPLETED_CATEGORIES = stringPreferencesKey("completed_categories") // csv of ids
        val FAVORITE_CATEGORIES = stringPreferencesKey("favorite_categories") // csv of ids
        val BEST_SCORES = stringPreferencesKey("best_scores_json") // map<categoryId,int> as json
        val HISTORY = stringPreferencesKey("quiz_history_json") // list<QuizAttemptResult> as json
        val CONTINUE_CATEGORY = stringPreferencesKey("continue_category_id")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    private val json = Json { ignoreUnknownKeys = true }

    val totalScore: Flow<Int> = context.dataStore.data.map { it[Keys.TOTAL_SCORE] ?: 0 }
    val darkMode: Flow<Boolean> = context.dataStore.data.map { it[Keys.DARK_MODE] ?: false }
    val soundEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.SOUND_ENABLED] ?: true }
    val hapticsEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.HAPTICS_ENABLED] ?: true }
    val onboardingDone: Flow<Boolean> = context.dataStore.data.map { it[Keys.ONBOARDING_DONE] ?: false }

    val completedCategoryIds: Flow<Set<String>> = context.dataStore.data.map {
        it[Keys.COMPLETED_CATEGORIES]?.split(",")?.filter { id -> id.isNotBlank() }?.toSet() ?: emptySet()
    }

    val favoriteCategoryIds: Flow<Set<String>> = context.dataStore.data.map {
        it[Keys.FAVORITE_CATEGORIES]?.split(",")?.filter { id -> id.isNotBlank() }?.toSet() ?: emptySet()
    }

    val bestScores: Flow<Map<String, Int>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.BEST_SCORES] ?: return@map emptyMap()
        runCatching { json.decodeFromString<Map<String, Int>>(raw) }.getOrDefault(emptyMap())
    }

    val history: Flow<List<QuizAttemptResult>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.HISTORY] ?: return@map emptyList()
        runCatching { json.decodeFromString<List<QuizAttemptResult>>(raw) }.getOrDefault(emptyList())
    }

    val continueCategoryId: Flow<String?> = context.dataStore.data.map { it[Keys.CONTINUE_CATEGORY] }

    suspend fun setOnboardingDone() {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = true }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun toggleFavorite(categoryId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_CATEGORIES]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
            if (!current.add(categoryId)) current.remove(categoryId)
            prefs[Keys.FAVORITE_CATEGORIES] = current.joinToString(",")
        }
    }

    suspend fun setContinueCategory(categoryId: String?) {
        context.dataStore.edit { prefs ->
            if (categoryId == null) prefs.remove(Keys.CONTINUE_CATEGORY) else prefs[Keys.CONTINUE_CATEGORY] = categoryId
        }
    }

    /** Records a completed attempt: updates total score, best score, completion set, and history. */
    suspend fun recordAttempt(result: QuizAttemptResult) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOTAL_SCORE] = (prefs[Keys.TOTAL_SCORE] ?: 0) + result.pointsEarned

            val completed = prefs[Keys.COMPLETED_CATEGORIES]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
            completed.add(result.categoryId)
            prefs[Keys.COMPLETED_CATEGORIES] = completed.joinToString(",")

            val bestMap = (prefs[Keys.BEST_SCORES]?.let {
                runCatching { json.decodeFromString<Map<String, Int>>(it) }.getOrNull()
            } ?: emptyMap()).toMutableMap()
            val prevBest = bestMap[result.categoryId] ?: 0
            bestMap[result.categoryId] = maxOf(prevBest, result.pointsEarned)
            prefs[Keys.BEST_SCORES] = json.encodeToString(bestMap)

            val historyList = (prefs[Keys.HISTORY]?.let {
                runCatching { json.decodeFromString<List<QuizAttemptResult>>(it) }.getOrNull()
            } ?: emptyList()).toMutableList()
            historyList.add(0, result)
            prefs[Keys.HISTORY] = json.encodeToString(historyList.take(50))

            prefs.remove(Keys.CONTINUE_CATEGORY)
        }
    }
}