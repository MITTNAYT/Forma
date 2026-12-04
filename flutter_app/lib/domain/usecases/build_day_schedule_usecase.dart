import '../../core/utils/date_utils.dart';
import '../models/habit.dart';
import '../models/schedule_and_reflection.dart';
import '../models/timeline_item.dart';
import 'calculate_streak_usecase.dart';

class BuildDayScheduleUseCase {
  const BuildDayScheduleUseCase(this._calculateStreak);

  final CalculateStreakUseCase _calculateStreak;

  DaySchedule call({
    required DateTime date,
    required List<Habit> habits,
    required List<HabitCompletion> allCompletions,
    required List<TimelineItem> timelineItemsForDate,
    required Map<String, Set<String>> skippedMap,
  }) {
    final normalized = FormaDateUtils.dateOnly(date);
    final dateIso = FormaDateUtils.formatDateIso(normalized);
    final skippedForDate = skippedMap[dateIso] ?? const <String>{};

    final scheduledHabits = habits.where((h) => h.isScheduledOnDate(normalized)).toList();

    final completionsByHabit = <String, List<HabitCompletion>>{};
    for (final c in allCompletions) {
      completionsByHabit.putIfAbsent(c.habitId, () => []).add(c);
    }

    final habitScheduleItems = scheduledHabits.map((habit) {
      final comps = completionsByHabit[habit.id] ?? const <HabitCompletion>[];
      final compForDate = comps.where((c) => c.date == dateIso).firstOrNull;
      final completedDates = comps.map((c) => c.date).toSet();
      final skippedDates = skippedMap.entries
          .where((e) => e.value.contains(habit.id))
          .map((e) => e.key)
          .toSet();

      final streak = _calculateStreak.calculateCurrentStreak(
        habit: habit,
        completedDatesSet: completedDates,
        referenceDate: normalized,
        skippedDatesSet: skippedDates,
      );

      return TodayHabitScheduleItem(
        habit: habit,
        isDoneToday: compForDate != null,
        currentStreak: streak,
        completionId: compForDate?.id,
        isSkippedToday: skippedForDate.contains(habit.id),
      );
    }).toList();

    final blockItems = timelineItemsForDate
        .where((item) => item.date == dateIso)
        .map((item) => TodayTimelineBlockItem(item: item))
        .toList();

    final combined = <TodayScheduleItem>[
      ...habitScheduleItems,
      ...blockItems,
    ]..sort((a, b) {
        if (a.isCompleted != b.isCompleted) {
          return a.isCompleted ? 1 : -1;
        }
        return a.sortKey.compareTo(b.sortKey);
      });

    return DaySchedule(
      date: dateIso,
      items: combined,
      totalHabitsCount: habitScheduleItems.length,
      completedHabitsCount: habitScheduleItems.where((e) => e.isDoneToday).length,
      totalTasksCount: blockItems.length,
      completedTasksCount: blockItems.where((e) => e.item.completed).length,
    );
  }
}

class RebalanceTimelineUseCase {
  const RebalanceTimelineUseCase();

  List<TimelineItem> computeShiftedItems(List<TimelineItem> dayItems) {
    final uncompletedTimed = dayItems
        .where((e) => !e.completed && e.startTime != null && e.endTime != null)
        .toList()
      ..sort((a, b) => a.startTime!.compareTo(b.startTime!));

    if (uncompletedTimed.isEmpty) return const [];

    final now = DateTime.now();
    var cursorMinutes = (now.hour * 60 + now.minute + 15);
    // Round up to next 15-minute slot
    cursorMinutes = ((cursorMinutes + 14) ~/ 15) * 15;

    final updated = <TimelineItem>[];
    for (final item in uncompletedTimed) {
      final duration = item.durationMinutesOrDefault(30);
      final newStartMin = cursorMinutes;
      final newEndMin = (cursorMinutes + duration).clamp(0, 23 * 60 + 55);
      final newStartStr =
          '${(newStartMin ~/ 60).toString().padLeft(2, '0')}:${(newStartMin % 60).toString().padLeft(2, '0')}';
      final newEndStr =
          '${(newEndMin ~/ 60).toString().padLeft(2, '0')}:${(newEndMin % 60).toString().padLeft(2, '0')}';

      if (newStartStr != item.startTime || newEndStr != item.endTime) {
        updated.add(item.copyWith(startTime: newStartStr, endTime: newEndStr));
      }
      cursorMinutes = newEndMin + 15; // 15m breathing buffer
      if (cursorMinutes >= 23 * 60) break;
    }
    return updated;
  }
}
