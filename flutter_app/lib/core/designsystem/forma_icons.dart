import 'package:material_ui/material_ui.dart';

@immutable
class FormaIconMeta {
  const FormaIconMeta({
    required this.key,
    required this.label,
    required this.category,
    required this.keywords,
  });

  final String key;
  final String label;
  final String category;
  final String keywords;
}

/// Curated Material Rounded Vector Icons matching `FormaIcons.kt` (zero emojis in UI).
class FormaIcons {
  FormaIcons._();

  static IconData getIcon(String key, {String? fallbackTitle}) {
    final k = key.trim().toLowerCase();
    final direct = _keyMap[k];
    if (direct != null) return direct;
    if (fallbackTitle != null && fallbackTitle.trim().isNotEmpty) {
      return _iconForTitle(fallbackTitle);
    }
    return _iconForTitle(k);
  }

  static final Map<String, IconData> _keyMap = {
    'alarm': Icons.alarm_rounded,
    'clock': Icons.alarm_rounded,
    'alarm_off': Icons.alarm_off_rounded,
    'timer': Icons.timer_rounded,
    'stopwatch': Icons.timer_rounded,
    'schedule': Icons.schedule_rounded,
    'time': Icons.schedule_rounded,
    'workout': Icons.fitness_center_rounded,
    'fitness': Icons.fitness_center_rounded,
    'fitness_center': Icons.fitness_center_rounded,
    'gym': Icons.fitness_center_rounded,
    'run': Icons.directions_run_rounded,
    'jog': Icons.directions_run_rounded,
    'sprint': Icons.directions_run_rounded,
    'walk': Icons.directions_walk_rounded,
    'step': Icons.directions_walk_rounded,
    'bike': Icons.directions_bike_rounded,
    'cycling': Icons.directions_bike_rounded,
    'meditation': Icons.self_improvement_rounded,
    'self_improvement': Icons.self_improvement_rounded,
    'zen': Icons.self_improvement_rounded,
    'mind': Icons.self_improvement_rounded,
    'mindfulness': Icons.self_improvement_rounded,
    'spa': Icons.spa_rounded,
    'tranquil': Icons.spa_rounded,
    'peace': Icons.spa_rounded,
    'leaf': Icons.spa_rounded,
    'voice': Icons.mic_rounded,
    'mic': Icons.mic_rounded,
    'code': Icons.code_rounded,
    'computer': Icons.code_rounded,
    'dev': Icons.code_rounded,
    'tech': Icons.code_rounded,
    'work': Icons.work_rounded,
    'briefcase': Icons.work_rounded,
    'sun': Icons.wb_sunny_rounded,
    'wb_sunny': Icons.wb_sunny_rounded,
    'morning': Icons.wb_sunny_rounded,
    'sunlight': Icons.wb_sunny_rounded,
    'water': Icons.water_drop_rounded,
    'hydration': Icons.water_drop_rounded,
    'drink': Icons.water_drop_rounded,
    'book': Icons.menu_book_rounded,
    'menu_book': Icons.menu_book_rounded,
    'reading': Icons.menu_book_rounded,
    'study': Icons.menu_book_rounded,
    'school': Icons.school_rounded,
    'deepwork': Icons.psychology_rounded,
    'focus': Icons.psychology_rounded,
    'brain': Icons.psychology_rounded,
    'lightbulb': Icons.lightbulb_rounded,
    'idea': Icons.lightbulb_rounded,
    'target': Icons.track_changes_rounded,
    'goal': Icons.track_changes_rounded,
    'moon': Icons.bedtime_rounded,
    'night': Icons.bedtime_rounded,
    'sleep': Icons.bedtime_rounded,
    'rest': Icons.bedtime_rounded,
    'coffee': Icons.coffee_rounded,
    'tea': Icons.local_cafe_rounded,
    'local_cafe': Icons.local_cafe_rounded,
    'food': Icons.restaurant_rounded,
    'meal': Icons.restaurant_rounded,
    'streak': Icons.local_fire_department_rounded,
    'fire': Icons.local_fire_department_rounded,
    'local_fire_department': Icons.local_fire_department_rounded,
    'sparkles': Icons.auto_awesome_rounded,
    'ai': Icons.auto_awesome_rounded,
    'flow': Icons.auto_awesome_rounded,
    'inbox': Icons.inbox_rounded,
    'star': Icons.star_rounded,
    'heart': Icons.favorite_rounded,
    'love': Icons.favorite_rounded,
    'pin': Icons.push_pin_rounded,
    'note': Icons.push_pin_rounded,
    'event': Icons.event_rounded,
    'calendar': Icons.event_rounded,
    'edit': Icons.edit_rounded,
    'journal': Icons.edit_rounded,
    'brush': Icons.brush_rounded,
    'palette': Icons.palette_rounded,
    'music': Icons.music_note_rounded,
    'home': Icons.home_rounded,
    'flag': Icons.flag_rounded,
    'bookmark': Icons.bookmark_rounded,
    'shield': Icons.shield_rounded,
    'bolt': Icons.bolt_rounded,
    'mail': Icons.mail_rounded,
    'grain': Icons.grain_rounded,
    'air': Icons.air_rounded,
    'graphic_eq': Icons.graphic_eq_rounded,
    'volume_off': Icons.volume_off_rounded,
    'notifications_active': Icons.notifications_active_rounded,
    'thumb_up': Icons.thumb_up_rounded,
    // Break Habits
    'smoke': Icons.smoke_free_rounded,
    'smoke_free': Icons.smoke_free_rounded,
    'vape': Icons.smoke_free_rounded,
    'alcohol': Icons.local_bar_rounded,
    'liquor': Icons.local_bar_rounded,
    'beer': Icons.local_bar_rounded,
    'phone': Icons.smartphone_rounded,
    'no_phone': Icons.phonelink_erase_rounded,
    'screen': Icons.smartphone_rounded,
    'sugar': Icons.icecream_rounded,
    'cake': Icons.icecream_rounded,
    'snack': Icons.icecream_rounded,
    'spend': Icons.shopping_cart_rounded,
    'shopping_bag': Icons.shopping_bag_rounded,
    'latenight': Icons.nights_stay_rounded,
    'gaming': Icons.sports_esports_rounded,
    'nail': Icons.pan_tool_rounded,
    'pause': Icons.do_not_disturb_rounded,
  };

  static IconData _iconForTitle(String title) {
    final t = title.toLowerCase();
    if (t.contains('smoke') || t.contains('vape') || t.contains('cigar')) {
      return Icons.smoke_free_rounded;
    }
    if (t.contains('alcohol') || t.contains('beer') || t.contains('wine')) {
      return Icons.local_bar_rounded;
    }
    if (t.contains('phone') || t.contains('screen') || t.contains('scroll')) {
      return Icons.smartphone_rounded;
    }
    if (t.contains('sugar') || t.contains('snack') || t.contains('candy')) {
      return Icons.icecream_rounded;
    }
    if (t.contains('spend') || t.contains('shop') || t.contains('buy')) {
      return Icons.shopping_cart_rounded;
    }
    if (t.contains('game') || t.contains('gaming')) {
      return Icons.sports_esports_rounded;
    }
    if (t.contains('late') || t.contains('night')) {
      return Icons.nights_stay_rounded;
    }
    if (t.contains('quit') || t.contains('clean') || t.contains('zero')) {
      return Icons.shield_rounded;
    }
    if (t.contains('code') || t.contains('dev')) return Icons.code_rounded;
    if (t.contains('focus') || t.contains('deep') || t.contains('study')) {
      return Icons.psychology_rounded;
    }
    if (t.contains('read') || t.contains('book')) {
      return Icons.menu_book_rounded;
    }
    if (t.contains('water') || t.contains('hydrat')) {
      return Icons.water_drop_rounded;
    }
    if (t.contains('walk') || t.contains('step')) {
      return Icons.directions_walk_rounded;
    }
    if (t.contains('run') || t.contains('jog')) {
      return Icons.directions_run_rounded;
    }
    if (t.contains('gym') || t.contains('workout') || t.contains('fit')) {
      return Icons.fitness_center_rounded;
    }
    if (t.contains('meditat') || t.contains('zen') || t.contains('breathe')) {
      return Icons.self_improvement_rounded;
    }
    if (t.contains('write') || t.contains('journal') || t.contains('note')) {
      return Icons.edit_rounded;
    }
    if (t.contains('sleep') || t.contains('bed')) return Icons.bedtime_rounded;
    if (t.contains('sun') || t.contains('morning')) {
      return Icons.wb_sunny_rounded;
    }
    if (t.contains('coffee') || t.contains('tea')) return Icons.coffee_rounded;
    return Icons.spa_rounded;
  }

  static const List<FormaIconMeta> allIcons = [
    // Break Habits
    FormaIconMeta(
        key: 'smoke_free',
        label: 'Smoke & Vape',
        category: 'Break Habits',
        keywords: 'smoke vape tobacco'),
    FormaIconMeta(
        key: 'alcohol',
        label: 'Alcohol & Drinking',
        category: 'Break Habits',
        keywords: 'alcohol drink beer wine'),
    FormaIconMeta(
        key: 'phone',
        label: 'Screen & Scrolling',
        category: 'Break Habits',
        keywords: 'screen phone doomscroll social'),
    FormaIconMeta(
        key: 'sugar',
        label: 'Sugar & Snacks',
        category: 'Break Habits',
        keywords: 'sugar snack junk sweets'),
    FormaIconMeta(
        key: 'spend',
        label: 'Impulse Spending',
        category: 'Break Habits',
        keywords: 'spend shopping impulse money'),
    FormaIconMeta(
        key: 'latenight',
        label: 'Late Night Sleep',
        category: 'Break Habits',
        keywords: 'late night sleep bedtime'),
    FormaIconMeta(
        key: 'gaming',
        label: 'Excessive Gaming',
        category: 'Break Habits',
        keywords: 'gaming console'),
    FormaIconMeta(
        key: 'nail',
        label: 'Urge Deflect',
        category: 'Break Habits',
        keywords: 'nail urge resist'),
    FormaIconMeta(
        key: 'shield',
        label: 'Clean Shield',
        category: 'Break Habits',
        keywords: 'shield protect clean'),
    // Mindfulness
    FormaIconMeta(
        key: 'zen',
        label: 'Meditation',
        category: 'Mindfulness',
        keywords: 'meditation zen breath'),
    FormaIconMeta(
        key: 'spa',
        label: 'Tranquil',
        category: 'Mindfulness',
        keywords: 'spa leaf tranquil calm'),
    FormaIconMeta(
        key: 'sun',
        label: 'Morning Sunlight',
        category: 'Mindfulness',
        keywords: 'sun morning sunrise'),
    FormaIconMeta(
        key: 'moon',
        label: 'Night Rest',
        category: 'Mindfulness',
        keywords: 'moon night rest sleep'),
    FormaIconMeta(
        key: 'water',
        label: 'Hydration',
        category: 'Mindfulness',
        keywords: 'water drink hydrate'),
    FormaIconMeta(
        key: 'heart',
        label: 'Wellness',
        category: 'Mindfulness',
        keywords: 'heart wellness health'),
    // Productivity
    FormaIconMeta(
        key: 'deepwork',
        label: 'Deep Focus',
        category: 'Productivity',
        keywords: 'focus brain deepwork'),
    FormaIconMeta(
        key: 'code',
        label: 'Code / Dev',
        category: 'Productivity',
        keywords: 'code dev programming'),
    FormaIconMeta(
        key: 'target',
        label: 'Goal Focus',
        category: 'Productivity',
        keywords: 'target goal aim'),
    FormaIconMeta(
        key: 'work',
        label: 'Work Session',
        category: 'Productivity',
        keywords: 'work office career'),
    FormaIconMeta(
        key: 'edit',
        label: 'Journal',
        category: 'Productivity',
        keywords: 'edit write journal note'),
    FormaIconMeta(
        key: 'lightbulb',
        label: 'Creation',
        category: 'Productivity',
        keywords: 'idea brainstorm'),
    FormaIconMeta(
        key: 'pin',
        label: 'Intention',
        category: 'Productivity',
        keywords: 'pin memo reminder'),
    FormaIconMeta(
        key: 'book',
        label: 'Reading',
        category: 'Productivity',
        keywords: 'book read study'),
    // Fitness
    FormaIconMeta(
        key: 'workout',
        label: 'Workout',
        category: 'Fitness',
        keywords: 'workout gym fitness'),
    FormaIconMeta(
        key: 'run',
        label: 'Running',
        category: 'Fitness',
        keywords: 'run jog sprint'),
    FormaIconMeta(
        key: 'walk',
        label: 'Walking',
        category: 'Fitness',
        keywords: 'walk steps'),
    FormaIconMeta(
        key: 'bike',
        label: 'Cycling',
        category: 'Fitness',
        keywords: 'bike cycling'),
    // Lifestyle
    FormaIconMeta(
        key: 'coffee',
        label: 'Coffee Ritual',
        category: 'Lifestyle',
        keywords: 'coffee espresso'),
    FormaIconMeta(
        key: 'tea',
        label: 'Herbal Tea',
        category: 'Lifestyle',
        keywords: 'tea cup warm'),
    FormaIconMeta(
        key: 'music',
        label: 'Soundscape',
        category: 'Lifestyle',
        keywords: 'music audio'),
    FormaIconMeta(
        key: 'streak',
        label: 'Momentum',
        category: 'Lifestyle',
        keywords: 'fire flame streak'),
  ];
}
