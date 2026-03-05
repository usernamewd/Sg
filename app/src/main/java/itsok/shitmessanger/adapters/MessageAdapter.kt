package itsok.shitmessanger.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import itsok.shitmessanger.databinding.ItemMessageOwnBinding
import itsok.shitmessanger.databinding.ItemMessageOtherBinding
import itsok.shitmessanger.models.Message
import itsok.shitmessanger.utils.DateUtils

class MessageAdapter(
    private var messages: List<Message>,
    private val currentUserId: Int
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    
    companion object {
        private const val VIEW_TYPE_OWN = 1
        private const val VIEW_TYPE_OTHER = 2
    }
    
    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isOwn(currentUserId)) {
            VIEW_TYPE_OWN
        } else {
            VIEW_TYPE_OTHER
        }
    }
    
    inner class OwnMessageViewHolder(
        private val binding: ItemMessageOwnBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(message: Message) {
            binding.messageText.text = message.text
            binding.messageTime.text = DateUtils.formatTime(message.createdAt)
        }
    }
    
    inner class OtherMessageViewHolder(
        private val binding: ItemMessageOtherBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(message: Message) {
            binding.senderName.text = message.getSenderName()
            binding.messageText.text = message.text
            binding.messageTime.text = DateUtils.formatTime(message.createdAt)
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_OWN -> {
                val binding = ItemMessageOwnBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                OwnMessageViewHolder(binding)
            }
            else -> {
                val binding = ItemMessageOtherBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                OtherMessageViewHolder(binding)
            }
        }
    }
    
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        when (holder) {
            is OwnMessageViewHolder -> holder.bind(message)
            is OtherMessageViewHolder -> holder.bind(message)
        }
    }
    
    override fun getItemCount(): Int = messages.size
    
    fun updateMessages(newMessages: List<Message>) {
        messages = newMessages
        notifyDataSetChanged()
    }
    
    fun addMessage(message: Message) {
        messages = messages + message
        notifyItemInserted(messages.size - 1)
    }
}
