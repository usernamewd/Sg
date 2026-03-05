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
import itsok.shitmessanger.databinding.ActivityChatBinding
import itsok.shitmessanger.models.*
import itsok.shitmessanger.adapters.MessageAdapter
import itsok.shitmessanger.network.RetrofitClient
import itsok.shitmessanger.network.SocketManager
import itsok.shitmessanger.utils.DateUtils
import itsok.shitmessanger.utils.SessionManager
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityChatBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var messageAdapter: MessageAdapter
    
    private var chatId: Int = -1
    private var chatType: ChatType = ChatType.DM
    private val messages = mutableListOf<Message>()
    private var isTyping = false
    private val typingHandler = Handler(Looper.getMainLooper())
    private var typingRunnable: Runnable? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(this)
        
        chatId = intent.getIntExtra("chat_id", -1)
        val chatTitle = intent.getStringExtra("chat_title") ?: "Чат"
        chatType = ChatType.valueOf(intent.getStringExtra("chat_type") ?: "DM")
        val isOnline = intent.getBooleanExtra("is_online", false)
        val memberCount = intent.getIntExtra("member_count", 0)
        
        if (chatId == -1) {
            Toast.makeText(this, "Ошибка: чат не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        setupToolbar(chatTitle, isOnline, memberCount)
        setupRecyclerView()
        setupListeners()
        setupSocketListeners()
        
        loadMessages()
    }
    
    override fun onResume() {
        super.onResume()
        SocketManager.getInstance().joinChat(chatId)
    }
    
    override fun onPause() {
        super.onPause()
        SocketManager.getInstance().leaveChat(chatId)
    }
    
    private fun setupToolbar(title: String, isOnline: Boolean, memberCount: Int) {
        binding.chatTitle.text = title
        
        binding.chatStatus.text = when (chatType) {
            ChatType.DM -> if (isOnline) "в сети" else "не в сети"
            else -> "$memberCount участников"
        }
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
        
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                android.R.id.home -> {
                    finish()
                    true
                }
                else -> false
            }
        }
        
        binding.chatMenuBtn.setOnClickListener {
            openChatInfo()
        }
    }
    
    private fun setupRecyclerView() {
        messageAdapter = MessageAdapter(messages, sessionManager.getUserId())
        
        binding.messagesList.apply {
            layoutManager = LinearLayoutManager(this@ChatActivity).apply {
                stackFromEnd = true
            }
            adapter = messageAdapter
        }
    }
    
    private fun setupListeners() {
        binding.sendButton.setOnClickListener {
            sendMessage()
        }
        
        binding.messageInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            
            override fun afterTextChanged(s: android.text.Editable?) {
                if (!isTyping) {
                    isTyping = true
                    SocketManager.getInstance().emitTyping(chatId)
                }
                
                typingRunnable?.let { typingHandler.removeCallbacks(it) }
                typingRunnable = Runnable {
                    isTyping = false
                    SocketManager.getInstance().emitStopTyping(chatId)
                }.also {
                    typingHandler.postDelayed(it, 1000)
                }
            }
        })
        
        binding.emojiButton.setOnClickListener {
            // TODO: Show emoji picker
            Toast.makeText(this, "Emoji picker coming soon", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupSocketListeners() {
        SocketManager.getInstance().apply {
            onNewMessage = { event ->
                runOnUiThread {
                    if (event.chatId == chatId) {
                        messages.add(event.message)
                        messageAdapter.notifyItemInserted(messages.size - 1)
                        scrollToBottom()
                    }
                }
            }
            
            onMessageDeleted = { event ->
                runOnUiThread {
                    if (event.chatId == chatId) {
                        val index = messages.indexOfFirst { it.id == event.messageId }
                        if (index != -1) {
                            messages.removeAt(index)
                            messageAdapter.notifyItemRemoved(index)
                        }
                    }
                }
            }
            
            onUserTyping = { event ->
                runOnUiThread {
                    if (event.chatId == chatId && event.userId != sessionManager.getUserId()) {
                        showTypingIndicator(event.displayName)
                    }
                }
            }
            
            onUserStopTyping = { event ->
                runOnUiThread {
                    if (event.chatId == chatId) {
                        hideTypingIndicator()
                    }
                }
            }
        }
    }
    
    private fun loadMessages() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@ChatActivity)
                    .getMessages(chatId, limit = 50)
                
                if (response.isSuccessful) {
                    val messagesResponse = response.body()
                    messages.clear()
                    messages.addAll(messagesResponse?.messages ?: emptyList())
                    messageAdapter.updateMessages(messages)
                    scrollToBottom()
                } else {
                    showError("Ошибка загрузки сообщений")
                }
            } catch (e: Exception) {
                showError("Ошибка сети: ${e.message}")
            }
        }
    }
    
    private fun sendMessage() {
        val text = binding.messageInput.text.toString().trim()
        if (text.isEmpty()) return
        
        binding.messageInput.text?.clear()
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@ChatActivity)
                    .sendMessage(chatId, SendMessageRequest(text))
                
                if (!response.isSuccessful) {
                    showError("Ошибка отправки сообщения")
                }
            } catch (e: Exception) {
                showError("Ошибка сети: ${e.message}")
            }
        }
    }
    
    private fun showTypingIndicator(displayName: String) {
        binding.typingIndicator.text = "$displayName печатает..."
        binding.typingIndicator.visibility = View.VISIBLE
        
        typingHandler.postDelayed({
            hideTypingIndicator()
        }, 3000)
    }
    
    private fun hideTypingIndicator() {
        binding.typingIndicator.visibility = View.GONE
    }
    
    private fun scrollToBottom() {
        if (messages.isNotEmpty()) {
            binding.messagesList.scrollToPosition(messages.size - 1)
        }
    }
    
    private fun openChatInfo() {
        val intent = Intent(this, ChatInfoActivity::class.java).apply {
            putExtra("chat_id", chatId)
        }
        startActivity(intent)
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
