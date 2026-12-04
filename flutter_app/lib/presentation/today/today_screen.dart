import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import '../../core/designsystem/components/forma_shimmer.dart';
import '../../core/designsystem/forma_colors.dart';
import '../../core/designsystem/forma_motion.dart';
import '../../core/designsystem/forma_theme.dart';
import '../../core/designsystem/forma_typography.dart';
import '../../core/motion/app_motion.dart';
import '../../core/utils/date_utils.dart';
import '../../domain/models/enums.dart';
import '../../domain/models/schedule_and_reflection.dart';
import '../mindfulness/mindfulness_sheets.dart';
import '../providers/app_providers.dart';
import '../timeline/add_edit_timeline_sheet.dart';
import 'widgets/daily_pulse_bento.dart';
import 'widgets/modern_ritual_tile.dart';
import 'widgets/today_extras.dart';
import 'widgets/today_sheets_and_deck.dart';

enum TodayLayoutView { timeline, sections, deck }

class TodayScreen extends ConsumerStatefulWidget {
  const TodayScreen({super.key});

  @override
  ConsumerState<TodayScreen> createState() => _TodayScreenState();
}

class _TodayScreenState extends ConsumerState<TodayScreen> {
  TodayLayoutView _layoutView = TodayLayoutView.timeline;
  (String title, int streak)? _celebrationInfo;

  String _greeting() {
    final h = DateTime.now().hour;
    if (h >= 5 && h <= 11) return 'Good morning';
    if (h >= 12 && h <= 16) return 'Good afternoon';
    if (h >= 17 && h <= 21) return 'Good evening';
    return 'Peaceful night';
  }

  void _showToast(String message, {VoidCallback? onUndo}) {
    if (!mounted) return;
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Text(message),
          behavior: SnackBarBehavior.floating,
          duration: const Duration(seconds: 3),
          action: onUndo != null
              ? SnackBarAction(label: 'Undo', onPressed: onUndo)
              : null,
        ),
      );
  }

  Future<bool> _validateDateMutable({required bool isTask}) async {
    final today = FormaDateUtils.today();
    final selected = ref.read(selectedDateProvider);
    if (selected.isAfter(today)) {
      _showToast('Cannot complete ${isTask ? 'tasks' : 'rituals'} in advance.');
      return false;
    }
    if (selected.isBefore(today.subtract(const Duration(days: 1)))) {
      _showToast('Dates older than yesterday are archived.');
      return false;
    }
    return true;
  }

  Future<void> _toggleScheduleItem(TodayScheduleItem item) async {
    final isTask = item is TodayTimelineBlockItem;
    if (!await _validateDateMutable(isTask: isTask)) return;
    final dateIso =
        FormaDateUtils.formatDateIso(ref.read(selectedDateProvider));

    if (item is TodayHabitScheduleItem) {
      final wasDone = item.isDoneToday;
      if (!wasDone) {
        setState(
            () => _celebrationInfo = (item.habit.name, item.currentStreak + 1));
      }
      await ref.read(habitRepositoryProvider).toggleCompletion(
            item.habit.id,
            dateIso,
            wasDone,
          );
      _showToast(
        wasDone
            ? '${item.habit.name} marked incomplete'
            : '${item.habit.name} completed',
        onUndo: () => ref.read(habitRepositoryProvider).toggleCompletion(
              item.habit.id,
              dateIso,
              !wasDone,
            ),
      );
    } else if (item is TodayTimelineBlockItem) {
      final wasDone = item.item.completed;
      if (!wasDone) {
        setState(() => _celebrationInfo = (item.item.title, 1));
      }
      await ref
          .read(timelineRepositoryProvider)
          .toggleCompletion(item.item.id, !wasDone);
      _showToast(
        wasDone
            ? '${item.item.title} reopened'
            : '${item.item.title} completed',
        onUndo: () => ref
            .read(timelineRepositoryProvider)
            .toggleCompletion(item.item.id, wasDone),
      );
    }
  }

  void _openFocusTimer(TodayScheduleItem item) {
    if (item is TodayHabitScheduleItem) {
      final duration = switch (item.habit.timeOfDay) {
        TimeOfDaySlot.morning => 15,
        TimeOfDaySlot.afternoon => 25,
        TimeOfDaySlot.evening => 20,
        TimeOfDaySlot.anytime => 20,
      };
      context.push(
        '/focus/${item.habit.id}?title=${Uri.encodeComponent(item.habit.name)}&duration=$duration&isHabit=true',
      );
    } else if (item is TodayTimelineBlockItem) {
      final duration = item.item.durationMinutesOrDefault(25).clamp(5, 180);
      context.push(
        '/focus/${item.item.id}?title=${Uri.encodeComponent(item.item.title)}&duration=$duration&isHabit=false',
      );
    }
  }

  void _openAddEditSheet({String? itemId, bool initialNegative = false}) {
    final dateIso =
        FormaDateUtils.formatDateIso(ref.read(selectedDateProvider));
    showFormaModalSheet<void>(
      context: context,
      builder: (_) => AddEditTimelineSheet(
        itemId: itemId,
        selectedDateIso: dateIso,
        initialNegative: initialNegative,
      ),
    );
  }

  void _openCalmStudio() {
    showFormaModalSheet<void>(
      context: context,
      builder: (_) => QuickSanctuarySheet(
        onFocusTimer: () => context.push(
          '/focus/quick?title=${Uri.encodeComponent('Deep Focus')}&duration=25&isHabit=false',
        ),
        onBreathe: () => showFormaModalSheet<void>(
          context: context,
          builder: (_) => const BreathingExerciseSheet(),
        ),
        onCheckIn: () => showFormaModalSheet<void>(
          context: context,
          builder: (_) => const DailyReflectionSheet(),
        ),
      ),
    );
  }

  Future<void> _openDatePicker() async {
    final current = ref.read(selectedDateProvider);
    final picked = await showDatePicker(
      context: context,
      initialDate: current,
      firstDate: DateTime(2023),
      lastDate: DateTime(2030),
    );
    if (picked != null) {
      ref.read(selectedDateProvider.notifier).state =
          FormaDateUtils.dateOnly(picked);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final selectedDate = ref.watch(selectedDateProvider);
    final schedule = ref.watch(dayScheduleProvider);
    final userName = ref.watch(userNameProvider).valueOrNull ?? '';
    final completedDates = ref.watch(completedDatesSetProvider);
    final isWinteringActive = ref.watch(isWinteringActiveProvider);
    final habitsAsync = ref.watch(allHabitsProvider);
    final timelineAsync = ref.watch(allTimelineItemsProvider);
    final isInitialLoading = (habitsAsync.isLoading && !habitsAsync.hasValue) ||
        (timelineAsync.isLoading && !timelineAsync.hasValue);

    final today = FormaDateUtils.today();
    final isPast = selectedDate.isBefore(today);
    final isFuture = selectedDate.isAfter(today);
    final isDateLocked = isPast || isFuture;
    final weekDays = FormaDateUtils.getWeekDaysMondayToSunday(selectedDate);
    final scheduleItems = schedule.items;
    final completedCount = scheduleItems.where((i) => i.isCompleted).length;

    return Scaffold(
      backgroundColor: c.background,
      body: Stack(
        children: [
          CustomScrollView(
            physics: AppMotion.scrollPhysics,
            scrollCacheExtent: 600,
            slivers: [
              // ── 1. Responsive Collapsing Amie-Inspired Header ───────────
              SliverAppBar(
                floating: true,
                snap: true,
                automaticallyImplyLeading: false,
                backgroundColor: c.background,
                surfaceTintColor: Colors.transparent,
                elevation: 0,
                toolbarHeight: 74,
                titleSpacing: 20,
                title: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  crossAxisAlignment: CrossAxisAlignment.center,
                  children: [
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            userName.trim().isNotEmpty
                                ? '${_greeting()}, $userName'
                                : _greeting(),
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                            style: FormaTypography.bodySmall.copyWith(
                              color: c.textSecondary,
                              fontWeight: FontWeight.w500,
                              fontSize: 13,
                            ),
                          ),
                          GestureDetector(
                            behavior: HitTestBehavior.opaque,
                            onTap: _openDatePicker,
                            child: ConstrainedBox(
                              constraints: const BoxConstraints(minHeight: 44),
                              child: Row(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  Flexible(
                                    child: Text(
                                      selectedDate == today
                                          ? 'Today, ${DateFormat('MMM d').format(selectedDate)}'
                                          : DateFormat('EEEE, MMM d')
                                              .format(selectedDate),
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                      style: FormaTypography.headlineLarge
                                          .copyWith(
                                        color: c.textPrimary,
                                        fontWeight: FontWeight.w800,
                                        fontSize: 25,
                                        letterSpacing: -0.9,
                                      ),
                                    ),
                                  ),
                                  const SizedBox(width: 4),
                                  Icon(
                                    Icons.keyboard_arrow_down_rounded,
                                    size: 22,
                                    color: c.textSecondary,
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ],
                      ),
                    ),
                    if (isPast || isFuture)
                      TextButton(
                        onPressed: () {
                          ref.read(selectedDateProvider.notifier).state = today;
                        },
                        child: Text(
                          'Jump Today',
                          style: FormaTypography.labelSmall.copyWith(
                            color: c.accent,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ),
                  ],
                ),
              ),

              // ── 2. Borderless Floating Week Calendar Ribbon (Amie style) ─
              SliverToBoxAdapter(
                child: Padding(
                  padding: const EdgeInsets.fromLTRB(16, 4, 16, 12),
                  child: Row(
                    children: weekDays.map((date) {
                      final isSelected = date == selectedDate;
                      final isTodayDate = date == today;
                      final dateIso = FormaDateUtils.formatDateIso(date);
                      final hasDone = completedDates.contains(dateIso);
                      final letter =
                          DateFormat('E').format(date).substring(0, 1);

                      return Expanded(
                        child: FormaPressEffect(
                          targetScale: 0.90,
                          onTap: () {
                            HapticFeedback.selectionClick();
                            ref.read(selectedDateProvider.notifier).state =
                                date;
                          },
                          child: Column(
                            children: [
                              Text(
                                letter,
                                style: FormaTypography.labelSmall.copyWith(
                                  color: isSelected ? c.accent : c.textTertiary,
                                  fontWeight: FontWeight.w700,
                                  fontSize: 10.5,
                                ),
                              ),
                              const SizedBox(height: 6),
                              AnimatedContainer(
                                duration: const Duration(milliseconds: 220),
                                width: 40,
                                height: 40,
                                decoration: BoxDecoration(
                                  color: isSelected
                                      ? c.accent
                                      : (isTodayDate
                                          ? c.accentSoft
                                          : Colors.transparent),
                                  shape: BoxShape.circle,
                                  boxShadow: isSelected
                                      ? [
                                          BoxShadow(
                                            color: c.accent
                                                .withValues(alpha: 0.28),
                                            blurRadius: 10,
                                            offset: const Offset(0, 3),
                                          ),
                                        ]
                                      : null,
                                ),
                                alignment: Alignment.center,
                                child: Text(
                                  '${date.day}',
                                  style: FormaTypography.tabular(
                                    FormaTypography.titleSmall.copyWith(
                                      color: isSelected
                                          ? c.onAccent
                                          : (isTodayDate
                                              ? c.accent
                                              : c.textPrimary),
                                      fontWeight: isSelected || isTodayDate
                                          ? FontWeight.w800
                                          : FontWeight.w600,
                                    ),
                                  ),
                                ),
                              ),
                              const SizedBox(height: 5),
                              Container(
                                width: 5,
                                height: 5,
                                decoration: BoxDecoration(
                                  shape: BoxShape.circle,
                                  color: hasDone
                                      ? FormaColorScheme.champagneGold
                                      : Colors.transparent,
                                ),
                              ),
                            ],
                          ),
                        ),
                      );
                    }).toList(),
                  ),
                ),
              ),

              // ── 3. Compact 2-Tile Daily Pulse Bento ─────────────────────
              SliverToBoxAdapter(
                child: DailyPulseBento(
                  completedCount: completedCount,
                  totalCount: scheduleItems.length,
                  onOpenCalmStudio: _openCalmStudio,
                ),
              ),

              if (isWinteringActive)
                SliverToBoxAdapter(
                  child: Padding(
                    padding: const EdgeInsets.fromLTRB(20, 12, 20, 0),
                    child: Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 14,
                        vertical: 10,
                      ),
                      decoration: BoxDecoration(
                        color: c.accentSoft,
                        borderRadius: BorderRadius.circular(16),
                      ),
                      child: Row(
                        children: [
                          Icon(Icons.ac_unit_rounded,
                              size: 18, color: c.accent),
                          const SizedBox(width: 10),
                          Expanded(
                            child: Text(
                              'Wintering Sanctuary Active · Streaks preserved',
                              style: FormaTypography.labelSmall.copyWith(
                                color: c.textPrimary,
                                fontWeight: FontWeight.w600,
                              ),
                            ),
                          ),
                          TextButton(
                            onPressed: () async {
                              final repo = ref.read(habitRepositoryProvider);
                              for (final h in ref.read(activeHabitsProvider)) {
                                if (h.isWintering) {
                                  await repo.upsertHabit(
                                    h.copyWith(isWintering: false),
                                  );
                                }
                              }
                            },
                            child: Text(
                              'Resume',
                              style: TextStyle(
                                color: c.accent,
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),

              // ── 4. View Switcher Bar (Timeline / Sections / Focus Card) ─
              SliverToBoxAdapter(
                child: Padding(
                  padding: const EdgeInsets.fromLTRB(20, 18, 20, 8),
                  child: Wrap(
                    alignment: WrapAlignment.spaceBetween,
                    crossAxisAlignment: WrapCrossAlignment.center,
                    spacing: 10,
                    runSpacing: 8,
                    children: [
                      Text(
                        'YOUR FLOW',
                        style: FormaTypography.labelSmall.copyWith(
                          color: c.textTertiary,
                          fontWeight: FontWeight.w700,
                          letterSpacing: 1.2,
                        ),
                      ),
                      Container(
                        padding: const EdgeInsets.all(3),
                        decoration: BoxDecoration(
                          color: c.surface,
                          borderRadius: BorderRadius.circular(12),
                          border: Border.all(
                            color: c.border.withValues(alpha: 0.6),
                          ),
                        ),
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            _ViewModeChip(
                              icon: Icons.timeline_rounded,
                              label: 'Flow',
                              selected: _layoutView == TodayLayoutView.timeline,
                              onTap: () => setState(
                                () => _layoutView = TodayLayoutView.timeline,
                              ),
                            ),
                            _ViewModeChip(
                              icon: Icons.view_agenda_outlined,
                              label: 'Groups',
                              selected: _layoutView == TodayLayoutView.sections,
                              onTap: () => setState(
                                () => _layoutView = TodayLayoutView.sections,
                              ),
                            ),
                            _ViewModeChip(
                              icon: Icons.layers_rounded,
                              label: 'Deck',
                              selected: _layoutView == TodayLayoutView.deck,
                              onTap: () => setState(
                                () => _layoutView = TodayLayoutView.deck,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
              ),

              // ── 5. Dynamic Schedule Body (Shimmer Skeleton -> Live Flow) ──
              if (isInitialLoading)
                const SliverToBoxAdapter(child: FormaTodaySkeleton())
              else if (scheduleItems.isEmpty)
                SliverToBoxAdapter(
                  child: AnimatedSwitcher(
                    duration: AppMotion.layoutDuration,
                    switchInCurve: AppMotion.entranceCurve,
                    switchOutCurve: AppMotion.exitCurve,
                    child: TodayEmptyState(
                      isReadOnly: isDateLocked,
                      onBuildHabit: () => _openAddEditSheet(),
                      onBreakHabit: () =>
                          _openAddEditSheet(initialNegative: true),
                    ),
                  ),
                )
              else if (_layoutView == TodayLayoutView.deck)
                SliverToBoxAdapter(
                  child: AnimatedSwitcher(
                    duration: AppMotion.layoutDuration,
                    switchInCurve: AppMotion.entranceCurve,
                    switchOutCurve: AppMotion.exitCurve,
                    child: RitualStackDeck(
                      items: scheduleItems,
                      isReadOnly: isDateLocked,
                      onToggle: _toggleScheduleItem,
                      onStartFocus: _openFocusTimer,
                      onClick: (item) => _openDetailSheet(item, isPast),
                      onSwitchToList: () => setState(
                        () => _layoutView = TodayLayoutView.timeline,
                      ),
                    ),
                  ),
                )
              else if (_layoutView == TodayLayoutView.sections)
                SliverList(
                  delegate: SliverChildListDelegate(
                    _buildGroupedSections(
                        scheduleItems, isPast, isDateLocked, c),
                  ),
                )
              else
                SliverList.builder(
                  itemCount: scheduleItems.length,
                  itemBuilder: (context, index) => _buildTile(
                    scheduleItems[index],
                    index,
                    showSpine: true,
                    isLast: index == scheduleItems.length - 1,
                    isPast: isPast,
                    isDateLocked: isDateLocked,
                  ),
                ),

              const SliverToBoxAdapter(child: SizedBox(height: 120)),
            ],
          ),
          Align(
            alignment: Alignment.topCenter,
            child: DynamicStreakIsland(
              visible: _celebrationInfo != null,
              habitTitle: _celebrationInfo?.$1 ?? '',
              streakCount: _celebrationInfo?.$2 ?? 1,
              onDismiss: () => setState(() => _celebrationInfo = null),
            ),
          ),
        ],
      ),
    );
  }

  List<Widget> _buildGroupedSections(
    List<TodayScheduleItem> items,
    bool isPast,
    bool isDateLocked,
    FormaColorScheme c,
  ) {
    final buckets = <String, List<TodayScheduleItem>>{
      'Morning': [],
      'Afternoon': [],
      'Evening': [],
      'Anytime': [],
    };
    for (final item in items) {
      if (item is TodayHabitScheduleItem) {
        buckets[item.habit.timeOfDay.displayName]?.add(item);
      } else if (item is TodayTimelineBlockItem) {
        final h = item.item.startTime != null
            ? int.tryParse(item.item.startTime!.split(':').first) ?? 12
            : -1;
        if (h >= 0 && h < 12) {
          buckets['Morning']!.add(item);
        } else if (h >= 12 && h < 17) {
          buckets['Afternoon']!.add(item);
        } else if (h >= 17) {
          buckets['Evening']!.add(item);
        } else {
          buckets['Anytime']!.add(item);
        }
      }
    }

    final widgets = <Widget>[];
    var idxCounter = 0;
    buckets.forEach((label, list) {
      if (list.isEmpty) return;
      widgets.add(
        Padding(
          padding: const EdgeInsets.fromLTRB(22, 10, 20, 4),
          child: Text(
            label.toUpperCase(),
            style: FormaTypography.labelSmall.copyWith(
              color: c.accent,
              fontWeight: FontWeight.w700,
              letterSpacing: 1.1,
              fontSize: 10.5,
            ),
          ),
        ),
      );
      for (final item in list) {
        widgets.add(
          _buildTile(
            item,
            idxCounter++,
            showSpine: false,
            isLast: false,
            isPast: isPast,
            isDateLocked: isDateLocked,
          ),
        );
      }
    });
    return widgets;
  }

  Widget _buildTile(
    TodayScheduleItem item,
    int index, {
    required bool showSpine,
    required bool isLast,
    required bool isPast,
    required bool isDateLocked,
  }) {
    final habit = item is TodayHabitScheduleItem ? item.habit : null;
    final selectedDate = ref.read(selectedDateProvider);

    return ModernRitualTile(
      key: ValueKey(item.id),
      item: item,
      index: index,
      showTimelineSpine: showSpine,
      isLast: isLast,
      isReadOnly: isDateLocked,
      onReadOnlyAttempt: () => _validateDateMutable(
        isTask: item is TodayTimelineBlockItem,
      ),
      onToggle: () => _toggleScheduleItem(item),
      onClick: () => _openDetailSheet(item, isPast),
      onStartFocus: () => _openFocusTimer(item),
      onSkip: habit != null && !isPast
          ? () async {
              final dateIso = FormaDateUtils.formatDateIso(selectedDate);
              await ref
                  .read(preferencesRepositoryProvider)
                  .skipHabit(dateIso, habit.id);
              _showToast(
                '${habit.name} rested today. Streak safe.',
                onUndo: () => ref
                    .read(preferencesRepositoryProvider)
                    .unskipHabit(dateIso, habit.id),
              );
            }
          : null,
      onUnskip: habit != null && !isPast
          ? () async {
              final dateIso = FormaDateUtils.formatDateIso(selectedDate);
              await ref
                  .read(preferencesRepositoryProvider)
                  .unskipHabit(dateIso, habit.id);
            }
          : null,
      onRideUrge: habit != null
          ? () => showFormaModalSheet<void>(
                context: context,
                builder: (_) => BreathingExerciseSheet(
                  habitName: habit.name,
                  onCompleteReset: () async {
                    await ref.read(habitRepositoryProvider).upsertHabit(
                          habit.copyWith(
                              urgesDeflected: habit.urgesDeflected + 1),
                        );
                    _showToast('Breathe complete. Clean streak holds strong.');
                  },
                ),
              )
          : null,
    );
  }

  void _openDetailSheet(TodayScheduleItem item, bool isPast) {
    final habit = item is TodayHabitScheduleItem ? item.habit : null;
    showFormaModalSheet<void>(
      context: context,
      builder: (_) => HabitTaskDetailSheet(
        item: item,
        isReadOnly: isPast,
        onToggleComplete: () => _toggleScheduleItem(item),
        onEdit: () {
          if (item is TodayHabitScheduleItem) {
            _openAddEditSheet(itemId: item.habit.id);
          } else if (item is TodayTimelineBlockItem) {
            _openAddEditSheet(itemId: item.item.id);
          }
        },
        onStartFocus: () => _openFocusTimer(item),
        onToggleSubtask: (subId) async {
          if (item is TodayHabitScheduleItem) {
            final updated = item.habit.subtasks
                .map((s) =>
                    s.id == subId ? s.copyWith(completed: !s.completed) : s)
                .toList();
            await ref
                .read(habitRepositoryProvider)
                .upsertHabit(item.habit.copyWith(subtasks: updated));
          } else if (item is TodayTimelineBlockItem) {
            final updated = item.item.subtasks
                .map((s) =>
                    s.id == subId ? s.copyWith(completed: !s.completed) : s)
                .toList();
            final allDone =
                updated.isNotEmpty && updated.every((s) => s.completed);
            await ref.read(timelineRepositoryProvider).upsertItem(
                  item.item.copyWith(subtasks: updated, completed: allDone),
                );
          }
        },
        onToggleWintering: habit != null
            ? () async {
                await ref.read(habitRepositoryProvider).upsertHabit(
                    habit.copyWith(isWintering: !habit.isWintering));
              }
            : null,
        onSkip: habit != null
            ? () async {
                final dateIso = FormaDateUtils.formatDateIso(
                  ref.read(selectedDateProvider),
                );
                await ref
                    .read(preferencesRepositoryProvider)
                    .skipHabit(dateIso, habit.id);
                _showToast(
                  '${habit.name} skipped for today.',
                  onUndo: () => ref
                      .read(preferencesRepositoryProvider)
                      .unskipHabit(dateIso, habit.id),
                );
              }
            : null,
        onRideUrge: habit != null
            ? () => showFormaModalSheet<void>(
                  context: context,
                  builder: (_) => BreathingExerciseSheet(
                    habitName: habit.name,
                    onCompleteReset: () async {
                      await ref.read(habitRepositoryProvider).upsertHabit(
                            habit.copyWith(
                                urgesDeflected: habit.urgesDeflected + 1),
                          );
                    },
                  ),
                )
            : null,
      ),
    );
  }
}

class _ViewModeChip extends StatelessWidget {
  const _ViewModeChip({
    required this.icon,
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final IconData icon;
  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    return FormaPressEffect(
      targetScale: 0.94,
      onTap: () {
        HapticFeedback.selectionClick();
        onTap();
      },
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 180),
        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
        decoration: BoxDecoration(
          color: selected ? c.accent : Colors.transparent,
          borderRadius: BorderRadius.circular(9),
        ),
        child: Row(
          children: [
            Icon(icon,
                size: 14, color: selected ? c.onAccent : c.textSecondary),
            const SizedBox(width: 4),
            Text(
              label,
              style: FormaTypography.labelSmall.copyWith(
                color: selected ? c.onAccent : c.textSecondary,
                fontWeight: FontWeight.w700,
                fontSize: 10.5,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
