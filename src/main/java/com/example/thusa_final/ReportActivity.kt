package com.example.thusa_final

import android.Manifest
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.thusa_final.databinding.ActivityReportBinding
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.FirebaseFirestore

class ReportActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReportBinding
    private lateinit val db = FirebaseFirestore.getInstance()
    private var incidentLat: Double? = null
    private var incidentLng: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val incidentType = resources.getStringArray(R.array.incident_type)
        val incidentAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item, incidentType
        )
        incidentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spCategory.adapter = incidentAdapter
        binding.btnFetchLocation.setOnClickListener {
            fetchLocation()
        }
        binding.btnSubmit.setOnClickListener {
            submitReport()
        }
    }

    private fun fetchLocation() {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 2002)
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                incidentLat = location.latitude
                incidentLng = location.longitude
                binding.tvLocation.text = "Location: $incidentLat, $incidentLng"
            } else {
                binding.tvLocation.text = "Location: Not available"
            }
        }
    }

    private fun submitReport() {
        val details = binding.etDetails.text.toString().trim()
        val category = binding.spCategory.selectedItem.toString()
        val lat = incidentLat ?: 0.0
        val lng = incidentLng ?: 0.0

        if (details.isEmpty()) {
            binding.etDetails.error = "Details required"
            return
        }

        // current user info
        val currUser = FirebaseAuth.getInstance().currentUser
        val reporterId = currUser?.uid ?: "Anonymous"
        val reporterName = currUser?.displayName ?: "Anonymous"

        val report = Incident(
            reporterId = reporterId,
            reporterName = reporterName,
            details = details,
            category = category,
            incidentLat = lat,
            incidentLng = lng
        )

        db.collection("reports").add(report)
            .addOnSuccessListener {
                Toast.makeText(this, "Report submitted!", Toast.LENGTH_LONG).show()
                finish() // or clear fields
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to submit report, try again!", Toast.LENGTH_LONG).show()
            }
    }

}