package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "investments")
data class InvestmentItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val amount: Double,
    val createdDate: String, // e.g. "2026-01-15"
    val dueDate: String, // e.g. "2027-01-15"
    val dueTimestamp: Long, // in millis
    val status: String = "Active", // "Active", "Due Soon", "Matured"
    val investmentType: String = "Mutual Fund", // e.g. "Mutual Fund", "Fixed Deposit", "Stocks", "Gold", "Bonds", "Real Estate"
    val platform: String = "", // e.g. "Zerodha", "Groww", "HDFC Bank", "SBI"
    val accountOrFolioNumber: String = "", // Account / Folio number
    val nomineeName: String = "", // Nominee name
    val notes: String = "", // Additional notes
    val createdAt: Long = System.currentTimeMillis()
)
