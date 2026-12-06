package com.example.codebloom.utils

import java.security.MessageDigest

object PasswordHasher {
    private const val SALT = "CodeBloomSalt2026"

    fun hash(email: String, rawPassword: String): String {
        val input = "${email.trim().lowercase()}:$rawPassword:$SALT"
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}