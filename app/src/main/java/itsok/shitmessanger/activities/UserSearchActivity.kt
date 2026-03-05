package itsok.shitmessanger.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import itsok.shitmessanger.databinding.ActivityUserSearchBinding
import itsok.shitmessanger.models.User
import itsok.shitmessanger.adapters.UserAdapter
import itsok.shitmessanger.network.RetrofitClient
import kotlinx.coroutines.launch

class UserSearchActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityUserSearchBinding
    private lateinit var userAdapter: UserAdapter
    private val users = mutableListOf<User>()
    private val searchHandler = Handler(Looper.getMainLooper())
    private var searchRunnable: Runnable? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupRecyclerView()
        setupListeners()
    }
    
    private fun setupRecyclerView() {
        userAdapter = UserAdapter(users) { user ->
            createDM(user.username)
        }
        
        binding.resultsList.apply {
            layoutManager = LinearLayoutManager(this@UserSearchActivity)
            adapter = userAdapter
        }
    }
    
    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
        
        binding.searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            
            override fun afterTextChanged(s: android.text.Editable?) {
                val query = s?.toString()?.trim() ?: ""
                
                searchRunnable?.let { searchHandler.removeCallbacks(it) }
                
                if (query.length >= 2) {
                    searchRunnable = Runnable {
                        searchUsers(query)
                    }.also {
                        searchHandler.postDelayed(it, 300)
                    }
                } else {
                    users.clear()
                    userAdapter.updateUsers(users)
                    updateEmptyState()
                }
            }
        })
    }
    
    private fun searchUsers(query: String) {
        showLoading(true)
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@UserSearchActivity)
                    .searchUsers(query)
                
                if (response.isSuccessful) {
                    val usersResponse = response.body()
                    users.clear()
                    users.addAll(usersResponse?.users ?: emptyList())
                    userAdapter.updateUsers(users)
                    updateEmptyState()
                } else {
                    showError("Ошибка поиска")
                }
            } catch (e: Exception) {
                showError("Ошибка сети: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }
    
    private fun createDM(username: String) {
        showLoading(true)
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@UserSearchActivity)
                    .createDM(itsok.shitmessanger.models.CreateDMRequest(username))
                
                if (response.isSuccessful) {
                    val chatResponse = response.body()
                    if (chatResponse?.chat != null) {
                        Toast.makeText(this@UserSearchActivity, "Чат создан!", Toast.LENGTH_SHORT).show()
                        
                        val intent = Intent(this@UserSearchActivity, ChatActivity::class.java).apply {
                            putExtra("chat_id", chatResponse.chat.id)
                            putExtra("chat_title", chatResponse.chat.getDisplayTitle(-1))
                            putExtra("chat_type", chatResponse.chat.type.name)
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        showError(chatResponse?.error ?: "Ошибка создания чата")
                    }
                } else {
                    showError("Ошибка создания чата")
                }
            } catch (e: Exception) {
                showError("Ошибка сети: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }
    
    private fun updateEmptyState() {
        binding.emptyState.visibility = if (users.isEmpty()) View.VISIBLE else View.GONE
        binding.resultsList.visibility = if (users.isEmpty()) View.GONE else View.VISIBLE
    }
    
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
