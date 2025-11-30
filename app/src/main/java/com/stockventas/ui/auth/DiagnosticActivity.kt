package com.stockventas.ui.auth

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.stockventas.R
import com.stockventas.database.AppDatabase
import com.stockventas.utils.PasswordHelper
import kotlinx.coroutines.launch

class DiagnosticActivity : AppCompatActivity() {
    
    private lateinit var database: AppDatabase
    private lateinit var tvDiagnostic: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diagnostic)
        
        database = AppDatabase.getDatabase(this)
        tvDiagnostic = findViewById(R.id.tvDiagnostic)
        
        runDiagnostic()
    }
    
    private fun runDiagnostic() {
        lifecycleScope.launch {
            val sb = StringBuilder()
            
            try {
                sb.append("=== DIAGNÓSTICO DE LOGIN ===\n\n")
                
                // 1. Verificar hash de contraseña
                val testPassword = "admin123"
                val testHash = PasswordHelper.hashPasswordSimple(testPassword)
                val expectedHash = "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9"
                
                sb.append("1. TEST DE HASH:\n")
                sb.append("   Password: $testPassword\n")
                sb.append("   Hash generado: $testHash\n")
                sb.append("   Hash esperado:  $expectedHash\n")
                sb.append("   ✓ Match: ${testHash == expectedHash}\n\n")
                
                // 2. Verificar usuarios en BD
                val allUsers = database.userDao().searchUsers("")
                sb.append("2. USUARIOS EN BD:\n")
                sb.append("   Total usuarios: ${allUsers.size}\n\n")
                
                allUsers.forEachIndexed { index, user ->
                    sb.append("   Usuario #${index + 1}:\n")
                    sb.append("   - ID: ${user.id}\n")
                    sb.append("   - Username: '${user.username}'\n")
                    sb.append("   - FullName: ${user.fullName}\n")
                    sb.append("   - Password Hash: ${user.password}\n")
                    sb.append("   - Role: ${user.role}\n")
                    sb.append("   - Active: ${user.isActive}\n")
                    sb.append("   - Email: ${user.email}\n\n")
                }
                
                // 3. Probar login con admin/admin123
                sb.append("3. TEST DE LOGIN:\n")
                val username = "admin"
                val password = "admin123"
                val hashedPassword = PasswordHelper.hashPasswordSimple(password)
                
                sb.append("   Username: '$username'\n")
                sb.append("   Password: '$password'\n")
                sb.append("   Hash: $hashedPassword\n\n")
                
                val user = database.userDao().login(username, hashedPassword)
                if (user != null) {
                    sb.append("   ✓ LOGIN EXITOSO!\n")
                    sb.append("   Usuario encontrado: ${user.fullName}\n")
                    sb.append("   Rol: ${user.role}\n")
                } else {
                    sb.append("   ✗ LOGIN FALLIDO!\n")
                    sb.append("   No se encontró usuario con esas credenciales\n\n")
                    
                    // Intentar buscar solo por username
                    val userByUsername = database.userDao().getUserByUsername(username)
                    if (userByUsername != null) {
                        sb.append("   Usuario existe pero contraseña no coincide:\n")
                        sb.append("   - Hash en BD: ${userByUsername.password}\n")
                        sb.append("   - Hash probado: $hashedPassword\n")
                        sb.append("   - Match: ${userByUsername.password == hashedPassword}\n")
                    } else {
                        sb.append("   Usuario '$username' no existe en BD\n")
                    }
                }
                
                // 4. Contar usuarios activos
                val activeCount = database.userDao().getActiveUserCount()
                sb.append("\n4. ESTADÍSTICAS:\n")
                sb.append("   Usuarios activos: $activeCount\n")
                
            } catch (e: Exception) {
                sb.append("\n❌ ERROR:\n")
                sb.append("${e.message}\n")
                sb.append("${e.stackTraceToString()}\n")
            }
            
            runOnUiThread {
                tvDiagnostic.text = sb.toString()
            }
        }
    }
}
