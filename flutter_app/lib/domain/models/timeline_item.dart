import 'package:flutter/foundation.dart';
import 'package:uuid/uuid.dart';
import 'enums.dart';
import 'subtask.dart';

@immutable
class TimelineItem {
  TimelineItem({
    String? id,
    required this.title,
    required this.date,
    this.startTime,
    this.endTime,
    this.icon = 'pin',
    this.colorTag = '#2E6325',
    this.notes = '',
    this.subtasks = const [],
    this.isRecurring = false,
    this.repeatDays = const {1, 2, 3, 4, 5, 6, 7},
    this.reminderMinutesBefore,
    this.completed = false,
    int? updatedAt,
    this.syncStatus = SyncStatus.synced,
  })  : id = id ?? const Uuid().v4(),
        updatedAt = updatedAt ?? DateTime.now().millisecondsSinceEpoch;

  final String id;
  final String title;
  final String date; // YYYY-MM-DD (or 'INBOX' / unassigned)
  final String? startTime; // HH:mm
  final String? endTime; // HH:mm
  final String icon;
  final String colorTag;
  final String notes;
  final List<Subtask> subtasks;
  final bool isRecurring;
  final Set<int> repeatDays;
  final int? reminderMinutesBefore;
  final bool completed;
  final int updatedAt;
  final SyncStatus syncStatus;

  bool get isInbox => date == 'INBOX' || (startTime == null && date.isEmpty);

  int durationMinutesOrDefault([int fallback = 25]) {
    if (startTime == null || endTime == null) return fallback;
    try {
      final s = startTime!.split(':').map(int.parse).toList();
      final e = endTime!.split(':').map(int.parse).toList();
      final diff = (e[0] * 60 + e[1]) - (s[0] * 60 + s[1]);
      return diff > 0 ? diff : fallback;
    } catch (_) {
      return fallback;
    }
  }

  TimelineItem copyWith({
    String? id,
    String? title,
    String? date,
    String? startTime,
    String? endTime,
    bool clearTimes = false,
    String? icon,
    String? colorTag,
    String? notes,
    List<Subtask>? subtasks,
    bool? isRecurring,
    Set<int>? repeatDays,
    int? reminderMinutesBefore,
    bool? completed,
    int? updatedAt,
    SyncStatus? syncStatus,
  }) {
    return TimelineItem(
      id: id ?? this.id,
      title: title ?? this.title,
      date: date ?? this.date,
      startTime: clearTimes ? null : (startTime ?? this.startTime),
      endTime: clearTimes ? null : (endTime ?? this.endTime),
      icon: icon ?? this.icon,
      colorTag: colorTag ?? this.colorTag,
      notes: notes ?? this.notes,
      subtasks: subtasks ?? this.subtasks,
      isRecurring: isRecurring ?? this.isRecurring,
      repeatDays: repeatDays ?? this.repeatDays,
      reminderMinutesBefore: reminderMinutesBefore ?? this.reminderMinutesBefore,
      completed: completed ?? this.completed,
      updatedAt: updatedAt ?? DateTime.now().millisecondsSinceEpoch,
      syncStatus: syncStatus ?? this.syncStatus,
    );
  }

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'date': date,
        'startTime': startTime,
        'endTime': endTime,
        'icon': icon,
        'colorTag': colorTag,
        'notes': notes,
        'subtasks': subtasks.map((e) => e.toJson()).toList(),
        'isRecurring': isRecurring,
        'repeatDays': repeatDays.toList(),
        'reminderMinutesBefore': reminderMinutesBefore,
        'completed': completed,
        'updatedAt': updatedAt,
      };

  factory TimelineItem.fromJson(Map<String, dynamic> json) {
    final daysRaw = (json['repeatDays'] as List<dynamic>?) ?? [1, 2, 3, 4, 5, 6, 7];
    final subtasksRaw = (json['subtasks'] as List<dynamic>?) ?? [];
    return TimelineItem(
      id: json['id'] as String?,
      title: json['title'] as String? ?? '',
      date: json['date'] as String? ?? '',
      startTime: json['startTime'] as String?,
      endTime: json['endTime'] as String?,
      icon: json['icon'] as String? ?? 'pin',
      colorTag: json['colorTag'] as String? ?? '#2E6325',
      notes: json['notes'] as String? ?? '',
      subtasks: subtasksRaw
          .map((e) => Subtask.fromJson(Map<String, dynamic>.from(e as Map)))
          .toList(),
      isRecurring: json['isRecurring'] as bool? ?? false,
      repeatDays: daysRaw.map((e) => (e as num).toInt()).toSet(),
      reminderMinutesBefore: (json['reminderMinutesBefore'] as num?)?.toInt(),
      completed: json['completed'] as bool? ?? false,
      updatedAt: (json['updatedAt'] as num?)?.toInt(),
    );
  }
}
