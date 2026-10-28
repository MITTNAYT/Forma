package com.forma.app.core.widget

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.ButtonDefaults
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
import androidx.glance.appwidget.cornerRadius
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
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

class FormaGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(180.dp, 100.dp),
            DpSize(250.dp, 110.dp),
            DpSize(250.dp, 180.dp)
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

        var total = 0
        var done = 0

        try {
            val allHabits = entryPoint.habitDao().getActiveHabits().first()
            val completions = entryPoint.habitCompletionDao().getCompletionsForDate(todayIso).first()
            val completedIds = completions.map { it.habitId }.toSet()

            val scheduledHabits = allHabits.filter { habit ->
                val repeatDays = if (habit.repeatDays.isBlank()) {
                    emptySet()
                } else {
                    habit.repeatDays.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
                }
                (repeatDays.isEmpty() || repeatDays.contains(dayOfWeek)) && !habit.isWintering
            }

            total = scheduledHabits.size
            done = scheduledHabits.count { completedIds.contains(it.id) }
        } catch (_: Exception) {}

        val theme = WidgetThemeResolver.resolve(context, entryPoint.userPreferencesRepository())

        val openTodayAction = actionStartActivity<MainActivity>(
            actionParametersOf(ActionParameters.Key<String>("navigate_to") to "today")
        )

        val openFocusAction = actionStartActivity<MainActivity>(
            actionParametersOf(ActionParameters.Key<String>("navigate_to") to "pomodoro")
        )

        val dateFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        val dateStr = dateFormat.format(Date())

        val statusTitle = if (total > 0) "Daily Flow ($done/$total)" else "Daily Flow Architecture"
        val statusSubtitle = when {
            total == 0 -> "Focus on your highest-leverage ritual today."
            done == total -> "All rituals completed today. Enjoy your peace."
            else -> "$done of $total rituals completed."
        }

        provideContent {
            val currentSize = LocalSize.current
            val isCompact = currentSize.height < 120.dp

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(theme.surface))
                    .cornerRadius(24.dp)
                    .padding(14.dp)
                    .clickable(openTodayAction)
            ) {
                Column(modifier = GlanceModifier.fillMaxSize()) {
                    // Header Row
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_stat_leaf),
                            contentDescription = "Forma",
                            modifier = GlanceModifier.size(18.dp)
                        )
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Text(
                            text = "FORMA",
                            style = TextStyle(
                                color = ColorProvider(theme.accent),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        Text(
                            text = dateStr,
                            style = TextStyle(
                                color = ColorProvider(theme.textSecondary),
                                fontSize = 11.sp
                            )
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    // Middle status
                    Text(
                        text = statusTitle,
                        style = TextStyle(
                            color = ColorProvider(theme.textPrimary),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = statusSubtitle,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(theme.textSecondary),
                            fontSize = 11.sp
                        )
                    )

                    if (!isCompact) {
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        // Quick Action Buttons
                        Row(modifier = GlanceModifier.fillMaxWidth()) {
                            Button(
                                text = "View Rituals",
                                onClick = openTodayAction,
                                colors = ButtonDefaults.buttonColors(
                                    backgroundColor = ColorProvider(theme.surfaceVariant),
                                    contentColor = ColorProvider(theme.accent)
                                ),
                                modifier = GlanceModifier.defaultWeight().height(36.dp)
                            )
                            Spacer(modifier = GlanceModifier.width(8.dp))
                            Button(
                                text = "Focus Timer",
                                onClick = openFocusAction,
                                colors = ButtonDefaults.buttonColors(
                                    backgroundColor = ColorProvider(theme.surfaceVariant),
                                    contentColor = ColorProvider(theme.textSecondary)
                                ),
                                modifier = GlanceModifier.defaultWeight().height(36.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
