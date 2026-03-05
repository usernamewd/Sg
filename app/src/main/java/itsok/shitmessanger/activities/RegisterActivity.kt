package itsok.shitmessanger.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import itsok.shitmessanger.databinding.ActivityRegisterBinding
import itsok.shitmessanger.models.RegisterRequest
import itsok.shitmessanger.network.RetrofitClient
import itsok.shitmessanger.network.SocketManager
import itsok.shitmessanger.utils.SessionManager
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(this)
        
        binding.registerButton.setOnClickListener {
            attemptRegister()
        }
        
        binding.loginLink.setOnClickListener {
            finish()
        }
    }
    
    private fun attemptRegister() {
        val username = binding.usernameInput.text.toString().trim().lowercase()
        val displayName = binding.displayNameInput.text.toString().trim()
        val password = binding.passwordInput.text.toString()
        
        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Введите имя пользователя и пароль", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (username.length < 3) {
            Toast.makeText(this, "Имя пользователя должно быть не менее 3 символов", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (password.length < 6) {
            Toast.makeText(this, "Пароль должен быть не менее 6 символов", Toast.LENGTH_SHORT).show()
            return
        }
        
        showLoading(true)
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@RegisterActivity)
                    .register(RegisterRequest(
                        username = username,
                        password = password,
                        displayName = displayName.ifEmpty { username }
                    ))
                
                if (response.isSuccessful) {
                    val authResponse = response.body()
                    if (authResponse?.user != null) {
                        sessionManager.saveUser(authResponse.user)
                        SocketManager.getInstance().connect()
                        
                        Toast.makeText(this@RegisterActivity, "Добро пожаловать!", Toast.LENGTH_SHORT).show()
                        
                        startActivity(Intent(this@RegisterActivity, MainActivity::class.java))
                        finishAffinity()
                    } else {
                        showError(authResponse?.error ?: "Ошибка регистрации")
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
        return when {
            errorBody?.contains("уже занято") == true -> "Имя пользователя уже занято"
            errorBody?.contains("обязательны") == true -> "Заполните все обязательные поля"
            else -> "Ошибка регистрации"
        }
    }
    
    private fun showLoading(show: Boolean) {
        binding.registerButton.visibility = if (show) View.GONE else View.VISIBLE
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
