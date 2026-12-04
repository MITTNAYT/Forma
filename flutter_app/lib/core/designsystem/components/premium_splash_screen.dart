import 'dart:async';
import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import '../../motion/app_motion.dart';
import '../forma_theme.dart';
import '../forma_typography.dart';
import 'forma_emblem.dart';

/// Crisp, GPU-composited Sanctuary opening sequence using [FadeTransition]
/// and [SlideTransition] (zero offscreen `Opacity` `saveLayer` passes).
class PremiumSplashScreen extends StatefulWidget {
  const PremiumSplashScreen({
    super.key,
    required this.onAnimationFinished,
  });

  final VoidCallback onAnimationFinished;

  @override
  State<PremiumSplashScreen> createState() => _PremiumSplashScreenState();
}

class _PremiumSplashScreenState extends State<PremiumSplashScreen>
    with SingleTickerProviderStateMixin {
  late final AnimationController _wordmarkController;
  late final Animation<double> _wordmarkOpacity;
  late final Animation<double> _taglineOpacity;
  late final Animation<Offset> _wordmarkSlide;
  bool _done = false;

  @override
  void initState() {
    super.initState();
    _wordmarkController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 680),
    );
    _wordmarkOpacity = CurvedAnimation(
      parent: _wordmarkController,
      curve: const Interval(0.0, 0.65, curve: AppMotion.entranceCurve),
    );
    _wordmarkSlide = Tween<Offset>(
      begin: const Offset(0, 0.14),
      end: Offset.zero,
    ).animate(
      CurvedAnimation(
        parent: _wordmarkController,
        curve: const Interval(0.0, 0.75, curve: AppMotion.entranceCurve),
      ),
    );
    _taglineOpacity = CurvedAnimation(
      parent: _wordmarkController,
      curve: const Interval(0.35, 1.0, curve: AppMotion.entranceCurve),
    );

    unawaited(_orchestrate());
  }

  Future<void> _orchestrate() async {
    await Future.delayed(const Duration(milliseconds: 360));
    if (!mounted || _done) return;
    HapticFeedback.selectionClick();
    await _wordmarkController.forward();
    await Future.delayed(const Duration(milliseconds: 620));
    _finish();
  }

  void _finish() {
    if (_done || !mounted) return;
    _done = true;
    widget.onAnimationFinished();
  }

  @override
  void dispose() {
    _wordmarkController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    return GestureDetector(
      behavior: HitTestBehavior.opaque,
      onTap: _finish,
      child: Scaffold(
        backgroundColor: c.background,
        body: Stack(
          children: [
            Center(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Hero(
                    tag: 'forma_emblem',
                    flightShuttleBuilder: formaHeroFlightBuilder,
                    child: FormaEmblem(
                      size: 132,
                      animated: true,
                      glyphColor: c.accent,
                      discBaseColor: c.surface,
                    ),
                  ),
                  const SizedBox(height: 32),
                  SlideTransition(
                    position: _wordmarkSlide,
                    child: Column(
                      children: [
                        FadeTransition(
                          opacity: _wordmarkOpacity,
                          child: Text(
                            'FORMA',
                            style: FormaTypography.displayMedium.copyWith(
                              color: c.textPrimary,
                              fontWeight: FontWeight.w800,
                              fontSize: 28,
                              letterSpacing: 6.5,
                            ),
                          ),
                        ),
                        const SizedBox(height: 8),
                        FadeTransition(
                          opacity: _taglineOpacity,
                          child: Text(
                            'WHERE INTENTION TAKES FORM',
                            style: FormaTypography.labelSmall.copyWith(
                              color: c.accent,
                              fontWeight: FontWeight.w600,
                              fontSize: 11,
                              letterSpacing: 2.4,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            Positioned(
              left: 0,
              right: 0,
              bottom: 32,
              child: FadeTransition(
                opacity: _taglineOpacity,
                child: Center(
                  child: Text(
                    '2 . 0',
                    style: FormaTypography.labelSmall.copyWith(
                      color: c.textPrimary.withValues(alpha: 0.25),
                      fontWeight: FontWeight.w300,
                      fontSize: 9,
                      letterSpacing: 4,
                    ),
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
