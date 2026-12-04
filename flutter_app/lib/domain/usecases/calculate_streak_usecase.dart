import '../../core/utils/date_utils.dart';
import '../models/habit.dart';
import '../models/schedule_and_reflection.dart';
import '../models/stats_and_social.dart';

class CalculateStreakUseCase {
  const CalculateStreakUseCase();

  int calculateCurrentStreak({
    required Habit habit,
    required Set<String> completedDatesSet,
    DateTime? referenceDate,
    Set<String> skippedDatesSet = const {},
  }) {
    if (habit.isNegative) {
      return habit.cleanDaysCount;
    }

    final ref = FormaDateUtils.dateOnly(referenceDate ?? FormaDateUtils.today());

    // Anti-cheat: strictly ignore future date completions
    final validCompletedDates = completedDatesSet.where((dateStr) {
      final parsed = FormaDateUtils.tryParseIso(dateStr);
      return parsed != null && !parsed.isAfter(ref);
    }).toSet();

    final scheduledRepeatDays = habit.repeatDays.isEmpty
        ? const {1, 2, 3, 4, 5, 6, 7}
        : habit.repeatDays;

    var currentStreak = 0;
    var checkDate = ref;
    final todayStr = FormaDateUtils.formatDateIso(ref);
    final isTodayCompleted = validCompletedDates.contains(todayStr);

    if (isTodayCompleted) {
      currentStreak++;
      checkDate = checkDate.subtract(const Duration(days: 1));
    } else {
      // Pending or skipped today preserves streak from prior days
      checkDate = checkDate.subtract(const Duration(days: 1));
    }

    final habitStartDate = habit.effectiveStartLocalDate;
    var daysBack = 0;
    const maxLookback = 365;

    while (daysBack < maxLookback && !checkDate.isBefore(habitStartDate)) {
      final isScheduled = scheduledRepeatDays.contains(checkDate.weekday);
      if (isScheduled) {
        final dateStr = FormaDateUtils.formatDateIso(checkDate);
        if (validCompletedDates.contains(dateStr)) {
          currentStreak++;
        } else if (skippedDatesSet.contains(dateStr)) {
          // Skip preserves streak without incrementing
        } else {
          break;
        }
      }
      checkDate = checkDate.subtract(const Duration(days: 1));
      daysBack++;
    }

    return currentStreak;
  }

  HabitStreakInfo call({
    required Habit habit,
    required List<HabitCompletion> completions,
    DateTime? referenceDate,
    Set<String> skippedDatesSet = const {},
  }) {
    if (habit.isNegative) {
      final cleanDays = habit.cleanDaysCount;
      return HabitStreakInfo(
        habitId: habit.id,
        habitName: habit.name,
        habitIcon: habit.icon,
        habitColor: habit.colorTag,
        currentStreak: cleanDays,
        longestStreak: cleanDays,
        totalCompletions: cleanDays,
        completionRatePercentage: cleanDays > 0 ? 100 : 0,
      );
    }

    final ref = FormaDateUtils.dateOnly(referenceDate ?? FormaDateUtils.today());
    final validCompletedDates = completions
        .map((c) => c.date)
        .where((dateStr) {
          final parsed = FormaDateUtils.tryParseIso(dateStr);
          return parsed != null && !parsed.isAfter(ref);
        })
        .toSet();

    final currentStreak = calculateCurrentStreak(
      habit: habit,
      completedDatesSet: validCompletedDates,
      referenceDate: ref,
      skippedDatesSet: skippedDatesSet,
    );

    final habitStart = habit.effectiveStartLocalDate;
    var longestStreak = currentStreak;
    var runningStreak = 0;
    var scanDate = habitStart;
    var totalScheduledDays = 0;

    while (!scanDate.isAfter(ref)) {
      if (habit.isScheduledOnDate(scanDate)) {
        totalScheduledDays++;
        final dateStr = FormaDateUtils.formatDateIso(scanDate);
        if (validCompletedDates.contains(dateStr)) {
          runningStreak++;
          if (runningStreak > longestStreak) longestStreak = runningStreak;
        } else if (skippedDatesSet.contains(dateStr)) {
          // Preserve running streak
        } else if (scanDate.isBefore(ref)) {
          runningStreak = 0;
        }
      }
      scanDate = scanDate.add(const Duration(days: 1));
    }

    final totalCompletions = validCompletedDates.length;
    final totalSkipped = skippedDatesSet.where((dateStr) {
      final d = FormaDateUtils.tryParseIso(dateStr);
      return d != null &&
          !d.isBefore(habitStart) &&
          !d.isAfter(ref) &&
          habit.isScheduledOnDate(d);
    }).length;

    final missedCount =
        (totalScheduledDays - totalCompletions - totalSkipped).clamp(0, 1 << 30);
    final completionRate = totalScheduledDays > 0
        ? ((totalCompletions / totalScheduledDays) * 100).round().clamp(0, 100)
        : (totalCompletions > 0 ? 100 : 0);

    return HabitStreakInfo(
      habitId: habit.id,
      habitName: habit.name,
      habitIcon: habit.icon,
      habitColor: habit.colorTag,
      currentStreak: currentStreak,
      longestStreak: longestStreak,
      totalCompletions: totalCompletions,
      completionRatePercentage: completionRate,
      skippedCount: totalSkipped,
      missedCount: missedCount,
    );
  }
}
