import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import '../../../core/designsystem/forma_colors.dart';
import '../../../core/designsystem/forma_motion.dart';
import '../../../core/designsystem/forma_theme.dart';
import '../../../core/designsystem/forma_typography.dart';
import '../../../core/motion/app_motion.dart';

/// Compact 2-tile Asymmetric Bento Pulse Row (Progress Ring + 1-Tap Calm Studio).
class DailyPulseBento extends StatelessWidget {
  const DailyPulseBento({
    super.key,
    required this.completedCount,
    required this.totalCount,
    required this.onOpenCalmStudio,
  });

  final int completedCount;
  final int totalCount;
  final VoidCallback onOpenCalmStudio;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final progress =
        totalCount > 0 ? (completedCount / totalCount).clamp(0.0, 1.0) : 0.0;
    final isAllDone = totalCount > 0 && completedCount == totalCount;
    final pct = (progress * 100).round();
    final ringColor = isAllDone ? FormaColorScheme.champagneGold : c.accent;

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 20),
      child: Row(
        children: [
          // Left Bento Tile: Daily Momentum Progress (~63%)
          Expanded(
            flex: 17,
            child: AnimatedContainer(
              duration: const Duration(milliseconds: 300),
              height: 92,
              padding: const EdgeInsets.all(14),
              decoration: BoxDecoration(
                color:
                    isAllDone ? c.accentSoft.withValues(alpha: 0.7) : c.surface,
                borderRadius: BorderRadius.circular(22),
                border: Border.all(
                  color: isAllDone
                      ? FormaColorScheme.champagneGold.withValues(alpha: 0.55)
                      : c.border.withValues(alpha: 0.65),
                ),
                boxShadow: [
                  BoxShadow(
                    color: c.textPrimary.withValues(alpha: 0.04),
                    blurRadius: 12,
                    offset: const Offset(0, 4),
                  ),
                ],
              ),
              child: Row(
                children: [
                  RepaintBoundary(
                    child: SizedBox(
                      width: 50,
                      height: 50,
                      child: TweenAnimationBuilder<double>(
                        tween: Tween(begin: 0, end: progress),
                        duration: const Duration(milliseconds: 420),
                        curve: AppMotion.entranceCurve,
                        builder: (_, val, __) => Stack(
                          alignment: Alignment.center,
                          children: [
                            SizedBox(
                              width: 50,
                              height: 50,
                              child: CircularProgressIndicator(
                                value: val,
                                strokeWidth: 5,
                                strokeCap: StrokeCap.round,
                                backgroundColor:
                                    c.accent.withValues(alpha: 0.12),
                                valueColor: AlwaysStoppedAnimation(ringColor),
                              ),
                            ),
                            Text(
                              '$pct%',
                              style: FormaTypography.tabular(
                                FormaTypography.labelSmall.copyWith(
                                  fontWeight: FontWeight.w800,
                                  color: c.textPrimary,
                                  fontSize: 11.5,
                                ),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Text(
                          isAllDone ? 'All Complete' : 'Daily Flow',
                          style: FormaTypography.labelSmall.copyWith(
                            color: ringColor,
                            fontWeight: FontWeight.w700,
                            letterSpacing: 0.6,
                            fontSize: 10.5,
                          ),
                        ),
                        const SizedBox(height: 2),
                        Text(
                          totalCount == 0
                              ? 'Open canvas'
                              : '$completedCount of $totalCount done',
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: FormaTypography.tabular(
                            FormaTypography.titleMedium.copyWith(
                              color: c.textPrimary,
                              fontWeight: FontWeight.w800,
                              fontSize: 15,
                            ),
                          ),
                        ),
                        const SizedBox(height: 6),
                        ClipRRect(
                          borderRadius: BorderRadius.circular(99),
                          child: LinearProgressIndicator(
                            minHeight: 4,
                            value: progress,
                            backgroundColor: c.surfaceVariant,
                            valueColor: AlwaysStoppedAnimation(ringColor),
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(width: 10),
          // Right Bento Tile: 1-Tap Sanctuary Studio (~37%)
          Expanded(
            flex: 10,
            child: FormaPressEffect(
              targetScale: 0.94,
              onTap: () {
                HapticFeedback.selectionClick();
                onOpenCalmStudio();
              },
              child: Container(
                height: 92,
                padding: const EdgeInsets.all(14),
                decoration: BoxDecoration(
                  color: c.accentSoft.withValues(alpha: 0.65),
                  borderRadius: BorderRadius.circular(22),
                  border: Border.all(
                    color: c.accent.withValues(alpha: 0.25),
                  ),
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Container(
                      width: 32,
                      height: 32,
                      decoration: BoxDecoration(
                        color: c.surface,
                        shape: BoxShape.circle,
                      ),
                      child: Icon(Icons.spa_rounded, size: 17, color: c.accent),
                    ),
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        Expanded(
                          child: Text(
                            'Calm\nStudio',
                            style: FormaTypography.labelLarge.copyWith(
                              color: c.textPrimary,
                              fontWeight: FontWeight.w700,
                              height: 1.15,
                              fontSize: 12.5,
                            ),
                          ),
                        ),
                        Icon(
                          Icons.arrow_forward_rounded,
                          size: 16,
                          color: c.accent,
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

/// Clean, streamlined 3-item quick sanctuary sheet (Focus Timer, 1-Min Breathe, Daily Check-In).
class QuickSanctuarySheet extends StatelessWidget {
  const QuickSanctuarySheet({
    super.key,
    required this.onFocusTimer,
    required this.onBreathe,
    required this.onCheckIn,
  });

  final VoidCallback onFocusTimer;
  final VoidCallback onBreathe;
  final VoidCallback onCheckIn;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final items = [
      (
        Icons.timer_rounded,
        'Focus Timer',
        'Distraction-free session with presets',
        onFocusTimer,
      ),
      (
        Icons.air_rounded,
        '1-Minute Breathe',
        'Calm 4-4-4-4 box breathing reset',
        onBreathe,
      ),
      (
        Icons.edit_note_rounded,
        'Daily Check-In',
        'Quick gratitude note & calm rating',
        onCheckIn,
      ),
    ];

    return Container(
      decoration: BoxDecoration(
        color: c.surface,
        borderRadius: const BorderRadius.vertical(top: Radius.circular(28)),
      ),
      padding: const EdgeInsets.fromLTRB(20, 12, 20, 28),
      child: SafeArea(
        top: false,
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
            Text(
              'CALM STUDIO',
              style: FormaTypography.labelSmall.copyWith(
                color: c.accent,
                fontWeight: FontWeight.w700,
                letterSpacing: 1.2,
              ),
            ),
            Text(
              'Quick Sanctuary Tools',
              style: FormaTypography.headlineSmall.copyWith(
                color: c.textPrimary,
                fontWeight: FontWeight.w700,
              ),
            ),
            const SizedBox(height: 14),
            ...items.map((entry) {
              return Padding(
                padding: const EdgeInsets.only(bottom: 10),
                child: FormaPressEffect(
                  targetScale: 0.97,
                  onTap: () {
                    Navigator.pop(context);
                    entry.$4();
                  },
                  child: Container(
                    constraints: const BoxConstraints(minHeight: 64),
                    padding: const EdgeInsets.symmetric(
                      horizontal: 14,
                      vertical: 12,
                    ),
                    decoration: BoxDecoration(
                      color: c.surfaceVariant.withValues(alpha: 0.5),
                      borderRadius: BorderRadius.circular(18),
                      border: Border.all(
                        color: c.border.withValues(alpha: 0.55),
                      ),
                    ),
                    child: Row(
                      children: [
                        Container(
                          width: 42,
                          height: 42,
                          decoration: BoxDecoration(
                            color: c.accentSoft,
                            borderRadius: BorderRadius.circular(12),
                          ),
                          child: Icon(entry.$1, size: 21, color: c.accent),
                        ),
                        const SizedBox(width: 14),
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                entry.$2,
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: FormaTypography.titleMedium.copyWith(
                                  color: c.textPrimary,
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                              Text(
                                entry.$3,
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: FormaTypography.bodySmall.copyWith(
                                  color: c.textSecondary,
                                  fontSize: 12,
                                ),
                              ),
                            ],
                          ),
                        ),
                        Icon(
                          Icons.chevron_right_rounded,
                          size: 20,
                          color: c.textTertiary,
                        ),
                      ],
                    ),
                  ),
                ),
              );
            }),
          ],
        ),
      ),
    );
  }
}
