package com.example.thusa_final

data class Incident(
    val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val details: String = "",
    val category: String = "",
    val incidentLat: Double = 0.0,
    val incidentLng: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)
