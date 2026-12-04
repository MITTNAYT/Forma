package com.forma.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.graphics.vector.ImageVector
import java.net.URLEncoder

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null
) {
    object Home : Screen("home", "Today", Icons.Rounded.GridView)
    object Routines : Screen("routines", "Habits", Icons.Rounded.TrackChanges)
    object Pomodoro : Screen("pomodoro", "Focus", Icons.Rounded.Timer)
    object AddItem : Screen("add_item", "Add", Icons.Rounded.Add)
    object Analysis : Screen("analysis", "Stats", Icons.Rounded.BarChart)
    object Settings : Screen("settings", "Settings", Icons.Rounded.Tune)

    // Sub-screens & Modals
    object AddEditTimelineItem : Screen("add_edit_timeline?itemId={itemId}&selectedDate={selectedDate}&isInbox={isInbox}", "Commitment") {
        fun createRoute(itemId: String? = null, selectedDate: String? = null, isInbox: Boolean = false): String {
            val params = mutableListOf<String>()
            itemId?.let { params.add("itemId=$it") }
            selectedDate?.let { params.add("selectedDate=$it") }
            if (isInbox) params.add("isInbox=true")
            return if (params.isNotEmpty()) "add_edit_timeline?${params.joinToString("&")}" else "add_edit_timeline"
        }
    }

    object FocusTimer : Screen("focus_timer/{itemId}?title={title}&duration={duration}&isHabit={isHabit}", "Focus Flow") {
        fun createRoute(itemId: String, title: String, durationMinutes: Int = 25, isHabit: Boolean = false): String {
            val encodedTitle = try { URLEncoder.encode(title, "UTF-8") } catch (_: Exception) { title }
            return "focus_timer/$itemId?title=$encodedTitle&duration=$durationMinutes&isHabit=$isHabit"
        }
    }

    companion object {
        // Clean 5 slots: Home -> Routines -> AddItem (+) -> Analysis -> Settings
        val bottomNavItems: List<Screen>
            get() = listOf(Home, Routines, AddItem, Analysis, Settings)

        // Backward-compatibility alias
        val Habits: Screen get() = Routines
    }
}
