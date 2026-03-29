package com.womensafety.shield.util

import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

object AuthUtils {
    
    fun hashPassword(password: String): String {
        val salt = generateSalt()
        val hash = hashWithSalt(password, salt)
        return "$salt:$hash"
    }
    
    fun verifyPassword(password: String, storedHash: String): Boolean {
        val parts = storedHash.split(":")
        if (parts.size != 2) return false
        
        val salt = parts[0]
        val hash = parts[1]
        val testHash = hashWithSalt(password, salt)
        
        return hash == testHash
    }
    
    private fun generateSalt(): String {
        val random = SecureRandom()
        val salt = ByteArray(16)
        random.nextBytes(salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }
    
    private fun hashWithSalt(password: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt.toByteArray())
        val hash = md.digest(password.toByteArray())
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }
    
    fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return email.matches(emailRegex)
    }
    
    fun isValidPassword(password: String): Boolean {
        // At least 6 characters
        return password.length >= 6
    }
    
    fun isValidPhoneNumber(phone: String): Boolean {
        // At least 10 digits
        val digitsOnly = phone.replace(Regex("[^0-9]"), "")
        return digitsOnly.length >= 10
    }
    
    fun getPasswordStrength(password: String): PasswordStrength {
        var score = 0
        
        if (password.length >= 8) score++
        if (password.length >= 12) score++
        if (password.any { it.isUpperCase() }) score++
        if (password.any { it.isLowerCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        
        return when {
            score <= 2 -> PasswordStrength.WEAK
            score <= 4 -> PasswordStrength.MEDIUM
            else -> PasswordStrength.STRONG
        }
    }
    
    enum class PasswordStrength {
        WEAK, MEDIUM, STRONG
    }
}
