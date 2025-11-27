package com.example.thusa_final

import android.app.Application
import androidx.room.Room

class App : Application() {
    lateinit var db: AppDatabase
    override fun onCreate() {
        super.onCreate()
        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "offlineDb"
        ).build()

    }

}