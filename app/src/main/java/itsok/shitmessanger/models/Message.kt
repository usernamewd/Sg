package itsok.shitmessanger.models

import com.google.gson.annotations.SerializedName

data class Message(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("chat_id")
    val chatId: Int,
    
    @SerializedName("sender_id")
    val senderId: Int,
    
    @SerializedName("text")
    val text: String,
    
    @SerializedName("is_edited")
    val isEdited: Boolean = false,
    
    @SerializedName("created_at")
    val createdAt: String,
    
    @SerializedName("username")
    val username: String? = null,
    
    @SerializedName("display_name")
    val displayName: String? = null
) {
    fun isOwn(currentUserId: Int): Boolean {
        return senderId == currentUserId
    }
    
    fun getSenderName(): String {
        return displayName ?: username ?: "Неизвестно"
    }
}

data class MessagesResponse(
    @SerializedName("messages")
    val messages: List<Message> = emptyList()
)

data class MessageResponse(
    @SerializedName("message")
    val message: Message? = null,
    
    @SerializedName("error")
    val error: String? = null
)

data class SendMessageRequest(
    @SerializedName("text")
    val text: String
)

data class NewMessageEvent(
    @SerializedName("chat_id")
    val chatId: Int,
    
    @SerializedName("message")
    val message: Message
)

data class MessageDeletedEvent(
    @SerializedName("chat_id")
    val chatId: Int,
    
    @SerializedName("message_id")
    val messageId: Int
)

data class ChatUpdatedEvent(
    @SerializedName("chat")
    val chat: Chat
)

data class TypingEvent(
    @SerializedName("chat_id")
    val chatId: Int,
    
    @SerializedName("user_id")
    val userId: Int,
    
    @SerializedName("display_name")
    val displayName: String
)

data class StopTypingEvent(
    @SerializedName("chat_id")
    val chatId: Int,
    
    @SerializedName("user_id")
    val userId: Int
)
