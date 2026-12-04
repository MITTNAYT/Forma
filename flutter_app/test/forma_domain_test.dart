import 'dart:convert';
import 'package:flutter_test/flutter_test.dart';
import 'package:forma_app/core/utils/data_export_manager.dart';
import 'package:forma_app/domain/models/habit.dart';
import 'package:forma_app/domain/models/schedule_and_reflection.dart';
import 'package:forma_app/domain/usecases/calculate_streak_usecase.dart';

void main() {
  group('CalculateStreakUseCase', () {
    const streakUseCase = CalculateStreakUseCase();

    test('counts consecutive scheduled completions and preserves skips', () {
      final ref = DateTime(2026, 12, 2);
      final habit = Habit(
        id: 'h1',
        name: 'Morning Meditation',
        startDate: '2026-11-28',
        repeatDays: const {1, 2, 3, 4, 5, 6, 7},
      );

      final streak = streakUseCase.calculateCurrentStreak(
        habit: habit,
        completedDatesSet: const {'2026-12-02', '2026-11-30', '2026-11-29'},
        skippedDatesSet: const {'2026-12-01'},
        referenceDate: ref,
      );

      expect(streak, 3);
    });

    test('ignores future completion dates (anti-cheat)', () {
      final ref = DateTime(2026, 12, 2);
      final habit = Habit(
        id: 'h2',
        name: 'Read 15 Pages',
        startDate: '2026-12-01',
      );

      final info = streakUseCase(
        habit: habit,
        completions: [
          HabitCompletion(habitId: 'h2', date: '2026-12-02'),
          HabitCompletion(habitId: 'h2', date: '2026-12-05'),
        ],
        referenceDate: ref,
      );

      expect(info.totalCompletions, 1);
      expect(info.currentStreak, 1);
    });
  });

  group('DataExportManager', () {
    test('serializes backup JSON cleanly with habits and reflections', () {
      final jsonStr = DataExportManager.generateFullBackupJson(
        habits: [Habit(name: 'Hydration')],
        timelineItems: const [],
        completions: const [],
        reflections: [DailyReflection(date: '2026-12-02', mindfulnessScore: 5)],
      );
      final decoded = jsonDecode(jsonStr) as Map<String, dynamic>;
      expect(decoded['appName'], 'Forma');
      expect((decoded['habits'] as List).length, 1);
      expect((decoded['reflections'] as List).length, 1);
    });
  });
}
