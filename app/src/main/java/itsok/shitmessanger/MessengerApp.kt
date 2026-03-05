package itsok.shitmessanger

import android.app.Application
import com.vanniktech.emoji.EmojiManager
import com.vanniktech.emoji.google.GoogleEmojiProvider

class MessengerApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Emoji support
        EmojiManager.install(GoogleEmojiProvider())
    }
}
