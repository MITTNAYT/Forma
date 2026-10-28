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

class HabitMatrixGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(140.dp, 100.dp),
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
        val todayDate = DateUtils.formatDateIso(today)

        var streakText = "0d streak"
        var completionSummary = "Tracking your daily flow"
        var weekCompletionsCount = 0
        val dayActivityList = BooleanArray(7)

        try {
            val habitDao = entryPoint.habitDao()
            val habitCompletionDao = entryPoint.habitCompletionDao()

            val activeHabits = habitDao.getActiveHabits().first()
            val totalHabits = activeHabits.size.coerceAtLeast(1)

            for (i in 0..6) {
                val d = today.minusDays(i.toLong())
                val dStr = DateUtils.formatDateIso(d)
                val comps = habitCompletionDao.getCompletionsForDate(dStr).first()
                weekCompletionsCount += comps.size
                dayActivityList[6 - i] = comps.isNotEmpty()
            }

            val todayComps = habitCompletionDao.getCompletionsForDate(todayDate).first()
            val streakDays = if (todayComps.isNotEmpty()) {
                (weekCompletionsCount / totalHabits).coerceAtLeast(1)
            } else 0

            streakText = "${streakDays}d streak"
            completionSummary = "$weekCompletionsCount rituals in past 7 days"
        } catch (_: Exception) {}

        val theme = WidgetThemeResolver.resolve(context, entryPoint.userPreferencesRepository())

        val openStatsAction = actionStartActivity<MainActivity>(
            actionParametersOf(ActionParameters.Key<String>("navigate_to") to "stats")
        )

        provideContent {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(theme.surface))
                    .cornerRadius(24.dp)
                    .padding(14.dp)
                    .clickable(openStatsAction)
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
                            text = "MOMENTUM",
                            style = TextStyle(
                                color = ColorProvider(theme.accent),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        Text(
                            text = streakText,
                            style = TextStyle(
                                color = ColorProvider(theme.accent),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    Text(
                        text = completionSummary,
                        style = TextStyle(
                            color = ColorProvider(theme.textPrimary),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )

                    Spacer(modifier = GlanceModifier.height(10.dp))

                    // 7-day activity indicators
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (active in dayActivityList) {
                            Box(
                                modifier = GlanceModifier
                                    .size(14.dp)
                                    .background(
                                        ColorProvider(
                                            if (active) theme.accent else theme.surfaceVariant
                                        )
                                    )
                                    .cornerRadius(7.dp)
                            ) {}
                            Spacer(modifier = GlanceModifier.width(6.dp))
                        }
                    }
                }
            }
        }
    }
}
