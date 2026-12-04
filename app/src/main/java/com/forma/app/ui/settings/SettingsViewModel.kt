package com.forma.app.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.forma.app.domain.model.Habit
import com.forma.app.core.backup.DataExportManager
import com.forma.app.core.notification.NotificationHelper
import com.forma.app.core.util.BackupManager
import com.forma.app.core.util.DynamicAppIconManager
import com.forma.app.domain.repository.BillingRepository
import com.forma.app.domain.repository.DailyReflectionRepository
import com.forma.app.domain.repository.DarkModeOption
import com.forma.app.domain.repository.FocusTrackerRepository
import com.forma.app.domain.repository.HabitRepository
import com.forma.app.domain.repository.PaletteFamily
import com.forma.app.domain.repository.ThemeMode
import com.forma.app.domain.repository.UserPreferencesRepository
import com.forma.app.domain.repository.LockTimeout
import com.forma.app.core.security.BiometricLockManager
import com.forma.app.core.security.BiometricAvailability
import androidx.fragment.app.FragmentActivity
import com.forma.app.domain.usecase.ExportDataUseCase
import com.forma.app.domain.usecase.ImportDataUseCase
import com.forma.app.ui.mindfulness.ZenSummaryData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val billingRepository: BillingRepository,
    private val notificationHelper: NotificationHelper,
    private val dataExportManager: DataExportManager,
    private val backupManager: BackupManager,
    private val exportDataUseCase: ExportDataUseCase,
    private val importDataUseCase: ImportDataUseCase,
    private val dailyReflectionRepository: DailyReflectionRepository,
    private val focusTrackerRepository: FocusTrackerRepository,
    private val habitRepository: HabitRepository,
    private val biometricLockManager: BiometricLockManager,
    private val dynamicAppIconManager: DynamicAppIconManager
) : ViewModel() {

    val userName: StateFlow<String> = preferencesRepository.userName
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    val userHeadline: StateFlow<String> = preferencesRepository.userHeadline
        .stateIn(viewModelScope, SharingStarted.Eagerly, "Architect of Daily Flow")

    val paletteFamily: StateFlow<PaletteFamily> = preferencesRepository.paletteFamily
        .stateIn(viewModelScope, SharingStarted.Eagerly, PaletteFamily.MATCHA_OAT)

    val darkModeOption: StateFlow<DarkModeOption> = preferencesRepository.darkModeOption
        .stateIn(viewModelScope, SharingStarted.Eagerly, DarkModeOption.LIGHT)

    val themeMode: StateFlow<ThemeMode> = preferencesRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.MATCHA_OAT)

    val notificationsEnabled: StateFlow<Boolean> = preferencesRepository.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val chronotype: StateFlow<com.forma.app.domain.model.Chronotype> = preferencesRepository.chronotype
        .stateIn(viewModelScope, SharingStarted.Eagerly, com.forma.app.domain.model.Chronotype.BEAR)

    
    val lockTimeout: StateFlow<LockTimeout> = preferencesRepository.lockTimeout
        .stateIn(viewModelScope, SharingStarted.Eagerly, LockTimeout.ONE_MINUTE)

    val isBiometricLockEnabled: StateFlow<Boolean> = preferencesRepository.isBiometricLockEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val isPrivacyMaskingEnabled: StateFlow<Boolean> = preferencesRepository.isPrivacyMaskingEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val hasConsentedToDataAndCookies: StateFlow<Boolean> = preferencesRepository.hasConsentedToDataAndCookies
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val isPro: StateFlow<Boolean> = billingRepository.isPro
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val currentTier: StateFlow<com.forma.app.domain.model.SubscriptionTier> = billingRepository.currentTier
        .stateIn(viewModelScope, SharingStarted.Eagerly, com.forma.app.domain.model.SubscriptionTier.FREE)

    fun setChronotype(chronotype: com.forma.app.domain.model.Chronotype) {
        viewModelScope.launch {
            preferencesRepository.setChronotype(chronotype)
        }
    }

    
    fun setLockTimeout(timeout: LockTimeout) {
        viewModelScope.launch {
            preferencesRepository.setLockTimeout(timeout)
        }
    }

    fun checkBiometricAvailability(): BiometricAvailability {
        return biometricLockManager.checkAvailability()
    }

    fun getBiometricEnrollmentIntent() = biometricLockManager.getEnrollmentIntent()

    fun requestToggleBiometricLock(
        activity: FragmentActivity,
        enable: Boolean,
        onComplete: (success: Boolean, message: String?) -> Unit
    ) {
        val title = if (enable) "Enable Biometric Lock" else "Disable Biometric Lock"
        val subtitle = if (enable) "Confirm identity to enable security lock" else "Confirm identity to disable security lock"
        biometricLockManager.promptAuthentication(
            activity = activity,
            title = title,
            subtitle = subtitle,
            onSuccess = {
                viewModelScope.launch {
                    preferencesRepository.setBiometricLockEnabled(enable)
                    onComplete(true, null)
                }
            },
            onError = { _, err ->
                onComplete(false, err)
            },
            onCancel = {
                onComplete(false, "Cancelled")
            }
        )
    }

    fun setBiometricLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setBiometricLockEnabled(enabled)
        }
    }

    fun setPrivacyMaskingEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setPrivacyMaskingEnabled(enabled)
        }
    }

    fun setConsentToDataAndCookies(consented: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setConsentToDataAndCookies(consented)
        }
    }

    fun sendTestNotification() {
        notificationHelper.showTestNotification()
    }

    fun getNotificationDeliveryStatus() = notificationHelper.getDeliveryStatus()

    fun openNotificationSettings(context: Context) {
        context.startActivity(notificationHelper.getAppNotificationSettingsIntent())
    }

    fun openExactAlarmSettings(context: Context) {
        context.startActivity(notificationHelper.getExactAlarmSettingIntent())
    }

    fun openBatterySettings(context: Context) {
        context.startActivity(notificationHelper.getBatteryOptimizationIntent())
    }

    fun exportJson(activityContext: Context) {
        viewModelScope.launch {
            val json = dataExportManager.generateJsonExport()
            dataExportManager.shareContent(
                activityContext = activityContext,
                title = "Forma-Backup.json",
                content = json,
                mimeType = "application/json"
            )
        }
    }

    fun exportMarkdown(activityContext: Context) {
        viewModelScope.launch {
            val md = dataExportManager.generateMarkdownJournal()
            dataExportManager.shareContent(
                activityContext = activityContext,
                title = "Forma-Journal.md",
                content = md,
                mimeType = "text/markdown"
            )
        }
    }

    fun exportFullBackup(onExportReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = exportDataUseCase()
            onExportReady(json)
        }
    }

    fun restoreFullBackup(json: String, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = importDataUseCase(json)
            result.onSuccess { count ->
                onComplete(true, "Restored $count records into Forma.")
            }.onFailure { err ->
                onComplete(false, err.message ?: "Failed to parse backup JSON.")
            }
        }
    }

    fun exportEncryptedVault(activityContext: Context, passphrase: String, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val plainJson = exportDataUseCase()
                val encrypted = com.forma.app.core.crypto.CryptoVaultManager.encrypt(plainJson, passphrase.toCharArray())
                dataExportManager.shareContent(
                    activityContext = activityContext,
                    title = "Forma-Secure-Backup.habitvault",
                    content = encrypted,
                    mimeType = "text/plain"
                )
                onDone(true, "Encrypted vault exported with AES-256-GCM.")
            } catch (e: Exception) {
                onDone(false, e.message ?: "Failed to encrypt vault.")
            }
        }
    }

    fun restoreEncryptedVault(passphrase: String, encryptedPayload: String, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val decryptedResult = com.forma.app.core.crypto.CryptoVaultManager.decrypt(encryptedPayload, passphrase.toCharArray())
            decryptedResult.onSuccess { plainJson ->
                val importResult = importDataUseCase(plainJson)
                importResult.onSuccess { count ->
                    onDone(true, "Successfully unlocked & restored $count records.")
                }.onFailure { err ->
                    onDone(false, "Decryption succeeded, but data import failed: ${err.message}")
                }
            }.onFailure {
                onDone(false, "Decryption failed. Incorrect passphrase or corrupt vault envelope.")
            }
        }
    }

    fun createHabit(habit: Habit, onResult: ((Boolean, String) -> Unit)? = null) {
        viewModelScope.launch {
            val isPro = billingRepository.isPro.first()
            val activeHabitsCount = habitRepository.getAllHabits().first().count { !it.archived }
            if (!isPro && activeHabitsCount >= 3) {
                onResult?.invoke(false, "Free Sanctuary limit: up to 3 keystone habits. Upgrade to Pro for unlimited rituals.")
                return@launch
            }
            habitRepository.insertHabit(habit)
            onResult?.invoke(true, "Added '${habit.name}' to your rituals")
        }
    }

    suspend fun getMonthlyZenSummary(): ZenSummaryData {
        val reflections = dailyReflectionRepository.getRecentReflections().first()
        val focusStats = focusTrackerRepository.getFocusTimeStats().first()
        val habits = habitRepository.getAllHabits(includeArchived = false).first()

        val avgPeace = if (reflections.isNotEmpty()) {
            reflections.map { it.mindfulnessScore.toDouble() }.average().toFloat()
        } else 5.0f

        return ZenSummaryData(
            monthName = "SEPTEMBER",
            focusHours = focusStats.thisMonthMinutes / 60f,
            ritualsCompleted = habits.size * 4,
            reflectionsLogged = reflections.size,
            averagePeaceRating = avgPeace
        )
    }

    fun setUserName(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            preferencesRepository.setUserName(name.trim())
        }
    }

    fun setUserHeadline(headline: String) {
        viewModelScope.launch {
            preferencesRepository.setUserHeadline(headline.trim())
        }
    }

    fun setPaletteFamily(family: PaletteFamily) {
        viewModelScope.launch {
            preferencesRepository.setPaletteFamily(family)
            dynamicAppIconManager.scheduleThemeIcon(family)
        }
    }

    fun setDarkModeOption(option: DarkModeOption) {
        viewModelScope.launch {
            preferencesRepository.setDarkModeOption(option)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
        }
    }

    fun scheduleDailyReminders(context: Context, enabled: Boolean) {
        if (enabled) {
            com.forma.app.core.notification.MindfulReminderScheduler.scheduleMorningReminder(context)
            com.forma.app.core.notification.MindfulReminderScheduler.scheduleEveningReminder(context)
        } else {
            com.forma.app.core.notification.MindfulReminderScheduler.cancelMorningReminder(context)
            com.forma.app.core.notification.MindfulReminderScheduler.cancelEveningReminder(context)
        }
    }

    fun scheduleMorningReminder(context: Context, enabled: Boolean) {
        if (enabled) {
            com.forma.app.core.notification.MindfulReminderScheduler.scheduleMorningReminder(context)
        } else {
            com.forma.app.core.notification.MindfulReminderScheduler.cancelMorningReminder(context)
        }
    }

    fun toggleMorningReminder(context: Context, enabled: Boolean) {
        scheduleMorningReminder(context, enabled)
    }

    fun scheduleEveningReminder(context: Context, enabled: Boolean) {
        if (enabled) {
            com.forma.app.core.notification.MindfulReminderScheduler.scheduleEveningReminder(context)
        } else {
            com.forma.app.core.notification.MindfulReminderScheduler.cancelEveningReminder(context)
        }
    }

    fun toggleEveningReminder(context: Context, enabled: Boolean) {
        scheduleEveningReminder(context, enabled)
    }


    fun purchaseMonthlyPro() {
        viewModelScope.launch {
            billingRepository.purchaseMonthlyPro()
        }
    }

    fun purchaseLifetimeFounder() {
        viewModelScope.launch {
            billingRepository.purchaseLifetimeFounder()
        }
    }

    fun purchasePro() {
        viewModelScope.launch {
            billingRepository.purchaseLifetimeFounder()
        }
    }

    fun restorePurchases() {
        viewModelScope.launch {
            billingRepository.restorePurchases()
        }
    }

    fun setSubscriptionTier(tier: com.forma.app.domain.model.SubscriptionTier) {
        viewModelScope.launch {
            billingRepository.setSubscriptionTier(tier)
        }
    }

    fun launchBillingFlow(activity: android.app.Activity, tier: com.forma.app.domain.model.SubscriptionTier): Result<Boolean> {
        return billingRepository.launchBillingFlow(activity, tier)
    }

    fun toggleProStatus(isPro: Boolean) {
        viewModelScope.launch {
            billingRepository.setProStatus(isPro)
        }
    }
}

