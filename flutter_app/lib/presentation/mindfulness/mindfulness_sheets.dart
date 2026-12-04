import 'dart:async';
import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/designsystem/forma_theme.dart';
import '../../core/designsystem/forma_typography.dart';
import '../../core/designsystem/components/forma_components.dart';
import '../../core/motion/app_motion.dart';
import '../../core/utils/date_utils.dart';
import '../../domain/models/schedule_and_reflection.dart';
import '../providers/app_providers.dart';

class BreathingExerciseSheet extends StatefulWidget {
  const BreathingExerciseSheet({
    super.key,
    this.habitName,
    this.onCompleteReset,
  });

  final String? habitName;
  final VoidCallback? onCompleteReset;

  @override
  State<BreathingExerciseSheet> createState() => _BreathingExerciseSheetState();
}

class _BreathingExerciseSheetState extends State<BreathingExerciseSheet> {
  static const int _targetSec = 60;
  int _elapsedSec = 0;
  final bool _running = true;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _timer = Timer.periodic(const Duration(seconds: 1), (t) {
      if (!mounted || !_running) return;
      setState(() => _elapsedSec += 1);
      if (_elapsedSec % 4 == 0) HapticFeedback.selectionClick();
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final phaseSec = _elapsedSec % 16;
    final phaseLabel = phaseSec < 4
        ? 'Inhale Slowly'
        : (phaseSec < 8
            ? 'Hold Still'
            : (phaseSec < 12 ? 'Exhale Calmly' : 'Rest Empty'));
    final scale = phaseSec < 8 ? 1.24 : 0.90;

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
              'BOX BREATHING · 4-4-4-4',
              style: FormaTypography.labelSmall.copyWith(
                color: c.accent,
                fontWeight: FontWeight.w700,
                letterSpacing: 1.2,
              ),
            ),
            const SizedBox(height: 6),
            Text(
              widget.habitName != null
                  ? 'Pause For ${widget.habitName}'
                  : '1-Minute Calm Reset',
              textAlign: TextAlign.center,
              style: FormaTypography.headlineSmall.copyWith(
                color: c.textPrimary,
                fontWeight: FontWeight.w700,
              ),
            ),
            const SizedBox(height: 6),
            Text(
              '${(_targetSec - _elapsedSec).clamp(0, _targetSec)}s remaining',
              style: FormaTypography.tabular(
                FormaTypography.labelSmall.copyWith(color: c.textSecondary),
              ),
            ),
            const SizedBox(height: 28),
            SizedBox(
              height: 160,
              child: Center(
                child: AnimatedScale(
                  scale: scale,
                  duration: const Duration(milliseconds: 3600),
                  curve: Curves.easeInOut,
                  child: Container(
                    width: 116,
                    height: 116,
                    decoration: BoxDecoration(
                      shape: BoxShape.circle,
                      color: c.accentSoft,
                      border: Border.all(color: c.accent, width: 2.5),
                    ),
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Icon(Icons.air_rounded, color: c.accent, size: 28),
                        const SizedBox(height: 4),
                        Text(
                          phaseLabel,
                          textAlign: TextAlign.center,
                          style: FormaTypography.labelSmall.copyWith(
                            color: c.textPrimary,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ),
            const SizedBox(height: 24),
            FormaButton(
              text: widget.onCompleteReset != null
                  ? 'Steady & Continue'
                  : 'Complete Session',
              fullWidth: true,
              onClick: () {
                widget.onCompleteReset?.call();
                Navigator.pop(context);
              },
            ),
          ],
        ),
      ),
    );
  }
}

/// Unified, simple 1-screen Daily Check-in for gratitude/intention & calm score.
class DailyReflectionSheet extends ConsumerStatefulWidget {
  const DailyReflectionSheet({super.key});

  @override
  ConsumerState<DailyReflectionSheet> createState() =>
      _DailyReflectionSheetState();
}

class _DailyReflectionSheetState extends ConsumerState<DailyReflectionSheet> {
  final _noteCtrl = TextEditingController();
  int _peaceRating = 4;

  @override
  void dispose() {
    _noteCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final todayIso = FormaDateUtils.formatDateIso(FormaDateUtils.today());
    return AnimatedPadding(
      duration: AppMotion.microDuration,
      curve: AppMotion.entranceCurve,
      padding: EdgeInsets.only(bottom: MediaQuery.viewInsetsOf(context).bottom),
      child: Container(
        decoration: BoxDecoration(
          color: c.surface,
          borderRadius: const BorderRadius.vertical(top: Radius.circular(28)),
        ),
        padding: const EdgeInsets.fromLTRB(24, 14, 24, 28),
        child: SafeArea(
          top: false,
          child: SingleChildScrollView(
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
                const SizedBox(height: 16),
                Text(
                  'DAILY CHECK-IN',
                  style: FormaTypography.labelSmall.copyWith(
                    color: c.accent,
                    fontWeight: FontWeight.w700,
                    letterSpacing: 1.2,
                  ),
                ),
                Text(
                  'How Did Today Feel?',
                  style: FormaTypography.headlineSmall.copyWith(
                    color: c.textPrimary,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 14),
                Text(
                  'CALM RATING ($_peaceRating / 5)',
                  style: FormaTypography.labelSmall.copyWith(
                    color: c.textTertiary,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 8),
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: List.generate(5, (idx) {
                    final score = idx + 1;
                    final sel = _peaceRating == score;
                    return InkWell(
                      borderRadius: BorderRadius.circular(24),
                      onTap: () {
                        HapticFeedback.selectionClick();
                        setState(() => _peaceRating = score);
                      },
                      child: Container(
                        width: 48,
                        height: 48,
                        decoration: BoxDecoration(
                          color: sel ? c.accent : c.surfaceVariant,
                          shape: BoxShape.circle,
                        ),
                        alignment: Alignment.center,
                        child: Text(
                          '$score',
                          style: FormaTypography.tabular(
                            FormaTypography.titleMedium.copyWith(
                              color: sel ? c.onAccent : c.textPrimary,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ),
                      ),
                    );
                  }),
                ),
                const SizedBox(height: 14),
                TextField(
                  controller: _noteCtrl,
                  maxLines: 3,
                  decoration: InputDecoration(
                    hintText:
                        'One small win, focus, or moment you appreciated...',
                    filled: true,
                    fillColor: c.surfaceVariant.withValues(alpha: 0.6),
                    border: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(14),
                      borderSide: BorderSide.none,
                    ),
                  ),
                ),
                const SizedBox(height: 20),
                FormaButton(
                  text: 'Save Check-In',
                  fullWidth: true,
                  onClick: () async {
                    final existing = await ref
                        .read(reflectionRepositoryProvider)
                        .getReflectionDirect(todayIso);
                    final note = _noteCtrl.text.trim();
                    final updated =
                        (existing ?? DailyReflection(date: todayIso)).copyWith(
                      gratitudeNote: note,
                      mindfulnessScore: _peaceRating,
                      isMorningCompleted: true,
                      isEveningCompleted: true,
                    );
                    await ref
                        .read(reflectionRepositoryProvider)
                        .saveReflection(updated);
                    if (context.mounted) Navigator.pop(context);
                  },
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
