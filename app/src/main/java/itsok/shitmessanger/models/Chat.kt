package itsok.shitmessanger.models

import com.google.gson.annotations.SerializedName

enum class ChatType {
    @SerializedName("dm")
    DM,
    
    @SerializedName("group")
    GROUP,
    
    @SerializedName("channel")
    CHANNEL
}

data class Chat(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("type")
    val type: ChatType,
    
    @SerializedName("title")
    val title: String? = null,
    
    @SerializedName("created_by")
    val createdBy: Int? = null,
    
    @SerializedName("is_private")
    val isPrivate: Boolean = true,
    
    @SerializedName("invite_code")
    val inviteCode: String? = null,
    
    @SerializedName("created_at")
    val createdAt: String? = null,
    
    @SerializedName("member_count")
    val memberCount: Int = 0,
    
    @SerializedName("last_message")
    val lastMessage: String? = null,
    
    @SerializedName("last_message_time")
    val lastMessageTime: String? = null,
    
    @SerializedName("other_user")
    val otherUser: User? = null
) {
    fun getDisplayTitle(currentUserId: Int): String {
        return when (type) {
            ChatType.DM -> otherUser?.displayName ?: otherUser?.username ?: title ?: "Неизвестно"
            else -> title ?: "Без названия"
        }
    }
    
    fun getInitials(currentUserId: Int): String {
        val name = getDisplayTitle(currentUserId)
        return name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    }
    
    fun getStatusText(currentUserId: Int): String {
        return when (type) {
            ChatType.DM -> if (otherUser?.isOnline == true) "в сети" else "не в сети"
            else -> "$memberCount участников"
        }
    }
    
    fun isOnline(currentUserId: Int): Boolean {
        return type == ChatType.DM && otherUser?.isOnline == true
    }
}

data class ChatResponse(
    @SerializedName("chat")
    val chat: Chat? = null,
    
    @SerializedName("already_member")
    val alreadyMember: Boolean? = null,
    
    @SerializedName("error")
    val error: String? = null
)

data class ChatsResponse(
    @SerializedName("chats")
    val chats: List<Chat> = emptyList()
)

data class CreateDMRequest(
    @SerializedName("username")
    val username: String
)

data class CreateGroupRequest(
    @SerializedName("title")
    val title: String,
    
    @SerializedName("is_private")
    val isPrivate: Boolean = true
)

data class CreateChannelRequest(
    @SerializedName("title")
    val title: String,
    
    @SerializedName("is_private")
    val isPrivate: Boolean = true
)

data class InviteResponse(
    @SerializedName("invite_code")
    val inviteCode: String? = null,
    
    @SerializedName("error")
    val error: String? = null
)
