enum TimeOfDaySlot {
  morning('Morning', 1),
  afternoon('Afternoon', 2),
  evening('Evening', 3),
  anytime('Anytime', 4);

  const TimeOfDaySlot(this.displayName, this.sortOrder);
  final String displayName;
  final int sortOrder;

  static TimeOfDaySlot fromName(String? value) {
    return TimeOfDaySlot.values.firstWhere(
      (e) => e.name.toLowerCase() == value?.toLowerCase(),
      orElse: () => TimeOfDaySlot.anytime,
    );
  }
}

enum EnergyLevel {
  low('Low Energy', 1),
  medium('Medium Energy', 2),
  high('High Energy', 3);

  const EnergyLevel(this.displayName, this.dotCount);
  final String displayName;
  final int dotCount;

  static EnergyLevel fromName(String? value) {
    return EnergyLevel.values.firstWhere(
      (e) => e.name.toLowerCase() == value?.toLowerCase(),
      orElse: () => EnergyLevel.medium,
    );
  }
}

enum SyncStatus {
  synced,
  pendingSync,
  conflict;

  static SyncStatus fromName(String? value) {
    return SyncStatus.values.firstWhere(
      (e) => e.name.toLowerCase() == value?.toLowerCase(),
      orElse: () => SyncStatus.synced,
    );
  }
}

enum LockTimeout {
  immediately(0, 'Immediately'),
  oneMinute(60, '1 min'),
  fiveMinutes(300, '5 mins');

  const LockTimeout(this.seconds, this.displayName);
  final int seconds;
  final String displayName;

  static LockTimeout fromName(String? value) {
    return LockTimeout.values.firstWhere(
      (e) => e.name == value,
      orElse: () => LockTimeout.oneMinute,
    );
  }
}
