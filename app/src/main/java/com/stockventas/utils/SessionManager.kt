package com.stockventas.utils

import android.content.Context
import android.content.SharedPreferences
import com.stockventas.models.Permission
import com.stockventas.models.User
import com.stockventas.models.UserRole

class SessionManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "user_session",
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_EMAIL = "email"
        private const val KEY_ROLE = "role"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_LOGIN_TIME = "login_time"
        
        @Volatile
        private var INSTANCE: SessionManager? = null
        
        fun getInstance(context: Context): SessionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SessionManager(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
    
    fun login(user: User) {
        prefs.edit().apply {
            putLong(KEY_USER_ID, user.id)
            putString(KEY_USERNAME, user.username)
            putString(KEY_FULL_NAME, user.fullName)
            putString(KEY_EMAIL, user.email)
            putString(KEY_ROLE, user.role.name)
            putBoolean(KEY_IS_LOGGED_IN, true)
            putLong(KEY_LOGIN_TIME, System.currentTimeMillis())
            apply()
        }
    }
    
    fun logout() {
        prefs.edit().clear().apply()
    }
    
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }
    
    fun getUserId(): Long {
        return prefs.getLong(KEY_USER_ID, -1)
    }
    
    fun getUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }
    
    fun getFullName(): String? {
        return prefs.getString(KEY_FULL_NAME, null)
    }
    
    fun getEmail(): String? {
        return prefs.getString(KEY_EMAIL, null)
    }
    
    fun getUserRole(): UserRole? {
        val roleName = prefs.getString(KEY_ROLE, null) ?: return null
        return try {
            UserRole.valueOf(roleName)
        } catch (e: IllegalArgumentException) {
            null
        }
    }
    
    fun getLoginTime(): Long {
        return prefs.getLong(KEY_LOGIN_TIME, 0)
    }
    
    fun hasPermission(permission: Permission): Boolean {
        val role = getUserRole() ?: return false
        return role.permissions.contains(permission)
    }
    
    fun hasAnyPermission(vararg permissions: Permission): Boolean {
        val role = getUserRole() ?: return false
        return permissions.any { role.permissions.contains(it) }
    }
    
    fun hasAllPermissions(vararg permissions: Permission): Boolean {
        val role = getUserRole() ?: return false
        return permissions.all { role.permissions.contains(it) }
    }
    
    fun isAdmin(): Boolean {
        return getUserRole() == UserRole.ADMIN
    }
    
    fun isSupervisor(): Boolean {
        return getUserRole() == UserRole.SUPERVISOR
    }
    
    fun isVendedor(): Boolean {
        return getUserRole() == UserRole.VENDEDOR
    }
}
