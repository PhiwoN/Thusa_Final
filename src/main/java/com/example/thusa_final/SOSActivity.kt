package com.example.thusa_final

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.thusa_final.R.id.btnSOS
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SOSActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var auth: FirebaseAuth


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sos)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        val sosButton = findViewById<Button>(btnSOS)

        auth = FirebaseAuth.getInstance()

        sosButton.setOnClickListener {
            sendSOS()
        }
    }

    private fun sendSOS() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1001)
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val latitude = location.latitude
                val longitude = location.longitude
                // Call your API here to send location!
                sendSOSToAPI(latitude, longitude)
            } else {
                Toast.makeText(this, "Location not available", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendSOSToAPI(lat: Double, lng: Double) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            // Optionally, redirect to login screen
            return
        }

        val userId = currentUser.uid
        val sosRequest = SOSTransmitRequest(userId, lat, lng)
        RetrofitClient.SosApi.sendSOS(sosRequest).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@SOSActivity, "Emergency services notified!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@SOSActivity, "Error sending SOS", Toast.LENGTH_LONG).show()
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@DashboardActivity, "Failed to send SOS: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }


}