package com.stockventas.utils

import android.util.Base64
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object EncryptionManager {
    
    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    private const val KEY_ALGORITHM = "AES"
    private const val IV_SIZE = 16
    
    fun encryptFile(inputBytes: ByteArray, password: String): ByteArray {
        val key = generateKey(password)
        val cipher = Cipher.getInstance(ALGORITHM)
        val iv = ByteArray(IV_SIZE)
        java.security.SecureRandom().nextBytes(iv)
        val ivSpec = IvParameterSpec(iv)
        
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec)
        val encrypted = cipher.doFinal(inputBytes)
        
        return iv + encrypted
    }
    
    fun decryptFile(inputBytes: ByteArray, password: String): ByteArray {
        val key = generateKey(password)
        val cipher = Cipher.getInstance(ALGORITHM)
        
        val iv = inputBytes.copyOfRange(0, IV_SIZE)
        val encrypted = inputBytes.copyOfRange(IV_SIZE, inputBytes.size)
        val ivSpec = IvParameterSpec(iv)
        
        cipher.init(Cipher.DECRYPT_MODE, key, ivSpec)
        return cipher.doFinal(encrypted)
    }
    
    private fun generateKey(password: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray())
        return SecretKeySpec(hash, KEY_ALGORITHM)
    }
    
    fun encryptString(text: String, password: String): String {
        val encrypted = encryptFile(text.toByteArray(), password)
        return Base64.encodeToString(encrypted, Base64.DEFAULT)
    }
    
    fun decryptString(encryptedText: String, password: String): String {
        val encrypted = Base64.decode(encryptedText, Base64.DEFAULT)
        val decrypted = decryptFile(encrypted, password)
        return String(decrypted)
    }
}
