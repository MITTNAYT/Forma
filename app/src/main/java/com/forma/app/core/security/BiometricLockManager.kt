package com.forma.app.core.security

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class BiometricAvailability {
    AVAILABLE,
    NO_HARDWARE,
    NOT_ENROLLED,
    UNAVAILABLE
}

@Singleton
class BiometricLockManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val biometricManager = BiometricManager.from(context)
    private val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager

    /**
     * Determine biometric & screen lock availability according to Android API level capabilities.
     */
    fun checkAvailability(): BiometricAvailability {
        val isDeviceSecure = keyguardManager?.isDeviceSecure == true

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val authenticators = BIOMETRIC_STRONG or DEVICE_CREDENTIAL
            when (biometricManager.canAuthenticate(authenticators)) {
                BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.AVAILABLE
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                    if (isDeviceSecure) BiometricAvailability.AVAILABLE else BiometricAvailability.NOT_ENROLLED
                }
                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                    if (isDeviceSecure) BiometricAvailability.AVAILABLE else BiometricAvailability.NO_HARDWARE
                }
                BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                    if (isDeviceSecure) BiometricAvailability.AVAILABLE else BiometricAvailability.UNAVAILABLE
                }
                else -> {
                    if (isDeviceSecure) BiometricAvailability.AVAILABLE else BiometricAvailability.UNAVAILABLE
                }
            }
        } else {
            val canBio = biometricManager.canAuthenticate(BIOMETRIC_STRONG or BIOMETRIC_WEAK)
            when (canBio) {
                BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.AVAILABLE
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                    if (isDeviceSecure) BiometricAvailability.AVAILABLE else BiometricAvailability.NOT_ENROLLED
                }
                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                    if (isDeviceSecure) BiometricAvailability.AVAILABLE else BiometricAvailability.NO_HARDWARE
                }
                else -> {
                    if (isDeviceSecure) BiometricAvailability.AVAILABLE else BiometricAvailability.UNAVAILABLE
                }
            }
        }
    }

    /**
     * Intent to take user directly to enroll biometrics or screen lock in system settings.
     */
    fun getEnrollmentIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                putExtra(
                    Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                    BIOMETRIC_STRONG or DEVICE_CREDENTIAL
                )
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        }
    }

    /**
     * Direct Keyguard fallback intent for API 29 and below or when biometric fails permanently.
     */
    fun createConfirmDeviceCredentialIntent(title: String, description: String): Intent? {
        return keyguardManager?.createConfirmDeviceCredentialIntent(title, description)
    }

    /**
     * Authenticate user with biometric hardware or device credentials.
     * Complies strictly with Android API level constraints:
     * - API 30+: uses BIOMETRIC_STRONG or DEVICE_CREDENTIAL without negative button.
     * - API 29 and below: uses BIOMETRIC_STRONG with explicit negative button fallback.
     */
    fun promptAuthentication(
        activity: FragmentActivity,
        title: String = "Unlock Forma",
        subtitle: String = "Verify identity to continue",
        negativeButtonText: String = "Use passcode",
        onSuccess: () -> Unit,
        onError: (errorCode: Int, errString: String) -> Unit = { _, _ -> },
        onDeviceCredentialFallback: (() -> Unit)? = null,
        onCancel: () -> Unit = {}
    ) {
        val executor = ContextCompat.getMainExecutor(activity)

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                when (errorCode) {
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_CANCELED -> {
                        onCancel()
                    }
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON -> {
                        if (onDeviceCredentialFallback != null) {
                            onDeviceCredentialFallback()
                        } else {
                            val intent = createConfirmDeviceCredentialIntent(title, subtitle)
                            if (intent != null) {
                                activity.startActivity(intent)
                            } else {
                                onCancel()
                            }
                        }
                    }
                    BiometricPrompt.ERROR_LOCKOUT,
                    BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> {
                        if (keyguardManager?.isDeviceSecure == true && onDeviceCredentialFallback != null) {
                            onDeviceCredentialFallback()
                        } else {
                            onError(errorCode, errString.toString())
                        }
                    }
                    else -> {
                        onError(errorCode, errString.toString())
                    }
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
            }
        }

        val promptInfoBuilder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // API 30+: Supports combining BIOMETRIC_STRONG and DEVICE_CREDENTIAL
            // Rule: Never call setNegativeButtonText when DEVICE_CREDENTIAL is set
            promptInfoBuilder.setAllowedAuthenticators(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
        } else {
            // API 29 and below: Cannot combine with DEVICE_CREDENTIAL. Must set negative button.
            promptInfoBuilder.setAllowedAuthenticators(BIOMETRIC_STRONG or BIOMETRIC_WEAK)
            promptInfoBuilder.setNegativeButtonText(negativeButtonText)
        }

        try {
            val biometricPrompt = BiometricPrompt(activity, executor, callback)
            biometricPrompt.authenticate(promptInfoBuilder.build())
        } catch (e: Exception) {
            // If prompt fails to build or device has no biometrics, attempt keyguard intent
            if (keyguardManager?.isDeviceSecure == true) {
                val intent = createConfirmDeviceCredentialIntent(title, subtitle)
                if (intent != null) {
                    activity.startActivity(intent)
                    return
                }
            }
            onError(-1, e.message ?: "Authentication unavailable")
        }
    }
}
