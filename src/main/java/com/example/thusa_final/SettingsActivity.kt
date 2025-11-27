package com.example.thusa_final

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.thusa_final.databinding.ActivitySettingsBinding
import com.google.firebase.auth.FirebaseAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import org.chromium.base.PathService.override

class SettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private lateinit var firebaseAuth: FirebaseAuthProvider
    private val db = FirebaseFirestore.getInstance()
    private var currentUser: User? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        val uid = firebaseAuth.currentUser?.uid ?: return

        // Fetch current user data
        db.collection("users").document(uid).get().addOnSuccessListener { document ->
            if (document.exists()) {
                currentUser = document.toObject(User::class.java)
                currentUser?.let { user ->
                    binding.etDisplayName.setText(user.displayName)
                    binding.etName.setText(user.name)
                    binding.etEmail.setText(user.email)
                    binding.etPhone.setText(user.phone)
                    binding.etEmergency.setText(user.emergencyContact)
                    binding.spLanguage.setText(user.language)
                }
            }
           val prefs = context.getSharedPreferences("langPrefs", Context.MODE_PRIVATE)
            prefs.edit().putString("app_lang",languageCode).apply()
        }

        // Save Button Logic
        binding.btnSave.setOnClickListener {
            val updatedUser = User(
                uid = uid,
                displayName = binding.etDisplayName.text.toString().trim(),
                name = binding.etName.text.toString().trim(),
                email = binding.etEmail.text.toString().trim(),
                phone = binding.etPhone.text.toString().trim(),
                emergencyContact = binding.etEmergencyContact.text.toString().trim(),
                language = binding.etLanguage.text.toString().trim()
            )
            db.collection("users").document(uid).set(updatedUser)
                .addOnSuccessListener {
                    Toast.makeText(this, "Settings updated!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error updating settings", Toast.LENGTH_SHORT).show()
                }
        }
    }
}


}