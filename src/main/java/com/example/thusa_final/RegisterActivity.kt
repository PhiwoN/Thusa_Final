package com.example.thusa_final

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.thusa_final.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()

        // Spinner setup
        ArrayAdapter.createFromResource(
            this,
            R.array.languages,
            android.R.layout.simple_spinner_dropdown_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spLanguage.adapter = adapter
        }

        binding.btnRegister.setOnClickListener { registerUser() }
    }

    private fun registerUser() {
        val newUser = User(
            binding.etDisplayName.text.toString().trim(),
            binding.etName.text.toString().trim(),
            binding.etEmail.text.toString().trim(),
            binding.etPhone.text.toString().trim(),
            binding.etEmergency.text.toString().trim(),
            binding.spLanguage.selectedItem.toString(),
            binding.etPassword.text.toString()
        )


        binding.progressPanel.root.visibility = View.VISIBLE

        // Firebase registration
        RetrofitClient.userApi.registerUser(newUser).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    // Registration successful
                    Toast.makeText(
                        this@RegisterActivity,
                        "Registration successful",
                        Toast.LENGTH_SHORT
                    ).show()
                    promptForBiometrics() // Proceed to biometrics or finish

                } else {
                    // Registration failed
                    Toast.makeText(
                        this@RegisterActivity,
                        "Registration failed: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.progressPanel.root.visibility = View.GONE

                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Registration failed: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
                binding.progressPanel.root.visibility = View.GONE
            }
        })

    }



    private fun promptForBiometrics() {
        if (BiometricHelper.isBiometricAvailable(this)) {
            BiometricHelper.showBiometricPrompt(
                this,
                title = "Enable Biometric Sign-In",
                subtitle = "Use your fingerprint to sign in",
                negativeButtonText = "Cancel",
                onSuccess = { encryptedPayload ->
                    val uid = firebaseAuth.currentUser?.uid
                    if (uid != null) {
                        val updateData = hashMapOf<String, Any>("biometricEnabled" to true)
                        db.collection("users").document(uid).update(updateData)
                    }
                    encryptedPayload?.let {
                        val prefs = getSharedPreferences("thusa_prefs", MODE_PRIVATE)
                        prefs.edit().putString("biometric_probe",
                            android.util.Base64.encodeToString(it, android.util.Base64.DEFAULT)).apply()
                    }
                    navigateToLogin()
                },
                onFailure = {
                    Toast.makeText(this, "Biometric setup skipped.", Toast.LENGTH_LONG).show()
                    navigateToLogin()
                },
                onCancel = {
                    Toast.makeText(this, "Biometric setup cancelled.", Toast.LENGTH_LONG).show()
                    navigateToLogin()
                        }
            )
        } else {
            finish()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
