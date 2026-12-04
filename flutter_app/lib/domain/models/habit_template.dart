import 'package:flutter/foundation.dart';
import 'enums.dart';
import 'habit.dart';
import 'subtask.dart';

enum HabitTemplateCategory {
  breakHabits('Break Habits', 'shield'),
  essentials('Daily Essentials', 'sun'),
  healthBody('Health & Body', 'workout'),
  focusWork('Focus & Work', 'target'),
  mindRest('Mind & Rest', 'spa');

  const HabitTemplateCategory(this.displayName, this.icon);
  final String displayName;
  final String icon;
}

@immutable
class HabitTemplate {
  const HabitTemplate({
    required this.id,
    required this.title,
    required this.description,
    required this.category,
    this.icon = 'target',
    this.colorTag = '#C58A24',
    this.timeOfDay = TimeOfDaySlot.anytime,
    this.energyLevel = EnergyLevel.medium,
    this.durationMinutes = 15,
    this.reminderTimeMinutes,
    required this.simpleBenefit,
    this.stackedCueText,
    this.isNegative = false,
    this.triggerContext,
    this.subtasks = const [],
  });

  final String id;
  final String title;
  final String description;
  final HabitTemplateCategory category;
  final String icon;
  final String colorTag;
  final TimeOfDaySlot timeOfDay;
  final EnergyLevel energyLevel;
  final int durationMinutes;
  final int? reminderTimeMinutes;
  final String simpleBenefit;
  final String? stackedCueText;
  final bool isNegative;
  final String? triggerContext;
  final List<Subtask> subtasks;

  Habit toHabit() {
    final defaultReminder = switch (timeOfDay) {
      TimeOfDaySlot.morning => 8 * 60,
      TimeOfDaySlot.afternoon => 14 * 60,
      TimeOfDaySlot.evening => 21 * 60,
      TimeOfDaySlot.anytime => null,
    };
    return Habit(
      name: title,
      icon: icon,
      colorTag: colorTag,
      timeOfDay: timeOfDay,
      energyLevel: energyLevel,
      repeatDays: const {1, 2, 3, 4, 5, 6, 7},
      reminderTimeMinutes: reminderTimeMinutes ?? defaultReminder,
      stackedCueText: triggerContext ?? stackedCueText,
      isNegative: isNegative,
      quitTimestamp: isNegative ? DateTime.now().millisecondsSinceEpoch : null,
      isIndefinite: true,
      subtasks: subtasks.map((s) => Subtask(title: s.title)).toList(),
    );
  }

  static final List<HabitTemplate> curatedTemplates = [
    // Break Habits
    HabitTemplate(
      id: 'break_smoke_vape',
      title: 'Smoke & Vape Free',
      description: 'Complete cessation of cigarettes and electronic vaping. Breathe clean air.',
      category: HabitTemplateCategory.breakHabits,
      icon: 'smoke_free',
      colorTag: '#C06C52',
      timeOfDay: TimeOfDaySlot.anytime,
      energyLevel: EnergyLevel.high,
      durationMinutes: 0,
      reminderTimeMinutes: 20 * 60,
      simpleBenefit: 'Restores lung oxygen capacity and dopamine baseline within 72 hours.',
      isNegative: true,
      triggerContext: 'After meals, driving, or feeling work stress',
      subtasks: [
        Subtask(title: 'Box breathing (4-4-4-4)'),
        Subtask(title: 'Drink tall ice water'),
        Subtask(title: '10-minute urge surfing'),
      ],
    ),
    HabitTemplate(
      id: 'break_doomscrolling',
      title: 'Digital Detox (No Bedtime Scrolling)',
      description: 'Zero algorithmic phone scrolling in bed after 9:30 PM. Protect mental peace.',
      category: HabitTemplateCategory.breakHabits,
      icon: 'no_phone',
      colorTag: '#3B5270',
      timeOfDay: TimeOfDaySlot.evening,
      energyLevel: EnergyLevel.medium,
      durationMinutes: 0,
      reminderTimeMinutes: 21 * 60 + 30,
      simpleBenefit: 'Eliminates sleep-disrupting blue light and cognitive arousal before bed.',
      isNegative: true,
      triggerContext: 'Lying in bed tired but seeking passive stimulation',
      subtasks: [
        Subtask(title: 'Charge phone across the bedroom'),
        Subtask(title: 'Read 5 pages of physical book'),
      ],
    ),
    HabitTemplate(
      id: 'break_alcohol',
      title: 'Zero Alcohol',
      description: '100% alcohol-free days. Wake up with profound energy and emotional stability.',
      category: HabitTemplateCategory.breakHabits,
      icon: 'liquor',
      colorTag: '#C06C52',
      timeOfDay: TimeOfDaySlot.evening,
      energyLevel: EnergyLevel.high,
      durationMinutes: 0,
      reminderTimeMinutes: 18 * 60,
      simpleBenefit: 'Deepens restorative REM sleep and relieves cardiovascular strain.',
      isNegative: true,
      triggerContext: 'Social dinners, Friday evenings, or post-work unwinding',
      subtasks: [
        Subtask(title: 'Order sparkling water with lime'),
        Subtask(title: 'Notice craving wave without judgment'),
      ],
    ),
    HabitTemplate(
      id: 'break_sugar',
      title: 'Sugar & Junk Food Fast',
      description: 'Cut out sodas, pastries, candy, and processed snacks. Stable metabolic energy.',
      category: HabitTemplateCategory.breakHabits,
      icon: 'cake',
      colorTag: '#D4A373',
      timeOfDay: TimeOfDaySlot.afternoon,
      energyLevel: EnergyLevel.medium,
      durationMinutes: 0,
      reminderTimeMinutes: 15 * 60,
      simpleBenefit: 'Prevents 3:00 PM insulin crashes and reduces brain fog.',
      isNegative: true,
      triggerContext: 'Mid-afternoon fatigue slump or late night TV watching',
      subtasks: [
        Subtask(title: 'Eat a crisp apple or raw almonds'),
        Subtask(title: 'Drink warm herbal chamomile tea'),
      ],
    ),
    HabitTemplate(
      id: 'break_snooze',
      title: 'No Snoozing (First Alarm)',
      description: 'Feet on the floor as soon as the chime rings. Stop fragmented sleep inertia.',
      category: HabitTemplateCategory.breakHabits,
      icon: 'alarm_off',
      colorTag: '#4A6B82',
      timeOfDay: TimeOfDaySlot.morning,
      energyLevel: EnergyLevel.high,
      durationMinutes: 0,
      reminderTimeMinutes: 7 * 60,
      simpleBenefit: 'Preserves circadian alertness and starts the morning with self-respect.',
      isNegative: true,
      triggerContext: 'Warm bed inertia during cold mornings',
      subtasks: [
        Subtask(title: '5-4-3-2-1 countdown then stand up immediately'),
        Subtask(title: 'Splash face with cool water'),
      ],
    ),
    HabitTemplate(
      id: 'break_impulse_spending',
      title: 'No Impulse Shopping (48h Rule)',
      description: 'Wait 48 hours before purchasing any non-essential item online.',
      category: HabitTemplateCategory.breakHabits,
      icon: 'shopping_bag',
      colorTag: '#556B2F',
      timeOfDay: TimeOfDaySlot.anytime,
      energyLevel: EnergyLevel.low,
      durationMinutes: 0,
      reminderTimeMinutes: 19 * 60,
      simpleBenefit: 'Breaks compulsive shopping dopamine loops and protects financial sovereignty.',
      isNegative: true,
      triggerContext: 'Boredom browsing retail apps during work breaks',
      subtasks: [
        Subtask(title: 'Close shopping app immediately'),
        Subtask(title: 'Write item on 48-hour cooling list'),
      ],
    ),
    // Daily Essentials (Free)
    HabitTemplate(
      id: 'essentials_morning_water',
      title: 'Morning Hydration (500ml)',
      description: 'Drink a large glass of clean water right after getting out of bed.',
      category: HabitTemplateCategory.essentials,
      icon: 'water',
      colorTag: '#4A7C59',
      timeOfDay: TimeOfDaySlot.morning,
      energyLevel: EnergyLevel.low,
      durationMinutes: 2,
      reminderTimeMinutes: 7 * 60 + 30,
      simpleBenefit: 'Rehydrates brain and organs after 8 hours of sleep.',
      stackedCueText: 'Right after stepping out of bed',
      subtasks: [
        Subtask(title: 'Pour 500ml fresh water'),
        Subtask(title: 'Drink fully before coffee or breakfast'),
      ],
    ),
    HabitTemplate(
      id: 'essentials_daily_walk',
      title: 'Daily 20-Minute Walk',
      description: 'Get outside, move your legs, and clear mental fog.',
      category: HabitTemplateCategory.essentials,
      icon: 'walk',
      colorTag: '#C58A24',
      timeOfDay: TimeOfDaySlot.afternoon,
      energyLevel: EnergyLevel.medium,
      durationMinutes: 20,
      reminderTimeMinutes: 12 * 60 + 30,
      simpleBenefit: 'Boosts cardiovascular flow and lifts daily mood.',
      stackedCueText: 'After finishing lunch',
      subtasks: [
        Subtask(title: 'Put on comfortable walking shoes'),
        Subtask(title: 'Walk without scrolling on phone'),
      ],
    ),
    HabitTemplate(
      id: 'essentials_read_15m',
      title: 'Daily Reading (15 Pages)',
      description: 'Read a book for 15 quiet, undistracted minutes.',
      category: HabitTemplateCategory.essentials,
      icon: 'book',
      colorTag: '#8D5B4C',
      timeOfDay: TimeOfDaySlot.evening,
      energyLevel: EnergyLevel.low,
      durationMinutes: 15,
      reminderTimeMinutes: 21 * 60,
      simpleBenefit: 'Expands knowledge and calms the nervous system.',
      stackedCueText: 'Before going to sleep',
      subtasks: [
        Subtask(title: 'Open current book'),
        Subtask(title: 'Read 15 pages in peace'),
      ],
    ),
    HabitTemplate(
      id: 'essentials_plan_tomorrow',
      title: 'Plan Tomorrow Tonight',
      description: 'Write down your top 3 priorities for tomorrow before bed.',
      category: HabitTemplateCategory.essentials,
      icon: 'journal',
      colorTag: '#D4AF37',
      timeOfDay: TimeOfDaySlot.evening,
      energyLevel: EnergyLevel.low,
      durationMinutes: 5,
      reminderTimeMinutes: 21 * 60 + 45,
      simpleBenefit: 'Wake up with instant clarity instead of morning anxiety.',
      stackedCueText: 'Right before evening brush',
      subtasks: [
        Subtask(title: 'Identify top 3 tasks for tomorrow'),
        Subtask(title: 'Close laptop and set morning alarms'),
      ],
    ),
    // Health & Body
    HabitTemplate(
      id: 'health_morning_sunlight',
      title: 'Morning Sunlight (10m)',
      description: 'Step outside for 10 minutes of natural outdoor light.',
      category: HabitTemplateCategory.healthBody,
      icon: 'sun',
      colorTag: '#C58A24',
      timeOfDay: TimeOfDaySlot.morning,
      energyLevel: EnergyLevel.low,
      durationMinutes: 10,
      reminderTimeMinutes: 8 * 60,
      simpleBenefit: 'Calibrates circadian rhythm for all-day energy.',
      stackedCueText: 'Within 30 minutes of waking up',
      subtasks: [
        Subtask(title: 'Step out into natural light'),
        Subtask(title: 'Breathe deeply for 10 minutes'),
      ],
    ),
    HabitTemplate(
      id: 'health_daily_stretch',
      title: 'Quick Mobility Stretch',
      description: '5 to 10 minutes of gentle spinal, hip, and neck movement.',
      category: HabitTemplateCategory.healthBody,
      icon: 'zen',
      colorTag: '#4E6542',
      timeOfDay: TimeOfDaySlot.morning,
      energyLevel: EnergyLevel.medium,
      durationMinutes: 10,
      reminderTimeMinutes: 8 * 60 + 15,
      simpleBenefit: 'Prevents back stiffness and improves posture.',
      stackedCueText: 'After morning water',
      subtasks: [
        Subtask(title: 'Cat-cow spinal stretches'),
        Subtask(title: 'Hip flexor and hamstring release'),
      ],
    ),
    HabitTemplate(
      id: 'health_workout_session',
      title: 'Daily Workout or Gym',
      description: '30 to 45 minutes of strength training, running, or movement.',
      category: HabitTemplateCategory.healthBody,
      icon: 'gym',
      colorTag: '#E65100',
      timeOfDay: TimeOfDaySlot.afternoon,
      energyLevel: EnergyLevel.high,
      durationMinutes: 40,
      reminderTimeMinutes: 17 * 60,
      simpleBenefit: 'Builds physical longevity and mental resilience.',
      stackedCueText: 'At the end of workday',
      subtasks: [
        Subtask(title: 'Change into athletic gear'),
        Subtask(title: 'Complete 35m training session'),
        Subtask(title: 'Cool down & hydrate'),
      ],
    ),
    HabitTemplate(
      id: 'health_caffeine_cutoff',
      title: 'No Caffeine After 2 PM',
      description: 'Switch to water or herbal tea in the afternoon.',
      category: HabitTemplateCategory.healthBody,
      icon: 'spa',
      colorTag: '#5E548E',
      timeOfDay: TimeOfDaySlot.afternoon,
      energyLevel: EnergyLevel.low,
      durationMinutes: 1,
      reminderTimeMinutes: 14 * 60,
      simpleBenefit: 'Protects restorative deep sleep architecture.',
      stackedCueText: 'When 2:00 PM arrives',
      subtasks: [
        Subtask(title: 'Switch from coffee to water or herbal tea'),
      ],
    ),
    // Focus & Work
    HabitTemplate(
      id: 'focus_deep_work_block',
      title: '90-Minute Deep Work Block',
      description: 'Single-task focus on your most important project with phone silenced.',
      category: HabitTemplateCategory.focusWork,
      icon: 'target',
      colorTag: '#2B5329',
      timeOfDay: TimeOfDaySlot.morning,
      energyLevel: EnergyLevel.high,
      durationMinutes: 90,
      reminderTimeMinutes: 9 * 60 + 30,
      simpleBenefit: 'Accomplishes more in 90m than 6 hours of distracted multitasking.',
      stackedCueText: 'When sitting down at work desk',
      subtasks: [
        Subtask(title: 'Place phone on silent out of sight'),
        Subtask(title: 'Close email and chat tabs'),
        Subtask(title: 'Complete 90m uninterrupted focus block'),
      ],
    ),
    HabitTemplate(
      id: 'focus_clean_desk',
      title: 'Desk & Workspace Reset',
      description: 'Clear coffee mugs, paper clutter, and desktop windows.',
      category: HabitTemplateCategory.focusWork,
      icon: 'work',
      colorTag: '#7D7463',
      timeOfDay: TimeOfDaySlot.evening,
      energyLevel: EnergyLevel.low,
      durationMinutes: 5,
      reminderTimeMinutes: 18 * 60,
      simpleBenefit: 'A clean physical space creates instant mental calm.',
      stackedCueText: 'At the end of your workday',
      subtasks: [
        Subtask(title: 'Clear mugs and trash from desk'),
        Subtask(title: 'Close all browser tabs from today'),
      ],
    ),
    // Mind & Rest
    HabitTemplate(
      id: 'mind_5m_breath',
      title: '5-Minute Quiet Meditation',
      description: 'Sit quietly, close your eyes, and focus purely on your breath.',
      category: HabitTemplateCategory.mindRest,
      icon: 'zen',
      colorTag: '#3D5A80',
      timeOfDay: TimeOfDaySlot.morning,
      energyLevel: EnergyLevel.low,
      durationMinutes: 5,
      reminderTimeMinutes: 8 * 60,
      simpleBenefit: 'Lowers cortisol and trains intentional attention.',
      stackedCueText: 'Before opening morning notifications',
      subtasks: [
        Subtask(title: 'Sit in comfortable posture'),
        Subtask(title: '5 minutes of steady box breathing'),
      ],
    ),
    HabitTemplate(
      id: 'mind_gratitude_journal',
      title: 'Evening Gratitude (3 Items)',
      description: 'Write down 3 small things that went well or you appreciated today.',
      category: HabitTemplateCategory.mindRest,
      icon: 'journal',
      colorTag: '#C58A24',
      timeOfDay: TimeOfDaySlot.evening,
      energyLevel: EnergyLevel.low,
      durationMinutes: 5,
      reminderTimeMinutes: 21 * 60 + 30,
      simpleBenefit: 'Rewires attention toward abundance and contentment.',
      stackedCueText: 'When winding down in bed',
      subtasks: [
        Subtask(title: 'Jot down 3 specific things you appreciated today'),
      ],
    ),
    HabitTemplate(
      id: 'mind_screen_sunset',
      title: 'Digital Sunset at 10 PM',
      description: 'Put phones and screens away 1 hour before sleeping.',
      category: HabitTemplateCategory.mindRest,
      icon: 'moon',
      colorTag: '#4A4E69',
      timeOfDay: TimeOfDaySlot.evening,
      energyLevel: EnergyLevel.low,
      durationMinutes: 1,
      reminderTimeMinutes: 22 * 60,
      simpleBenefit: 'Allows natural melatonin to release for rapid sleep onset.',
      stackedCueText: '1 hour before sleep target',
      subtasks: [
        Subtask(title: 'Place phone on charger across the room'),
        Subtask(title: 'Dim bedroom lights'),
      ],
    ),
  ];
}
