package itsok.shitmessanger.utils

import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object DateUtils {
    
    private val serverDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("d MMM", Locale.getDefault())
    private val fullDateFormat = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    
    init {
        serverDateFormat.timeZone = TimeZone.getTimeZone("UTC")
    }
    
    fun formatMessageTime(dateString: String?): String {
        if (dateString == null) return ""
        
        return try {
            val date = serverDateFormat.parse(dateString) ?: return ""
            val now = Date()
            
            val diffMillis = now.time - date.time
            val diffDays = TimeUnit.MILLISECONDS.toDays(diffMillis)
            
            when {
                diffDays == 0L -> timeFormat.format(date)
                diffDays == 1L -> "Вчера"
                diffDays < 7 -> {
                    val dayFormat = SimpleDateFormat("EEE", Locale("ru"))
                    dayFormat.format(date)
                }
                else -> dateFormat.format(date)
            }
        } catch (e: Exception) {
            ""
        }
    }
    
    fun formatFullDate(dateString: String?): String {
        if (dateString == null) return ""
        
        return try {
            val date = serverDateFormat.parse(dateString) ?: return ""
            fullDateFormat.format(date)
        } catch (e: Exception) {
            ""
        }
    }
    
    fun formatTime(dateString: String?): String {
        if (dateString == null) return ""
        
        return try {
            val date = serverDateFormat.parse(dateString) ?: return ""
            timeFormat.format(date)
        } catch (e: Exception) {
            ""
        }
    }
    
    fun isToday(dateString: String?): Boolean {
        if (dateString == null) return false
        
        return try {
            val date = serverDateFormat.parse(dateString) ?: return false
            val now = Calendar.getInstance()
            val messageDate = Calendar.getInstance().apply { time = date }
            
            now.get(Calendar.YEAR) == messageDate.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == messageDate.get(Calendar.DAY_OF_YEAR)
        } catch (e: Exception) {
            false
        }
    }
}
