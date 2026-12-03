package com.example.codebloom.data.prefs

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("codebloom_session", Context.MODE_PRIVATE)

    fun saveActiveUserId(userId: Int) = prefs.edit().putInt(KEY_ACTIVE_USER_ID, userId).apply()
    fun getActiveUserId(): Int = prefs.getInt(KEY_ACTIVE_USER_ID, -1)
    fun isLoggedIn(): Boolean = getActiveUserId() != -1
    fun clearSession() = prefs.edit().remove(KEY_ACTIVE_USER_ID).apply()

    fun setSoundHapticEnabled(enabled: Boolean) =
        prefs.edit().putBoolean(KEY_SOUND_HAPTIC, enabled).apply()

    fun isSoundHapticEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_HAPTIC, true)

    companion object {
        private const val KEY_ACTIVE_USER_ID = "active_user_id"
        private const val KEY_SOUND_HAPTIC = "sound_haptic"
    }
}
