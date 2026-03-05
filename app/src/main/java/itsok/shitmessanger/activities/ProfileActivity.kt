package itsok.shitmessanger.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import itsok.shitmessanger.databinding.ActivityProfileBinding
import itsok.shitmessanger.models.UpdateProfileRequest
import itsok.shitmessanger.network.RetrofitClient
import itsok.shitmessanger.network.SocketManager
import itsok.shitmessanger.utils.SessionManager
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityProfileBinding
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(this)
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
        
        loadUserInfo()
        
        binding.saveButton.setOnClickListener {
            saveProfile()
        }
        
        binding.logoutButton.setOnClickListener {
            showLogoutDialog()
        }
    }
    
    private fun loadUserInfo() {
        val user = sessionManager.getUser()
        user?.let {
            binding.avatarText.text = it.getInitials()
            binding.usernameText.text = "@${it.username}"
            binding.displayNameInput.setText(it.displayName)
            binding.bioInput.setText(it.bio ?: "")
        }
    }
    
    private fun saveProfile() {
        val displayName = binding.displayNameInput.text.toString().trim()
        val bio = binding.bioInput.text.toString().trim()
        
        showLoading(true)
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@ProfileActivity)
                    .updateProfile(UpdateProfileRequest(displayName, bio))
                
                if (response.isSuccessful) {
                    val userResponse = response.body()
                    if (userResponse?.user != null) {
                        sessionManager.saveUser(userResponse.user)
                        Toast.makeText(this@ProfileActivity, "Профиль обновлен!", Toast.LENGTH_SHORT).show()
                        loadUserInfo()
                    } else {
                        showError(userResponse?.error ?: "Ошибка обновления")
                    }
                } else {
                    showError("Ошибка обновления профиля")
                }
            } catch (e: Exception) {
                showError("Ошибка сети: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }
    
    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Выход")
            .setMessage("Вы уверены, что хотите выйти?")
            .setPositiveButton("Выйти") { _, _ ->
                logout()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
    
    private fun logout() {
        lifecycleScope.launch {
            try {
                RetrofitClient.getApiService(this@ProfileActivity).logout()
            } catch (e: Exception) {
                // Ignore error
            } finally {
                sessionManager.clearSession()
                SocketManager.getInstance().disconnect()
                
                val intent = Intent(this@ProfileActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
    
    private fun showLoading(show: Boolean) {
        binding.saveButton.visibility = if (show) View.GONE else View.VISIBLE
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
