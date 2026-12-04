import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/designsystem/components/forma_components.dart';
import '../../core/designsystem/components/forma_shimmer.dart';
import '../../core/designsystem/forma_colors.dart';
import '../../core/designsystem/forma_icons.dart';
import '../../core/designsystem/forma_motion.dart';
import '../../core/designsystem/forma_theme.dart';
import '../../core/designsystem/forma_typography.dart';
import '../../core/motion/app_motion.dart';
import '../../core/utils/date_utils.dart';
import '../../domain/models/habit.dart';
import '../../domain/models/habit_template.dart';
import '../providers/app_providers.dart';
import '../timeline/add_edit_timeline_sheet.dart';

enum _HabitsViewTab { myHabits, blueprints, archived }

class HabitsScreen extends ConsumerStatefulWidget {
  const HabitsScreen({super.key});

  @override
  ConsumerState<HabitsScreen> createState() => _HabitsScreenState();
}

class _HabitsScreenState extends ConsumerState<HabitsScreen> {
  _HabitsViewTab _tab = _HabitsViewTab.myHabits;
  HabitTemplateCategory? _templateCategory;
  String _searchQuery = '';

  void _openStackSequencer(List<Habit> activeHabits) {
    showFormaModalSheet<void>(
      context: context,
      builder: (_) => HabitStackSequencerSheet(habits: activeHabits),
    );
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final habitsAsync = ref.watch(allHabitsProvider);
    final isInitialLoading = habitsAsync.isLoading && !habitsAsync.hasValue;
    final allHabits = habitsAsync.valueOrNull ?? const [];
    final allCompletions =
        ref.watch(allCompletionsProvider).valueOrNull ?? const [];
    final skippedMap =
        ref.watch(skippedHabitsMapProvider).valueOrNull ?? const {};
    final streakCalc = ref.watch(calculateStreakUseCaseProvider);

    final activeHabits = allHabits.where((h) => !h.archived).toList();
    final archivedHabits = allHabits.where((h) => h.archived).toList();
    final today = FormaDateUtils.today();
    final weekDays = FormaDateUtils.getWeekDaysMondayToSunday(today);

    final filteredHabits =
        (_tab == _HabitsViewTab.archived ? archivedHabits : activeHabits)
            .where((h) {
      if (_searchQuery.trim().isEmpty) return true;
      return h.name.toLowerCase().contains(_searchQuery.trim().toLowerCase());
    }).toList();

    final templates = _templateCategory == null
        ? HabitTemplate.curatedTemplates
        : HabitTemplate.curatedTemplates
            .where((t) => t.category == _templateCategory)
            .toList();

    return Scaffold(
      backgroundColor: c.background,
      body: CustomScrollView(
        physics: AppMotion.scrollPhysics,
        scrollCacheExtent: const ScrollCacheExtent.pixels(600),
        slivers: [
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
              children: [
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        'HABITS LIBRARY',
                        style: FormaTypography.labelSmall.copyWith(
                          color: c.accent,
                          fontWeight: FontWeight.w700,
                          letterSpacing: 1.2,
                        ),
                      ),
                      Text(
                        'Your Routines',
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: FormaTypography.displayMedium.copyWith(
                          color: c.textPrimary,
                          fontWeight: FontWeight.w800,
                          letterSpacing: -0.9,
                        ),
                      ),
                    ],
                  ),
                ),
                if (activeHabits.isNotEmpty)
                  FormaPressEffect(
                    targetScale: 0.93,
                    onTap: () => _openStackSequencer(activeHabits),
                    child: Container(
                      height: 44,
                      padding: const EdgeInsets.symmetric(horizontal: 14),
                      decoration: BoxDecoration(
                        color: c.accent,
                        borderRadius: BorderRadius.circular(20),
                      ),
                      child: Row(
                        children: [
                          Icon(Icons.play_arrow_rounded,
                              size: 18, color: c.onAccent),
                          const SizedBox(width: 4),
                          Text(
                            'Run Stack',
                            style: FormaTypography.labelSmall.copyWith(
                              color: c.onAccent,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
              ],
            ),
          ),

          // ── Segmented View Switcher ─────────────────────────────────────
          SliverToBoxAdapter(
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 4),
              child: Container(
                padding: const EdgeInsets.all(4),
                decoration: BoxDecoration(
                  color: c.surface,
                  borderRadius: BorderRadius.circular(14),
                  border: Border.all(color: c.border.withValues(alpha: 0.6)),
                ),
                child: Row(
                  children: [
                    _TabPill(
                      label: 'Active (${activeHabits.length})',
                      selected: _tab == _HabitsViewTab.myHabits,
                      onTap: () =>
                          setState(() => _tab = _HabitsViewTab.myHabits),
                    ),
                    _TabPill(
                      label: 'Blueprints',
                      selected: _tab == _HabitsViewTab.blueprints,
                      onTap: () =>
                          setState(() => _tab = _HabitsViewTab.blueprints),
                    ),
                    _TabPill(
                      label: 'Archived',
                      selected: _tab == _HabitsViewTab.archived,
                      onTap: () =>
                          setState(() => _tab = _HabitsViewTab.archived),
                    ),
                  ],
                ),
              ),
            ),
          ),

          if (_tab == _HabitsViewTab.blueprints) ...[
            SliverToBoxAdapter(
              child: Padding(
                padding: const EdgeInsets.fromLTRB(20, 12, 20, 8),
                child: SizedBox(
                  height: 36,
                  child: ListView.builder(
                    scrollDirection: Axis.horizontal,
                    physics: const BouncingScrollPhysics(),
                    itemCount: HabitTemplateCategory.values.length + 1,
                    itemBuilder: (_, idx) {
                      if (idx == 0) {
                        return _CategoryChip(
                          label: 'All (19)',
                          selected: _templateCategory == null,
                          onTap: () => setState(() => _templateCategory = null),
                        );
                      }
                      final cat = HabitTemplateCategory.values[idx - 1];
                      return Padding(
                        padding: const EdgeInsets.only(left: 8),
                        child: _CategoryChip(
                          label: cat.displayName,
                          selected: _templateCategory == cat,
                          onTap: () => setState(() => _templateCategory = cat),
                        ),
                      );
                    },
                  ),
                ),
              ),
            ),
            SliverList.builder(
              itemCount: templates.length,
              itemBuilder: (_, idx) {
                final tpl = templates[idx];
                final accent = parseColorHex(tpl.colorTag) ?? c.accent;
                return Padding(
                  padding:
                      const EdgeInsets.symmetric(horizontal: 20, vertical: 5),
                  child: FormaCard(
                    padding: const EdgeInsets.all(15),
                    child: Row(
                      children: [
                        Container(
                          width: 44,
                          height: 44,
                          decoration: BoxDecoration(
                            color: accent.withValues(alpha: 0.14),
                            borderRadius: BorderRadius.circular(13),
                          ),
                          child: Icon(
                            FormaIcons.getIcon(tpl.icon,
                                fallbackTitle: tpl.title),
                            color: accent,
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                tpl.title,
                                style: FormaTypography.titleSmall.copyWith(
                                  color: c.textPrimary,
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                              const SizedBox(height: 2),
                              Text(
                                tpl.simpleBenefit,
                                maxLines: 2,
                                overflow: TextOverflow.ellipsis,
                                style: FormaTypography.bodySmall.copyWith(
                                  color: c.textSecondary,
                                  fontSize: 11.5,
                                ),
                              ),
                            ],
                          ),
                        ),
                        const SizedBox(width: 8),
                        FormaButton(
                          text: 'Add',
                          height: 40,
                          style: FormaButtonStyle.secondary,
                          onClick: () async {
                            HapticFeedback.mediumImpact();
                            await ref
                                .read(habitRepositoryProvider)
                                .upsertHabit(tpl.toHabit());
                            if (context.mounted) {
                              ScaffoldMessenger.of(context).showSnackBar(
                                SnackBar(
                                  content: Text("'${tpl.title}' added."),
                                ),
                              );
                              setState(() => _tab = _HabitsViewTab.myHabits);
                            }
                          },
                        ),
                      ],
                    ),
                  ),
                );
              },
            ),
          ] else ...[
            // Search Bar
            SliverToBoxAdapter(
              child: Padding(
                padding: const EdgeInsets.fromLTRB(20, 10, 20, 8),
                child: TextField(
                  onChanged: (v) => setState(() => _searchQuery = v),
                  style:
                      FormaTypography.bodyMedium.copyWith(color: c.textPrimary),
                  decoration: InputDecoration(
                    prefixIcon:
                        Icon(Icons.search_rounded, color: c.textTertiary),
                    hintText: 'Filter habits...',
                    hintStyle: TextStyle(color: c.textTertiary, fontSize: 13),
                    filled: true,
                    fillColor: c.surface,
                    contentPadding: const EdgeInsets.symmetric(vertical: 10),
                    border: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(14),
                      borderSide: BorderSide(
                        color: c.border.withValues(alpha: 0.55),
                      ),
                    ),
                    enabledBorder: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(14),
                      borderSide: BorderSide(
                        color: c.border.withValues(alpha: 0.55),
                      ),
                    ),
                  ),
                ),
              ),
            ),

            if (isInitialLoading)
              const SliverToBoxAdapter(child: FormaGridSkeleton())
            else if (filteredHabits.isEmpty)
              SliverToBoxAdapter(
                child: Padding(
                  padding: const EdgeInsets.all(20),
                  child: FormaCard(
                    child: Column(
                      children: [
                        Icon(Icons.grid_view_rounded,
                            size: 36, color: c.accent),
                        const SizedBox(height: 10),
                        Text(
                          _tab == _HabitsViewTab.archived
                              ? 'No Archived Habits'
                              : 'Start With a Simple Blueprint',
                          style: FormaTypography.titleMedium.copyWith(
                            color: c.textPrimary,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        const SizedBox(height: 6),
                        Text(
                          'Browse 19 ready-to-use routines or tap + below to design your own.',
                          textAlign: TextAlign.center,
                          style: FormaTypography.bodySmall.copyWith(
                            color: c.textSecondary,
                          ),
                        ),
                        const SizedBox(height: 14),
                        FormaButton(
                          text: 'Explore Blueprints',
                          onClick: () =>
                              setState(() => _tab = _HabitsViewTab.blueprints),
                        ),
                      ],
                    ),
                  ),
                ),
              )
            else
              // ── 2-Column Streaks-Inspired Bento Habit Grid ──────────────
              SliverPadding(
                padding: const EdgeInsets.fromLTRB(20, 4, 20, 12),
                sliver: SliverGrid.builder(
                  gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                    crossAxisCount: 2,
                    crossAxisSpacing: 12,
                    mainAxisSpacing: 12,
                    mainAxisExtent: 178,
                  ),
                  itemCount: filteredHabits.length,
                  itemBuilder: (context, index) {
                    final habit = filteredHabits[index];
                    final comps = allCompletions
                        .where((e) => e.habitId == habit.id)
                        .toList();
                    final compDates = comps.map((e) => e.date).toSet();
                    final skippedDates = skippedMap.entries
                        .where((e) => e.value.contains(habit.id))
                        .map((e) => e.key)
                        .toSet();
                    final streak = streakCalc(
                      habit: habit,
                      completions: comps,
                      skippedDatesSet: skippedDates,
                    );
                    final accent = parseColorHex(habit.colorTag) ?? c.accent;
                    final todayIso = FormaDateUtils.formatDateIso(today);
                    final doneToday = compDates.contains(todayIso);

                    return FormaStaggeredEntrance(
                      index: index,
                      child: FormaPressEffect(
                        targetScale: 0.96,
                        onTap: () => showFormaModalSheet<void>(
                          context: context,
                          builder: (_) =>
                              AddEditTimelineSheet(itemId: habit.id),
                        ),
                        onLongPress: () async {
                          HapticFeedback.mediumImpact();
                          await ref.read(habitRepositoryProvider).upsertHabit(
                                habit.copyWith(isWintering: !habit.isWintering),
                              );
                        },
                        child: Container(
                          padding: const EdgeInsets.all(15),
                          decoration: BoxDecoration(
                            color: habit.isWintering
                                ? c.surfaceVariant.withValues(alpha: 0.55)
                                : c.surface,
                            borderRadius: BorderRadius.circular(22),
                            border: Border.all(
                              color: doneToday
                                  ? accent.withValues(alpha: 0.65)
                                  : c.border.withValues(alpha: 0.65),
                              width: doneToday ? 1.4 : 1,
                            ),
                            boxShadow: [
                              BoxShadow(
                                color: c.textPrimary.withValues(alpha: 0.04),
                                blurRadius: 10,
                                offset: const Offset(0, 3),
                              ),
                            ],
                          ),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [
                              Row(
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  Container(
                                    width: 40,
                                    height: 40,
                                    decoration: BoxDecoration(
                                      color: accent.withValues(alpha: 0.14),
                                      borderRadius: BorderRadius.circular(13),
                                    ),
                                    child: Icon(
                                      FormaIcons.getIcon(
                                        habit.icon,
                                        fallbackTitle: habit.name,
                                      ),
                                      color: accent,
                                      size: 20,
                                    ),
                                  ),
                                  GestureDetector(
                                    behavior: HitTestBehavior.opaque,
                                    onTap: () async {
                                      HapticFeedback.mediumImpact();
                                      if (habit.archived) {
                                        await ref
                                            .read(habitRepositoryProvider)
                                            .upsertHabit(
                                              habit.copyWith(archived: false),
                                            );
                                      } else {
                                        await ref
                                            .read(habitRepositoryProvider)
                                            .toggleCompletion(
                                              habit.id,
                                              todayIso,
                                              doneToday,
                                            );
                                      }
                                    },
                                    child: Container(
                                      width: 44,
                                      height: 44,
                                      alignment: Alignment.topRight,
                                      child: Container(
                                        width: 30,
                                        height: 30,
                                        decoration: BoxDecoration(
                                          color: doneToday
                                              ? accent
                                              : c.surfaceVariant,
                                          shape: BoxShape.circle,
                                        ),
                                        child: Icon(
                                          habit.archived
                                              ? Icons.unarchive_rounded
                                              : (habit.isWintering
                                                  ? Icons.ac_unit_rounded
                                                  : Icons.check_rounded),
                                          size: 16,
                                          color: doneToday
                                              ? c.onAccent
                                              : c.textTertiary,
                                        ),
                                      ),
                                    ),
                                  ),
                                ],
                              ),
                              Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    habit.name,
                                    maxLines: 2,
                                    overflow: TextOverflow.ellipsis,
                                    style: FormaTypography.titleMedium.copyWith(
                                      color: c.textPrimary,
                                      fontWeight: FontWeight.w700,
                                      fontSize: 14.5,
                                      height: 1.2,
                                    ),
                                  ),
                                  const SizedBox(height: 3),
                                  Text(
                                    habit.isWintering
                                        ? 'Wintering'
                                        : habit.timeOfDay.displayName,
                                    style: FormaTypography.labelSmall.copyWith(
                                      color: c.textTertiary,
                                      fontSize: 10.5,
                                    ),
                                  ),
                                ],
                              ),
                              // Mini 7-Day Consistency Dot Strip + Streak
                              Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Row(
                                    mainAxisAlignment:
                                        MainAxisAlignment.spaceBetween,
                                    children: weekDays.map((d) {
                                      final iso =
                                          FormaDateUtils.formatDateIso(d);
                                      final hit = compDates.contains(iso);
                                      return Container(
                                        width: 7,
                                        height: 7,
                                        decoration: BoxDecoration(
                                          shape: BoxShape.circle,
                                          color:
                                              hit ? accent : c.surfaceVariant,
                                        ),
                                      );
                                    }).toList(),
                                  ),
                                  const SizedBox(height: 8),
                                  Row(
                                    mainAxisAlignment:
                                        MainAxisAlignment.spaceBetween,
                                    children: [
                                      Text(
                                        '${streak.currentStreak}d',
                                        style: FormaTypography.tabular(
                                          FormaTypography.titleMedium.copyWith(
                                            color: accent,
                                            fontWeight: FontWeight.w800,
                                          ),
                                        ),
                                      ),
                                      Text(
                                        '${streak.completionRatePercentage}%',
                                        style: FormaTypography.tabular(
                                          FormaTypography.labelSmall.copyWith(
                                            color: c.textSecondary,
                                            fontWeight: FontWeight.w600,
                                          ),
                                        ),
                                      ),
                                    ],
                                  ),
                                ],
                              ),
                            ],
                          ),
                        ),
                      ),
                    );
                  },
                ),
              ),
          ],

          const SliverToBoxAdapter(child: SizedBox(height: 120)),
        ],
      ),
    );
  }
}

class _TabPill extends StatelessWidget {
  const _TabPill({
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
      child: FormaPressEffect(
        targetScale: 0.95,
        onTap: () {
          HapticFeedback.selectionClick();
          onTap();
        },
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 180),
          height: 36,
          decoration: BoxDecoration(
            color: selected ? c.accent : Colors.transparent,
            borderRadius: BorderRadius.circular(10),
          ),
          alignment: Alignment.center,
          child: Text(
            label,
            style: FormaTypography.labelSmall.copyWith(
              color: selected ? c.onAccent : c.textSecondary,
              fontWeight: selected ? FontWeight.w700 : FontWeight.w600,
              fontSize: 11.5,
            ),
          ),
        ),
      ),
    );
  }
}

class _CategoryChip extends StatelessWidget {
  const _CategoryChip({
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
    return FormaPressEffect(
      targetScale: 0.94,
      onTap: onTap,
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 13, vertical: 7),
        decoration: BoxDecoration(
          color: selected ? c.accentSoft : c.surface,
          borderRadius: BorderRadius.circular(12),
          border: Border.all(
            color: selected ? c.accent : c.border.withValues(alpha: 0.55),
          ),
        ),
        child: Text(
          label,
          style: FormaTypography.labelSmall.copyWith(
            color: selected ? c.accent : c.textSecondary,
            fontWeight: FontWeight.w700,
          ),
        ),
      ),
    );
  }
}

class HabitTemplatesSheet extends ConsumerStatefulWidget {
  const HabitTemplatesSheet({super.key});

  @override
  ConsumerState<HabitTemplatesSheet> createState() =>
      _HabitTemplatesSheetState();
}

class _HabitTemplatesSheetState extends ConsumerState<HabitTemplatesSheet> {
  HabitTemplateCategory? _selectedCat;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final templates = _selectedCat == null
        ? HabitTemplate.curatedTemplates
        : HabitTemplate.curatedTemplates
            .where((t) => t.category == _selectedCat)
            .toList();

    return DraggableScrollableSheet(
      initialChildSize: 0.85,
      minChildSize: 0.5,
      maxChildSize: 0.94,
      builder: (_, scrollController) => Container(
        decoration: BoxDecoration(
          color: c.surface,
          borderRadius: const BorderRadius.vertical(top: Radius.circular(28)),
        ),
        child: Column(
          children: [
            const SizedBox(height: 12),
            Container(
              width: 40,
              height: 4,
              decoration: BoxDecoration(
                color: c.border,
                borderRadius: BorderRadius.circular(2),
              ),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(20, 16, 20, 10),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Text(
                    '19 Curated Blueprints',
                    style: FormaTypography.headlineSmall.copyWith(
                      color: c.textPrimary,
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  IconButton(
                    onPressed: () => Navigator.pop(context),
                    icon: Icon(Icons.close_rounded, color: c.textSecondary),
                  ),
                ],
              ),
            ),
            SizedBox(
              height: 36,
              child: ListView.builder(
                padding: const EdgeInsets.symmetric(horizontal: 20),
                scrollDirection: Axis.horizontal,
                physics: const BouncingScrollPhysics(),
                itemCount: HabitTemplateCategory.values.length + 1,
                itemBuilder: (_, idx) {
                  if (idx == 0) {
                    return _CategoryChip(
                      label: 'All',
                      selected: _selectedCat == null,
                      onTap: () => setState(() => _selectedCat = null),
                    );
                  }
                  final cat = HabitTemplateCategory.values[idx - 1];
                  return Padding(
                    padding: const EdgeInsets.only(left: 8),
                    child: _CategoryChip(
                      label: cat.displayName,
                      selected: _selectedCat == cat,
                      onTap: () => setState(() => _selectedCat = cat),
                    ),
                  );
                },
              ),
            ),
            const SizedBox(height: 10),
            Expanded(
              child: ListView.builder(
                controller: scrollController,
                padding: const EdgeInsets.fromLTRB(20, 4, 20, 28),
                itemCount: templates.length,
                itemBuilder: (_, idx) {
                  final tpl = templates[idx];
                  return Padding(
                    padding: const EdgeInsets.only(bottom: 10),
                    child: FormaCard(
                      padding: const EdgeInsets.all(14),
                      child: Row(
                        children: [
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  tpl.title,
                                  style: FormaTypography.titleSmall.copyWith(
                                    color: c.textPrimary,
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                                Text(
                                  tpl.simpleBenefit,
                                  style: FormaTypography.bodySmall.copyWith(
                                    color: c.textSecondary,
                                  ),
                                ),
                              ],
                            ),
                          ),
                          const SizedBox(width: 8),
                          FormaButton(
                            text: 'Add',
                            height: 40,
                            onClick: () async {
                              await ref
                                  .read(habitRepositoryProvider)
                                  .upsertHabit(tpl.toHabit());
                              if (context.mounted) Navigator.pop(context);
                            },
                          ),
                        ],
                      ),
                    ),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class HabitStackSequencerSheet extends ConsumerStatefulWidget {
  const HabitStackSequencerSheet({super.key, required this.habits});
  final List<Habit> habits;

  @override
  ConsumerState<HabitStackSequencerSheet> createState() =>
      _HabitStackSequencerSheetState();
}

class _HabitStackSequencerSheetState
    extends ConsumerState<HabitStackSequencerSheet> {
  int _idx = 0;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final habit = widget.habits[_idx];
    final todayIso = FormaDateUtils.formatDateIso(FormaDateUtils.today());

    return Container(
      decoration: BoxDecoration(
        color: c.surface,
        borderRadius: const BorderRadius.vertical(top: Radius.circular(28)),
      ),
      padding: const EdgeInsets.fromLTRB(24, 14, 24, 28),
      child: SafeArea(
        top: false,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Container(
              width: 38,
              height: 4,
              decoration: BoxDecoration(
                color: c.border,
                borderRadius: BorderRadius.circular(2),
              ),
            ),
            const SizedBox(height: 16),
            Text(
              'STACK STEP ${_idx + 1} OF ${widget.habits.length}',
              style: FormaTypography.labelSmall.copyWith(
                color: c.accent,
                fontWeight: FontWeight.w700,
                letterSpacing: 1.2,
              ),
            ),
            const SizedBox(height: 18),
            Container(
              width: 72,
              height: 72,
              decoration: BoxDecoration(
                color: c.accentSoft,
                borderRadius: BorderRadius.circular(22),
              ),
              child: Icon(
                FormaIcons.getIcon(habit.icon, fallbackTitle: habit.name),
                size: 36,
                color: c.accent,
              ),
            ),
            const SizedBox(height: 16),
            Text(
              habit.name,
              textAlign: TextAlign.center,
              style: FormaTypography.headlineSmall.copyWith(
                color: c.textPrimary,
                fontWeight: FontWeight.w700,
              ),
            ),
            if (habit.stackedCueText != null) ...[
              const SizedBox(height: 6),
              Text(
                habit.stackedCueText!,
                style:
                    FormaTypography.bodySmall.copyWith(color: c.textSecondary),
              ),
            ],
            const SizedBox(height: 24),
            Row(
              children: [
                Expanded(
                  child: FormaButton(
                    text: 'Skip Step',
                    style: FormaButtonStyle.outline,
                    onClick: () {
                      if (_idx < widget.habits.length - 1) {
                        setState(() => _idx++);
                      } else {
                        Navigator.pop(context);
                      }
                    },
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: FormaButton(
                    text: _idx < widget.habits.length - 1
                        ? 'Complete & Next'
                        : 'Finish Stack',
                    onClick: () async {
                      HapticFeedback.mediumImpact();
                      await ref
                          .read(habitRepositoryProvider)
                          .toggleCompletion(habit.id, todayIso, false);
                      if (_idx < widget.habits.length - 1) {
                        setState(() => _idx++);
                      } else if (context.mounted) {
                        Navigator.pop(context);
                      }
                    },
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}
