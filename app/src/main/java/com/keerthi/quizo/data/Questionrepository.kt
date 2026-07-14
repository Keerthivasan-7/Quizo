package com.keerthi.quizo.data

import android.content.Context
import com.keerthi.quizo.model.Question
import com.keerthi.quizo.model.QuestionSet
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads quiz questions bundled as JSON files under assets/questions/.
 * Results are cached in-memory after first read so repeat visits to a
 * category are instant.
 */
@Singleton
class QuestionRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val cache = mutableMapOf<String, List<Question>>()

    suspend fun getQuestions(category: com.keerthi.quizo.model.Category): List<Question> {
        cache[category.id]?.let { return it }
        return withContext(Dispatchers.IO) {
            val raw = context.assets.open("questions/${category.jsonFile}").use { stream ->
                BufferedReader(InputStreamReader(stream)).readText()
            }
            val parsed = json.decodeFromString<QuestionSet>(raw)
            val questions = parsed.questions.take(category.questionCount)
            cache[category.id] = questions
            questions
        }
    }
}