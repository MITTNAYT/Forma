import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';
import '../../core/designsystem/forma_theme.dart';
import '../../core/designsystem/forma_typography.dart';
import '../../core/motion/app_motion.dart';

/// Clean, unmistakable labeled floating dock with elevated center Add FAB.
class FormaBottomBar extends StatelessWidget {
  const FormaBottomBar({
    super.key,
    required this.currentIndex,
    required this.onTabSelected,
    required this.onAddTap,
  });

  final int currentIndex; // 0: Today, 1: Habits, 2: Insights, 3: You
  final ValueChanged<int> onTabSelected;
  final VoidCallback onAddTap;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    return RepaintBoundary(
      child: Container(
        decoration: BoxDecoration(
          gradient: LinearGradient(
            begin: Alignment.topCenter,
            end: Alignment.bottomCenter,
            colors: [
              Colors.transparent,
              c.background.withValues(alpha: 0.90),
              c.background,
            ],
            stops: const [0.0, 0.35, 0.75],
          ),
        ),
        padding: const EdgeInsets.only(top: 14, bottom: 10),
        child: SafeArea(
          top: false,
          child: Center(
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 420),
              child: Padding(
                padding: const EdgeInsets.symmetric(horizontal: 16),
                child: Container(
                  padding:
                      const EdgeInsets.symmetric(horizontal: 8, vertical: 6),
                  decoration: BoxDecoration(
                    color: c.surface,
                    borderRadius: BorderRadius.circular(30),
                    border: Border.all(color: c.border.withValues(alpha: 0.7)),
                    boxShadow: [
                      BoxShadow(
                        color: c.textPrimary.withValues(alpha: 0.10),
                        blurRadius: 18,
                        offset: const Offset(0, 6),
                      ),
                    ],
                  ),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                    children: [
                      _DockTab(
                        icon: Icons.wb_sunny_outlined,
                        activeIcon: Icons.wb_sunny_rounded,
                        label: 'Today',
                        selected: currentIndex == 0,
                        onTap: () => onTabSelected(0),
                      ),
                      _DockTab(
                        icon: Icons.grid_view_outlined,
                        activeIcon: Icons.grid_view_rounded,
                        label: 'Habits',
                        selected: currentIndex == 1,
                        onTap: () => onTabSelected(1),
                      ),
                      FormaPressEffect(
                        targetScale: 0.88,
                        onTap: () {
                          HapticFeedback.mediumImpact();
                          onAddTap();
                        },
                        child: Container(
                          width: 48,
                          height: 48,
                          decoration: BoxDecoration(
                            color: c.accent,
                            shape: BoxShape.circle,
                            boxShadow: [
                              BoxShadow(
                                color: c.accent.withValues(alpha: 0.36),
                                blurRadius: 12,
                                offset: const Offset(0, 4),
                              ),
                            ],
                          ),
                          child: Icon(Icons.add_rounded,
                              color: c.onAccent, size: 25),
                        ),
                      ),
                      _DockTab(
                        icon: Icons.insights_outlined,
                        activeIcon: Icons.insights_rounded,
                        label: 'Insights',
                        selected: currentIndex == 2,
                        onTap: () => onTabSelected(2),
                      ),
                      _DockTab(
                        icon: Icons.person_outline_rounded,
                        activeIcon: Icons.person_rounded,
                        label: 'You',
                        selected: currentIndex == 3,
                        onTap: () => onTabSelected(3),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}

class _DockTab extends StatelessWidget {
  const _DockTab({
    required this.icon,
    required this.activeIcon,
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final IconData icon;
  final IconData activeIcon;
  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    return FormaPressEffect(
      targetScale: 0.92,
      onTap: () {
        HapticFeedback.selectionClick();
        onTap();
      },
      child: AnimatedContainer(
        duration: AppMotion.microDuration,
        curve: AppMotion.entranceCurve,
        width: 58,
        height: 48,
        decoration: BoxDecoration(
          color: selected ? c.accentSoft : Colors.transparent,
          borderRadius: BorderRadius.circular(18),
        ),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(
              selected ? activeIcon : icon,
              size: 20,
              color: selected ? c.accent : c.textTertiary,
            ),
            const SizedBox(height: 2),
            Text(
              label,
              style: FormaTypography.labelSmall.copyWith(
                fontSize: 9.5,
                fontWeight: selected ? FontWeight.w700 : FontWeight.w500,
                color: selected ? c.accent : c.textTertiary,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
