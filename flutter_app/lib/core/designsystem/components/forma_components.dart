import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import '../../motion/app_motion.dart';
import '../forma_theme.dart';
import '../forma_typography.dart';

enum FormaButtonStyle { primary, secondary, outline, ghost }

class FormaButton extends StatelessWidget {
  const FormaButton({
    super.key,
    required this.text,
    required this.onClick,
    this.style = FormaButtonStyle.primary,
    this.icon,
    this.enabled = true,
    this.fullWidth = false,
    this.height = 48,
  });

  final String text;
  final VoidCallback onClick;
  final FormaButtonStyle style;
  final IconData? icon;
  final bool enabled;
  final bool fullWidth;
  final double height;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;

    final (bg, fg, border) = switch (style) {
      FormaButtonStyle.primary => (
          c.accent,
          c.onAccent,
          BorderSide.none,
        ),
      FormaButtonStyle.secondary => (
          c.accentSoft,
          c.accent,
          BorderSide(color: c.accent.withValues(alpha: 0.25)),
        ),
      FormaButtonStyle.outline => (
          c.surface,
          c.textPrimary,
          BorderSide(color: c.border),
        ),
      FormaButtonStyle.ghost => (
          Colors.transparent,
          c.textSecondary,
          BorderSide.none,
        ),
    };

    return FormaPressEffect(
      targetScale: 0.96,
      enabled: enabled,
      onTap: () {
        HapticFeedback.lightImpact();
        onClick();
      },
      child: AnimatedOpacity(
        duration: AppMotion.microDuration,
        curve: AppMotion.entranceCurve,
        opacity: enabled ? 1.0 : 0.45,
        child: Container(
          height: height,
          width: fullWidth ? double.infinity : null,
          padding: const EdgeInsets.symmetric(horizontal: 18),
          decoration: BoxDecoration(
            color: bg,
            borderRadius: BorderRadius.circular(14),
            border: border == BorderSide.none
                ? null
                : Border.fromBorderSide(border),
          ),
          child: Row(
            mainAxisSize: fullWidth ? MainAxisSize.max : MainAxisSize.min,
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              if (icon != null) ...[
                Icon(icon, size: 17, color: fg),
                const SizedBox(width: 7),
              ],
              Text(
                text,
                style: FormaTypography.labelLarge.copyWith(
                  color: fg,
                  fontWeight: FontWeight.w700,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class FormaCard extends StatelessWidget {
  const FormaCard({
    super.key,
    required this.child,
    this.padding = const EdgeInsets.all(18),
    this.borderRadius = 22,
    this.backgroundColor,
    this.borderColor,
    this.onTap,
  });

  final Widget child;
  final EdgeInsetsGeometry padding;
  final double borderRadius;
  final Color? backgroundColor;
  final Color? borderColor;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    final card = Container(
      padding: padding,
      decoration: BoxDecoration(
        color: backgroundColor ?? c.surface,
        borderRadius: BorderRadius.circular(borderRadius),
        border: Border.all(
          color: borderColor ?? c.border.withValues(alpha: 0.65),
          width: 1,
        ),
        boxShadow: [
          BoxShadow(
            color: c.textPrimary.withValues(alpha: c.isDark ? 0.12 : 0.04),
            blurRadius: 10,
            offset: const Offset(0, 3),
          ),
        ],
      ),
      child: child,
    );

    if (onTap != null) {
      return FormaPressEffect(
        targetScale: 0.985,
        onTap: onTap,
        child: card,
      );
    }
    return card;
  }
}

class FormaTopAppBar extends StatelessWidget {
  const FormaTopAppBar({
    super.key,
    required this.title,
    this.subtitle,
    this.onBackClick,
    this.actions,
  });

  final String title;
  final String? subtitle;
  final VoidCallback? onBackClick;
  final List<Widget>? actions;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    return SafeArea(
      bottom: false,
      child: Padding(
        padding: const EdgeInsets.fromLTRB(20, 14, 20, 10),
        child: Row(
          children: [
            if (onBackClick != null) ...[
              FormaPressEffect(
                targetScale: 0.92,
                onTap: () {
                  HapticFeedback.lightImpact();
                  onBackClick!();
                },
                child: Container(
                  width: 48,
                  height: 48,
                  decoration: BoxDecoration(
                    color: c.surfaceVariant.withValues(alpha: 0.8),
                    shape: BoxShape.circle,
                  ),
                  child: Icon(
                    Icons.arrow_back_rounded,
                    color: c.textPrimary,
                    size: 20,
                  ),
                ),
              ),
              const SizedBox(width: 12),
            ],
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    title,
                    style: FormaTypography.headlineLarge.copyWith(
                      color: c.textPrimary,
                      fontWeight: FontWeight.w800,
                      letterSpacing: -0.8,
                    ),
                  ),
                  if (subtitle != null) ...[
                    const SizedBox(height: 2),
                    Text(
                      subtitle!,
                      style: FormaTypography.bodySmall.copyWith(
                        color: c.textSecondary,
                      ),
                    ),
                  ],
                ],
              ),
            ),
            if (actions != null) ...actions!,
          ],
        ),
      ),
    );
  }
}
