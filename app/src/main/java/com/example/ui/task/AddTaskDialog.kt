package com.example.ui.task

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TaskItem
import com.example.ui.components.DatePickerField
import com.example.ui.components.VoiceInputIconButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.NavyDark
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AddTaskDialog(
    initialTask: TaskItem? = null,
    onDismiss: () -> Unit,
    onConfirm: (title: String, notes: String, dueDate: String, dueTime: String, dueTimestamp: Long, reminderSet: Boolean) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val todayCal = remember { Calendar.getInstance() }

    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var notes by remember { mutableStateOf(initialTask?.notes ?: "") }
    var dueDate by remember {
        mutableStateOf(
            initialTask?.dueDate ?: dateFormat.format(todayCal.time)
        )
    }
    var dueTime by remember {
        mutableStateOf(
            initialTask?.dueTime ?: "18:00"
        )
    }
    var reminderSet by remember { mutableStateOf(initialTask?.reminderSet ?: true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Quick Date Helpers
    val quickDates = remember {
        val cal = Calendar.getInstance()
        val d1 = dateFormat.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val d2 = dateFormat.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 6)
        val d3 = dateFormat.format(cal.time)
        listOf("Today" to d1, "Tomorrow" to d2, "In 7 Days" to d3)
    }

    val quickTimes = listOf("09:00", "12:00", "15:00", "18:00", "20:00")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialTask == null) "Schedule Task / Note" else "Edit Task",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title (e.g. Pay Electricity Bill)") },
                    singleLine = true,
                    trailingIcon = {
                        VoiceInputIconButton(
                            prompt = "Speak task title",
                            onResult = { title = it },
                            testTagName = "task_title_voice_button"
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        focusedLabelColor = ChampagneGold
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Account Details (Optional)") },
                    maxLines = 3,
                    trailingIcon = {
                        VoiceInputIconButton(
                            prompt = "Speak task notes",
                            onResult = { spoken ->
                                notes = if (notes.isBlank()) spoken else "$notes $spoken"
                            },
                            testTagName = "task_notes_voice_button"
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        focusedLabelColor = ChampagneGold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Date row with quick shortcuts + Calendar DatePickerField
                Text(
                    text = "Due Date",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickDates.forEach { (label, dateVal) ->
                        val isSelected = dueDate == dateVal
                        FilterChip(
                            selected = isSelected,
                            onClick = { dueDate = dateVal },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = NavyDark
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                DatePickerField(
                    label = "Select Due Date (YYYY-MM-DD)",
                    dateIso = dueDate,
                    onDateSelected = { dueDate = it },
                    testTagName = "task_due_date_picker"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Time row
                Text(
                    text = "Due Time (24h, HH:mm)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickTimes.forEach { t ->
                        val isSelected = dueTime == t
                        FilterChip(
                            selected = isSelected,
                            onClick = { dueTime = t },
                            label = { Text(t) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = NavyDark
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = dueTime,
                    onValueChange = { dueTime = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Reminder notification switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Alarm,
                            contentDescription = null,
                            tint = ChampagneGold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Reminder Notification",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Alarm fires even after device reboot",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Switch(
                        checked = reminderSet,
                        onCheckedChange = { reminderSet = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NavyDark,
                            checkedTrackColor = ChampagneGold
                        ),
                        modifier = Modifier.testTag("task_reminder_switch")
                    )
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    if (cleanTitle.isEmpty()) {
                        errorMessage = "Please enter a task title."
                        return@Button
                    }

                    // Parse timestamp
                    val combinedFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                    val timestamp = try {
                        val parsed = combinedFormat.parse("${dueDate.trim()} ${dueTime.trim()}")
                        parsed?.time ?: System.currentTimeMillis()
                    } catch (e: Exception) {
                        System.currentTimeMillis()
                    }

                    onConfirm(
                        cleanTitle,
                        notes.trim(),
                        dueDate.trim(),
                        dueTime.trim(),
                        timestamp,
                        reminderSet
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = NavyDark
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_task_button")
            ) {
                Text("Save Task", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onDelete != null) {
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Delete")
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}
