package com.example.calendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calendar.data.Event
import com.example.calendar.util.DateUtils
import com.example.calendar.util.LunarUtils
import java.util.Calendar

@Composable
fun MonthView(
    year: Int,
    month: Int,
    events: List<Event>,
    selectedDate: Calendar,
    onDateClick: (Calendar) -> Unit,
    onEventClick: (Event) -> Unit,
    modifier: Modifier = Modifier
) {
    val daysInMonth = DateUtils.getDaysInMonth(year, month)
    val firstDayOfWeek = DateUtils.getFirstDayOfWeek(year, month)
    
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日").forEach { day ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        
        Column(modifier = Modifier.fillMaxWidth()) {
            var dayCounter = 1
            var weekCounter = 0
            
            while (dayCounter <= daysInMonth || weekCounter == 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (dayOfWeek in 1..7) {
                        if (weekCounter == 0 && dayOfWeek < firstDayOfWeek) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                            ) {}
                        } else if (dayCounter <= daysInMonth) {
                            val day = dayCounter
                            val currentDate = Calendar.getInstance().apply {
                                set(year, month, day)
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            
                            val dayEvents = events.filter { event ->
                                DateUtils.isSameDay(event.getStartCalendar(), currentDate)
                            }
                            
                            val isSelected = DateUtils.isSameDay(currentDate, selectedDate)
                            val isToday = DateUtils.isToday(currentDate)
                            val lunar = LunarUtils.getLunarInfo(currentDate)
                            
                            DayCell(
                                day = day,
                                lunarText = lunar.displayText,
                                events = dayEvents,
                                isSelected = isSelected,
                                isToday = isToday,
                                onClick = { onDateClick(currentDate) },
                                onEventClick = onEventClick,
                                modifier = Modifier.weight(1f)
                            )
                            
                            dayCounter++
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                            ) {}
                        }
                    }
                }
                weekCounter++
            }
        }
    }
}

@Composable
fun DayCell(
    day: Int,
    lunarText: String,
    events: List<Event>,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    onEventClick: (Event) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                    isToday -> MaterialTheme.colorScheme.secondaryContainer
                    else -> Color.Transparent
                }
            )
            .clickable { onClick() },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = day.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                color = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                    isToday -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = lunarText,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            if (events.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                events.take(3).forEach { event ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(event.color))
                            .clickable { onEventClick(event) },
                        contentAlignment = Alignment.Center
                    ) {}
                }
                if (events.size > 3) {
                    Text(
                        text = "+${events.size - 3}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

