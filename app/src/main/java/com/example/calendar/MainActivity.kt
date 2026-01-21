package com.example.calendar

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calendar.data.CalendarDatabase
import com.example.calendar.data.Event
import com.example.calendar.data.EventRepository
import com.example.calendar.service.AlarmService
import com.example.calendar.ui.screens.CalendarScreen
import com.example.calendar.ui.screens.EventEditScreen
import com.example.calendar.ui.theme.CalendarTheme
import com.example.calendar.viewmodel.CalendarViewModel
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val database = CalendarDatabase.getDatabase(applicationContext)
        val repository = EventRepository(database.eventDao())
        
        setContent {
            CalendarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalendarApp(repository = repository)
                }
            }
        }
    }
}

@Composable
fun CalendarApp(repository: EventRepository) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Calendar) }
    var editingEvent by remember { mutableStateOf<Event?>(null) }
    var initialDate by remember { mutableStateOf<Calendar?>(null) }
    
    val context = LocalContext.current
    EnsureReminderPermissions()
    
    val viewModel: CalendarViewModel = viewModel(
        factory = CalendarViewModel.provideFactory(repository)
    )
    
    when (currentScreen) {
        is Screen.Calendar -> {
            CalendarScreen(
                viewModel = viewModel,
                onNavigateToEventEdit = { event, date ->
                    editingEvent = event
                    initialDate = date
                    currentScreen = Screen.EventEdit
                }
            )
        }
        is Screen.EventEdit -> {
            EventEditScreen(
                event = editingEvent,
                initialDate = initialDate,
                onSave = { event ->
                    if (event.id == 0L) {
                        viewModel.insertEventAsync(event) { insertedId ->
                            val newEvent = event.copy(id = insertedId)
                            if (newEvent.reminderMinutes > 0) {
                                AlarmService.scheduleAlarm(context, newEvent)
                            }
                        }
                    } else {
                        viewModel.updateEvent(event)
                        AlarmService.cancelAlarm(context, event)
                        if (event.reminderMinutes > 0) {
                            AlarmService.scheduleAlarm(context, event)
                        }
                    }
                    currentScreen = Screen.Calendar
                    editingEvent = null
                    initialDate = null
                },
                onDelete = editingEvent?.let { event ->
                    {
                        viewModel.deleteEvent(event)
                        AlarmService.cancelAlarm(context, event)
                        currentScreen = Screen.Calendar
                        editingEvent = null
                        initialDate = null
                    }
                },
                onCancel = {
                    currentScreen = Screen.Calendar
                    editingEvent = null
                    initialDate = null
                }
            )
        }
    }
}

@Composable
private fun EnsureReminderPermissions() {
    val context = LocalContext.current

    // Android 13+ notifications are runtime permission.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* no-op */ }

    // Android 12+ exact alarms may require user approval.
    val exactAlarmSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { /* no-op */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                exactAlarmSettingsLauncher.launch(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                )
            }
        }
    }
}

sealed class Screen {
    object Calendar : Screen()
    object EventEdit : Screen()
}

