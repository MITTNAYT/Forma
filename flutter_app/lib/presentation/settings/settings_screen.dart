import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:share_plus/share_plus.dart';
import '../../core/designsystem/forma_colors.dart';
import '../../core/designsystem/forma_motion.dart';
import '../../core/designsystem/forma_theme.dart';
import '../../core/designsystem/forma_typography.dart';
import '../../core/designsystem/components/forma_components.dart';
import '../../core/motion/app_motion.dart';
import '../../core/security/biometric_and_notifications.dart';
import '../../core/utils/data_export_manager.dart';
import '../../domain/models/habit.dart';
import '../../domain/models/stats_and_social.dart';
import '../../domain/models/timeline_item.dart';
import '../mindfulness/mindfulness_sheets.dart';
import '../providers/app_providers.dart';

class SettingsScreen extends ConsumerWidget {
  const SettingsScreen({super.key});

  void _showToast(BuildContext context, String msg) {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(SnackBar(content: Text(msg)));
  }

  Future<void> _editProfile(
    BuildContext context,
    WidgetRef ref,
    String currentName,
  ) async {
    final ctrl = TextEditingController(text: currentName);
    await showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Your Name'),
        content: TextField(
          controller: ctrl,
          autofocus: true,
          textCapitalization: TextCapitalization.words,
          decoration: const InputDecoration(hintText: 'Enter your name'),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx),
            child: const Text('Cancel'),
          ),
          TextButton(
            onPressed: () async {
              await ref
                  .read(preferencesRepositoryProvider)
                  .setUserName(ctrl.text.trim());
              if (ctx.mounted) Navigator.pop(ctx);
            },
            child: const Text('Save'),
          ),
        ],
      ),
    );
  }

  Future<void> _showRestoreDialog(BuildContext context, WidgetRef ref) async {
    final importCtrl = TextEditingController();

    await showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Restore Backup'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Paste exported Forma JSON backup below to restore habits and blocks.',
            ),
            const SizedBox(height: 10),
            TextField(
              controller: importCtrl,
              maxLines: 5,
              decoration: const InputDecoration(
                hintText: '{"habits": [...], "timelineItems": [...]}',
                border: OutlineInputBorder(),
              ),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(ctx),
            child: const Text('Cancel'),
          ),
          TextButton(
            onPressed: () async {
              try {
                final map =
                    jsonDecode(importCtrl.text.trim()) as Map<String, dynamic>;
                final hRepo = ref.read(habitRepositoryProvider);
                final tRepo = ref.read(timelineRepositoryProvider);
                var count = 0;
                for (final hJson in (map['habits'] as List<dynamic>? ?? [])) {
                  await hRepo.upsertHabit(
                    Habit.fromJson(Map<String, dynamic>.from(hJson as Map)),
                  );
                  count++;
                }
                for (final tJson
                    in (map['timelineItems'] as List<dynamic>? ?? [])) {
                  await tRepo.upsertItem(
                    TimelineItem.fromJson(
                      Map<String, dynamic>.from(tJson as Map),
                    ),
                  );
                  count++;
                }
                if (ctx.mounted) Navigator.pop(ctx);
                if (context.mounted) {
                  _showToast(context, 'Restored $count items cleanly.');
                }
              } catch (_) {
                if (context.mounted) {
                  _showToast(context, 'Could not parse backup JSON.');
                }
              }
            },
            child: const Text('Restore'),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.formaColors;
    final userName = ref.watch(userNameProvider).valueOrNull ?? '';
    final palette =
        ref.watch(paletteFamilyProvider).valueOrNull ?? PaletteFamily.matchaOat;
    final darkOption =
        ref.watch(darkModeOptionProvider).valueOrNull ?? DarkModeOption.light;
    final bioEnabled =
        ref.watch(biometricLockEnabledProvider).valueOrNull ?? false;
    final notifEnabled =
        ref.watch(notificationsEnabledProvider).valueOrNull ?? true;

    final userInitial =
        userName.trim().isNotEmpty ? userName.trim()[0].toUpperCase() : 'F';

    return Scaffold(
      backgroundColor: c.background,
      body: CustomScrollView(
        physics: AppMotion.scrollPhysics,
        scrollCacheExtent: const ScrollCacheExtent.pixels(500),
        slivers: [
          SliverAppBar(
            floating: true,
            snap: true,
            automaticallyImplyLeading: false,
            backgroundColor: c.background,
            surfaceTintColor: Colors.transparent,
            elevation: 0,
            toolbarHeight: 74,
            titleSpacing: 20,
            title: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  'SANCTUARY',
                  style: FormaTypography.labelSmall.copyWith(
                    color: c.accent,
                    fontWeight: FontWeight.w700,
                    letterSpacing: 1.3,
                  ),
                ),
                Text(
                  'You & Space',
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: FormaTypography.displayMedium.copyWith(
                    color: c.textPrimary,
                    fontWeight: FontWeight.w800,
                    letterSpacing: -0.9,
                  ),
                ),
              ],
            ),
          ),
          SliverPadding(
            padding: const EdgeInsets.only(bottom: 120),
            sliver: SliverList.list(
              children: [
                // ── 1. Clean Profile Card ──────────────────────────────────
                Padding(
                  padding: const EdgeInsets.fromLTRB(20, 6, 20, 14),
                  child: FormaCard(
                    onTap: () => _editProfile(context, ref, userName),
                    child: Row(
                      children: [
                        Container(
                          width: 52,
                          height: 52,
                          decoration: BoxDecoration(
                            color: c.accentSoft,
                            shape: BoxShape.circle,
                          ),
                          alignment: Alignment.center,
                          child: Text(
                            userInitial,
                            style: FormaTypography.headlineMedium.copyWith(
                              color: c.accent,
                              fontWeight: FontWeight.w800,
                            ),
                          ),
                        ),
                        const SizedBox(width: 14),
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                userName.trim().isEmpty
                                    ? 'Set your name'
                                    : userName,
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: FormaTypography.titleLarge.copyWith(
                                  color: c.textPrimary,
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                              const SizedBox(height: 2),
                              Text(
                                'Local-first privacy · Tap to personalize',
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: FormaTypography.bodySmall.copyWith(
                                  color: c.textSecondary,
                                ),
                              ),
                            ],
                          ),
                        ),
                        Icon(Icons.edit_outlined,
                            size: 18, color: c.textTertiary),
                      ],
                    ),
                  ),
                ),

                // ── 2. Quick Sanctuary Shortcuts (Clean 2-Tile Row) ────────
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 20),
                  child: Row(
                    children: [
                      Expanded(
                        child: _QuickShortcutTile(
                          icon: Icons.timer_rounded,
                          title: 'Focus Timer',
                          subtitle: '25m deep flow',
                          onTap: () => context.push(
                            '/focus/quick?title=${Uri.encodeComponent('Deep Focus')}&duration=25&isHabit=false',
                          ),
                        ),
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: _QuickShortcutTile(
                          icon: Icons.air_rounded,
                          title: '1-Min Breathe',
                          subtitle: 'Box calm reset',
                          onTap: () => showFormaModalSheet<void>(
                            context: context,
                            builder: (_) => const BreathingExerciseSheet(),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),

                const SizedBox(height: 20),

                // ── 3. Visual 3-Theme Studio (Matcha Oat, Lavender, Monochrome) ─
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 20),
                  child: Wrap(
                    alignment: WrapAlignment.spaceBetween,
                    crossAxisAlignment: WrapCrossAlignment.center,
                    spacing: 10,
                    runSpacing: 8,
                    children: [
                      Text(
                        'THEME',
                        style: FormaTypography.labelSmall.copyWith(
                          color: c.textTertiary,
                          fontWeight: FontWeight.w700,
                          letterSpacing: 1.2,
                        ),
                      ),
                      Container(
                        padding: const EdgeInsets.all(3),
                        decoration: BoxDecoration(
                          color: c.surface,
                          borderRadius: BorderRadius.circular(12),
                          border: Border.all(
                              color: c.border.withValues(alpha: 0.6)),
                        ),
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: DarkModeOption.values.map((opt) {
                            final sel = darkOption == opt;
                            return FormaPressEffect(
                              onTap: () {
                                HapticFeedback.selectionClick();
                                ref
                                    .read(preferencesRepositoryProvider)
                                    .setDarkModeOption(opt);
                              },
                              child: Container(
                                constraints:
                                    const BoxConstraints(minHeight: 34),
                                padding: const EdgeInsets.symmetric(
                                  horizontal: 11,
                                  vertical: 6,
                                ),
                                decoration: BoxDecoration(
                                  color: sel ? c.accent : Colors.transparent,
                                  borderRadius: BorderRadius.circular(9),
                                ),
                                alignment: Alignment.center,
                                child: Text(
                                  opt.displayName,
                                  style: FormaTypography.labelSmall.copyWith(
                                    color: sel ? c.onAccent : c.textSecondary,
                                    fontWeight: FontWeight.w700,
                                    fontSize: 11,
                                  ),
                                ),
                              ),
                            );
                          }).toList(),
                        ),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 10),
                RepaintBoundary(
                  child: Padding(
                    padding: const EdgeInsets.symmetric(horizontal: 20),
                    child: Row(
                      children:
                          PaletteFamily.values.asMap().entries.map((entry) {
                        final fam = entry.value;
                        final preview = FormaColorScheme.resolve(fam, c.isDark);
                        final sel = palette == fam;
                        return Expanded(
                          child: Padding(
                            padding:
                                EdgeInsets.only(right: entry.key < 2 ? 10 : 0),
                            child: FormaPressEffect(
                              targetScale: 0.94,
                              onTap: () {
                                HapticFeedback.selectionClick();
                                ref
                                    .read(preferencesRepositoryProvider)
                                    .setPaletteFamily(fam);
                              },
                              child: AnimatedContainer(
                                duration: const Duration(milliseconds: 220),
                                height: 106,
                                padding: const EdgeInsets.all(12),
                                decoration: BoxDecoration(
                                  color: preview.background,
                                  borderRadius: BorderRadius.circular(20),
                                  border: Border.all(
                                    color:
                                        sel ? preview.accent : preview.border,
                                    width: sel ? 2.2 : 1,
                                  ),
                                ),
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  mainAxisAlignment:
                                      MainAxisAlignment.spaceBetween,
                                  children: [
                                    Container(
                                      padding: const EdgeInsets.all(6),
                                      decoration: BoxDecoration(
                                        color: preview.surface,
                                        borderRadius: BorderRadius.circular(10),
                                      ),
                                      child: Row(
                                        children: [
                                          Container(
                                            width: 14,
                                            height: 14,
                                            decoration: BoxDecoration(
                                              color: preview.accent,
                                              shape: BoxShape.circle,
                                            ),
                                          ),
                                          const SizedBox(width: 5),
                                          Expanded(
                                            child: Container(
                                              height: 5,
                                              decoration: BoxDecoration(
                                                color: preview.accentSoft,
                                                borderRadius:
                                                    BorderRadius.circular(3),
                                              ),
                                            ),
                                          ),
                                        ],
                                      ),
                                    ),
                                    Row(
                                      mainAxisAlignment:
                                          MainAxisAlignment.spaceBetween,
                                      children: [
                                        Flexible(
                                          child: Text(
                                            fam.displayName,
                                            maxLines: 1,
                                            overflow: TextOverflow.ellipsis,
                                            style: FormaTypography.labelSmall
                                                .copyWith(
                                              color: preview.textPrimary,
                                              fontWeight: FontWeight.w700,
                                              fontSize: 11,
                                            ),
                                          ),
                                        ),
                                        if (sel)
                                          Icon(
                                            Icons.check_circle_rounded,
                                            size: 14,
                                            color: preview.accent,
                                          ),
                                      ],
                                    ),
                                  ],
                                ),
                              ),
                            ),
                          ),
                        );
                      }).toList(),
                    ),
                  ),
                ),

                const SizedBox(height: 20),

                // ── 4. Simple Preferences & Backups ─────────────────────────────
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 20),
                  child: FormaCard(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      children: [
                        SwitchListTile(
                          contentPadding: EdgeInsets.zero,
                          title: const Text('Reminders'),
                          subtitle: const Text('Gentle daily ritual alerts'),
                          value: notifEnabled,
                          activeThumbColor: c.accent,
                          onChanged: (v) => ref
                              .read(preferencesRepositoryProvider)
                              .setNotificationsEnabled(v),
                        ),
                        SwitchListTile(
                          contentPadding: EdgeInsets.zero,
                          title: const Text('App Lock'),
                          subtitle: const Text(
                              'Protect routines with device biometrics'),
                          value: bioEnabled,
                          activeThumbColor: c.accent,
                          onChanged: (val) async {
                            if (val) {
                              final (ok, err) = await ref
                                  .read(biometricServiceProvider)
                                  .authenticate(
                                      reason: 'Enable Forma App Lock');
                              if (!ok) {
                                if (context.mounted) {
                                  _showToast(
                                      context, err ?? 'Verification failed');
                                }
                                return;
                              }
                            }
                            await ref
                                .read(preferencesRepositoryProvider)
                                .setBiometricLockEnabled(val);
                          },
                        ),
                        Divider(color: c.border.withValues(alpha: 0.45)),
                        ListTile(
                          contentPadding: EdgeInsets.zero,
                          leading: Icon(Icons.notifications_active_rounded,
                              color: c.accent),
                          title: const Text('Test Notification'),
                          onTap: () => FormaNotificationService.instance
                              .showTestNotification(),
                        ),
                        ListTile(
                          contentPadding: EdgeInsets.zero,
                          leading:
                              Icon(Icons.ios_share_rounded, color: c.accent),
                          title: const Text('Export JSON Backup'),
                          onTap: () async {
                            final habits =
                                ref.read(allHabitsProvider).valueOrNull ??
                                    const [];
                            final timeline = ref
                                    .read(allTimelineItemsProvider)
                                    .valueOrNull ??
                                const [];
                            final comps =
                                ref.read(allCompletionsProvider).valueOrNull ??
                                    const [];
                            final refl = ref
                                    .read(recentReflectionsProvider)
                                    .valueOrNull ??
                                const [];
                            final json =
                                DataExportManager.generateFullBackupJson(
                              habits: habits,
                              timelineItems: timeline,
                              completions: comps,
                              reflections: refl,
                            );
                            await Share.share(json,
                                subject: 'Forma Backup JSON');
                          },
                        ),
                        ListTile(
                          contentPadding: EdgeInsets.zero,
                          leading: Icon(Icons.restore_rounded, color: c.accent),
                          title: const Text('Restore JSON Backup'),
                          onTap: () => _showRestoreDialog(context, ref),
                        ),
                        ListTile(
                          contentPadding: EdgeInsets.zero,
                          leading:
                              Icon(Icons.description_rounded, color: c.accent),
                          title: const Text('Share Markdown Summary'),
                          onTap: () async {
                            final habits = ref.read(activeHabitsProvider);
                            final timeline = ref
                                    .read(allTimelineItemsProvider)
                                    .valueOrNull ??
                                const [];
                            final focus =
                                ref.read(focusStatsProvider).valueOrNull ??
                                    const FocusTimeStats(
                                      thisWeekMinutes: 0,
                                      thisMonthMinutes: 0,
                                      allTimeMinutes: 0,
                                      topFocusedItems: [],
                                    );
                            final md =
                                DataExportManager.generateMarkdownJournal(
                              habits: habits,
                              timelineItems: timeline,
                              focusStats: focus,
                            );
                            await Share.share(md,
                                subject: 'Forma Flow Journal');
                          },
                        ),
                      ],
                    ),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _QuickShortcutTile extends StatelessWidget {
  const _QuickShortcutTile({
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.onTap,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final c = context.formaColors;
    return FormaCard(
      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
      borderRadius: 18,
      onTap: onTap,
      child: Row(
        children: [
          Container(
            width: 38,
            height: 38,
            decoration: BoxDecoration(
              color: c.accentSoft,
              borderRadius: BorderRadius.circular(11),
            ),
            child: Icon(icon, size: 19, color: c.accent),
          ),
          const SizedBox(width: 10),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  title,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: FormaTypography.titleSmall.copyWith(
                    color: c.textPrimary,
                    fontWeight: FontWeight.w700,
                    fontSize: 13.5,
                  ),
                ),
                Text(
                  subtitle,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: FormaTypography.labelSmall.copyWith(
                    color: c.textSecondary,
                    fontSize: 10.5,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
