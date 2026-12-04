import 'dart:async';
import 'package:flutter/material.dart';
import '../../motion/app_motion.dart';
import '../forma_theme.dart';

/// Minimal "Sanctuary Arch" Emblem — continuous curved arch transitioning into
/// the top horizon bar paired with a floating focal crossbar pill.
///
/// Wrapped in [RepaintBoundary] and animated only when [animated] is true so
/// static usages consume zero ticker budget.
class FormaEmblem extends StatefulWidget {
  const FormaEmblem({
    super.key,
    this.size = 108,
    this.animated = false,
    this.showDisc = true,
    this.glyphColor,
    this.discBaseColor,
    this.borderColor,
  });

  final double size;
  final bool animated;
  final bool showDisc;
  final Color? glyphColor;
  final Color? discBaseColor;
  final Color? borderColor;

  @override
  State<FormaEmblem> createState() => _FormaEmblemState();
}

class _FormaEmblemState extends State<FormaEmblem>
    with SingleTickerProviderStateMixin {
  AnimationController? _assemblyController;

  @override
  void initState() {
    super.initState();
    if (widget.animated) {
      _assemblyController = AnimationController(
        vsync: this,
        duration: const Duration(milliseconds: 780),
      );
      unawaited(_assemblyController!.forward());
    }
  }

  @override
  void dispose() {
    _assemblyController?.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final glyph = widget.glyphColor ?? c.accent;
    final disc = widget.discBaseColor ?? c.surface;
    final rim = widget.borderColor ?? c.border.withValues(alpha: 0.7);

    Widget buildPainter(double t) => RepaintBoundary(
          child: SizedBox(
            width: widget.size,
            height: widget.size,
            child: CustomPaint(
              painter: _SanctuaryArchPainter(
                progress: t,
                showDisc: widget.showDisc,
                glyphColor: glyph,
                discColor: disc,
                rimColor: rim,
              ),
            ),
          ),
        );

    final ctrl = _assemblyController;
    if (ctrl == null) {
      return buildPainter(1.0);
    }

    return AnimatedBuilder(
      animation: ctrl,
      builder: (_, __) => buildPainter(ctrl.value),
    );
  }
}

class _SanctuaryArchPainter extends CustomPainter {
  const _SanctuaryArchPainter({
    required this.progress,
    required this.showDisc,
    required this.glyphColor,
    required this.discColor,
    required this.rimColor,
  });

  final double progress;
  final bool showDisc;
  final Color glyphColor;
  final Color discColor;
  final Color rimColor;

  @override
  void paint(Canvas canvas, Size size) {
    final s = size.width / 256.0;
    final center = Offset(size.width / 2, size.height / 2);

    if (showDisc) {
      final radius = (size.width / 2) - 1.5;
      canvas.drawCircle(center, radius, Paint()..color = discColor);
      canvas.drawCircle(
        center,
        radius,
        Paint()
          ..color = rimColor
          ..style = PaintingStyle.stroke
          ..strokeWidth = 1.2,
      );
    }

    final archT =
        AppMotion.entranceCurve.transform((progress / 0.78).clamp(0.0, 1.0));
    final barT = AppMotion.springCurve
        .transform(((progress - 0.25) / 0.75).clamp(0.0, 1.0));

    // Scale glyph subtly inside disc so optical margins feel generous
    canvas.save();
    if (showDisc) {
      final insetScale = 0.78;
      final offset = size.width * (1.0 - insetScale) / 2;
      canvas.translate(offset, offset);
      canvas.scale(insetScale, insetScale);
    }

    final archPaint = Paint()
      ..color = glyphColor.withValues(alpha: glyphColor.a * archT)
      ..style = PaintingStyle.fill
      ..isAntiAlias = true;

    // Continuous Sanctuary Arch "F" canopy + left spine (256x256 space)
    canvas.save();
    final archDy = (1.0 - archT) * 14.0 * s;
    canvas.translate(0, archDy);

    final archPath = Path()
      ..moveTo(56 * s, 120 * s)
      ..arcToPoint(
        Offset(130 * s, 46 * s),
        radius: Radius.circular(74 * s),
        clockwise: true,
      )
      ..lineTo(184 * s, 46 * s)
      ..arcToPoint(
        Offset(184 * s, 84 * s),
        radius: Radius.circular(19 * s),
        clockwise: true,
      )
      ..lineTo(130 * s, 84 * s)
      ..arcToPoint(
        Offset(94 * s, 120 * s),
        radius: Radius.circular(36 * s),
        clockwise: false,
      )
      ..lineTo(94 * s, 191 * s)
      ..arcToPoint(
        Offset(56 * s, 191 * s),
        radius: Radius.circular(19 * s),
        clockwise: true,
      )
      ..close();

    canvas.drawPath(archPath, archPaint);
    canvas.restore();

    // Floating focal crossbar pill
    if (barT > 0.01) {
      final barPaint = Paint()
        ..color =
            glyphColor.withValues(alpha: glyphColor.a * barT.clamp(0.0, 1.0))
        ..style = PaintingStyle.fill
        ..isAntiAlias = true;
      final slideX = (1.0 - barT) * -18.0 * s;
      final barRect = RRect.fromRectAndRadius(
        Rect.fromLTWH((112 * s) + slideX, 114 * s, 66 * s, 36 * s),
        Radius.circular(18 * s),
      );
      canvas.drawRRect(barRect, barPaint);
    }

    canvas.restore();
  }

  @override
  bool shouldRepaint(covariant _SanctuaryArchPainter oldDelegate) =>
      oldDelegate.progress != progress ||
      oldDelegate.showDisc != showDisc ||
      oldDelegate.glyphColor != glyphColor ||
      oldDelegate.discColor != discColor ||
      oldDelegate.rimColor != rimColor;
}
