import 'dart:convert';
import '../../domain/models/habit.dart';
import '../../domain/models/schedule_and_reflection.dart';
import '../../domain/models/stats_and_social.dart';
import '../../domain/models/timeline_item.dart';
import 'date_utils.dart';

class DataExportManager {
  DataExportManager._();

  static String generateFullBackupJson({
    required List<Habit> habits,
    required List<TimelineItem> timelineItems,
    required List<HabitCompletion> completions,
    required List<DailyReflection> reflections,
    FocusTimeStats? focusStats,
  }) {
    final payload = {
      'appName': 'Forma',
      'version': '2.0',
      'exportDate': FormaDateUtils.formatDateIso(FormaDateUtils.today()),
      'habits': habits.map((h) => h.toJson()).toList(),
      'timelineItems': timelineItems.map((t) => t.toJson()).toList(),
      'completions': completions.map((c) => c.toJson()).toList(),
      'reflections': reflections.map((r) => r.toJson()).toList(),
      if (focusStats != null)
        'focusMetrics': {
          'thisWeekMinutes': focusStats.thisWeekMinutes,
          'thisMonthMinutes': focusStats.thisMonthMinutes,
          'allTimeMinutes': focusStats.allTimeMinutes,
        },
    };
    return const JsonEncoder.withIndent('  ').convert(payload);
  }

  static String generateMarkdownJournal({
    required List<Habit> habits,
    required List<TimelineItem> timelineItems,
    required FocusTimeStats focusStats,
  }) {
    final sb = StringBuffer()
      ..writeln('# Forma — Personal Mindful Flow Journal')
      ..writeln()
      ..writeln(
        '**Exported on:** ${FormaDateUtils.formatDateIso(FormaDateUtils.today())}',
      )
      ..writeln()
      ..writeln('## Focus Velocity Summary')
      ..writeln(
        '- **This Week:** ${focusStats.thisWeekMinutes ~/ 60}h ${focusStats.thisWeekMinutes % 60}m',
      )
      ..writeln(
        '- **This Month:** ${focusStats.thisMonthMinutes ~/ 60}h ${focusStats.thisMonthMinutes % 60}m',
      )
      ..writeln(
        '- **All-Time Focus:** ${focusStats.allTimeMinutes ~/ 60}h ${focusStats.allTimeMinutes % 60}m',
      )
      ..writeln()
      ..writeln('## Active Mindful Rituals (${habits.length})');

    for (var i = 0; i < habits.length; i++) {
      final h = habits[i];
      sb.writeln('${i + 1}. **${h.name}** — ${h.timeOfDay.displayName}');
      for (final st in h.subtasks) {
        sb.writeln('   - [${st.completed ? 'x' : ' '}] ${st.title}');
      }
    }

    sb
      ..writeln()
      ..writeln('## Recent Intentions & Time Blocks (${timelineItems.length})');
    for (final item in timelineItems.take(25)) {
      final check = item.completed ? 'x' : ' ';
      final time = item.startTime != null
          ? ' (${item.startTime} - ${item.endTime ?? ''})'
          : '';
      sb.writeln('- [$check] **${item.title}**$time');
      for (final st in item.subtasks) {
        sb.writeln('  - [${st.completed ? 'x' : ' '}] ${st.title}');
      }
      if (item.notes.trim().isNotEmpty) {
        sb.writeln('  > *${item.notes.trim()}*');
      }
    }

    sb
      ..writeln()
      ..writeln('---')
      ..writeln('*Created with Forma — Serene Daily Rituals & Flow Architecture*');
    return sb.toString();
  }
}
