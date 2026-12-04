import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import 'forma_colors.dart';
import 'forma_typography.dart';

/// Builds a Material 3 [ThemeData] backed by [FormaColorScheme] and coordinates
/// status/navigation bar contrast cleanly.
class FormaTheme {
  FormaTheme._();

  static const Duration themeTransitionDuration = Duration(milliseconds: 380);
  static const Curve themeTransitionCurve = Cubic(0.2, 0.0, 0.2, 1.0);

  static FormaColorScheme colorsOf(BuildContext context) {
    return Theme.of(context).extension<FormaColorScheme>() ??
        FormaColorScheme.matchaLight;
  }

  static ThemeData buildThemeData({
    required PaletteFamily paletteFamily,
    required bool isDark,
  }) {
    final c = FormaColorScheme.resolve(paletteFamily, isDark);

    final colorScheme = isDark
        ? ColorScheme.dark(
            primary: c.accent,
            onPrimary: c.onAccent,
            primaryContainer: c.accentSoft,
            onPrimaryContainer: c.accent,
            surface: c.surface,
            onSurface: c.textPrimary,
            surfaceContainerHighest: c.surfaceVariant,
            onSurfaceVariant: c.textSecondary,
            outline: c.border,
          )
        : ColorScheme.light(
            primary: c.accent,
            onPrimary: c.onAccent,
            primaryContainer: c.accentSoft,
            onPrimaryContainer: c.accent,
            surface: c.surface,
            onSurface: c.textPrimary,
            surfaceContainerHighest: c.surfaceVariant,
            onSurfaceVariant: c.textSecondary,
            outline: c.border,
          );

    return ThemeData(
      useMaterial3: true,
      brightness: isDark ? Brightness.dark : Brightness.light,
      colorScheme: colorScheme,
      scaffoldBackgroundColor: c.background,
      textTheme: FormaTypography.buildTextTheme(c.textPrimary, c.textSecondary),
      appBarTheme: AppBarTheme(
        backgroundColor: c.background,
        foregroundColor: c.textPrimary,
        elevation: 0,
        scrolledUnderElevation: 0,
        systemOverlayStyle: SystemUiOverlayStyle(
          statusBarColor: Colors.transparent,
          statusBarIconBrightness: isDark ? Brightness.light : Brightness.dark,
          systemNavigationBarColor: c.background,
          systemNavigationBarIconBrightness:
              isDark ? Brightness.light : Brightness.dark,
        ),
      ),
      dividerColor: c.border,
      extensions: [c],
    );
  }
}

/// Shorthand convenience getter on BuildContext: `context.formaColors`.
extension FormaThemeContextExt on BuildContext {
  FormaColorScheme get formaColors => FormaTheme.colorsOf(this);
}
