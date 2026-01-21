package com.example.calendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calendar.data.Event
import com.example.calendar.util.DateUtils
import com.example.calendar.util.LunarUtils
import java.util.Calendar

@Composable
fun WeekView(
    weekStart: Calendar,
    events: List<Event>,
    selectedDate: Calendar,
    onDateClick: (Calendar) -> Unit,
    onEventClick: (Event) -> Unit,
    modifier: Modifier = Modifier
) {
    val hours = (0..23).toList()
    val days = (0..6).map { dayOffset ->
        val day = weekStart.clone() as Calendar
        day.add(Calendar.DAY_OF_MONTH, dayOffset)
        day
    }
    
    val verticalScrollState = rememberScrollState()

    Column(modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Keep header aligned with the time column (60.dp) below.
            Spacer(modifier = Modifier.width(60.dp))

            days.forEach { day ->
                val isSelected = DateUtils.isSameDay(day, selectedDate)
                val isToday = DateUtils.isToday(day)
                val dayEvents = events.filter { event ->
                    DateUtils.isSameDay(event.getStartCalendar(), day)
                }
                val lunar = LunarUtils.getLunarInfo(day)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                isToday -> MaterialTheme.colorScheme.secondaryContainer
                                else -> Color.Transparent
                            }
                        )
                        .clickable { onDateClick(day) }
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${day.get(Calendar.MONTH) + 1}/${day.get(Calendar.DAY_OF_MONTH)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                            isToday -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Text(
                        text = lunar.displayText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        text = getDayOfWeekName(day.get(Calendar.DAY_OF_WEEK)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    if (dayEvents.isNotEmpty()) {
                        Text(
                            text = "${dayEvents.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(verticalScrollState)
        ) {
            Column(modifier = Modifier.width(60.dp)) {
                hours.forEach { hour ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Text(
                            text = String.format("%02d:00", hour),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
            
            days.forEach { day ->
                Column(modifier = Modifier.weight(1f)) {
                    hours.forEach { hour ->
                        val hourEvents = events.filter { event ->
                            val eventDate = event.getStartCalendar()
                            DateUtils.isSameDay(eventDate, day) &&
                                    eventDate.get(Calendar.HOUR_OF_DAY) == hour
                        }
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .padding(1.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (hourEvents.isNotEmpty()) {
                                        Color(hourEvents.first().color).copy(alpha = 0.3f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .clickable(enabled = hourEvents.isNotEmpty()) {
                                    hourEvents.firstOrNull()?.let { onEventClick(it) }
                                }
                        ) {
                            hourEvents.firstOrNull()?.let { event ->
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(4.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getDayOfWeekName(dayOfWeek: Int): String {
    return when (dayOfWeek) {
        Calendar.MONDAY -> "周一"
        Calendar.TUESDAY -> "周二"
        Calendar.WEDNESDAY -> "周三"
        Calendar.THURSDAY -> "周四"
        Calendar.FRIDAY -> "周五"
        Calendar.SATURDAY -> "周六"
        Calendar.SUNDAY -> "周日"
        else -> ""
    }
}

