package com.example.codebloom.data.repository

import android.content.Context
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.local.entity.ChapterProgressEntity
import com.example.codebloom.data.local.entity.UserEntity
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.utils.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * AuthRepository berbasis Room (menggantikan versi sementara SharedPreferences).
 * Signature publik tetap: register(), login(), logout(), getActiveUserId().
 */
class AuthRepository(context: Context) {

    private val appContext = context.applicationContext
    private val db = AppDatabase.getInstance(appContext)
    private val session = SessionManager(appContext)

    suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()

        if (db.userDao().findByEmail(cleanEmail) != null) {
            return@withContext Result.failure(Exception("Email sudah terdaftar, silakan login."))
        }

        val newUser = UserEntity(
            fullName = fullName.trim(),
            email = cleanEmail,
            passwordHash = PasswordHasher.hash(cleanEmail, password)
        )

        try {
            val userId = db.userDao().insertUser(newUser).toInt()

            // Bab 1 terbuka, Bab 2 & 3 terkunci
            db.progressDao().insertAll(
                listOf(
                    ChapterProgressEntity(userId = userId, chapterNumber = 1, themeType = "FLOWER", isUnlocked = true),
                    ChapterProgressEntity(userId = userId, chapterNumber = 2, themeType = "ROCKET", isUnlocked = false),
                    ChapterProgressEntity(userId = userId, chapterNumber = 3, themeType = "ROBOT", isUnlocked = false)
                )
            )
            session.saveActiveUserId(userId)
            Result.success(newUser.copy(id = userId))
        } catch (e: Exception) {
            Result.failure(Exception("Gagal membuat akun, coba lagi."))
        }
    }

    suspend fun login(email: String, password: String): Result<UserEntity> =
        withContext(Dispatchers.IO) {
            val cleanEmail = email.trim().lowercase()
            val user = db.userDao().findByEmail(cleanEmail)
                ?: return@withContext Result.failure(Exception("Email atau password tidak cocok."))

            if (user.passwordHash != PasswordHasher.hash(cleanEmail, password)) {
                return@withContext Result.failure(Exception("Email atau password tidak cocok."))
            }

            session.saveActiveUserId(user.id)
            Result.success(user)
        }

    fun logout() = session.clearSession()

    fun getActiveUserId(): Int = session.getActiveUserId()
}