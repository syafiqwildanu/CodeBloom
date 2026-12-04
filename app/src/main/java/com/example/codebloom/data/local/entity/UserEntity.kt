package com.example.codebloom.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val totalXp: Int = 0,
    val streakDays: Int = 1,
    val lastActiveDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)