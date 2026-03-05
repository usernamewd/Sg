package itsok.shitmessanger.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import itsok.shitmessanger.databinding.ItemChatBinding
import itsok.shitmessanger.models.Chat
import itsok.shitmessanger.models.ChatType
import itsok.shitmessanger.utils.DateUtils

class ChatAdapter(
    private var chats: List<Chat>,
    private val currentUserId: Int,
    private val onChatClick: (Chat) -> Unit
) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {
    
    inner class ChatViewHolder(
        private val binding: ItemChatBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(chat: Chat) {
            val title = chat.getDisplayTitle(currentUserId)
            val initials = chat.getInitials(currentUserId)
            
            binding.chatName.text = title
            binding.avatarText.text = initials
            binding.lastMessage.text = chat.lastMessage ?: "Нет сообщений"
            binding.chatTime.text = DateUtils.formatMessageTime(chat.lastMessageTime)
            
            // Set avatar background based on chat type
            when (chat.type) {
                ChatType.GROUP -> binding.avatarBackground.setBackgroundResource(
                    itsok.shitmessanger.R.drawable.bg_avatar_group
                )
                ChatType.CHANNEL -> binding.avatarBackground.setBackgroundResource(
                    itsok.shitmessanger.R.drawable.bg_avatar_channel
                )
                else -> binding.avatarBackground.setBackgroundResource(
                    itsok.shitmessanger.R.drawable.bg_avatar
                )
            }
            
            // Show online indicator for DMs
            binding.onlineIndicator.visibility = if (chat.isOnline(currentUserId)) {
                View.VISIBLE
            } else {
                View.GONE
            }
            
            binding.chatItem.setOnClickListener {
                onChatClick(chat)
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ItemChatBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ChatViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(chats[position])
    }
    
    override fun getItemCount(): Int = chats.size
    
    fun updateChats(newChats: List<Chat>) {
        chats = newChats
        notifyDataSetChanged()
    }
}
