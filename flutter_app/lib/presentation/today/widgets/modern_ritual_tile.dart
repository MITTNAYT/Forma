import 'dart:math';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import '../../../core/designsystem/forma_colors.dart';
import '../../../core/designsystem/forma_icons.dart';
import '../../../core/designsystem/forma_motion.dart';
import '../../../core/designsystem/forma_theme.dart';
import '../../../core/designsystem/forma_typography.dart';
import '../../../core/motion/app_motion.dart';
import '../../../core/utils/date_utils.dart';
import '../../../domain/models/schedule_and_reflection.dart';

/// Airy, uncluttered, swipeable modern ritual tile inspired by Amie, Things 3 & Streaks.
class ModernRitualTile extends StatefulWidget {
  const ModernRitualTile({
    super.key,
    required this.item,
    required this.index,
    required this.onToggle,
    required this.onClick,
    required this.onStartFocus,
    this.showTimelineSpine = false,
    this.isLast = false,
    this.onSkip,
    this.onUnskip,
    this.onRideUrge,
    this.isReadOnly = false,
    this.onReadOnlyAttempt,
  });

  final TodayScheduleItem item;
  final int index;
  final VoidCallback onToggle;
  final VoidCallback onClick;
  final VoidCallback onStartFocus;
  final bool showTimelineSpine;
  final bool isLast;
  final VoidCallback? onSkip;
  final VoidCallback? onUnskip;
  final VoidCallback? onRideUrge;
  final bool isReadOnly;
  final VoidCallback? onReadOnlyAttempt;

  @override
  State<ModernRitualTile> createState() => _ModernRitualTileState();
}

class _ModernRitualTileState extends State<ModernRitualTile>
    with SingleTickerProviderStateMixin {
  late final AnimationController _sparkController;

  @override
  void initState() {
    super.initState();
    _sparkController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 360),
    );
  }

  @override
  void dispose() {
    _sparkController.dispose();
    super.dispose();
  }

  void _handleToggle() {
    if (widget.isReadOnly) {
      HapticFeedback.heavyImpact();
      widget.onReadOnlyAttempt?.call();
      return;
    }
    HapticFeedback.mediumImpact();
    if (!widget.item.isCompleted) {
      _sparkController.forward(from: 0);
    }
    widget.onToggle();
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final habitItem = widget.item is TodayHabitScheduleItem
        ? widget.item as TodayHabitScheduleItem
        : null;
    final blockItem = widget.item is TodayTimelineBlockItem
        ? widget.item as TodayTimelineBlockItem
        : null;

    final habit = habitItem?.habit;
    final task = blockItem?.item;
    final isNegative = habit?.isNegative ?? false;
    final isWintering = habit?.isWintering ?? false;
    final isSkipped = habitItem?.isSkippedToday ?? false;
    final isDone = widget.item.isCompleted;
    final streak = habitItem?.currentStreak ?? 0;
    final subtasks = habit?.subtasks ?? task?.subtasks ?? const [];
    final totalSubtasks = subtasks.length;
    final doneSubtasks = subtasks.where((s) => s.completed).length;

    final parsedTag = parseColorHex(habit?.colorTag ?? task?.colorTag);
    final accent =
        isNegative ? (parsedTag ?? c.accentMuted) : (parsedTag ?? c.accent);

    final timeLabel = habit != null
        ? (habit.reminderTimeMinutes != null
            ? FormaDateUtils.formatMinutesFromMidnight(
                habit.reminderTimeMinutes!)
            : habit.timeOfDay.displayName)
        : (task?.startTime != null
            ? FormaDateUtils.formatTime12Hour(task!.startTime)
            : 'Anytime');

    final subtitleLine = () {
      if (isWintering) return 'Wintering pause · Streak safe';
      if (isSkipped) return 'Rested today · Tap to undo';
      if (isNegative && habit != null) {
        final d = habit.cleanDaysCount;
        final urges = habit.urgesDeflected;
        return urges > 0
            ? '${d}d clean · $urges surges ridden'
            : (d > 0 ? '${d}d clean streak' : 'Clean · Staying steady');
      }
      if (habit?.stackedCueText != null && habit!.stackedCueText!.isNotEmpty) {
        return streak > 0
            ? '${habit.stackedCueText!} · ${streak}d'
            : habit.stackedCueText!;
      }
      return streak > 0 ? '$timeLabel · ${streak}d streak' : timeLabel;
    }();

    final tileBody = FormaPressEffect(
      targetScale: 0.98,
      onTap: isSkipped && widget.onUnskip != null
          ? widget.onUnskip
          : widget.onClick,
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 200),
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 13),
        decoration: BoxDecoration(
          color: isDone || isSkipped
              ? c.surfaceVariant.withValues(alpha: 0.42)
              : c.surface,
          borderRadius: BorderRadius.circular(20),
          border: Border.all(
            color: isDone
                ? c.border.withValues(alpha: 0.35)
                : c.border.withValues(alpha: 0.65),
          ),
          boxShadow: isDone || isSkipped
              ? null
              : [
                  BoxShadow(
                    color: c.textPrimary.withValues(alpha: 0.03),
                    blurRadius: 10,
                    offset: const Offset(0, 3),
                  ),
                ],
        ),
        child: Row(
          children: [
            // Soft Squircle Icon with smooth Hero continuity into FocusTimer
            Hero(
              tag: 'hero_tile_${widget.item.id}',
              flightShuttleBuilder: formaHeroFlightBuilder,
              child: Container(
                width: 44,
                height: 44,
                decoration: BoxDecoration(
                  color: isDone || isSkipped
                      ? c.surfaceVariant
                      : accent.withValues(alpha: 0.13),
                  borderRadius: BorderRadius.circular(14),
                ),
                child: Icon(
                  FormaIcons.getIcon(
                    widget.item.icon,
                    fallbackTitle: widget.item.title,
                  ),
                  size: 21,
                  color: isDone || isSkipped ? c.textTertiary : accent,
                ),
              ),
            ),
            const SizedBox(width: 13),
            // Clean Title + Single Calm Metadata Line
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    widget.item.title,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: FormaTypography.titleMedium.copyWith(
                      fontWeight: FontWeight.w700,
                      fontSize: 15.5,
                      color:
                          isDone || isSkipped ? c.textTertiary : c.textPrimary,
                      decoration: isDone && !isNegative
                          ? TextDecoration.lineThrough
                          : null,
                    ),
                  ),
                  const SizedBox(height: 2),
                  Text(
                    subtitleLine,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: FormaTypography.tabular(
                      FormaTypography.bodySmall.copyWith(
                        color: isNegative && !isDone ? accent : c.textSecondary,
                        fontSize: 12,
                      ),
                    ),
                  ),
                  if (totalSubtasks > 0) ...[
                    const SizedBox(height: 6),
                    Row(
                      children: [
                        Expanded(
                          child: ClipRRect(
                            borderRadius: BorderRadius.circular(99),
                            child: LinearProgressIndicator(
                              minHeight: 3,
                              value: doneSubtasks / totalSubtasks,
                              backgroundColor: c.surfaceVariant,
                              valueColor: AlwaysStoppedAnimation(accent),
                            ),
                          ),
                        ),
                        const SizedBox(width: 6),
                        Text(
                          '$doneSubtasks/$totalSubtasks',
                          style: FormaTypography.tabular(
                            FormaTypography.labelSmall.copyWith(
                              color: c.textTertiary,
                              fontSize: 10,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ],
                ],
              ),
            ),
            const SizedBox(width: 8),
            // Right Action Target (minimal, discoverable & >=48dp touch targets)
            if (isNegative)
              Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  if (!isDone && widget.onRideUrge != null)
                    SizedBox(
                      width: 48,
                      height: 48,
                      child: IconButton(
                        tooltip: 'Breathe Reset',
                        onPressed: widget.onRideUrge,
                        icon: Icon(Icons.air_rounded, size: 19, color: accent),
                      ),
                    ),
                  GestureDetector(
                    behavior: HitTestBehavior.opaque,
                    onTap: _handleToggle,
                    child: Container(
                      constraints:
                          const BoxConstraints(minWidth: 56, minHeight: 48),
                      alignment: Alignment.center,
                      child: Container(
                        height: 34,
                        padding: const EdgeInsets.symmetric(horizontal: 11),
                        decoration: BoxDecoration(
                          color:
                              isDone ? accent.withValues(alpha: 0.16) : accent,
                          borderRadius: BorderRadius.circular(11),
                        ),
                        alignment: Alignment.center,
                        child: Text(
                          isDone ? 'Safe' : 'Clean',
                          style: FormaTypography.labelSmall.copyWith(
                            color: isDone ? accent : Colors.white,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ),
                    ),
                  ),
                ],
              )
            else if (isWintering)
              const SizedBox(
                width: 48,
                height: 48,
                child: Icon(Icons.ac_unit_rounded, size: 20),
              )
            else if (isSkipped)
              SizedBox(
                width: 48,
                height: 48,
                child: Icon(Icons.fast_forward_rounded,
                    size: 20, color: c.textTertiary),
              )
            else
              Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  if (!isDone && !widget.isReadOnly)
                    SizedBox(
                      width: 40,
                      height: 48,
                      child: IconButton(
                        tooltip: 'Start Focus',
                        padding: EdgeInsets.zero,
                        onPressed: () {
                          HapticFeedback.selectionClick();
                          widget.onStartFocus();
                        },
                        icon: Icon(
                          Icons.play_circle_outline_rounded,
                          size: 20,
                          color: c.textSecondary,
                        ),
                      ),
                    ),
                  GestureDetector(
                    behavior: HitTestBehavior.opaque,
                    onTap: _handleToggle,
                    child: SizedBox(
                      width: 48,
                      height: 48,
                      child: Stack(
                        alignment: Alignment.center,
                        children: [
                          AnimatedBuilder(
                            animation: _sparkController,
                            builder: (_, __) {
                              if (_sparkController.value <= 0 ||
                                  _sparkController.value >= 1) {
                                return const SizedBox.shrink();
                              }
                              return RepaintBoundary(
                                child: CustomPaint(
                                  size: const Size(48, 48),
                                  painter: _SparkPainter(
                                    progress: _sparkController.value,
                                    accent: accent,
                                  ),
                                ),
                              );
                            },
                          ),
                          AnimatedContainer(
                            duration: const Duration(milliseconds: 180),
                            width: 30,
                            height: 30,
                            decoration: BoxDecoration(
                              color: isDone ? accent : Colors.transparent,
                              shape: BoxShape.circle,
                              border: Border.all(
                                width: 1.8,
                                color: isDone ? accent : c.border,
                              ),
                            ),
                            child: isDone
                                ? Icon(Icons.check_rounded,
                                    size: 17, color: c.onAccent)
                                : null,
                          ),
                        ],
                      ),
                    ),
                  ),
                ],
              ),
          ],
        ),
      ),
    );

    final swipeWrapped = widget.isReadOnly
        ? tileBody
        : Dismissible(
            key: ValueKey('swipe_${widget.item.id}'),
            background: Container(
              alignment: Alignment.centerLeft,
              padding: const EdgeInsets.only(left: 20),
              decoration: BoxDecoration(
                color: c.accentSoft,
                borderRadius: BorderRadius.circular(20),
              ),
              child: Row(
                children: [
                  Icon(Icons.check_circle_rounded, color: c.accent),
                  const SizedBox(width: 8),
                  Text(
                    isDone ? 'Undo' : 'Complete',
                    style: FormaTypography.labelLarge.copyWith(
                      color: c.accent,
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                ],
              ),
            ),
            secondaryBackground: Container(
              alignment: Alignment.centerRight,
              padding: const EdgeInsets.only(right: 20),
              decoration: BoxDecoration(
                color: c.surfaceVariant,
                borderRadius: BorderRadius.circular(20),
              ),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.end,
                children: [
                  Text(
                    'Focus',
                    style: FormaTypography.labelLarge.copyWith(
                      color: c.textPrimary,
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(width: 8),
                  Icon(Icons.timer_rounded, color: c.textPrimary),
                ],
              ),
            ),
            confirmDismiss: (direction) async {
              if (direction == DismissDirection.startToEnd) {
                _handleToggle();
              } else {
                HapticFeedback.selectionClick();
                widget.onStartFocus();
              }
              return false; // Keep item in place, perform action cleanly
            },
            child: tileBody,
          );

    return FormaStaggeredEntrance(
      index: widget.index,
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 4.5),
        child: widget.showTimelineSpine
            ? IntrinsicHeight(
                child: Row(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    // Structured-inspired Timeline Spine Column
                    SizedBox(
                      width: 46,
                      child: Column(
                        children: [
                          Text(
                            timeLabel.split(' ').first,
                            style: FormaTypography.tabular(
                              FormaTypography.labelSmall.copyWith(
                                color: isDone ? c.textTertiary : c.accent,
                                fontWeight: FontWeight.w700,
                                fontSize: 10.5,
                              ),
                            ),
                          ),
                          const SizedBox(height: 4),
                          Container(
                            width: 10,
                            height: 10,
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              color: isDone ? accent : c.background,
                              border: Border.all(color: accent, width: 2),
                            ),
                          ),
                          if (!widget.isLast)
                            Expanded(
                              child: Container(
                                width: 1.5,
                                margin: const EdgeInsets.symmetric(vertical: 4),
                                color: c.timelineLine,
                              ),
                            ),
                        ],
                      ),
                    ),
                    const SizedBox(width: 6),
                    Expanded(child: swipeWrapped),
                  ],
                ),
              )
            : swipeWrapped,
      ),
    );
  }
}

class _SparkPainter extends CustomPainter {
  const _SparkPainter({required this.progress, required this.accent});
  final double progress;
  final Color accent;

  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width / 2, size.height / 2);
    final radius = 12.0 + progress * 10.0;
    final alpha = (1.0 - progress).clamp(0.0, 1.0);
    for (var i = 0; i < 8; i++) {
      final angle = (i * 45.0 + 15.0) * pi / 180.0;
      final color = (i.isEven ? accent : FormaColorScheme.champagneGold)
          .withValues(alpha: alpha);
      canvas.drawCircle(
        Offset(
            center.dx + radius * cos(angle), center.dy + radius * sin(angle)),
        2.4 * (1.0 - progress),
        Paint()..color = color,
      );
    }
  }

  @override
  bool shouldRepaint(covariant _SparkPainter oldDelegate) =>
      oldDelegate.progress != progress;
}
