package com.stockventas.ui.activitylog

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.stockventas.R
import com.stockventas.adapters.ActivityLogAdapter
import com.stockventas.database.AppDatabase
import com.stockventas.models.Permission
import com.stockventas.utils.SessionManager

class ActivityLogActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ActivityLogAdapter
    private lateinit var tvEmptyState: TextView
    
    private lateinit var database: AppDatabase
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        sessionManager = SessionManager.getInstance(this)
        
        // Verificar permisos
        if (!sessionManager.hasPermission(Permission.VIEW_ACTIVITY_LOG)) {
            Toast.makeText(this, "No tienes permiso para ver el registro", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        
        setContentView(R.layout.activity_activity_log)
        
        supportActionBar?.title = "Registro de Actividades"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        database = AppDatabase.getDatabase(this)
        
        initViews()
        setupRecyclerView()
        loadLogs()
    }
    
    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewLogs)
        tvEmptyState = findViewById(R.id.tvEmptyState)
    }
    
    private fun setupRecyclerView() {
        adapter = ActivityLogAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }
    
    private fun loadLogs() {
        database.activityLogDao().getRecentLogs().observe(this) { logs ->
            if (logs.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                tvEmptyState.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                adapter.submitList(logs)
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
