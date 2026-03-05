package itsok.shitmessanger.models

import com.google.gson.annotations.SerializedName

data class Member(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("username")
    val username: String,
    
    @SerializedName("display_name")
    val displayName: String,
    
    @SerializedName("is_online")
    val isOnline: Boolean = false,
    
    @SerializedName("is_admin")
    val isAdmin: Boolean = false,
    
    @SerializedName("joined_at")
    val joinedAt: String? = null
) {
    fun getInitials(): String {
        return displayName.firstOrNull()?.uppercaseChar()?.toString() 
            ?: username.firstOrNull()?.uppercaseChar()?.toString() 
            ?: "?"
    }
}

data class MembersResponse(
    @SerializedName("members")
    val members: List<Member> = emptyList()
)
