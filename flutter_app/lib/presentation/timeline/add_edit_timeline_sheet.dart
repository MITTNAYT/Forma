import '../../core/designsystem/forma_material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/designsystem/components/forma_shimmer.dart';
import '../../core/designsystem/forma_colors.dart';
import '../../core/designsystem/forma_icons.dart';
import '../../core/designsystem/forma_motion.dart';
import '../../core/designsystem/forma_theme.dart';
import '../../core/designsystem/forma_typography.dart';
import '../../core/motion/app_motion.dart';
import '../../core/security/biometric_and_notifications.dart';
import '../../core/utils/date_utils.dart';
import '../../domain/models/enums.dart';
import '../../domain/models/habit.dart';
import '../../domain/models/subtask.dart';
import '../../domain/models/timeline_item.dart';
import '../providers/app_providers.dart';

class AddEditTimelineSheet extends ConsumerStatefulWidget {
  const AddEditTimelineSheet({
    super.key,
    this.itemId,
    this.selectedDateIso,
    this.initialNegative = false,
    this.initialIsTask = false,
    this.isInbox = false,
  });

  final String? itemId;
  final String? selectedDateIso;
  final bool initialNegative;
  final bool initialIsTask;
  final bool isInbox;

  @override
  ConsumerState<AddEditTimelineSheet> createState() =>
      _AddEditTimelineSheetState();
}

class _AddEditTimelineSheetState extends ConsumerState<AddEditTimelineSheet> {
  final _titleController = TextEditingController();
  final _notesController = TextEditingController();
  final _cueController = TextEditingController();
  final _subtaskController = TextEditingController();

  late bool _isHabit;
  late bool _isNegative;
  late String _icon;
  late String _colorTag;
  TimeOfDaySlot _timeOfDay = TimeOfDaySlot.morning;
  EnergyLevel _energyLevel = EnergyLevel.medium;
  Set<int> _repeatDays = {1, 2, 3, 4, 5, 6, 7};
  bool _hasReminder = true;
  int _reminderMinutes = 8 * 60;
  String _startTime = '09:00';
  int _durationMinutes = 30;
  List<Subtask> _subtasks = [];
  bool _initialized = false;
  Habit? _editingHabit;
  TimelineItem? _editingTimelineItem;

  static const _colorSwatches = [
    '#2E6325',
    '#4A7C59',
    '#C58A24',
    '#D4AF37',
    '#3D5A80',
    '#7C6BA1',
    '#C06C52',
    '#5D4037',
  ];

  @override
  void initState() {
    super.initState();
    _isHabit = !widget.initialIsTask && !widget.isInbox;
    _isNegative = widget.initialNegative;
    _icon = widget.initialNegative ? 'shield' : (_isHabit ? 'target' : 'pin');
    _colorTag = widget.initialNegative ? '#C06C52' : '#2E6325';
    _loadExistingIfNeeded();
  }

  Future<void> _loadExistingIfNeeded() async {
    if (widget.itemId == null) {
      setState(() => _initialized = true);
      return;
    }
    final allHabits = ref.read(allHabitsProvider).valueOrNull ?? const [];
    final matchedHabit =
        allHabits.where((h) => h.id == widget.itemId).firstOrNull;
    if (matchedHabit != null) {
      _editingHabit = matchedHabit;
      _isHabit = true;
      _isNegative = matchedHabit.isNegative;
      _titleController.text = matchedHabit.name;
      _cueController.text = matchedHabit.stackedCueText ?? '';
      _icon = matchedHabit.icon;
      _colorTag = matchedHabit.colorTag;
      _timeOfDay = matchedHabit.timeOfDay;
      _energyLevel = matchedHabit.energyLevel;
      _repeatDays = Set.from(matchedHabit.repeatDays);
      _hasReminder = matchedHabit.reminderTimeMinutes != null;
      _reminderMinutes = matchedHabit.reminderTimeMinutes ?? 8 * 60;
      _subtasks = List.from(matchedHabit.subtasks);
    } else {
      final item =
          await ref.read(timelineRepositoryProvider).getById(widget.itemId!);
      if (item != null) {
        _editingTimelineItem = item;
        _isHabit = false;
        _titleController.text = item.title;
        _notesController.text = item.notes;
        _icon = item.icon;
        _colorTag = item.colorTag;
        _startTime = item.startTime ?? '09:00';
        _durationMinutes = item.durationMinutesOrDefault(30);
        _subtasks = List.from(item.subtasks);
      }
    }
    if (mounted) setState(() => _initialized = true);
  }

  @override
  void dispose() {
    _titleController.dispose();
    _notesController.dispose();
    _cueController.dispose();
    _subtaskController.dispose();
    super.dispose();
  }

  String _computeEndTime(String start, int durMin) {
    try {
      final parts = start.split(':').map(int.parse).toList();
      final total = (parts[0] * 60 + parts[1] + durMin).clamp(0, 23 * 60 + 59);
      return '${(total ~/ 60).toString().padLeft(2, '0')}:${(total % 60).toString().padLeft(2, '0')}';
    } catch (_) {
      return '09:30';
    }
  }

  Future<void> _save() async {
    final title = _titleController.text.trim();
    if (title.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Please enter a title first.')),
      );
      return;
    }
    HapticFeedback.mediumImpact();

    if (_isHabit) {
      final habit = (_editingHabit ?? Habit(name: title)).copyWith(
        name: title,
        icon: _icon,
        colorTag: _colorTag,
        timeOfDay: _timeOfDay,
        energyLevel: _energyLevel,
        repeatDays: _repeatDays,
        reminderTimeMinutes: _hasReminder ? _reminderMinutes : null,
        clearReminder: !_hasReminder,
        stackedCueText: _cueController.text.trim().isEmpty
            ? null
            : _cueController.text.trim(),
        subtasks: _subtasks,
        isNegative: _isNegative,
        quitTimestamp: _editingHabit?.quitTimestamp ??
            (_isNegative ? DateTime.now().millisecondsSinceEpoch : null),
        startDate: _editingHabit?.startDate ??
            (widget.selectedDateIso ??
                FormaDateUtils.formatDateIso(FormaDateUtils.today())),
      );
      await ref.read(habitRepositoryProvider).upsertHabit(habit);
      if (habit.reminderTimeMinutes != null) {
        await FormaNotificationService.instance.scheduleDailyHabitReminder(
          habitId: habit.id,
          habitName: habit.name,
          minutesFromMidnight: habit.reminderTimeMinutes!,
        );
      }
    } else {
      final dateStr = widget.isInbox
          ? 'INBOX'
          : (_editingTimelineItem?.date ??
              widget.selectedDateIso ??
              FormaDateUtils.formatDateIso(FormaDateUtils.today()));

      final item =
          (_editingTimelineItem ?? TimelineItem(title: title, date: dateStr))
              .copyWith(
        title: title,
        date: dateStr,
        startTime: widget.isInbox ? null : _startTime,
        endTime: widget.isInbox
            ? null
            : _computeEndTime(_startTime, _durationMinutes),
        clearTimes: widget.isInbox,
        icon: _icon,
        colorTag: _colorTag,
        notes: _notesController.text.trim(),
        subtasks: _subtasks,
      );
      await ref.read(timelineRepositoryProvider).upsertItem(item);
    }

    if (mounted) Navigator.pop(context);
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final bottomInset = MediaQuery.viewInsetsOf(context).bottom;

    return AnimatedPadding(
      duration: AppMotion.microDuration,
      curve: AppMotion.entranceCurve,
      padding: EdgeInsets.only(bottom: bottomInset),
      child: Container(
        decoration: BoxDecoration(
          color: c.surface,
          borderRadius: const BorderRadius.vertical(top: Radius.circular(28)),
        ),
        padding: const EdgeInsets.fromLTRB(20, 12, 20, 24),
        child: AnimatedSwitcher(
          duration: AppMotion.layoutDuration,
          switchInCurve: AppMotion.entranceCurve,
          switchOutCurve: AppMotion.exitCurve,
          child: !_initialized
              ? const Padding(
                  key: ValueKey('sheet_loading'),
                  padding: EdgeInsets.symmetric(vertical: 20),
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      FormaShimmerBox(height: 24, width: 160, borderRadius: 10),
                      SizedBox(height: 16),
                      FormaShimmerBox(height: 52, borderRadius: 14),
                      SizedBox(height: 12),
                      FormaShimmerBox(height: 52, borderRadius: 14),
                    ],
                  ),
                )
              : SafeArea(
                  key: const ValueKey('sheet_body'),
                  top: false,
                  child: SingleChildScrollView(
                    physics: AppMotion.scrollPhysics,
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Center(
                          child: Container(
                            width: 40,
                            height: 4,
                            decoration: BoxDecoration(
                              color: c.border,
                              borderRadius: BorderRadius.circular(2),
                            ),
                          ),
                        ),
                        const SizedBox(height: 16),
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Text(
                              _editingHabit != null ||
                                      _editingTimelineItem != null
                                  ? 'Edit Commitment'
                                  : (widget.isInbox
                                      ? 'Quick Inbox Capture'
                                      : 'New Commitment'),
                              style: FormaTypography.headlineSmall.copyWith(
                                color: c.textPrimary,
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                            if (_editingHabit != null ||
                                _editingTimelineItem != null)
                              IconButton(
                                onPressed: () async {
                                  if (_editingHabit != null) {
                                    await ref
                                        .read(habitRepositoryProvider)
                                        .deleteHabit(_editingHabit!.id);
                                  } else if (_editingTimelineItem != null) {
                                    await ref
                                        .read(timelineRepositoryProvider)
                                        .deleteItem(_editingTimelineItem!.id);
                                  }
                                  if (context.mounted) Navigator.pop(context);
                                },
                                icon: Icon(Icons.delete_outline_rounded,
                                    color: c.textTertiary),
                              ),
                          ],
                        ),
                        const SizedBox(height: 12),

                        // Type Switcher (Habit vs Task vs Break)
                        if (!widget.isInbox &&
                            _editingHabit == null &&
                            _editingTimelineItem == null) ...[
                          Container(
                            padding: const EdgeInsets.all(3),
                            decoration: BoxDecoration(
                              color: c.surfaceVariant,
                              borderRadius: BorderRadius.circular(14),
                            ),
                            child: Row(
                              children: [
                                _SegmentBtn(
                                  label: 'Build Habit',
                                  selected: _isHabit && !_isNegative,
                                  onTap: () => setState(() {
                                    _isHabit = true;
                                    _isNegative = false;
                                    _icon = 'target';
                                  }),
                                ),
                                _SegmentBtn(
                                  label: 'Break Habit',
                                  selected: _isHabit && _isNegative,
                                  onTap: () => setState(() {
                                    _isHabit = true;
                                    _isNegative = true;
                                    _icon = 'shield';
                                    _colorTag = '#C06C52';
                                  }),
                                ),
                                _SegmentBtn(
                                  label: 'Time Block',
                                  selected: !_isHabit,
                                  onTap: () => setState(() {
                                    _isHabit = false;
                                    _isNegative = false;
                                    _icon = 'pin';
                                  }),
                                ),
                              ],
                            ),
                          ),
                          const SizedBox(height: 14),
                        ],

                        TextField(
                          controller: _titleController,
                          autofocus: true,
                          textCapitalization: TextCapitalization.sentences,
                          style: FormaTypography.titleMedium
                              .copyWith(color: c.textPrimary),
                          decoration: InputDecoration(
                            hintText: _isNegative
                                ? 'Habit to abstain from (e.g., No Smoking)'
                                : (_isHabit
                                    ? 'Ritual name (e.g., Morning Sunlight)'
                                    : 'Task or block title'),
                            hintStyle: TextStyle(color: c.textTertiary),
                            filled: true,
                            fillColor: c.surfaceVariant.withValues(alpha: 0.6),
                            border: OutlineInputBorder(
                              borderRadius: BorderRadius.circular(14),
                              borderSide: BorderSide.none,
                            ),
                          ),
                        ),
                        const SizedBox(height: 14),

                        // Color Swatches & Icon Selector
                        Text(
                          'ICON & COLOR',
                          style: FormaTypography.labelSmall.copyWith(
                            color: c.textTertiary,
                            fontWeight: FontWeight.w700,
                            letterSpacing: 1.0,
                          ),
                        ),
                        const SizedBox(height: 8),
                        SizedBox(
                          height: 36,
                          child: ListView.separated(
                            scrollDirection: Axis.horizontal,
                            itemCount: _colorSwatches.length,
                            separatorBuilder: (_, __) =>
                                const SizedBox(width: 8),
                            itemBuilder: (_, idx) {
                              final hex = _colorSwatches[idx];
                              final swatchColor =
                                  parseColorHex(hex) ?? c.accent;
                              final selected = _colorTag.toUpperCase() == hex;
                              return GestureDetector(
                                onTap: () => setState(() => _colorTag = hex),
                                child: Container(
                                  width: 34,
                                  height: 34,
                                  decoration: BoxDecoration(
                                    color: swatchColor,
                                    shape: BoxShape.circle,
                                    border: selected
                                        ? Border.all(
                                            color: c.textPrimary, width: 2.5)
                                        : null,
                                  ),
                                  child: selected
                                      ? const Icon(Icons.check_rounded,
                                          size: 16, color: Colors.white)
                                      : null,
                                ),
                              );
                            },
                          ),
                        ),
                        const SizedBox(height: 10),
                        SizedBox(
                          height: 44,
                          child: ListView.separated(
                            scrollDirection: Axis.horizontal,
                            itemCount: FormaIcons.allIcons.length,
                            separatorBuilder: (_, __) =>
                                const SizedBox(width: 8),
                            itemBuilder: (_, idx) {
                              final meta = FormaIcons.allIcons[idx];
                              final selected = _icon == meta.key;
                              return GestureDetector(
                                onTap: () => setState(() => _icon = meta.key),
                                child: Container(
                                  width: 44,
                                  height: 44,
                                  decoration: BoxDecoration(
                                    color: selected
                                        ? c.accentSoft
                                        : c.surfaceVariant,
                                    borderRadius: BorderRadius.circular(12),
                                    border: Border.all(
                                      color: selected
                                          ? c.accent
                                          : Colors.transparent,
                                    ),
                                  ),
                                  child: Icon(
                                    FormaIcons.getIcon(meta.key),
                                    size: 20,
                                    color:
                                        selected ? c.accent : c.textSecondary,
                                  ),
                                ),
                              );
                            },
                          ),
                        ),
                        const SizedBox(height: 14),

                        if (_isHabit) ...[
                          Text(
                            'TIME OF DAY',
                            style: FormaTypography.labelSmall.copyWith(
                              color: c.textTertiary,
                              fontWeight: FontWeight.w700,
                              letterSpacing: 1.0,
                            ),
                          ),
                          const SizedBox(height: 8),
                          Row(
                            children: TimeOfDaySlot.values.map((slot) {
                              final sel = _timeOfDay == slot;
                              return Expanded(
                                child: Padding(
                                  padding: const EdgeInsets.only(right: 6),
                                  child: GestureDetector(
                                    onTap: () =>
                                        setState(() => _timeOfDay = slot),
                                    child: Container(
                                      height: 36,
                                      decoration: BoxDecoration(
                                        color:
                                            sel ? c.accent : c.surfaceVariant,
                                        borderRadius: BorderRadius.circular(10),
                                      ),
                                      alignment: Alignment.center,
                                      child: Text(
                                        slot.displayName,
                                        style:
                                            FormaTypography.labelSmall.copyWith(
                                          color: sel
                                              ? c.onAccent
                                              : c.textSecondary,
                                          fontWeight: FontWeight.w700,
                                        ),
                                      ),
                                    ),
                                  ),
                                ),
                              );
                            }).toList(),
                          ),
                          const SizedBox(height: 12),
                          TextField(
                            controller: _cueController,
                            style: FormaTypography.bodyMedium
                                .copyWith(color: c.textPrimary),
                            decoration: InputDecoration(
                              hintText: _isNegative
                                  ? 'Trigger context (e.g., After dinner or stress)'
                                  : 'Atomic cue (e.g., Right after pouring morning tea)',
                              hintStyle: TextStyle(
                                  color: c.textTertiary, fontSize: 13),
                              filled: true,
                              fillColor:
                                  c.surfaceVariant.withValues(alpha: 0.5),
                              border: OutlineInputBorder(
                                borderRadius: BorderRadius.circular(12),
                                borderSide: BorderSide.none,
                              ),
                            ),
                          ),
                        ] else if (!widget.isInbox) ...[
                          Row(
                            children: [
                              Expanded(
                                child: GestureDetector(
                                  onTap: () async {
                                    final parts = _startTime
                                        .split(':')
                                        .map(int.parse)
                                        .toList();
                                    final picked = await showTimePicker(
                                      context: context,
                                      initialTime: TimeOfDay(
                                        hour: parts[0],
                                        minute: parts[1],
                                      ),
                                    );
                                    if (picked != null) {
                                      setState(() {
                                        _startTime =
                                            '${picked.hour.toString().padLeft(2, '0')}:${picked.minute.toString().padLeft(2, '0')}';
                                      });
                                    }
                                  },
                                  child: Container(
                                    height: 48,
                                    padding: const EdgeInsets.symmetric(
                                        horizontal: 12),
                                    decoration: BoxDecoration(
                                      color: c.surfaceVariant,
                                      borderRadius: BorderRadius.circular(12),
                                    ),
                                    child: Row(
                                      children: [
                                        Icon(Icons.schedule_rounded,
                                            size: 17, color: c.accent),
                                        const SizedBox(width: 8),
                                        Text(
                                          FormaDateUtils.formatTime12Hour(
                                              _startTime),
                                          style: FormaTypography.labelLarge
                                              .copyWith(
                                            color: c.textPrimary,
                                          ),
                                        ),
                                      ],
                                    ),
                                  ),
                                ),
                              ),
                              const SizedBox(width: 10),
                              Expanded(
                                child: DropdownButtonFormField<int>(
                                  initialValue: _durationMinutes,
                                  decoration: InputDecoration(
                                    filled: true,
                                    fillColor: c.surfaceVariant,
                                    border: OutlineInputBorder(
                                      borderRadius: BorderRadius.circular(12),
                                      borderSide: BorderSide.none,
                                    ),
                                    contentPadding: const EdgeInsets.symmetric(
                                        horizontal: 12),
                                  ),
                                  items: const [15, 30, 45, 60, 90, 120]
                                      .map((m) => DropdownMenuItem(
                                            value: m,
                                            child: Text('$m min'),
                                          ))
                                      .toList(),
                                  onChanged: (v) {
                                    if (v != null) {
                                      setState(() => _durationMinutes = v);
                                    }
                                  },
                                ),
                              ),
                            ],
                          ),
                          const SizedBox(height: 10),
                          TextField(
                            controller: _notesController,
                            maxLines: 2,
                            style: FormaTypography.bodyMedium
                                .copyWith(color: c.textPrimary),
                            decoration: InputDecoration(
                              hintText: 'Notes or context...',
                              hintStyle: TextStyle(color: c.textTertiary),
                              filled: true,
                              fillColor:
                                  c.surfaceVariant.withValues(alpha: 0.5),
                              border: OutlineInputBorder(
                                borderRadius: BorderRadius.circular(12),
                                borderSide: BorderSide.none,
                              ),
                            ),
                          ),
                        ],

                        const SizedBox(height: 12),
                        // Subtasks quick builder
                        Row(
                          children: [
                            Expanded(
                              child: TextField(
                                controller: _subtaskController,
                                style: FormaTypography.bodySmall
                                    .copyWith(color: c.textPrimary),
                                decoration: InputDecoration(
                                  hintText: 'Add a micro-step...',
                                  hintStyle: TextStyle(color: c.textTertiary),
                                  filled: true,
                                  fillColor:
                                      c.surfaceVariant.withValues(alpha: 0.45),
                                  isDense: true,
                                  border: OutlineInputBorder(
                                    borderRadius: BorderRadius.circular(12),
                                    borderSide: BorderSide.none,
                                  ),
                                ),
                              ),
                            ),
                            const SizedBox(width: 8),
                            IconButton(
                              onPressed: () {
                                final t = _subtaskController.text.trim();
                                if (t.isNotEmpty) {
                                  setState(() {
                                    _subtasks = [
                                      ..._subtasks,
                                      Subtask(title: t)
                                    ];
                                    _subtaskController.clear();
                                  });
                                }
                              },
                              icon: Icon(Icons.add_circle_rounded,
                                  color: c.accent),
                            ),
                          ],
                        ),
                        AnimatedSize(
                          duration: AppMotion.layoutDuration,
                          curve: AppMotion.entranceCurve,
                          alignment: Alignment.topLeft,
                          child: _subtasks.isEmpty
                              ? const SizedBox.shrink()
                              : Padding(
                                  padding: const EdgeInsets.only(top: 6),
                                  child: Wrap(
                                    spacing: 6,
                                    runSpacing: 6,
                                    children: _subtasks
                                        .map((s) => Chip(
                                              label: Text(
                                                s.title,
                                                style: const TextStyle(
                                                    fontSize: 11),
                                              ),
                                              onDeleted: () => setState(() {
                                                _subtasks = _subtasks
                                                    .where((e) => e.id != s.id)
                                                    .toList();
                                              }),
                                            ))
                                        .toList(),
                                  ),
                                ),
                        ),

                        const SizedBox(height: 18),
                        FormaPressEffect(
                          targetScale: 0.96,
                          onTap: _save,
                          child: Container(
                            height: 50,
                            width: double.infinity,
                            decoration: BoxDecoration(
                              color: c.accent,
                              borderRadius: BorderRadius.circular(16),
                            ),
                            alignment: Alignment.center,
                            child: Text(
                              'Save Commitment',
                              style: FormaTypography.labelLarge.copyWith(
                                color: c.onAccent,
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
        ),
      ),
    );
  }
}

class _SegmentBtn extends StatelessWidget {
  const _SegmentBtn({
    required this.label,
    required this.selected,
    required this.onTap,
  });
  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    return Expanded(
      child: GestureDetector(
        onTap: onTap,
        child: Container(
          height: 36,
          decoration: BoxDecoration(
            color: selected ? c.accent : Colors.transparent,
            borderRadius: BorderRadius.circular(11),
          ),
          alignment: Alignment.center,
          child: Text(
            label,
            style: FormaTypography.labelSmall.copyWith(
              color: selected ? c.onAccent : c.textSecondary,
              fontWeight: selected ? FontWeight.w700 : FontWeight.w500,
            ),
          ),
        ),
      ),
    );
  }
}
