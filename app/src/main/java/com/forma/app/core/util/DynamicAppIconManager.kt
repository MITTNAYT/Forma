package com.forma.app.core.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.forma.app.domain.repository.PaletteFamily
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Switches the active launcher activity-alias so the Android home-screen app icon
 * dynamically mirrors the user's selected theme palette (Matcha Oat, Lavender, or Monochrome).
 */
@Singleton
class DynamicAppIconManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val aliasMap = mapOf(
        PaletteFamily.MATCHA_OAT to "${context.packageName}.LauncherMatcha",
        PaletteFamily.LAVENDER_MILK to "${context.packageName}.LauncherLavender",
        PaletteFamily.MONOCHROME to "${context.packageName}.LauncherMono"
    )

    @Volatile
    private var pendingFamily: PaletteFamily? = null

    /**
     * Records the user's chosen theme icon so it is applied seamlessly when the app
     * moves to the background, preventing Android from closing Settings mid-preview.
     */
    fun scheduleThemeIcon(family: PaletteFamily) {
        pendingFamily = family
    }

    /** Applies any pending icon change once the activity stops and leaves foreground. */
    fun flushPendingThemeIcon() {
        val target = pendingFamily ?: return
        pendingFamily = null
        applyThemeIcon(target)
    }

    fun applyThemeIcon(family: PaletteFamily) {
        val pm = context.packageManager
        val targetClassName = aliasMap[family] ?: return
        val targetComponent = ComponentName(context, targetClassName)

        // Avoid redundant toggles if already active
        if (pm.getComponentEnabledSetting(targetComponent) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
            return
        }

        // Enable target first so at least one LAUNCHER entry always remains valid
        pm.setComponentEnabledSetting(
            targetComponent,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )

        aliasMap.forEach { (key, className) ->
            if (key != family) {
                pm.setComponentEnabledSetting(
                    ComponentName(context, className),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    }
}
