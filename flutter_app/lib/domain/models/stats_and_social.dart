import 'package:flutter/foundation.dart';
import 'habit.dart';
import 'enums.dart';

@immutable
class HabitStreakInfo {
  const HabitStreakInfo({
    required this.habitId,
    required this.habitName,
    required this.habitIcon,
    required this.habitColor,
    required this.currentStreak,
    required this.longestStreak,
    required this.totalCompletions,
    required this.completionRatePercentage,
    this.skippedCount = 0,
    this.missedCount = 0,
  });

  final String habitId;
  final String habitName;
  final String habitIcon;
  final String habitColor;
  final int currentStreak;
  final int longestStreak;
  final int totalCompletions;
  final int completionRatePercentage;
  final int skippedCount;
  final int missedCount;
}

@immutable
class DayCompletionRate {
  const DayCompletionRate({
    required this.date,
    required this.totalScheduled,
    required this.completedCount,
    this.skippedCount = 0,
    this.missedCount = 0,
    required this.intensity,
    this.dayOfMonth = 1,
  });

  final String date;
  final int totalScheduled;
  final int completedCount;
  final int skippedCount;
  final int missedCount;
  final double intensity;
  final int dayOfMonth;
}

@immutable
class OverallHabitStats {
  const OverallHabitStats({
    required this.totalActiveHabits,
    required this.overallCompletionRate,
    required this.bestCurrentStreak,
    required this.bestAllTimeStreak,
    this.totalCompletedCount = 0,
    this.totalSkippedCount = 0,
    this.totalMissedCount = 0,
    required this.heatmapDays,
    required this.perHabitStats,
    this.monthName = '',
    this.daysInMonth = 30,
    this.monthHeatmapDays = const [],
    this.firstDayOfWeekOffset = 0,
    this.totalNegativeHabits = 0,
    this.bestCleanStreak = 0,
    this.totalUrgesDeflected = 0,
  });

  final int totalActiveHabits;
  final int overallCompletionRate;
  final int bestCurrentStreak;
  final int bestAllTimeStreak;
  final int totalCompletedCount;
  final int totalSkippedCount;
  final int totalMissedCount;
  final List<DayCompletionRate> heatmapDays;
  final List<HabitStreakInfo> perHabitStats;
  final String monthName;
  final int daysInMonth;
  final List<DayCompletionRate> monthHeatmapDays;
  final int firstDayOfWeekOffset;
  final int totalNegativeHabits;
  final int bestCleanStreak;
  final int totalUrgesDeflected;
}

@immutable
class FocusItemSummary {
  const FocusItemSummary({
    required this.itemId,
    required this.title,
    required this.totalMinutes,
    required this.isHabit,
  });

  final String itemId;
  final String title;
  final int totalMinutes;
  final bool isHabit;
}

@immutable
class FocusTimeStats {
  const FocusTimeStats({
    required this.thisWeekMinutes,
    required this.thisMonthMinutes,
    required this.allTimeMinutes,
    required this.topFocusedItems,
  });

  final int thisWeekMinutes;
  final int thisMonthMinutes;
  final int allTimeMinutes;
  final List<FocusItemSummary> topFocusedItems;
}

@immutable
class MindfulInsight {
  const MindfulInsight({
    required this.title,
    required this.description,
    required this.metricHighlight,
    required this.iconName,
    required this.tag,
  });

  final String title;
  final String description;
  final String metricHighlight;
  final String iconName;
  final String tag;
}

@immutable
class MindfulInsightsReport {
  const MindfulInsightsReport({
    required this.keystoneHabitName,
    required this.keystoneCompletionRateIncrease,
    required this.bestDayOfWeek,
    required this.bestTimeOfDay,
    required this.overallMindfulnessAvg,
    required this.insightsList,
  });

  final String? keystoneHabitName;
  final int keystoneCompletionRateIncrease;
  final String bestDayOfWeek;
  final TimeOfDaySlot bestTimeOfDay;
  final double overallMindfulnessAvg;
  final List<MindfulInsight> insightsList;
}

@immutable
class HabitCorrelationInsight {
  const HabitCorrelationInsight({
    required this.primaryHabitId,
    required this.primaryHabitName,
    required this.primaryHabitIcon,
    required this.correlatedFactor,
    required this.impactPercentage,
    required this.insightSummary,
    this.isPositive = true,
  });

  final String primaryHabitId;
  final String primaryHabitName;
  final String primaryHabitIcon;
  final String correlatedFactor;
  final int impactPercentage;
  final String insightSummary;
  final bool isPositive;
}

@immutable
class WeeklyZenRetro {
  const WeeklyZenRetro({
    required this.weekDateRange,
    required this.totalHabitsCompleted,
    required this.totalFocusMinutes,
    required this.averagePeaceRating,
    this.topPerformingHabit,
    this.frictionHabit,
    this.frictionRecommendation,
    required this.consistencyScore,
    required this.zenAffirmation,
  });

  final String weekDateRange;
  final int totalHabitsCompleted;
  final int totalFocusMinutes;
  final double averagePeaceRating;
  final Habit? topPerformingHabit;
  final Habit? frictionHabit;
  final String? frictionRecommendation;
  final int consistencyScore;
  final String zenAffirmation;
}
