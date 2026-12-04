import 'package:material_ui/material_ui.dart';

/// Three curated aesthetic theme palettes for Forma Sanctuary.
enum PaletteFamily {
  matchaOat('Matcha Oat'),
  lavender('Lavender'),
  monochrome('Monochrome');

  const PaletteFamily(this.displayName);
  final String displayName;

  static PaletteFamily fromName(String? value) {
    return PaletteFamily.values.firstWhere(
      (e) => e.name == value,
      orElse: () => PaletteFamily.matchaOat,
    );
  }
}

/// Display brightness mode selector.
enum DarkModeOption {
  light('Light'),
  dark('Dark'),
  system('Auto');

  const DarkModeOption(this.displayName);
  final String displayName;

  static DarkModeOption fromName(String? value) {
    return DarkModeOption.values.firstWhere(
      (e) => e.name == value,
      orElse: () => DarkModeOption.light,
    );
  }
}

/// Semantic color tokens with smooth 380ms `lerp` transitions.
@immutable
class FormaColorScheme extends ThemeExtension<FormaColorScheme> {
  const FormaColorScheme({
    required this.background,
    required this.surface,
    required this.surfaceVariant,
    required this.border,
    required this.textPrimary,
    required this.textSecondary,
    required this.textTertiary,
    required this.accent,
    required this.accentMuted,
    required this.accentSoft,
    required this.onAccent,
    required this.timelineLine,
    required this.isDark,
  });

  final Color background;
  final Color surface;
  final Color surfaceVariant;
  final Color border;
  final Color textPrimary;
  final Color textSecondary;
  final Color textTertiary;
  final Color accent;
  final Color accentMuted;
  final Color accentSoft;
  final Color onAccent;
  final Color timelineLine;
  final bool isDark;

  static const Color champagneGold = Color(0xFFD4AF37);
  static const Color warmGold = Color(0xFFE5B842);

  // ========================================================
  // 1. MATCHA OAT (ORGANIC BOTANICAL SAGE & ALABASTER)
  // ========================================================
  static const matchaLight = FormaColorScheme(
    background: Color(0xFFF6F8F3),
    surface: Color(0xFFFFFFFF),
    surfaceVariant: Color(0xFFEDF2E8),
    border: Color(0xFFDCE5D6),
    textPrimary: Color(0xFF101811),
    textSecondary: Color(0xFF556653),
    textTertiary: Color(0xFF8B9B89),
    accent: Color(0xFF2D5E29),
    accentMuted: Color(0xFFC3DBC0),
    accentSoft: Color(0xFFE9F2E5),
    onAccent: Color(0xFFFFFFFF),
    timelineLine: Color(0xFFDCE5D6),
    isDark: false,
  );

  static const matchaDark = FormaColorScheme(
    background: Color(0xFF0A100B),
    surface: Color(0xFF121B14),
    surfaceVariant: Color(0xFF1A261D),
    border: Color(0xFF243628),
    textPrimary: Color(0xFFF1F6F0),
    textSecondary: Color(0xFF9EB59B),
    textTertiary: Color(0xFF677C64),
    accent: Color(0xFF63DF8F),
    accentMuted: Color(0xFF204D2B),
    accentSoft: Color(0xFF142818),
    onAccent: Color(0xFF0A100B),
    timelineLine: Color(0xFF243628),
    isDark: true,
  );

  // ========================================================
  // 2. LAVENDER (AIRY IRIS SILK & DEEP TWILIGHT)
  // ========================================================
  static const lavenderLight = FormaColorScheme(
    background: Color(0xFFF7F5FB),
    surface: Color(0xFFFFFFFF),
    surfaceVariant: Color(0xFFEEEAF7),
    border: Color(0xFFE1DAEE),
    textPrimary: Color(0xFF1F1A2E),
    textSecondary: Color(0xFF6A617F),
    textTertiary: Color(0xFF9C93B0),
    accent: Color(0xFF6B53C5),
    accentMuted: Color(0xFFD8CFF4),
    accentSoft: Color(0xFFEEEAFC),
    onAccent: Color(0xFFFFFFFF),
    timelineLine: Color(0xFFE1DAEE),
    isDark: false,
  );

  static const lavenderDark = FormaColorScheme(
    background: Color(0xFF0D0B14),
    surface: Color(0xFF151221),
    surfaceVariant: Color(0xFF201A30),
    border: Color(0xFF302847),
    textPrimary: Color(0xFFF6F3FC),
    textSecondary: Color(0xFFAFA4C8),
    textTertiary: Color(0xFF72688A),
    accent: Color(0xFFB5A4F6),
    accentMuted: Color(0xFF42356B),
    accentSoft: Color(0xFF241D3B),
    onAccent: Color(0xFF0D0B14),
    timelineLine: Color(0xFF302847),
    isDark: true,
  );

  // ========================================================
  // 3. MONOCHROME (SWISS GALLERY PAPER & OLED OBSIDIAN)
  // ========================================================
  static const monoLight = FormaColorScheme(
    background: Color(0xFFF6F6F8),
    surface: Color(0xFFFFFFFF),
    surfaceVariant: Color(0xFFECECEE),
    border: Color(0xFFE0E0E5),
    textPrimary: Color(0xFF0D0D0F),
    textSecondary: Color(0xFF64646D),
    textTertiary: Color(0xFF9898A1),
    accent: Color(0xFF121215),
    accentMuted: Color(0xFFCBCBD1),
    accentSoft: Color(0xFFEAEAEE),
    onAccent: Color(0xFFFFFFFF),
    timelineLine: Color(0xFFE0E0E5),
    isDark: false,
  );

  static const monoDark = FormaColorScheme(
    background: Color(0xFF050506),
    surface: Color(0xFF121215),
    surfaceVariant: Color(0xFF1E1E22),
    border: Color(0xFF303036),
    textPrimary: Color(0xFFF7F7F9),
    textSecondary: Color(0xFFC4C4CC),
    textTertiary: Color(0xFF83838C),
    accent: Color(0xFFF4F4F6),
    accentMuted: Color(0xFF56565E),
    accentSoft: Color(0xFF242429),
    onAccent: Color(0xFF050506),
    timelineLine: Color(0xFF303036),
    isDark: true,
  );

  static FormaColorScheme resolve(PaletteFamily family, bool isDark) {
    return switch (family) {
      PaletteFamily.matchaOat => isDark ? matchaDark : matchaLight,
      PaletteFamily.lavender => isDark ? lavenderDark : lavenderLight,
      PaletteFamily.monochrome => isDark ? monoDark : monoLight,
    };
  }

  @override
  FormaColorScheme copyWith({
    Color? background,
    Color? surface,
    Color? surfaceVariant,
    Color? border,
    Color? textPrimary,
    Color? textSecondary,
    Color? textTertiary,
    Color? accent,
    Color? accentMuted,
    Color? accentSoft,
    Color? onAccent,
    Color? timelineLine,
    bool? isDark,
  }) {
    return FormaColorScheme(
      background: background ?? this.background,
      surface: surface ?? this.surface,
      surfaceVariant: surfaceVariant ?? this.surfaceVariant,
      border: border ?? this.border,
      textPrimary: textPrimary ?? this.textPrimary,
      textSecondary: textSecondary ?? this.textSecondary,
      textTertiary: textTertiary ?? this.textTertiary,
      accent: accent ?? this.accent,
      accentMuted: accentMuted ?? this.accentMuted,
      accentSoft: accentSoft ?? this.accentSoft,
      onAccent: onAccent ?? this.onAccent,
      timelineLine: timelineLine ?? this.timelineLine,
      isDark: isDark ?? this.isDark,
    );
  }

  @override
  FormaColorScheme lerp(ThemeExtension<FormaColorScheme>? other, double t) {
    if (other is! FormaColorScheme) return this;
    return FormaColorScheme(
      background: Color.lerp(background, other.background, t) ?? background,
      surface: Color.lerp(surface, other.surface, t) ?? surface,
      surfaceVariant:
          Color.lerp(surfaceVariant, other.surfaceVariant, t) ?? surfaceVariant,
      border: Color.lerp(border, other.border, t) ?? border,
      textPrimary: Color.lerp(textPrimary, other.textPrimary, t) ?? textPrimary,
      textSecondary:
          Color.lerp(textSecondary, other.textSecondary, t) ?? textSecondary,
      textTertiary:
          Color.lerp(textTertiary, other.textTertiary, t) ?? textTertiary,
      accent: Color.lerp(accent, other.accent, t) ?? accent,
      accentMuted: Color.lerp(accentMuted, other.accentMuted, t) ?? accentMuted,
      accentSoft: Color.lerp(accentSoft, other.accentSoft, t) ?? accentSoft,
      onAccent: Color.lerp(onAccent, other.onAccent, t) ?? onAccent,
      timelineLine:
          Color.lerp(timelineLine, other.timelineLine, t) ?? timelineLine,
      isDark: t < 0.5 ? isDark : other.isDark,
    );
  }
}

Color? parseColorHex(String? hex) {
  if (hex == null || hex.trim().isEmpty) return null;
  var clean = hex.trim().replaceFirst('#', '');
  if (clean.length == 6) clean = 'FF$clean';
  final parsed = int.tryParse(clean, radix: 16);
  return parsed != null ? Color(parsed) : null;
}

String colorToHex(Color color) {
  final argb = color.toARGB32();
  return '#${argb.toRadixString(16).padLeft(8, '0').substring(2).toUpperCase()}';
}
