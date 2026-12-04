package com.example.codebloom.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapter_progress")
data class ChapterProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val chapterNumber: Int,      // 1 = Bunga, 2 = Roket, 3 = Robot
    val themeType: String,       // "FLOWER", "ROCKET", "ROBOT"
    val highestStage: Int = 1,   // 1..5
    val isUnlocked: Boolean = false,
    val isCompleted: Boolean = false,
    val isPerfect: Boolean = false,
    val bestScoreXp: Int = 0
)