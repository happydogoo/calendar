package com.example.calendar.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class EventRepository(private val eventDao: EventDao) {
    fun getAllEvents(): Flow<List<Event>> = eventDao.getAllEvents()

    suspend fun getAllEventsOnce(): List<Event> = eventDao.getAllEventsOnce()
    
    fun getEventsInRange(startTime: Long, endTime: Long): Flow<List<Event>> =
        eventDao.getEventsInRange(startTime, endTime)
    
    suspend fun getEventById(id: Long): Event? = eventDao.getEventById(id)
    
    suspend fun insertEvent(event: Event): Long = eventDao.insertEvent(event)

    suspend fun insertEvents(events: List<Event>): List<Long> = eventDao.insertEvents(events)
    
    suspend fun updateEvent(event: Event) = eventDao.updateEvent(event)
    
    suspend fun deleteEvent(event: Event) = eventDao.deleteEvent(event)
    
    suspend fun deleteEventById(id: Long) = eventDao.deleteEventById(id)
    
    fun getEventsForMonth(year: Int, month: Int): Flow<List<Event>> {
        val calendar = Calendar.getInstance().apply {
            set(year, month, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startTime = calendar.timeInMillis
        calendar.add(Calendar.MONTH, 1)
        val endTime = calendar.timeInMillis
        return getEventsInRange(startTime, endTime)
    }
    
    fun getEventsForWeek(year: Int, month: Int, day: Int): Flow<List<Event>> {
        val calendar = Calendar.getInstance().apply {
            set(year, month, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }
        val startTime = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_MONTH, 7)
        val endTime = calendar.timeInMillis
        return getEventsInRange(startTime, endTime)
    }
    
    fun getEventsForDay(year: Int, month: Int, day: Int): Flow<List<Event>> {
        val calendar = Calendar.getInstance().apply {
            set(year, month, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startTime = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endTime = calendar.timeInMillis
        return getEventsInRange(startTime, endTime)
    }
}

