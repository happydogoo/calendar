package com.example.calendar.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calendar.data.Event
import com.example.calendar.ui.components.DayView
import com.example.calendar.ui.components.MonthView
import com.example.calendar.ui.components.WeekView
import com.example.calendar.util.DateUtils
import com.example.calendar.viewmodel.CalendarViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = viewModel(),
    onNavigateToEventEdit: (Event?, Calendar?) -> Unit
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val viewType by viewModel.currentViewType.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    
    val year = selectedDate.get(Calendar.YEAR)
    val month = selectedDate.get(Calendar.MONTH)
    val day = selectedDate.get(Calendar.DAY_OF_MONTH)
    
    val events = when (viewType) {
        CalendarViewModel.ViewType.MONTH -> viewModel.getEventsForMonth(year, month).collectAsState(initial = emptyList()).value
        CalendarViewModel.ViewType.WEEK -> {
            val weekStart = DateUtils.getWeekStart(selectedDate)
            viewModel.getEventsForWeek(
                weekStart.get(Calendar.YEAR),
                weekStart.get(Calendar.MONTH),
                weekStart.get(Calendar.DAY_OF_MONTH)
            ).collectAsState(initial = emptyList()).value
        }
        CalendarViewModel.ViewType.DAY -> viewModel.getEventsForDay(year, month, day).collectAsState(initial = emptyList()).value
    }
    
    var showEventDialog by remember { mutableStateOf<Event?>(null) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    
    val weekNumber = remember(selectedDate) { getWeekOfYear(selectedDate) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/calendar")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val ics = withContext(Dispatchers.IO) { viewModel.exportAllEventsAsIcs() }
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")?.use { os ->
                        os.write(ics.toByteArray(Charsets.UTF_8))
                    }
                }
                message = "导出成功"
            } catch (t: Throwable) {
                message = "导出失败：${t.message ?: "未知错误"}"
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
                }
                val count = withContext(Dispatchers.IO) { viewModel.importEventsFromIcs(text) }
                message = if (count > 0) "导入成功：$count 条" else "未识别到可导入的日程"
            } catch (t: Throwable) {
                message = "导入失败：${t.message ?: "未知错误"}"
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (viewType) {
                            CalendarViewModel.ViewType.MONTH -> "${year}年${month + 1}月"
                            CalendarViewModel.ViewType.WEEK -> "第${weekNumber}周"
                            CalendarViewModel.ViewType.DAY -> DateUtils.formatDate(selectedDate)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        val newDate = selectedDate.clone() as Calendar
                        when (viewType) {
                            CalendarViewModel.ViewType.MONTH -> newDate.add(Calendar.MONTH, -1)
                            CalendarViewModel.ViewType.WEEK -> newDate.add(Calendar.WEEK_OF_YEAR, -1)
                            CalendarViewModel.ViewType.DAY -> newDate.add(Calendar.DAY_OF_MONTH, -1)
                        }
                        viewModel.setSelectedDate(newDate)
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "上一页")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.setSelectedDate(Calendar.getInstance())
                    }) {
                        Text("今天", style = MaterialTheme.typography.bodyMedium)
                    }
                    Box {
                        IconButton(onClick = { showMoreMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "更多")
                        }
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("导出 .ics") },
                                onClick = {
                                    showMoreMenu = false
                                    exportLauncher.launch("calendar-events.ics")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("导入 .ics") },
                                onClick = {
                                    showMoreMenu = false
                                    importLauncher.launch(arrayOf("text/*", "text/calendar", "application/octet-stream"))
                                }
                            )
                        }
                    }
                    IconButton(onClick = {
                        val newDate = selectedDate.clone() as Calendar
                        when (viewType) {
                            CalendarViewModel.ViewType.MONTH -> newDate.add(Calendar.MONTH, 1)
                            CalendarViewModel.ViewType.WEEK -> newDate.add(Calendar.WEEK_OF_YEAR, 1)
                            CalendarViewModel.ViewType.DAY -> newDate.add(Calendar.DAY_OF_MONTH, 1)
                        }
                        viewModel.setSelectedDate(newDate)
                    }) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "下一页")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onNavigateToEventEdit(null, selectedDate)
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加日程")
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = viewType == CalendarViewModel.ViewType.MONTH,
                    onClick = { viewModel.setViewType(CalendarViewModel.ViewType.MONTH) },
                    icon = { },
                    label = { Text("月") }
                )
                NavigationBarItem(
                    selected = viewType == CalendarViewModel.ViewType.WEEK,
                    onClick = { viewModel.setViewType(CalendarViewModel.ViewType.WEEK) },
                    icon = { },
                    label = { Text("周") }
                )
                NavigationBarItem(
                    selected = viewType == CalendarViewModel.ViewType.DAY,
                    onClick = { viewModel.setViewType(CalendarViewModel.ViewType.DAY) },
                    icon = { },
                    label = { Text("日") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (viewType) {
                CalendarViewModel.ViewType.MONTH -> {
                    MonthView(
                        year = year,
                        month = month,
                        events = events,
                        selectedDate = selectedDate,
                        onDateClick = { date ->
                            viewModel.setSelectedDate(date)
                        },
                        onEventClick = { event ->
                            showEventDialog = event
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }
                CalendarViewModel.ViewType.WEEK -> {
                    val weekStart = DateUtils.getWeekStart(selectedDate)
                    WeekView(
                        weekStart = weekStart,
                        events = events,
                        selectedDate = selectedDate,
                        onDateClick = { date ->
                            viewModel.setSelectedDate(date)
                        },
                        onEventClick = { event ->
                            showEventDialog = event
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }
                CalendarViewModel.ViewType.DAY -> {
                    DayView(
                        date = selectedDate,
                        events = events,
                        onEventClick = { event ->
                            showEventDialog = event
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    message?.let { msg ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("提示") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { message = null }) { Text("确定") }
            }
        )
    }
    
    showEventDialog?.let { event ->
        AlertDialog(
            onDismissRequest = { showEventDialog = null },
            title = { Text(event.title) },
            text = {
                Column {
                    if (event.description.isNotEmpty()) {
                        Text(
                            text = event.description,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    Text(
                        text = "时间: ${DateUtils.formatTime(event.getStartCalendar())} - ${DateUtils.formatTime(event.getEndCalendar())}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (event.reminderMinutes > 0) {
                        Text(
                            text = "提醒: ${event.reminderMinutes}分钟前",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onNavigateToEventEdit(event, null)
                    showEventDialog = null
                }) {
                    Text("编辑")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEventDialog = null }) {
                    Text("关闭")
                }
            }
        )
    }
}

private fun getWeekOfYear(calendar: Calendar): Int {
    val cal = calendar.clone() as Calendar
    cal.firstDayOfWeek = Calendar.MONDAY
    return cal.get(Calendar.WEEK_OF_YEAR)
}

