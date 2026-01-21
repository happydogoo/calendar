package com.example.calendar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.calendar.data.Event
import com.example.calendar.data.EventRepository
import com.example.calendar.util.IcsUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.util.Calendar

class CalendarViewModel(private val repository: EventRepository) : ViewModel() {
    
    private val _selectedDate = MutableStateFlow(Calendar.getInstance())
    val selectedDate: StateFlow<Calendar> = _selectedDate.asStateFlow()
    
    private val _currentViewType = MutableStateFlow(ViewType.MONTH)
    val currentViewType: StateFlow<ViewType> = _currentViewType.asStateFlow()
    
    fun setSelectedDate(calendar: Calendar) {
        _selectedDate.value = calendar
    }
    
    fun setViewType(viewType: ViewType) {
        _currentViewType.value = viewType
    }
    
    fun getAllEvents(): Flow<List<Event>> = repository.getAllEvents()
    
    fun getEventsForMonth(year: Int, month: Int): Flow<List<Event>> =
        repository.getEventsForMonth(year, month)
    
    fun getEventsForWeek(year: Int, month: Int, day: Int): Flow<List<Event>> =
        repository.getEventsForWeek(year, month, day)
    
    fun getEventsForDay(year: Int, month: Int, day: Int): Flow<List<Event>> =
        repository.getEventsForDay(year, month, day)
    
    suspend fun getEventById(id: Long): Event? = repository.getEventById(id)
    
    suspend fun insertEvent(event: Event): Long {
        return repository.insertEvent(event)
    }

    suspend fun insertEvents(events: List<Event>): List<Long> = repository.insertEvents(events)

    suspend fun exportAllEventsAsIcs(zoneId: ZoneId = ZoneId.systemDefault()): String {
        val events = repository.getAllEventsOnce()
        return IcsUtils.exportToIcs(events, zoneId)
    }

    suspend fun importEventsFromIcs(
        icsText: String,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Int {
        val events = IcsUtils.importFromIcs(icsText, zoneId)
        if (events.isEmpty()) return 0
        repository.insertEvents(events)
        return events.size
    }
    
    fun insertEventAsync(event: Event, onInserted: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.insertEvent(event)
            onInserted(id)
        }
    }
    
    fun updateEvent(event: Event) {
        viewModelScope.launch {
            repository.updateEvent(event)
        }
    }
    
    fun deleteEvent(event: Event) {
        viewModelScope.launch {
            repository.deleteEvent(event)
        }
    }
    
    fun deleteEventById(id: Long) {
        viewModelScope.launch {
            repository.deleteEventById(id)
        }
    }
    
    enum class ViewType {
        MONTH, WEEK, DAY
    }
    
    companion object {
        fun provideFactory(repository: EventRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CalendarViewModel(repository) as T
                }
            }
        }
    }
}

