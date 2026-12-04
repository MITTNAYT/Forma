import 'package:flutter/foundation.dart';
import 'package:uuid/uuid.dart';
import 'enums.dart';
import 'habit.dart';
import 'timeline_item.dart';

@immutable
class HabitCompletion {
  HabitCompletion({
    String? id,
    required this.habitId,
    required this.date,
    int? completedAt,
    int? updatedAt,
    this.syncStatus = SyncStatus.synced,
  })  : id = id ?? const Uuid().v4(),
        completedAt = completedAt ?? DateTime.now().millisecondsSinceEpoch,
        updatedAt = updatedAt ?? DateTime.now().millisecondsSinceEpoch;

  final String id;
  final String habitId;
  final String date; // YYYY-MM-DD
  final int completedAt;
  final int updatedAt;
  final SyncStatus syncStatus;

  Map<String, dynamic> toJson() => {
        'id': id,
        'habitId': habitId,
        'date': date,
        'completedAt': completedAt,
        'updatedAt': updatedAt,
      };

  factory HabitCompletion.fromJson(Map<String, dynamic> json) => HabitCompletion(
        id: json['id'] as String?,
        habitId: json['habitId'] as String? ?? '',
        date: json['date'] as String? ?? '',
        completedAt: (json['completedAt'] as num?)?.toInt(),
        updatedAt: (json['updatedAt'] as num?)?.toInt(),
      );
}

@immutable
class DailyReflection {
  DailyReflection({
    required this.date,
    this.keystoneIntentions = const [],
    this.gratitudeNote = '',
    this.mindfulnessScore = 5,
    this.energyLevel = EnergyLevel.medium,
    this.isMorningCompleted = false,
    this.isEveningCompleted = false,
    int? updatedAt,
  }) : updatedAt = updatedAt ?? DateTime.now().millisecondsSinceEpoch;

  final String date;
  final List<String> keystoneIntentions;
  final String gratitudeNote;
  final int mindfulnessScore;
  final EnergyLevel energyLevel;
  final bool isMorningCompleted;
  final bool isEveningCompleted;
  final int updatedAt;

  DailyReflection copyWith({
    String? date,
    List<String>? keystoneIntentions,
    String? gratitudeNote,
    int? mindfulnessScore,
    EnergyLevel? energyLevel,
    bool? isMorningCompleted,
    bool? isEveningCompleted,
  }) {
    return DailyReflection(
      date: date ?? this.date,
      keystoneIntentions: keystoneIntentions ?? this.keystoneIntentions,
      gratitudeNote: gratitudeNote ?? this.gratitudeNote,
      mindfulnessScore: mindfulnessScore ?? this.mindfulnessScore,
      energyLevel: energyLevel ?? this.energyLevel,
      isMorningCompleted: isMorningCompleted ?? this.isMorningCompleted,
      isEveningCompleted: isEveningCompleted ?? this.isEveningCompleted,
      updatedAt: DateTime.now().millisecondsSinceEpoch,
    );
  }

  Map<String, dynamic> toJson() => {
        'date': date,
        'keystoneIntentions': keystoneIntentions,
        'gratitudeNote': gratitudeNote,
        'mindfulnessScore': mindfulnessScore,
        'energyLevel': energyLevel.name,
        'isMorningCompleted': isMorningCompleted,
        'isEveningCompleted': isEveningCompleted,
        'updatedAt': updatedAt,
      };

  factory DailyReflection.fromJson(Map<String, dynamic> json) => DailyReflection(
        date: json['date'] as String? ?? '',
        keystoneIntentions: ((json['keystoneIntentions'] as List<dynamic>?) ?? [])
            .map((e) => e.toString())
            .toList(),
        gratitudeNote: json['gratitudeNote'] as String? ?? '',
        mindfulnessScore: (json['mindfulnessScore'] as num?)?.toInt() ?? 5,
        energyLevel: EnergyLevel.fromName(json['energyLevel'] as String?),
        isMorningCompleted: json['isMorningCompleted'] as bool? ?? false,
        isEveningCompleted: json['isEveningCompleted'] as bool? ?? false,
        updatedAt: (json['updatedAt'] as num?)?.toInt(),
      );
}

sealed class TodayScheduleItem {
  const TodayScheduleItem();
  String get id;
  String get sortKey;
  bool get isCompleted;
  String get title;
  String get icon;
}

@immutable
class TodayHabitScheduleItem extends TodayScheduleItem {
  const TodayHabitScheduleItem({
    required this.habit,
    required this.isDoneToday,
    required this.currentStreak,
    this.completionId,
    this.isSkippedToday = false,
  });

  final Habit habit;
  final bool isDoneToday;
  final int currentStreak;
  final String? completionId;
  final bool isSkippedToday;

  @override
  String get id => 'habit_${habit.id}';

  @override
  String get sortKey => switch (habit.timeOfDay) {
        TimeOfDaySlot.morning => '08:00_habit',
        TimeOfDaySlot.afternoon => '13:00_habit',
        TimeOfDaySlot.evening => '19:00_habit',
        TimeOfDaySlot.anytime => '23:59_habit',
      };

  @override
  bool get isCompleted => isDoneToday;

  @override
  String get title => habit.name;

  @override
  String get icon => habit.icon;
}

@immutable
class TodayTimelineBlockItem extends TodayScheduleItem {
  const TodayTimelineBlockItem({required this.item});

  final TimelineItem item;

  @override
  String get id => 'timeline_${item.id}';

  @override
  String get sortKey => item.startTime ?? '23:58_task';

  @override
  bool get isCompleted => item.completed;

  @override
  String get title => item.title;

  @override
  String get icon => item.icon;
}

@immutable
class DaySchedule {
  const DaySchedule({
    required this.date,
    required this.items,
    required this.totalHabitsCount,
    required this.completedHabitsCount,
    required this.totalTasksCount,
    required this.completedTasksCount,
  });

  final String date;
  final List<TodayScheduleItem> items;
  final int totalHabitsCount;
  final int completedHabitsCount;
  final int totalTasksCount;
  final int completedTasksCount;

  double get progress {
    final total = totalHabitsCount + totalTasksCount;
    if (total == 0) return 0.0;
    return (completedHabitsCount + completedTasksCount) / total;
  }
}
