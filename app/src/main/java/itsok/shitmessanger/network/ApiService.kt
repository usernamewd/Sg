package itsok.shitmessanger.network

import itsok.shitmessanger.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    
    // ==================== AUTH ====================
    
    @POST("/api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>
    
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
    
    @POST("/api/auth/logout")
    suspend fun logout(): Response<SuccessResponse>
    
    @GET("/api/auth/me")
    suspend fun getCurrentUser(): Response<User>
    
    // ==================== USERS ====================
    
    @PUT("/api/users/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<UserResponse>
    
    @GET("/api/users/search")
    suspend fun searchUsers(@Query("q") query: String): Response<UsersResponse>
    
    @GET("/api/users/{username}")
    suspend fun getUser(@Path("username") username: String): Response<User>
    
    // ==================== CHATS ====================
    
    @GET("/api/chats")
    suspend fun getChats(): Response<ChatsResponse>
    
    @GET("/api/chats/{chatId}")
    suspend fun getChat(@Path("chatId") chatId: Int): Response<ChatResponse>
    
    @POST("/api/chats/dm")
    suspend fun createDM(@Body request: CreateDMRequest): Response<ChatResponse>
    
    @POST("/api/chats/group")
    suspend fun createGroup(@Body request: CreateGroupRequest): Response<ChatResponse>
    
    @POST("/api/chats/channel")
    suspend fun createChannel(@Body request: CreateChannelRequest): Response<ChatResponse>
    
    @POST("/api/chats/{chatId}/join")
    suspend fun joinChat(@Path("chatId") chatId: Int): Response<ChatResponse>
    
    @POST("/api/chats/join/{inviteCode}")
    suspend fun joinByInvite(@Path("inviteCode") inviteCode: String): Response<ChatResponse>
    
    @POST("/api/chats/{chatId}/leave")
    suspend fun leaveChat(@Path("chatId") chatId: Int): Response<SuccessResponse>
    
    @GET("/api/chats/{chatId}/members")
    suspend fun getChatMembers(@Path("chatId") chatId: Int): Response<MembersResponse>
    
    @POST("/api/chats/{chatId}/invite")
    suspend fun regenerateInvite(@Path("chatId") chatId: Int): Response<InviteResponse>
    
    // ==================== MESSAGES ====================
    
    @GET("/api/chats/{chatId}/messages")
    suspend fun getMessages(
        @Path("chatId") chatId: Int,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0
    ): Response<MessagesResponse>
    
    @POST("/api/chats/{chatId}/messages")
    suspend fun sendMessage(
        @Path("chatId") chatId: Int,
        @Body request: SendMessageRequest
    ): Response<MessageResponse>
    
    @DELETE("/api/messages/{messageId}")
    suspend fun deleteMessage(@Path("messageId") messageId: Int): Response<SuccessResponse>
}
