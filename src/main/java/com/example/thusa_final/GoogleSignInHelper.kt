package com.example.thusa_final

import android.app.Activity
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlin.getValue


class GoogleSignInHelper (
    private val activity: Activity,
    private val clientId: String
    ){
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val googleClient: GoogleSignInClient by lazy {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(clientId)
            .requestEmail()
            .build()
        GoogleSignIn.getClient(activity, gso)
    }

    fun getSignInIntent(): Intent {
        return googleClient.signInIntent
    }

    fun getAccountFromIntent(intent: Intent?) : Task<GoogleSignInAccount> {
        return GoogleSignIn.getSignedInAccountFromIntent(intent)
    }

    fun getCredentialFromAccount(account: GoogleSignInAccount) : AuthCredential {
        return GoogleAuthProvider.getCredential(account.idToken, null)
    }

    fun signInWithFirebase(credential: AuthCredential, callback: (Boolean, String?) -> Unit) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(activity) { callback(true, null) }
            .addOnFailureListener(activity) { callback(false, it.message) }

    }
}