package com.stockventas.utils

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHelper {
    
    private const val ITERATIONS = 10000
    private const val KEY_LENGTH = 256
    
    /**
     * Hashea una contraseña usando SHA-256
     * Para compatibilidad simple
     */
    fun hashPasswordSimple(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
    
    /**
     * Hashea una contraseña con salt usando PBKDF2
     * Más seguro pero más lento
     */
    fun hashPasswordWithSalt(password: String, salt: ByteArray? = null): Pair<String, String> {
        val actualSalt = salt ?: generateSalt()
        val spec = PBEKeySpec(password.toCharArray(), actualSalt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        
        return Pair(
            hash.fold("") { str, it -> str + "%02x".format(it) },
            actualSalt.fold("") { str, it -> str + "%02x".format(it) }
        )
    }
    
    /**
     * Genera un salt aleatorio
     */
    private fun generateSalt(): ByteArray {
        val random = SecureRandom()
        val salt = ByteArray(16)
        random.nextBytes(salt)
        return salt
    }
    
    /**
     * Verifica si una contraseña coincide con un hash
     */
    fun verifyPassword(password: String, hashedPassword: String): Boolean {
        val hashedInput = hashPasswordSimple(password)
        return hashedInput == hashedPassword
    }
    
    /**
     * Valida la fortaleza de una contraseña
     */
    fun validatePasswordStrength(password: String): PasswordStrength {
        if (password.length < 4) return PasswordStrength.VERY_WEAK
        if (password.length < 6) return PasswordStrength.WEAK
        
        var score = 0
        
        // Longitud
        if (password.length >= 8) score++
        if (password.length >= 12) score++
        
        // Contiene números
        if (password.any { it.isDigit() }) score++
        
        // Contiene mayúsculas
        if (password.any { it.isUpperCase() }) score++
        
        // Contiene minúsculas
        if (password.any { it.isLowerCase() }) score++
        
        // Contiene caracteres especiales
        if (password.any { !it.isLetterOrDigit() }) score++
        
        return when (score) {
            0, 1, 2 -> PasswordStrength.WEAK
            3, 4 -> PasswordStrength.MEDIUM
            5, 6 -> PasswordStrength.STRONG
            else -> PasswordStrength.VERY_STRONG
        }
    }
    
    /**
     * Genera una contraseña temporal
     */
    fun generateTemporaryPassword(length: Int = 8): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        val random = SecureRandom()
        return (1..length)
            .map { chars[random.nextInt(chars.length)] }
            .joinToString("")
    }
}

enum class PasswordStrength(val displayName: String, val color: Int) {
    VERY_WEAK("Muy débil", 0xFFE53935.toInt()),
    WEAK("Débil", 0xFFFF9800.toInt()),
    MEDIUM("Media", 0xFFFFC107.toInt()),
    STRONG("Fuerte", 0xFF4CAF50.toInt()),
    VERY_STRONG("Muy fuerte", 0xFF1B5E20.toInt())
}
