package com.example.codebloom.data.repository

import android.content.Context
import com.example.codebloom.data.prefs.SessionManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest

/**
 * Kontrak AuthRepository sementara berbasis SharedPreferences + SHA-256 agar LoginFragment,
 * RegisterFragment, dan Auto-Login dapat langsung diuji sejak Tahap 1.
 *
 * TODO(Anggota 3): Ganti penyimpanan sementara ini dengan Room AppDatabase (UserEntity,
 * ChapterProgressEntity, dan PasswordHasher) tanpa mengubah signature method publik di bawah.
 */
class AuthRepository(context: Context) {

    private val appContext = context.applicationContext
    private val session = SessionManager(appContext)
    private val authPrefs = appContext.getSharedPreferences("codebloom_temp_auth", Context.MODE_PRIVATE)
    private val gson = Gson()

    data class LocalAuthUser(
        val id: Int,
        val fullName: String,
        val email: String,
        val passwordHash: String
    )

    suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): Result<LocalAuthUser> = withContext(Dispatchers.IO) {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        val users = loadUsers().toMutableList()

        if (users.any { it.email == cleanEmail }) {
            return@withContext Result.failure(Exception("Email sudah terdaftar, silakan login."))
        }

        val nextId = (users.maxOfOrNull { it.id } ?: 0) + 1
        val newUser = LocalAuthUser(
            id = nextId,
            fullName = cleanName,
            email = cleanEmail,
            passwordHash = hashPassword(cleanEmail, password)
        )
        users.add(newUser)
        saveUsers(users)
        session.saveActiveUserId(newUser.id)
        Result.success(newUser)
    }

    suspend fun login(email: String, password: String): Result<LocalAuthUser> =
        withContext(Dispatchers.IO) {
            val cleanEmail = email.trim().lowercase()
            val user = loadUsers().firstOrNull { it.email == cleanEmail }
                ?: return@withContext Result.failure(Exception("Email atau password tidak cocok."))

            val expectedHash = hashPassword(cleanEmail, password)
            if (user.passwordHash != expectedHash) {
                return@withContext Result.failure(Exception("Email atau password tidak cocok."))
            }

            session.saveActiveUserId(user.id)
            Result.success(user)
        }

    fun logout() = session.clearSession()

    fun getActiveUserId(): Int = session.getActiveUserId()

    private fun loadUsers(): List<LocalAuthUser> {
        val json = authPrefs.getString(KEY_USERS_JSON, null) ?: return emptyList()
        val type = object : TypeToken<List<LocalAuthUser>>() {}.type
        return runCatching { gson.fromJson<List<LocalAuthUser>>(json, type) }.getOrDefault(emptyList())
    }

    private fun saveUsers(users: List<LocalAuthUser>) {
        authPrefs.edit().putString(KEY_USERS_JSON, gson.toJson(users)).apply()
    }

    private fun hashPassword(email: String, rawPassword: String): String {
        val salted = "${email.lowercase().trim()}:$rawPassword:CodeBloomSalt2026"
        val digest = MessageDigest.getInstance("SHA-256").digest(salted.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val KEY_USERS_JSON = "users_json"
    }
}
