package com.forma.app.domain.repository

import kotlinx.coroutines.flow.Flow

enum class PaletteFamily(val displayName: String) {
    MATCHA_OAT("Matcha & Oat"),
    COFFEE_CREAM("Coffee & Cream"),
    MONOCHROME("Black & White"),
    TERRACOTTA_SAND("Terracotta & Desert Sand"),
    LAVENDER_MILK("Lavender & Chamomile"),
    WALNUT_ESPRESSO("Coffee & Cream")
}

enum class DarkModeOption(val displayName: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

enum class ThemeMode(val displayName: String) {
    MATCHA_OAT("Matcha & Oat"),
    COFFEE_CREAM("Coffee & Cream"),
    MONOCHROME("Black & White"),
    TERRACOTTA_SAND("Terracotta & Desert Sand"),
    LAVENDER_MILK("Lavender & Chamomile"),
    DEFAULT_SAGE("Matcha & Oat"),
    SUNSET_AMBER("Matcha & Oat"),
    WALNUT_ESPRESSO("Coffee & Cream"),
    SYSTEM("System Auto"),
    LIGHT("Clean Light"),
    DARK("Warm Dark")
}

enum class LockTimeout(val seconds: Long, val displayName: String) {
    IMMEDIATELY(0L, "Immediately"),
    ONE_MINUTE(60L, "1 min"),
    FIVE_MINUTES(300L, "5 mins")
}

interface UserPreferencesRepository {
    val userName: Flow<String>
    val userHeadline: Flow<String>
    val themeMode: Flow<ThemeMode>
    val paletteFamily: Flow<PaletteFamily>
    val darkModeOption: Flow<DarkModeOption>
    val notificationsEnabled: Flow<Boolean>
    val dailySummaryTimeMinutes: Flow<Int>
    val isOnboardingCompleted: Flow<Boolean>
    val chronotype: Flow<com.forma.app.domain.model.Chronotype>
    val isBiometricLockEnabled: Flow<Boolean>
    val lockTimeout: Flow<LockTimeout>
    val isPrivacyMaskingEnabled: Flow<Boolean>
    val hasConsentedToDataAndCookies: Flow<Boolean>

    suspend fun setUserName(name: String)
    suspend fun setUserHeadline(headline: String)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setPaletteFamily(family: PaletteFamily)
    suspend fun setDarkModeOption(option: DarkModeOption)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setDailySummaryTimeMinutes(minutes: Int)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setChronotype(chronotype: com.forma.app.domain.model.Chronotype)
    suspend fun setBiometricLockEnabled(enabled: Boolean)
    suspend fun setLockTimeout(timeout: LockTimeout)
    suspend fun setPrivacyMaskingEnabled(enabled: Boolean)
    suspend fun setConsentToDataAndCookies(consented: Boolean)

    fun getSkippedHabitIds(date: String): Flow<Set<String>>
    fun getAllSkippedHabits(): Flow<Map<String, Set<String>>>
    suspend fun skipHabit(date: String, habitId: String)
    suspend fun unskipHabit(date: String, habitId: String)
}

