package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pnr_records")
data class PnrRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val pnrNumber: String,
    val trainNumber: String,
    val trainName: String,
    val fromStation: String,
    val toStation: String,
    val journeyDate: String, // e.g. "2026-10-25"
    val journeyTimestamp: Long, // Epoch ms for date sorting
    val travelClass: String, // e.g. "3A", "2A", "1A", "SL", "CC"
    val bookingStatus: String, // e.g. "CNF B2/34", "RAC 14", "WL 28"
    val currentStatus: String, // e.g. "CNF B2/34"
    val chartStatus: String = "Chart Prepared", // "Chart Prepared" or "Chart Not Prepared"
    val passengerCount: Int = 1,
    val fetchedAt: Long = System.currentTimeMillis()
)
