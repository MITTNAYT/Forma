import '../../core/designsystem/forma_material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/designsystem/forma_theme.dart';
import '../../core/designsystem/forma_typography.dart';
import '../../core/designsystem/components/forma_components.dart';
import '../../core/designsystem/components/forma_emblem.dart';
import '../../core/motion/app_motion.dart';
import '../../domain/models/enums.dart';
import '../../domain/models/habit.dart';
import '../providers/app_providers.dart';

class FormaLockScreen extends StatelessWidget {
  const FormaLockScreen({
    super.key,
    required this.onUnlock,
    this.errorMessage,
  });

  final VoidCallback onUnlock;
  final String? errorMessage;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    return Scaffold(
      backgroundColor: c.background,
      body: Center(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 32),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Container(
                width: 96,
                height: 96,
                decoration: BoxDecoration(
                  color: c.surface,
                  shape: BoxShape.circle,
                  border: Border.all(color: c.border),
                ),
                alignment: Alignment.center,
                child: Container(
                  width: 64,
                  height: 64,
                  decoration: BoxDecoration(
                    color: c.accentSoft,
                    shape: BoxShape.circle,
                  ),
                  child: Icon(Icons.shield_rounded, size: 32, color: c.accent),
                ),
              ),
              const SizedBox(height: 32),
              Text(
                'Forma is Locked',
                style: FormaTypography.headlineLarge.copyWith(
                  color: c.textPrimary,
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 10),
              Text(
                'Your daily rituals, streaks, and private journal are secured.',
                textAlign: TextAlign.center,
                style:
                    FormaTypography.bodyMedium.copyWith(color: c.textSecondary),
              ),
              const SizedBox(height: 36),
              FormaButton(
                text: 'Unlock Forma',
                fullWidth: true,
                height: 52,
                onClick: onUnlock,
              ),
              if (errorMessage != null && errorMessage!.isNotEmpty) ...[
                const SizedBox(height: 16),
                Text(
                  errorMessage!,
                  textAlign: TextAlign.center,
                  style: FormaTypography.bodySmall.copyWith(color: c.accent),
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }
}

class OnboardingScreen extends ConsumerStatefulWidget {
  const OnboardingScreen({super.key});

  @override
  ConsumerState<OnboardingScreen> createState() => _OnboardingScreenState();
}

class _OnboardingScreenState extends ConsumerState<OnboardingScreen> {
  int _step = 0;
  final _nameCtrl = TextEditingController();
  final Set<String> _selectedStarterTitles = {
    'Morning Hydration (500ml)',
    '5-Minute Quiet Meditation',
  };

  static const _starters = [
    ('Morning Hydration (500ml)', 'water', TimeOfDaySlot.morning),
    ('5-Minute Quiet Meditation', 'zen', TimeOfDaySlot.morning),
    ('Daily 20-Minute Walk', 'walk', TimeOfDaySlot.afternoon),
    ('Daily Reading (15 Pages)', 'book', TimeOfDaySlot.evening),
    ('Digital Sunset at 10 PM', 'moon', TimeOfDaySlot.evening),
  ];

  @override
  void dispose() {
    _nameCtrl.dispose();
    super.dispose();
  }

  Future<void> _finishOnboarding() async {
    HapticFeedback.mediumImpact();
    final prefs = ref.read(preferencesRepositoryProvider);
    final hRepo = ref.read(habitRepositoryProvider);

    await prefs.setUserName(_nameCtrl.text.trim());
    for (final s in _starters) {
      if (_selectedStarterTitles.contains(s.$1)) {
        await hRepo.upsertHabit(
          Habit(name: s.$1, icon: s.$2, timeOfDay: s.$3),
        );
      }
    }
    await prefs.setOnboardingCompleted(true);
  }

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    return Scaffold(
      backgroundColor: c.background,
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: AnimatedSwitcher(
            duration: AppMotion.transitionDuration,
            switchInCurve: AppMotion.entranceCurve,
            switchOutCurve: AppMotion.exitCurve,
            child: switch (_step) {
              0 => Column(
                  key: const ValueKey(0),
                  children: [
                    const Spacer(),
                    const Hero(
                      tag: 'forma_emblem',
                      flightShuttleBuilder: formaHeroFlightBuilder,
                      child: FormaEmblem(size: 112, animated: true),
                    ),
                    const SizedBox(height: 28),
                    Text(
                      'Welcome to Forma',
                      style: FormaTypography.displayMedium.copyWith(
                        color: c.textPrimary,
                        fontWeight: FontWeight.w800,
                      ),
                    ),
                    const SizedBox(height: 8),
                    Text(
                      'A calm, intentional sanctuary for daily rituals and deep focus.',
                      textAlign: TextAlign.center,
                      style: FormaTypography.bodyMedium
                          .copyWith(color: c.textSecondary),
                    ),
                    const SizedBox(height: 28),
                    TextField(
                      controller: _nameCtrl,
                      textCapitalization: TextCapitalization.words,
                      decoration: InputDecoration(
                        hintText: 'What should we call you? (Optional)',
                        filled: true,
                        fillColor: c.surface,
                        border: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(16),
                          borderSide: BorderSide(color: c.border),
                        ),
                      ),
                    ),
                    const Spacer(),
                    FormaButton(
                      text: 'Continue',
                      fullWidth: true,
                      height: 52,
                      onClick: () => setState(() => _step = 1),
                    ),
                  ],
                ),
              _ => Column(
                  key: const ValueKey(1),
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    IconButton(
                      onPressed: () => setState(() => _step = 0),
                      icon:
                          Icon(Icons.arrow_back_rounded, color: c.textPrimary),
                    ),
                    const SizedBox(height: 8),
                    Text(
                      'Choose Starter Rituals',
                      style: FormaTypography.headlineLarge.copyWith(
                        color: c.textPrimary,
                        fontWeight: FontWeight.w800,
                      ),
                    ),
                    const SizedBox(height: 6),
                    Text(
                      'Select up to 3 keystone rituals to anchor your sanctuary.',
                      style: FormaTypography.bodySmall
                          .copyWith(color: c.textSecondary),
                    ),
                    const SizedBox(height: 18),
                    Expanded(
                      child: ListView.builder(
                        physics: AppMotion.scrollPhysics,
                        itemCount: _starters.length,
                        itemBuilder: (context, idx) {
                          final s = _starters[idx];
                          final sel = _selectedStarterTitles.contains(s.$1);
                          return Padding(
                            padding: const EdgeInsets.only(bottom: 10),
                            child: FormaCard(
                              borderColor: sel ? c.accent : null,
                              onTap: () {
                                setState(() {
                                  if (sel) {
                                    _selectedStarterTitles.remove(s.$1);
                                  } else if (_selectedStarterTitles.length <
                                      3) {
                                    _selectedStarterTitles.add(s.$1);
                                  }
                                });
                              },
                              child: Row(
                                children: [
                                  Icon(
                                    sel
                                        ? Icons.check_circle_rounded
                                        : Icons.radio_button_unchecked_rounded,
                                    color: sel ? c.accent : c.textTertiary,
                                  ),
                                  const SizedBox(width: 12),
                                  Expanded(
                                    child: Text(
                                      s.$1,
                                      style:
                                          FormaTypography.titleSmall.copyWith(
                                        color: c.textPrimary,
                                        fontWeight: FontWeight.w700,
                                      ),
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          );
                        },
                      ),
                    ),
                    FormaButton(
                      text: 'Enter Your Sanctuary',
                      fullWidth: true,
                      height: 52,
                      onClick: _finishOnboarding,
                    ),
                  ],
                ),
            },
          ),
        ),
      ),
    );
  }
}
