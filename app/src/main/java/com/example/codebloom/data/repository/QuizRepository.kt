package com.example.codebloom.data.repository

import android.content.Context
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.local.entity.QuizHistoryEntity
import com.example.codebloom.data.model.QuestionModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class QuizRepository(private val context: Context) {
    private val db = AppDatabase.getInstance(context)

    /** Membaca assets/questions.json, filter per bab, urut stageOrder, ambil 4 soal inti. */
    fun loadQuestionsByChapter(chapterNumber: Int): List<QuestionModel> {
        val json = context.assets.open("questions.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<QuestionModel>>() {}.type
        val all: List<QuestionModel> = Gson().fromJson(json, type)
        return all.filter { it.chapter == chapterNumber }
            .sortedBy { it.stageOrder }
            .take(4)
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
}