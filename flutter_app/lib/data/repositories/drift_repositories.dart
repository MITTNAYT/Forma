import 'dart:async';
import 'dart:convert';
import 'package:drift/drift.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:uuid/uuid.dart';
import '../../core/designsystem/forma_colors.dart';
import '../../core/utils/date_utils.dart';
import '../../domain/models/enums.dart';
import '../../domain/models/habit.dart';
import '../../domain/models/schedule_and_reflection.dart';
import '../../domain/models/stats_and_social.dart';
import '../../domain/models/subtask.dart';
import '../../domain/models/timeline_item.dart';
import '../../domain/repositories/repositories.dart';
import '../local/forma_database.dart';

class DriftHabitRepository implements HabitRepository {
  DriftHabitRepository(this._db);
  final FormaDatabase _db;

  Habit _toDomain(HabitRow r) {
    final repeatList = (jsonDecode(r.repeatDaysJson) as List<dynamic>)
        .map((e) => (e as num).toInt())
        .toSet();
    final subtasksList = (jsonDecode(r.subtasksJson) as List<dynamic>)
        .map((e) => Subtask.fromJson(Map<String, dynamic>.from(e as Map)))
        .toList();
    return Habit(
      id: r.id,
      name: r.name,
      icon: r.icon,
      colorTag: r.colorTag,
      timeOfDay: TimeOfDaySlot.fromName(r.timeOfDay),
      energyLevel: EnergyLevel.fromName(r.energyLevel),
      repeatDays: repeatList,
      createdAt: r.createdAt,
      archived: r.archived,
      reminderTimeMinutes: r.reminderTimeMinutes,
      updatedAt: r.updatedAt,
      stackedAfterHabitId: r.stackedAfterHabitId,
      stackedCueText: r.stackedCueText,
      isWintering: r.isWintering,
      startDate: r.startDate,
      endDate: r.endDate,
      isIndefinite: r.isIndefinite,
      subtasks: subtasksList,
      isNegative: r.isNegative,
      quitTimestamp: r.quitTimestamp,
      urgesDeflected: r.urgesDeflected,
    );
  }

  HabitsTableCompanion _toCompanion(Habit h) => HabitsTableCompanion(
        id: Value(h.id),
        name: Value(h.name),
        icon: Value(h.icon),
        colorTag: Value(h.colorTag),
        timeOfDay: Value(h.timeOfDay.name),
        energyLevel: Value(h.energyLevel.name),
        repeatDaysJson: Value(jsonEncode(h.repeatDays.toList())),
        createdAt: Value(h.createdAt),
        archived: Value(h.archived),
        reminderTimeMinutes: Value(h.reminderTimeMinutes),
        updatedAt: Value(h.updatedAt),
        stackedAfterHabitId: Value(h.stackedAfterHabitId),
        stackedCueText: Value(h.stackedCueText),
        isWintering: Value(h.isWintering),
        startDate: Value(h.startDate),
        endDate: Value(h.endDate),
        isIndefinite: Value(h.isIndefinite),
        subtasksJson: Value(jsonEncode(h.subtasks.map((s) => s.toJson()).toList())),
        isNegative: Value(h.isNegative),
        quitTimestamp: Value(h.quitTimestamp),
        urgesDeflected: Value(h.urgesDeflected),
      );

  @override
  Stream<List<Habit>> watchAllHabits({bool includeArchived = false}) {
    final query = _db.select(_db.habitsTable);
    if (!includeArchived) {
      query.where((t) => t.archived.equals(false));
    }
    query.orderBy([(t) => OrderingTerm(expression: t.createdAt)]);
    return query.watch().map((rows) => rows.map(_toDomain).toList());
  }

  @override
  Stream<Habit?> watchHabitById(String id) {
    return (_db.select(_db.habitsTable)..where((t) => t.id.equals(id)))
        .watchSingleOrNull()
        .map((r) => r == null ? null : _toDomain(r));
  }

  @override
  Future<void> upsertHabit(Habit habit) async {
    await _db.into(_db.habitsTable).insertOnConflictUpdate(_toCompanion(habit));
  }

  @override
  Future<void> deleteHabit(String id) async {
    await (_db.delete(_db.habitsTable)..where((t) => t.id.equals(id))).go();
    await (_db.delete(_db.habitCompletionsTable)..where((t) => t.habitId.equals(id)))
        .go();
  }

  @override
  Stream<List<HabitCompletion>> watchAllCompletions() {
    return _db.select(_db.habitCompletionsTable).watch().map(
          (rows) => rows
              .map(
                (r) => HabitCompletion(
                  id: r.id,
                  habitId: r.habitId,
                  date: r.date,
                  completedAt: r.completedAt,
                  updatedAt: r.updatedAt,
                ),
              )
              .toList(),
        );
  }

  @override
  Stream<List<HabitCompletion>> watchCompletionsForDate(String dateIso) {
    return (_db.select(_db.habitCompletionsTable)
          ..where((t) => t.date.equals(dateIso)))
        .watch()
        .map(
          (rows) => rows
              .map(
                (r) => HabitCompletion(
                  id: r.id,
                  habitId: r.habitId,
                  date: r.date,
                  completedAt: r.completedAt,
                  updatedAt: r.updatedAt,
                ),
              )
              .toList(),
        );
  }

  @override
  Future<void> toggleCompletion(
    String habitId,
    String dateIso,
    bool currentlyCompleted,
  ) async {
    if (currentlyCompleted) {
      await (_db.delete(_db.habitCompletionsTable)
            ..where((t) => t.habitId.equals(habitId) & t.date.equals(dateIso)))
          .go();
    } else {
      final now = DateTime.now().millisecondsSinceEpoch;
      await _db.into(_db.habitCompletionsTable).insertOnConflictUpdate(
            HabitCompletionsTableCompanion(
              id: Value(const Uuid().v4()),
              habitId: Value(habitId),
              date: Value(dateIso),
              completedAt: Value(now),
              updatedAt: Value(now),
            ),
          );
    }
  }
}

class DriftTimelineRepository implements TimelineRepository {
  DriftTimelineRepository(this._db);
  final FormaDatabase _db;

  TimelineItem _toDomain(TimelineItemRow r) {
    final repeatList = (jsonDecode(r.repeatDaysJson) as List<dynamic>)
        .map((e) => (e as num).toInt())
        .toSet();
    final subtasksList = (jsonDecode(r.subtasksJson) as List<dynamic>)
        .map((e) => Subtask.fromJson(Map<String, dynamic>.from(e as Map)))
        .toList();
    return TimelineItem(
      id: r.id,
      title: r.title,
      date: r.date,
      startTime: r.startTime,
      endTime: r.endTime,
      icon: r.icon,
      colorTag: r.colorTag,
      notes: r.notes,
      subtasks: subtasksList,
      isRecurring: r.isRecurring,
      repeatDays: repeatList,
      reminderMinutesBefore: r.reminderMinutesBefore,
      completed: r.completed,
      updatedAt: r.updatedAt,
    );
  }

  TimelineItemsTableCompanion _toCompanion(TimelineItem item) =>
      TimelineItemsTableCompanion(
        id: Value(item.id),
        title: Value(item.title),
        date: Value(item.date),
        startTime: Value(item.startTime),
        endTime: Value(item.endTime),
        icon: Value(item.icon),
        colorTag: Value(item.colorTag),
        notes: Value(item.notes),
        subtasksJson: Value(jsonEncode(item.subtasks.map((s) => s.toJson()).toList())),
        isRecurring: Value(item.isRecurring),
        repeatDaysJson: Value(jsonEncode(item.repeatDays.toList())),
        reminderMinutesBefore: Value(item.reminderMinutesBefore),
        completed: Value(item.completed),
        updatedAt: Value(item.updatedAt),
      );

  @override
  Stream<List<TimelineItem>> watchAllItems() {
    return _db
        .select(_db.timelineItemsTable)
        .watch()
        .map((rows) => rows.map(_toDomain).toList());
  }

  @override
  Stream<List<TimelineItem>> watchItemsForDate(String dateIso) {
    return (_db.select(_db.timelineItemsTable)
          ..where((t) => t.date.equals(dateIso)))
        .watch()
        .map((rows) => rows.map(_toDomain).toList());
  }

  @override
  Stream<List<TimelineItem>> watchInboxItems() {
    return (_db.select(_db.timelineItemsTable)
          ..where((t) => t.date.equals('INBOX') | t.date.equals('')))
        .watch()
        .map((rows) => rows.map(_toDomain).toList());
  }

  @override
  Future<TimelineItem?> getById(String id) async {
    final row = await (_db.select(_db.timelineItemsTable)
          ..where((t) => t.id.equals(id)))
        .getSingleOrNull();
    return row == null ? null : _toDomain(row);
  }

  @override
  Future<void> upsertItem(TimelineItem item) async {
    await _db
        .into(_db.timelineItemsTable)
        .insertOnConflictUpdate(_toCompanion(item));
  }

  @override
  Future<void> deleteItem(String id) async {
    await (_db.delete(_db.timelineItemsTable)..where((t) => t.id.equals(id)))
        .go();
  }

  @override
  Future<void> toggleCompletion(String id, bool completed) async {
    await (_db.update(_db.timelineItemsTable)..where((t) => t.id.equals(id)))
        .write(
      TimelineItemsTableCompanion(
        completed: Value(completed),
        updatedAt: Value(DateTime.now().millisecondsSinceEpoch),
      ),
    );
  }
}

class DriftDailyReflectionRepository implements DailyReflectionRepository {
  DriftDailyReflectionRepository(this._db);
  final FormaDatabase _db;

  DailyReflection _toDomain(DailyReflectionRow r) => DailyReflection(
        date: r.date,
        keystoneIntentions:
            (jsonDecode(r.keystoneIntentionsJson) as List<dynamic>)
                .map((e) => e.toString())
                .toList(),
        gratitudeNote: r.gratitudeNote,
        mindfulnessScore: r.mindfulnessScore,
        energyLevel: EnergyLevel.fromName(r.energyLevel),
        isMorningCompleted: r.isMorningCompleted,
        isEveningCompleted: r.isEveningCompleted,
        updatedAt: r.updatedAt,
      );

  @override
  Stream<List<DailyReflection>> watchRecentReflections() {
    return (_db.select(_db.dailyReflectionsTable)
          ..orderBy([(t) => OrderingTerm.desc(t.date)])
          ..limit(30))
        .watch()
        .map((rows) => rows.map(_toDomain).toList());
  }

  @override
  Stream<DailyReflection?> watchReflectionForDate(String dateIso) {
    return (_db.select(_db.dailyReflectionsTable)
          ..where((t) => t.date.equals(dateIso)))
        .watchSingleOrNull()
        .map((r) => r == null ? null : _toDomain(r));
  }

  @override
  Future<DailyReflection?> getReflectionDirect(String dateIso) async {
    final r = await (_db.select(_db.dailyReflectionsTable)
          ..where((t) => t.date.equals(dateIso)))
        .getSingleOrNull();
    return r == null ? null : _toDomain(r);
  }

  @override
  Future<void> saveReflection(DailyReflection reflection) async {
    await _db.into(_db.dailyReflectionsTable).insertOnConflictUpdate(
          DailyReflectionsTableCompanion(
            date: Value(reflection.date),
            keystoneIntentionsJson: Value(jsonEncode(reflection.keystoneIntentions)),
            gratitudeNote: Value(reflection.gratitudeNote),
            mindfulnessScore: Value(reflection.mindfulnessScore),
            energyLevel: Value(reflection.energyLevel.name),
            isMorningCompleted: Value(reflection.isMorningCompleted),
            isEveningCompleted: Value(reflection.isEveningCompleted),
            updatedAt: Value(reflection.updatedAt),
          ),
        );
  }
}

class DriftFocusTrackerRepository implements FocusTrackerRepository {
  DriftFocusTrackerRepository(this._db);
  final FormaDatabase _db;

  @override
  Stream<int> watchFocusTimeForTask(String itemId) {
    return (_db.select(_db.focusSessionsTable)
          ..where((t) => t.itemId.equals(itemId)))
        .watch()
        .map((rows) => rows.fold<int>(0, (sum, r) => sum + r.secondsSpent));
  }

  @override
  Stream<int> watchTotalFocusTimeForDate(String dateIso) {
    return (_db.select(_db.focusSessionsTable)
          ..where((t) => t.dateIso.equals(dateIso)))
        .watch()
        .map((rows) => rows.fold<int>(0, (sum, r) => sum + r.secondsSpent));
  }

  @override
  Stream<Map<String, int>> watchDailyFocusSecondsForDates(List<String> dates) {
    return _db.select(_db.focusSessionsTable).watch().map((rows) {
      final result = {for (final d in dates) d: 0};
      for (final r in rows) {
        if (result.containsKey(r.dateIso)) {
          result[r.dateIso] = (result[r.dateIso] ?? 0) + r.secondsSpent;
        }
      }
      return result;
    });
  }

  @override
  Stream<FocusTimeStats> watchFocusTimeStats() {
    return _db.select(_db.focusSessionsTable).watch().map((rows) {
      final today = FormaDateUtils.today();
      final monday = today.subtract(Duration(days: today.weekday - 1));
      final monthStart = DateTime(today.year, today.month, 1);

      var weekSec = 0;
      var monthSec = 0;
      var allTimeSec = 0;

      final byItem = <String, ({String title, bool isHabit, int sec})>{};

      for (final r in rows) {
        allTimeSec += r.secondsSpent;
        final d = FormaDateUtils.tryParseIso(r.dateIso);
        if (d != null && !d.isAfter(today)) {
          if (!d.isBefore(monday)) weekSec += r.secondsSpent;
          if (!d.isBefore(monthStart)) monthSec += r.secondsSpent;
        }
        final prev = byItem[r.itemId];
        byItem[r.itemId] = (
          title: r.itemTitle,
          isHabit: r.isHabit,
          sec: (prev?.sec ?? 0) + r.secondsSpent,
        );
      }

      final topItems = byItem.entries
          .map(
            (e) => FocusItemSummary(
              itemId: e.key,
              title: e.value.title,
              totalMinutes: (e.value.sec / 60).round().clamp(1, 100000),
              isHabit: e.value.isHabit,
            ),
          )
          .toList()
        ..sort((a, b) => b.totalMinutes.compareTo(a.totalMinutes));

      return FocusTimeStats(
        thisWeekMinutes: weekSec ~/ 60,
        thisMonthMinutes: monthSec ~/ 60,
        allTimeMinutes: allTimeSec ~/ 60,
        topFocusedItems: topItems,
      );
    });
  }

  @override
  Future<void> recordFocusSession({
    required String itemId,
    required String itemTitle,
    required int secondsSpent,
    required bool isHabit,
    required String dateIso,
  }) async {
    if (secondsSpent <= 0) return;
    await _db.into(_db.focusSessionsTable).insert(
          FocusSessionsTableCompanion(
            id: Value(const Uuid().v4()),
            itemId: Value(itemId),
            itemTitle: Value(itemTitle),
            secondsSpent: Value(secondsSpent),
            isHabit: Value(isHabit),
            dateIso: Value(dateIso),
            recordedAt: Value(DateTime.now().millisecondsSinceEpoch),
          ),
        );
  }
}

class LocalUserPreferencesRepository implements UserPreferencesRepository {
  LocalUserPreferencesRepository(this._db, this._prefs) {
    _refreshPrefsStream();
  }

  final FormaDatabase _db;
  final SharedPreferences _prefs;
  final StreamController<SharedPreferences> _controller =
      StreamController<SharedPreferences>.broadcast();

  void _refreshPrefsStream() {
    if (!_controller.isClosed) _controller.add(_prefs);
  }

  Stream<T> _watchKey<T>(T Function(SharedPreferences) reader) async* {
    yield reader(_prefs);
    await for (final p in _controller.stream) {
      yield reader(p);
    }
  }

  @override
  Stream<String> watchUserName() =>
      _watchKey((p) => p.getString('user_name') ?? '');

  @override
  Stream<String> watchUserHeadline() =>
      _watchKey((p) => p.getString('user_headline') ?? 'Architect of Daily Flow');

  @override
  Stream<PaletteFamily> watchPaletteFamily() =>
      _watchKey((p) => PaletteFamily.fromName(p.getString('palette_family')));

  @override
  Stream<DarkModeOption> watchDarkModeOption() =>
      _watchKey((p) => DarkModeOption.fromName(p.getString('dark_mode_option')));

  @override
  Stream<bool> watchNotificationsEnabled() =>
      _watchKey((p) => p.getBool('notifications_enabled') ?? true);

  @override
  Stream<bool> watchOnboardingCompleted() =>
      _watchKey((p) => p.getBool('onboarding_completed') ?? false);

  @override
  Stream<bool> watchBiometricLockEnabled() =>
      _watchKey((p) => p.getBool('biometric_lock_enabled') ?? false);

  @override
  Stream<LockTimeout> watchLockTimeout() =>
      _watchKey((p) => LockTimeout.fromName(p.getString('lock_timeout')));

  @override
  Stream<bool> watchPrivacyMaskingEnabled() =>
      _watchKey((p) => p.getBool('privacy_masking_enabled') ?? false);

  @override
  Stream<Map<String, Set<String>>> watchAllSkippedHabits() {
    return _db.select(_db.skippedHabitsTable).watch().map((rows) {
      final result = <String, Set<String>>{};
      for (final r in rows) {
        result.putIfAbsent(r.dateIso, () => <String>{}).add(r.habitId);
      }
      return result;
    });
  }

  @override
  Future<void> setUserName(String name) async {
    await _prefs.setString('user_name', name);
    _refreshPrefsStream();
  }

  @override
  Future<void> setUserHeadline(String headline) async {
    await _prefs.setString('user_headline', headline);
    _refreshPrefsStream();
  }

  @override
  Future<void> setPaletteFamily(PaletteFamily family) async {
    await _prefs.setString('palette_family', family.name);
    _refreshPrefsStream();
  }

  @override
  Future<void> setDarkModeOption(DarkModeOption option) async {
    await _prefs.setString('dark_mode_option', option.name);
    _refreshPrefsStream();
  }

  @override
  Future<void> setNotificationsEnabled(bool enabled) async {
    await _prefs.setBool('notifications_enabled', enabled);
    _refreshPrefsStream();
  }

  @override
  Future<void> setOnboardingCompleted(bool completed) async {
    await _prefs.setBool('onboarding_completed', completed);
    _refreshPrefsStream();
  }

  @override
  Future<void> setBiometricLockEnabled(bool enabled) async {
    await _prefs.setBool('biometric_lock_enabled', enabled);
    _refreshPrefsStream();
  }

  @override
  Future<void> setLockTimeout(LockTimeout timeout) async {
    await _prefs.setString('lock_timeout', timeout.name);
    _refreshPrefsStream();
  }

  @override
  Future<void> setPrivacyMaskingEnabled(bool enabled) async {
    await _prefs.setBool('privacy_masking_enabled', enabled);
    _refreshPrefsStream();
  }

  @override
  Future<void> skipHabit(String dateIso, String habitId) async {
    await _db.into(_db.skippedHabitsTable).insertOnConflictUpdate(
          SkippedHabitsTableCompanion(
            dateIso: Value(dateIso),
            habitId: Value(habitId),
          ),
        );
  }

  @override
  Future<void> unskipHabit(String dateIso, String habitId) async {
    await (_db.delete(_db.skippedHabitsTable)
          ..where((t) => t.dateIso.equals(dateIso) & t.habitId.equals(habitId)))
        .go();
  }
}

// Circles, Mock Billing, and Mock Auth removed to keep Forma clean, local-first, and distraction-free.
