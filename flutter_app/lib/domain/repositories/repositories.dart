import '../../core/designsystem/forma_colors.dart';
import '../models/enums.dart';
import '../models/habit.dart';
import '../models/schedule_and_reflection.dart';
import '../models/stats_and_social.dart';
import '../models/timeline_item.dart';

abstract class HabitRepository {
  Stream<List<Habit>> watchAllHabits({bool includeArchived = false});
  Stream<Habit?> watchHabitById(String id);
  Future<void> upsertHabit(Habit habit);
  Future<void> deleteHabit(String id);
  Stream<List<HabitCompletion>> watchAllCompletions();
  Stream<List<HabitCompletion>> watchCompletionsForDate(String dateIso);
  Future<void> toggleCompletion(String habitId, String dateIso, bool currentlyCompleted);
}

abstract class TimelineRepository {
  Stream<List<TimelineItem>> watchAllItems();
  Stream<List<TimelineItem>> watchItemsForDate(String dateIso);
  Stream<List<TimelineItem>> watchInboxItems();
  Future<TimelineItem?> getById(String id);
  Future<void> upsertItem(TimelineItem item);
  Future<void> deleteItem(String id);
  Future<void> toggleCompletion(String id, bool completed);
}

abstract class DailyReflectionRepository {
  Stream<List<DailyReflection>> watchRecentReflections();
  Stream<DailyReflection?> watchReflectionForDate(String dateIso);
  Future<DailyReflection?> getReflectionDirect(String dateIso);
  Future<void> saveReflection(DailyReflection reflection);
}

abstract class FocusTrackerRepository {
  Stream<int> watchFocusTimeForTask(String itemId);
  Stream<int> watchTotalFocusTimeForDate(String dateIso);
  Stream<Map<String, int>> watchDailyFocusSecondsForDates(List<String> dates);
  Stream<FocusTimeStats> watchFocusTimeStats();
  Future<void> recordFocusSession({
    required String itemId,
    required String itemTitle,
    required int secondsSpent,
    required bool isHabit,
    required String dateIso,
  });
}

abstract class UserPreferencesRepository {
  Stream<String> watchUserName();
  Stream<String> watchUserHeadline();
  Stream<PaletteFamily> watchPaletteFamily();
  Stream<DarkModeOption> watchDarkModeOption();
  Stream<bool> watchNotificationsEnabled();
  Stream<bool> watchOnboardingCompleted();
  Stream<bool> watchBiometricLockEnabled();
  Stream<LockTimeout> watchLockTimeout();
  Stream<bool> watchPrivacyMaskingEnabled();
  Stream<Map<String, Set<String>>> watchAllSkippedHabits();

  Future<void> setUserName(String name);
  Future<void> setUserHeadline(String headline);
  Future<void> setPaletteFamily(PaletteFamily family);
  Future<void> setDarkModeOption(DarkModeOption option);
  Future<void> setNotificationsEnabled(bool enabled);
  Future<void> setOnboardingCompleted(bool completed);
  Future<void> setBiometricLockEnabled(bool enabled);
  Future<void> setLockTimeout(LockTimeout timeout);
  Future<void> setPrivacyMaskingEnabled(bool enabled);
  Future<void> skipHabit(String dateIso, String habitId);
  Future<void> unskipHabit(String dateIso, String habitId);
}
