import 'dart:async';
import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/designsystem/forma_motion.dart';
import '../../core/designsystem/forma_theme.dart';
import '../../core/designsystem/forma_typography.dart';
import '../../core/designsystem/components/forma_components.dart';
import '../../core/motion/app_motion.dart';
import '../../core/utils/date_utils.dart';
import '../providers/app_providers.dart';

class FocusTimerScreen extends ConsumerStatefulWidget {
  const FocusTimerScreen({
    super.key,
    required this.itemId,
    required this.title,
    required this.durationMinutes,
    required this.isHabit,
  });

  final String itemId;
  final String title;
  final int durationMinutes;
  final bool isHabit;

  @override
  ConsumerState<FocusTimerScreen> createState() => _FocusTimerScreenState();
}

class _FocusTimerScreenState extends ConsumerState<FocusTimerScreen> {
  static const _presets = [15, 25, 45];
  late int _selectedMinutes;
  late int _totalSeconds;
  late int _remainingSeconds;
  int _elapsedSeconds = 0;
  bool _isRunning = true;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _selectedMinutes = widget.durationMinutes.clamp(1, 180);
    _totalSeconds = _selectedMinutes * 60;
    _remainingSeconds = _totalSeconds;
    _startTicker();
  }

  void _startTicker() {
    _timer?.cancel();
    _timer = Timer.periodic(const Duration(seconds: 1), (t) {
      if (!mounted || !_isRunning) return;
      if (_remainingSeconds <= 1) {
        t.cancel();
        HapticFeedback.heavyImpact();
        setState(() {
          _remainingSeconds = 0;
          _isRunning = false;
        });
        _saveAndExit(completedNaturally: true);
      } else {
        setState(() {
          _remainingSeconds -= 1;
          _elapsedSeconds += 1;
        });
      }
    });
  }

  void _applyPreset(int minutes) {
    HapticFeedback.selectionClick();
    setState(() {
      _selectedMinutes = minutes;
      _totalSeconds = minutes * 60;
      _remainingSeconds = _totalSeconds;
      _elapsedSeconds = 0;
    });
  }

  Future<void> _confirmExit() async {
    if (_elapsedSeconds < 10) {
      await _saveAndExit(completedNaturally: false);
      return;
    }
    final action = await showDialog<String>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('End Focus Session?'),
        content: Text(
          'Save ${_elapsedSeconds ~/ 60}m ${_elapsedSeconds % 60}s of focus progress before leaving?',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx, 'discard'),
            child: const Text('Discard'),
          ),
          TextButton(
            onPressed: () => Navigator.pop(ctx, 'stay'),
            child: const Text('Keep Focusing'),
          ),
          TextButton(
            onPressed: () => Navigator.pop(ctx, 'save'),
            child: const Text('Save & Exit'),
          ),
        ],
      ),
    );
    if (!mounted) return;
    if (action == 'save') {
      await _saveAndExit(completedNaturally: false);
    } else if (action == 'discard') {
      _timer?.cancel();
      Navigator.pop(context);
    }
  }

  Future<void> _saveAndExit({bool completedNaturally = false}) async {
    _timer?.cancel();
    final todayIso = FormaDateUtils.formatDateIso(FormaDateUtils.today());
    if (_elapsedSeconds > 0 && widget.itemId != 'quick') {
      await ref.read(focusTrackerRepositoryProvider).recordFocusSession(
            itemId: widget.itemId,
            itemTitle: widget.title,
            secondsSpent: _elapsedSeconds,
            isHabit: widget.isHabit,
            dateIso: todayIso,
          );
    } else if (_elapsedSeconds > 0) {
      await ref.read(focusTrackerRepositoryProvider).recordFocusSession(
            itemId: 'quick_focus',
            itemTitle: widget.title,
            secondsSpent: _elapsedSeconds,
            isHabit: false,
            dateIso: todayIso,
          );
    }
    if (completedNaturally && widget.itemId != 'quick') {
      if (widget.isHabit) {
        await ref
            .read(habitRepositoryProvider)
            .toggleCompletion(widget.itemId, todayIso, false);
      } else {
        await ref
            .read(timelineRepositoryProvider)
            .toggleCompletion(widget.itemId, true);
      }
    }
    if (mounted) Navigator.pop(context);
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final mins = (_remainingSeconds ~/ 60).toString().padLeft(2, '0');
    final secs = (_remainingSeconds % 60).toString().padLeft(2, '0');
    final progress = _totalSeconds > 0
        ? (1.0 - (_remainingSeconds / _totalSeconds)).clamp(0.0, 1.0)
        : 0.0;

    return PopScope(
      canPop: false,
      onPopInvokedWithResult: (didPop, _) {
        if (!didPop) _confirmExit();
      },
      child: Scaffold(
        backgroundColor: c.background,
        body: SafeArea(
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    FormaPressEffect(
                      onTap: _confirmExit,
                      child: Container(
                        width: 48,
                        height: 48,
                        decoration: BoxDecoration(
                          color: c.surfaceVariant,
                          shape: BoxShape.circle,
                        ),
                        child: Icon(Icons.close_rounded, color: c.textPrimary),
                      ),
                    ),
                    Text(
                      'FOCUS TIMER',
                      style: FormaTypography.labelSmall.copyWith(
                        color: c.accent,
                        fontWeight: FontWeight.w700,
                        letterSpacing: 1.4,
                      ),
                    ),
                    const SizedBox(width: 48),
                  ],
                ),
                const Spacer(),
                Hero(
                  tag: 'hero_tile_${widget.itemId}',
                  flightShuttleBuilder: formaHeroFlightBuilder,
                  child: Container(
                    width: 52,
                    height: 52,
                    decoration: BoxDecoration(
                      color: c.accentSoft,
                      borderRadius: BorderRadius.circular(16),
                    ),
                    child: Icon(Icons.timer_rounded, size: 26, color: c.accent),
                  ),
                ),
                const SizedBox(height: 16),
                Text(
                  widget.title,
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                  textAlign: TextAlign.center,
                  style: FormaTypography.headlineMedium.copyWith(
                    color: c.textPrimary,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 28),
                RepaintBoundary(
                  child: SizedBox(
                    width: 236,
                    height: 236,
                    child: Stack(
                      alignment: Alignment.center,
                      children: [
                        SizedBox(
                          width: 236,
                          height: 236,
                          child: CircularProgressIndicator(
                            value: progress,
                            strokeWidth: 10,
                            strokeCap: StrokeCap.round,
                            backgroundColor: c.accentSoft,
                            valueColor: AlwaysStoppedAnimation(c.accent),
                          ),
                        ),
                        Column(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Text(
                              '$mins:$secs',
                              style: FormaTypography.tabular(
                                FormaTypography.displayLarge.copyWith(
                                  fontSize: 48,
                                  color: c.textPrimary,
                                  fontWeight: FontWeight.w800,
                                ),
                              ),
                            ),
                            Text(
                              _isRunning ? 'Focusing' : 'Paused',
                              style: FormaTypography.labelMedium.copyWith(
                                color: c.accent,
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 24),
                Wrap(
                  spacing: 10,
                  runSpacing: 8,
                  alignment: WrapAlignment.center,
                  children: _presets.map((m) {
                    final sel = _selectedMinutes == m;
                    return FormaPressEffect(
                      onTap: () => _applyPreset(m),
                      child: Container(
                        constraints:
                            const BoxConstraints(minWidth: 64, minHeight: 44),
                        padding: const EdgeInsets.symmetric(
                            horizontal: 16, vertical: 10),
                        decoration: BoxDecoration(
                          color: sel ? c.accentSoft : c.surface,
                          borderRadius: BorderRadius.circular(14),
                          border: Border.all(
                            color: sel
                                ? c.accent
                                : c.border.withValues(alpha: 0.6),
                          ),
                        ),
                        child: Text(
                          '${m}m',
                          textAlign: TextAlign.center,
                          style: FormaTypography.tabular(
                            FormaTypography.labelLarge.copyWith(
                              color: sel ? c.accent : c.textSecondary,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ),
                      ),
                    );
                  }).toList(),
                ),
                const Spacer(),
                Row(
                  children: [
                    Expanded(
                      child: FormaButton(
                        text: _isRunning ? 'Pause' : 'Resume',
                        style: FormaButtonStyle.outline,
                        onClick: () {
                          HapticFeedback.selectionClick();
                          setState(() => _isRunning = !_isRunning);
                        },
                      ),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: FormaButton(
                        text: 'Finish & Save',
                        onClick: () => _saveAndExit(completedNaturally: true),
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
