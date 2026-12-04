import 'dart:async';
import 'package:material_ui/material_ui.dart';
import '../../../core/designsystem/forma_colors.dart';
import '../../../core/designsystem/forma_theme.dart';
import '../../../core/designsystem/forma_typography.dart';

class DynamicStreakIsland extends StatefulWidget {
  const DynamicStreakIsland({
    super.key,
    required this.visible,
    required this.habitTitle,
    required this.streakCount,
    required this.onDismiss,
  });

  final bool visible;
  final String habitTitle;
  final int streakCount;
  final VoidCallback onDismiss;

  @override
  State<DynamicStreakIsland> createState() => _DynamicStreakIslandState();
}

class _DynamicStreakIslandState extends State<DynamicStreakIsland> {
  Timer? _autoDismiss;

  @override
  void didUpdateWidget(covariant DynamicStreakIsland oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.visible && !oldWidget.visible) {
      _autoDismiss?.cancel();
      _autoDismiss = Timer(const Duration(milliseconds: 2600), () {
        if (mounted) widget.onDismiss();
      });
    }
  }

  @override
  void dispose() {
    _autoDismiss?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    return RepaintBoundary(
      child: AnimatedSlide(
        offset: widget.visible ? Offset.zero : const Offset(0, -1.5),
        duration: const Duration(milliseconds: 280),
        curve: const Cubic(0.18, 0.90, 0.25, 1.0),
        child: AnimatedOpacity(
          opacity: widget.visible ? 1.0 : 0.0,
          duration: const Duration(milliseconds: 200),
          curve: Curves.easeOutCubic,
          child: SafeArea(
            bottom: false,
            child: Padding(
              padding: const EdgeInsets.only(top: 10, left: 20, right: 20),
              child: GestureDetector(
                onTap: widget.onDismiss,
                child: Container(
                  padding:
                      const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
                  decoration: BoxDecoration(
                    color: c.surface,
                    borderRadius: BorderRadius.circular(24),
                    border: Border.all(
                      color: FormaColorScheme.champagneGold
                          .withValues(alpha: 0.55),
                      width: 1.2,
                    ),
                    boxShadow: [
                      BoxShadow(
                        color: Colors.black.withValues(alpha: 0.14),
                        blurRadius: 18,
                        offset: const Offset(0, 6),
                      ),
                    ],
                  ),
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Container(
                        width: 28,
                        height: 28,
                        decoration: BoxDecoration(
                          color: FormaColorScheme.champagneGold
                              .withValues(alpha: 0.18),
                          shape: BoxShape.circle,
                        ),
                        child: const Icon(
                          Icons.local_fire_department_rounded,
                          size: 16,
                          color: FormaColorScheme.champagneGold,
                        ),
                      ),
                      const SizedBox(width: 10),
                      Flexible(
                        child: Column(
                          mainAxisSize: MainAxisSize.min,
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              '${widget.habitTitle} Completed',
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: FormaTypography.labelLarge.copyWith(
                                color: c.textPrimary,
                                fontWeight: FontWeight.w700,
                                fontSize: 12.5,
                              ),
                            ),
                            Text(
                              '${widget.streakCount}-day sanctuary momentum',
                              style: FormaTypography.tabular(
                                FormaTypography.labelSmall.copyWith(
                                  color: FormaColorScheme.champagneGold,
                                  fontWeight: FontWeight.w700,
                                  fontSize: 10.5,
                                ),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class TodayEmptyState extends StatelessWidget {
  const TodayEmptyState({
    super.key,
    required this.onBuildHabit,
    required this.onBreakHabit,
    this.isReadOnly = false,
  });

  final VoidCallback onBuildHabit;
  final VoidCallback onBreakHabit;
  final bool isReadOnly;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 20),
      child: Container(
        padding: const EdgeInsets.all(24),
        decoration: BoxDecoration(
          color: c.surface,
          borderRadius: BorderRadius.circular(24),
          border: Border.all(color: c.border.withValues(alpha: 0.65)),
        ),
        child: Column(
          children: [
            Container(
              width: 58,
              height: 58,
              decoration: BoxDecoration(
                color: c.accentSoft,
                shape: BoxShape.circle,
              ),
              child: Icon(Icons.spa_rounded, size: 28, color: c.accent),
            ),
            const SizedBox(height: 16),
            Text(
              isReadOnly ? 'Quiet Archive Day' : 'An Open Sanctuary Ahead',
              style: FormaTypography.titleLarge.copyWith(
                fontWeight: FontWeight.w700,
                color: c.textPrimary,
              ),
            ),
            const SizedBox(height: 6),
            Text(
              isReadOnly
                  ? 'No rituals were scheduled for this date.'
                  : 'Craft a daily build ritual or establish a mindful boundary to shape your flow.',
              textAlign: TextAlign.center,
              style: FormaTypography.bodySmall.copyWith(
                color: c.textSecondary,
                height: 1.45,
              ),
            ),
            if (!isReadOnly) ...[
              const SizedBox(height: 20),
              Row(
                children: [
                  Expanded(
                    child: GestureDetector(
                      onTap: onBuildHabit,
                      child: Container(
                        height: 48,
                        decoration: BoxDecoration(
                          color: c.accent,
                          borderRadius: BorderRadius.circular(14),
                        ),
                        alignment: Alignment.center,
                        child: Row(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Icon(Icons.add_rounded,
                                size: 17, color: c.onAccent),
                            const SizedBox(width: 5),
                            Text(
                              'Build Ritual',
                              style: FormaTypography.labelLarge.copyWith(
                                color: c.onAccent,
                                fontWeight: FontWeight.w700,
                                fontSize: 13,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: GestureDetector(
                      onTap: onBreakHabit,
                      child: Container(
                        height: 48,
                        decoration: BoxDecoration(
                          color: c.surfaceVariant,
                          borderRadius: BorderRadius.circular(14),
                          border: Border.all(color: c.border),
                        ),
                        alignment: Alignment.center,
                        child: Row(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Icon(Icons.shield_rounded,
                                size: 16, color: c.textPrimary),
                            const SizedBox(width: 5),
                            Text(
                              'Break Habit',
                              style: FormaTypography.labelLarge.copyWith(
                                color: c.textPrimary,
                                fontWeight: FontWeight.w700,
                                fontSize: 13,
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
          ],
        ),
      ),
    );
  }
}
