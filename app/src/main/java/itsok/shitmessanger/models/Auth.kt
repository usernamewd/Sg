package itsok.shitmessanger.models

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("username")
    val username: String,
    
    @SerializedName("password")
    val password: String
)

data class RegisterRequest(
    @SerializedName("username")
    val username: String,
    
    @SerializedName("password")
    val password: String,
    
    @SerializedName("display_name")
    val displayName: String? = null
)

data class AuthResponse(
    @SerializedName("success")
    val success: Boolean? = null,
    
    @SerializedName("user")
    val user: User? = null,
    
    @SerializedName("error")
    val error: String? = null
)

data class SuccessResponse(
    @SerializedName("success")
    val success: Boolean = false,
    
    @SerializedName("error")
    val error: String? = null
)
