import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../../core/designsystem/forma_colors.dart';
import '../../core/security/biometric_and_notifications.dart';
import '../../core/utils/date_utils.dart';
import '../../data/local/forma_database.dart';
import '../../data/repositories/drift_repositories.dart';
import '../../domain/models/enums.dart';
import '../../domain/models/habit.dart';
import '../../domain/models/schedule_and_reflection.dart';
import '../../domain/models/stats_and_social.dart';
import '../../domain/models/timeline_item.dart';
import '../../domain/repositories/repositories.dart';
import '../../domain/usecases/analytics_usecases.dart';
import '../../domain/usecases/build_day_schedule_usecase.dart';
import '../../domain/usecases/calculate_streak_usecase.dart';

// ── Infrastructure Singletons ─────────────────────────────────────────────────
final sharedPreferencesProvider = Provider<SharedPreferences>(
  (ref) => throw UnimplementedError('Override in ProviderScope'),
);

final formaDatabaseProvider = Provider<FormaDatabase>((ref) {
  final db = FormaDatabase();
  ref.onDispose(db.close);
  return db;
});

final biometricServiceProvider = Provider<BiometricLockService>(
  (_) => BiometricLockService(),
);

// ── Repositories ──────────────────────────────────────────────────────────────
final habitRepositoryProvider = Provider<HabitRepository>(
  (ref) => DriftHabitRepository(ref.watch(formaDatabaseProvider)),
);

final timelineRepositoryProvider = Provider<TimelineRepository>(
  (ref) => DriftTimelineRepository(ref.watch(formaDatabaseProvider)),
);

final reflectionRepositoryProvider = Provider<DailyReflectionRepository>(
  (ref) => DriftDailyReflectionRepository(ref.watch(formaDatabaseProvider)),
);

final focusTrackerRepositoryProvider = Provider<FocusTrackerRepository>(
  (ref) => DriftFocusTrackerRepository(ref.watch(formaDatabaseProvider)),
);

final preferencesRepositoryProvider = Provider<UserPreferencesRepository>(
  (ref) => LocalUserPreferencesRepository(
    ref.watch(formaDatabaseProvider),
    ref.watch(sharedPreferencesProvider),
  ),
);

// ── Domain UseCases ───────────────────────────────────────────────────────────
final calculateStreakUseCaseProvider = Provider<CalculateStreakUseCase>(
  (_) => const CalculateStreakUseCase(),
);

final buildDayScheduleUseCaseProvider = Provider<BuildDayScheduleUseCase>(
  (ref) => BuildDayScheduleUseCase(ref.watch(calculateStreakUseCaseProvider)),
);

final getHabitStatsUseCaseProvider = Provider<GetHabitStatsUseCase>(
  (ref) => GetHabitStatsUseCase(ref.watch(calculateStreakUseCaseProvider)),
);

final calculateInsightsUseCaseProvider = Provider<CalculateInsightsUseCase>(
  (_) => const CalculateInsightsUseCase(),
);

final calculateCorrelationsUseCaseProvider =
    Provider<CalculateHabitCorrelationsUseCase>(
  (_) => const CalculateHabitCorrelationsUseCase(),
);

final generateWeeklyRetroUseCaseProvider =
    Provider<GenerateWeeklyRetroUseCase>(
  (_) => const GenerateWeeklyRetroUseCase(),
);

final rebalanceTimelineUseCaseProvider = Provider<RebalanceTimelineUseCase>(
  (_) => const RebalanceTimelineUseCase(),
);

// ── Reactive App & Theme Streams ──────────────────────────────────────────────
final paletteFamilyProvider = StreamProvider<PaletteFamily>(
  (ref) => ref.watch(preferencesRepositoryProvider).watchPaletteFamily(),
);

final darkModeOptionProvider = StreamProvider<DarkModeOption>(
  (ref) => ref.watch(preferencesRepositoryProvider).watchDarkModeOption(),
);

final userNameProvider = StreamProvider<String>(
  (ref) => ref.watch(preferencesRepositoryProvider).watchUserName(),
);

final userHeadlineProvider = StreamProvider<String>(
  (ref) => ref.watch(preferencesRepositoryProvider).watchUserHeadline(),
);

final onboardingCompletedProvider = StreamProvider<bool>(
  (ref) => ref.watch(preferencesRepositoryProvider).watchOnboardingCompleted(),
);

final biometricLockEnabledProvider = StreamProvider<bool>(
  (ref) => ref.watch(preferencesRepositoryProvider).watchBiometricLockEnabled(),
);

final lockTimeoutProvider = StreamProvider<LockTimeout>(
  (ref) => ref.watch(preferencesRepositoryProvider).watchLockTimeout(),
);

final privacyMaskingEnabledProvider = StreamProvider<bool>(
  (ref) => ref.watch(preferencesRepositoryProvider).watchPrivacyMaskingEnabled(),
);

final notificationsEnabledProvider = StreamProvider<bool>(
  (ref) => ref.watch(preferencesRepositoryProvider).watchNotificationsEnabled(),
);

// ── Core Entity Streams ───────────────────────────────────────────────────────
final allHabitsProvider = StreamProvider<List<Habit>>(
  (ref) => ref.watch(habitRepositoryProvider).watchAllHabits(includeArchived: true),
);

final activeHabitsProvider = Provider<List<Habit>>((ref) {
  final all = ref.watch(allHabitsProvider).valueOrNull ?? const [];
  return all.where((h) => !h.archived).toList();
});

final allCompletionsProvider = StreamProvider<List<HabitCompletion>>(
  (ref) => ref.watch(habitRepositoryProvider).watchAllCompletions(),
);

final allTimelineItemsProvider = StreamProvider<List<TimelineItem>>(
  (ref) => ref.watch(timelineRepositoryProvider).watchAllItems(),
);

final skippedHabitsMapProvider = StreamProvider<Map<String, Set<String>>>(
  (ref) => ref.watch(preferencesRepositoryProvider).watchAllSkippedHabits(),
);

final recentReflectionsProvider = StreamProvider<List<DailyReflection>>(
  (ref) => ref.watch(reflectionRepositoryProvider).watchRecentReflections(),
);

final focusStatsProvider = StreamProvider<FocusTimeStats>(
  (ref) => ref.watch(focusTrackerRepositoryProvider).watchFocusTimeStats(),
);

final completedDatesSetProvider = Provider<Set<String>>((ref) {
  final comps = ref.watch(allCompletionsProvider).valueOrNull ?? const [];
  return comps.map((c) => c.date).toSet();
});

final isWinteringActiveProvider = Provider<bool>((ref) {
  final active = ref.watch(activeHabitsProvider);
  return active.isNotEmpty && active.every((h) => h.isWintering);
});

// ── Today Screen State ────────────────────────────────────────────────────────
final selectedDateProvider = StateProvider<DateTime>(
  (_) => FormaDateUtils.today(),
);

final selectedTimeFilterProvider = StateProvider<TimeOfDaySlot?>((_) => null);

final dayScheduleProvider = Provider<DaySchedule>((ref) {
  final selectedDate = ref.watch(selectedDateProvider);
  final dateIso = FormaDateUtils.formatDateIso(selectedDate);
  final habits = ref.watch(activeHabitsProvider);
  final comps = ref.watch(allCompletionsProvider).valueOrNull ?? const [];
  final timelineItems = ref.watch(allTimelineItemsProvider).valueOrNull ?? const [];
  final skippedMap = ref.watch(skippedHabitsMapProvider).valueOrNull ?? const {};
  final useCase = ref.watch(buildDayScheduleUseCaseProvider);

  return useCase(
    date: selectedDate,
    habits: habits,
    allCompletions: comps,
    timelineItemsForDate: timelineItems.where((t) => t.date == dateIso).toList(),
    skippedMap: skippedMap,
  );
});

// ── Analytics & Insights Derived Providers ────────────────────────────────────
final overallStatsProvider = Provider<OverallHabitStats>((ref) {
  final habits = ref.watch(activeHabitsProvider);
  final comps = ref.watch(allCompletionsProvider).valueOrNull ?? const [];
  final skipped = ref.watch(skippedHabitsMapProvider).valueOrNull ?? const {};
  return ref.watch(getHabitStatsUseCaseProvider)(
    habits: habits,
    completions: comps,
    skippedMap: skipped,
  );
});

final mindfulInsightsProvider = Provider<MindfulInsightsReport>((ref) {
  final habits = ref.watch(activeHabitsProvider);
  final comps = ref.watch(allCompletionsProvider).valueOrNull ?? const [];
  final reflections = ref.watch(recentReflectionsProvider).valueOrNull ?? const [];
  return ref.watch(calculateInsightsUseCaseProvider)(
    habits: habits,
    completions: comps,
    reflections: reflections,
  );
});

final habitCorrelationsProvider = Provider<List<HabitCorrelationInsight>>((ref) {
  final habits = ref.watch(activeHabitsProvider);
  final comps = ref.watch(allCompletionsProvider).valueOrNull ?? const [];
  final reflections = ref.watch(recentReflectionsProvider).valueOrNull ?? const [];
  final timeline = ref.watch(allTimelineItemsProvider).valueOrNull ?? const [];
  return ref.watch(calculateCorrelationsUseCaseProvider)(
    habits: habits,
    completions: comps,
    reflections: reflections,
    timelineItems: timeline,
  );
});

final weeklyRetroProvider = Provider<WeeklyZenRetro>((ref) {
  final habits = ref.watch(activeHabitsProvider);
  final comps = ref.watch(allCompletionsProvider).valueOrNull ?? const [];
  final reflections = ref.watch(recentReflectionsProvider).valueOrNull ?? const [];
  final timeline = ref.watch(allTimelineItemsProvider).valueOrNull ?? const [];
  return ref.watch(generateWeeklyRetroUseCaseProvider)(
    habits: habits,
    completions: comps,
    reflections: reflections,
    timelineItems: timeline,
  );
});
