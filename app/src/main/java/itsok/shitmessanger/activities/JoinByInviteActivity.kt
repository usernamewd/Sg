package itsok.shitmessanger.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import itsok.shitmessanger.databinding.ActivityJoinInviteBinding
import itsok.shitmessanger.network.RetrofitClient
import kotlinx.coroutines.launch

class JoinByInviteActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityJoinInviteBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJoinInviteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Check if opened from deep link
        handleDeepLink(intent)
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
        
        binding.joinButton.setOnClickListener {
            joinByInvite()
        }
    }
    
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleDeepLink(intent)
    }
    
    private fun handleDeepLink(intent: Intent?) {
        val data: Uri? = intent?.data
        if (data != null && data.pathSegments.size >= 2) {
            val inviteCode = data.pathSegments[1]
            binding.codeInput.setText(inviteCode)
            joinByInvite(inviteCode)
        }
    }
    
    private fun joinByInvite(code: String? = null) {
        val inviteCode = code ?: binding.codeInput.text.toString().trim()
        
        if (inviteCode.isEmpty()) {
            Toast.makeText(this, "Введите код приглашения", Toast.LENGTH_SHORT).show()
            return
        }
        
        showLoading(true)
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@JoinByInviteActivity)
                    .joinByInvite(inviteCode)
                
                if (response.isSuccessful) {
                    val chatResponse = response.body()
                    if (chatResponse?.chat != null) {
                        val message = if (chatResponse.alreadyMember == true) {
                            "Вы уже в этом чате"
                        } else {
                            "Вы присоединились к чату!"
                        }
                        Toast.makeText(this@JoinByInviteActivity, message, Toast.LENGTH_SHORT).show()
                        
                        val intent = Intent(this@JoinByInviteActivity, ChatActivity::class.java).apply {
                            putExtra("chat_id", chatResponse.chat.id)
                            putExtra("chat_title", chatResponse.chat.title)
                            putExtra("chat_type", chatResponse.chat.type.name)
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        showError(chatResponse?.error ?: "Ошибка присоединения")
                    }
                } else {
                    showError("Неверная ссылка приглашения")
                }
            } catch (e: Exception) {
                showError("Ошибка сети: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }
    
    private fun showLoading(show: Boolean) {
        binding.joinButton.visibility = if (show) View.GONE else View.VISIBLE
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
