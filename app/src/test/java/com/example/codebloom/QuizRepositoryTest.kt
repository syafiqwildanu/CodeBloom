package com.example.codebloom

import com.example.codebloom.data.model.QuestionModel
import com.example.codebloom.data.repository.QuizRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class QuizRepositoryTest {

    private fun loadAssetsQuestions(): List<QuestionModel> {
        val candidatePaths = listOf(
            "src/main/assets/questions.json",
            "app/src/main/assets/questions.json"
        )
        val file = candidatePaths.map(::File).firstOrNull(File::exists)
            ?: error("questions.json not found from working dir ${File("").absolutePath}")
        val type = object : TypeToken<List<QuestionModel>>() {}.type
        return Gson().fromJson(file.readText(), type)
    }

    @Test
    fun selectSessionQuestions_returnsOneQuestionPerStageOrderAndVariesAcrossRuns() {
        val all = loadAssetsQuestions()
        assertEquals(36, all.size)

        for (chapter in 1..3) {
            val seenIds = mutableSetOf<String>()
            for (seed in 0..40) {
                val selected = QuizRepository.selectSessionQuestions(all, chapter, Random(seed))
                assertEquals(4, selected.size)
                assertTrue(selected.all { it.chapter == chapter })
                assertEquals(listOf(1, 2, 3, 4), selected.map { it.stageOrder })
                seenIds.addAll(selected.map { it.id })
            }
            // All 12 questions in each chapter should appear across different seeds
            assertEquals(12, seenIds.size)
        }
    }

    @Test
    fun selectSessionQuestions_fillsRemainingSlotsWhenStagesAreMissing() {
        val sample = (1..5).map { idx ->
            QuestionModel(
                id = "q$idx",
                chapter = 1,
                stageOrder = if (idx <= 3) 1 else 2,
                topicBadge = "TOPIC",
                codeSnippet = "println($idx)",
                question = "Q$idx?",
                options = listOf("A", "B", "C", "D"),
                correctIndex = 0,
                explanation = "Exp"
            )
        }

        val selected = QuizRepository.selectSessionQuestions(sample, chapterNumber = 1, Random(7))
        assertEquals(4, selected.size)
        assertEquals(4, selected.map { it.id }.toSet().size)
        assertEquals(selected.map { it.stageOrder }.sorted(), selected.map { it.stageOrder })
    }
}
