import 'package:cupertino_ui/cupertino_ui.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter/physics.dart';
import 'package:flutter/services.dart';
import 'package:go_router/go_router.dart';

/// Centralized 120fps spring motion, page transition, hero shuttle, and
/// tactile micro-interaction system for Forma Sanctuary.
class AppMotion {
  AppMotion._();

  // ── Standard Durations ─────────────────────────────────────────────────────
  static const Duration pressDuration = Duration(milliseconds: 110);
  static const Duration microDuration = Duration(milliseconds: 200);
  static const Duration microExitDuration = Duration(milliseconds: 160);
  static const Duration layoutDuration = Duration(milliseconds: 260);
  static const Duration transitionDuration = Duration(milliseconds: 340);
  static const Duration themeDuration = Duration(milliseconds: 360);

  // ── Physics Springs & Curves ───────────────────────────────────────────────
  /// Snappy tactile spring for buttons, dock tabs, and action chips.
  static const SpringDescription snappySpring = SpringDescription(
    mass: 1.0,
    stiffness: 580.0,
    damping: 36.0,
  );

  /// Bouncy micro-reward spring for completions and streak badges.
  static const SpringDescription bouncySpring = SpringDescription(
    mass: 1.0,
    stiffness: 600.0,
    damping: 33.3,
  );

  /// Critically damped spring for modal sheets, drawers, and dialogs.
  static const SpringDescription settleSpring = SpringDescription(
    mass: 1.0,
    stiffness: 420.0,
    damping: 41.0,
  );

  static const Curve entranceCurve = Curves.easeOutCubic;
  static const Curve exitCurve = Curves.easeInCubic;
  static const Curve emphasizedCurve = Curves.fastOutSlowIn;
  static const Curve springCurve = Cubic(0.18, 0.90, 0.25, 1.0);
  static const Curve appleFluidCurve = Cubic(0.32, 0.72, 0.0, 1.0);

  /// Native iOS-style bouncy physics for tactile, grounded vertical scrolling.
  static const ScrollPhysics scrollPhysics = BouncingScrollPhysics(
    parent: AlwaysScrollableScrollPhysics(),
  );
}

/// Tactile GPU-composited press feedback using [ScaleTransition] and spring release.
class FormaPressEffect extends StatefulWidget {
  const FormaPressEffect({
    super.key,
    required this.child,
    this.targetScale = 0.96,
    this.enabled = true,
    this.hapticFeedback = true,
    this.onTap,
    this.onLongPress,
  });

  final Widget child;
  final double targetScale;
  final bool enabled;
  final bool hapticFeedback;
  final VoidCallback? onTap;
  final VoidCallback? onLongPress;

  @override
  State<FormaPressEffect> createState() => _FormaPressEffectState();
}

class _FormaPressEffectState extends State<FormaPressEffect>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  late Animation<double> _scaleAnimation;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: AppMotion.pressDuration,
      reverseDuration: AppMotion.microDuration,
    );
    _bindScale();
  }

  void _bindScale() {
    _scaleAnimation = Tween<double>(
      begin: 1.0,
      end: widget.targetScale,
    ).animate(
      CurvedAnimation(
        parent: _controller,
        curve: AppMotion.entranceCurve,
        reverseCurve: AppMotion.springCurve,
      ),
    );
  }

  @override
  void didUpdateWidget(covariant FormaPressEffect oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.targetScale != widget.targetScale) {
      _bindScale();
    }
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  void _onDown(TapDownDetails _) {
    if (!widget.enabled) return;
    _controller.animateTo(1.0, curve: AppMotion.entranceCurve);
  }

  void _release() {
    if (!mounted) return;
    final springSim = SpringSimulation(
      AppMotion.snappySpring,
      _controller.value,
      0.0,
      -2.0,
    );
    _controller.animateWith(springSim);
  }

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      behavior: HitTestBehavior.opaque,
      onTapDown: _onDown,
      onTapUp: (_) => _release(),
      onTapCancel: _release,
      onTap: widget.enabled
          ? () {
              if (widget.hapticFeedback) {
                HapticFeedback.selectionClick();
              }
              widget.onTap?.call();
            }
          : null,
      onLongPress: widget.enabled ? widget.onLongPress : null,
      child: ScaleTransition(
        scale: _scaleAnimation,
        child: widget.child,
      ),
    );
  }
}

/// One-shot staggered entrance (`FadeTransition` + 14px `SlideTransition`),
/// guarded so parent rebuilds or scroll recycling never replay unnecessarily.
class FormaStaggeredEntrance extends StatefulWidget {
  const FormaStaggeredEntrance({
    super.key,
    required this.index,
    required this.child,
    this.baseDelayMs = 28,
    this.maxDelayMs = 180,
    this.offsetY = 0.04,
  });

  final int index;
  final Widget child;
  final int baseDelayMs;
  final int maxDelayMs;
  final double offsetY;

  @override
  State<FormaStaggeredEntrance> createState() => _FormaStaggeredEntranceState();
}

class _FormaStaggeredEntranceState extends State<FormaStaggeredEntrance>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  late final Animation<double> _opacity;
  late final Animation<Offset> _slide;
  bool _started = false;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: AppMotion.layoutDuration,
    );
    final curved = CurvedAnimation(
      parent: _controller,
      curve: AppMotion.entranceCurve,
    );
    _opacity = curved;
    _slide = Tween<Offset>(
      begin: Offset(0, widget.offsetY),
      end: Offset.zero,
    ).animate(curved);

    final delayMs = (widget.index.clamp(0, 8) * widget.baseDelayMs)
        .clamp(0, widget.maxDelayMs);
    if (delayMs == 0) {
      _started = true;
      _controller.forward();
    } else {
      Future.delayed(Duration(milliseconds: delayMs), () {
        if (mounted && !_started) {
          _started = true;
          _controller.forward();
        }
      });
    }
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return RepaintBoundary(
      child: FadeTransition(
        opacity: _opacity,
        child: SlideTransition(
          position: _slide,
          child: widget.child,
        ),
      ),
    );
  }
}

/// Overflow-safe custom `Hero` shuttle preventing layout flashes mid-flight.
Widget formaHeroFlightBuilder(
  BuildContext flightContext,
  Animation<double> animation,
  HeroFlightDirection flightDirection,
  BuildContext fromHeroContext,
  BuildContext toHeroContext,
) {
  final Hero toHero = toHeroContext.widget as Hero;
  return Material(
    type: MaterialType.transparency,
    child: SingleChildScrollView(
      physics: const NeverScrollableScrollPhysics(),
      child: toHero.child,
    ),
  );
}

/// Smooth route transitions for GoRouter (`SharedAxis` horizontal / `FadeThrough`).
class FormaPageTransitions {
  FormaPageTransitions._();

  static CustomTransitionPage<T> fadeThrough<T>({
    required LocalKey key,
    required Widget child,
    Duration duration = AppMotion.transitionDuration,
  }) {
    return CustomTransitionPage<T>(
      key: key,
      child: child,
      transitionDuration: duration,
      reverseTransitionDuration: AppMotion.microDuration,
      transitionsBuilder: (context, animation, secondaryAnimation, child) {
        final fadeIn = CurvedAnimation(
          parent: animation,
          curve: AppMotion.entranceCurve,
          reverseCurve: AppMotion.exitCurve,
        );
        final scaleIn = Tween<double>(begin: 0.94, end: 1.0).animate(
          CurvedAnimation(
            parent: animation,
            curve: AppMotion.springCurve,
          ),
        );
        return FadeTransition(
          opacity: fadeIn,
          child: ScaleTransition(
            scale: scaleIn,
            child: child,
          ),
        );
      },
    );
  }

  static CustomTransitionPage<T> tabFade<T>({
    required LocalKey key,
    required Widget child,
  }) {
    return CustomTransitionPage<T>(
      key: key,
      child: child,
      transitionDuration: AppMotion.microDuration,
      reverseTransitionDuration: AppMotion.microExitDuration,
      transitionsBuilder: (context, animation, secondaryAnimation, child) {
        final fade = CurvedAnimation(
          parent: animation,
          curve: AppMotion.entranceCurve,
          reverseCurve: AppMotion.exitCurve,
        );
        final slide = Tween<Offset>(
          begin: const Offset(0, 0.015),
          end: Offset.zero,
        ).animate(fade);
        return FadeTransition(
          opacity: fade,
          child: SlideTransition(position: slide, child: child),
        );
      },
    );
  }

  static Route<T> cupertinoSheetRoute<T>(WidgetBuilder builder) {
    return CupertinoPageRoute<T>(builder: builder);
  }
}

/// Spring-timed keyboard-aware bottom sheet helper replacing jarring jumps.
Future<T?> showFormaModalSheet<T>({
  required BuildContext context,
  required WidgetBuilder builder,
  bool isScrollControlled = true,
  bool isDismissible = true,
  bool enableDrag = true,
}) {
  return showModalBottomSheet<T>(
    context: context,
    isScrollControlled: isScrollControlled,
    isDismissible: isDismissible,
    enableDrag: enableDrag,
    backgroundColor: Colors.transparent,
    sheetAnimationStyle: const AnimationStyle(
      duration: AppMotion.transitionDuration,
      reverseDuration: AppMotion.microDuration,
      curve: AppMotion.entranceCurve,
      reverseCurve: AppMotion.exitCurve,
    ),
    builder: builder,
  );
}
