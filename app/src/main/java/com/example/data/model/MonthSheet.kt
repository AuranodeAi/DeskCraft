package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "month_sheets")
data class MonthSheet(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val year: Int,
    val month: Int,
    val targetBudget: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)
