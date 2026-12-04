import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import '../../../core/designsystem/forma_icons.dart';
import '../../../core/designsystem/forma_motion.dart';
import '../../../core/designsystem/forma_theme.dart';
import '../../../core/designsystem/forma_typography.dart';
import '../../../core/motion/app_motion.dart';
import '../../../domain/models/schedule_and_reflection.dart';

/// Swipe/tap card deck for single-focus Stack View mode on TodayScreen.
class RitualStackDeck extends StatefulWidget {
  const RitualStackDeck({
    super.key,
    required this.items,
    required this.onToggle,
    required this.onStartFocus,
    required this.onClick,
    required this.onSwitchToList,
    this.isReadOnly = false,
  });

  final List<TodayScheduleItem> items;
  final ValueChanged<TodayScheduleItem> onToggle;
  final ValueChanged<TodayScheduleItem> onStartFocus;
  final ValueChanged<TodayScheduleItem> onClick;
  final VoidCallback onSwitchToList;
  final bool isReadOnly;

  @override
  State<RitualStackDeck> createState() => _RitualStackDeckState();
}

class _RitualStackDeckState extends State<RitualStackDeck> {
  int _index = 0;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final pending = widget.items.where((i) => !i.isCompleted).toList();
    if (pending.isEmpty) {
      return Padding(
        padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 12),
        child: Container(
          padding: const EdgeInsets.all(24),
          decoration: BoxDecoration(
            color: c.surface,
            borderRadius: BorderRadius.circular(24),
            border: Border.all(color: c.accent.withValues(alpha: 0.4)),
          ),
          child: Column(
            children: [
              Icon(Icons.spa_rounded, size: 36, color: c.accent),
              const SizedBox(height: 10),
              Text(
                'Deck Cleared',
                style: FormaTypography.titleLarge.copyWith(
                  color: c.textPrimary,
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 4),
              Text(
                'Every queued ritual in your stack is fulfilled.',
                style:
                    FormaTypography.bodySmall.copyWith(color: c.textSecondary),
              ),
              const SizedBox(height: 16),
              TextButton(
                onPressed: widget.onSwitchToList,
                child: Text(
                  'Return to Full List',
                  style:
                      TextStyle(color: c.accent, fontWeight: FontWeight.w700),
                ),
              ),
            ],
          ),
        ),
      );
    }

    final safeIdx = _index.clamp(0, pending.length - 1);
    final current = pending[safeIdx];

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 8),
      child: Column(
        children: [
          AnimatedSwitcher(
            duration: AppMotion.layoutDuration,
            switchInCurve: AppMotion.entranceCurve,
            switchOutCurve: AppMotion.exitCurve,
            child: RepaintBoundary(
              key: ValueKey(current.id),
              child: Container(
                padding: const EdgeInsets.all(24),
                decoration: BoxDecoration(
                  color: c.surface,
                  borderRadius: BorderRadius.circular(26),
                  border: Border.all(
                      color: c.accent.withValues(alpha: 0.45), width: 1.3),
                  boxShadow: [
                    BoxShadow(
                      color: c.textPrimary.withValues(alpha: 0.08),
                      blurRadius: 16,
                      offset: const Offset(0, 6),
                    ),
                  ],
                ),
                child: Column(
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        Text(
                          'CARD ${safeIdx + 1} OF ${pending.length}',
                          style: FormaTypography.tabular(
                            FormaTypography.labelSmall.copyWith(
                              color: c.accent,
                              fontWeight: FontWeight.w700,
                              letterSpacing: 1.2,
                            ),
                          ),
                        ),
                        IconButton(
                          onPressed: () => widget.onClick(current),
                          icon: Icon(Icons.more_horiz_rounded,
                              color: c.textSecondary),
                        ),
                      ],
                    ),
                    const SizedBox(height: 14),
                    Container(
                      width: 68,
                      height: 68,
                      decoration: BoxDecoration(
                        color: c.accentSoft,
                        borderRadius: BorderRadius.circular(20),
                      ),
                      child: Icon(
                        FormaIcons.getIcon(current.icon,
                            fallbackTitle: current.title),
                        size: 32,
                        color: c.accent,
                      ),
                    ),
                    const SizedBox(height: 16),
                    Text(
                      current.title,
                      textAlign: TextAlign.center,
                      style: FormaTypography.headlineSmall.copyWith(
                        color: c.textPrimary,
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 22),
                    Row(
                      children: [
                        Expanded(
                          child: FormaPressEffect(
                            targetScale: 0.95,
                            onTap: () => widget.onStartFocus(current),
                            child: Container(
                              height: 48,
                              decoration: BoxDecoration(
                                color: c.surfaceVariant,
                                borderRadius: BorderRadius.circular(14),
                                border: Border.all(color: c.border),
                              ),
                              child: Row(
                                mainAxisAlignment: MainAxisAlignment.center,
                                children: [
                                  Icon(Icons.timer_rounded,
                                      size: 17, color: c.textPrimary),
                                  const SizedBox(width: 6),
                                  Text(
                                    'Focus',
                                    style: FormaTypography.labelLarge.copyWith(
                                      color: c.textPrimary,
                                      fontWeight: FontWeight.w700,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(width: 10),
                        Expanded(
                          child: FormaPressEffect(
                            targetScale: 0.95,
                            onTap: () {
                              HapticFeedback.mediumImpact();
                              widget.onToggle(current);
                            },
                            child: Container(
                              height: 48,
                              decoration: BoxDecoration(
                                color: c.accent,
                                borderRadius: BorderRadius.circular(14),
                              ),
                              child: Row(
                                mainAxisAlignment: MainAxisAlignment.center,
                                children: [
                                  Icon(Icons.check_rounded,
                                      size: 18, color: c.onAccent),
                                  const SizedBox(width: 6),
                                  Text(
                                    'Complete',
                                    style: FormaTypography.labelLarge.copyWith(
                                      color: c.onAccent,
                                      fontWeight: FontWeight.w700,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
          ),
          if (pending.length > 1) ...[
            const SizedBox(height: 10),
            Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                TextButton.icon(
                  onPressed: () {
                    setState(() {
                      _index = (_index - 1 + pending.length) % pending.length;
                    });
                  },
                  icon:
                      Icon(Icons.chevron_left_rounded, color: c.textSecondary),
                  label: Text('Prev', style: TextStyle(color: c.textSecondary)),
                ),
                const SizedBox(width: 12),
                TextButton.icon(
                  onPressed: () {
                    setState(() {
                      _index = (_index + 1) % pending.length;
                    });
                  },
                  icon:
                      Icon(Icons.chevron_right_rounded, color: c.textSecondary),
                  label: Text('Next Card',
                      style: TextStyle(color: c.textSecondary)),
                ),
              ],
            ),
          ],
        ],
      ),
    );
  }
}

/// Detail modal sheet for viewing subtasks, pausing (wintering), or launching focus.
class HabitTaskDetailSheet extends StatelessWidget {
  const HabitTaskDetailSheet({
    super.key,
    required this.item,
    required this.isReadOnly,
    required this.onToggleComplete,
    required this.onEdit,
    required this.onStartFocus,
    required this.onToggleSubtask,
    this.onToggleWintering,
    this.onSkip,
    this.onRideUrge,
  });

  final TodayScheduleItem item;
  final bool isReadOnly;
  final VoidCallback onToggleComplete;
  final VoidCallback onEdit;
  final VoidCallback onStartFocus;
  final ValueChanged<String> onToggleSubtask;
  final VoidCallback? onToggleWintering;
  final VoidCallback? onSkip;
  final VoidCallback? onRideUrge;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final habitItem =
        item is TodayHabitScheduleItem ? item as TodayHabitScheduleItem : null;
    final blockItem =
        item is TodayTimelineBlockItem ? item as TodayTimelineBlockItem : null;
    final subtasks =
        habitItem?.habit.subtasks ?? blockItem?.item.subtasks ?? const [];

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
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Center(
              child: Container(
                width: 38,
                height: 4,
                decoration: BoxDecoration(
                  color: c.border,
                  borderRadius: BorderRadius.circular(2),
                ),
              ),
            ),
            const SizedBox(height: 18),
            Row(
              children: [
                Container(
                  width: 48,
                  height: 48,
                  decoration: BoxDecoration(
                    color: c.accentSoft,
                    borderRadius: BorderRadius.circular(14),
                  ),
                  child: Icon(
                    FormaIcons.getIcon(item.icon, fallbackTitle: item.title),
                    color: c.accent,
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        item.title,
                        style: FormaTypography.titleLarge.copyWith(
                          color: c.textPrimary,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      if (habitItem != null)
                        Text(
                          '${habitItem.currentStreak} day streak · ${habitItem.habit.timeOfDay.displayName}',
                          style: FormaTypography.bodySmall
                              .copyWith(color: c.accent),
                        )
                      else if (blockItem != null &&
                          blockItem.item.notes.isNotEmpty)
                        Text(
                          blockItem.item.notes,
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                          style: FormaTypography.bodySmall
                              .copyWith(color: c.textSecondary),
                        ),
                    ],
                  ),
                ),
                IconButton(
                  onPressed: () {
                    Navigator.pop(context);
                    onEdit();
                  },
                  icon: Icon(Icons.edit_rounded, color: c.textSecondary),
                ),
              ],
            ),
            if (subtasks.isNotEmpty) ...[
              const SizedBox(height: 16),
              Text(
                'MICRO-STEPS',
                style: FormaTypography.labelSmall.copyWith(
                  color: c.textTertiary,
                  fontWeight: FontWeight.w700,
                  letterSpacing: 1.1,
                ),
              ),
              const SizedBox(height: 8),
              ...subtasks.map(
                (st) => ListTile(
                  contentPadding: EdgeInsets.zero,
                  dense: true,
                  leading: Icon(
                    st.completed
                        ? Icons.check_circle_rounded
                        : Icons.radio_button_unchecked_rounded,
                    color: st.completed ? c.accent : c.textTertiary,
                  ),
                  title: Text(
                    st.title,
                    style: FormaTypography.bodyMedium.copyWith(
                      color: st.completed ? c.textTertiary : c.textPrimary,
                      decoration:
                          st.completed ? TextDecoration.lineThrough : null,
                    ),
                  ),
                  onTap: isReadOnly ? null : () => onToggleSubtask(st.id),
                ),
              ),
            ],
            const SizedBox(height: 18),
            Row(
              children: [
                Expanded(
                  child: FormaPressEffect(
                    onTap: () {
                      Navigator.pop(context);
                      onStartFocus();
                    },
                    child: Container(
                      height: 48,
                      decoration: BoxDecoration(
                        color: c.surfaceVariant,
                        borderRadius: BorderRadius.circular(14),
                        border: Border.all(color: c.border),
                      ),
                      child: Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          Icon(Icons.timer_rounded,
                              size: 17, color: c.textPrimary),
                          const SizedBox(width: 6),
                          Text(
                            'Focus Timer',
                            style: FormaTypography.labelLarge.copyWith(
                              color: c.textPrimary,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: FormaPressEffect(
                    onTap: () {
                      Navigator.pop(context);
                      onToggleComplete();
                    },
                    child: Container(
                      height: 48,
                      decoration: BoxDecoration(
                        color: c.accent,
                        borderRadius: BorderRadius.circular(14),
                      ),
                      child: Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          Icon(Icons.check_rounded,
                              size: 18, color: c.onAccent),
                          const SizedBox(width: 6),
                          Text(
                            item.isCompleted ? 'Undo Done' : 'Mark Complete',
                            style: FormaTypography.labelLarge.copyWith(
                              color: c.onAccent,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ],
            ),
            if (habitItem != null && !isReadOnly) ...[
              const SizedBox(height: 10),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                children: [
                  if (onToggleWintering != null)
                    TextButton.icon(
                      onPressed: () {
                        Navigator.pop(context);
                        onToggleWintering!();
                      },
                      icon: Icon(Icons.ac_unit_rounded,
                          size: 16, color: c.accent),
                      label: Text(
                        habitItem.habit.isWintering
                            ? 'Resume Ritual'
                            : 'Wintering Pause',
                        style: TextStyle(
                            color: c.accent, fontWeight: FontWeight.w600),
                      ),
                    ),
                  if (habitItem.habit.isNegative && onRideUrge != null)
                    TextButton.icon(
                      onPressed: () {
                        Navigator.pop(context);
                        onRideUrge!();
                      },
                      icon: Icon(Icons.air_rounded, size: 16, color: c.accent),
                      label: Text(
                        'Pause & Breathe',
                        style: TextStyle(
                            color: c.accent, fontWeight: FontWeight.w600),
                      ),
                    )
                  else if (onSkip != null)
                    TextButton.icon(
                      onPressed: () {
                        Navigator.pop(context);
                        onSkip!();
                      },
                      icon: Icon(Icons.skip_next_rounded,
                          size: 16, color: c.textSecondary),
                      label: Text(
                        'Skip Today',
                        style: TextStyle(
                            color: c.textSecondary,
                            fontWeight: FontWeight.w600),
                      ),
                    ),
                ],
              ),
            ],
          ],
        ),
      ),
    );
  }
}
