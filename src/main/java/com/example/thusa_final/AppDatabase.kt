package com.example.thusa_final

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [User::class, LocalSOS::class, LocalReport::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun offlineDao(): OfflineDao
}