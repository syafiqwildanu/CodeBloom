package com.example.codebloom.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.codebloom.data.local.entity.ChapterProgressEntity
import com.example.codebloom.data.local.entity.QuizHistoryEntity
import com.example.codebloom.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, ChapterProgressEntity::class, QuizHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun progressDao(): ProgressDao
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "codebloom_database.db"
                ).build().also { INSTANCE = it }
            }
    }
}