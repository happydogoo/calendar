package com.example.calendar.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.calendar.data.Event
import com.example.calendar.util.DateUtils
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EventEditScreen(
    event: Event?,
    initialDate: Calendar? = null,
    onSave: (Event) -> Unit,
    onDelete: (() -> Unit)? = null,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    
    val titleState = remember { mutableStateOf(event?.title ?: "") }
    val descriptionState = remember { mutableStateOf(event?.description ?: "") }
    val startTimeState = remember {
        mutableStateOf(
            event?.getStartCalendar() ?: initialDate ?: Calendar.getInstance()
        )
    }
    val endTimeState = remember {
        mutableStateOf(
            event?.getEndCalendar() ?: run {
                val cal = (initialDate ?: Calendar.getInstance()).clone() as Calendar
                cal.add(Calendar.HOUR_OF_DAY, 1)
                cal
            }
        )
    }
    val reminderMinutesState = remember { mutableStateOf(event?.reminderMinutes ?: 0) }
    val colorState = remember { mutableStateOf(event?.color ?: 0xFF6200EE.toInt()) }

    var startMenuExpanded by remember { mutableStateOf(false) }
    var endMenuExpanded by remember { mutableStateOf(false) }
    var startInputDialogOpen by remember { mutableStateOf(false) }
    var endInputDialogOpen by remember { mutableStateOf(false) }
    var startInputText by remember {
        mutableStateOf(
            "${startTimeState.value.get(Calendar.YEAR)}-" +
                String.format("%02d", startTimeState.value.get(Calendar.MONTH) + 1) + "-" +
                String.format("%02d", startTimeState.value.get(Calendar.DAY_OF_MONTH)) + " " +
                DateUtils.formatTime(startTimeState.value)
        )
    }
    var endInputText by remember {
        mutableStateOf(
            "${endTimeState.value.get(Calendar.YEAR)}-" +
                String.format("%02d", endTimeState.value.get(Calendar.MONTH) + 1) + "-" +
                String.format("%02d", endTimeState.value.get(Calendar.DAY_OF_MONTH)) + " " +
                DateUtils.formatTime(endTimeState.value)
        )
    }
    var timeError by remember { mutableStateOf<String?>(null) }
    
    val colors = listOf(
        0xFF6200EE.toInt(),
        0xFF03DAC6.toInt(),
        0xFF018786.toInt(),
        0xFFFF6D00.toInt(),
        0xFFD32F2F.toInt(),
        0xFF1976D2.toInt(),
        0xFF388E3C.toInt(),
        0xFFFBC02D.toInt()
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (event == null) "新建日程" else "编辑日程") },
                navigationIcon = {
                    TextButton(onClick = onCancel) {
                        Text("取消")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        if (titleState.value.isBlank()) return@TextButton
                        val startMillis = startTimeState.value.timeInMillis
                        val endMillis = endTimeState.value.timeInMillis
                        if (endMillis < startMillis) {
                            timeError = "结束时间不能早于开始时间"
                            return@TextButton
                        }
                        val newEvent = Event(
                            id = event?.id ?: 0,
                            title = titleState.value,
                            description = descriptionState.value,
                            startTime = startMillis,
                            endTime = endMillis,
                            reminderMinutes = reminderMinutesState.value,
                            color = colorState.value
                        )
                        onSave(newEvent)
                    }) {
                        Text("保存", fontWeight = FontWeight.Bold)
                    }
                    if (event != null && onDelete != null) {
                        TextButton(onClick = onDelete) {
                            Text("删除", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (timeError != null) {
                Text(
                    text = timeError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            OutlinedTextField(
                value = titleState.value,
                onValueChange = { titleState.value = it },
                label = { Text("标题") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            OutlinedTextField(
                value = descriptionState.value,
                onValueChange = { descriptionState.value = it },
                label = { Text("描述") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )
            
            Box {
                OutlinedTextField(
                    value = "${DateUtils.formatDate(startTimeState.value)} ${DateUtils.formatTime(startTimeState.value)}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("开始时间") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { startMenuExpanded = true },
                    trailingIcon = {
                        IconButton(onClick = { startMenuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "开始时间选项")
                        }
                    }
                )
                DropdownMenu(
                    expanded = startMenuExpanded,
                    onDismissRequest = { startMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("选择日期+时间") },
                        onClick = {
                            startMenuExpanded = false
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    TimePickerDialog(
                                        context,
                                        { _, hour, minute ->
                                            startTimeState.value = Calendar.getInstance().apply {
                                                set(year, month, day, hour, minute)
                                            }
                                            startInputText =
                                                "${year}-${String.format("%02d", month + 1)}-${String.format("%02d", day)} ${String.format("%02d:%02d", hour, minute)}"
                                            timeError = null
                                        },
                                        startTimeState.value.get(Calendar.HOUR_OF_DAY),
                                        startTimeState.value.get(Calendar.MINUTE),
                                        true
                                    ).show()
                                },
                                startTimeState.value.get(Calendar.YEAR),
                                startTimeState.value.get(Calendar.MONTH),
                                startTimeState.value.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("手动输入 (yyyy-MM-dd HH:mm)") },
                        onClick = {
                            startMenuExpanded = false
                            startInputDialogOpen = true
                        }
                    )
                }
            }
            
            Box {
                OutlinedTextField(
                    value = "${DateUtils.formatDate(endTimeState.value)} ${DateUtils.formatTime(endTimeState.value)}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("结束时间") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { endMenuExpanded = true },
                    trailingIcon = {
                        IconButton(onClick = { endMenuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "结束时间选项")
                        }
                    }
                )
                DropdownMenu(
                    expanded = endMenuExpanded,
                    onDismissRequest = { endMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("选择日期+时间") },
                        onClick = {
                            endMenuExpanded = false
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    TimePickerDialog(
                                        context,
                                        { _, hour, minute ->
                                            endTimeState.value = Calendar.getInstance().apply {
                                                set(year, month, day, hour, minute)
                                            }
                                            endInputText =
                                                "${year}-${String.format("%02d", month + 1)}-${String.format("%02d", day)} ${String.format("%02d:%02d", hour, minute)}"
                                            timeError = null
                                        },
                                        endTimeState.value.get(Calendar.HOUR_OF_DAY),
                                        endTimeState.value.get(Calendar.MINUTE),
                                        true
                                    ).show()
                                },
                                endTimeState.value.get(Calendar.YEAR),
                                endTimeState.value.get(Calendar.MONTH),
                                endTimeState.value.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("手动输入 (yyyy-MM-dd HH:mm)") },
                        onClick = {
                            endMenuExpanded = false
                            endInputDialogOpen = true
                        }
                    )
                }
            }
            
            Text(
                text = "提醒",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            val reminderOptions = listOf(0, 5, 15, 30, 60, 120)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                reminderOptions.forEach { minutes ->
                    FilterChip(
                        selected = reminderMinutesState.value == minutes,
                        onClick = { reminderMinutesState.value = minutes },
                        label = {
                            Text(
                                when (minutes) {
                                    0 -> "不提醒"
                                    5 -> "5分钟前"
                                    15 -> "15分钟前"
                                    30 -> "30分钟前"
                                    60 -> "1小时前"
                                    120 -> "2小时前"
                                    else -> "${minutes}分钟前"
                                }
                            )
                        }
                    )
                }
            }
            
            Text(
                text = "颜色",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 4,
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                colors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                Color(color),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .then(
                                if (colorState.value == color) {
                                    Modifier
                                        .padding(4.dp)
                                        .background(
                                            MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(24.dp)
                                        )
                                        .padding(4.dp)
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { colorState.value = color }
                    )
                }
            }
        }
    }

    if (startInputDialogOpen) {
        AlertDialog(
            onDismissRequest = { startInputDialogOpen = false },
            title = { Text("输入开始时间") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("格式：yyyy-MM-dd HH:mm，例如 2026-01-21 09:30")
                    OutlinedTextField(
                        value = startInputText,
                        onValueChange = { startInputText = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val cal = DateUtils.parseDateTime(startInputText)
                    if (cal == null) {
                        timeError = "开始时间格式不正确"
                        return@TextButton
                    }
                    startTimeState.value = cal
                    timeError = null
                    startInputDialogOpen = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { startInputDialogOpen = false }) { Text("取消") }
            }
        )
    }

    if (endInputDialogOpen) {
        AlertDialog(
            onDismissRequest = { endInputDialogOpen = false },
            title = { Text("输入结束时间") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("格式：yyyy-MM-dd HH:mm，例如 2026-01-21 10:30")
                    OutlinedTextField(
                        value = endInputText,
                        onValueChange = { endInputText = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val cal = DateUtils.parseDateTime(endInputText)
                    if (cal == null) {
                        timeError = "结束时间格式不正确"
                        return@TextButton
                    }
                    endTimeState.value = cal
                    timeError = null
                    endInputDialogOpen = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { endInputDialogOpen = false }) { Text("取消") }
            }
        )
    }
}

