package com.forma.app.core.designsystem.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.DoNotDisturb
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SmokingRooms
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Curated Forma Vector Icons for mindful habits, tasks, and daily rituals.
 */
object FormaIcons {
    fun getVector(key: String): ImageVector {
        return when (key.lowercase().trim()) {
            "alarm", "clock", "⏰" -> Icons.Rounded.Alarm
            "timer", "stopwatch", "⏱️" -> Icons.Rounded.Timer
            "schedule", "time" -> Icons.Rounded.Schedule
            "workout", "fitness", "gym", "dumbell" -> Icons.Rounded.FitnessCenter
            "run", "jog", "sprint", "🏃" -> Icons.Rounded.DirectionsRun
            "walk", "step", "stroll", "🚶" -> Icons.Rounded.DirectionsWalk
            "bike", "cycling", "ride", "🚴" -> Icons.Rounded.DirectionsBike
            "meditation", "zen", "mind", "mindfulness", "🧘" -> Icons.Rounded.SelfImprovement
            "spa", "tranquil", "peace", "leaf" -> Icons.Rounded.Spa
            "voice", "mic", "speech", "talk", "podcast", "🎙️" -> Icons.Rounded.Mic
            "code", "dev", "tech", "software", "💻" -> Icons.Rounded.Code
            "work", "briefcase", "career", "office" -> Icons.Rounded.Work
            "sun", "morning", "sunlight", "☀️", "sunrise" -> Icons.Rounded.WbSunny
            "water", "hydration", "drink", "💧" -> Icons.Rounded.WaterDrop
            "book", "reading", "study", "learn", "📖" -> Icons.Rounded.MenuBook
            "school", "academy", "degree" -> Icons.Rounded.School
            "deepwork", "focus", "brain", "think", "intellect" -> Icons.Rounded.Psychology
            "lightbulb", "idea", "creativity", "insight", "💡" -> Icons.Rounded.Lightbulb
            "target", "goal", "aim", "🎯" -> Icons.Rounded.TrackChanges
            "moon", "night", "sleep", "bed", "rest", "🌙" -> Icons.Rounded.Bedtime
            "coffee", "espresso", "cafe", "☕" -> Icons.Rounded.Coffee
            "tea", "cup", "warm" -> Icons.Rounded.LocalCafe
            "food", "meal", "nutrition", "dinner", "lunch" -> Icons.Rounded.Restaurant
            "streak", "fire", "flame", "burn", "🔥" -> Icons.Rounded.LocalFireDepartment
            "sparkles", "ai", "magic", "flow", "✨" -> Icons.Rounded.AutoAwesome
            "inbox", "tray", "archive", "organize" -> Icons.Rounded.Inbox
            "star", "favorite", "priority", "⭐" -> Icons.Rounded.Star
            "heart", "love", "health", "care", "❤️" -> Icons.Rounded.Favorite
            "pin", "note", "reminder", "📌" -> Icons.Rounded.PushPin
            "event", "calendar", "date", "plan" -> Icons.Rounded.Event
            "edit", "journal", "write", "draft" -> Icons.Rounded.Edit
            "brush", "art", "design", "sketch" -> Icons.Rounded.Brush
            "palette", "color", "theme" -> Icons.Rounded.Palette
            "music", "melody", "audio", "song", "🎵" -> Icons.Rounded.MusicNote
            "home", "house", "sanctuary" -> Icons.Rounded.Home
            "flag", "milestone" -> Icons.Rounded.Flag
            "bookmark", "save" -> Icons.Rounded.Bookmark
            "shield", "defense", "protect" -> Icons.Rounded.Shield

            // Breaking Bad Habits
            "smoke", "vape", "cigarette", "tobacco", "nicotine" -> Icons.Rounded.SmokingRooms
            "alcohol", "beer", "wine", "liquor", "cocktail" -> Icons.Rounded.LocalBar
            "phone", "screen", "social", "scroll", "doomscroll", "instagram", "tiktok" -> Icons.Rounded.Smartphone
            "sugar", "snack", "sweets", "candy", "fastfood", "junk" -> Icons.Rounded.Icecream
            "spend", "shopping", "impulse", "buy", "cart", "money" -> Icons.Rounded.ShoppingCart
            "latenight", "sleepless", "insomnia", "stayup" -> Icons.Rounded.NightsStay
            "gaming", "game", "videogames", "console" -> Icons.Rounded.SportsEsports
            "nail", "nailbiting", "urge", "impulse_control", "resist" -> Icons.Rounded.PanTool
            "pause", "stop", "deflect" -> Icons.Rounded.DoNotDisturb

            else -> getVectorForTitle(key)
        }
    }

    fun getVector(key: String, title: String): ImageVector {
        val trimmed = key.trim().lowercase()
        if (trimmed.isNotBlank() && trimmed != "check" && trimmed != "default") {
            val vec = getVector(trimmed)
            if (vec != Icons.Rounded.Spa) return vec
        }
        return getVectorForTitle(title)
    }

    private fun getVectorForTitle(title: String): ImageVector {
        val t = title.lowercase()
        return when {
            // Bad habits detection in titles
            t.contains("smoke") || t.contains("vape") || t.contains("cigar") || t.contains("nicotine") -> Icons.Rounded.SmokingRooms
            t.contains("drink") || t.contains("alcohol") || t.contains("beer") || t.contains("wine") -> Icons.Rounded.LocalBar
            t.contains("phone") || t.contains("screen") || t.contains("scroll") || t.contains("social") -> Icons.Rounded.Smartphone
            t.contains("sugar") || t.contains("snack") || t.contains("junk") || t.contains("candy") -> Icons.Rounded.Icecream
            t.contains("spend") || t.contains("shop") || t.contains("buy") -> Icons.Rounded.ShoppingCart
            t.contains("game") || t.contains("gaming") -> Icons.Rounded.SportsEsports
            t.contains("late") || t.contains("night") -> Icons.Rounded.NightsStay
            t.contains("nail") || t.contains("bite") || t.contains("urge") -> Icons.Rounded.PanTool
            t.contains("quit") || t.contains("clean") || t.contains("zero") -> Icons.Rounded.Shield

            // Good habits
            t.contains("code") || t.contains("dev") || t.contains("program") -> Icons.Rounded.Code
            t.contains("focus") || t.contains("deep") || t.contains("study") -> Icons.Rounded.Psychology
            t.contains("read") || t.contains("book") -> Icons.Rounded.MenuBook
            t.contains("water") || t.contains("hydrat") -> Icons.Rounded.WaterDrop
            t.contains("walk") || t.contains("step") -> Icons.Rounded.DirectionsWalk
            t.contains("run") || t.contains("jog") -> Icons.Rounded.DirectionsRun
            t.contains("gym") || t.contains("workout") || t.contains("fit") -> Icons.Rounded.FitnessCenter
            t.contains("meditat") || t.contains("zen") || t.contains("breathe") -> Icons.Rounded.SelfImprovement
            t.contains("write") || t.contains("journal") || t.contains("note") -> Icons.Rounded.Edit
            t.contains("sleep") || t.contains("bed") -> Icons.Rounded.Bedtime
            t.contains("sun") || t.contains("morning") -> Icons.Rounded.WbSunny
            t.contains("coffee") || t.contains("tea") -> Icons.Rounded.Coffee
            else -> Icons.Rounded.Spa
        }
    }

    /**
     * Categorized icon metadata with search keywords.
     * Quadruple: (key, displayName, category, keywords)
     */
    data class IconMeta(
        val key: String,
        val label: String,
        val category: String,
        val keywords: String
    )

    val allIcons = listOf(
        // Break Habits
        IconMeta("smoke", "Smoke & Vape", "Break Habits", "smoke vape cigarette tobacco nicotine puff"),
        IconMeta("alcohol", "Alcohol & Drinking", "Break Habits", "alcohol drink beer wine liquor cocktail bar booze"),
        IconMeta("phone", "Screen & Scrolling", "Break Habits", "screen phone doomscroll social instagram tiktok reels"),
        IconMeta("sugar", "Sugar & Snacks", "Break Habits", "sugar snack junk food sweets dessert candy soda"),
        IconMeta("spend", "Impulse Spending", "Break Habits", "spend shopping money impulse purchase cart shopping"),
        IconMeta("latenight", "Late Night Sleep", "Break Habits", "late night stay up sleepless bedtime revenge bedtime"),
        IconMeta("gaming", "Excessive Gaming", "Break Habits", "gaming video games console playstation xbox steam"),
        IconMeta("nail", "Nail Biting & Ticks", "Break Habits", "nail biting fidget urge impulse nervous tick"),
        IconMeta("shield", "Clean Streak Shield", "Break Habits", "shield protect clean armor safe boundaries"),

        // Mindfulness
        IconMeta("zen", "Meditation", "Mindfulness", "meditation zen breath breathe peace calm"),
        IconMeta("spa", "Tranquil", "Mindfulness", "spa leaf tranquil relax peaceful"),
        IconMeta("sun", "Morning Sunlight", "Mindfulness", "sun sunlight morning sunrise rise day wake"),
        IconMeta("moon", "Night Rest", "Mindfulness", "moon night rest bed sleep dream evening"),
        IconMeta("water", "Hydration", "Mindfulness", "water drink hydrate bottle glass healthy"),
        IconMeta("heart", "Wellness", "Mindfulness", "heart love wellness health self care empathy"),

        // Productivity
        IconMeta("deepwork", "Deep Focus", "Productivity", "focus brain think deepwork study mental intellect"),
        IconMeta("code", "Code / Dev", "Productivity", "code dev developer programming software computer tech"),
        IconMeta("target", "Goal Focus", "Productivity", "target goal aim objective mission precision"),
        IconMeta("work", "Work Session", "Productivity", "work office career business job task"),
        IconMeta("edit", "Journal / Writing", "Productivity", "edit write note journal pen diary paper document"),
        IconMeta("lightbulb", "Idea / Creation", "Productivity", "lightbulb idea brainstorm inspire invent insight"),
        IconMeta("pin", "Quick Intention", "Productivity", "pin notice memo reminder urgent board"),
        IconMeta("event", "Event / Plan", "Productivity", "event calendar schedule appointment plan date"),
        IconMeta("flag", "Milestone", "Productivity", "flag milestone victory stage achievement marker"),
        IconMeta("sparkles", "AI Synthesis", "Productivity", "sparkles magic flow clean refine ai special"),

        // Active
        IconMeta("workout", "Strength Fitness", "Active", "workout gym weights muscle lift fitness train"),
        IconMeta("run", "Running / Cardio", "Active", "run jog sprint cardio marathon endurance"),
        IconMeta("walk", "Mindful Walk", "Active", "walk step stroll pace fresh air"),
        IconMeta("bike", "Cycling", "Active", "bike cycling ride bicycle pedal trail"),
        IconMeta("fire", "High Intensity", "Active", "fire flame burn heat high energy intensity streak"),

        // Learning
        IconMeta("book", "Reading Book", "Learning", "book read novel chapter library literature"),
        IconMeta("school", "Study / Course", "Learning", "school study academy college education course lecture"),
        IconMeta("timer", "Pomodoro Time", "Learning", "timer stopwatch interval countdown pomodoro session"),
        IconMeta("alarm", "Scheduled Alarm", "Learning", "alarm clock wake bell alert chime"),

        // Lifestyle
        IconMeta("coffee", "Coffee Break", "Lifestyle", "coffee espresso roast brew latte cup"),
        IconMeta("tea", "Tea Ritual", "Lifestyle", "tea matcha herbal cup brew green tea"),
        IconMeta("food", "Mindful Meal", "Lifestyle", "food meal eat dinner lunch cooking breakfast chef nutrition"),
        IconMeta("home", "Sanctuary / Home", "Lifestyle", "home house sanctuary living room dwell room"),
        IconMeta("music", "Music / Listening", "Lifestyle", "music audio melody song listen headphones"),
        IconMeta("brush", "Art & Design", "Lifestyle", "brush art draw paint design sketch aesthetic"),
        IconMeta("star", "Special Ritual", "Lifestyle", "star favorite highlight golden special prized")
    )
}

@Composable
fun FormaIcon(
    iconKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    Icon(
        imageVector = FormaIcons.getVector(iconKey, contentDescription ?: ""),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
    )
}
