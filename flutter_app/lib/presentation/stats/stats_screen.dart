import 'dart:math';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:intl/intl.dart';
import '../../core/designsystem/components/forma_components.dart';
import '../../core/designsystem/forma_colors.dart';
import '../../core/designsystem/forma_icons.dart';
import '../../core/designsystem/forma_motion.dart';
import '../../core/designsystem/forma_theme.dart';
import '../../core/designsystem/forma_typography.dart';
import '../../core/motion/app_motion.dart';
import '../../core/utils/date_utils.dart';
import '../providers/app_providers.dart';

class StatsScreen extends ConsumerWidget {
  const StatsScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.formaColors;
    final stats = ref.watch(overallStatsProvider);
    final focusStats = ref.watch(focusStatsProvider).valueOrNull;
    final insights = ref.watch(mindfulInsightsProvider);
    final correlations = ref.watch(habitCorrelationsProvider);
    final retro = ref.watch(weeklyRetroProvider);

    final rate = stats.overallCompletionRate;
    final progress = (rate / 100.0).clamp(0.0, 1.0);
    final last7Days = stats.heatmapDays.length >= 7
        ? stats.heatmapDays.sublist(stats.heatmapDays.length - 7)
        : stats.heatmapDays;

    final story = stats.totalActiveHabits == 0 && stats.totalNegativeHabits == 0
        ? 'Complete a few days of rituals to illuminate your personal rhythm.'
        : (insights.insightsList.isNotEmpty
            ? insights.insightsList.first.description
            : 'Steady momentum across your core habits.');

    return Scaffold(
      backgroundColor: c.background,
      body: CustomScrollView(
        physics: AppMotion.scrollPhysics,
        scrollCacheExtent: const ScrollCacheExtent.pixels(500),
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
            title: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  'INSIGHTS',
                  style: FormaTypography.labelSmall.copyWith(
                    color: c.accent,
                    fontWeight: FontWeight.w700,
                    letterSpacing: 1.3,
                  ),
                ),
                Text(
                  'Rhythm & Momentum',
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

          // ── 1. Asymmetric 2x2 Bento Summary Hero (Opal / Apple Fitness style) ─
          SliverToBoxAdapter(
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 20),
              child: IntrinsicHeight(
                child: Row(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    // Left Tall Bento Card: Consistency Aura
                    Expanded(
                      flex: 11,
                      child: FormaCard(
                        padding: const EdgeInsets.all(18),
                        child: Column(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Row(
                              mainAxisAlignment: MainAxisAlignment.spaceBetween,
                              children: [
                                Text(
                                  'FLOW SCORE',
                                  style: FormaTypography.labelSmall.copyWith(
                                    color: c.accent,
                                    fontWeight: FontWeight.w700,
                                    letterSpacing: 1.0,
                                  ),
                                ),
                                Icon(Icons.auto_graph_rounded,
                                    size: 16, color: c.accent),
                              ],
                            ),
                            const SizedBox(height: 12),
                            RepaintBoundary(
                              child: SizedBox(
                                width: 104,
                                height: 104,
                                child: TweenAnimationBuilder<double>(
                                  tween: Tween(begin: 0, end: progress),
                                  duration: const Duration(milliseconds: 520),
                                  curve: AppMotion.entranceCurve,
                                  builder: (_, val, __) => Stack(
                                    alignment: Alignment.center,
                                    children: [
                                      CustomPaint(
                                        size: const Size(104, 104),
                                        painter: _ArcMeterPainter(
                                          progress: val,
                                          track: c.accentSoft,
                                          active: c.accent,
                                        ),
                                      ),
                                      Column(
                                        mainAxisSize: MainAxisSize.min,
                                        children: [
                                          Text(
                                            '$rate%',
                                            style: FormaTypography.tabular(
                                              FormaTypography.headlineLarge
                                                  .copyWith(
                                                color: c.textPrimary,
                                                fontWeight: FontWeight.w800,
                                              ),
                                            ),
                                          ),
                                          Text(
                                            '${stats.totalCompletedCount} done',
                                            style: FormaTypography.tabular(
                                              FormaTypography.labelSmall
                                                  .copyWith(
                                                color: c.textTertiary,
                                                fontSize: 10,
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
                            const SizedBox(height: 8),
                            Text(
                              'Best: ${insights.bestTimeOfDay.displayName}',
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              textAlign: TextAlign.center,
                              style: FormaTypography.labelSmall.copyWith(
                                color: c.textSecondary,
                                fontSize: 11,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                    const SizedBox(width: 12),
                    // Right Stacked Bento Tiles
                    Expanded(
                      flex: 9,
                      child: Column(
                        children: [
                          Expanded(
                            child: FormaCard(
                              padding: const EdgeInsets.all(15),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  Row(
                                    mainAxisAlignment:
                                        MainAxisAlignment.spaceBetween,
                                    children: [
                                      Text(
                                        'STREAK',
                                        style:
                                            FormaTypography.labelSmall.copyWith(
                                          color: c.textTertiary,
                                          fontWeight: FontWeight.w700,
                                        ),
                                      ),
                                      const Icon(
                                        Icons.local_fire_department_rounded,
                                        size: 16,
                                        color: FormaColorScheme.champagneGold,
                                      ),
                                    ],
                                  ),
                                  Text(
                                    '${stats.bestCurrentStreak}d',
                                    style: FormaTypography.tabular(
                                      FormaTypography.displayMedium.copyWith(
                                        color: c.textPrimary,
                                        fontWeight: FontWeight.w800,
                                      ),
                                    ),
                                  ),
                                  Text(
                                    'Record: ${stats.bestAllTimeStreak}d',
                                    style: FormaTypography.labelSmall.copyWith(
                                      color: c.textSecondary,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ),
                          const SizedBox(height: 12),
                          Expanded(
                            child: FormaCard(
                              padding: const EdgeInsets.all(15),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  Row(
                                    mainAxisAlignment:
                                        MainAxisAlignment.spaceBetween,
                                    children: [
                                      Text(
                                        'FOCUS TIME',
                                        style:
                                            FormaTypography.labelSmall.copyWith(
                                          color: c.textTertiary,
                                          fontWeight: FontWeight.w700,
                                        ),
                                      ),
                                      Icon(Icons.timer_rounded,
                                          size: 16, color: c.accent),
                                    ],
                                  ),
                                  Text(
                                    '${((focusStats?.thisWeekMinutes ?? 0) / 60.0).toStringAsFixed(1)}h',
                                    style: FormaTypography.tabular(
                                      FormaTypography.displayMedium.copyWith(
                                        color: c.textPrimary,
                                        fontWeight: FontWeight.w800,
                                      ),
                                    ),
                                  ),
                                  Text(
                                    'All-time: ${focusStats?.allTimeMinutes ?? 0}m',
                                    style: FormaTypography.labelSmall.copyWith(
                                      color: c.textSecondary,
                                    ),
                                  ),
                                ],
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

          // ── 2. 7-Day Smooth Capsule Bar Chart ───────────────────────────
          SliverToBoxAdapter(
            child: Padding(
              padding: const EdgeInsets.fromLTRB(20, 12, 20, 0),
              child: FormaCard(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Wrap(
                      alignment: WrapAlignment.spaceBetween,
                      crossAxisAlignment: WrapCrossAlignment.center,
                      spacing: 8,
                      runSpacing: 4,
                      children: [
                        Text(
                          'LAST 7 DAYS',
                          style: FormaTypography.labelSmall.copyWith(
                            color: c.textTertiary,
                            fontWeight: FontWeight.w700,
                            letterSpacing: 1.1,
                          ),
                        ),
                        Text(
                          '${retro.consistencyScore}% weekly score',
                          style: FormaTypography.tabular(
                            FormaTypography.labelSmall.copyWith(
                              color: c.accent,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 16),
                    SizedBox(
                      height: 112,
                      child: Row(
                        crossAxisAlignment: CrossAxisAlignment.end,
                        children: last7Days.map((day) {
                          final dt = FormaDateUtils.tryParseIso(day.date) ??
                              DateTime.now();
                          final letter =
                              DateFormat('E').format(dt).substring(0, 1);
                          final barH = (18 + 66 * day.intensity).toDouble();
                          return Expanded(
                            child: Column(
                              mainAxisAlignment: MainAxisAlignment.end,
                              children: [
                                Text(
                                  day.completedCount > 0
                                      ? '${day.completedCount}'
                                      : '',
                                  style: FormaTypography.tabular(
                                    FormaTypography.labelSmall.copyWith(
                                      color: c.textSecondary,
                                      fontSize: 10,
                                    ),
                                  ),
                                ),
                                const SizedBox(height: 4),
                                AnimatedContainer(
                                  duration: const Duration(milliseconds: 300),
                                  width: 22,
                                  height: barH,
                                  decoration: BoxDecoration(
                                    color: day.intensity > 0
                                        ? c.accent.withValues(
                                            alpha: 0.35 + 0.65 * day.intensity,
                                          )
                                        : c.surfaceVariant,
                                    borderRadius: BorderRadius.circular(11),
                                  ),
                                ),
                                const SizedBox(height: 6),
                                Text(
                                  letter,
                                  style: FormaTypography.labelSmall.copyWith(
                                    color: c.textTertiary,
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                              ],
                            ),
                          );
                        }).toList(),
                      ),
                    ),
                    const SizedBox(height: 14),
                    Container(
                      width: double.infinity,
                      padding: const EdgeInsets.all(12),
                      decoration: BoxDecoration(
                        color: c.accentSoft.withValues(alpha: 0.55),
                        borderRadius: BorderRadius.circular(14),
                      ),
                      child: Text(
                        story,
                        style: FormaTypography.bodySmall.copyWith(
                          color: c.textPrimary,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),

          // ── 3. Clean Monthly Bubble Matrix ──────────────────────────────
          SliverToBoxAdapter(
            child: Padding(
              padding: const EdgeInsets.fromLTRB(20, 12, 20, 0),
              child: FormaCard(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      '${stats.monthName.toUpperCase()} CONSISTENCY',
                      style: FormaTypography.labelSmall.copyWith(
                        color: c.textTertiary,
                        fontWeight: FontWeight.w700,
                        letterSpacing: 1.1,
                      ),
                    ),
                    const SizedBox(height: 12),
                    GridView.builder(
                      shrinkWrap: true,
                      physics: const NeverScrollableScrollPhysics(),
                      gridDelegate:
                          const SliverGridDelegateWithFixedCrossAxisCount(
                        crossAxisCount: 7,
                        crossAxisSpacing: 8,
                        mainAxisSpacing: 8,
                      ),
                      itemCount: stats.monthHeatmapDays.length,
                      itemBuilder: (_, idx) {
                        final day = stats.monthHeatmapDays[idx];
                        final fill = day.intensity <= 0
                            ? c.surfaceVariant
                            : c.accent.withValues(
                                alpha: (0.28 + 0.72 * day.intensity)
                                    .clamp(0.2, 1.0),
                              );
                        return Container(
                          decoration: BoxDecoration(
                            color: fill,
                            shape: BoxShape.circle,
                          ),
                          alignment: Alignment.center,
                          child: Text(
                            '${day.dayOfMonth}',
                            style: FormaTypography.tabular(
                              FormaTypography.labelSmall.copyWith(
                                fontSize: 10.5,
                                fontWeight: FontWeight.w700,
                                color: day.intensity > 0.55
                                    ? c.onAccent
                                    : c.textSecondary,
                              ),
                            ),
                          ),
                        );
                      },
                    ),
                  ],
                ),
              ),
            ),
          ),

          if (correlations.isNotEmpty)
            SliverToBoxAdapter(
              child: Padding(
                padding: const EdgeInsets.fromLTRB(20, 12, 20, 0),
                child: FormaCard(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'DISCOVERED SYNERGIES',
                        style: FormaTypography.labelSmall.copyWith(
                          color: c.accent,
                          fontWeight: FontWeight.w700,
                          letterSpacing: 1.1,
                        ),
                      ),
                      const SizedBox(height: 8),
                      ...correlations.map(
                        (corr) => Padding(
                          padding: const EdgeInsets.only(bottom: 6),
                          child: Row(
                            children: [
                              Icon(FormaIcons.getIcon(corr.primaryHabitIcon),
                                  size: 15, color: c.accent),
                              const SizedBox(width: 8),
                              Expanded(
                                child: Text(
                                  corr.insightSummary,
                                  style: FormaTypography.bodySmall.copyWith(
                                    color: c.textPrimary,
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),

          if (stats.perHabitStats.isNotEmpty)
            SliverList.builder(
              itemCount: stats.perHabitStats.length,
              itemBuilder: (_, idx) {
                final item = stats.perHabitStats[idx];
                final accent = parseColorHex(item.habitColor) ?? c.accent;
                return FormaStaggeredEntrance(
                  index: idx,
                  child: Padding(
                    padding: const EdgeInsets.fromLTRB(20, 10, 20, 0),
                    child: FormaCard(
                      padding: const EdgeInsets.all(14),
                      child: Row(
                        children: [
                          Container(
                            width: 40,
                            height: 40,
                            decoration: BoxDecoration(
                              color: accent.withValues(alpha: 0.14),
                              borderRadius: BorderRadius.circular(12),
                            ),
                            child: Icon(
                              FormaIcons.getIcon(
                                item.habitIcon,
                                fallbackTitle: item.habitName,
                              ),
                              color: accent,
                              size: 20,
                            ),
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  item.habitName,
                                  style: FormaTypography.titleSmall.copyWith(
                                    color: c.textPrimary,
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                                Text(
                                  '${item.totalCompletions} completions · Best ${item.longestStreak}d',
                                  style: FormaTypography.bodySmall.copyWith(
                                    color: c.textSecondary,
                                  ),
                                ),
                              ],
                            ),
                          ),
                          Text(
                            '${item.completionRatePercentage}%',
                            style: FormaTypography.tabular(
                              FormaTypography.titleMedium.copyWith(
                                color: accent,
                                fontWeight: FontWeight.w800,
                              ),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                );
              },
            ),

          const SliverToBoxAdapter(child: SizedBox(height: 120)),
        ],
      ),
    );
  }
}

class _ArcMeterPainter extends CustomPainter {
  const _ArcMeterPainter({
    required this.progress,
    required this.track,
    required this.active,
  });

  final double progress;
  final Color track;
  final Color active;

  @override
  void paint(Canvas canvas, Size size) {
    const sw = 9.0;
    final rect =
        Rect.fromLTWH(sw / 2, sw / 2, size.width - sw, size.height - sw);
    const start = 140 * pi / 180;
    const sweep = 260 * pi / 180;
    canvas.drawArc(
      rect,
      start,
      sweep,
      false,
      Paint()
        ..color = track
        ..style = PaintingStyle.stroke
        ..strokeWidth = sw
        ..strokeCap = StrokeCap.round,
    );
    if (progress > 0) {
      canvas.drawArc(
        rect,
        start,
        sweep * progress,
        false,
        Paint()
          ..color = active
          ..style = PaintingStyle.stroke
          ..strokeWidth = sw
          ..strokeCap = StrokeCap.round,
      );
    }
  }

  @override
  bool shouldRepaint(covariant _ArcMeterPainter oldDelegate) =>
      oldDelegate.progress != progress || oldDelegate.active != active;
}
