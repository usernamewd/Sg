package itsok.shitmessanger.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import itsok.shitmessanger.models.User

class SessionManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREF_NAME = "messenger_session"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_BIO = "bio"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }
    
    fun saveUser(user: User) {
        prefs.edit {
            putInt(KEY_USER_ID, user.id)
            putString(KEY_USERNAME, user.username)
            putString(KEY_DISPLAY_NAME, user.displayName)
            putString(KEY_BIO, user.bio)
            putBoolean(KEY_IS_LOGGED_IN, true)
        }
    }
    
    fun getUser(): User? {
        if (!isLoggedIn()) return null
        
        return User(
            id = prefs.getInt(KEY_USER_ID, -1),
            username = prefs.getString(KEY_USERNAME, "") ?: "",
            displayName = prefs.getString(KEY_DISPLAY_NAME, "") ?: "",
            bio = prefs.getString(KEY_BIO, null)
        )
    }
    
    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, -1)
    }
    
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }
    
    fun clearSession() {
        prefs.edit {
            clear()
        }
    }
    
    fun updateDisplayName(displayName: String) {
        prefs.edit {
            putString(KEY_DISPLAY_NAME, displayName)
        }
    }
    
    fun updateBio(bio: String) {
        prefs.edit {
            putString(KEY_BIO, bio)
        }
    }
}
