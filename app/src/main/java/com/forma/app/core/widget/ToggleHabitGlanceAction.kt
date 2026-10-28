package com.forma.app.core.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.forma.app.core.audio.ZenFeedbackManager
import com.forma.app.core.util.DateUtils
import dagger.hilt.android.EntryPointAccessors

class ToggleHabitGlanceAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val habitId = parameters[HabitIdKey] ?: return
        val todayIso = DateUtils.formatDateIso(DateUtils.today())

        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val toggleUseCase = entryPoint.toggleHabitCompletionUseCase()

        // Immediate tactile response
        ZenFeedbackManager.triggerTactileTick(context)

        // Update database
        toggleUseCase(habitId, todayIso)

        // Resonant bowl tone on completion
        ZenFeedbackManager.playTibetanBowl(context)

        // Refresh all widgets immediately
        refreshAllGlanceWidgets(context)
    }

    companion object {
        val HabitIdKey = ActionParameters.Key<String>("habit_id")
        val IsNegativeKey = ActionParameters.Key<Boolean>("is_negative")
    }
}

suspend fun refreshAllGlanceWidgets(context: Context) {
    try {
        FormaGlanceWidget().updateAll(context)
        HabitListGlanceWidget().updateAll(context)
        EnsoRingGlanceWidget().updateAll(context)
        HabitMatrixGlanceWidget().updateAll(context)
    } catch (_: Exception) {
        // Fallback or ignore if widgets not placed
    }
}
