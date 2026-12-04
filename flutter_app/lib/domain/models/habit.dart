import 'package:flutter/foundation.dart';
import 'package:uuid/uuid.dart';
import '../../core/utils/date_utils.dart';
import 'enums.dart';
import 'subtask.dart';

@immutable
class Habit {
  Habit({
    String? id,
    required this.name,
    this.icon = 'target',
    this.colorTag = '#2E6325',
    this.timeOfDay = TimeOfDaySlot.anytime,
    this.energyLevel = EnergyLevel.medium,
    this.repeatDays = const {1, 2, 3, 4, 5, 6, 7},
    int? createdAt,
    this.archived = false,
    this.reminderTimeMinutes,
    int? updatedAt,
    this.syncStatus = SyncStatus.synced,
    this.stackedAfterHabitId,
    this.stackedCueText,
    this.isWintering = false,
    this.startDate,
    this.endDate,
    this.isIndefinite = true,
    this.subtasks = const [],
    this.isNegative = false,
    this.quitTimestamp,
    this.urgesDeflected = 0,
  })  : id = id ?? const Uuid().v4(),
        createdAt = createdAt ?? DateTime.now().millisecondsSinceEpoch,
        updatedAt = updatedAt ?? DateTime.now().millisecondsSinceEpoch;

  final String id;
  final String name;
  final String icon;
  final String colorTag;
  final TimeOfDaySlot timeOfDay;
  final EnergyLevel energyLevel;
  final Set<int> repeatDays;
  final int createdAt;
  final bool archived;
  final int? reminderTimeMinutes;
  final int updatedAt;
  final SyncStatus syncStatus;
  final String? stackedAfterHabitId;
  final String? stackedCueText;
  final bool isWintering;
  final String? startDate;
  final String? endDate;
  final bool isIndefinite;
  final List<Subtask> subtasks;
  final bool isNegative;
  final int? quitTimestamp;
  final int urgesDeflected;

  int get cleanElapsedMillis {
    final start = quitTimestamp ?? createdAt;
    return (DateTime.now().millisecondsSinceEpoch - start).clamp(0, 1 << 62);
  }

  int get cleanDaysCount => cleanElapsedMillis ~/ (1000 * 60 * 60 * 24);
  int get cleanHoursCount => cleanElapsedMillis ~/ (1000 * 60 * 60);

  DateTime get effectiveStartLocalDate {
    final parsed = FormaDateUtils.tryParseIso(startDate);
    if (parsed != null) return parsed;
    final dt = DateTime.fromMillisecondsSinceEpoch(createdAt);
    return DateTime(dt.year, dt.month, dt.day);
  }

  bool isScheduledOnDate(DateTime date) {
    if (archived) return false;
    final normalized = FormaDateUtils.dateOnly(date);
    final start = effectiveStartLocalDate;
    if (normalized.isBefore(start)) return false;
    final end = FormaDateUtils.tryParseIso(endDate);
    if (end != null && normalized.isAfter(end)) return false;
    final dow = normalized.weekday; // 1=Mon..7=Sun
    return repeatDays.isEmpty || repeatDays.contains(dow);
  }

  Habit copyWith({
    String? id,
    String? name,
    String? icon,
    String? colorTag,
    TimeOfDaySlot? timeOfDay,
    EnergyLevel? energyLevel,
    Set<int>? repeatDays,
    int? createdAt,
    bool? archived,
    int? reminderTimeMinutes,
    bool clearReminder = false,
    int? updatedAt,
    SyncStatus? syncStatus,
    String? stackedAfterHabitId,
    String? stackedCueText,
    bool? isWintering,
    String? startDate,
    String? endDate,
    bool? isIndefinite,
    List<Subtask>? subtasks,
    bool? isNegative,
    int? quitTimestamp,
    int? urgesDeflected,
  }) {
    return Habit(
      id: id ?? this.id,
      name: name ?? this.name,
      icon: icon ?? this.icon,
      colorTag: colorTag ?? this.colorTag,
      timeOfDay: timeOfDay ?? this.timeOfDay,
      energyLevel: energyLevel ?? this.energyLevel,
      repeatDays: repeatDays ?? this.repeatDays,
      createdAt: createdAt ?? this.createdAt,
      archived: archived ?? this.archived,
      reminderTimeMinutes: clearReminder
          ? null
          : (reminderTimeMinutes ?? this.reminderTimeMinutes),
      updatedAt: updatedAt ?? DateTime.now().millisecondsSinceEpoch,
      syncStatus: syncStatus ?? this.syncStatus,
      stackedAfterHabitId: stackedAfterHabitId ?? this.stackedAfterHabitId,
      stackedCueText: stackedCueText ?? this.stackedCueText,
      isWintering: isWintering ?? this.isWintering,
      startDate: startDate ?? this.startDate,
      endDate: endDate ?? this.endDate,
      isIndefinite: isIndefinite ?? this.isIndefinite,
      subtasks: subtasks ?? this.subtasks,
      isNegative: isNegative ?? this.isNegative,
      quitTimestamp: quitTimestamp ?? this.quitTimestamp,
      urgesDeflected: urgesDeflected ?? this.urgesDeflected,
    );
  }

  Map<String, dynamic> toJson() => {
        'id': id,
        'name': name,
        'icon': icon,
        'colorTag': colorTag,
        'timeOfDay': timeOfDay.name,
        'energyLevel': energyLevel.name,
        'repeatDays': repeatDays.toList(),
        'createdAt': createdAt,
        'archived': archived,
        'reminderTimeMinutes': reminderTimeMinutes,
        'updatedAt': updatedAt,
        'stackedAfterHabitId': stackedAfterHabitId,
        'stackedCueText': stackedCueText,
        'isWintering': isWintering,
        'startDate': startDate,
        'endDate': endDate,
        'isIndefinite': isIndefinite,
        'subtasks': subtasks.map((e) => e.toJson()).toList(),
        'isNegative': isNegative,
        'quitTimestamp': quitTimestamp,
        'urgesDeflected': urgesDeflected,
      };

  factory Habit.fromJson(Map<String, dynamic> json) {
    final daysRaw = (json['repeatDays'] as List<dynamic>?) ?? [1, 2, 3, 4, 5, 6, 7];
    final subtasksRaw = (json['subtasks'] as List<dynamic>?) ?? [];
    return Habit(
      id: json['id'] as String?,
      name: json['name'] as String? ?? '',
      icon: json['icon'] as String? ?? 'target',
      colorTag: json['colorTag'] as String? ?? '#2E6325',
      timeOfDay: TimeOfDaySlot.fromName(json['timeOfDay'] as String?),
      energyLevel: EnergyLevel.fromName(json['energyLevel'] as String?),
      repeatDays: daysRaw.map((e) => (e as num).toInt()).toSet(),
      createdAt: (json['createdAt'] as num?)?.toInt(),
      archived: json['archived'] as bool? ?? false,
      reminderTimeMinutes: (json['reminderTimeMinutes'] as num?)?.toInt(),
      updatedAt: (json['updatedAt'] as num?)?.toInt(),
      stackedAfterHabitId: json['stackedAfterHabitId'] as String?,
      stackedCueText: json['stackedCueText'] as String?,
      isWintering: json['isWintering'] as bool? ?? false,
      startDate: json['startDate'] as String?,
      endDate: json['endDate'] as String?,
      isIndefinite: json['isIndefinite'] as bool? ?? true,
      subtasks: subtasksRaw
          .map((e) => Subtask.fromJson(Map<String, dynamic>.from(e as Map)))
          .toList(),
      isNegative: json['isNegative'] as bool? ?? false,
      quitTimestamp: (json['quitTimestamp'] as num?)?.toInt(),
      urgesDeflected: (json['urgesDeflected'] as num?)?.toInt() ?? 0,
    );
  }
}
