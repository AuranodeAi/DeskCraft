package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val notes: String = "",
    val dueDate: String, // e.g. "2026-10-15"
    val dueTime: String, // e.g. "14:30"
    val dueTimestamp: Long, // in millis
    val isCompleted: Boolean = false,
    val reminderSet: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
