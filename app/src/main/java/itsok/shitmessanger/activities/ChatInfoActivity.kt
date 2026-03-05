package itsok.shitmessanger.activities

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import itsok.shitmessanger.databinding.ActivityChatInfoBinding
import itsok.shitmessanger.models.ChatType
import itsok.shitmessanger.models.Member
import itsok.shitmessanger.adapters.MemberAdapter
import itsok.shitmessanger.network.RetrofitClient
import itsok.shitmessanger.network.RetrofitClient.Companion.BASE_URL
import kotlinx.coroutines.launch

class ChatInfoActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityChatInfoBinding
    private lateinit var memberAdapter: MemberAdapter
    
    private var chatId: Int = -1
    private var inviteCode: String? = null
    private val members = mutableListOf<Member>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        chatId = intent.getIntExtra("chat_id", -1)
        
        if (chatId == -1) {
            Toast.makeText(this, "Ошибка: чат не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        setupToolbar()
        setupRecyclerView()
        setupListeners()
        
        loadChatInfo()
    }
    
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun setupRecyclerView() {
        memberAdapter = MemberAdapter(members)
        
        binding.membersList.apply {
            layoutManager = LinearLayoutManager(this@ChatInfoActivity)
            adapter = memberAdapter
        }
    }
    
    private fun setupListeners() {
        binding.copyButton.setOnClickListener {
            inviteCode?.let { code ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Invite Link", "${BASE_URL}join/$code")
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "Ссылка скопирована!", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.leaveButton.setOnClickListener {
            showLeaveDialog()
        }
    }
    
    private fun loadChatInfo() {
        lifecycleScope.launch {
            try {
                // Load chat details
                val chatResponse = RetrofitClient.getApiService(this@ChatInfoActivity)
                    .getChat(chatId)
                
                if (chatResponse.isSuccessful) {
                    val chat = chatResponse.body()?.chat
                    chat?.let {
                        binding.chatTitle.text = it.title
                        binding.chatType.text = when (it.type) {
                            ChatType.DM -> getString(itsok.shitmessanger.R.string.type_dm)
                            ChatType.GROUP -> getString(itsok.shitmessanger.R.string.type_group)
                            ChatType.CHANNEL -> getString(itsok.shitmessanger.R.string.type_channel)
                        }
                        
                        binding.avatarText.text = it.getInitials(-1)
                        
                        // Show invite section for groups and channels
                        if (it.type != ChatType.DM && it.inviteCode != null) {
                            inviteCode = it.inviteCode
                            binding.inviteSection.visibility = View.VISIBLE
                            binding.inviteLink.setText("${BASE_URL}join/${it.inviteCode}")
                        }
                    }
                }
                
                // Load members
                val membersResponse = RetrofitClient.getApiService(this@ChatInfoActivity)
                    .getChatMembers(chatId)
                
                if (membersResponse.isSuccessful) {
                    val membersList = membersResponse.body()?.members ?: emptyList()
                    members.clear()
                    members.addAll(membersList)
                    memberAdapter.updateMembers(members)
                }
            } catch (e: Exception) {
                Toast.makeText(this@ChatInfoActivity, "Ошибка загрузки: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun showLeaveDialog() {
        AlertDialog.Builder(this)
            .setTitle("Покинуть чат")
            .setMessage("Вы уверены, что хотите покинуть этот чат?")
            .setPositiveButton("Покинуть") { _, _ ->
                leaveChat()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
    
    private fun leaveChat() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getApiService(this@ChatInfoActivity)
                    .leaveChat(chatId)
                
                if (response.isSuccessful) {
                    Toast.makeText(this@ChatInfoActivity, "Вы покинули чат", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(this@ChatInfoActivity, "Ошибка выхода из чата", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ChatInfoActivity, "Ошибка сети: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
