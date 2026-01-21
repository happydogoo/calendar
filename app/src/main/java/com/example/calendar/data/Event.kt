package com.example.calendar.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val startTime: Long,
    val endTime: Long,
    val reminderMinutes: Int = 0,
    val color: Int = 0xFF6200EE.toInt()
) {
    fun getStartCalendar(): Calendar {
        return Calendar.getInstance().apply {
            timeInMillis = startTime
        }
    }
    
    fun getEndCalendar(): Calendar {
        return Calendar.getInstance().apply {
            timeInMillis = endTime
        }
    }
}

