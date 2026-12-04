import 'package:intl/intl.dart';

class FormaDateUtils {
  FormaDateUtils._();

  static DateTime dateOnly(DateTime dt) => DateTime(dt.year, dt.month, dt.day);

  static DateTime today() => dateOnly(DateTime.now());

  static String formatDateIso(DateTime dt) =>
      DateFormat('yyyy-MM-dd').format(dt);

  static DateTime? tryParseIso(String? iso) {
    if (iso == null || iso.trim().isEmpty) return null;
    try {
      final parsed = DateTime.parse(iso.trim());
      return dateOnly(parsed);
    } catch (_) {
      return null;
    }
  }

  static List<DateTime> getFiveWeekPastDates(DateTime referenceDate) {
    final ref = dateOnly(referenceDate);
    return List.generate(35, (i) => ref.subtract(Duration(days: 34 - i)));
  }

  static List<DateTime> getWeekDaysMondayToSunday(DateTime selectedDate) {
    final d = dateOnly(selectedDate);
    final diffFromMon = d.weekday - DateTime.monday;
    final monday = d.subtract(Duration(days: diffFromMon));
    return List.generate(7, (i) => monday.add(Duration(days: i)));
  }

  static int getIsoWeekNumber(DateTime date) {
    final dayOfYear = int.parse(DateFormat('D').format(date));
    final woy = ((dayOfYear - date.weekday + 10) / 7).floor();
    return woy < 1 ? 52 : (woy > 52 ? 1 : woy);
  }

  static String formatTime12Hour(String? hhMm) {
    if (hhMm == null || hhMm.isEmpty) return 'Anytime today';
    try {
      final parts = hhMm.split(':');
      final h = int.parse(parts[0]);
      final m = int.parse(parts[1]);
      final amPm = h < 12 ? 'AM' : 'PM';
      final h12 = h % 12 == 0 ? 12 : h % 12;
      return '$h12:${m.toString().padLeft(2, '0')} $amPm';
    } catch (_) {
      return hhMm;
    }
  }

  static String formatMinutesFromMidnight(int minutes) {
    final h = (minutes ~/ 60) % 24;
    final m = minutes % 60;
    final amPm = h < 12 ? 'AM' : 'PM';
    final h12 = h % 12 == 0 ? 12 : h % 12;
    return '$h12:${m.toString().padLeft(2, '0')} $amPm';
  }
}
