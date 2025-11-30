package com.stockventas.ui.auth

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.stockventas.R
import com.stockventas.database.AppDatabase
import com.stockventas.ui.MainActivity
import com.stockventas.utils.ActivityLogger
import com.stockventas.utils.PasswordHelper
import com.stockventas.utils.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    
    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
    }
    
    private lateinit var etUsername: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var btnDiagnostic: MaterialButton
    
    private lateinit var database: AppDatabase
    private lateinit var sessionManager: SessionManager
    private lateinit var activityLogger: ActivityLogger
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Inicializar SessionManager primero
        sessionManager = SessionManager.getInstance(this)
        
        // Si ya hay sesión activa, ir directo al MainActivity
        if (sessionManager.isLoggedIn()) {
            navigateToMain()
            return
        }
        
        setContentView(R.layout.activity_login)
        
        // Ocultar ActionBar en login
        supportActionBar?.hide()
        
        database = AppDatabase.getDatabase(this)
        activityLogger = ActivityLogger.getInstance(this)
        
        initViews()
        setupListeners()
        requestNotificationPermission()
    }
    
    private fun initViews() {
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnDiagnostic = findViewById(R.id.btnDiagnostic)
    }
    
    private fun setupListeners() {
        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString()
            
            if (validateInput(username, password)) {
                performLogin(username, password)
            }
        }
        
        btnDiagnostic.setOnClickListener {
            val intent = Intent(this, DiagnosticActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun validateInput(username: String, password: String): Boolean {
        if (username.isEmpty()) {
            Toast.makeText(this, "Ingresa tu usuario", Toast.LENGTH_SHORT).show()
            etUsername.requestFocus()
            return false
        }
        
        if (password.isEmpty()) {
            Toast.makeText(this, "Ingresa tu contraseña", Toast.LENGTH_SHORT).show()
            etPassword.requestFocus()
            return false
        }
        
        return true
    }
    
    private fun performLogin(username: String, password: String) {
        btnLogin.isEnabled = false
        btnLogin.text = "Iniciando sesión..."
        
        lifecycleScope.launch {
            try {
                val hashedPassword = PasswordHelper.hashPasswordSimple(password)
                val user = database.userDao().login(username, hashedPassword)
                
                if (user != null) {
                    // Login exitoso
                    sessionManager.login(user)
                    
                    // Actualizar último login
                    database.userDao().updateLastLogin(user.id, System.currentTimeMillis())
                    
                    // Registrar en el log
                    activityLogger.logLogin(user.id, user.username)
                    
                    runOnUiThread {
                        Toast.makeText(
                            this@LoginActivity,
                            "Bienvenido, ${user.fullName}!",
                            Toast.LENGTH_SHORT
                        ).show()
                        navigateToMain()
                    }
                } else {
                    // Login fallido
                    activityLogger.logFailedLogin(username)
                    
                    runOnUiThread {
                        Toast.makeText(
                            this@LoginActivity,
                            "Usuario o contraseña incorrectos",
                            Toast.LENGTH_LONG
                        ).show()
                        btnLogin.isEnabled = true
                        btnLogin.text = "Iniciar Sesión"
                        etPassword.text?.clear()
                        etPassword.requestFocus()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this@LoginActivity,
                        "Error al iniciar sesión: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    btnLogin.isEnabled = true
                    btnLogin.text = "Iniciar Sesión"
                }
            }
        }
    }
    
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    PERMISSION_REQUEST_CODE
                )
            }
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notificaciones habilitadas", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onBackPressed() {
        // Deshabilitar el botón back en login
        // No hacer nada
    }
}
