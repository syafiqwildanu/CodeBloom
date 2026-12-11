package com.example.codebloom.data.repository

import android.content.Context
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.local.entity.QuizHistoryEntity
import com.example.codebloom.data.model.QuestionModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlin.random.Random

class QuizRepository(private val context: Context) {
    private val db = AppDatabase.getInstance(context)

    /** Membaca assets/questions.json lalu memilih 1 soal acak per stageOrder (1–4) untuk bab terkait. */
    fun loadQuestionsByChapter(chapterNumber: Int): List<QuestionModel> {
        val json = context.assets.open("questions.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<QuestionModel>>() {}.type
        val all: List<QuestionModel> = Gson().fromJson(json, type) ?: emptyList()
        return selectSessionQuestions(all, chapterNumber)
    }

    suspend fun saveSessionResult(
        userId: Int,
        chapterNumber: Int,
        correctCount: Int,
        totalQuestions: Int,
        earnedXp: Int,
        livesLeft: Int,
        isVictory: Boolean
    ) {
        val title = when (chapterNumber) {
            1 -> "Bab 1 · Dasar Kotlin"
            2 -> "Bab 2 · Kondisi & Loop"
            else -> "Bab 3 · OOP & Android"
        }

        // 1. Catat ke Riwayat Kuis Terakhir (tampil di Profil)
        db.historyDao().insertHistory(
            QuizHistoryEntity(
                userId = userId,
                chapterNumber = chapterNumber,
                chapterTitle = title,
                correctCount = correctCount,
                totalQuestions = totalQuestions,
                earnedXp = earnedXp,
                isVictory = isVictory
            )
        )

        // 2. Tambah XP user
        if (earnedXp > 0) {
            db.userDao().addXp(userId, earnedXp, System.currentTimeMillis())
        }

        // 3. Update progres bab
        val current = db.progressDao().getChapter(userId, chapterNumber)
        if (current != null) {
            val reachedStage = if (isVictory) 5 else (correctCount + 1).coerceAtMost(4)
            db.progressDao().updateChapter(
                current.copy(
                    highestStage = maxOf(current.highestStage, reachedStage),
                    isCompleted = current.isCompleted || isVictory,
                    isPerfect = current.isPerfect || (isVictory && livesLeft == 3),
                    bestScoreXp = maxOf(current.bestScoreXp, earnedXp)
                )
            )
        }

        // 4. Buka kunci bab berikutnya jika menang
        if (isVictory && chapterNumber < 3) {
            val next = db.progressDao().getChapter(userId, chapterNumber + 1)
            if (next != null && !next.isUnlocked) {
                db.progressDao().updateChapter(next.copy(isUnlocked = true))
            }
        }
    }

    companion object {
        private const val QUESTIONS_PER_SESSION = 4

        /**
         * Memilih 1 soal acak untuk tiap stageOrder secara berurutan (maks. 4 soal).
         * Jika variasi stageOrder kurang dari 4, sisa slot diisi dari soal lain di bab yang sama.
         */
        internal fun selectSessionQuestions(
            allQuestions: List<QuestionModel>,
            chapterNumber: Int,
            random: Random = Random.Default
        ): List<QuestionModel> {
            val chapterQuestions = allQuestions.filter { it.chapter == chapterNumber }
            if (chapterQuestions.size <= QUESTIONS_PER_SESSION) {
                return chapterQuestions.sortedBy { it.stageOrder }
            }

            val pickedByStage = chapterQuestions
                .groupBy { it.stageOrder }
                .toSortedMap()
                .values
                .map { candidates -> candidates.random(random) }
                .take(QUESTIONS_PER_SESSION)

            if (pickedByStage.size == QUESTIONS_PER_SESSION) {
                return pickedByStage
            }

            val pickedIds = pickedByStage.mapTo(HashSet()) { it.id }
            val extra = chapterQuestions
                .filterNot { it.id in pickedIds }
                .shuffled(random)
                .take(QUESTIONS_PER_SESSION - pickedByStage.size)

            return (pickedByStage + extra).sortedBy { it.stageOrder }
        }
    }
}