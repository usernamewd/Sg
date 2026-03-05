package itsok.shitmessanger.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import itsok.shitmessanger.databinding.ActivityCreateChannelBinding
import itsok.shitmessanger.models.CreateChannelRequest
import itsok.shitmessanger.network.RetrofitClient
import kotlinx.coroutines.launch

class CreateChannelActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCreateChannelBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateChannelBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
        
        binding.createButton.setOnClickListener {
            createChannel()
        }
    }
    
    private fun createChannel() {
        val title = binding.titleInput.text.toString().trim()
        
        if (title.isEmpty()) {
            Toast.makeText(this, "Введите название канала", Toast.LENGTH_SHORT).show()
            return
        }
        
        showLoading(true)
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@CreateChannelActivity)
                    .createChannel(CreateChannelRequest(
                        title = title,
                        isPrivate = binding.privateCheckbox.isChecked
                    ))
                
                if (response.isSuccessful) {
                    val chatResponse = response.body()
                    if (chatResponse?.chat != null) {
                        Toast.makeText(this@CreateChannelActivity, "Канал создан!", Toast.LENGTH_SHORT).show()
                        
                        val intent = Intent(this@CreateChannelActivity, ChatActivity::class.java).apply {
                            putExtra("chat_id", chatResponse.chat.id)
                            putExtra("chat_title", chatResponse.chat.title)
                            putExtra("chat_type", chatResponse.chat.type.name)
                            putExtra("member_count", 1)
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        showError(chatResponse?.error ?: "Ошибка создания канала")
                    }
                } else {
                    showError("Ошибка создания канала")
                }
            } catch (e: Exception) {
                showError("Ошибка сети: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }
    
    private fun showLoading(show: Boolean) {
        binding.createButton.visibility = if (show) View.GONE else View.VISIBLE
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
