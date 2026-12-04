import 'package:flutter/foundation.dart';
import 'package:uuid/uuid.dart';

@immutable
class Subtask {
  Subtask({
    String? id,
    required this.title,
    this.completed = false,
  }) : id = id ?? const Uuid().v4();

  final String id;
  final String title;
  final bool completed;

  Subtask copyWith({String? id, String? title, bool? completed}) {
    return Subtask(
      id: id ?? this.id,
      title: title ?? this.title,
      completed: completed ?? this.completed,
    );
  }

  Map<String, dynamic> toJson() => {
        'id': id,
        'title': title,
        'completed': completed,
      };

  factory Subtask.fromJson(Map<String, dynamic> json) => Subtask(
        id: json['id'] as String?,
        title: json['title'] as String? ?? '',
        completed: json['completed'] as bool? ?? false,
      );
}
