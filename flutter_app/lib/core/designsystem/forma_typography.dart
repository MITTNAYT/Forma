import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

/// Editorial Plus Jakarta Sans typographic scale matching Android `Type.kt`.
class FormaTypography {
  FormaTypography._();

  static TextStyle get _base => GoogleFonts.plusJakartaSans();

  static TextStyle displayLarge = _base.copyWith(
    fontWeight: FontWeight.w800,
    fontSize: 32,
    height: 40 / 32,
    letterSpacing: -0.8,
  );

  static TextStyle displayMedium = _base.copyWith(
    fontWeight: FontWeight.w700,
    fontSize: 28,
    height: 36 / 28,
    letterSpacing: -0.6,
  );

  static TextStyle headlineLarge = _base.copyWith(
    fontWeight: FontWeight.w700,
    fontSize: 24,
    height: 32 / 24,
    letterSpacing: -0.5,
  );

  static TextStyle headlineMedium = _base.copyWith(
    fontWeight: FontWeight.w600,
    fontSize: 20,
    height: 28 / 20,
    letterSpacing: -0.3,
  );

  static TextStyle headlineSmall = _base.copyWith(
    fontWeight: FontWeight.w600,
    fontSize: 18,
    height: 26 / 18,
    letterSpacing: -0.2,
  );

  static TextStyle titleLarge = _base.copyWith(
    fontWeight: FontWeight.w600,
    fontSize: 16,
    height: 24 / 16,
    letterSpacing: -0.1,
  );

  static TextStyle titleMedium = _base.copyWith(
    fontWeight: FontWeight.w600,
    fontSize: 15,
    height: 22 / 15,
  );

  static TextStyle titleSmall = _base.copyWith(
    fontWeight: FontWeight.w500,
    fontSize: 14,
    height: 20 / 14,
  );

  static TextStyle bodyLarge = _base.copyWith(
    fontWeight: FontWeight.w400,
    fontSize: 16,
    height: 24 / 16,
  );

  static TextStyle bodyMedium = _base.copyWith(
    fontWeight: FontWeight.w400,
    fontSize: 14,
    height: 22 / 14,
  );

  static TextStyle bodySmall = _base.copyWith(
    fontWeight: FontWeight.w400,
    fontSize: 12,
    height: 18 / 12,
  );

  static TextStyle labelLarge = _base.copyWith(
    fontWeight: FontWeight.w600,
    fontSize: 13,
    height: 18 / 13,
    letterSpacing: 0.1,
  );

  static TextStyle labelMedium = _base.copyWith(
    fontWeight: FontWeight.w500,
    fontSize: 11,
    height: 16 / 11,
    letterSpacing: 0.3,
  );

  static TextStyle labelSmall = _base.copyWith(
    fontWeight: FontWeight.w500,
    fontSize: 10,
    height: 14 / 10,
    letterSpacing: 0.5,
  );

  static TextStyle tabular(TextStyle style) => style.copyWith(
        fontFeatures: const [FontFeature.tabularFigures()],
      );

  static TextTheme buildTextTheme(Color primary, Color secondary) {
    return GoogleFonts.plusJakartaSansTextTheme().copyWith(
      displayLarge: displayLarge.copyWith(color: primary),
      displayMedium: displayMedium.copyWith(color: primary),
      headlineLarge: headlineLarge.copyWith(color: primary),
      headlineMedium: headlineMedium.copyWith(color: primary),
      headlineSmall: headlineSmall.copyWith(color: primary),
      titleLarge: titleLarge.copyWith(color: primary),
      titleMedium: titleMedium.copyWith(color: primary),
      titleSmall: titleSmall.copyWith(color: primary),
      bodyLarge: bodyLarge.copyWith(color: primary),
      bodyMedium: bodyMedium.copyWith(color: secondary),
      bodySmall: bodySmall.copyWith(color: secondary),
      labelLarge: labelLarge.copyWith(color: primary),
      labelMedium: labelMedium.copyWith(color: secondary),
      labelSmall: labelSmall.copyWith(color: secondary),
    );
  }
}
