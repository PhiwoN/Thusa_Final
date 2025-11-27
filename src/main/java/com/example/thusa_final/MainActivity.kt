package com.example.thusa_final

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.room.Room
import com.example.thusa_final.databinding.ActivityMainBinding


class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var db : AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Redirect to the Login screen
        binding.btnLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))

        }

        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "offlineDb"
        ).build()


    }
}