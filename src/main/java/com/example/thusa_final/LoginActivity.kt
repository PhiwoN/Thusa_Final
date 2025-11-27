package com.example.thusa_final

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.thusa_final.databinding.ActivityLoginBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var googleClient: GoogleSignInClient
    private lateinit var firebaseAuth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()

    private lateinit var offlineDb : AppDatabase
    private lateinit var googleHelper: GoogleSignInHelper


    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()) {
        result ->
        binding.progressPanel.root.visibility = View.VISIBLE
        val task = googleHelper.getAccountFromIntent(result.data)
        try {
            val account = task.getResult(Exception::class.java)
            val credential = googleHelper.getCredentialFromAccount(account)
            if (account != null && account.idToken != null) {
                firebaseAuthWithGoogle(account.idToken!!)
            } else {
                showToast("Google sign-in failed!")
            }
        } catch (e: ApiException) {
            showToast("Google sign-in failed! error: ${e.localizedMessage}")
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()

        //Sign in configuration
        googleHelper = GoogleSignInHelper(this, getString(R.string.default_web_client_id))



       findViewById<Button>(R.id.btnGoogleSign).setOnClickListener{
           googleSignInLauncher.launch(googleHelper.getSignInIntent())
       }

        //skipping this step if the user, skip this step
        if (firebaseAuth.currentUser != null) {
            navigateToDashboard()
            return
        }

        binding.btnGoogleSign.setOnClickListener {
            startGoogleSignIn()
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            if (!isValidEmail(email)){
                binding.etEmail.error = "Please enter a valid email address."
                return@setOnClickListener
            }
            if (password.length < 6){
                binding.etPassword.error = "Password must be at least 6 characters long."
                return@setOnClickListener
            }
            binding.progressPanel.root.visibility = View.VISIBLE
            firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    binding.progressPanel.root.visibility = View.GONE
                    if (task.isSuccessful) {
                        firebaseAuth.currentUser?.let { user ->
                            insertUserInFirestore(user.uid, user.displayName ?: "",user.email ?: "")
                        }
                        MessagingService.getInstance().token.addOnCompleteListerner { task ->
                            if (task.isSuccessful) {
                                val token = task.result
                            }

                        }
                    } else {
                        showToast("Login failed: ${task.exception?.localizedMessage}")
                    }

                }

        }

       binding.tvLinkRegister.setOnClickListener {
           startActivity(Intent(this, RegisterActivity::class.java))
       }

        val loginRequest = LoginRequest (
            username = binding.etUsername.text.toString(),
            email = binding.etEmail.text.toString(),
            password = binding.etPassword.text.toString()
        )

        RetrofitClient.userApi.loginUser(loginRequest).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    val user = response.body()?.user
                    navigateToDashboard()
                } else {
                    Toast.makeText(this@LoginActivity, "Login Failed", Toast.LENGTH_LONG).show()
                }
            }

        }
    }

    private fun startGoogleSignIn() {
        binding.progressPanel.root.visibility = View.VISIBLE
        val signInIntent = googleClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credentials = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credentials)
            .addOnCompleteListener(this) { task ->
                binding.progressPanel.root.visibility = View.GONE
                if (task.isSuccessful) {
                    firebaseAuth.currentUser?.let { user ->
                        insertUserInFirestore(user.uid, user.displayName ?: "",user.email ?: "")
                    }
                } else {
                    showToast("Firebase Authentication filed: ${task.exception?.localizedMessage}")
                }

            }

    }

    private fun insertUserInFirestore(uid: String, displayName: String, email: String) {
        val map = hashMapOf(
            "uid" to uid,
            "name" to displayName,
            "email" to email,
            "createdAt" to com.google.firebase.Timestamp.now(),
            "lastOnline" to com.google.firebase.Timestamp.now()
        )
        db.collection("users").document(uid).set(map)
            .addOnCompleteListener {
                navigateToDashboard()
            }
            .addOnFailureListener {
                showToast("User insertion failed: ${it.localizedMessage}")
            }
    }

    private fun navigateToDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    private fun isValidEmail(email:String) : Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}


