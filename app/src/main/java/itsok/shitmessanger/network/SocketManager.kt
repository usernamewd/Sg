package itsok.shitmessanger.network

import android.util.Log
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import itsok.shitmessanger.models.*
import org.json.JSONObject
import java.net.URISyntaxException

class SocketManager private constructor() {
    
    private var socket: Socket? = null
    private var isConnected = false
    
    // Callbacks
    var onNewMessage: ((NewMessageEvent) -> Unit)? = null
    var onMessageDeleted: ((MessageDeletedEvent) -> Unit)? = null
    var onChatUpdated: ((ChatUpdatedEvent) -> Unit)? = null
    var onUserTyping: ((TypingEvent) -> Unit)? = null
    var onUserStopTyping: ((StopTypingEvent) -> Unit)? = null
    var onConnected: (() -> Unit)? = null
    var onDisconnected: (() -> Unit)? = null
    var onError: ((String) -> Unit)? = null
    
    companion object {
        const val TAG = "SocketManager"
        const val SERVER_URL = "https://a9133-25f4.e.jrnm.app/"
        
        @Volatile
        private var instance: SocketManager? = null
        
        fun getInstance(): SocketManager {
            return instance ?: synchronized(this) {
                instance ?: SocketManager().also {
                    instance = it
                }
            }
        }
    }
    
    fun connect() {
        if (isConnected) return
        
        try {
            val options = IO.Options().apply {
                transports = arrayOf("websocket", "polling")
                reconnection = true
                reconnectionAttempts = 5
                reconnectionDelay = 1000
                reconnectionDelayMax = 5000
                timeout = 20000
            }
            
            socket = IO.socket(SERVER_URL, options)
            setupListeners()
            socket?.connect()
            
        } catch (e: URISyntaxException) {
            Log.e(TAG, "Error creating socket: ${e.message}")
            onError?.invoke("Ошибка подключения к серверу")
        }
    }
    
    private fun setupListeners() {
        socket?.apply {
            on(Socket.EVENT_CONNECT, onConnect)
            on(Socket.EVENT_DISCONNECT, onDisconnect)
            on(Socket.EVENT_CONNECT_ERROR, onConnectError)
            on("new_message", onNewMessageListener)
            on("message_deleted", onMessageDeletedListener)
            on("chat_updated", onChatUpdatedListener)
            on("user_typing", onUserTypingListener)
            on("user_stop_typing", onUserStopTypingListener)
        }
    }
    
    private val onConnect = Emitter.Listener {
        Log.d(TAG, "Socket connected")
        isConnected = true
        onConnected?.invoke()
    }
    
    private val onDisconnect = Emitter.Listener {
        Log.d(TAG, "Socket disconnected")
        isConnected = false
        onDisconnected?.invoke()
    }
    
    private val onConnectError = Emitter.Listener { args ->
        val error = args.getOrNull(0)?.toString() ?: "Unknown error"
        Log.e(TAG, "Socket connection error: $error")
        onError?.invoke("Ошибка подключения: $error")
    }
    
    private val onNewMessageListener = Emitter.Listener { args ->
        try {
            val data = args[0] as JSONObject
            val chatId = data.getInt("chat_id")
            val messageJson = data.getJSONObject("message")
            
            val message = Message(
                id = messageJson.getInt("id"),
                chatId = messageJson.getInt("chat_id"),
                senderId = messageJson.getInt("sender_id"),
                text = messageJson.getString("text"),
                isEdited = messageJson.optBoolean("is_edited", false),
                createdAt = messageJson.getString("created_at"),
                username = messageJson.optString("username", "").takeIf { it.isNotEmpty() },
                displayName = messageJson.optString("display_name", "").takeIf { it.isNotEmpty() }
            )
            
            onNewMessage?.invoke(NewMessageEvent(chatId, message))
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing new_message: ${e.message}")
        }
    }
    
    private val onMessageDeletedListener = Emitter.Listener { args ->
        try {
            val data = args[0] as JSONObject
            val event = MessageDeletedEvent(
                chatId = data.getInt("chat_id"),
                messageId = data.getInt("message_id")
            )
            onMessageDeleted?.invoke(event)
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing message_deleted: ${e.message}")
        }
    }
    
    private val onChatUpdatedListener = Emitter.Listener { args ->
        try {
            val data = args[0] as JSONObject
            val chatJson = data.getJSONObject("chat")
            
            val chat = parseChat(chatJson)
            onChatUpdated?.invoke(ChatUpdatedEvent(chat))
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing chat_updated: ${e.message}")
        }
    }
    
    private val onUserTypingListener = Emitter.Listener { args ->
        try {
            val data = args[0] as JSONObject
            val event = TypingEvent(
                chatId = data.getInt("chat_id"),
                userId = data.getInt("user_id"),
                displayName = data.getString("display_name")
            )
            onUserTyping?.invoke(event)
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing user_typing: ${e.message}")
        }
    }
    
    private val onUserStopTypingListener = Emitter.Listener { args ->
        try {
            val data = args[0] as JSONObject
            val event = StopTypingEvent(
                chatId = data.getInt("chat_id"),
                userId = data.getInt("user_id")
            )
            onUserStopTyping?.invoke(event)
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing user_stop_typing: ${e.message}")
        }
    }
    
    private fun parseChat(json: JSONObject): Chat {
        val otherUserJson = json.optJSONObject("other_user")
        val otherUser = otherUserJson?.let {
            User(
                id = it.getInt("id"),
                username = it.getString("username"),
                displayName = it.getString("display_name"),
                isOnline = it.optBoolean("is_online", false)
            )
        }
        
        return Chat(
            id = json.getInt("id"),
            type = ChatType.valueOf(json.getString("type").uppercase()),
            title = json.optString("title", "").takeIf { it.isNotEmpty() },
            createdBy = json.optInt("created_by", -1).takeIf { it != -1 },
            isPrivate = json.optBoolean("is_private", true),
            inviteCode = json.optString("invite_code", "").takeIf { it.isNotEmpty() },
            createdAt = json.optString("created_at", "").takeIf { it.isNotEmpty() },
            memberCount = json.optInt("member_count", 0),
            lastMessage = json.optString("last_message", "").takeIf { it.isNotEmpty() },
            lastMessageTime = json.optString("last_message_time", "").takeIf { it.isNotEmpty() },
            otherUser = otherUser
        )
    }
    
    fun disconnect() {
        socket?.apply {
            off(Socket.EVENT_CONNECT, onConnect)
            off(Socket.EVENT_DISCONNECT, onDisconnect)
            off(Socket.EVENT_CONNECT_ERROR, onConnectError)
            off("new_message", onNewMessageListener)
            off("message_deleted", onMessageDeletedListener)
            off("chat_updated", onChatUpdatedListener)
            off("user_typing", onUserTypingListener)
            off("user_stop_typing", onUserStopTypingListener)
            disconnect()
        }
        socket = null
        isConnected = false
    }
    
    fun joinChat(chatId: Int) {
        if (!isConnected) return
        val data = JSONObject().apply {
            put("chat_id", chatId)
        }
        socket?.emit("join_chat", data)
    }
    
    fun leaveChat(chatId: Int) {
        if (!isConnected) return
        val data = JSONObject().apply {
            put("chat_id", chatId)
        }
        socket?.emit("leave_chat", data)
    }
    
    fun emitTyping(chatId: Int) {
        if (!isConnected) return
        val data = JSONObject().apply {
            put("chat_id", chatId)
        }
        socket?.emit("typing", data)
    }
    
    fun emitStopTyping(chatId: Int) {
        if (!isConnected) return
        val data = JSONObject().apply {
            put("chat_id", chatId)
        }
        socket?.emit("stop_typing", data)
    }
    
    fun isSocketConnected(): Boolean = isConnected
}
