package itsok.shitmessanger.models

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("username")
    val username: String,
    
    @SerializedName("display_name")
    val displayName: String,
    
    @SerializedName("bio")
    val bio: String? = null,
    
    @SerializedName("is_online")
    val isOnline: Boolean = false,
    
    @SerializedName("last_seen")
    val lastSeen: String? = null,
    
    @SerializedName("created_at")
    val createdAt: String? = null
) {
    fun getInitials(): String {
        return displayName.firstOrNull()?.uppercaseChar()?.toString() 
            ?: username.firstOrNull()?.uppercaseChar()?.toString() 
            ?: "?"
    }
}

data class UserResponse(
    @SerializedName("success")
    val success: Boolean? = null,
    
    @SerializedName("user")
    val user: User? = null,
    
    @SerializedName("error")
    val error: String? = null
)

data class UsersResponse(
    @SerializedName("users")
    val users: List<User> = emptyList()
)

data class UpdateProfileRequest(
    @SerializedName("display_name")
    val displayName: String? = null,
    
    @SerializedName("bio")
    val bio: String? = null
)
