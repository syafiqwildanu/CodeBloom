package com.example.codebloom.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.codebloom.data.local.entity.QuizHistoryEntity

@Dao
interface HistoryDao {
    @Insert
    suspend fun insertHistory(item: QuizHistoryEntity)

    @Query("SELECT * FROM quiz_history WHERE userId = :userId ORDER BY playedAt DESC LIMIT 10")
    suspend fun getRecentHistory(userId: Int): List<QuizHistoryEntity>

    @Query("SELECT * FROM quiz_history WHERE userId = :userId")
    suspend fun getAllHistory(userId: Int): List<QuizHistoryEntity>
}