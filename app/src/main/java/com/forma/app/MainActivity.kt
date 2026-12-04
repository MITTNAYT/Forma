package com.forma.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.security.BiometricLockManager
import com.forma.app.domain.repository.DarkModeOption
import com.forma.app.domain.repository.LockTimeout
import com.forma.app.domain.repository.PaletteFamily
import com.forma.app.domain.repository.UserPreferencesRepository
import com.forma.app.ui.FormaApp
import com.forma.app.ui.lock.FormaLockScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var preferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var biometricLockManager: BiometricLockManager

    @Inject
    lateinit var dynamicAppIconManager: com.forma.app.core.util.DynamicAppIconManager

    private var backgroundTimestamp: Long = 0L
    private val isAppUnlocked = mutableStateOf(false)
    private var isLockEnabledCache: Boolean = false
    private var lockTimeoutCache: LockTimeout = LockTimeout.ONE_MINUTE
    private val lockErrorMessage = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashScreenView ->
                splashScreenView.remove()
            }
        }
        enableEdgeToEdge()

        // Keep local cache up to date for lifecycle checks
        lifecycleScope.launch {
            preferencesRepository.isBiometricLockEnabled.collect { enabled ->
                isLockEnabledCache = enabled
                if (!enabled) {
                    isAppUnlocked.value = true
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
        }

        lifecycleScope.launch {
            preferencesRepository.lockTimeout.collect { timeout ->
                lockTimeoutCache = timeout
            }
        }

        setContent {
            val paletteFamily by preferencesRepository.paletteFamily.collectAsState(initial = PaletteFamily.MATCHA_OAT)
            val darkModeOption by preferencesRepository.darkModeOption.collectAsState(initial = DarkModeOption.LIGHT)
            val isBiometricLockEnabled by preferencesRepository.isBiometricLockEnabled.collectAsState(initial = false)
            val unlocked by isAppUnlocked
            val authError by lockErrorMessage

            LaunchedEffect(isBiometricLockEnabled) {
                if (isBiometricLockEnabled && !unlocked) {
                    triggerUnlock()
                }
            }

            FormaTheme(
                paletteFamily = paletteFamily,
                darkModeOption = darkModeOption
            ) {
                Crossfade(targetState = isBiometricLockEnabled && !unlocked, label = "app_lock_fade") { isLocked ->
                    if (isLocked) {
                        FormaLockScreen(
                            onUnlock = { triggerUnlock() },
                            errorMessage = authError
                        )
                    } else {
                        FormaApp(preferencesRepository = preferencesRepository)
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        com.forma.app.core.widget.WidgetActionReceiver.refreshAllWidgets(this)
        if (isLockEnabledCache) {
            if (backgroundTimestamp != 0L) {
                val elapsedMs = System.currentTimeMillis() - backgroundTimestamp
                val thresholdMs = lockTimeoutCache.seconds * 1000L
                if (elapsedMs >= thresholdMs) {
                    isAppUnlocked.value = false
                    triggerUnlock()
                }
            } else if (!isAppUnlocked.value) {
                triggerUnlock()
            }
            backgroundTimestamp = 0L
        }
    }

    override fun onStop() {
        super.onStop()
        dynamicAppIconManager.flushPendingThemeIcon()
        if (isLockEnabledCache) {
            backgroundTimestamp = System.currentTimeMillis()
        }
    }

    private fun triggerUnlock() {
        lockErrorMessage.value = null
        biometricLockManager.promptAuthentication(
            activity = this,
            title = "Unlock Forma",
            subtitle = "Confirm identity to access your rituals",
            onSuccess = {
                isAppUnlocked.value = true
                lockErrorMessage.value = null
            },
            onError = { _, err ->
                lockErrorMessage.value = err
            },
            onCancel = {
                // Keep locked with Unlock button
            }
        )
    }
}
