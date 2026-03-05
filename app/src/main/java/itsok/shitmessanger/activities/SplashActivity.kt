package itsok.shitmessanger.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import itsok.shitmessanger.network.RetrofitClient
import itsok.shitmessanger.utils.SessionManager
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val sessionManager = SessionManager(this)
        
        if (sessionManager.isLoggedIn()) {
            // Verify session is still valid
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.getApiService(this@SplashActivity).getCurrentUser()
                    if (response.isSuccessful) {
                        startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                    } else {
                        sessionManager.clearSession()
                        startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                    }
                } catch (e: Exception) {
                    // Network error, still try to proceed
                    startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                }
                finish()
            }
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
