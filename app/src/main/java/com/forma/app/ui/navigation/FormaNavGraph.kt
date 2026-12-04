package com.forma.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.forma.app.ui.focus.FocusTimerScreen
import com.forma.app.ui.habits.HabitsScreen
import com.forma.app.ui.pomodoro.PomodoroScreen
import com.forma.app.ui.settings.SettingsScreen
import com.forma.app.ui.stats.StatsScreen
import com.forma.app.ui.timeline.AddEditTimelineItemScreen
import com.forma.app.ui.today.TodayScreen

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FormaNavGraph(
    navController: NavHostController,
    onOpenAddSheet: ((selectedDate: String) -> Unit)? = null,
    onOpenEditSheet: ((itemId: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Tab order for directional slide calculation
    val tabRoutes = listOf(
        Screen.Home.route,
        Screen.Routines.route,
        Screen.AddItem.route,
        Screen.Analysis.route,
        Screen.Settings.route
    )

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth },
                animationSpec = spring(
                    dampingRatio = 0.88f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(animationSpec = tween(durationMillis = 220, easing = LinearOutSlowInEasing))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -(fullWidth * 0.25f).toInt() },
                animationSpec = spring(
                    dampingRatio = 0.88f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -(fullWidth * 0.25f).toInt() },
                animationSpec = spring(
                    dampingRatio = 0.88f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(animationSpec = tween(durationMillis = 220, easing = LinearOutSlowInEasing))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth },
                animationSpec = spring(
                    dampingRatio = 0.88f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing))
        }
    ) {
        // Tab 1: Home (Forma Minimal Dashboard)
        composable(
            route = Screen.Home.route,
            enterTransition = {
                fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.985f, animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.985f, animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
            }
        ) {
            TodayScreen(
                onNavigateToAddTask = { dateStr ->
                    if (onOpenAddSheet != null) {
                        onOpenAddSheet(dateStr)
                    } else {
                        navController.navigate(Screen.AddEditTimelineItem.createRoute(selectedDate = dateStr))
                    }
                },
                onNavigateToEditTask = { itemId ->
                    if (onOpenEditSheet != null) {
                        onOpenEditSheet(itemId)
                    } else {
                        navController.navigate(Screen.AddEditTimelineItem.createRoute(itemId = itemId))
                    }
                },
                onNavigateToHabits = {
                    navController.navigate(Screen.Routines.route)
                },
                onNavigateToFocusTimer = { itemId, title, durationMinutes, isHabit ->
                    navController.navigate(Screen.FocusTimer.createRoute(itemId, title, durationMinutes, isHabit))
                },
                onNavigateToSettings = null,
                onNavigateToAnalysis = {
                    navController.navigate(Screen.Analysis.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        // Tab 2: Habits Library & Weekly Cadence
        composable(
            route = Screen.Routines.route,
            enterTransition = {
                fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.985f, animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.985f, animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
            }
        ) {
            HabitsScreen(
                onNavigateBack = null,
                onNavigateToFocusTimer = { itemId, title, durationMinutes, isHabit ->
                    navController.navigate(Screen.FocusTimer.createRoute(itemId, title, durationMinutes, isHabit))
                }
            )
        }

        // Pomodoro (Dedicated Mindful Focus & Flow Clock Section)
        composable(Screen.Pomodoro.route) {
            PomodoroScreen()
        }

        // Tab 4: Analysis / Stats (Streaks & Monthly Consistency Grid)
        composable(
            route = Screen.Analysis.route,
            enterTransition = {
                fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.985f, animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.985f, animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
            }
        ) {
            StatsScreen(
                onNavigateBack = null
            )
        }

        // Tab 3: Add Item (Creation Modal)
        composable(
            route = Screen.AddItem.route,
            enterTransition = {
                slideInVertically(
                    initialOffsetY = { (it * 0.14f).toInt() },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + scaleIn(
                    initialScale = 0.95f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing))
            },
            exitTransition = {
                slideOutVertically(
                    targetOffsetY = { (it * 0.14f).toInt() },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + scaleOut(
                    targetScale = 0.95f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.95f, animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow))
            },
            popExitTransition = {
                slideOutVertically(
                    targetOffsetY = { (it * 0.14f).toInt() },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + scaleOut(
                    targetScale = 0.95f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing))
            }
        ) {
            AddEditTimelineItemScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Tab 5: Settings (Account, Preferences & Palettes)
        composable(
            route = Screen.Settings.route,
            enterTransition = {
                fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.985f, animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.985f, animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
            }
        ) {
            SettingsScreen(
                onNavigateToHabits = {
                    navController.navigate(Screen.Habits.route)
                },
                onNavigateToStats = {
                    navController.navigate(Screen.Analysis.route)
                },
                onNavigateBack = null
            )
        }

        // Modal / Sub-screen: Add / Edit Task or Habit
        composable(
            route = Screen.AddEditTimelineItem.route,
            arguments = listOf(
                navArgument("itemId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("selectedDate") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("isInbox") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            ),
            enterTransition = {
                slideInVertically(
                    initialOffsetY = { (it * 0.14f).toInt() },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + scaleIn(
                    initialScale = 0.95f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing))
            },
            exitTransition = {
                slideOutVertically(
                    targetOffsetY = { (it * 0.14f).toInt() },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + scaleOut(
                    targetScale = 0.95f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.95f, animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow))
            },
            popExitTransition = {
                slideOutVertically(
                    targetOffsetY = { (it * 0.14f).toInt() },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + scaleOut(
                    targetScale = 0.95f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing))
            }
        ) {
            AddEditTimelineItemScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Modal / Sub-screen: Pomodoro Focus Clock Screen for a specific task
        composable(
            route = Screen.FocusTimer.route,
            arguments = listOf(
                navArgument("itemId") { type = NavType.StringType },
                navArgument("title") {
                    type = NavType.StringType
                    defaultValue = "Mindful Focus"
                },
                navArgument("duration") {
                    type = NavType.StringType
                    defaultValue = "25"
                },
                navArgument("isHabit") {
                    type = NavType.StringType
                    defaultValue = "false"
                }
            ),
            enterTransition = {
                slideInVertically(
                    initialOffsetY = { (it * 0.12f).toInt() },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeIn(animationSpec = tween(240, easing = LinearOutSlowInEasing))
            },
            exitTransition = {
                slideOutVertically(
                    targetOffsetY = { (it * 0.12f).toInt() },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + scaleOut(
                    targetScale = 0.94f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(240, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow))
            },
            popExitTransition = {
                slideOutVertically(
                    targetOffsetY = { (it * 0.12f).toInt() },
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + scaleOut(
                    targetScale = 0.94f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing))
            }
        ) {
            FocusTimerScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
