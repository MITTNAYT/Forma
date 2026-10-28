package com.forma.app.core.widget

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.forma.app.MainActivity
import com.forma.app.R
import com.forma.app.core.util.DateUtils
import com.forma.app.data.local.entity.HabitEntity
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class HabitListGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(180.dp, 110.dp),
            DpSize(250.dp, 120.dp),
            DpSize(250.dp, 240.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )

        val today = DateUtils.today()
        val todayIso = DateUtils.formatDateIso(today)
        val dayOfWeek = LocalDate.now().dayOfWeek.value

        var scheduledHabits = emptyList<HabitEntity>()
        var completedIds = emptySet<String>()

        try {
            val allHabits = entryPoint.habitDao().getActiveHabits().first()
            val completions = entryPoint.habitCompletionDao().getCompletionsForDate(todayIso).first()
            completedIds = completions.map { it.habitId }.toSet()

            scheduledHabits = allHabits.filter { habit ->
                val repeatDays = if (habit.repeatDays.isBlank()) {
                    emptySet()
                } else {
                    habit.repeatDays.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
                }
                (repeatDays.isEmpty() || repeatDays.contains(dayOfWeek)) && !habit.isWintering
            }
        } catch (_: Exception) {}

        val theme = WidgetThemeResolver.resolve(context, entryPoint.userPreferencesRepository())

        val openTodayAction = actionStartActivity<MainActivity>(
            actionParametersOf(ActionParameters.Key<String>("navigate_to") to "today")
        )

        provideContent {
            val currentSize = LocalSize.current
            val isCompact = currentSize.height < 140.dp

            val total = scheduledHabits.size
            val done = scheduledHabits.count { completedIds.contains(it.id) }

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(theme.surface))
                    .cornerRadius(24.dp)
                    .padding(12.dp)
            ) {
                Column(modifier = GlanceModifier.fillMaxSize()) {
                    // Header Bar
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .clickable(openTodayAction),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_stat_leaf),
                            contentDescription = "Forma",
                            modifier = GlanceModifier.size(18.dp)
                        )
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Text(
                            text = "RITUALS",
                            style = TextStyle(
                                color = ColorProvider(theme.accent),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        Text(
                            text = if (total > 0) "$done/$total" else "Today",
                            style = TextStyle(
                                color = ColorProvider(theme.textSecondary),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    if (scheduledHabits.isEmpty()) {
                        // Empty Peaceful State
                        Box(
                            modifier = GlanceModifier
                                .fillMaxSize()
                                .clickable(openTodayAction),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "All rituals complete. Rest in peace.",
                                style = TextStyle(
                                    color = ColorProvider(theme.textSecondary),
                                    fontSize = 12.sp
                                )
                            )
                        }
                    } else if (isCompact) {
                        // Compact View: Top items
                        val displayItems = scheduledHabits.take(2)
                        Column(modifier = GlanceModifier.fillMaxWidth()) {
                            for (habit in displayItems) {
                                val isDone = completedIds.contains(habit.id)
                                HabitRowItem(
                                    habit = habit,
                                    isDone = isDone,
                                    theme = theme
                                )
                                Spacer(modifier = GlanceModifier.height(4.dp))
                            }
                            if (scheduledHabits.size > 2) {
                                Text(
                                    text = "+${scheduledHabits.size - 2} more rituals",
                                    style = TextStyle(
                                        color = ColorProvider(theme.textTertiary),
                                        fontSize = 10.sp
                                    ),
                                    modifier = GlanceModifier.clickable(openTodayAction)
                                )
                            }
                        }
                    } else {
                        // Scrollable List
                        LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                            items(scheduledHabits) { habit ->
                                val isDone = completedIds.contains(habit.id)
                                HabitRowItem(
                                    habit = habit,
                                    isDone = isDone,
                                    theme = theme
                                )
                                Spacer(modifier = GlanceModifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun HabitRowItem(
    habit: HabitEntity,
    isDone: Boolean,
    theme: com.forma.app.core.designsystem.StructuredColorScheme
) {
    val isNegative = habit.isNegative
    val cleanDays = if (habit.quitTimestamp != null) {
        ((System.currentTimeMillis() - habit.quitTimestamp) / 86_400_000L).coerceAtLeast(0)
    } else 0

    val iconRes = when {
        isNegative && isDone -> R.drawable.ic_widget_shield_checked
        isNegative && !isDone -> R.drawable.ic_widget_shield
        !isNegative && isDone -> R.drawable.ic_widget_check
        else -> R.drawable.ic_widget_circle
    }

    val subtitle = when {
        isNegative -> "${cleanDays}d clean • Daily check-in"
        else -> {
            val timing = when (habit.timeOfDay) {
                "MORNING" -> "Morning"
                "AFTERNOON" -> "Afternoon"
                "EVENING" -> "Evening"
                else -> "Anytime"
            }
            val cue = habit.stackedCueText?.let { " • $it" } ?: ""
            "$timing$cue"
        }
    }

    val toggleAction = actionRunCallback<ToggleHabitGlanceAction>(
        actionParametersOf(
            ToggleHabitGlanceAction.HabitIdKey to habit.id,
            ToggleHabitGlanceAction.IsNegativeKey to habit.isNegative
        )
    )

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(ColorProvider(theme.surfaceVariant))
            .cornerRadius(12.dp)
            .padding(8.dp)
            .clickable(toggleAction),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            provider = ImageProvider(iconRes),
            contentDescription = if (isDone) "Completed" else "Incomplete",
            modifier = GlanceModifier
                .size(22.dp)
                .clickable(toggleAction)
        )

        Spacer(modifier = GlanceModifier.width(10.dp))

        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = habit.name,
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(if (isDone) theme.textTertiary else theme.textPrimary),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            Text(
                text = subtitle,
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(if (isNegative) theme.accentMuted else theme.textSecondary),
                    fontSize = 10.sp
                )
            )
        }
    }
}
