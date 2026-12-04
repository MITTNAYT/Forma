import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../core/designsystem/forma_colors.dart';
import '../../core/designsystem/forma_theme.dart';
import '../../core/designsystem/components/premium_splash_screen.dart';
import '../../core/motion/app_motion.dart';
import '../../domain/models/enums.dart';
import '../focus/focus_timer_screen.dart';
import '../habits/habits_screen.dart';
import '../navigation/forma_bottom_bar.dart';
import '../onboarding/onboarding_and_lock_screens.dart';
import '../providers/app_providers.dart';
import '../settings/settings_screen.dart';
import '../stats/stats_screen.dart';
import '../timeline/add_edit_timeline_sheet.dart';
import '../today/today_screen.dart';

final appRouterProvider = Provider<GoRouter>((ref) {
  return GoRouter(
    initialLocation: '/home',
    routes: [
      ShellRoute(
        builder: (context, state, child) {
          final loc = state.uri.path;
          final idx = switch (loc) {
            '/routines' => 1,
            '/analysis' => 2,
            '/settings' => 3,
            _ => 0,
          };
          return Scaffold(
            body: Stack(
              children: [
                Positioned.fill(child: child),
                Positioned(
                  left: 0,
                  right: 0,
                  bottom: 0,
                  child: FormaBottomBar(
                    currentIndex: idx,
                    onTabSelected: (tabIdx) {
                      switch (tabIdx) {
                        case 0:
                          context.go('/home');
                        case 1:
                          context.go('/routines');
                        case 2:
                          context.go('/analysis');
                        case 3:
                          context.go('/settings');
                      }
                    },
                    onAddTap: () => showFormaModalSheet<void>(
                      context: context,
                      builder: (_) => const AddEditTimelineSheet(),
                    ),
                  ),
                ),
              ],
            ),
          );
        },
        routes: [
          GoRoute(
            path: '/home',
            pageBuilder: (context, state) => FormaPageTransitions.tabFade(
              key: state.pageKey,
              child: const TodayScreen(),
            ),
          ),
          GoRoute(
            path: '/routines',
            pageBuilder: (context, state) => FormaPageTransitions.tabFade(
              key: state.pageKey,
              child: const HabitsScreen(),
            ),
          ),
          GoRoute(
            path: '/analysis',
            pageBuilder: (context, state) => FormaPageTransitions.tabFade(
              key: state.pageKey,
              child: const StatsScreen(),
            ),
          ),
          GoRoute(
            path: '/settings',
            pageBuilder: (context, state) => FormaPageTransitions.tabFade(
              key: state.pageKey,
              child: const SettingsScreen(),
            ),
          ),
        ],
      ),
      GoRoute(
        path: '/focus/:itemId',
        pageBuilder: (context, state) {
          final itemId = state.pathParameters['itemId'] ?? '';
          final title = state.uri.queryParameters['title'] ?? 'Mindful Focus';
          final dur =
              int.tryParse(state.uri.queryParameters['duration'] ?? '25') ?? 25;
          final isHabit = state.uri.queryParameters['isHabit'] == 'true';
          return FormaPageTransitions.fadeThrough(
            key: state.pageKey,
            child: FocusTimerScreen(
              itemId: itemId,
              title: title,
              durationMinutes: dur,
              isHabit: isHabit,
            ),
          );
        },
      ),
    ],
  );
});

class FormaSanctuaryApp extends ConsumerStatefulWidget {
  const FormaSanctuaryApp({super.key});

  @override
  ConsumerState<FormaSanctuaryApp> createState() => _FormaSanctuaryAppState();
}

class _FormaSanctuaryAppState extends ConsumerState<FormaSanctuaryApp>
    with WidgetsBindingObserver {
  bool _splashFinished = false;
  bool _unlocked = false;
  String? _lockError;
  DateTime? _backgroundedAt;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    final lockEnabled =
        ref.read(biometricLockEnabledProvider).valueOrNull ?? false;
    if (!lockEnabled) return;

    if (state == AppLifecycleState.paused) {
      _backgroundedAt = DateTime.now();
    } else if (state == AppLifecycleState.resumed && _backgroundedAt != null) {
      final timeout =
          ref.read(lockTimeoutProvider).valueOrNull ?? LockTimeout.oneMinute;
      final elapsedSec = DateTime.now().difference(_backgroundedAt!).inSeconds;
      if (elapsedSec >= timeout.seconds) {
        setState(() => _unlocked = false);
        _triggerUnlock();
      }
      _backgroundedAt = null;
    }
  }

  Future<void> _triggerUnlock() async {
    final (ok, err) = await ref.read(biometricServiceProvider).authenticate();
    if (!mounted) return;
    setState(() {
      _unlocked = ok;
      _lockError = err;
    });
  }

  @override
  Widget build(BuildContext context) {
    final palette =
        ref.watch(paletteFamilyProvider).valueOrNull ?? PaletteFamily.matchaOat;
    final darkOption =
        ref.watch(darkModeOptionProvider).valueOrNull ?? DarkModeOption.light;
    final onboardingDone =
        ref.watch(onboardingCompletedProvider).valueOrNull ?? false;
    final lockEnabled =
        ref.watch(biometricLockEnabledProvider).valueOrNull ?? false;
    final router = ref.watch(appRouterProvider);

    final platformDark =
        WidgetsBinding.instance.platformDispatcher.platformBrightness ==
            Brightness.dark;
    final isDark = switch (darkOption) {
      DarkModeOption.dark => true,
      DarkModeOption.light => false,
      DarkModeOption.system => platformDark,
    };

    final theme = FormaTheme.buildThemeData(
      paletteFamily: palette,
      isDark: isDark,
    );

    if (lockEnabled && !_unlocked) {
      return MaterialApp(
        title: 'Forma',
        debugShowCheckedModeBanner: false,
        theme: theme,
        themeAnimationDuration: AppMotion.themeDuration,
        themeAnimationCurve: AppMotion.entranceCurve,
        home: FormaLockScreen(
          onUnlock: _triggerUnlock,
          errorMessage: _lockError,
        ),
      );
    }

    if (!_splashFinished) {
      return MaterialApp(
        title: 'Forma',
        debugShowCheckedModeBanner: false,
        theme: theme,
        themeAnimationDuration: AppMotion.themeDuration,
        themeAnimationCurve: AppMotion.entranceCurve,
        home: PremiumSplashScreen(
          onAnimationFinished: () => setState(() => _splashFinished = true),
        ),
      );
    }

    if (!onboardingDone) {
      return MaterialApp(
        title: 'Forma',
        debugShowCheckedModeBanner: false,
        theme: theme,
        themeAnimationDuration: AppMotion.themeDuration,
        themeAnimationCurve: AppMotion.entranceCurve,
        home: const OnboardingScreen(),
      );
    }

    return MaterialApp.router(
      title: 'Forma',
      debugShowCheckedModeBanner: false,
      theme: theme,
      themeAnimationDuration: AppMotion.themeDuration,
      themeAnimationCurve: AppMotion.entranceCurve,
      routerConfig: router,
    );
  }
}
