package com.example.thusa_final

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_report")
data class LocalReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reportId: String,
    val reporterName: String,
    val details: String,
    val category: String,
    val incidentLat: Double,
    val incidentLong: Double,
    val synced: Boolean = false
)
