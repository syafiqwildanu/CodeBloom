package com.example.codebloom.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_history")
data class QuizHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val chapterNumber: Int,
    val chapterTitle: String,
    val correctCount: Int,
    val totalQuestions: Int,
    val earnedXp: Int,
    val isVictory: Boolean,
    val playedAt: Long = System.currentTimeMillis()
)