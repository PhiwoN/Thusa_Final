package com.example.thusa_final

data class Announcement(
    val id: String = "",
    val userId: String = "",
    val username: String = "",
    val message: String = "",
    val category: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
