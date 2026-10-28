package com.forma.app.core.widget

import android.content.Context
import android.content.res.Configuration
import com.forma.app.core.designsystem.CoffeeDarkColorScheme
import com.forma.app.core.designsystem.CoffeeLightColorScheme
import com.forma.app.core.designsystem.LavenderDarkColorScheme
import com.forma.app.core.designsystem.LavenderLightColorScheme
import com.forma.app.core.designsystem.MatchaDarkColorScheme
import com.forma.app.core.designsystem.MatchaLightColorScheme
import com.forma.app.core.designsystem.MonoDarkColorScheme
import com.forma.app.core.designsystem.MonoLightColorScheme
import com.forma.app.core.designsystem.StructuredColorScheme
import com.forma.app.core.designsystem.TerracottaDarkColorScheme
import com.forma.app.core.designsystem.TerracottaLightColorScheme
import com.forma.app.domain.repository.DarkModeOption
import com.forma.app.domain.repository.PaletteFamily
import com.forma.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.firstOrNull

object WidgetThemeResolver {
    suspend fun resolve(
        context: Context,
        userPreferencesRepository: UserPreferencesRepository
    ): StructuredColorScheme {
        val palette = userPreferencesRepository.paletteFamily.firstOrNull() ?: PaletteFamily.MATCHA_OAT
        val darkModeOption = userPreferencesRepository.darkModeOption.firstOrNull() ?: DarkModeOption.SYSTEM

        val isSystemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val isDark = when (darkModeOption) {
            DarkModeOption.DARK -> true
            DarkModeOption.LIGHT -> false
            DarkModeOption.SYSTEM -> isSystemDark
        }

        return when (palette) {
            PaletteFamily.MATCHA_OAT -> if (isDark) MatchaDarkColorScheme else MatchaLightColorScheme
            PaletteFamily.COFFEE_CREAM, PaletteFamily.WALNUT_ESPRESSO -> if (isDark) CoffeeDarkColorScheme else CoffeeLightColorScheme
            PaletteFamily.MONOCHROME -> if (isDark) MonoDarkColorScheme else MonoLightColorScheme
            PaletteFamily.TERRACOTTA_SAND -> if (isDark) TerracottaDarkColorScheme else TerracottaLightColorScheme
            PaletteFamily.LAVENDER_MILK -> if (isDark) LavenderDarkColorScheme else LavenderLightColorScheme
        }
    }
}

