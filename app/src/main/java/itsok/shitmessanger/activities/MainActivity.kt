package itsok.shitmessanger.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import itsok.shitmessanger.databinding.ActivityMainBinding
import itsok.shitmessanger.databinding.DialogNewChatBinding
import itsok.shitmessanger.models.Chat
import itsok.shitmessanger.adapters.ChatAdapter
import itsok.shitmessanger.network.RetrofitClient
import itsok.shitmessanger.network.SocketManager
import itsok.shitmessanger.utils.SessionManager
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var chatAdapter: ChatAdapter
    private val chats = mutableListOf<Chat>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(this)
        
        setupRecyclerView()
        setupListeners()
        setupSocketListeners()
        
        // Connect socket
        SocketManager.getInstance().connect()
    }
    
    override fun onResume() {
        super.onResume()
        loadChats()
    }
    
    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(chats, sessionManager.getUserId()) { chat ->
            openChat(chat)
        }
        
        binding.chatList.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = chatAdapter
        }
    }
    
    private fun setupListeners() {
        binding.newChatButton.setOnClickListener {
            showNewChatDialog()
        }
        
        binding.swipeRefresh.setOnRefreshListener {
            loadChats()
        }
        
        binding.searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                filterChats(s?.toString() ?: "")
            }
        })
        
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                itsok.shitmessanger.R.id.nav_chats -> true
                itsok.shitmessanger.R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }
    
    private fun setupSocketListeners() {
        SocketManager.getInstance().apply {
            onChatUpdated = { event ->
                runOnUiThread {
                    loadChats()
                }
            }
            onNewMessage = { event ->
                runOnUiThread {
                    loadChats()
                }
            }
        }
    }
    
    private fun showNewChatDialog() {
        val dialog = BottomSheetDialog(this)
        val dialogBinding = DialogNewChatBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        
        dialogBinding.newDMOption.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, UserSearchActivity::class.java))
        }
        
        dialogBinding.newGroupOption.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, CreateGroupActivity::class.java))
        }
        
        dialogBinding.newChannelOption.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, CreateChannelActivity::class.java))
        }
        
        dialogBinding.joinByInviteOption.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, JoinByInviteActivity::class.java))
        }
        
        dialog.show()
    }
    
    private fun loadChats() {
        showLoading(true)
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@MainActivity).getChats()
                
                if (response.isSuccessful) {
                    val chatsResponse = response.body()
                    chats.clear()
                    chats.addAll(chatsResponse?.chats ?: emptyList())
                    chatAdapter.updateChats(chats)
                    updateEmptyState()
                } else {
                    if (response.code() == 401) {
                        sessionManager.clearSession()
                        startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                        finish()
                    } else {
                        showError("Ошибка загрузки чатов")
                    }
                }
            } catch (e: Exception) {
                showError("Ошибка сети: ${e.message}")
            } finally {
                showLoading(false)
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }
    
    private fun filterChats(query: String) {
        val filtered = if (query.isEmpty()) {
            chats
        } else {
            chats.filter { 
                it.getDisplayTitle(sessionManager.getUserId())
                    .contains(query, ignoreCase = true) 
            }
        }
        chatAdapter.updateChats(filtered)
    }
    
    private fun openChat(chat: Chat) {
        val intent = Intent(this, ChatActivity::class.java).apply {
            putExtra("chat_id", chat.id)
            putExtra("chat_title", chat.getDisplayTitle(sessionManager.getUserId()))
            putExtra("chat_type", chat.type.name)
            putExtra("is_online", chat.isOnline(sessionManager.getUserId()))
            putExtra("member_count", chat.memberCount)
        }
        startActivity(intent)
    }
    
    private fun updateEmptyState() {
        binding.emptyState.visibility = if (chats.isEmpty()) View.VISIBLE else View.GONE
        binding.chatList.visibility = if (chats.isEmpty()) View.GONE else View.VISIBLE
    }
    
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        SocketManager.getInstance().disconnect()
    }
}
