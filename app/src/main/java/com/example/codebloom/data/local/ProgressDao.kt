package com.example.codebloom.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.codebloom.data.local.entity.ChapterProgressEntity

@Dao
interface ProgressDao {
    @Insert
    suspend fun insertAll(items: List<ChapterProgressEntity>)

    @Query("SELECT * FROM chapter_progress WHERE userId = :userId ORDER BY chapterNumber ASC")
    suspend fun getProgressByUser(userId: Int): List<ChapterProgressEntity>

    @Query("SELECT * FROM chapter_progress WHERE userId = :userId AND chapterNumber = :chapter LIMIT 1")
    suspend fun getChapter(userId: Int, chapter: Int): ChapterProgressEntity?

    @Update
    suspend fun updateChapter(item: ChapterProgressEntity)
}