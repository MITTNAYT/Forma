import 'dart:math';
import 'package:intl/intl.dart';
import '../../core/utils/date_utils.dart';
import '../models/enums.dart';
import '../models/habit.dart';
import '../models/schedule_and_reflection.dart';
import '../models/stats_and_social.dart';
import '../models/timeline_item.dart';
import 'calculate_streak_usecase.dart';

class GetHabitStatsUseCase {
  const GetHabitStatsUseCase(this._calculateStreak);

  final CalculateStreakUseCase _calculateStreak;

  OverallHabitStats call({
    required List<Habit> habits,
    required List<HabitCompletion> completions,
    required Map<String, Set<String>> skippedMap,
  }) {
    final today = FormaDateUtils.today();
    final past35Dates = FormaDateUtils.getFiveWeekPastDates(today);

    final validCompletions = completions.where((c) {
      final parsed = FormaDateUtils.tryParseIso(c.date);
      return parsed != null && !parsed.isAfter(today);
    }).toList();

    final completionsByDate = <String, List<HabitCompletion>>{};
    final completionsByHabit = <String, List<HabitCompletion>>{};
    for (final c in validCompletions) {
      completionsByDate.putIfAbsent(c.date, () => []).add(c);
      completionsByHabit.putIfAbsent(c.habitId, () => []).add(c);
    }

    final activeHabits = habits.where((h) => !h.archived).toList();

    final perHabitStats = activeHabits.map((habit) {
      final habitComps = completionsByHabit[habit.id] ?? const <HabitCompletion>[];
      final skippedDates = skippedMap.entries
          .where((e) => e.value.contains(habit.id))
          .map((e) => e.key)
          .toSet();
      return _calculateStreak(
        habit: habit,
        completions: habitComps,
        referenceDate: today,
        skippedDatesSet: skippedDates,
      );
    }).toList();

    DayCompletionRate buildDayRate(DateTime date) {
      final dateIso = FormaDateUtils.formatDateIso(date);
      final scheduled = activeHabits.where((h) => h.isScheduledOnDate(date)).toList();
      final completedCount = completionsByDate[dateIso]?.length ?? 0;
      final skippedCount = (skippedMap[dateIso] ?? const <String>{})
          .where((id) => scheduled.any((h) => h.id == id))
          .length;
      final totalScheduled = scheduled.length;
      final missedCount = date.isBefore(today)
          ? (totalScheduled - completedCount - skippedCount).clamp(0, 1 << 30)
          : 0;
      final effectiveScheduled = max(1, totalScheduled - skippedCount);
      final intensity = totalScheduled > 0
          ? (completedCount / effectiveScheduled).clamp(0.0, 1.0)
          : (completedCount > 0 ? 1.0 : 0.0);

      return DayCompletionRate(
        date: dateIso,
        totalScheduled: totalScheduled,
        completedCount: completedCount,
        skippedCount: skippedCount,
        missedCount: missedCount,
        intensity: intensity,
        dayOfMonth: date.day,
      );
    }

    final heatmapDays = past35Dates.map(buildDayRate).toList();

    final daysInMonth = DateTime(today.year, today.month + 1, 0).day;
    final firstDayOffset = DateTime(today.year, today.month, 1).weekday - 1;
    final monthName = DateFormat('MMMM').format(today);
    final monthHeatmapDays = List.generate(
      daysInMonth,
      (i) => buildDayRate(DateTime(today.year, today.month, i + 1)),
    );

    final positiveHabits = activeHabits.where((h) => !h.isNegative).toList();
    final negativeHabits = activeHabits.where((h) => h.isNegative).toList();

    final positiveStats = perHabitStats
        .where((s) => positiveHabits.any((h) => h.id == s.habitId))
        .toList();

    final bestCurrentStreak = positiveStats.isEmpty
        ? 0
        : positiveStats.map((s) => s.currentStreak).reduce(max);
    final bestAllTimeStreak = positiveStats.isEmpty
        ? 0
        : positiveStats.map((s) => s.longestStreak).reduce(max);
    final bestCleanStreak = negativeHabits.isEmpty
        ? 0
        : negativeHabits.map((h) => h.cleanDaysCount).reduce(max);
    final totalUrgesDeflected =
        negativeHabits.fold<int>(0, (sum, h) => sum + h.urgesDeflected);

    final totalCompleted =
        perHabitStats.fold<int>(0, (sum, s) => sum + s.totalCompletions);
    final totalMissed =
        perHabitStats.fold<int>(0, (sum, s) => sum + s.missedCount);
    final totalSkipped =
        perHabitStats.fold<int>(0, (sum, s) => sum + s.skippedCount);

    final overallCompletionRate = positiveStats.isEmpty
        ? 0
        : (positiveStats.map((s) => s.completionRatePercentage).reduce((a, b) => a + b) /
                positiveStats.length)
            .round()
            .clamp(0, 100);

    return OverallHabitStats(
      totalActiveHabits: positiveHabits.length,
      overallCompletionRate: overallCompletionRate,
      bestCurrentStreak: bestCurrentStreak,
      bestAllTimeStreak: bestAllTimeStreak,
      totalCompletedCount: totalCompleted,
      totalSkippedCount: totalSkipped,
      totalMissedCount: totalMissed,
      heatmapDays: heatmapDays,
      perHabitStats: perHabitStats,
      monthName: monthName,
      daysInMonth: daysInMonth,
      monthHeatmapDays: monthHeatmapDays,
      firstDayOfWeekOffset: firstDayOffset,
      totalNegativeHabits: negativeHabits.length,
      bestCleanStreak: bestCleanStreak,
      totalUrgesDeflected: totalUrgesDeflected,
    );
  }
}

class CalculateInsightsUseCase {
  const CalculateInsightsUseCase();

  MindfulInsightsReport call({
    required List<Habit> habits,
    required List<HabitCompletion> completions,
    required List<DailyReflection> reflections,
  }) {
    final activeHabits = habits.where((h) => !h.archived).toList();
    if (activeHabits.isEmpty || completions.isEmpty) {
      return const MindfulInsightsReport(
        keystoneHabitName: null,
        keystoneCompletionRateIncrease: 0,
        bestDayOfWeek: 'Everyday',
        bestTimeOfDay: TimeOfDaySlot.morning,
        overallMindfulnessAvg: 4.5,
        insightsList: [
          MindfulInsight(
            title: 'Begin Your Daily Rhythm',
            description:
                'Complete 3 days of rituals to unlock deep correlation and behavioral insights.',
            metricHighlight: 'Ready',
            iconName: 'spa',
            tag: 'Getting Started',
          ),
        ],
      );
    }

    final completionsByHabit = <String, List<HabitCompletion>>{};
    for (final c in completions) {
      completionsByHabit.putIfAbsent(c.habitId, () => []).add(c);
    }

    Habit? bestKeystoneHabit;
    var maxLift = 0;
    for (final habit in activeHabits) {
      final datesDone =
          (completionsByHabit[habit.id] ?? []).map((e) => e.date).toSet();
      if (datesDone.length >= 2) {
        final otherDone = completions
            .where((c) => datesDone.contains(c.date) && c.habitId != habit.id)
            .length;
        final denom = datesDone.length * max(1, activeHabits.length - 1);
        final lift = (otherDone * 100) ~/ denom;
        if (lift > maxLift) {
          maxLift = lift;
          bestKeystoneHabit = habit;
        }
      }
    }

    final dowCounts = <int, int>{};
    for (final comp in completions) {
      final dt = FormaDateUtils.tryParseIso(comp.date);
      if (dt != null) {
        dowCounts[dt.weekday] = (dowCounts[dt.weekday] ?? 0) + 1;
      }
    }
    var bestDow = DateTime.monday;
    var bestDowCount = -1;
    dowCounts.forEach((k, v) {
      if (v > bestDowCount) {
        bestDowCount = v;
        bestDow = k;
      }
    });
    final bestDowName = DateFormat('EEEE').format(
      DateTime(2024, 1, 1).add(Duration(days: bestDow - 1)),
    );

    final slotCounts = <TimeOfDaySlot, int>{};
    for (final h in activeHabits) {
      slotCounts[h.timeOfDay] =
          (slotCounts[h.timeOfDay] ?? 0) + (completionsByHabit[h.id]?.length ?? 0);
    }
    var bestSlot = TimeOfDaySlot.morning;
    var bestSlotVal = -1;
    slotCounts.forEach((k, v) {
      if (v > bestSlotVal) {
        bestSlotVal = v;
        bestSlot = k;
      }
    });

    final avgMindfulness = reflections.isEmpty
        ? 4.2
        : reflections.map((r) => r.mindfulnessScore).reduce((a, b) => a + b) /
            reflections.length;

    final insights = <MindfulInsight>[];
    if (bestKeystoneHabit != null) {
      final clamped = maxLift.clamp(20, 85);
      insights.add(
        MindfulInsight(
          title: 'Keystone Habit: ${bestKeystoneHabit.name}',
          description:
              'When you complete ${bestKeystoneHabit.name}, you are $clamped% more likely to finish all other rituals.',
          metricHighlight: '+$clamped% Flow',
          iconName: 'bolt',
          tag: 'High Impact',
        ),
      );
    }

    insights.add(
      MindfulInsight(
        title: 'Peak Momentum on ${bestDowName}s',
        description:
            'Your ritual consistency peaks on $bestDowName. Use this day for demanding creative deep work.',
        metricHighlight: bestDowName,
        iconName: 'calendar',
        tag: 'Rhythm',
      ),
    );

    insights.add(
      MindfulInsight(
        title: 'Ideal Focus Window: ${bestSlot.displayName}',
        description:
            'You log the most mindful repetitions during ${bestSlot.displayName.toLowerCase()} hours. Schedule important rituals here.',
        metricHighlight: bestSlot.displayName,
        iconName: 'sun',
        tag: 'Focus',
      ),
    );

    if (reflections.isNotEmpty) {
      final highCount = reflections.where((r) => r.mindfulnessScore >= 4).length;
      final pct = ((highCount / reflections.length) * 100).round();
      insights.add(
        MindfulInsight(
          title: 'Calm Equilibrium',
          description:
              'You rated peace 4/5 or higher on $pct% of your logged reflection days.',
          metricHighlight: '$pct% Calm',
          iconName: 'spa',
          tag: 'Serenity',
        ),
      );
    }

    return MindfulInsightsReport(
      keystoneHabitName: bestKeystoneHabit?.name,
      keystoneCompletionRateIncrease: maxLift.clamp(0, 85),
      bestDayOfWeek: bestDowName,
      bestTimeOfDay: bestSlot,
      overallMindfulnessAvg: avgMindfulness,
      insightsList: insights,
    );
  }
}

class CalculateHabitCorrelationsUseCase {
  const CalculateHabitCorrelationsUseCase();

  List<HabitCorrelationInsight> call({
    required List<Habit> habits,
    required List<HabitCompletion> completions,
    required List<DailyReflection> reflections,
    required List<TimelineItem> timelineItems,
  }) {
    final activeHabits = habits.where((h) => !h.archived).toList();
    if (activeHabits.isEmpty || completions.isEmpty) return const [];

    final completionsByHabit = <String, Set<String>>{};
    for (final c in completions) {
      completionsByHabit.putIfAbsent(c.habitId, () => <String>{}).add(c.date);
    }
    final reflectionByDate = {for (final r in reflections) r.date: r};
    final timelineByDate = <String, List<TimelineItem>>{};
    for (final t in timelineItems) {
      timelineByDate.putIfAbsent(t.date, () => []).add(t);
    }

    final insights = <HabitCorrelationInsight>[];
    for (final habit in activeHabits) {
      final habitDates = completionsByHabit[habit.id] ?? const <String>{};
      if (habitDates.length < 2) continue;

      final withHabitRatings = habitDates
          .map((d) => reflectionByDate[d]?.mindfulnessScore)
          .whereType<int>()
          .toList();
      final withoutHabitRatings = reflections
          .where((r) => !habitDates.contains(r.date))
          .map((r) => r.mindfulnessScore)
          .toList();

      if (withHabitRatings.isNotEmpty && withoutHabitRatings.isNotEmpty) {
        final avgWith =
            withHabitRatings.reduce((a, b) => a + b) / withHabitRatings.length;
        final avgWithout = withoutHabitRatings.reduce((a, b) => a + b) /
            withoutHabitRatings.length;
        final diff = avgWith - avgWithout;
        if (diff >= 0.4 && avgWithout > 0) {
          final boost = ((diff / avgWithout) * 100).round().clamp(10, 95);
          insights.add(
            HabitCorrelationInsight(
              primaryHabitId: habit.id,
              primaryHabitName: habit.name,
              primaryHabitIcon: habit.icon,
              correlatedFactor: 'Evening Serenity Rating',
              impactPercentage: boost,
              insightSummary:
                  "Days with '${habit.name}' correlate with +$boost% higher peace & mindfulness rating.",
            ),
          );
        }
      }

      for (final other in activeHabits) {
        if (other.id == habit.id) continue;
        final otherDates = completionsByHabit[other.id] ?? const <String>{};
        if (otherDates.length < 2) continue;
        final coCount = habitDates.intersection(otherDates).length;
        final expected = otherDates.length / max(30.0, habitDates.length.toDouble());
        final actual = coCount / habitDates.length;
        if (actual > expected * 1.25 && coCount >= 2) {
          final pct = (actual * 100).round().clamp(60, 100);
          insights.add(
            HabitCorrelationInsight(
              primaryHabitId: habit.id,
              primaryHabitName: habit.name,
              primaryHabitIcon: habit.icon,
              correlatedFactor: other.name,
              impactPercentage: pct,
              insightSummary:
                  "Synergy: On days you complete '${habit.name}', you finish '${other.name}' $pct% of the time.",
            ),
          );
          break;
        }
      }
    }
    return insights.take(6).toList();
  }
}

class GenerateWeeklyRetroUseCase {
  const GenerateWeeklyRetroUseCase();

  WeeklyZenRetro call({
    required List<Habit> habits,
    required List<HabitCompletion> completions,
    required List<DailyReflection> reflections,
    required List<TimelineItem> timelineItems,
    DateTime? referenceDate,
  }) {
    final ref = FormaDateUtils.dateOnly(referenceDate ?? FormaDateUtils.today());
    final weekDates = List.generate(
      7,
      (i) => FormaDateUtils.formatDateIso(ref.subtract(Duration(days: i))),
    ).toSet();

    final weekComps = completions.where((c) => weekDates.contains(c.date)).toList();
    final weekReflections =
        reflections.where((r) => weekDates.contains(r.date)).toList();
    final weekTimeline = timelineItems
        .where((t) => weekDates.contains(t.date) && t.completed)
        .toList();

    final focusMins = weekTimeline.fold<int>(
      0,
      (sum, item) => sum + item.durationMinutesOrDefault(25),
    );
    final avgPeace = weekReflections.isEmpty
        ? 4.8
        : weekReflections.map((r) => r.mindfulnessScore).reduce((a, b) => a + b) /
            weekReflections.length;

    final activeHabits = habits.where((h) => !h.archived).toList();
    final compsByHabit = <String, int>{};
    for (final c in weekComps) {
      compsByHabit[c.habitId] = (compsByHabit[c.habitId] ?? 0) + 1;
    }

    Habit? topHabit;
    var maxDone = -1;
    Habit? frictionHabit;
    var minDone = 999;

    for (final h in activeHabits) {
      final count = compsByHabit[h.id] ?? 0;
      if (count > maxDone) {
        maxDone = count;
        topHabit = h;
      }
      if (count < 3 && count < minDone) {
        minDone = count;
        frictionHabit = h;
      }
    }

    String? recommendation;
    if (frictionHabit != null) {
      if ((frictionHabit.stackedCueText ?? '').isNotEmpty) {
        recommendation =
            "Friction detected on '${frictionHabit.name}'. Try anchoring it to a more prominent cue or shortening its scope to 2 minutes.";
      } else {
        recommendation =
            "'${frictionHabit.name}' was completed $minDone/7 days. Enable 'Wintering Mode' if this is a busy season, or pair it with an atomic cue.";
      }
    }

    var totalExpected = 0;
    for (final h in activeHabits) {
      for (final dStr in weekDates) {
        final d = FormaDateUtils.tryParseIso(dStr);
        if (d != null && h.isScheduledOnDate(d)) totalExpected++;
      }
    }
    final consistency =
        ((weekComps.length / max(1, totalExpected)) * 100).round().clamp(15, 100);

    final start = ref.subtract(const Duration(days: 6));
    final range =
        '${DateFormat('MMM d').format(start)} – ${DateFormat('MMM d, yyyy').format(ref)}';

    const affirmations = [
      'Progress is not perfection; it is the quiet devotion of returning to the path.',
      'Each mindful breath creates the calm architecture of your life.',
      'Water shapes the hardest rock not by force, but by daily gentle flow.',
      'You are the master of your attention and the guardian of your peace.',
    ];

    return WeeklyZenRetro(
      weekDateRange: range,
      totalHabitsCompleted: weekComps.length,
      totalFocusMinutes: focusMins,
      averagePeaceRating: avgPeace,
      topPerformingHabit: topHabit,
      frictionHabit: frictionHabit,
      frictionRecommendation: recommendation,
      consistencyScore: consistency,
      zenAffirmation: affirmations[ref.day % affirmations.length],
    );
  }
}
