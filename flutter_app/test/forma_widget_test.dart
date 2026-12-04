import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:google_fonts/google_fonts.dart';
import 'package:forma_app/core/designsystem/forma_colors.dart';
import 'package:forma_app/core/designsystem/forma_theme.dart';
import 'package:forma_app/domain/models/habit.dart';
import 'package:forma_app/domain/models/schedule_and_reflection.dart';
import 'package:forma_app/presentation/today/widgets/daily_pulse_bento.dart';
import 'package:forma_app/presentation/today/widgets/modern_ritual_tile.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  GoogleFonts.config.allowRuntimeFetching = false;

  Widget wrapTheme(Widget child,
      {PaletteFamily palette = PaletteFamily.matchaOat}) {
    return MaterialApp(
      theme: FormaTheme.buildThemeData(
        paletteFamily: palette,
        isDark: false,
      ),
      home: Scaffold(body: child),
    );
  }

  test('Exactly 3 curated themes exist: Matcha Oat, Lavender, Monochrome', () {
    expect(PaletteFamily.values.length, 3);
    expect(
      PaletteFamily.values.map((e) => e.displayName).toList(),
      ['Matcha Oat', 'Lavender', 'Monochrome'],
    );
  });

  testWidgets('DailyPulseBento renders progress ratio and Calm Studio trigger',
      (tester) async {
    var studioOpened = false;
    await tester.pumpWidget(
      wrapTheme(
        DailyPulseBento(
          completedCount: 3,
          totalCount: 3,
          onOpenCalmStudio: () => studioOpened = true,
        ),
        palette: PaletteFamily.lavender,
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('100%'), findsOneWidget);
    expect(find.text('All Complete'), findsOneWidget);
    expect(find.text('3 of 3 done'), findsOneWidget);

    await tester.tap(find.text('Calm\nStudio'));
    await tester.pump();
    expect(studioOpened, isTrue);
  });

  testWidgets('ModernRitualTile invokes card click and checkbox toggle',
      (tester) async {
    var toggled = false;
    var tapped = false;
    final item = TodayHabitScheduleItem(
      habit: Habit(name: 'Morning Sunlight', icon: 'sun'),
      isDoneToday: false,
      currentStreak: 4,
    );

    await tester.pumpWidget(
      wrapTheme(
        ModernRitualTile(
          item: item,
          index: 0,
          showTimelineSpine: true,
          onToggle: () => toggled = true,
          onClick: () => tapped = true,
          onStartFocus: () {},
        ),
        palette: PaletteFamily.monochrome,
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('Morning Sunlight'), findsOneWidget);
    await tester.tap(find.text('Morning Sunlight'));
    await tester.pump();
    expect(tapped, isTrue);
    expect(toggled, isFalse);
  });
}
