package itsok.shitmessanger.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import itsok.shitmessanger.databinding.ActivityLoginBinding
import itsok.shitmessanger.models.LoginRequest
import itsok.shitmessanger.network.RetrofitClient
import itsok.shitmessanger.network.SocketManager
import itsok.shitmessanger.utils.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(this)
        
        binding.loginButton.setOnClickListener {
            attemptLogin()
        }
        
        binding.registerLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
    
    private fun attemptLogin() {
        val username = binding.usernameInput.text.toString().trim().lowercase()
        val password = binding.passwordInput.text.toString()
        
        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Введите имя пользователя и пароль", Toast.LENGTH_SHORT).show()
            return
        }
        
        showLoading(true)
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@LoginActivity)
                    .login(LoginRequest(username, password))
                
                if (response.isSuccessful) {
                    val authResponse = response.body()
                    if (authResponse?.user != null) {
                        sessionManager.saveUser(authResponse.user)
                        SocketManager.getInstance().connect()
                        
                        Toast.makeText(this@LoginActivity, "Добро пожаловать!", Toast.LENGTH_SHORT).show()
                        
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                    } else {
                        showError(authResponse?.error ?: "Ошибка входа")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    showError(parseError(errorBody))
                }
            } catch (e: Exception) {
                showError("Ошибка сети: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }
    
    private fun parseError(errorBody: String?): String {
        return try {
            if (errorBody?.contains("Неверное") == true) {
                "Неверное имя пользователя или пароль"
            } else {
                "Ошибка входа"
            }
        } catch (e: Exception) {
            "Ошибка входа"
        }
    }
    
    private fun showLoading(show: Boolean) {
        binding.loginButton.visibility = if (show) View.GONE else View.VISIBLE
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
