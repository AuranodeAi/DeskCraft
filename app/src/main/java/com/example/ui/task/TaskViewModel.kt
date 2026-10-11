package com.example.ui.task

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.TaskItem
import com.example.data.repository.BudgetWiseRepository
import com.example.receiver.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TaskViewModel(
    application: Application,
    private val repository: BudgetWiseRepository
) : AndroidViewModel(application) {

    val allTasks: StateFlow<List<TaskItem>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTask(title: String, notes: String, dueDate: String, dueTime: String, dueTimestamp: Long, reminderSet: Boolean) {
        viewModelScope.launch {
            val task = TaskItem(
                title = title,
                notes = notes,
                dueDate = dueDate,
                dueTime = dueTime,
                dueTimestamp = dueTimestamp,
                reminderSet = reminderSet,
                isCompleted = false
            )
            val newId = repository.addTask(task)
            if (reminderSet) {
                AlarmScheduler.scheduleTaskAlarm(getApplication(), task.copy(id = newId))
            }
        }
    }

    fun updateTask(task: TaskItem) {
        viewModelScope.launch {
            repository.updateTask(task)
            if (task.reminderSet && !task.isCompleted) {
                AlarmScheduler.scheduleTaskAlarm(getApplication(), task)
            } else {
                AlarmScheduler.cancelTaskAlarm(getApplication(), task.id)
            }
        }
    }

    fun toggleTaskCompleted(task: TaskItem) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted)
            repository.updateTask(updated)
            if (updated.isCompleted) {
                AlarmScheduler.cancelTaskAlarm(getApplication(), task.id)
            } else if (updated.reminderSet) {
                AlarmScheduler.scheduleTaskAlarm(getApplication(), updated)
            }
        }
    }

    fun deleteTask(task: TaskItem) {
        viewModelScope.launch {
            AlarmScheduler.cancelTaskAlarm(getApplication(), task.id)
            repository.deleteTask(task)
        }
    }

    companion object {
        fun provideFactory(application: Application, repository: BudgetWiseRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TaskViewModel(application, repository) as T
                }
            }
    }
}
