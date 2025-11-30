package com.stockventas.ui.users

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.stockventas.R
import com.stockventas.adapters.UserAdapter
import com.stockventas.database.AppDatabase
import com.stockventas.models.ActivityAction
import com.stockventas.models.Permission
import com.stockventas.models.User
import com.stockventas.models.UserRole
import com.stockventas.utils.ActivityLogger
import com.stockventas.utils.PasswordHelper
import com.stockventas.utils.SessionManager
import kotlinx.coroutines.launch

class UsersActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: UserAdapter
    private lateinit var fabAddUser: FloatingActionButton
    private lateinit var tvEmptyState: TextView
    
    private lateinit var database: AppDatabase
    private lateinit var sessionManager: SessionManager
    private lateinit var activityLogger: ActivityLogger
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        sessionManager = SessionManager.getInstance(this)
        activityLogger = ActivityLogger.getInstance(this)
        
        // Verificar permisos
        if (!sessionManager.hasPermission(Permission.MANAGE_USERS)) {
            Toast.makeText(this, "No tienes permiso para gestionar usuarios", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        
        setContentView(R.layout.activity_users)
        
        supportActionBar?.title = "Gestión de Usuarios"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        database = AppDatabase.getDatabase(this)
        
        initViews()
        setupRecyclerView()
        loadUsers()
    }
    
    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewUsers)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        fabAddUser = findViewById(R.id.fabAddUser)
        
        fabAddUser.setOnClickListener {
            showAddUserDialog()
        }
    }
    
    private fun setupRecyclerView() {
        adapter = UserAdapter(
            onUserClick = { user -> showUserOptionsDialog(user) },
            currentUserId = sessionManager.getUserId()
        )
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }
    
    private fun loadUsers() {
        database.userDao().getAllUsers().observe(this) { users ->
            if (users.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                tvEmptyState.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                adapter.submitList(users)
            }
        }
    }
    
    private fun showAddUserDialog(existingUser: User? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_user, null)
        val etUsername = dialogView.findViewById<TextInputEditText>(R.id.etUsername)
        val etFullName = dialogView.findViewById<TextInputEditText>(R.id.etFullName)
        val etEmail = dialogView.findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = dialogView.findViewById<TextInputEditText>(R.id.etPassword)
        val actvRole = dialogView.findViewById<AutoCompleteTextView>(R.id.actvRole)
        
        // Configurar roles
        val roles = UserRole.values().map { it.displayName }
        val roleAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, roles)
        actvRole.setAdapter(roleAdapter)
        
        existingUser?.let { user ->
            etUsername.setText(user.username)
            etUsername.isEnabled = false // No permitir cambiar username
            etFullName.setText(user.fullName)
            etEmail.setText(user.email)
            etPassword.hint = "Dejar vacío para mantener contraseña actual"
            actvRole.setText(user.role.displayName, false)
        }
        
        AlertDialog.Builder(this)
            .setTitle(if (existingUser == null) "Agregar Usuario" else "Editar Usuario")
            .setView(dialogView)
            .setPositiveButton("Guardar") { _, _ ->
                val username = etUsername.text.toString().trim()
                val fullName = etFullName.text.toString().trim()
                val email = etEmail.text.toString().trim()
                val password = etPassword.text.toString()
                val roleText = actvRole.text.toString()
                
                if (validateUserInput(username, fullName, password, existingUser)) {
                    val role = UserRole.values().find { it.displayName == roleText } ?: UserRole.VENDEDOR
                    saveUser(existingUser, username, fullName, email, password, role)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun validateUserInput(
        username: String,
        fullName: String,
        password: String,
        existingUser: User?
    ): Boolean {
        if (username.length < 3) {
            Toast.makeText(this, "El usuario debe tener al menos 3 caracteres", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (fullName.isEmpty()) {
            Toast.makeText(this, "El nombre completo es requerido", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (existingUser == null && password.length < 4) {
            Toast.makeText(this, "La contraseña debe tener al menos 4 caracteres", Toast.LENGTH_SHORT).show()
            return false
        }
        
        return true
    }
    
    private fun saveUser(
        existingUser: User?,
        username: String,
        fullName: String,
        email: String,
        password: String,
        role: UserRole
    ) {
        lifecycleScope.launch {
            try {
                if (existingUser == null) {
                    // Crear nuevo usuario
                    val hashedPassword = PasswordHelper.hashPasswordSimple(password)
                    val newUser = User(
                        username = username,
                        password = hashedPassword,
                        fullName = fullName,
                        email = email.ifEmpty { null },
                        role = role,
                        createdBy = sessionManager.getUserId()
                    )
                    
                    database.userDao().insertUser(newUser)
                    
                    activityLogger.log(
                        ActivityAction.CREATE_USER,
                        "Usuarios",
                        "Usuario creado: $username",
                        "Rol: ${role.displayName}"
                    )
                    
                    runOnUiThread {
                        Toast.makeText(this@UsersActivity, "Usuario creado exitosamente", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // Actualizar usuario existente
                    val updatedPassword = if (password.isNotEmpty()) {
                        PasswordHelper.hashPasswordSimple(password)
                    } else {
                        existingUser.password
                    }
                    
                    val updatedUser = existingUser.copy(
                        fullName = fullName,
                        email = email.ifEmpty { null },
                        password = updatedPassword,
                        role = role
                    )
                    
                    database.userDao().updateUser(updatedUser)
                    
                    activityLogger.log(
                        ActivityAction.EDIT_USER,
                        "Usuarios",
                        "Usuario editado: $username",
                        "Rol: ${role.displayName}"
                    )
                    
                    runOnUiThread {
                        Toast.makeText(this@UsersActivity, "Usuario actualizado exitosamente", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@UsersActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    
    private fun showUserOptionsDialog(user: User) {
        val currentUserId = sessionManager.getUserId()
        
        val options = mutableListOf<String>()
        options.add("Ver detalles")
        
        if (user.id != currentUserId) {
            options.add("Editar")
            options.add(if (user.isActive) "Desactivar" else "Activar")
            options.add("Resetear contraseña")
        }
        
        AlertDialog.Builder(this)
            .setTitle(user.fullName)
            .setItems(options.toTypedArray()) { _, which ->
                when (options[which]) {
                    "Ver detalles" -> showUserDetails(user)
                    "Editar" -> showAddUserDialog(user)
                    "Activar", "Desactivar" -> toggleUserActive(user)
                    "Resetear contraseña" -> resetPassword(user)
                }
            }
            .show()
    }
    
    private fun showUserDetails(user: User) {
        val lastLogin = if (user.lastLogin != null) {
            java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
                .format(java.util.Date(user.lastLogin))
        } else {
            "Nunca"
        }
        
        val message = buildString {
            append("👤 Usuario: ${user.username}\n")
            append("🔖 Rol: ${user.role.displayName}\n")
            append("📧 Email: ${user.email ?: "No registrado"}\n")
            append("✅ Estado: ${if (user.isActive) "Activo" else "Inactivo"}\n")
            append("🕐 Último login: $lastLogin\n")
            append("📊 Permisos: ${user.role.permissions.size}")
        }
        
        AlertDialog.Builder(this)
            .setTitle("Detalles de ${user.fullName}")
            .setMessage(message)
            .setPositiveButton("Cerrar", null)
            .show()
    }
    
    private fun toggleUserActive(user: User) {
        val action = if (user.isActive) "desactivar" else "activar"
        
        AlertDialog.Builder(this)
            .setTitle("${action.capitalize()} Usuario")
            .setMessage("¿Estás seguro de $action a ${user.fullName}?")
            .setPositiveButton("Sí") { _, _ ->
                lifecycleScope.launch {
                    database.userDao().setUserActive(user.id, !user.isActive)
                    
                    activityLogger.log(
                        ActivityAction.EDIT_USER,
                        "Usuarios",
                        "Usuario ${if (user.isActive) "desactivado" else "activado"}: ${user.username}"
                    )
                    
                    runOnUiThread {
                        Toast.makeText(
                            this@UsersActivity,
                            "Usuario ${if (user.isActive) "desactivado" else "activado"}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("No", null)
            .show()
    }
    
    private fun resetPassword(user: User) {
        val newPassword = PasswordHelper.generateTemporaryPassword(8)
        
        AlertDialog.Builder(this)
            .setTitle("Resetear Contraseña")
            .setMessage("Se generará una nueva contraseña temporal para ${user.fullName}:\n\n$newPassword\n\n¿Continuar?")
            .setPositiveButton("Sí, resetear") { _, _ ->
                lifecycleScope.launch {
                    val hashedPassword = PasswordHelper.hashPasswordSimple(newPassword)
                    database.userDao().updatePassword(user.id, hashedPassword)
                    
                    activityLogger.log(
                        ActivityAction.CHANGE_PASSWORD,
                        "Usuarios",
                        "Contraseña reseteada para: ${user.username}"
                    )
                    
                    runOnUiThread {
                        Toast.makeText(
                            this@UsersActivity,
                            "Contraseña reseteada. Nueva contraseña: $newPassword",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
