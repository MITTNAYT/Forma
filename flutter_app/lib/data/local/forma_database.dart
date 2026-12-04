import 'dart:io';
import 'package:drift/drift.dart';
import 'package:drift/native.dart';
import 'package:path/path.dart' as p;
import 'package:path_provider/path_provider.dart';

part 'forma_database.g.dart';

@DataClassName('HabitRow')
class HabitsTable extends Table {
  TextColumn get id => text()();
  TextColumn get name => text()();
  TextColumn get icon => text().withDefault(const Constant('target'))();
  TextColumn get colorTag => text().withDefault(const Constant('#2E6325'))();
  TextColumn get timeOfDay => text().withDefault(const Constant('anytime'))();
  TextColumn get energyLevel => text().withDefault(const Constant('medium'))();
  TextColumn get repeatDaysJson =>
      text().withDefault(const Constant('[1,2,3,4,5,6,7]'))();
  IntColumn get createdAt => integer()();
  BoolColumn get archived => boolean().withDefault(const Constant(false))();
  IntColumn get reminderTimeMinutes => integer().nullable()();
  IntColumn get updatedAt => integer()();
  TextColumn get stackedAfterHabitId => text().nullable()();
  TextColumn get stackedCueText => text().nullable()();
  BoolColumn get isWintering => boolean().withDefault(const Constant(false))();
  TextColumn get startDate => text().nullable()();
  TextColumn get endDate => text().nullable()();
  BoolColumn get isIndefinite => boolean().withDefault(const Constant(true))();
  TextColumn get subtasksJson => text().withDefault(const Constant('[]'))();
  BoolColumn get isNegative => boolean().withDefault(const Constant(false))();
  IntColumn get quitTimestamp => integer().nullable()();
  IntColumn get urgesDeflected => integer().withDefault(const Constant(0))();

  @override
  Set<Column> get primaryKey => {id};
}

@DataClassName('TimelineItemRow')
class TimelineItemsTable extends Table {
  TextColumn get id => text()();
  TextColumn get title => text()();
  TextColumn get date => text()();
  TextColumn get startTime => text().nullable()();
  TextColumn get endTime => text().nullable()();
  TextColumn get icon => text().withDefault(const Constant('pin'))();
  TextColumn get colorTag => text().withDefault(const Constant('#2E6325'))();
  TextColumn get notes => text().withDefault(const Constant(''))();
  TextColumn get subtasksJson => text().withDefault(const Constant('[]'))();
  BoolColumn get isRecurring => boolean().withDefault(const Constant(false))();
  TextColumn get repeatDaysJson =>
      text().withDefault(const Constant('[1,2,3,4,5,6,7]'))();
  IntColumn get reminderMinutesBefore => integer().nullable()();
  BoolColumn get completed => boolean().withDefault(const Constant(false))();
  IntColumn get updatedAt => integer()();

  @override
  Set<Column> get primaryKey => {id};
}

@DataClassName('HabitCompletionRow')
class HabitCompletionsTable extends Table {
  TextColumn get id => text()();
  TextColumn get habitId => text()();
  TextColumn get date => text()();
  IntColumn get completedAt => integer()();
  IntColumn get updatedAt => integer()();

  @override
  Set<Column> get primaryKey => {id};
}

@DataClassName('DailyReflectionRow')
class DailyReflectionsTable extends Table {
  TextColumn get date => text()();
  TextColumn get keystoneIntentionsJson =>
      text().withDefault(const Constant('[]'))();
  TextColumn get gratitudeNote => text().withDefault(const Constant(''))();
  IntColumn get mindfulnessScore => integer().withDefault(const Constant(5))();
  TextColumn get energyLevel => text().withDefault(const Constant('medium'))();
  BoolColumn get isMorningCompleted =>
      boolean().withDefault(const Constant(false))();
  BoolColumn get isEveningCompleted =>
      boolean().withDefault(const Constant(false))();
  IntColumn get updatedAt => integer()();

  @override
  Set<Column> get primaryKey => {date};
}

@DataClassName('FocusSessionRow')
class FocusSessionsTable extends Table {
  TextColumn get id => text()();
  TextColumn get itemId => text()();
  TextColumn get itemTitle => text()();
  IntColumn get secondsSpent => integer()();
  BoolColumn get isHabit => boolean().withDefault(const Constant(false))();
  TextColumn get dateIso => text()();
  IntColumn get recordedAt => integer()();

  @override
  Set<Column> get primaryKey => {id};
}

@DataClassName('SkippedHabitRow')
class SkippedHabitsTable extends Table {
  TextColumn get dateIso => text()();
  TextColumn get habitId => text()();

  @override
  Set<Column> get primaryKey => {dateIso, habitId};
}

@DriftDatabase(tables: [
  HabitsTable,
  TimelineItemsTable,
  HabitCompletionsTable,
  DailyReflectionsTable,
  FocusSessionsTable,
  SkippedHabitsTable,
])
class FormaDatabase extends _$FormaDatabase {
  FormaDatabase([QueryExecutor? executor])
      : super(executor ?? _openConnection());

  @override
  int get schemaVersion => 1;

  static LazyDatabase _openConnection() {
    return LazyDatabase(() async {
      final dbFolder = await getApplicationDocumentsDirectory();
      final file = File(p.join(dbFolder.path, 'forma_sanctuary.sqlite'));
      return NativeDatabase.createInBackground(file);
    });
  }
}
