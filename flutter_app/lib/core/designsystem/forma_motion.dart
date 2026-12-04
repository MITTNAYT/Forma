export '../motion/app_motion.dart';
import 'package:flutter/widgets.dart';
import '../motion/app_motion.dart';

/// Backward-compatible alias mapping `FormaMotion` tokens cleanly to [AppMotion].
class FormaMotion {
  FormaMotion._();

  static const SpringDescription snappySpring = AppMotion.snappySpring;
  static const SpringDescription bouncySpring = AppMotion.bouncySpring;
  static const SpringDescription settleSpring = AppMotion.settleSpring;
  static const Curve appleFluidCurve = AppMotion.appleFluidCurve;
  static const Curve naturalDecelerate = AppMotion.entranceCurve;
  static const Duration quickDuration = AppMotion.microDuration;
  static const Duration sheetDuration = AppMotion.transitionDuration;
}

/// Asymptotic rubber-band resistance formula (Apple HIG).
double rubberBand(
  double value, {
  double dimension = 220.0,
  double constant = 0.55,
}) {
  final sign = value < 0 ? -1.0 : 1.0;
  final absVal = value.abs();
  return sign *
      ((absVal * dimension * constant) / (dimension + constant * absVal));
}
