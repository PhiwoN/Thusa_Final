package com.example.thusa_final

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.annotation.RequiresApi
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

//Helper object to handle biometric authentication
object BiometricHelper {
    private const val KEY_NAME = "thusa_biometric_key_v1"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"

    //biometric prompt logic
    fun isBiometricAvailable(context: Context): Boolean {
        val bio = BiometricManager.from(context)
        return when (bio.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)) {
            BiometricManager.BIOMETRIC_SUCCESS -> true
            else -> false
        }
    }

    //Symmetric key in AndroidKeyStore that requires user authentication
    fun createBiometricKeyIfNeeded(){
        try{
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
            keyStore.load(null)
            keyStore.getKey(KEY_NAME, null)
            if (keyStore.containsAlias(KEY_NAME)) {
                return
            }
            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                KeyGenParameterSpec.Builder(
                KEY_NAME,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                //Prompt users to authenticate with their lock screen or biometrics
                .setUserAuthenticationRequired(true)
                //timeout to confirm
                .setUserAuthenticationValidityDurationSeconds(-1)
            } else {
                 null
            }
            builder?.let {
                keyGenerator.init(it.build())
                keyGenerator.generateKey()
            }

        } catch (e: Exception){
            e.printStackTrace()

        }

        //Returns cipher to encrypt data
        fun getCipherForEncryption(): Cipher? {
            try {
                val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
                keyStore.load(null)
                val secretKey = keyStore.getKey(KEY_NAME, null) as? SecretKey?: return null
                val cipher = Cipher.getInstance("${KeyProperties.KEY_ALGORITHM_AES}/${KeyProperties.BLOCK_MODE_CBC}/${KeyProperties.ENCRYPTION_PADDING_NONE}")
                cipher.init(Cipher.ENCRYPT_MODE, secretKey)
                return cipher
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            }

        }

        //helper that creates a BiometricPrompt and onComplete receives the encrypted payload

        fun showBiometricPrompt(
            activity: androidx.fragment.app.FragmentActivity,
            title: String = "Enable biometric sign-in?",
            subtitle: String = "Use your fingerprint or face to sign in",
            negativeText: String = "Not Now",
            onComplete: (encryptedPayload: ByteArray?) -> Unit,
            onFailure: (reason: String?) -> Unit
        )
        {
            createBiometricKeyIfNeeded()
            val cipher = getCipherForEncryption()
            val crypto = if (cipher != null) {
                BiometricPrompt.CryptoObject(cipher)
            } else {
                null
            }
            val executor = ContextCompat.getMainExecutor(activity)
            val prompt = BiometricPrompt(activity, executor,
                object : BiometricPrompt.AuthenticationCallback(){
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        val out = result.cryptoObject?.cipher?.doFinal("thusa_auth_payload".toByteArray())
                        onComplete(out)
                    }
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        onFailure(errString.toString())

                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        onFailure("Authentication Failed!")
                    }
                }
            )
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setNegativeButtonText(negativeText)
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                .build()

            if (crypto != null) {
                prompt.authenticate(info, crypto)
            } else {
                //returns authentication without crypto if the user declines
                prompt.authenticate(info)
            }
        }
    }
}