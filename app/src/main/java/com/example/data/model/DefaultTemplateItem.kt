package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "default_templates")
data class DefaultTemplateItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,
    val defaultAmount: Double,
    val sortOrder: Int = 0
)
