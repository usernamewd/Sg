package itsok.shitmessanger.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import itsok.shitmessanger.databinding.ActivityCreateGroupBinding
import itsok.shitmessanger.models.CreateGroupRequest
import itsok.shitmessanger.network.RetrofitClient
import kotlinx.coroutines.launch

class CreateGroupActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCreateGroupBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateGroupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
        
        binding.createButton.setOnClickListener {
            createGroup()
        }
    }
    
    private fun createGroup() {
        val title = binding.titleInput.text.toString().trim()
        
        if (title.isEmpty()) {
            Toast.makeText(this, "Введите название группы", Toast.LENGTH_SHORT).show()
            return
        }
        
        showLoading(true)
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@CreateGroupActivity)
                    .createGroup(CreateGroupRequest(
                        title = title,
                        isPrivate = binding.privateCheckbox.isChecked
                    ))
                
                if (response.isSuccessful) {
                    val chatResponse = response.body()
                    if (chatResponse?.chat != null) {
                        Toast.makeText(this@CreateGroupActivity, "Группа создана!", Toast.LENGTH_SHORT).show()
                        
                        val intent = Intent(this@CreateGroupActivity, ChatActivity::class.java).apply {
                            putExtra("chat_id", chatResponse.chat.id)
                            putExtra("chat_title", chatResponse.chat.title)
                            putExtra("chat_type", chatResponse.chat.type.name)
                            putExtra("member_count", 1)
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        showError(chatResponse?.error ?: "Ошибка создания группы")
                    }
                } else {
                    showError("Ошибка создания группы")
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
