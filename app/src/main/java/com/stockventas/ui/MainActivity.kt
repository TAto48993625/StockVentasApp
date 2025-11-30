package com.stockventas.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.stockventas.R
import com.stockventas.ui.auth.LoginActivity
import com.stockventas.ui.fragments.HomeFragment
import com.stockventas.ui.fragments.InventoryFragment
import com.stockventas.ui.fragments.MoreFragment
import com.stockventas.ui.pos.POSActivity
import com.stockventas.utils.SessionManager
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    
    private lateinit var sessionManager: SessionManager
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var tvGreeting: TextView
    private lateinit var tvDate: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Inicializar SessionManager
        sessionManager = SessionManager.getInstance(this)
        
        // Verificar si hay sesión activa
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin()
            return
        }
        
        setContentView(R.layout.activity_main)
        
        // Ocultar ActionBar para usar header personalizado
        supportActionBar?.hide()
        
        // Vincular vistas
        bottomNavigation = findViewById(R.id.bottomNavigation)
        tvGreeting = findViewById(R.id.tvGreeting)
        tvDate = findViewById(R.id.tvDate)
        
        // Actualizar header
        updateHeader()
        
        // Cargar fragment inicial
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }
        
        // Configurar navegación
        setupBottomNavigation()
    }
    
    private fun updateHeader() {
        // Obtener nombre de usuario
        val fullName = sessionManager.getFullName() ?: "Usuario"
        val firstName = fullName.split(" ").firstOrNull() ?: fullName
        
        // Saludo según hora
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 0..11 -> "Buenos días"
            in 12..18 -> "Buenas tardes"
            else -> "Buenas noches"
        }
        
        tvGreeting.text = "$greeting, $firstName 👋"
        
        // Fecha formateada
        val dateFormat = SimpleDateFormat("EEEE, dd 'de' MMMM", Locale("es", "ES"))
        val today = dateFormat.format(Date())
        tvDate.text = today.replaceFirstChar { it.uppercase() }
    }
    
    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.navigation_sell -> {
                    // Acceso directo al POS
                    startActivity(Intent(this, POSActivity::class.java))
                    // Mantener selección en Home
                    bottomNavigation.selectedItemId = R.id.navigation_home
                    true
                }
                R.id.navigation_inventory -> {
                    loadFragment(InventoryFragment())
                    true
                }
                R.id.navigation_more -> {
                    loadFragment(MoreFragment())
                    true
                }
                else -> false
            }
        }
    }
    
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                showLogoutDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Está seguro que desea cerrar sesión?")
            .setPositiveButton("Sí") { _, _ ->
                sessionManager.logout()
                navigateToLogin()
            }
            .setNegativeButton("No", null)
            .show()
    }
    
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    override fun onResume() {
        super.onResume()
        // Actualizar header al volver
        updateHeader()
    }
}
