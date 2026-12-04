package com.example.codebloom.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.codebloom.data.local.entity.UserEntity

@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun findById(userId: Int): UserEntity?

    @Query("UPDATE users SET totalXp = totalXp + :xpDelta, lastActiveDate = :now WHERE id = :userId")
    suspend fun addXp(userId: Int, xpDelta: Int, now: Long)
}