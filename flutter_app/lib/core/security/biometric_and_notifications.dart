import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:local_auth/local_auth.dart';
import 'package:timezone/data/latest_all.dart' as tz;
import 'package:timezone/timezone.dart' as tz;

class BiometricLockService {
  final LocalAuthentication _auth = LocalAuthentication();

  Future<bool> isBiometricAvailable() async {
    try {
      final canCheck = await _auth.canCheckBiometrics;
      final isSupported = await _auth.isDeviceSupported();
      return canCheck || isSupported;
    } catch (_) {
      return false;
    }
  }

  Future<(bool success, String? error)> authenticate({
    String reason = 'Verify your identity to unlock Forma Sanctuary',
  }) async {
    try {
      final available = await isBiometricAvailable();
      if (!available) {
        return (false, 'Biometric hardware not enrolled on this device.');
      }
      final didAuth = await _auth.authenticate(
        localizedReason: reason,
        options: const AuthenticationOptions(
          biometricOnly: false,
          stickyAuth: true,
        ),
      );
      return (didAuth, didAuth ? null : 'Authentication cancelled');
    } catch (e) {
      return (false, e.toString());
    }
  }
}

class FormaNotificationService {
  FormaNotificationService._();
  static final instance = FormaNotificationService._();

  final FlutterLocalNotificationsPlugin _plugin =
      FlutterLocalNotificationsPlugin();
  bool _initialized = false;

  Future<void> initialize() async {
    if (_initialized) return;
    try {
      tz.initializeTimeZones();
      const androidSettings =
          AndroidInitializationSettings('@drawable/ic_launcher_foreground');
      const settings = InitializationSettings(android: androidSettings);
      await _plugin.initialize(settings);
      _initialized = true;
    } catch (_) {}
  }

  Future<void> showTestNotification() async {
    await initialize();
    const details = NotificationDetails(
      android: AndroidNotificationDetails(
        'forma_rituals',
        'Daily Ritual Reminders',
        channelDescription: 'Calm reminders for your scheduled Forma rituals',
        importance: Importance.high,
        priority: Priority.high,
      ),
    );
    await _plugin.show(
      1001,
      'Forma Sanctuary',
      'Notifications are active and ready for your mindful rituals.',
      details,
    );
  }

  Future<void> scheduleDailyHabitReminder({
    required String habitId,
    required String habitName,
    required int minutesFromMidnight,
  }) async {
    await initialize();
    try {
      final now = tz.TZDateTime.now(tz.local);
      final h = (minutesFromMidnight ~/ 60) % 24;
      final m = minutesFromMidnight % 60;
      var scheduled = tz.TZDateTime(tz.local, now.year, now.month, now.day, h, m);
      if (scheduled.isBefore(now)) {
        scheduled = scheduled.add(const Duration(days: 1));
      }
      const details = NotificationDetails(
        android: AndroidNotificationDetails(
          'forma_rituals',
          'Daily Ritual Reminders',
          channelDescription: 'Gentle daily ritual invitations',
          importance: Importance.defaultImportance,
          priority: Priority.defaultPriority,
        ),
      );
      await _plugin.zonedSchedule(
        habitId.hashCode,
        'Time for $habitName',
        'A quiet moment for your daily intention.',
        scheduled,
        details,
        androidScheduleMode: AndroidScheduleMode.inexactAllowWhileIdle,
        uiLocalNotificationDateInterpretation:
            UILocalNotificationDateInterpretation.absoluteTime,
        matchDateTimeComponents: DateTimeComponents.time,
      );
    } catch (_) {}
  }

  Future<void> cancelHabitReminder(String habitId) async {
    await initialize();
    try {
      await _plugin.cancel(habitId.hashCode);
    } catch (_) {}
  }
}
