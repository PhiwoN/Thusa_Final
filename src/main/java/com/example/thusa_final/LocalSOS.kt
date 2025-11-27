package com.example.thusa_final

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_sos")
data class LocalSOS(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val synced: Boolean = false
)
