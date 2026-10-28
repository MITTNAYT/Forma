package com.forma.app.core.widget

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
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
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.forma.app.MainActivity
import com.forma.app.R
import com.forma.app.core.util.DateUtils
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class EnsoRingGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(100.dp, 100.dp),
            DpSize(150.dp, 110.dp),
            DpSize(200.dp, 150.dp)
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

        var percentage = 0
        var done = 0
        var total = 0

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
            percentage = if (total > 0) ((done.toDouble() / total.toDouble()) * 100).toInt() else 0
        } catch (_: Exception) {}

        val theme = WidgetThemeResolver.resolve(context, entryPoint.userPreferencesRepository())

        val openTodayAction = actionStartActivity<MainActivity>(
            actionParametersOf(ActionParameters.Key<String>("navigate_to") to "today")
        )

        provideContent {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(theme.surface))
                    .cornerRadius(24.dp)
                    .padding(14.dp)
                    .clickable(openTodayAction),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = GlanceModifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_stat_leaf),
                        contentDescription = "Forma",
                        modifier = GlanceModifier.size(20.dp)
                    )

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    Text(
                        text = if (total > 0) "$percentage%" else "0%",
                        style = TextStyle(
                            color = ColorProvider(theme.accent),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = GlanceModifier.height(2.dp))

                    Text(
                        text = if (total > 0) "$done of $total rituals" else "Peaceful mind",
                        style = TextStyle(
                            color = ColorProvider(theme.textSecondary),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}
