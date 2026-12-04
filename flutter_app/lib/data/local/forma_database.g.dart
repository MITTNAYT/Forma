// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'forma_database.dart';

// ignore_for_file: type=lint
class $HabitsTableTable extends HabitsTable
    with TableInfo<$HabitsTableTable, HabitRow> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $HabitsTableTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
      'id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _nameMeta = const VerificationMeta('name');
  @override
  late final GeneratedColumn<String> name = GeneratedColumn<String>(
      'name', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _iconMeta = const VerificationMeta('icon');
  @override
  late final GeneratedColumn<String> icon = GeneratedColumn<String>(
      'icon', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant('target'));
  static const VerificationMeta _colorTagMeta =
      const VerificationMeta('colorTag');
  @override
  late final GeneratedColumn<String> colorTag = GeneratedColumn<String>(
      'color_tag', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant('#2E6325'));
  static const VerificationMeta _timeOfDayMeta =
      const VerificationMeta('timeOfDay');
  @override
  late final GeneratedColumn<String> timeOfDay = GeneratedColumn<String>(
      'time_of_day', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant('anytime'));
  static const VerificationMeta _energyLevelMeta =
      const VerificationMeta('energyLevel');
  @override
  late final GeneratedColumn<String> energyLevel = GeneratedColumn<String>(
      'energy_level', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant('medium'));
  static const VerificationMeta _repeatDaysJsonMeta =
      const VerificationMeta('repeatDaysJson');
  @override
  late final GeneratedColumn<String> repeatDaysJson = GeneratedColumn<String>(
      'repeat_days_json', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant('[1,2,3,4,5,6,7]'));
  static const VerificationMeta _createdAtMeta =
      const VerificationMeta('createdAt');
  @override
  late final GeneratedColumn<int> createdAt = GeneratedColumn<int>(
      'created_at', aliasedName, false,
      type: DriftSqlType.int, requiredDuringInsert: true);
  static const VerificationMeta _archivedMeta =
      const VerificationMeta('archived');
  @override
  late final GeneratedColumn<bool> archived = GeneratedColumn<bool>(
      'archived', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints:
          GeneratedColumn.constraintIsAlways('CHECK ("archived" IN (0, 1))'),
      defaultValue: const Constant(false));
  static const VerificationMeta _reminderTimeMinutesMeta =
      const VerificationMeta('reminderTimeMinutes');
  @override
  late final GeneratedColumn<int> reminderTimeMinutes = GeneratedColumn<int>(
      'reminder_time_minutes', aliasedName, true,
      type: DriftSqlType.int, requiredDuringInsert: false);
  static const VerificationMeta _updatedAtMeta =
      const VerificationMeta('updatedAt');
  @override
  late final GeneratedColumn<int> updatedAt = GeneratedColumn<int>(
      'updated_at', aliasedName, false,
      type: DriftSqlType.int, requiredDuringInsert: true);
  static const VerificationMeta _stackedAfterHabitIdMeta =
      const VerificationMeta('stackedAfterHabitId');
  @override
  late final GeneratedColumn<String> stackedAfterHabitId =
      GeneratedColumn<String>('stacked_after_habit_id', aliasedName, true,
          type: DriftSqlType.string, requiredDuringInsert: false);
  static const VerificationMeta _stackedCueTextMeta =
      const VerificationMeta('stackedCueText');
  @override
  late final GeneratedColumn<String> stackedCueText = GeneratedColumn<String>(
      'stacked_cue_text', aliasedName, true,
      type: DriftSqlType.string, requiredDuringInsert: false);
  static const VerificationMeta _isWinteringMeta =
      const VerificationMeta('isWintering');
  @override
  late final GeneratedColumn<bool> isWintering = GeneratedColumn<bool>(
      'is_wintering', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints: GeneratedColumn.constraintIsAlways(
          'CHECK ("is_wintering" IN (0, 1))'),
      defaultValue: const Constant(false));
  static const VerificationMeta _startDateMeta =
      const VerificationMeta('startDate');
  @override
  late final GeneratedColumn<String> startDate = GeneratedColumn<String>(
      'start_date', aliasedName, true,
      type: DriftSqlType.string, requiredDuringInsert: false);
  static const VerificationMeta _endDateMeta =
      const VerificationMeta('endDate');
  @override
  late final GeneratedColumn<String> endDate = GeneratedColumn<String>(
      'end_date', aliasedName, true,
      type: DriftSqlType.string, requiredDuringInsert: false);
  static const VerificationMeta _isIndefiniteMeta =
      const VerificationMeta('isIndefinite');
  @override
  late final GeneratedColumn<bool> isIndefinite = GeneratedColumn<bool>(
      'is_indefinite', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints: GeneratedColumn.constraintIsAlways(
          'CHECK ("is_indefinite" IN (0, 1))'),
      defaultValue: const Constant(true));
  static const VerificationMeta _subtasksJsonMeta =
      const VerificationMeta('subtasksJson');
  @override
  late final GeneratedColumn<String> subtasksJson = GeneratedColumn<String>(
      'subtasks_json', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant('[]'));
  static const VerificationMeta _isNegativeMeta =
      const VerificationMeta('isNegative');
  @override
  late final GeneratedColumn<bool> isNegative = GeneratedColumn<bool>(
      'is_negative', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints:
          GeneratedColumn.constraintIsAlways('CHECK ("is_negative" IN (0, 1))'),
      defaultValue: const Constant(false));
  static const VerificationMeta _quitTimestampMeta =
      const VerificationMeta('quitTimestamp');
  @override
  late final GeneratedColumn<int> quitTimestamp = GeneratedColumn<int>(
      'quit_timestamp', aliasedName, true,
      type: DriftSqlType.int, requiredDuringInsert: false);
  static const VerificationMeta _urgesDeflectedMeta =
      const VerificationMeta('urgesDeflected');
  @override
  late final GeneratedColumn<int> urgesDeflected = GeneratedColumn<int>(
      'urges_deflected', aliasedName, false,
      type: DriftSqlType.int,
      requiredDuringInsert: false,
      defaultValue: const Constant(0));
  @override
  List<GeneratedColumn> get $columns => [
        id,
        name,
        icon,
        colorTag,
        timeOfDay,
        energyLevel,
        repeatDaysJson,
        createdAt,
        archived,
        reminderTimeMinutes,
        updatedAt,
        stackedAfterHabitId,
        stackedCueText,
        isWintering,
        startDate,
        endDate,
        isIndefinite,
        subtasksJson,
        isNegative,
        quitTimestamp,
        urgesDeflected
      ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'habits_table';
  @override
  VerificationContext validateIntegrity(Insertable<HabitRow> instance,
      {bool isInserting = false}) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('name')) {
      context.handle(
          _nameMeta, name.isAcceptableOrUnknown(data['name']!, _nameMeta));
    } else if (isInserting) {
      context.missing(_nameMeta);
    }
    if (data.containsKey('icon')) {
      context.handle(
          _iconMeta, icon.isAcceptableOrUnknown(data['icon']!, _iconMeta));
    }
    if (data.containsKey('color_tag')) {
      context.handle(_colorTagMeta,
          colorTag.isAcceptableOrUnknown(data['color_tag']!, _colorTagMeta));
    }
    if (data.containsKey('time_of_day')) {
      context.handle(
          _timeOfDayMeta,
          timeOfDay.isAcceptableOrUnknown(
              data['time_of_day']!, _timeOfDayMeta));
    }
    if (data.containsKey('energy_level')) {
      context.handle(
          _energyLevelMeta,
          energyLevel.isAcceptableOrUnknown(
              data['energy_level']!, _energyLevelMeta));
    }
    if (data.containsKey('repeat_days_json')) {
      context.handle(
          _repeatDaysJsonMeta,
          repeatDaysJson.isAcceptableOrUnknown(
              data['repeat_days_json']!, _repeatDaysJsonMeta));
    }
    if (data.containsKey('created_at')) {
      context.handle(_createdAtMeta,
          createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta));
    } else if (isInserting) {
      context.missing(_createdAtMeta);
    }
    if (data.containsKey('archived')) {
      context.handle(_archivedMeta,
          archived.isAcceptableOrUnknown(data['archived']!, _archivedMeta));
    }
    if (data.containsKey('reminder_time_minutes')) {
      context.handle(
          _reminderTimeMinutesMeta,
          reminderTimeMinutes.isAcceptableOrUnknown(
              data['reminder_time_minutes']!, _reminderTimeMinutesMeta));
    }
    if (data.containsKey('updated_at')) {
      context.handle(_updatedAtMeta,
          updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta));
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    if (data.containsKey('stacked_after_habit_id')) {
      context.handle(
          _stackedAfterHabitIdMeta,
          stackedAfterHabitId.isAcceptableOrUnknown(
              data['stacked_after_habit_id']!, _stackedAfterHabitIdMeta));
    }
    if (data.containsKey('stacked_cue_text')) {
      context.handle(
          _stackedCueTextMeta,
          stackedCueText.isAcceptableOrUnknown(
              data['stacked_cue_text']!, _stackedCueTextMeta));
    }
    if (data.containsKey('is_wintering')) {
      context.handle(
          _isWinteringMeta,
          isWintering.isAcceptableOrUnknown(
              data['is_wintering']!, _isWinteringMeta));
    }
    if (data.containsKey('start_date')) {
      context.handle(_startDateMeta,
          startDate.isAcceptableOrUnknown(data['start_date']!, _startDateMeta));
    }
    if (data.containsKey('end_date')) {
      context.handle(_endDateMeta,
          endDate.isAcceptableOrUnknown(data['end_date']!, _endDateMeta));
    }
    if (data.containsKey('is_indefinite')) {
      context.handle(
          _isIndefiniteMeta,
          isIndefinite.isAcceptableOrUnknown(
              data['is_indefinite']!, _isIndefiniteMeta));
    }
    if (data.containsKey('subtasks_json')) {
      context.handle(
          _subtasksJsonMeta,
          subtasksJson.isAcceptableOrUnknown(
              data['subtasks_json']!, _subtasksJsonMeta));
    }
    if (data.containsKey('is_negative')) {
      context.handle(
          _isNegativeMeta,
          isNegative.isAcceptableOrUnknown(
              data['is_negative']!, _isNegativeMeta));
    }
    if (data.containsKey('quit_timestamp')) {
      context.handle(
          _quitTimestampMeta,
          quitTimestamp.isAcceptableOrUnknown(
              data['quit_timestamp']!, _quitTimestampMeta));
    }
    if (data.containsKey('urges_deflected')) {
      context.handle(
          _urgesDeflectedMeta,
          urgesDeflected.isAcceptableOrUnknown(
              data['urges_deflected']!, _urgesDeflectedMeta));
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  HabitRow map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return HabitRow(
      id: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}id'])!,
      name: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}name'])!,
      icon: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}icon'])!,
      colorTag: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}color_tag'])!,
      timeOfDay: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}time_of_day'])!,
      energyLevel: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}energy_level'])!,
      repeatDaysJson: attachedDatabase.typeMapping.read(
          DriftSqlType.string, data['${effectivePrefix}repeat_days_json'])!,
      createdAt: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}created_at'])!,
      archived: attachedDatabase.typeMapping
          .read(DriftSqlType.bool, data['${effectivePrefix}archived'])!,
      reminderTimeMinutes: attachedDatabase.typeMapping.read(
          DriftSqlType.int, data['${effectivePrefix}reminder_time_minutes']),
      updatedAt: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}updated_at'])!,
      stackedAfterHabitId: attachedDatabase.typeMapping.read(
          DriftSqlType.string,
          data['${effectivePrefix}stacked_after_habit_id']),
      stackedCueText: attachedDatabase.typeMapping.read(
          DriftSqlType.string, data['${effectivePrefix}stacked_cue_text']),
      isWintering: attachedDatabase.typeMapping
          .read(DriftSqlType.bool, data['${effectivePrefix}is_wintering'])!,
      startDate: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}start_date']),
      endDate: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}end_date']),
      isIndefinite: attachedDatabase.typeMapping
          .read(DriftSqlType.bool, data['${effectivePrefix}is_indefinite'])!,
      subtasksJson: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}subtasks_json'])!,
      isNegative: attachedDatabase.typeMapping
          .read(DriftSqlType.bool, data['${effectivePrefix}is_negative'])!,
      quitTimestamp: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}quit_timestamp']),
      urgesDeflected: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}urges_deflected'])!,
    );
  }

  @override
  $HabitsTableTable createAlias(String alias) {
    return $HabitsTableTable(attachedDatabase, alias);
  }
}

class HabitRow extends DataClass implements Insertable<HabitRow> {
  final String id;
  final String name;
  final String icon;
  final String colorTag;
  final String timeOfDay;
  final String energyLevel;
  final String repeatDaysJson;
  final int createdAt;
  final bool archived;
  final int? reminderTimeMinutes;
  final int updatedAt;
  final String? stackedAfterHabitId;
  final String? stackedCueText;
  final bool isWintering;
  final String? startDate;
  final String? endDate;
  final bool isIndefinite;
  final String subtasksJson;
  final bool isNegative;
  final int? quitTimestamp;
  final int urgesDeflected;
  const HabitRow(
      {required this.id,
      required this.name,
      required this.icon,
      required this.colorTag,
      required this.timeOfDay,
      required this.energyLevel,
      required this.repeatDaysJson,
      required this.createdAt,
      required this.archived,
      this.reminderTimeMinutes,
      required this.updatedAt,
      this.stackedAfterHabitId,
      this.stackedCueText,
      required this.isWintering,
      this.startDate,
      this.endDate,
      required this.isIndefinite,
      required this.subtasksJson,
      required this.isNegative,
      this.quitTimestamp,
      required this.urgesDeflected});
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['name'] = Variable<String>(name);
    map['icon'] = Variable<String>(icon);
    map['color_tag'] = Variable<String>(colorTag);
    map['time_of_day'] = Variable<String>(timeOfDay);
    map['energy_level'] = Variable<String>(energyLevel);
    map['repeat_days_json'] = Variable<String>(repeatDaysJson);
    map['created_at'] = Variable<int>(createdAt);
    map['archived'] = Variable<bool>(archived);
    if (!nullToAbsent || reminderTimeMinutes != null) {
      map['reminder_time_minutes'] = Variable<int>(reminderTimeMinutes);
    }
    map['updated_at'] = Variable<int>(updatedAt);
    if (!nullToAbsent || stackedAfterHabitId != null) {
      map['stacked_after_habit_id'] = Variable<String>(stackedAfterHabitId);
    }
    if (!nullToAbsent || stackedCueText != null) {
      map['stacked_cue_text'] = Variable<String>(stackedCueText);
    }
    map['is_wintering'] = Variable<bool>(isWintering);
    if (!nullToAbsent || startDate != null) {
      map['start_date'] = Variable<String>(startDate);
    }
    if (!nullToAbsent || endDate != null) {
      map['end_date'] = Variable<String>(endDate);
    }
    map['is_indefinite'] = Variable<bool>(isIndefinite);
    map['subtasks_json'] = Variable<String>(subtasksJson);
    map['is_negative'] = Variable<bool>(isNegative);
    if (!nullToAbsent || quitTimestamp != null) {
      map['quit_timestamp'] = Variable<int>(quitTimestamp);
    }
    map['urges_deflected'] = Variable<int>(urgesDeflected);
    return map;
  }

  HabitsTableCompanion toCompanion(bool nullToAbsent) {
    return HabitsTableCompanion(
      id: Value(id),
      name: Value(name),
      icon: Value(icon),
      colorTag: Value(colorTag),
      timeOfDay: Value(timeOfDay),
      energyLevel: Value(energyLevel),
      repeatDaysJson: Value(repeatDaysJson),
      createdAt: Value(createdAt),
      archived: Value(archived),
      reminderTimeMinutes: reminderTimeMinutes == null && nullToAbsent
          ? const Value.absent()
          : Value(reminderTimeMinutes),
      updatedAt: Value(updatedAt),
      stackedAfterHabitId: stackedAfterHabitId == null && nullToAbsent
          ? const Value.absent()
          : Value(stackedAfterHabitId),
      stackedCueText: stackedCueText == null && nullToAbsent
          ? const Value.absent()
          : Value(stackedCueText),
      isWintering: Value(isWintering),
      startDate: startDate == null && nullToAbsent
          ? const Value.absent()
          : Value(startDate),
      endDate: endDate == null && nullToAbsent
          ? const Value.absent()
          : Value(endDate),
      isIndefinite: Value(isIndefinite),
      subtasksJson: Value(subtasksJson),
      isNegative: Value(isNegative),
      quitTimestamp: quitTimestamp == null && nullToAbsent
          ? const Value.absent()
          : Value(quitTimestamp),
      urgesDeflected: Value(urgesDeflected),
    );
  }

  factory HabitRow.fromJson(Map<String, dynamic> json,
      {ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return HabitRow(
      id: serializer.fromJson<String>(json['id']),
      name: serializer.fromJson<String>(json['name']),
      icon: serializer.fromJson<String>(json['icon']),
      colorTag: serializer.fromJson<String>(json['colorTag']),
      timeOfDay: serializer.fromJson<String>(json['timeOfDay']),
      energyLevel: serializer.fromJson<String>(json['energyLevel']),
      repeatDaysJson: serializer.fromJson<String>(json['repeatDaysJson']),
      createdAt: serializer.fromJson<int>(json['createdAt']),
      archived: serializer.fromJson<bool>(json['archived']),
      reminderTimeMinutes:
          serializer.fromJson<int?>(json['reminderTimeMinutes']),
      updatedAt: serializer.fromJson<int>(json['updatedAt']),
      stackedAfterHabitId:
          serializer.fromJson<String?>(json['stackedAfterHabitId']),
      stackedCueText: serializer.fromJson<String?>(json['stackedCueText']),
      isWintering: serializer.fromJson<bool>(json['isWintering']),
      startDate: serializer.fromJson<String?>(json['startDate']),
      endDate: serializer.fromJson<String?>(json['endDate']),
      isIndefinite: serializer.fromJson<bool>(json['isIndefinite']),
      subtasksJson: serializer.fromJson<String>(json['subtasksJson']),
      isNegative: serializer.fromJson<bool>(json['isNegative']),
      quitTimestamp: serializer.fromJson<int?>(json['quitTimestamp']),
      urgesDeflected: serializer.fromJson<int>(json['urgesDeflected']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'name': serializer.toJson<String>(name),
      'icon': serializer.toJson<String>(icon),
      'colorTag': serializer.toJson<String>(colorTag),
      'timeOfDay': serializer.toJson<String>(timeOfDay),
      'energyLevel': serializer.toJson<String>(energyLevel),
      'repeatDaysJson': serializer.toJson<String>(repeatDaysJson),
      'createdAt': serializer.toJson<int>(createdAt),
      'archived': serializer.toJson<bool>(archived),
      'reminderTimeMinutes': serializer.toJson<int?>(reminderTimeMinutes),
      'updatedAt': serializer.toJson<int>(updatedAt),
      'stackedAfterHabitId': serializer.toJson<String?>(stackedAfterHabitId),
      'stackedCueText': serializer.toJson<String?>(stackedCueText),
      'isWintering': serializer.toJson<bool>(isWintering),
      'startDate': serializer.toJson<String?>(startDate),
      'endDate': serializer.toJson<String?>(endDate),
      'isIndefinite': serializer.toJson<bool>(isIndefinite),
      'subtasksJson': serializer.toJson<String>(subtasksJson),
      'isNegative': serializer.toJson<bool>(isNegative),
      'quitTimestamp': serializer.toJson<int?>(quitTimestamp),
      'urgesDeflected': serializer.toJson<int>(urgesDeflected),
    };
  }

  HabitRow copyWith(
          {String? id,
          String? name,
          String? icon,
          String? colorTag,
          String? timeOfDay,
          String? energyLevel,
          String? repeatDaysJson,
          int? createdAt,
          bool? archived,
          Value<int?> reminderTimeMinutes = const Value.absent(),
          int? updatedAt,
          Value<String?> stackedAfterHabitId = const Value.absent(),
          Value<String?> stackedCueText = const Value.absent(),
          bool? isWintering,
          Value<String?> startDate = const Value.absent(),
          Value<String?> endDate = const Value.absent(),
          bool? isIndefinite,
          String? subtasksJson,
          bool? isNegative,
          Value<int?> quitTimestamp = const Value.absent(),
          int? urgesDeflected}) =>
      HabitRow(
        id: id ?? this.id,
        name: name ?? this.name,
        icon: icon ?? this.icon,
        colorTag: colorTag ?? this.colorTag,
        timeOfDay: timeOfDay ?? this.timeOfDay,
        energyLevel: energyLevel ?? this.energyLevel,
        repeatDaysJson: repeatDaysJson ?? this.repeatDaysJson,
        createdAt: createdAt ?? this.createdAt,
        archived: archived ?? this.archived,
        reminderTimeMinutes: reminderTimeMinutes.present
            ? reminderTimeMinutes.value
            : this.reminderTimeMinutes,
        updatedAt: updatedAt ?? this.updatedAt,
        stackedAfterHabitId: stackedAfterHabitId.present
            ? stackedAfterHabitId.value
            : this.stackedAfterHabitId,
        stackedCueText:
            stackedCueText.present ? stackedCueText.value : this.stackedCueText,
        isWintering: isWintering ?? this.isWintering,
        startDate: startDate.present ? startDate.value : this.startDate,
        endDate: endDate.present ? endDate.value : this.endDate,
        isIndefinite: isIndefinite ?? this.isIndefinite,
        subtasksJson: subtasksJson ?? this.subtasksJson,
        isNegative: isNegative ?? this.isNegative,
        quitTimestamp:
            quitTimestamp.present ? quitTimestamp.value : this.quitTimestamp,
        urgesDeflected: urgesDeflected ?? this.urgesDeflected,
      );
  HabitRow copyWithCompanion(HabitsTableCompanion data) {
    return HabitRow(
      id: data.id.present ? data.id.value : this.id,
      name: data.name.present ? data.name.value : this.name,
      icon: data.icon.present ? data.icon.value : this.icon,
      colorTag: data.colorTag.present ? data.colorTag.value : this.colorTag,
      timeOfDay: data.timeOfDay.present ? data.timeOfDay.value : this.timeOfDay,
      energyLevel:
          data.energyLevel.present ? data.energyLevel.value : this.energyLevel,
      repeatDaysJson: data.repeatDaysJson.present
          ? data.repeatDaysJson.value
          : this.repeatDaysJson,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      archived: data.archived.present ? data.archived.value : this.archived,
      reminderTimeMinutes: data.reminderTimeMinutes.present
          ? data.reminderTimeMinutes.value
          : this.reminderTimeMinutes,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
      stackedAfterHabitId: data.stackedAfterHabitId.present
          ? data.stackedAfterHabitId.value
          : this.stackedAfterHabitId,
      stackedCueText: data.stackedCueText.present
          ? data.stackedCueText.value
          : this.stackedCueText,
      isWintering:
          data.isWintering.present ? data.isWintering.value : this.isWintering,
      startDate: data.startDate.present ? data.startDate.value : this.startDate,
      endDate: data.endDate.present ? data.endDate.value : this.endDate,
      isIndefinite: data.isIndefinite.present
          ? data.isIndefinite.value
          : this.isIndefinite,
      subtasksJson: data.subtasksJson.present
          ? data.subtasksJson.value
          : this.subtasksJson,
      isNegative:
          data.isNegative.present ? data.isNegative.value : this.isNegative,
      quitTimestamp: data.quitTimestamp.present
          ? data.quitTimestamp.value
          : this.quitTimestamp,
      urgesDeflected: data.urgesDeflected.present
          ? data.urgesDeflected.value
          : this.urgesDeflected,
    );
  }

  @override
  String toString() {
    return (StringBuffer('HabitRow(')
          ..write('id: $id, ')
          ..write('name: $name, ')
          ..write('icon: $icon, ')
          ..write('colorTag: $colorTag, ')
          ..write('timeOfDay: $timeOfDay, ')
          ..write('energyLevel: $energyLevel, ')
          ..write('repeatDaysJson: $repeatDaysJson, ')
          ..write('createdAt: $createdAt, ')
          ..write('archived: $archived, ')
          ..write('reminderTimeMinutes: $reminderTimeMinutes, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('stackedAfterHabitId: $stackedAfterHabitId, ')
          ..write('stackedCueText: $stackedCueText, ')
          ..write('isWintering: $isWintering, ')
          ..write('startDate: $startDate, ')
          ..write('endDate: $endDate, ')
          ..write('isIndefinite: $isIndefinite, ')
          ..write('subtasksJson: $subtasksJson, ')
          ..write('isNegative: $isNegative, ')
          ..write('quitTimestamp: $quitTimestamp, ')
          ..write('urgesDeflected: $urgesDeflected')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hashAll([
        id,
        name,
        icon,
        colorTag,
        timeOfDay,
        energyLevel,
        repeatDaysJson,
        createdAt,
        archived,
        reminderTimeMinutes,
        updatedAt,
        stackedAfterHabitId,
        stackedCueText,
        isWintering,
        startDate,
        endDate,
        isIndefinite,
        subtasksJson,
        isNegative,
        quitTimestamp,
        urgesDeflected
      ]);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is HabitRow &&
          other.id == this.id &&
          other.name == this.name &&
          other.icon == this.icon &&
          other.colorTag == this.colorTag &&
          other.timeOfDay == this.timeOfDay &&
          other.energyLevel == this.energyLevel &&
          other.repeatDaysJson == this.repeatDaysJson &&
          other.createdAt == this.createdAt &&
          other.archived == this.archived &&
          other.reminderTimeMinutes == this.reminderTimeMinutes &&
          other.updatedAt == this.updatedAt &&
          other.stackedAfterHabitId == this.stackedAfterHabitId &&
          other.stackedCueText == this.stackedCueText &&
          other.isWintering == this.isWintering &&
          other.startDate == this.startDate &&
          other.endDate == this.endDate &&
          other.isIndefinite == this.isIndefinite &&
          other.subtasksJson == this.subtasksJson &&
          other.isNegative == this.isNegative &&
          other.quitTimestamp == this.quitTimestamp &&
          other.urgesDeflected == this.urgesDeflected);
}

class HabitsTableCompanion extends UpdateCompanion<HabitRow> {
  final Value<String> id;
  final Value<String> name;
  final Value<String> icon;
  final Value<String> colorTag;
  final Value<String> timeOfDay;
  final Value<String> energyLevel;
  final Value<String> repeatDaysJson;
  final Value<int> createdAt;
  final Value<bool> archived;
  final Value<int?> reminderTimeMinutes;
  final Value<int> updatedAt;
  final Value<String?> stackedAfterHabitId;
  final Value<String?> stackedCueText;
  final Value<bool> isWintering;
  final Value<String?> startDate;
  final Value<String?> endDate;
  final Value<bool> isIndefinite;
  final Value<String> subtasksJson;
  final Value<bool> isNegative;
  final Value<int?> quitTimestamp;
  final Value<int> urgesDeflected;
  final Value<int> rowid;
  const HabitsTableCompanion({
    this.id = const Value.absent(),
    this.name = const Value.absent(),
    this.icon = const Value.absent(),
    this.colorTag = const Value.absent(),
    this.timeOfDay = const Value.absent(),
    this.energyLevel = const Value.absent(),
    this.repeatDaysJson = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.archived = const Value.absent(),
    this.reminderTimeMinutes = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.stackedAfterHabitId = const Value.absent(),
    this.stackedCueText = const Value.absent(),
    this.isWintering = const Value.absent(),
    this.startDate = const Value.absent(),
    this.endDate = const Value.absent(),
    this.isIndefinite = const Value.absent(),
    this.subtasksJson = const Value.absent(),
    this.isNegative = const Value.absent(),
    this.quitTimestamp = const Value.absent(),
    this.urgesDeflected = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  HabitsTableCompanion.insert({
    required String id,
    required String name,
    this.icon = const Value.absent(),
    this.colorTag = const Value.absent(),
    this.timeOfDay = const Value.absent(),
    this.energyLevel = const Value.absent(),
    this.repeatDaysJson = const Value.absent(),
    required int createdAt,
    this.archived = const Value.absent(),
    this.reminderTimeMinutes = const Value.absent(),
    required int updatedAt,
    this.stackedAfterHabitId = const Value.absent(),
    this.stackedCueText = const Value.absent(),
    this.isWintering = const Value.absent(),
    this.startDate = const Value.absent(),
    this.endDate = const Value.absent(),
    this.isIndefinite = const Value.absent(),
    this.subtasksJson = const Value.absent(),
    this.isNegative = const Value.absent(),
    this.quitTimestamp = const Value.absent(),
    this.urgesDeflected = const Value.absent(),
    this.rowid = const Value.absent(),
  })  : id = Value(id),
        name = Value(name),
        createdAt = Value(createdAt),
        updatedAt = Value(updatedAt);
  static Insertable<HabitRow> custom({
    Expression<String>? id,
    Expression<String>? name,
    Expression<String>? icon,
    Expression<String>? colorTag,
    Expression<String>? timeOfDay,
    Expression<String>? energyLevel,
    Expression<String>? repeatDaysJson,
    Expression<int>? createdAt,
    Expression<bool>? archived,
    Expression<int>? reminderTimeMinutes,
    Expression<int>? updatedAt,
    Expression<String>? stackedAfterHabitId,
    Expression<String>? stackedCueText,
    Expression<bool>? isWintering,
    Expression<String>? startDate,
    Expression<String>? endDate,
    Expression<bool>? isIndefinite,
    Expression<String>? subtasksJson,
    Expression<bool>? isNegative,
    Expression<int>? quitTimestamp,
    Expression<int>? urgesDeflected,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (name != null) 'name': name,
      if (icon != null) 'icon': icon,
      if (colorTag != null) 'color_tag': colorTag,
      if (timeOfDay != null) 'time_of_day': timeOfDay,
      if (energyLevel != null) 'energy_level': energyLevel,
      if (repeatDaysJson != null) 'repeat_days_json': repeatDaysJson,
      if (createdAt != null) 'created_at': createdAt,
      if (archived != null) 'archived': archived,
      if (reminderTimeMinutes != null)
        'reminder_time_minutes': reminderTimeMinutes,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (stackedAfterHabitId != null)
        'stacked_after_habit_id': stackedAfterHabitId,
      if (stackedCueText != null) 'stacked_cue_text': stackedCueText,
      if (isWintering != null) 'is_wintering': isWintering,
      if (startDate != null) 'start_date': startDate,
      if (endDate != null) 'end_date': endDate,
      if (isIndefinite != null) 'is_indefinite': isIndefinite,
      if (subtasksJson != null) 'subtasks_json': subtasksJson,
      if (isNegative != null) 'is_negative': isNegative,
      if (quitTimestamp != null) 'quit_timestamp': quitTimestamp,
      if (urgesDeflected != null) 'urges_deflected': urgesDeflected,
      if (rowid != null) 'rowid': rowid,
    });
  }

  HabitsTableCompanion copyWith(
      {Value<String>? id,
      Value<String>? name,
      Value<String>? icon,
      Value<String>? colorTag,
      Value<String>? timeOfDay,
      Value<String>? energyLevel,
      Value<String>? repeatDaysJson,
      Value<int>? createdAt,
      Value<bool>? archived,
      Value<int?>? reminderTimeMinutes,
      Value<int>? updatedAt,
      Value<String?>? stackedAfterHabitId,
      Value<String?>? stackedCueText,
      Value<bool>? isWintering,
      Value<String?>? startDate,
      Value<String?>? endDate,
      Value<bool>? isIndefinite,
      Value<String>? subtasksJson,
      Value<bool>? isNegative,
      Value<int?>? quitTimestamp,
      Value<int>? urgesDeflected,
      Value<int>? rowid}) {
    return HabitsTableCompanion(
      id: id ?? this.id,
      name: name ?? this.name,
      icon: icon ?? this.icon,
      colorTag: colorTag ?? this.colorTag,
      timeOfDay: timeOfDay ?? this.timeOfDay,
      energyLevel: energyLevel ?? this.energyLevel,
      repeatDaysJson: repeatDaysJson ?? this.repeatDaysJson,
      createdAt: createdAt ?? this.createdAt,
      archived: archived ?? this.archived,
      reminderTimeMinutes: reminderTimeMinutes ?? this.reminderTimeMinutes,
      updatedAt: updatedAt ?? this.updatedAt,
      stackedAfterHabitId: stackedAfterHabitId ?? this.stackedAfterHabitId,
      stackedCueText: stackedCueText ?? this.stackedCueText,
      isWintering: isWintering ?? this.isWintering,
      startDate: startDate ?? this.startDate,
      endDate: endDate ?? this.endDate,
      isIndefinite: isIndefinite ?? this.isIndefinite,
      subtasksJson: subtasksJson ?? this.subtasksJson,
      isNegative: isNegative ?? this.isNegative,
      quitTimestamp: quitTimestamp ?? this.quitTimestamp,
      urgesDeflected: urgesDeflected ?? this.urgesDeflected,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (name.present) {
      map['name'] = Variable<String>(name.value);
    }
    if (icon.present) {
      map['icon'] = Variable<String>(icon.value);
    }
    if (colorTag.present) {
      map['color_tag'] = Variable<String>(colorTag.value);
    }
    if (timeOfDay.present) {
      map['time_of_day'] = Variable<String>(timeOfDay.value);
    }
    if (energyLevel.present) {
      map['energy_level'] = Variable<String>(energyLevel.value);
    }
    if (repeatDaysJson.present) {
      map['repeat_days_json'] = Variable<String>(repeatDaysJson.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<int>(createdAt.value);
    }
    if (archived.present) {
      map['archived'] = Variable<bool>(archived.value);
    }
    if (reminderTimeMinutes.present) {
      map['reminder_time_minutes'] = Variable<int>(reminderTimeMinutes.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<int>(updatedAt.value);
    }
    if (stackedAfterHabitId.present) {
      map['stacked_after_habit_id'] =
          Variable<String>(stackedAfterHabitId.value);
    }
    if (stackedCueText.present) {
      map['stacked_cue_text'] = Variable<String>(stackedCueText.value);
    }
    if (isWintering.present) {
      map['is_wintering'] = Variable<bool>(isWintering.value);
    }
    if (startDate.present) {
      map['start_date'] = Variable<String>(startDate.value);
    }
    if (endDate.present) {
      map['end_date'] = Variable<String>(endDate.value);
    }
    if (isIndefinite.present) {
      map['is_indefinite'] = Variable<bool>(isIndefinite.value);
    }
    if (subtasksJson.present) {
      map['subtasks_json'] = Variable<String>(subtasksJson.value);
    }
    if (isNegative.present) {
      map['is_negative'] = Variable<bool>(isNegative.value);
    }
    if (quitTimestamp.present) {
      map['quit_timestamp'] = Variable<int>(quitTimestamp.value);
    }
    if (urgesDeflected.present) {
      map['urges_deflected'] = Variable<int>(urgesDeflected.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('HabitsTableCompanion(')
          ..write('id: $id, ')
          ..write('name: $name, ')
          ..write('icon: $icon, ')
          ..write('colorTag: $colorTag, ')
          ..write('timeOfDay: $timeOfDay, ')
          ..write('energyLevel: $energyLevel, ')
          ..write('repeatDaysJson: $repeatDaysJson, ')
          ..write('createdAt: $createdAt, ')
          ..write('archived: $archived, ')
          ..write('reminderTimeMinutes: $reminderTimeMinutes, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('stackedAfterHabitId: $stackedAfterHabitId, ')
          ..write('stackedCueText: $stackedCueText, ')
          ..write('isWintering: $isWintering, ')
          ..write('startDate: $startDate, ')
          ..write('endDate: $endDate, ')
          ..write('isIndefinite: $isIndefinite, ')
          ..write('subtasksJson: $subtasksJson, ')
          ..write('isNegative: $isNegative, ')
          ..write('quitTimestamp: $quitTimestamp, ')
          ..write('urgesDeflected: $urgesDeflected, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $TimelineItemsTableTable extends TimelineItemsTable
    with TableInfo<$TimelineItemsTableTable, TimelineItemRow> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $TimelineItemsTableTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
      'id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _titleMeta = const VerificationMeta('title');
  @override
  late final GeneratedColumn<String> title = GeneratedColumn<String>(
      'title', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _dateMeta = const VerificationMeta('date');
  @override
  late final GeneratedColumn<String> date = GeneratedColumn<String>(
      'date', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _startTimeMeta =
      const VerificationMeta('startTime');
  @override
  late final GeneratedColumn<String> startTime = GeneratedColumn<String>(
      'start_time', aliasedName, true,
      type: DriftSqlType.string, requiredDuringInsert: false);
  static const VerificationMeta _endTimeMeta =
      const VerificationMeta('endTime');
  @override
  late final GeneratedColumn<String> endTime = GeneratedColumn<String>(
      'end_time', aliasedName, true,
      type: DriftSqlType.string, requiredDuringInsert: false);
  static const VerificationMeta _iconMeta = const VerificationMeta('icon');
  @override
  late final GeneratedColumn<String> icon = GeneratedColumn<String>(
      'icon', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant('pin'));
  static const VerificationMeta _colorTagMeta =
      const VerificationMeta('colorTag');
  @override
  late final GeneratedColumn<String> colorTag = GeneratedColumn<String>(
      'color_tag', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant('#2E6325'));
  static const VerificationMeta _notesMeta = const VerificationMeta('notes');
  @override
  late final GeneratedColumn<String> notes = GeneratedColumn<String>(
      'notes', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant(''));
  static const VerificationMeta _subtasksJsonMeta =
      const VerificationMeta('subtasksJson');
  @override
  late final GeneratedColumn<String> subtasksJson = GeneratedColumn<String>(
      'subtasks_json', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant('[]'));
  static const VerificationMeta _isRecurringMeta =
      const VerificationMeta('isRecurring');
  @override
  late final GeneratedColumn<bool> isRecurring = GeneratedColumn<bool>(
      'is_recurring', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints: GeneratedColumn.constraintIsAlways(
          'CHECK ("is_recurring" IN (0, 1))'),
      defaultValue: const Constant(false));
  static const VerificationMeta _repeatDaysJsonMeta =
      const VerificationMeta('repeatDaysJson');
  @override
  late final GeneratedColumn<String> repeatDaysJson = GeneratedColumn<String>(
      'repeat_days_json', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant('[1,2,3,4,5,6,7]'));
  static const VerificationMeta _reminderMinutesBeforeMeta =
      const VerificationMeta('reminderMinutesBefore');
  @override
  late final GeneratedColumn<int> reminderMinutesBefore = GeneratedColumn<int>(
      'reminder_minutes_before', aliasedName, true,
      type: DriftSqlType.int, requiredDuringInsert: false);
  static const VerificationMeta _completedMeta =
      const VerificationMeta('completed');
  @override
  late final GeneratedColumn<bool> completed = GeneratedColumn<bool>(
      'completed', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints:
          GeneratedColumn.constraintIsAlways('CHECK ("completed" IN (0, 1))'),
      defaultValue: const Constant(false));
  static const VerificationMeta _updatedAtMeta =
      const VerificationMeta('updatedAt');
  @override
  late final GeneratedColumn<int> updatedAt = GeneratedColumn<int>(
      'updated_at', aliasedName, false,
      type: DriftSqlType.int, requiredDuringInsert: true);
  @override
  List<GeneratedColumn> get $columns => [
        id,
        title,
        date,
        startTime,
        endTime,
        icon,
        colorTag,
        notes,
        subtasksJson,
        isRecurring,
        repeatDaysJson,
        reminderMinutesBefore,
        completed,
        updatedAt
      ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'timeline_items_table';
  @override
  VerificationContext validateIntegrity(Insertable<TimelineItemRow> instance,
      {bool isInserting = false}) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('title')) {
      context.handle(
          _titleMeta, title.isAcceptableOrUnknown(data['title']!, _titleMeta));
    } else if (isInserting) {
      context.missing(_titleMeta);
    }
    if (data.containsKey('date')) {
      context.handle(
          _dateMeta, date.isAcceptableOrUnknown(data['date']!, _dateMeta));
    } else if (isInserting) {
      context.missing(_dateMeta);
    }
    if (data.containsKey('start_time')) {
      context.handle(_startTimeMeta,
          startTime.isAcceptableOrUnknown(data['start_time']!, _startTimeMeta));
    }
    if (data.containsKey('end_time')) {
      context.handle(_endTimeMeta,
          endTime.isAcceptableOrUnknown(data['end_time']!, _endTimeMeta));
    }
    if (data.containsKey('icon')) {
      context.handle(
          _iconMeta, icon.isAcceptableOrUnknown(data['icon']!, _iconMeta));
    }
    if (data.containsKey('color_tag')) {
      context.handle(_colorTagMeta,
          colorTag.isAcceptableOrUnknown(data['color_tag']!, _colorTagMeta));
    }
    if (data.containsKey('notes')) {
      context.handle(
          _notesMeta, notes.isAcceptableOrUnknown(data['notes']!, _notesMeta));
    }
    if (data.containsKey('subtasks_json')) {
      context.handle(
          _subtasksJsonMeta,
          subtasksJson.isAcceptableOrUnknown(
              data['subtasks_json']!, _subtasksJsonMeta));
    }
    if (data.containsKey('is_recurring')) {
      context.handle(
          _isRecurringMeta,
          isRecurring.isAcceptableOrUnknown(
              data['is_recurring']!, _isRecurringMeta));
    }
    if (data.containsKey('repeat_days_json')) {
      context.handle(
          _repeatDaysJsonMeta,
          repeatDaysJson.isAcceptableOrUnknown(
              data['repeat_days_json']!, _repeatDaysJsonMeta));
    }
    if (data.containsKey('reminder_minutes_before')) {
      context.handle(
          _reminderMinutesBeforeMeta,
          reminderMinutesBefore.isAcceptableOrUnknown(
              data['reminder_minutes_before']!, _reminderMinutesBeforeMeta));
    }
    if (data.containsKey('completed')) {
      context.handle(_completedMeta,
          completed.isAcceptableOrUnknown(data['completed']!, _completedMeta));
    }
    if (data.containsKey('updated_at')) {
      context.handle(_updatedAtMeta,
          updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta));
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  TimelineItemRow map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return TimelineItemRow(
      id: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}id'])!,
      title: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}title'])!,
      date: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}date'])!,
      startTime: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}start_time']),
      endTime: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}end_time']),
      icon: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}icon'])!,
      colorTag: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}color_tag'])!,
      notes: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}notes'])!,
      subtasksJson: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}subtasks_json'])!,
      isRecurring: attachedDatabase.typeMapping
          .read(DriftSqlType.bool, data['${effectivePrefix}is_recurring'])!,
      repeatDaysJson: attachedDatabase.typeMapping.read(
          DriftSqlType.string, data['${effectivePrefix}repeat_days_json'])!,
      reminderMinutesBefore: attachedDatabase.typeMapping.read(
          DriftSqlType.int, data['${effectivePrefix}reminder_minutes_before']),
      completed: attachedDatabase.typeMapping
          .read(DriftSqlType.bool, data['${effectivePrefix}completed'])!,
      updatedAt: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}updated_at'])!,
    );
  }

  @override
  $TimelineItemsTableTable createAlias(String alias) {
    return $TimelineItemsTableTable(attachedDatabase, alias);
  }
}

class TimelineItemRow extends DataClass implements Insertable<TimelineItemRow> {
  final String id;
  final String title;
  final String date;
  final String? startTime;
  final String? endTime;
  final String icon;
  final String colorTag;
  final String notes;
  final String subtasksJson;
  final bool isRecurring;
  final String repeatDaysJson;
  final int? reminderMinutesBefore;
  final bool completed;
  final int updatedAt;
  const TimelineItemRow(
      {required this.id,
      required this.title,
      required this.date,
      this.startTime,
      this.endTime,
      required this.icon,
      required this.colorTag,
      required this.notes,
      required this.subtasksJson,
      required this.isRecurring,
      required this.repeatDaysJson,
      this.reminderMinutesBefore,
      required this.completed,
      required this.updatedAt});
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['title'] = Variable<String>(title);
    map['date'] = Variable<String>(date);
    if (!nullToAbsent || startTime != null) {
      map['start_time'] = Variable<String>(startTime);
    }
    if (!nullToAbsent || endTime != null) {
      map['end_time'] = Variable<String>(endTime);
    }
    map['icon'] = Variable<String>(icon);
    map['color_tag'] = Variable<String>(colorTag);
    map['notes'] = Variable<String>(notes);
    map['subtasks_json'] = Variable<String>(subtasksJson);
    map['is_recurring'] = Variable<bool>(isRecurring);
    map['repeat_days_json'] = Variable<String>(repeatDaysJson);
    if (!nullToAbsent || reminderMinutesBefore != null) {
      map['reminder_minutes_before'] = Variable<int>(reminderMinutesBefore);
    }
    map['completed'] = Variable<bool>(completed);
    map['updated_at'] = Variable<int>(updatedAt);
    return map;
  }

  TimelineItemsTableCompanion toCompanion(bool nullToAbsent) {
    return TimelineItemsTableCompanion(
      id: Value(id),
      title: Value(title),
      date: Value(date),
      startTime: startTime == null && nullToAbsent
          ? const Value.absent()
          : Value(startTime),
      endTime: endTime == null && nullToAbsent
          ? const Value.absent()
          : Value(endTime),
      icon: Value(icon),
      colorTag: Value(colorTag),
      notes: Value(notes),
      subtasksJson: Value(subtasksJson),
      isRecurring: Value(isRecurring),
      repeatDaysJson: Value(repeatDaysJson),
      reminderMinutesBefore: reminderMinutesBefore == null && nullToAbsent
          ? const Value.absent()
          : Value(reminderMinutesBefore),
      completed: Value(completed),
      updatedAt: Value(updatedAt),
    );
  }

  factory TimelineItemRow.fromJson(Map<String, dynamic> json,
      {ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return TimelineItemRow(
      id: serializer.fromJson<String>(json['id']),
      title: serializer.fromJson<String>(json['title']),
      date: serializer.fromJson<String>(json['date']),
      startTime: serializer.fromJson<String?>(json['startTime']),
      endTime: serializer.fromJson<String?>(json['endTime']),
      icon: serializer.fromJson<String>(json['icon']),
      colorTag: serializer.fromJson<String>(json['colorTag']),
      notes: serializer.fromJson<String>(json['notes']),
      subtasksJson: serializer.fromJson<String>(json['subtasksJson']),
      isRecurring: serializer.fromJson<bool>(json['isRecurring']),
      repeatDaysJson: serializer.fromJson<String>(json['repeatDaysJson']),
      reminderMinutesBefore:
          serializer.fromJson<int?>(json['reminderMinutesBefore']),
      completed: serializer.fromJson<bool>(json['completed']),
      updatedAt: serializer.fromJson<int>(json['updatedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'title': serializer.toJson<String>(title),
      'date': serializer.toJson<String>(date),
      'startTime': serializer.toJson<String?>(startTime),
      'endTime': serializer.toJson<String?>(endTime),
      'icon': serializer.toJson<String>(icon),
      'colorTag': serializer.toJson<String>(colorTag),
      'notes': serializer.toJson<String>(notes),
      'subtasksJson': serializer.toJson<String>(subtasksJson),
      'isRecurring': serializer.toJson<bool>(isRecurring),
      'repeatDaysJson': serializer.toJson<String>(repeatDaysJson),
      'reminderMinutesBefore': serializer.toJson<int?>(reminderMinutesBefore),
      'completed': serializer.toJson<bool>(completed),
      'updatedAt': serializer.toJson<int>(updatedAt),
    };
  }

  TimelineItemRow copyWith(
          {String? id,
          String? title,
          String? date,
          Value<String?> startTime = const Value.absent(),
          Value<String?> endTime = const Value.absent(),
          String? icon,
          String? colorTag,
          String? notes,
          String? subtasksJson,
          bool? isRecurring,
          String? repeatDaysJson,
          Value<int?> reminderMinutesBefore = const Value.absent(),
          bool? completed,
          int? updatedAt}) =>
      TimelineItemRow(
        id: id ?? this.id,
        title: title ?? this.title,
        date: date ?? this.date,
        startTime: startTime.present ? startTime.value : this.startTime,
        endTime: endTime.present ? endTime.value : this.endTime,
        icon: icon ?? this.icon,
        colorTag: colorTag ?? this.colorTag,
        notes: notes ?? this.notes,
        subtasksJson: subtasksJson ?? this.subtasksJson,
        isRecurring: isRecurring ?? this.isRecurring,
        repeatDaysJson: repeatDaysJson ?? this.repeatDaysJson,
        reminderMinutesBefore: reminderMinutesBefore.present
            ? reminderMinutesBefore.value
            : this.reminderMinutesBefore,
        completed: completed ?? this.completed,
        updatedAt: updatedAt ?? this.updatedAt,
      );
  TimelineItemRow copyWithCompanion(TimelineItemsTableCompanion data) {
    return TimelineItemRow(
      id: data.id.present ? data.id.value : this.id,
      title: data.title.present ? data.title.value : this.title,
      date: data.date.present ? data.date.value : this.date,
      startTime: data.startTime.present ? data.startTime.value : this.startTime,
      endTime: data.endTime.present ? data.endTime.value : this.endTime,
      icon: data.icon.present ? data.icon.value : this.icon,
      colorTag: data.colorTag.present ? data.colorTag.value : this.colorTag,
      notes: data.notes.present ? data.notes.value : this.notes,
      subtasksJson: data.subtasksJson.present
          ? data.subtasksJson.value
          : this.subtasksJson,
      isRecurring:
          data.isRecurring.present ? data.isRecurring.value : this.isRecurring,
      repeatDaysJson: data.repeatDaysJson.present
          ? data.repeatDaysJson.value
          : this.repeatDaysJson,
      reminderMinutesBefore: data.reminderMinutesBefore.present
          ? data.reminderMinutesBefore.value
          : this.reminderMinutesBefore,
      completed: data.completed.present ? data.completed.value : this.completed,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('TimelineItemRow(')
          ..write('id: $id, ')
          ..write('title: $title, ')
          ..write('date: $date, ')
          ..write('startTime: $startTime, ')
          ..write('endTime: $endTime, ')
          ..write('icon: $icon, ')
          ..write('colorTag: $colorTag, ')
          ..write('notes: $notes, ')
          ..write('subtasksJson: $subtasksJson, ')
          ..write('isRecurring: $isRecurring, ')
          ..write('repeatDaysJson: $repeatDaysJson, ')
          ..write('reminderMinutesBefore: $reminderMinutesBefore, ')
          ..write('completed: $completed, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
      id,
      title,
      date,
      startTime,
      endTime,
      icon,
      colorTag,
      notes,
      subtasksJson,
      isRecurring,
      repeatDaysJson,
      reminderMinutesBefore,
      completed,
      updatedAt);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is TimelineItemRow &&
          other.id == this.id &&
          other.title == this.title &&
          other.date == this.date &&
          other.startTime == this.startTime &&
          other.endTime == this.endTime &&
          other.icon == this.icon &&
          other.colorTag == this.colorTag &&
          other.notes == this.notes &&
          other.subtasksJson == this.subtasksJson &&
          other.isRecurring == this.isRecurring &&
          other.repeatDaysJson == this.repeatDaysJson &&
          other.reminderMinutesBefore == this.reminderMinutesBefore &&
          other.completed == this.completed &&
          other.updatedAt == this.updatedAt);
}

class TimelineItemsTableCompanion extends UpdateCompanion<TimelineItemRow> {
  final Value<String> id;
  final Value<String> title;
  final Value<String> date;
  final Value<String?> startTime;
  final Value<String?> endTime;
  final Value<String> icon;
  final Value<String> colorTag;
  final Value<String> notes;
  final Value<String> subtasksJson;
  final Value<bool> isRecurring;
  final Value<String> repeatDaysJson;
  final Value<int?> reminderMinutesBefore;
  final Value<bool> completed;
  final Value<int> updatedAt;
  final Value<int> rowid;
  const TimelineItemsTableCompanion({
    this.id = const Value.absent(),
    this.title = const Value.absent(),
    this.date = const Value.absent(),
    this.startTime = const Value.absent(),
    this.endTime = const Value.absent(),
    this.icon = const Value.absent(),
    this.colorTag = const Value.absent(),
    this.notes = const Value.absent(),
    this.subtasksJson = const Value.absent(),
    this.isRecurring = const Value.absent(),
    this.repeatDaysJson = const Value.absent(),
    this.reminderMinutesBefore = const Value.absent(),
    this.completed = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  TimelineItemsTableCompanion.insert({
    required String id,
    required String title,
    required String date,
    this.startTime = const Value.absent(),
    this.endTime = const Value.absent(),
    this.icon = const Value.absent(),
    this.colorTag = const Value.absent(),
    this.notes = const Value.absent(),
    this.subtasksJson = const Value.absent(),
    this.isRecurring = const Value.absent(),
    this.repeatDaysJson = const Value.absent(),
    this.reminderMinutesBefore = const Value.absent(),
    this.completed = const Value.absent(),
    required int updatedAt,
    this.rowid = const Value.absent(),
  })  : id = Value(id),
        title = Value(title),
        date = Value(date),
        updatedAt = Value(updatedAt);
  static Insertable<TimelineItemRow> custom({
    Expression<String>? id,
    Expression<String>? title,
    Expression<String>? date,
    Expression<String>? startTime,
    Expression<String>? endTime,
    Expression<String>? icon,
    Expression<String>? colorTag,
    Expression<String>? notes,
    Expression<String>? subtasksJson,
    Expression<bool>? isRecurring,
    Expression<String>? repeatDaysJson,
    Expression<int>? reminderMinutesBefore,
    Expression<bool>? completed,
    Expression<int>? updatedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (title != null) 'title': title,
      if (date != null) 'date': date,
      if (startTime != null) 'start_time': startTime,
      if (endTime != null) 'end_time': endTime,
      if (icon != null) 'icon': icon,
      if (colorTag != null) 'color_tag': colorTag,
      if (notes != null) 'notes': notes,
      if (subtasksJson != null) 'subtasks_json': subtasksJson,
      if (isRecurring != null) 'is_recurring': isRecurring,
      if (repeatDaysJson != null) 'repeat_days_json': repeatDaysJson,
      if (reminderMinutesBefore != null)
        'reminder_minutes_before': reminderMinutesBefore,
      if (completed != null) 'completed': completed,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  TimelineItemsTableCompanion copyWith(
      {Value<String>? id,
      Value<String>? title,
      Value<String>? date,
      Value<String?>? startTime,
      Value<String?>? endTime,
      Value<String>? icon,
      Value<String>? colorTag,
      Value<String>? notes,
      Value<String>? subtasksJson,
      Value<bool>? isRecurring,
      Value<String>? repeatDaysJson,
      Value<int?>? reminderMinutesBefore,
      Value<bool>? completed,
      Value<int>? updatedAt,
      Value<int>? rowid}) {
    return TimelineItemsTableCompanion(
      id: id ?? this.id,
      title: title ?? this.title,
      date: date ?? this.date,
      startTime: startTime ?? this.startTime,
      endTime: endTime ?? this.endTime,
      icon: icon ?? this.icon,
      colorTag: colorTag ?? this.colorTag,
      notes: notes ?? this.notes,
      subtasksJson: subtasksJson ?? this.subtasksJson,
      isRecurring: isRecurring ?? this.isRecurring,
      repeatDaysJson: repeatDaysJson ?? this.repeatDaysJson,
      reminderMinutesBefore:
          reminderMinutesBefore ?? this.reminderMinutesBefore,
      completed: completed ?? this.completed,
      updatedAt: updatedAt ?? this.updatedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (title.present) {
      map['title'] = Variable<String>(title.value);
    }
    if (date.present) {
      map['date'] = Variable<String>(date.value);
    }
    if (startTime.present) {
      map['start_time'] = Variable<String>(startTime.value);
    }
    if (endTime.present) {
      map['end_time'] = Variable<String>(endTime.value);
    }
    if (icon.present) {
      map['icon'] = Variable<String>(icon.value);
    }
    if (colorTag.present) {
      map['color_tag'] = Variable<String>(colorTag.value);
    }
    if (notes.present) {
      map['notes'] = Variable<String>(notes.value);
    }
    if (subtasksJson.present) {
      map['subtasks_json'] = Variable<String>(subtasksJson.value);
    }
    if (isRecurring.present) {
      map['is_recurring'] = Variable<bool>(isRecurring.value);
    }
    if (repeatDaysJson.present) {
      map['repeat_days_json'] = Variable<String>(repeatDaysJson.value);
    }
    if (reminderMinutesBefore.present) {
      map['reminder_minutes_before'] =
          Variable<int>(reminderMinutesBefore.value);
    }
    if (completed.present) {
      map['completed'] = Variable<bool>(completed.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<int>(updatedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('TimelineItemsTableCompanion(')
          ..write('id: $id, ')
          ..write('title: $title, ')
          ..write('date: $date, ')
          ..write('startTime: $startTime, ')
          ..write('endTime: $endTime, ')
          ..write('icon: $icon, ')
          ..write('colorTag: $colorTag, ')
          ..write('notes: $notes, ')
          ..write('subtasksJson: $subtasksJson, ')
          ..write('isRecurring: $isRecurring, ')
          ..write('repeatDaysJson: $repeatDaysJson, ')
          ..write('reminderMinutesBefore: $reminderMinutesBefore, ')
          ..write('completed: $completed, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $HabitCompletionsTableTable extends HabitCompletionsTable
    with TableInfo<$HabitCompletionsTableTable, HabitCompletionRow> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $HabitCompletionsTableTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
      'id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _habitIdMeta =
      const VerificationMeta('habitId');
  @override
  late final GeneratedColumn<String> habitId = GeneratedColumn<String>(
      'habit_id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _dateMeta = const VerificationMeta('date');
  @override
  late final GeneratedColumn<String> date = GeneratedColumn<String>(
      'date', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _completedAtMeta =
      const VerificationMeta('completedAt');
  @override
  late final GeneratedColumn<int> completedAt = GeneratedColumn<int>(
      'completed_at', aliasedName, false,
      type: DriftSqlType.int, requiredDuringInsert: true);
  static const VerificationMeta _updatedAtMeta =
      const VerificationMeta('updatedAt');
  @override
  late final GeneratedColumn<int> updatedAt = GeneratedColumn<int>(
      'updated_at', aliasedName, false,
      type: DriftSqlType.int, requiredDuringInsert: true);
  @override
  List<GeneratedColumn> get $columns =>
      [id, habitId, date, completedAt, updatedAt];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'habit_completions_table';
  @override
  VerificationContext validateIntegrity(Insertable<HabitCompletionRow> instance,
      {bool isInserting = false}) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('habit_id')) {
      context.handle(_habitIdMeta,
          habitId.isAcceptableOrUnknown(data['habit_id']!, _habitIdMeta));
    } else if (isInserting) {
      context.missing(_habitIdMeta);
    }
    if (data.containsKey('date')) {
      context.handle(
          _dateMeta, date.isAcceptableOrUnknown(data['date']!, _dateMeta));
    } else if (isInserting) {
      context.missing(_dateMeta);
    }
    if (data.containsKey('completed_at')) {
      context.handle(
          _completedAtMeta,
          completedAt.isAcceptableOrUnknown(
              data['completed_at']!, _completedAtMeta));
    } else if (isInserting) {
      context.missing(_completedAtMeta);
    }
    if (data.containsKey('updated_at')) {
      context.handle(_updatedAtMeta,
          updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta));
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  HabitCompletionRow map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return HabitCompletionRow(
      id: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}id'])!,
      habitId: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}habit_id'])!,
      date: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}date'])!,
      completedAt: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}completed_at'])!,
      updatedAt: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}updated_at'])!,
    );
  }

  @override
  $HabitCompletionsTableTable createAlias(String alias) {
    return $HabitCompletionsTableTable(attachedDatabase, alias);
  }
}

class HabitCompletionRow extends DataClass
    implements Insertable<HabitCompletionRow> {
  final String id;
  final String habitId;
  final String date;
  final int completedAt;
  final int updatedAt;
  const HabitCompletionRow(
      {required this.id,
      required this.habitId,
      required this.date,
      required this.completedAt,
      required this.updatedAt});
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['habit_id'] = Variable<String>(habitId);
    map['date'] = Variable<String>(date);
    map['completed_at'] = Variable<int>(completedAt);
    map['updated_at'] = Variable<int>(updatedAt);
    return map;
  }

  HabitCompletionsTableCompanion toCompanion(bool nullToAbsent) {
    return HabitCompletionsTableCompanion(
      id: Value(id),
      habitId: Value(habitId),
      date: Value(date),
      completedAt: Value(completedAt),
      updatedAt: Value(updatedAt),
    );
  }

  factory HabitCompletionRow.fromJson(Map<String, dynamic> json,
      {ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return HabitCompletionRow(
      id: serializer.fromJson<String>(json['id']),
      habitId: serializer.fromJson<String>(json['habitId']),
      date: serializer.fromJson<String>(json['date']),
      completedAt: serializer.fromJson<int>(json['completedAt']),
      updatedAt: serializer.fromJson<int>(json['updatedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'habitId': serializer.toJson<String>(habitId),
      'date': serializer.toJson<String>(date),
      'completedAt': serializer.toJson<int>(completedAt),
      'updatedAt': serializer.toJson<int>(updatedAt),
    };
  }

  HabitCompletionRow copyWith(
          {String? id,
          String? habitId,
          String? date,
          int? completedAt,
          int? updatedAt}) =>
      HabitCompletionRow(
        id: id ?? this.id,
        habitId: habitId ?? this.habitId,
        date: date ?? this.date,
        completedAt: completedAt ?? this.completedAt,
        updatedAt: updatedAt ?? this.updatedAt,
      );
  HabitCompletionRow copyWithCompanion(HabitCompletionsTableCompanion data) {
    return HabitCompletionRow(
      id: data.id.present ? data.id.value : this.id,
      habitId: data.habitId.present ? data.habitId.value : this.habitId,
      date: data.date.present ? data.date.value : this.date,
      completedAt:
          data.completedAt.present ? data.completedAt.value : this.completedAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('HabitCompletionRow(')
          ..write('id: $id, ')
          ..write('habitId: $habitId, ')
          ..write('date: $date, ')
          ..write('completedAt: $completedAt, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(id, habitId, date, completedAt, updatedAt);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is HabitCompletionRow &&
          other.id == this.id &&
          other.habitId == this.habitId &&
          other.date == this.date &&
          other.completedAt == this.completedAt &&
          other.updatedAt == this.updatedAt);
}

class HabitCompletionsTableCompanion
    extends UpdateCompanion<HabitCompletionRow> {
  final Value<String> id;
  final Value<String> habitId;
  final Value<String> date;
  final Value<int> completedAt;
  final Value<int> updatedAt;
  final Value<int> rowid;
  const HabitCompletionsTableCompanion({
    this.id = const Value.absent(),
    this.habitId = const Value.absent(),
    this.date = const Value.absent(),
    this.completedAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  HabitCompletionsTableCompanion.insert({
    required String id,
    required String habitId,
    required String date,
    required int completedAt,
    required int updatedAt,
    this.rowid = const Value.absent(),
  })  : id = Value(id),
        habitId = Value(habitId),
        date = Value(date),
        completedAt = Value(completedAt),
        updatedAt = Value(updatedAt);
  static Insertable<HabitCompletionRow> custom({
    Expression<String>? id,
    Expression<String>? habitId,
    Expression<String>? date,
    Expression<int>? completedAt,
    Expression<int>? updatedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (habitId != null) 'habit_id': habitId,
      if (date != null) 'date': date,
      if (completedAt != null) 'completed_at': completedAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  HabitCompletionsTableCompanion copyWith(
      {Value<String>? id,
      Value<String>? habitId,
      Value<String>? date,
      Value<int>? completedAt,
      Value<int>? updatedAt,
      Value<int>? rowid}) {
    return HabitCompletionsTableCompanion(
      id: id ?? this.id,
      habitId: habitId ?? this.habitId,
      date: date ?? this.date,
      completedAt: completedAt ?? this.completedAt,
      updatedAt: updatedAt ?? this.updatedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (habitId.present) {
      map['habit_id'] = Variable<String>(habitId.value);
    }
    if (date.present) {
      map['date'] = Variable<String>(date.value);
    }
    if (completedAt.present) {
      map['completed_at'] = Variable<int>(completedAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<int>(updatedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('HabitCompletionsTableCompanion(')
          ..write('id: $id, ')
          ..write('habitId: $habitId, ')
          ..write('date: $date, ')
          ..write('completedAt: $completedAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $DailyReflectionsTableTable extends DailyReflectionsTable
    with TableInfo<$DailyReflectionsTableTable, DailyReflectionRow> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $DailyReflectionsTableTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _dateMeta = const VerificationMeta('date');
  @override
  late final GeneratedColumn<String> date = GeneratedColumn<String>(
      'date', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _keystoneIntentionsJsonMeta =
      const VerificationMeta('keystoneIntentionsJson');
  @override
  late final GeneratedColumn<String> keystoneIntentionsJson =
      GeneratedColumn<String>('keystone_intentions_json', aliasedName, false,
          type: DriftSqlType.string,
          requiredDuringInsert: false,
          defaultValue: const Constant('[]'));
  static const VerificationMeta _gratitudeNoteMeta =
      const VerificationMeta('gratitudeNote');
  @override
  late final GeneratedColumn<String> gratitudeNote = GeneratedColumn<String>(
      'gratitude_note', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant(''));
  static const VerificationMeta _mindfulnessScoreMeta =
      const VerificationMeta('mindfulnessScore');
  @override
  late final GeneratedColumn<int> mindfulnessScore = GeneratedColumn<int>(
      'mindfulness_score', aliasedName, false,
      type: DriftSqlType.int,
      requiredDuringInsert: false,
      defaultValue: const Constant(5));
  static const VerificationMeta _energyLevelMeta =
      const VerificationMeta('energyLevel');
  @override
  late final GeneratedColumn<String> energyLevel = GeneratedColumn<String>(
      'energy_level', aliasedName, false,
      type: DriftSqlType.string,
      requiredDuringInsert: false,
      defaultValue: const Constant('medium'));
  static const VerificationMeta _isMorningCompletedMeta =
      const VerificationMeta('isMorningCompleted');
  @override
  late final GeneratedColumn<bool> isMorningCompleted = GeneratedColumn<bool>(
      'is_morning_completed', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints: GeneratedColumn.constraintIsAlways(
          'CHECK ("is_morning_completed" IN (0, 1))'),
      defaultValue: const Constant(false));
  static const VerificationMeta _isEveningCompletedMeta =
      const VerificationMeta('isEveningCompleted');
  @override
  late final GeneratedColumn<bool> isEveningCompleted = GeneratedColumn<bool>(
      'is_evening_completed', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints: GeneratedColumn.constraintIsAlways(
          'CHECK ("is_evening_completed" IN (0, 1))'),
      defaultValue: const Constant(false));
  static const VerificationMeta _updatedAtMeta =
      const VerificationMeta('updatedAt');
  @override
  late final GeneratedColumn<int> updatedAt = GeneratedColumn<int>(
      'updated_at', aliasedName, false,
      type: DriftSqlType.int, requiredDuringInsert: true);
  @override
  List<GeneratedColumn> get $columns => [
        date,
        keystoneIntentionsJson,
        gratitudeNote,
        mindfulnessScore,
        energyLevel,
        isMorningCompleted,
        isEveningCompleted,
        updatedAt
      ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'daily_reflections_table';
  @override
  VerificationContext validateIntegrity(Insertable<DailyReflectionRow> instance,
      {bool isInserting = false}) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('date')) {
      context.handle(
          _dateMeta, date.isAcceptableOrUnknown(data['date']!, _dateMeta));
    } else if (isInserting) {
      context.missing(_dateMeta);
    }
    if (data.containsKey('keystone_intentions_json')) {
      context.handle(
          _keystoneIntentionsJsonMeta,
          keystoneIntentionsJson.isAcceptableOrUnknown(
              data['keystone_intentions_json']!, _keystoneIntentionsJsonMeta));
    }
    if (data.containsKey('gratitude_note')) {
      context.handle(
          _gratitudeNoteMeta,
          gratitudeNote.isAcceptableOrUnknown(
              data['gratitude_note']!, _gratitudeNoteMeta));
    }
    if (data.containsKey('mindfulness_score')) {
      context.handle(
          _mindfulnessScoreMeta,
          mindfulnessScore.isAcceptableOrUnknown(
              data['mindfulness_score']!, _mindfulnessScoreMeta));
    }
    if (data.containsKey('energy_level')) {
      context.handle(
          _energyLevelMeta,
          energyLevel.isAcceptableOrUnknown(
              data['energy_level']!, _energyLevelMeta));
    }
    if (data.containsKey('is_morning_completed')) {
      context.handle(
          _isMorningCompletedMeta,
          isMorningCompleted.isAcceptableOrUnknown(
              data['is_morning_completed']!, _isMorningCompletedMeta));
    }
    if (data.containsKey('is_evening_completed')) {
      context.handle(
          _isEveningCompletedMeta,
          isEveningCompleted.isAcceptableOrUnknown(
              data['is_evening_completed']!, _isEveningCompletedMeta));
    }
    if (data.containsKey('updated_at')) {
      context.handle(_updatedAtMeta,
          updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta));
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {date};
  @override
  DailyReflectionRow map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return DailyReflectionRow(
      date: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}date'])!,
      keystoneIntentionsJson: attachedDatabase.typeMapping.read(
          DriftSqlType.string,
          data['${effectivePrefix}keystone_intentions_json'])!,
      gratitudeNote: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}gratitude_note'])!,
      mindfulnessScore: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}mindfulness_score'])!,
      energyLevel: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}energy_level'])!,
      isMorningCompleted: attachedDatabase.typeMapping.read(
          DriftSqlType.bool, data['${effectivePrefix}is_morning_completed'])!,
      isEveningCompleted: attachedDatabase.typeMapping.read(
          DriftSqlType.bool, data['${effectivePrefix}is_evening_completed'])!,
      updatedAt: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}updated_at'])!,
    );
  }

  @override
  $DailyReflectionsTableTable createAlias(String alias) {
    return $DailyReflectionsTableTable(attachedDatabase, alias);
  }
}

class DailyReflectionRow extends DataClass
    implements Insertable<DailyReflectionRow> {
  final String date;
  final String keystoneIntentionsJson;
  final String gratitudeNote;
  final int mindfulnessScore;
  final String energyLevel;
  final bool isMorningCompleted;
  final bool isEveningCompleted;
  final int updatedAt;
  const DailyReflectionRow(
      {required this.date,
      required this.keystoneIntentionsJson,
      required this.gratitudeNote,
      required this.mindfulnessScore,
      required this.energyLevel,
      required this.isMorningCompleted,
      required this.isEveningCompleted,
      required this.updatedAt});
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['date'] = Variable<String>(date);
    map['keystone_intentions_json'] = Variable<String>(keystoneIntentionsJson);
    map['gratitude_note'] = Variable<String>(gratitudeNote);
    map['mindfulness_score'] = Variable<int>(mindfulnessScore);
    map['energy_level'] = Variable<String>(energyLevel);
    map['is_morning_completed'] = Variable<bool>(isMorningCompleted);
    map['is_evening_completed'] = Variable<bool>(isEveningCompleted);
    map['updated_at'] = Variable<int>(updatedAt);
    return map;
  }

  DailyReflectionsTableCompanion toCompanion(bool nullToAbsent) {
    return DailyReflectionsTableCompanion(
      date: Value(date),
      keystoneIntentionsJson: Value(keystoneIntentionsJson),
      gratitudeNote: Value(gratitudeNote),
      mindfulnessScore: Value(mindfulnessScore),
      energyLevel: Value(energyLevel),
      isMorningCompleted: Value(isMorningCompleted),
      isEveningCompleted: Value(isEveningCompleted),
      updatedAt: Value(updatedAt),
    );
  }

  factory DailyReflectionRow.fromJson(Map<String, dynamic> json,
      {ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return DailyReflectionRow(
      date: serializer.fromJson<String>(json['date']),
      keystoneIntentionsJson:
          serializer.fromJson<String>(json['keystoneIntentionsJson']),
      gratitudeNote: serializer.fromJson<String>(json['gratitudeNote']),
      mindfulnessScore: serializer.fromJson<int>(json['mindfulnessScore']),
      energyLevel: serializer.fromJson<String>(json['energyLevel']),
      isMorningCompleted: serializer.fromJson<bool>(json['isMorningCompleted']),
      isEveningCompleted: serializer.fromJson<bool>(json['isEveningCompleted']),
      updatedAt: serializer.fromJson<int>(json['updatedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'date': serializer.toJson<String>(date),
      'keystoneIntentionsJson':
          serializer.toJson<String>(keystoneIntentionsJson),
      'gratitudeNote': serializer.toJson<String>(gratitudeNote),
      'mindfulnessScore': serializer.toJson<int>(mindfulnessScore),
      'energyLevel': serializer.toJson<String>(energyLevel),
      'isMorningCompleted': serializer.toJson<bool>(isMorningCompleted),
      'isEveningCompleted': serializer.toJson<bool>(isEveningCompleted),
      'updatedAt': serializer.toJson<int>(updatedAt),
    };
  }

  DailyReflectionRow copyWith(
          {String? date,
          String? keystoneIntentionsJson,
          String? gratitudeNote,
          int? mindfulnessScore,
          String? energyLevel,
          bool? isMorningCompleted,
          bool? isEveningCompleted,
          int? updatedAt}) =>
      DailyReflectionRow(
        date: date ?? this.date,
        keystoneIntentionsJson:
            keystoneIntentionsJson ?? this.keystoneIntentionsJson,
        gratitudeNote: gratitudeNote ?? this.gratitudeNote,
        mindfulnessScore: mindfulnessScore ?? this.mindfulnessScore,
        energyLevel: energyLevel ?? this.energyLevel,
        isMorningCompleted: isMorningCompleted ?? this.isMorningCompleted,
        isEveningCompleted: isEveningCompleted ?? this.isEveningCompleted,
        updatedAt: updatedAt ?? this.updatedAt,
      );
  DailyReflectionRow copyWithCompanion(DailyReflectionsTableCompanion data) {
    return DailyReflectionRow(
      date: data.date.present ? data.date.value : this.date,
      keystoneIntentionsJson: data.keystoneIntentionsJson.present
          ? data.keystoneIntentionsJson.value
          : this.keystoneIntentionsJson,
      gratitudeNote: data.gratitudeNote.present
          ? data.gratitudeNote.value
          : this.gratitudeNote,
      mindfulnessScore: data.mindfulnessScore.present
          ? data.mindfulnessScore.value
          : this.mindfulnessScore,
      energyLevel:
          data.energyLevel.present ? data.energyLevel.value : this.energyLevel,
      isMorningCompleted: data.isMorningCompleted.present
          ? data.isMorningCompleted.value
          : this.isMorningCompleted,
      isEveningCompleted: data.isEveningCompleted.present
          ? data.isEveningCompleted.value
          : this.isEveningCompleted,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('DailyReflectionRow(')
          ..write('date: $date, ')
          ..write('keystoneIntentionsJson: $keystoneIntentionsJson, ')
          ..write('gratitudeNote: $gratitudeNote, ')
          ..write('mindfulnessScore: $mindfulnessScore, ')
          ..write('energyLevel: $energyLevel, ')
          ..write('isMorningCompleted: $isMorningCompleted, ')
          ..write('isEveningCompleted: $isEveningCompleted, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
      date,
      keystoneIntentionsJson,
      gratitudeNote,
      mindfulnessScore,
      energyLevel,
      isMorningCompleted,
      isEveningCompleted,
      updatedAt);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is DailyReflectionRow &&
          other.date == this.date &&
          other.keystoneIntentionsJson == this.keystoneIntentionsJson &&
          other.gratitudeNote == this.gratitudeNote &&
          other.mindfulnessScore == this.mindfulnessScore &&
          other.energyLevel == this.energyLevel &&
          other.isMorningCompleted == this.isMorningCompleted &&
          other.isEveningCompleted == this.isEveningCompleted &&
          other.updatedAt == this.updatedAt);
}

class DailyReflectionsTableCompanion
    extends UpdateCompanion<DailyReflectionRow> {
  final Value<String> date;
  final Value<String> keystoneIntentionsJson;
  final Value<String> gratitudeNote;
  final Value<int> mindfulnessScore;
  final Value<String> energyLevel;
  final Value<bool> isMorningCompleted;
  final Value<bool> isEveningCompleted;
  final Value<int> updatedAt;
  final Value<int> rowid;
  const DailyReflectionsTableCompanion({
    this.date = const Value.absent(),
    this.keystoneIntentionsJson = const Value.absent(),
    this.gratitudeNote = const Value.absent(),
    this.mindfulnessScore = const Value.absent(),
    this.energyLevel = const Value.absent(),
    this.isMorningCompleted = const Value.absent(),
    this.isEveningCompleted = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  DailyReflectionsTableCompanion.insert({
    required String date,
    this.keystoneIntentionsJson = const Value.absent(),
    this.gratitudeNote = const Value.absent(),
    this.mindfulnessScore = const Value.absent(),
    this.energyLevel = const Value.absent(),
    this.isMorningCompleted = const Value.absent(),
    this.isEveningCompleted = const Value.absent(),
    required int updatedAt,
    this.rowid = const Value.absent(),
  })  : date = Value(date),
        updatedAt = Value(updatedAt);
  static Insertable<DailyReflectionRow> custom({
    Expression<String>? date,
    Expression<String>? keystoneIntentionsJson,
    Expression<String>? gratitudeNote,
    Expression<int>? mindfulnessScore,
    Expression<String>? energyLevel,
    Expression<bool>? isMorningCompleted,
    Expression<bool>? isEveningCompleted,
    Expression<int>? updatedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (date != null) 'date': date,
      if (keystoneIntentionsJson != null)
        'keystone_intentions_json': keystoneIntentionsJson,
      if (gratitudeNote != null) 'gratitude_note': gratitudeNote,
      if (mindfulnessScore != null) 'mindfulness_score': mindfulnessScore,
      if (energyLevel != null) 'energy_level': energyLevel,
      if (isMorningCompleted != null)
        'is_morning_completed': isMorningCompleted,
      if (isEveningCompleted != null)
        'is_evening_completed': isEveningCompleted,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  DailyReflectionsTableCompanion copyWith(
      {Value<String>? date,
      Value<String>? keystoneIntentionsJson,
      Value<String>? gratitudeNote,
      Value<int>? mindfulnessScore,
      Value<String>? energyLevel,
      Value<bool>? isMorningCompleted,
      Value<bool>? isEveningCompleted,
      Value<int>? updatedAt,
      Value<int>? rowid}) {
    return DailyReflectionsTableCompanion(
      date: date ?? this.date,
      keystoneIntentionsJson:
          keystoneIntentionsJson ?? this.keystoneIntentionsJson,
      gratitudeNote: gratitudeNote ?? this.gratitudeNote,
      mindfulnessScore: mindfulnessScore ?? this.mindfulnessScore,
      energyLevel: energyLevel ?? this.energyLevel,
      isMorningCompleted: isMorningCompleted ?? this.isMorningCompleted,
      isEveningCompleted: isEveningCompleted ?? this.isEveningCompleted,
      updatedAt: updatedAt ?? this.updatedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (date.present) {
      map['date'] = Variable<String>(date.value);
    }
    if (keystoneIntentionsJson.present) {
      map['keystone_intentions_json'] =
          Variable<String>(keystoneIntentionsJson.value);
    }
    if (gratitudeNote.present) {
      map['gratitude_note'] = Variable<String>(gratitudeNote.value);
    }
    if (mindfulnessScore.present) {
      map['mindfulness_score'] = Variable<int>(mindfulnessScore.value);
    }
    if (energyLevel.present) {
      map['energy_level'] = Variable<String>(energyLevel.value);
    }
    if (isMorningCompleted.present) {
      map['is_morning_completed'] = Variable<bool>(isMorningCompleted.value);
    }
    if (isEveningCompleted.present) {
      map['is_evening_completed'] = Variable<bool>(isEveningCompleted.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<int>(updatedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('DailyReflectionsTableCompanion(')
          ..write('date: $date, ')
          ..write('keystoneIntentionsJson: $keystoneIntentionsJson, ')
          ..write('gratitudeNote: $gratitudeNote, ')
          ..write('mindfulnessScore: $mindfulnessScore, ')
          ..write('energyLevel: $energyLevel, ')
          ..write('isMorningCompleted: $isMorningCompleted, ')
          ..write('isEveningCompleted: $isEveningCompleted, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $FocusSessionsTableTable extends FocusSessionsTable
    with TableInfo<$FocusSessionsTableTable, FocusSessionRow> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $FocusSessionsTableTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
      'id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _itemIdMeta = const VerificationMeta('itemId');
  @override
  late final GeneratedColumn<String> itemId = GeneratedColumn<String>(
      'item_id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _itemTitleMeta =
      const VerificationMeta('itemTitle');
  @override
  late final GeneratedColumn<String> itemTitle = GeneratedColumn<String>(
      'item_title', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _secondsSpentMeta =
      const VerificationMeta('secondsSpent');
  @override
  late final GeneratedColumn<int> secondsSpent = GeneratedColumn<int>(
      'seconds_spent', aliasedName, false,
      type: DriftSqlType.int, requiredDuringInsert: true);
  static const VerificationMeta _isHabitMeta =
      const VerificationMeta('isHabit');
  @override
  late final GeneratedColumn<bool> isHabit = GeneratedColumn<bool>(
      'is_habit', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints:
          GeneratedColumn.constraintIsAlways('CHECK ("is_habit" IN (0, 1))'),
      defaultValue: const Constant(false));
  static const VerificationMeta _dateIsoMeta =
      const VerificationMeta('dateIso');
  @override
  late final GeneratedColumn<String> dateIso = GeneratedColumn<String>(
      'date_iso', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _recordedAtMeta =
      const VerificationMeta('recordedAt');
  @override
  late final GeneratedColumn<int> recordedAt = GeneratedColumn<int>(
      'recorded_at', aliasedName, false,
      type: DriftSqlType.int, requiredDuringInsert: true);
  @override
  List<GeneratedColumn> get $columns =>
      [id, itemId, itemTitle, secondsSpent, isHabit, dateIso, recordedAt];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'focus_sessions_table';
  @override
  VerificationContext validateIntegrity(Insertable<FocusSessionRow> instance,
      {bool isInserting = false}) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('item_id')) {
      context.handle(_itemIdMeta,
          itemId.isAcceptableOrUnknown(data['item_id']!, _itemIdMeta));
    } else if (isInserting) {
      context.missing(_itemIdMeta);
    }
    if (data.containsKey('item_title')) {
      context.handle(_itemTitleMeta,
          itemTitle.isAcceptableOrUnknown(data['item_title']!, _itemTitleMeta));
    } else if (isInserting) {
      context.missing(_itemTitleMeta);
    }
    if (data.containsKey('seconds_spent')) {
      context.handle(
          _secondsSpentMeta,
          secondsSpent.isAcceptableOrUnknown(
              data['seconds_spent']!, _secondsSpentMeta));
    } else if (isInserting) {
      context.missing(_secondsSpentMeta);
    }
    if (data.containsKey('is_habit')) {
      context.handle(_isHabitMeta,
          isHabit.isAcceptableOrUnknown(data['is_habit']!, _isHabitMeta));
    }
    if (data.containsKey('date_iso')) {
      context.handle(_dateIsoMeta,
          dateIso.isAcceptableOrUnknown(data['date_iso']!, _dateIsoMeta));
    } else if (isInserting) {
      context.missing(_dateIsoMeta);
    }
    if (data.containsKey('recorded_at')) {
      context.handle(
          _recordedAtMeta,
          recordedAt.isAcceptableOrUnknown(
              data['recorded_at']!, _recordedAtMeta));
    } else if (isInserting) {
      context.missing(_recordedAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  FocusSessionRow map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return FocusSessionRow(
      id: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}id'])!,
      itemId: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}item_id'])!,
      itemTitle: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}item_title'])!,
      secondsSpent: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}seconds_spent'])!,
      isHabit: attachedDatabase.typeMapping
          .read(DriftSqlType.bool, data['${effectivePrefix}is_habit'])!,
      dateIso: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}date_iso'])!,
      recordedAt: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}recorded_at'])!,
    );
  }

  @override
  $FocusSessionsTableTable createAlias(String alias) {
    return $FocusSessionsTableTable(attachedDatabase, alias);
  }
}

class FocusSessionRow extends DataClass implements Insertable<FocusSessionRow> {
  final String id;
  final String itemId;
  final String itemTitle;
  final int secondsSpent;
  final bool isHabit;
  final String dateIso;
  final int recordedAt;
  const FocusSessionRow(
      {required this.id,
      required this.itemId,
      required this.itemTitle,
      required this.secondsSpent,
      required this.isHabit,
      required this.dateIso,
      required this.recordedAt});
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['item_id'] = Variable<String>(itemId);
    map['item_title'] = Variable<String>(itemTitle);
    map['seconds_spent'] = Variable<int>(secondsSpent);
    map['is_habit'] = Variable<bool>(isHabit);
    map['date_iso'] = Variable<String>(dateIso);
    map['recorded_at'] = Variable<int>(recordedAt);
    return map;
  }

  FocusSessionsTableCompanion toCompanion(bool nullToAbsent) {
    return FocusSessionsTableCompanion(
      id: Value(id),
      itemId: Value(itemId),
      itemTitle: Value(itemTitle),
      secondsSpent: Value(secondsSpent),
      isHabit: Value(isHabit),
      dateIso: Value(dateIso),
      recordedAt: Value(recordedAt),
    );
  }

  factory FocusSessionRow.fromJson(Map<String, dynamic> json,
      {ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return FocusSessionRow(
      id: serializer.fromJson<String>(json['id']),
      itemId: serializer.fromJson<String>(json['itemId']),
      itemTitle: serializer.fromJson<String>(json['itemTitle']),
      secondsSpent: serializer.fromJson<int>(json['secondsSpent']),
      isHabit: serializer.fromJson<bool>(json['isHabit']),
      dateIso: serializer.fromJson<String>(json['dateIso']),
      recordedAt: serializer.fromJson<int>(json['recordedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'itemId': serializer.toJson<String>(itemId),
      'itemTitle': serializer.toJson<String>(itemTitle),
      'secondsSpent': serializer.toJson<int>(secondsSpent),
      'isHabit': serializer.toJson<bool>(isHabit),
      'dateIso': serializer.toJson<String>(dateIso),
      'recordedAt': serializer.toJson<int>(recordedAt),
    };
  }

  FocusSessionRow copyWith(
          {String? id,
          String? itemId,
          String? itemTitle,
          int? secondsSpent,
          bool? isHabit,
          String? dateIso,
          int? recordedAt}) =>
      FocusSessionRow(
        id: id ?? this.id,
        itemId: itemId ?? this.itemId,
        itemTitle: itemTitle ?? this.itemTitle,
        secondsSpent: secondsSpent ?? this.secondsSpent,
        isHabit: isHabit ?? this.isHabit,
        dateIso: dateIso ?? this.dateIso,
        recordedAt: recordedAt ?? this.recordedAt,
      );
  FocusSessionRow copyWithCompanion(FocusSessionsTableCompanion data) {
    return FocusSessionRow(
      id: data.id.present ? data.id.value : this.id,
      itemId: data.itemId.present ? data.itemId.value : this.itemId,
      itemTitle: data.itemTitle.present ? data.itemTitle.value : this.itemTitle,
      secondsSpent: data.secondsSpent.present
          ? data.secondsSpent.value
          : this.secondsSpent,
      isHabit: data.isHabit.present ? data.isHabit.value : this.isHabit,
      dateIso: data.dateIso.present ? data.dateIso.value : this.dateIso,
      recordedAt:
          data.recordedAt.present ? data.recordedAt.value : this.recordedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('FocusSessionRow(')
          ..write('id: $id, ')
          ..write('itemId: $itemId, ')
          ..write('itemTitle: $itemTitle, ')
          ..write('secondsSpent: $secondsSpent, ')
          ..write('isHabit: $isHabit, ')
          ..write('dateIso: $dateIso, ')
          ..write('recordedAt: $recordedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
      id, itemId, itemTitle, secondsSpent, isHabit, dateIso, recordedAt);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is FocusSessionRow &&
          other.id == this.id &&
          other.itemId == this.itemId &&
          other.itemTitle == this.itemTitle &&
          other.secondsSpent == this.secondsSpent &&
          other.isHabit == this.isHabit &&
          other.dateIso == this.dateIso &&
          other.recordedAt == this.recordedAt);
}

class FocusSessionsTableCompanion extends UpdateCompanion<FocusSessionRow> {
  final Value<String> id;
  final Value<String> itemId;
  final Value<String> itemTitle;
  final Value<int> secondsSpent;
  final Value<bool> isHabit;
  final Value<String> dateIso;
  final Value<int> recordedAt;
  final Value<int> rowid;
  const FocusSessionsTableCompanion({
    this.id = const Value.absent(),
    this.itemId = const Value.absent(),
    this.itemTitle = const Value.absent(),
    this.secondsSpent = const Value.absent(),
    this.isHabit = const Value.absent(),
    this.dateIso = const Value.absent(),
    this.recordedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  FocusSessionsTableCompanion.insert({
    required String id,
    required String itemId,
    required String itemTitle,
    required int secondsSpent,
    this.isHabit = const Value.absent(),
    required String dateIso,
    required int recordedAt,
    this.rowid = const Value.absent(),
  })  : id = Value(id),
        itemId = Value(itemId),
        itemTitle = Value(itemTitle),
        secondsSpent = Value(secondsSpent),
        dateIso = Value(dateIso),
        recordedAt = Value(recordedAt);
  static Insertable<FocusSessionRow> custom({
    Expression<String>? id,
    Expression<String>? itemId,
    Expression<String>? itemTitle,
    Expression<int>? secondsSpent,
    Expression<bool>? isHabit,
    Expression<String>? dateIso,
    Expression<int>? recordedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (itemId != null) 'item_id': itemId,
      if (itemTitle != null) 'item_title': itemTitle,
      if (secondsSpent != null) 'seconds_spent': secondsSpent,
      if (isHabit != null) 'is_habit': isHabit,
      if (dateIso != null) 'date_iso': dateIso,
      if (recordedAt != null) 'recorded_at': recordedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  FocusSessionsTableCompanion copyWith(
      {Value<String>? id,
      Value<String>? itemId,
      Value<String>? itemTitle,
      Value<int>? secondsSpent,
      Value<bool>? isHabit,
      Value<String>? dateIso,
      Value<int>? recordedAt,
      Value<int>? rowid}) {
    return FocusSessionsTableCompanion(
      id: id ?? this.id,
      itemId: itemId ?? this.itemId,
      itemTitle: itemTitle ?? this.itemTitle,
      secondsSpent: secondsSpent ?? this.secondsSpent,
      isHabit: isHabit ?? this.isHabit,
      dateIso: dateIso ?? this.dateIso,
      recordedAt: recordedAt ?? this.recordedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (itemId.present) {
      map['item_id'] = Variable<String>(itemId.value);
    }
    if (itemTitle.present) {
      map['item_title'] = Variable<String>(itemTitle.value);
    }
    if (secondsSpent.present) {
      map['seconds_spent'] = Variable<int>(secondsSpent.value);
    }
    if (isHabit.present) {
      map['is_habit'] = Variable<bool>(isHabit.value);
    }
    if (dateIso.present) {
      map['date_iso'] = Variable<String>(dateIso.value);
    }
    if (recordedAt.present) {
      map['recorded_at'] = Variable<int>(recordedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('FocusSessionsTableCompanion(')
          ..write('id: $id, ')
          ..write('itemId: $itemId, ')
          ..write('itemTitle: $itemTitle, ')
          ..write('secondsSpent: $secondsSpent, ')
          ..write('isHabit: $isHabit, ')
          ..write('dateIso: $dateIso, ')
          ..write('recordedAt: $recordedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $SkippedHabitsTableTable extends SkippedHabitsTable
    with TableInfo<$SkippedHabitsTableTable, SkippedHabitRow> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $SkippedHabitsTableTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _dateIsoMeta =
      const VerificationMeta('dateIso');
  @override
  late final GeneratedColumn<String> dateIso = GeneratedColumn<String>(
      'date_iso', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _habitIdMeta =
      const VerificationMeta('habitId');
  @override
  late final GeneratedColumn<String> habitId = GeneratedColumn<String>(
      'habit_id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  @override
  List<GeneratedColumn> get $columns => [dateIso, habitId];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'skipped_habits_table';
  @override
  VerificationContext validateIntegrity(Insertable<SkippedHabitRow> instance,
      {bool isInserting = false}) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('date_iso')) {
      context.handle(_dateIsoMeta,
          dateIso.isAcceptableOrUnknown(data['date_iso']!, _dateIsoMeta));
    } else if (isInserting) {
      context.missing(_dateIsoMeta);
    }
    if (data.containsKey('habit_id')) {
      context.handle(_habitIdMeta,
          habitId.isAcceptableOrUnknown(data['habit_id']!, _habitIdMeta));
    } else if (isInserting) {
      context.missing(_habitIdMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {dateIso, habitId};
  @override
  SkippedHabitRow map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return SkippedHabitRow(
      dateIso: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}date_iso'])!,
      habitId: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}habit_id'])!,
    );
  }

  @override
  $SkippedHabitsTableTable createAlias(String alias) {
    return $SkippedHabitsTableTable(attachedDatabase, alias);
  }
}

class SkippedHabitRow extends DataClass implements Insertable<SkippedHabitRow> {
  final String dateIso;
  final String habitId;
  const SkippedHabitRow({required this.dateIso, required this.habitId});
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['date_iso'] = Variable<String>(dateIso);
    map['habit_id'] = Variable<String>(habitId);
    return map;
  }

  SkippedHabitsTableCompanion toCompanion(bool nullToAbsent) {
    return SkippedHabitsTableCompanion(
      dateIso: Value(dateIso),
      habitId: Value(habitId),
    );
  }

  factory SkippedHabitRow.fromJson(Map<String, dynamic> json,
      {ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return SkippedHabitRow(
      dateIso: serializer.fromJson<String>(json['dateIso']),
      habitId: serializer.fromJson<String>(json['habitId']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'dateIso': serializer.toJson<String>(dateIso),
      'habitId': serializer.toJson<String>(habitId),
    };
  }

  SkippedHabitRow copyWith({String? dateIso, String? habitId}) =>
      SkippedHabitRow(
        dateIso: dateIso ?? this.dateIso,
        habitId: habitId ?? this.habitId,
      );
  SkippedHabitRow copyWithCompanion(SkippedHabitsTableCompanion data) {
    return SkippedHabitRow(
      dateIso: data.dateIso.present ? data.dateIso.value : this.dateIso,
      habitId: data.habitId.present ? data.habitId.value : this.habitId,
    );
  }

  @override
  String toString() {
    return (StringBuffer('SkippedHabitRow(')
          ..write('dateIso: $dateIso, ')
          ..write('habitId: $habitId')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(dateIso, habitId);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is SkippedHabitRow &&
          other.dateIso == this.dateIso &&
          other.habitId == this.habitId);
}

class SkippedHabitsTableCompanion extends UpdateCompanion<SkippedHabitRow> {
  final Value<String> dateIso;
  final Value<String> habitId;
  final Value<int> rowid;
  const SkippedHabitsTableCompanion({
    this.dateIso = const Value.absent(),
    this.habitId = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  SkippedHabitsTableCompanion.insert({
    required String dateIso,
    required String habitId,
    this.rowid = const Value.absent(),
  })  : dateIso = Value(dateIso),
        habitId = Value(habitId);
  static Insertable<SkippedHabitRow> custom({
    Expression<String>? dateIso,
    Expression<String>? habitId,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (dateIso != null) 'date_iso': dateIso,
      if (habitId != null) 'habit_id': habitId,
      if (rowid != null) 'rowid': rowid,
    });
  }

  SkippedHabitsTableCompanion copyWith(
      {Value<String>? dateIso, Value<String>? habitId, Value<int>? rowid}) {
    return SkippedHabitsTableCompanion(
      dateIso: dateIso ?? this.dateIso,
      habitId: habitId ?? this.habitId,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (dateIso.present) {
      map['date_iso'] = Variable<String>(dateIso.value);
    }
    if (habitId.present) {
      map['habit_id'] = Variable<String>(habitId.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('SkippedHabitsTableCompanion(')
          ..write('dateIso: $dateIso, ')
          ..write('habitId: $habitId, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

abstract class _$FormaDatabase extends GeneratedDatabase {
  _$FormaDatabase(QueryExecutor e) : super(e);
  $FormaDatabaseManager get managers => $FormaDatabaseManager(this);
  late final $HabitsTableTable habitsTable = $HabitsTableTable(this);
  late final $TimelineItemsTableTable timelineItemsTable =
      $TimelineItemsTableTable(this);
  late final $HabitCompletionsTableTable habitCompletionsTable =
      $HabitCompletionsTableTable(this);
  late final $DailyReflectionsTableTable dailyReflectionsTable =
      $DailyReflectionsTableTable(this);
  late final $FocusSessionsTableTable focusSessionsTable =
      $FocusSessionsTableTable(this);
  late final $SkippedHabitsTableTable skippedHabitsTable =
      $SkippedHabitsTableTable(this);
  @override
  Iterable<TableInfo<Table, Object?>> get allTables =>
      allSchemaEntities.whereType<TableInfo<Table, Object?>>();
  @override
  List<DatabaseSchemaEntity> get allSchemaEntities => [
        habitsTable,
        timelineItemsTable,
        habitCompletionsTable,
        dailyReflectionsTable,
        focusSessionsTable,
        skippedHabitsTable
      ];
}

typedef $$HabitsTableTableCreateCompanionBuilder = HabitsTableCompanion
    Function({
  required String id,
  required String name,
  Value<String> icon,
  Value<String> colorTag,
  Value<String> timeOfDay,
  Value<String> energyLevel,
  Value<String> repeatDaysJson,
  required int createdAt,
  Value<bool> archived,
  Value<int?> reminderTimeMinutes,
  required int updatedAt,
  Value<String?> stackedAfterHabitId,
  Value<String?> stackedCueText,
  Value<bool> isWintering,
  Value<String?> startDate,
  Value<String?> endDate,
  Value<bool> isIndefinite,
  Value<String> subtasksJson,
  Value<bool> isNegative,
  Value<int?> quitTimestamp,
  Value<int> urgesDeflected,
  Value<int> rowid,
});
typedef $$HabitsTableTableUpdateCompanionBuilder = HabitsTableCompanion
    Function({
  Value<String> id,
  Value<String> name,
  Value<String> icon,
  Value<String> colorTag,
  Value<String> timeOfDay,
  Value<String> energyLevel,
  Value<String> repeatDaysJson,
  Value<int> createdAt,
  Value<bool> archived,
  Value<int?> reminderTimeMinutes,
  Value<int> updatedAt,
  Value<String?> stackedAfterHabitId,
  Value<String?> stackedCueText,
  Value<bool> isWintering,
  Value<String?> startDate,
  Value<String?> endDate,
  Value<bool> isIndefinite,
  Value<String> subtasksJson,
  Value<bool> isNegative,
  Value<int?> quitTimestamp,
  Value<int> urgesDeflected,
  Value<int> rowid,
});

class $$HabitsTableTableFilterComposer
    extends Composer<_$FormaDatabase, $HabitsTableTable> {
  $$HabitsTableTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get name => $composableBuilder(
      column: $table.name, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get icon => $composableBuilder(
      column: $table.icon, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get colorTag => $composableBuilder(
      column: $table.colorTag, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get timeOfDay => $composableBuilder(
      column: $table.timeOfDay, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get energyLevel => $composableBuilder(
      column: $table.energyLevel, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get repeatDaysJson => $composableBuilder(
      column: $table.repeatDaysJson,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get createdAt => $composableBuilder(
      column: $table.createdAt, builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get archived => $composableBuilder(
      column: $table.archived, builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get reminderTimeMinutes => $composableBuilder(
      column: $table.reminderTimeMinutes,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get stackedAfterHabitId => $composableBuilder(
      column: $table.stackedAfterHabitId,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get stackedCueText => $composableBuilder(
      column: $table.stackedCueText,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get isWintering => $composableBuilder(
      column: $table.isWintering, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get startDate => $composableBuilder(
      column: $table.startDate, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get endDate => $composableBuilder(
      column: $table.endDate, builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get isIndefinite => $composableBuilder(
      column: $table.isIndefinite, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get subtasksJson => $composableBuilder(
      column: $table.subtasksJson, builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get isNegative => $composableBuilder(
      column: $table.isNegative, builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get quitTimestamp => $composableBuilder(
      column: $table.quitTimestamp, builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get urgesDeflected => $composableBuilder(
      column: $table.urgesDeflected,
      builder: (column) => ColumnFilters(column));
}

class $$HabitsTableTableOrderingComposer
    extends Composer<_$FormaDatabase, $HabitsTableTable> {
  $$HabitsTableTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get name => $composableBuilder(
      column: $table.name, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get icon => $composableBuilder(
      column: $table.icon, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get colorTag => $composableBuilder(
      column: $table.colorTag, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get timeOfDay => $composableBuilder(
      column: $table.timeOfDay, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get energyLevel => $composableBuilder(
      column: $table.energyLevel, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get repeatDaysJson => $composableBuilder(
      column: $table.repeatDaysJson,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get createdAt => $composableBuilder(
      column: $table.createdAt, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get archived => $composableBuilder(
      column: $table.archived, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get reminderTimeMinutes => $composableBuilder(
      column: $table.reminderTimeMinutes,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get stackedAfterHabitId => $composableBuilder(
      column: $table.stackedAfterHabitId,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get stackedCueText => $composableBuilder(
      column: $table.stackedCueText,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get isWintering => $composableBuilder(
      column: $table.isWintering, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get startDate => $composableBuilder(
      column: $table.startDate, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get endDate => $composableBuilder(
      column: $table.endDate, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get isIndefinite => $composableBuilder(
      column: $table.isIndefinite,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get subtasksJson => $composableBuilder(
      column: $table.subtasksJson,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get isNegative => $composableBuilder(
      column: $table.isNegative, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get quitTimestamp => $composableBuilder(
      column: $table.quitTimestamp,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get urgesDeflected => $composableBuilder(
      column: $table.urgesDeflected,
      builder: (column) => ColumnOrderings(column));
}

class $$HabitsTableTableAnnotationComposer
    extends Composer<_$FormaDatabase, $HabitsTableTable> {
  $$HabitsTableTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get name =>
      $composableBuilder(column: $table.name, builder: (column) => column);

  GeneratedColumn<String> get icon =>
      $composableBuilder(column: $table.icon, builder: (column) => column);

  GeneratedColumn<String> get colorTag =>
      $composableBuilder(column: $table.colorTag, builder: (column) => column);

  GeneratedColumn<String> get timeOfDay =>
      $composableBuilder(column: $table.timeOfDay, builder: (column) => column);

  GeneratedColumn<String> get energyLevel => $composableBuilder(
      column: $table.energyLevel, builder: (column) => column);

  GeneratedColumn<String> get repeatDaysJson => $composableBuilder(
      column: $table.repeatDaysJson, builder: (column) => column);

  GeneratedColumn<int> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<bool> get archived =>
      $composableBuilder(column: $table.archived, builder: (column) => column);

  GeneratedColumn<int> get reminderTimeMinutes => $composableBuilder(
      column: $table.reminderTimeMinutes, builder: (column) => column);

  GeneratedColumn<int> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  GeneratedColumn<String> get stackedAfterHabitId => $composableBuilder(
      column: $table.stackedAfterHabitId, builder: (column) => column);

  GeneratedColumn<String> get stackedCueText => $composableBuilder(
      column: $table.stackedCueText, builder: (column) => column);

  GeneratedColumn<bool> get isWintering => $composableBuilder(
      column: $table.isWintering, builder: (column) => column);

  GeneratedColumn<String> get startDate =>
      $composableBuilder(column: $table.startDate, builder: (column) => column);

  GeneratedColumn<String> get endDate =>
      $composableBuilder(column: $table.endDate, builder: (column) => column);

  GeneratedColumn<bool> get isIndefinite => $composableBuilder(
      column: $table.isIndefinite, builder: (column) => column);

  GeneratedColumn<String> get subtasksJson => $composableBuilder(
      column: $table.subtasksJson, builder: (column) => column);

  GeneratedColumn<bool> get isNegative => $composableBuilder(
      column: $table.isNegative, builder: (column) => column);

  GeneratedColumn<int> get quitTimestamp => $composableBuilder(
      column: $table.quitTimestamp, builder: (column) => column);

  GeneratedColumn<int> get urgesDeflected => $composableBuilder(
      column: $table.urgesDeflected, builder: (column) => column);
}

class $$HabitsTableTableTableManager extends RootTableManager<
    _$FormaDatabase,
    $HabitsTableTable,
    HabitRow,
    $$HabitsTableTableFilterComposer,
    $$HabitsTableTableOrderingComposer,
    $$HabitsTableTableAnnotationComposer,
    $$HabitsTableTableCreateCompanionBuilder,
    $$HabitsTableTableUpdateCompanionBuilder,
    (HabitRow, BaseReferences<_$FormaDatabase, $HabitsTableTable, HabitRow>),
    HabitRow,
    PrefetchHooks Function()> {
  $$HabitsTableTableTableManager(_$FormaDatabase db, $HabitsTableTable table)
      : super(TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$HabitsTableTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$HabitsTableTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$HabitsTableTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback: ({
            Value<String> id = const Value.absent(),
            Value<String> name = const Value.absent(),
            Value<String> icon = const Value.absent(),
            Value<String> colorTag = const Value.absent(),
            Value<String> timeOfDay = const Value.absent(),
            Value<String> energyLevel = const Value.absent(),
            Value<String> repeatDaysJson = const Value.absent(),
            Value<int> createdAt = const Value.absent(),
            Value<bool> archived = const Value.absent(),
            Value<int?> reminderTimeMinutes = const Value.absent(),
            Value<int> updatedAt = const Value.absent(),
            Value<String?> stackedAfterHabitId = const Value.absent(),
            Value<String?> stackedCueText = const Value.absent(),
            Value<bool> isWintering = const Value.absent(),
            Value<String?> startDate = const Value.absent(),
            Value<String?> endDate = const Value.absent(),
            Value<bool> isIndefinite = const Value.absent(),
            Value<String> subtasksJson = const Value.absent(),
            Value<bool> isNegative = const Value.absent(),
            Value<int?> quitTimestamp = const Value.absent(),
            Value<int> urgesDeflected = const Value.absent(),
            Value<int> rowid = const Value.absent(),
          }) =>
              HabitsTableCompanion(
            id: id,
            name: name,
            icon: icon,
            colorTag: colorTag,
            timeOfDay: timeOfDay,
            energyLevel: energyLevel,
            repeatDaysJson: repeatDaysJson,
            createdAt: createdAt,
            archived: archived,
            reminderTimeMinutes: reminderTimeMinutes,
            updatedAt: updatedAt,
            stackedAfterHabitId: stackedAfterHabitId,
            stackedCueText: stackedCueText,
            isWintering: isWintering,
            startDate: startDate,
            endDate: endDate,
            isIndefinite: isIndefinite,
            subtasksJson: subtasksJson,
            isNegative: isNegative,
            quitTimestamp: quitTimestamp,
            urgesDeflected: urgesDeflected,
            rowid: rowid,
          ),
          createCompanionCallback: ({
            required String id,
            required String name,
            Value<String> icon = const Value.absent(),
            Value<String> colorTag = const Value.absent(),
            Value<String> timeOfDay = const Value.absent(),
            Value<String> energyLevel = const Value.absent(),
            Value<String> repeatDaysJson = const Value.absent(),
            required int createdAt,
            Value<bool> archived = const Value.absent(),
            Value<int?> reminderTimeMinutes = const Value.absent(),
            required int updatedAt,
            Value<String?> stackedAfterHabitId = const Value.absent(),
            Value<String?> stackedCueText = const Value.absent(),
            Value<bool> isWintering = const Value.absent(),
            Value<String?> startDate = const Value.absent(),
            Value<String?> endDate = const Value.absent(),
            Value<bool> isIndefinite = const Value.absent(),
            Value<String> subtasksJson = const Value.absent(),
            Value<bool> isNegative = const Value.absent(),
            Value<int?> quitTimestamp = const Value.absent(),
            Value<int> urgesDeflected = const Value.absent(),
            Value<int> rowid = const Value.absent(),
          }) =>
              HabitsTableCompanion.insert(
            id: id,
            name: name,
            icon: icon,
            colorTag: colorTag,
            timeOfDay: timeOfDay,
            energyLevel: energyLevel,
            repeatDaysJson: repeatDaysJson,
            createdAt: createdAt,
            archived: archived,
            reminderTimeMinutes: reminderTimeMinutes,
            updatedAt: updatedAt,
            stackedAfterHabitId: stackedAfterHabitId,
            stackedCueText: stackedCueText,
            isWintering: isWintering,
            startDate: startDate,
            endDate: endDate,
            isIndefinite: isIndefinite,
            subtasksJson: subtasksJson,
            isNegative: isNegative,
            quitTimestamp: quitTimestamp,
            urgesDeflected: urgesDeflected,
            rowid: rowid,
          ),
          withReferenceMapper: (p0) => p0
              .map((e) => (
                    e.readTable<$HabitsTableTable, HabitRow>(table),
                    BaseReferences<_$FormaDatabase, $HabitsTableTable,
                        HabitRow>(db, table, e)
                  ))
              .toList(),
          prefetchHooksCallback: null,
        ));
}

typedef $$HabitsTableTableProcessedTableManager = ProcessedTableManager<
    _$FormaDatabase,
    $HabitsTableTable,
    HabitRow,
    $$HabitsTableTableFilterComposer,
    $$HabitsTableTableOrderingComposer,
    $$HabitsTableTableAnnotationComposer,
    $$HabitsTableTableCreateCompanionBuilder,
    $$HabitsTableTableUpdateCompanionBuilder,
    (HabitRow, BaseReferences<_$FormaDatabase, $HabitsTableTable, HabitRow>),
    HabitRow,
    PrefetchHooks Function()>;
typedef $$TimelineItemsTableTableCreateCompanionBuilder
    = TimelineItemsTableCompanion Function({
  required String id,
  required String title,
  required String date,
  Value<String?> startTime,
  Value<String?> endTime,
  Value<String> icon,
  Value<String> colorTag,
  Value<String> notes,
  Value<String> subtasksJson,
  Value<bool> isRecurring,
  Value<String> repeatDaysJson,
  Value<int?> reminderMinutesBefore,
  Value<bool> completed,
  required int updatedAt,
  Value<int> rowid,
});
typedef $$TimelineItemsTableTableUpdateCompanionBuilder
    = TimelineItemsTableCompanion Function({
  Value<String> id,
  Value<String> title,
  Value<String> date,
  Value<String?> startTime,
  Value<String?> endTime,
  Value<String> icon,
  Value<String> colorTag,
  Value<String> notes,
  Value<String> subtasksJson,
  Value<bool> isRecurring,
  Value<String> repeatDaysJson,
  Value<int?> reminderMinutesBefore,
  Value<bool> completed,
  Value<int> updatedAt,
  Value<int> rowid,
});

class $$TimelineItemsTableTableFilterComposer
    extends Composer<_$FormaDatabase, $TimelineItemsTableTable> {
  $$TimelineItemsTableTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get title => $composableBuilder(
      column: $table.title, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get date => $composableBuilder(
      column: $table.date, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get startTime => $composableBuilder(
      column: $table.startTime, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get endTime => $composableBuilder(
      column: $table.endTime, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get icon => $composableBuilder(
      column: $table.icon, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get colorTag => $composableBuilder(
      column: $table.colorTag, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get notes => $composableBuilder(
      column: $table.notes, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get subtasksJson => $composableBuilder(
      column: $table.subtasksJson, builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get isRecurring => $composableBuilder(
      column: $table.isRecurring, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get repeatDaysJson => $composableBuilder(
      column: $table.repeatDaysJson,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get reminderMinutesBefore => $composableBuilder(
      column: $table.reminderMinutesBefore,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get completed => $composableBuilder(
      column: $table.completed, builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnFilters(column));
}

class $$TimelineItemsTableTableOrderingComposer
    extends Composer<_$FormaDatabase, $TimelineItemsTableTable> {
  $$TimelineItemsTableTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get title => $composableBuilder(
      column: $table.title, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get date => $composableBuilder(
      column: $table.date, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get startTime => $composableBuilder(
      column: $table.startTime, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get endTime => $composableBuilder(
      column: $table.endTime, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get icon => $composableBuilder(
      column: $table.icon, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get colorTag => $composableBuilder(
      column: $table.colorTag, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get notes => $composableBuilder(
      column: $table.notes, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get subtasksJson => $composableBuilder(
      column: $table.subtasksJson,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get isRecurring => $composableBuilder(
      column: $table.isRecurring, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get repeatDaysJson => $composableBuilder(
      column: $table.repeatDaysJson,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get reminderMinutesBefore => $composableBuilder(
      column: $table.reminderMinutesBefore,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get completed => $composableBuilder(
      column: $table.completed, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnOrderings(column));
}

class $$TimelineItemsTableTableAnnotationComposer
    extends Composer<_$FormaDatabase, $TimelineItemsTableTable> {
  $$TimelineItemsTableTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get title =>
      $composableBuilder(column: $table.title, builder: (column) => column);

  GeneratedColumn<String> get date =>
      $composableBuilder(column: $table.date, builder: (column) => column);

  GeneratedColumn<String> get startTime =>
      $composableBuilder(column: $table.startTime, builder: (column) => column);

  GeneratedColumn<String> get endTime =>
      $composableBuilder(column: $table.endTime, builder: (column) => column);

  GeneratedColumn<String> get icon =>
      $composableBuilder(column: $table.icon, builder: (column) => column);

  GeneratedColumn<String> get colorTag =>
      $composableBuilder(column: $table.colorTag, builder: (column) => column);

  GeneratedColumn<String> get notes =>
      $composableBuilder(column: $table.notes, builder: (column) => column);

  GeneratedColumn<String> get subtasksJson => $composableBuilder(
      column: $table.subtasksJson, builder: (column) => column);

  GeneratedColumn<bool> get isRecurring => $composableBuilder(
      column: $table.isRecurring, builder: (column) => column);

  GeneratedColumn<String> get repeatDaysJson => $composableBuilder(
      column: $table.repeatDaysJson, builder: (column) => column);

  GeneratedColumn<int> get reminderMinutesBefore => $composableBuilder(
      column: $table.reminderMinutesBefore, builder: (column) => column);

  GeneratedColumn<bool> get completed =>
      $composableBuilder(column: $table.completed, builder: (column) => column);

  GeneratedColumn<int> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);
}

class $$TimelineItemsTableTableTableManager extends RootTableManager<
    _$FormaDatabase,
    $TimelineItemsTableTable,
    TimelineItemRow,
    $$TimelineItemsTableTableFilterComposer,
    $$TimelineItemsTableTableOrderingComposer,
    $$TimelineItemsTableTableAnnotationComposer,
    $$TimelineItemsTableTableCreateCompanionBuilder,
    $$TimelineItemsTableTableUpdateCompanionBuilder,
    (
      TimelineItemRow,
      BaseReferences<_$FormaDatabase, $TimelineItemsTableTable, TimelineItemRow>
    ),
    TimelineItemRow,
    PrefetchHooks Function()> {
  $$TimelineItemsTableTableTableManager(
      _$FormaDatabase db, $TimelineItemsTableTable table)
      : super(TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$TimelineItemsTableTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$TimelineItemsTableTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$TimelineItemsTableTableAnnotationComposer(
                  $db: db, $table: table),
          updateCompanionCallback: ({
            Value<String> id = const Value.absent(),
            Value<String> title = const Value.absent(),
            Value<String> date = const Value.absent(),
            Value<String?> startTime = const Value.absent(),
            Value<String?> endTime = const Value.absent(),
            Value<String> icon = const Value.absent(),
            Value<String> colorTag = const Value.absent(),
            Value<String> notes = const Value.absent(),
            Value<String> subtasksJson = const Value.absent(),
            Value<bool> isRecurring = const Value.absent(),
            Value<String> repeatDaysJson = const Value.absent(),
            Value<int?> reminderMinutesBefore = const Value.absent(),
            Value<bool> completed = const Value.absent(),
            Value<int> updatedAt = const Value.absent(),
            Value<int> rowid = const Value.absent(),
          }) =>
              TimelineItemsTableCompanion(
            id: id,
            title: title,
            date: date,
            startTime: startTime,
            endTime: endTime,
            icon: icon,
            colorTag: colorTag,
            notes: notes,
            subtasksJson: subtasksJson,
            isRecurring: isRecurring,
            repeatDaysJson: repeatDaysJson,
            reminderMinutesBefore: reminderMinutesBefore,
            completed: completed,
            updatedAt: updatedAt,
            rowid: rowid,
          ),
          createCompanionCallback: ({
            required String id,
            required String title,
            required String date,
            Value<String?> startTime = const Value.absent(),
            Value<String?> endTime = const Value.absent(),
            Value<String> icon = const Value.absent(),
            Value<String> colorTag = const Value.absent(),
            Value<String> notes = const Value.absent(),
            Value<String> subtasksJson = const Value.absent(),
            Value<bool> isRecurring = const Value.absent(),
            Value<String> repeatDaysJson = const Value.absent(),
            Value<int?> reminderMinutesBefore = const Value.absent(),
            Value<bool> completed = const Value.absent(),
            required int updatedAt,
            Value<int> rowid = const Value.absent(),
          }) =>
              TimelineItemsTableCompanion.insert(
            id: id,
            title: title,
            date: date,
            startTime: startTime,
            endTime: endTime,
            icon: icon,
            colorTag: colorTag,
            notes: notes,
            subtasksJson: subtasksJson,
            isRecurring: isRecurring,
            repeatDaysJson: repeatDaysJson,
            reminderMinutesBefore: reminderMinutesBefore,
            completed: completed,
            updatedAt: updatedAt,
            rowid: rowid,
          ),
          withReferenceMapper: (p0) => p0
              .map((e) => (
                    e.readTable<$TimelineItemsTableTable, TimelineItemRow>(
                        table),
                    BaseReferences<_$FormaDatabase, $TimelineItemsTableTable,
                        TimelineItemRow>(db, table, e)
                  ))
              .toList(),
          prefetchHooksCallback: null,
        ));
}

typedef $$TimelineItemsTableTableProcessedTableManager = ProcessedTableManager<
    _$FormaDatabase,
    $TimelineItemsTableTable,
    TimelineItemRow,
    $$TimelineItemsTableTableFilterComposer,
    $$TimelineItemsTableTableOrderingComposer,
    $$TimelineItemsTableTableAnnotationComposer,
    $$TimelineItemsTableTableCreateCompanionBuilder,
    $$TimelineItemsTableTableUpdateCompanionBuilder,
    (
      TimelineItemRow,
      BaseReferences<_$FormaDatabase, $TimelineItemsTableTable, TimelineItemRow>
    ),
    TimelineItemRow,
    PrefetchHooks Function()>;
typedef $$HabitCompletionsTableTableCreateCompanionBuilder
    = HabitCompletionsTableCompanion Function({
  required String id,
  required String habitId,
  required String date,
  required int completedAt,
  required int updatedAt,
  Value<int> rowid,
});
typedef $$HabitCompletionsTableTableUpdateCompanionBuilder
    = HabitCompletionsTableCompanion Function({
  Value<String> id,
  Value<String> habitId,
  Value<String> date,
  Value<int> completedAt,
  Value<int> updatedAt,
  Value<int> rowid,
});

class $$HabitCompletionsTableTableFilterComposer
    extends Composer<_$FormaDatabase, $HabitCompletionsTableTable> {
  $$HabitCompletionsTableTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get habitId => $composableBuilder(
      column: $table.habitId, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get date => $composableBuilder(
      column: $table.date, builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get completedAt => $composableBuilder(
      column: $table.completedAt, builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnFilters(column));
}

class $$HabitCompletionsTableTableOrderingComposer
    extends Composer<_$FormaDatabase, $HabitCompletionsTableTable> {
  $$HabitCompletionsTableTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get habitId => $composableBuilder(
      column: $table.habitId, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get date => $composableBuilder(
      column: $table.date, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get completedAt => $composableBuilder(
      column: $table.completedAt, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnOrderings(column));
}

class $$HabitCompletionsTableTableAnnotationComposer
    extends Composer<_$FormaDatabase, $HabitCompletionsTableTable> {
  $$HabitCompletionsTableTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get habitId =>
      $composableBuilder(column: $table.habitId, builder: (column) => column);

  GeneratedColumn<String> get date =>
      $composableBuilder(column: $table.date, builder: (column) => column);

  GeneratedColumn<int> get completedAt => $composableBuilder(
      column: $table.completedAt, builder: (column) => column);

  GeneratedColumn<int> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);
}

class $$HabitCompletionsTableTableTableManager extends RootTableManager<
    _$FormaDatabase,
    $HabitCompletionsTableTable,
    HabitCompletionRow,
    $$HabitCompletionsTableTableFilterComposer,
    $$HabitCompletionsTableTableOrderingComposer,
    $$HabitCompletionsTableTableAnnotationComposer,
    $$HabitCompletionsTableTableCreateCompanionBuilder,
    $$HabitCompletionsTableTableUpdateCompanionBuilder,
    (
      HabitCompletionRow,
      BaseReferences<_$FormaDatabase, $HabitCompletionsTableTable,
          HabitCompletionRow>
    ),
    HabitCompletionRow,
    PrefetchHooks Function()> {
  $$HabitCompletionsTableTableTableManager(
      _$FormaDatabase db, $HabitCompletionsTableTable table)
      : super(TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$HabitCompletionsTableTableFilterComposer(
                  $db: db, $table: table),
          createOrderingComposer: () =>
              $$HabitCompletionsTableTableOrderingComposer(
                  $db: db, $table: table),
          createComputedFieldComposer: () =>
              $$HabitCompletionsTableTableAnnotationComposer(
                  $db: db, $table: table),
          updateCompanionCallback: ({
            Value<String> id = const Value.absent(),
            Value<String> habitId = const Value.absent(),
            Value<String> date = const Value.absent(),
            Value<int> completedAt = const Value.absent(),
            Value<int> updatedAt = const Value.absent(),
            Value<int> rowid = const Value.absent(),
          }) =>
              HabitCompletionsTableCompanion(
            id: id,
            habitId: habitId,
            date: date,
            completedAt: completedAt,
            updatedAt: updatedAt,
            rowid: rowid,
          ),
          createCompanionCallback: ({
            required String id,
            required String habitId,
            required String date,
            required int completedAt,
            required int updatedAt,
            Value<int> rowid = const Value.absent(),
          }) =>
              HabitCompletionsTableCompanion.insert(
            id: id,
            habitId: habitId,
            date: date,
            completedAt: completedAt,
            updatedAt: updatedAt,
            rowid: rowid,
          ),
          withReferenceMapper: (p0) => p0
              .map((e) => (
                    e.readTable<$HabitCompletionsTableTable,
                        HabitCompletionRow>(table),
                    BaseReferences<_$FormaDatabase, $HabitCompletionsTableTable,
                        HabitCompletionRow>(db, table, e)
                  ))
              .toList(),
          prefetchHooksCallback: null,
        ));
}

typedef $$HabitCompletionsTableTableProcessedTableManager
    = ProcessedTableManager<
        _$FormaDatabase,
        $HabitCompletionsTableTable,
        HabitCompletionRow,
        $$HabitCompletionsTableTableFilterComposer,
        $$HabitCompletionsTableTableOrderingComposer,
        $$HabitCompletionsTableTableAnnotationComposer,
        $$HabitCompletionsTableTableCreateCompanionBuilder,
        $$HabitCompletionsTableTableUpdateCompanionBuilder,
        (
          HabitCompletionRow,
          BaseReferences<_$FormaDatabase, $HabitCompletionsTableTable,
              HabitCompletionRow>
        ),
        HabitCompletionRow,
        PrefetchHooks Function()>;
typedef $$DailyReflectionsTableTableCreateCompanionBuilder
    = DailyReflectionsTableCompanion Function({
  required String date,
  Value<String> keystoneIntentionsJson,
  Value<String> gratitudeNote,
  Value<int> mindfulnessScore,
  Value<String> energyLevel,
  Value<bool> isMorningCompleted,
  Value<bool> isEveningCompleted,
  required int updatedAt,
  Value<int> rowid,
});
typedef $$DailyReflectionsTableTableUpdateCompanionBuilder
    = DailyReflectionsTableCompanion Function({
  Value<String> date,
  Value<String> keystoneIntentionsJson,
  Value<String> gratitudeNote,
  Value<int> mindfulnessScore,
  Value<String> energyLevel,
  Value<bool> isMorningCompleted,
  Value<bool> isEveningCompleted,
  Value<int> updatedAt,
  Value<int> rowid,
});

class $$DailyReflectionsTableTableFilterComposer
    extends Composer<_$FormaDatabase, $DailyReflectionsTableTable> {
  $$DailyReflectionsTableTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get date => $composableBuilder(
      column: $table.date, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get keystoneIntentionsJson => $composableBuilder(
      column: $table.keystoneIntentionsJson,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get gratitudeNote => $composableBuilder(
      column: $table.gratitudeNote, builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get mindfulnessScore => $composableBuilder(
      column: $table.mindfulnessScore,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get energyLevel => $composableBuilder(
      column: $table.energyLevel, builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get isMorningCompleted => $composableBuilder(
      column: $table.isMorningCompleted,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get isEveningCompleted => $composableBuilder(
      column: $table.isEveningCompleted,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnFilters(column));
}

class $$DailyReflectionsTableTableOrderingComposer
    extends Composer<_$FormaDatabase, $DailyReflectionsTableTable> {
  $$DailyReflectionsTableTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get date => $composableBuilder(
      column: $table.date, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get keystoneIntentionsJson => $composableBuilder(
      column: $table.keystoneIntentionsJson,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get gratitudeNote => $composableBuilder(
      column: $table.gratitudeNote,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get mindfulnessScore => $composableBuilder(
      column: $table.mindfulnessScore,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get energyLevel => $composableBuilder(
      column: $table.energyLevel, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get isMorningCompleted => $composableBuilder(
      column: $table.isMorningCompleted,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get isEveningCompleted => $composableBuilder(
      column: $table.isEveningCompleted,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnOrderings(column));
}

class $$DailyReflectionsTableTableAnnotationComposer
    extends Composer<_$FormaDatabase, $DailyReflectionsTableTable> {
  $$DailyReflectionsTableTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get date =>
      $composableBuilder(column: $table.date, builder: (column) => column);

  GeneratedColumn<String> get keystoneIntentionsJson => $composableBuilder(
      column: $table.keystoneIntentionsJson, builder: (column) => column);

  GeneratedColumn<String> get gratitudeNote => $composableBuilder(
      column: $table.gratitudeNote, builder: (column) => column);

  GeneratedColumn<int> get mindfulnessScore => $composableBuilder(
      column: $table.mindfulnessScore, builder: (column) => column);

  GeneratedColumn<String> get energyLevel => $composableBuilder(
      column: $table.energyLevel, builder: (column) => column);

  GeneratedColumn<bool> get isMorningCompleted => $composableBuilder(
      column: $table.isMorningCompleted, builder: (column) => column);

  GeneratedColumn<bool> get isEveningCompleted => $composableBuilder(
      column: $table.isEveningCompleted, builder: (column) => column);

  GeneratedColumn<int> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);
}

class $$DailyReflectionsTableTableTableManager extends RootTableManager<
    _$FormaDatabase,
    $DailyReflectionsTableTable,
    DailyReflectionRow,
    $$DailyReflectionsTableTableFilterComposer,
    $$DailyReflectionsTableTableOrderingComposer,
    $$DailyReflectionsTableTableAnnotationComposer,
    $$DailyReflectionsTableTableCreateCompanionBuilder,
    $$DailyReflectionsTableTableUpdateCompanionBuilder,
    (
      DailyReflectionRow,
      BaseReferences<_$FormaDatabase, $DailyReflectionsTableTable,
          DailyReflectionRow>
    ),
    DailyReflectionRow,
    PrefetchHooks Function()> {
  $$DailyReflectionsTableTableTableManager(
      _$FormaDatabase db, $DailyReflectionsTableTable table)
      : super(TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$DailyReflectionsTableTableFilterComposer(
                  $db: db, $table: table),
          createOrderingComposer: () =>
              $$DailyReflectionsTableTableOrderingComposer(
                  $db: db, $table: table),
          createComputedFieldComposer: () =>
              $$DailyReflectionsTableTableAnnotationComposer(
                  $db: db, $table: table),
          updateCompanionCallback: ({
            Value<String> date = const Value.absent(),
            Value<String> keystoneIntentionsJson = const Value.absent(),
            Value<String> gratitudeNote = const Value.absent(),
            Value<int> mindfulnessScore = const Value.absent(),
            Value<String> energyLevel = const Value.absent(),
            Value<bool> isMorningCompleted = const Value.absent(),
            Value<bool> isEveningCompleted = const Value.absent(),
            Value<int> updatedAt = const Value.absent(),
            Value<int> rowid = const Value.absent(),
          }) =>
              DailyReflectionsTableCompanion(
            date: date,
            keystoneIntentionsJson: keystoneIntentionsJson,
            gratitudeNote: gratitudeNote,
            mindfulnessScore: mindfulnessScore,
            energyLevel: energyLevel,
            isMorningCompleted: isMorningCompleted,
            isEveningCompleted: isEveningCompleted,
            updatedAt: updatedAt,
            rowid: rowid,
          ),
          createCompanionCallback: ({
            required String date,
            Value<String> keystoneIntentionsJson = const Value.absent(),
            Value<String> gratitudeNote = const Value.absent(),
            Value<int> mindfulnessScore = const Value.absent(),
            Value<String> energyLevel = const Value.absent(),
            Value<bool> isMorningCompleted = const Value.absent(),
            Value<bool> isEveningCompleted = const Value.absent(),
            required int updatedAt,
            Value<int> rowid = const Value.absent(),
          }) =>
              DailyReflectionsTableCompanion.insert(
            date: date,
            keystoneIntentionsJson: keystoneIntentionsJson,
            gratitudeNote: gratitudeNote,
            mindfulnessScore: mindfulnessScore,
            energyLevel: energyLevel,
            isMorningCompleted: isMorningCompleted,
            isEveningCompleted: isEveningCompleted,
            updatedAt: updatedAt,
            rowid: rowid,
          ),
          withReferenceMapper: (p0) => p0
              .map((e) => (
                    e.readTable<$DailyReflectionsTableTable,
                        DailyReflectionRow>(table),
                    BaseReferences<_$FormaDatabase, $DailyReflectionsTableTable,
                        DailyReflectionRow>(db, table, e)
                  ))
              .toList(),
          prefetchHooksCallback: null,
        ));
}

typedef $$DailyReflectionsTableTableProcessedTableManager
    = ProcessedTableManager<
        _$FormaDatabase,
        $DailyReflectionsTableTable,
        DailyReflectionRow,
        $$DailyReflectionsTableTableFilterComposer,
        $$DailyReflectionsTableTableOrderingComposer,
        $$DailyReflectionsTableTableAnnotationComposer,
        $$DailyReflectionsTableTableCreateCompanionBuilder,
        $$DailyReflectionsTableTableUpdateCompanionBuilder,
        (
          DailyReflectionRow,
          BaseReferences<_$FormaDatabase, $DailyReflectionsTableTable,
              DailyReflectionRow>
        ),
        DailyReflectionRow,
        PrefetchHooks Function()>;
typedef $$FocusSessionsTableTableCreateCompanionBuilder
    = FocusSessionsTableCompanion Function({
  required String id,
  required String itemId,
  required String itemTitle,
  required int secondsSpent,
  Value<bool> isHabit,
  required String dateIso,
  required int recordedAt,
  Value<int> rowid,
});
typedef $$FocusSessionsTableTableUpdateCompanionBuilder
    = FocusSessionsTableCompanion Function({
  Value<String> id,
  Value<String> itemId,
  Value<String> itemTitle,
  Value<int> secondsSpent,
  Value<bool> isHabit,
  Value<String> dateIso,
  Value<int> recordedAt,
  Value<int> rowid,
});

class $$FocusSessionsTableTableFilterComposer
    extends Composer<_$FormaDatabase, $FocusSessionsTableTable> {
  $$FocusSessionsTableTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get itemId => $composableBuilder(
      column: $table.itemId, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get itemTitle => $composableBuilder(
      column: $table.itemTitle, builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get secondsSpent => $composableBuilder(
      column: $table.secondsSpent, builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get isHabit => $composableBuilder(
      column: $table.isHabit, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get dateIso => $composableBuilder(
      column: $table.dateIso, builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get recordedAt => $composableBuilder(
      column: $table.recordedAt, builder: (column) => ColumnFilters(column));
}

class $$FocusSessionsTableTableOrderingComposer
    extends Composer<_$FormaDatabase, $FocusSessionsTableTable> {
  $$FocusSessionsTableTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get itemId => $composableBuilder(
      column: $table.itemId, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get itemTitle => $composableBuilder(
      column: $table.itemTitle, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get secondsSpent => $composableBuilder(
      column: $table.secondsSpent,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get isHabit => $composableBuilder(
      column: $table.isHabit, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get dateIso => $composableBuilder(
      column: $table.dateIso, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get recordedAt => $composableBuilder(
      column: $table.recordedAt, builder: (column) => ColumnOrderings(column));
}

class $$FocusSessionsTableTableAnnotationComposer
    extends Composer<_$FormaDatabase, $FocusSessionsTableTable> {
  $$FocusSessionsTableTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get itemId =>
      $composableBuilder(column: $table.itemId, builder: (column) => column);

  GeneratedColumn<String> get itemTitle =>
      $composableBuilder(column: $table.itemTitle, builder: (column) => column);

  GeneratedColumn<int> get secondsSpent => $composableBuilder(
      column: $table.secondsSpent, builder: (column) => column);

  GeneratedColumn<bool> get isHabit =>
      $composableBuilder(column: $table.isHabit, builder: (column) => column);

  GeneratedColumn<String> get dateIso =>
      $composableBuilder(column: $table.dateIso, builder: (column) => column);

  GeneratedColumn<int> get recordedAt => $composableBuilder(
      column: $table.recordedAt, builder: (column) => column);
}

class $$FocusSessionsTableTableTableManager extends RootTableManager<
    _$FormaDatabase,
    $FocusSessionsTableTable,
    FocusSessionRow,
    $$FocusSessionsTableTableFilterComposer,
    $$FocusSessionsTableTableOrderingComposer,
    $$FocusSessionsTableTableAnnotationComposer,
    $$FocusSessionsTableTableCreateCompanionBuilder,
    $$FocusSessionsTableTableUpdateCompanionBuilder,
    (
      FocusSessionRow,
      BaseReferences<_$FormaDatabase, $FocusSessionsTableTable, FocusSessionRow>
    ),
    FocusSessionRow,
    PrefetchHooks Function()> {
  $$FocusSessionsTableTableTableManager(
      _$FormaDatabase db, $FocusSessionsTableTable table)
      : super(TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$FocusSessionsTableTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$FocusSessionsTableTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$FocusSessionsTableTableAnnotationComposer(
                  $db: db, $table: table),
          updateCompanionCallback: ({
            Value<String> id = const Value.absent(),
            Value<String> itemId = const Value.absent(),
            Value<String> itemTitle = const Value.absent(),
            Value<int> secondsSpent = const Value.absent(),
            Value<bool> isHabit = const Value.absent(),
            Value<String> dateIso = const Value.absent(),
            Value<int> recordedAt = const Value.absent(),
            Value<int> rowid = const Value.absent(),
          }) =>
              FocusSessionsTableCompanion(
            id: id,
            itemId: itemId,
            itemTitle: itemTitle,
            secondsSpent: secondsSpent,
            isHabit: isHabit,
            dateIso: dateIso,
            recordedAt: recordedAt,
            rowid: rowid,
          ),
          createCompanionCallback: ({
            required String id,
            required String itemId,
            required String itemTitle,
            required int secondsSpent,
            Value<bool> isHabit = const Value.absent(),
            required String dateIso,
            required int recordedAt,
            Value<int> rowid = const Value.absent(),
          }) =>
              FocusSessionsTableCompanion.insert(
            id: id,
            itemId: itemId,
            itemTitle: itemTitle,
            secondsSpent: secondsSpent,
            isHabit: isHabit,
            dateIso: dateIso,
            recordedAt: recordedAt,
            rowid: rowid,
          ),
          withReferenceMapper: (p0) => p0
              .map((e) => (
                    e.readTable<$FocusSessionsTableTable, FocusSessionRow>(
                        table),
                    BaseReferences<_$FormaDatabase, $FocusSessionsTableTable,
                        FocusSessionRow>(db, table, e)
                  ))
              .toList(),
          prefetchHooksCallback: null,
        ));
}

typedef $$FocusSessionsTableTableProcessedTableManager = ProcessedTableManager<
    _$FormaDatabase,
    $FocusSessionsTableTable,
    FocusSessionRow,
    $$FocusSessionsTableTableFilterComposer,
    $$FocusSessionsTableTableOrderingComposer,
    $$FocusSessionsTableTableAnnotationComposer,
    $$FocusSessionsTableTableCreateCompanionBuilder,
    $$FocusSessionsTableTableUpdateCompanionBuilder,
    (
      FocusSessionRow,
      BaseReferences<_$FormaDatabase, $FocusSessionsTableTable, FocusSessionRow>
    ),
    FocusSessionRow,
    PrefetchHooks Function()>;
typedef $$SkippedHabitsTableTableCreateCompanionBuilder
    = SkippedHabitsTableCompanion Function({
  required String dateIso,
  required String habitId,
  Value<int> rowid,
});
typedef $$SkippedHabitsTableTableUpdateCompanionBuilder
    = SkippedHabitsTableCompanion Function({
  Value<String> dateIso,
  Value<String> habitId,
  Value<int> rowid,
});

class $$SkippedHabitsTableTableFilterComposer
    extends Composer<_$FormaDatabase, $SkippedHabitsTableTable> {
  $$SkippedHabitsTableTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get dateIso => $composableBuilder(
      column: $table.dateIso, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get habitId => $composableBuilder(
      column: $table.habitId, builder: (column) => ColumnFilters(column));
}

class $$SkippedHabitsTableTableOrderingComposer
    extends Composer<_$FormaDatabase, $SkippedHabitsTableTable> {
  $$SkippedHabitsTableTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get dateIso => $composableBuilder(
      column: $table.dateIso, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get habitId => $composableBuilder(
      column: $table.habitId, builder: (column) => ColumnOrderings(column));
}

class $$SkippedHabitsTableTableAnnotationComposer
    extends Composer<_$FormaDatabase, $SkippedHabitsTableTable> {
  $$SkippedHabitsTableTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get dateIso =>
      $composableBuilder(column: $table.dateIso, builder: (column) => column);

  GeneratedColumn<String> get habitId =>
      $composableBuilder(column: $table.habitId, builder: (column) => column);
}

class $$SkippedHabitsTableTableTableManager extends RootTableManager<
    _$FormaDatabase,
    $SkippedHabitsTableTable,
    SkippedHabitRow,
    $$SkippedHabitsTableTableFilterComposer,
    $$SkippedHabitsTableTableOrderingComposer,
    $$SkippedHabitsTableTableAnnotationComposer,
    $$SkippedHabitsTableTableCreateCompanionBuilder,
    $$SkippedHabitsTableTableUpdateCompanionBuilder,
    (
      SkippedHabitRow,
      BaseReferences<_$FormaDatabase, $SkippedHabitsTableTable, SkippedHabitRow>
    ),
    SkippedHabitRow,
    PrefetchHooks Function()> {
  $$SkippedHabitsTableTableTableManager(
      _$FormaDatabase db, $SkippedHabitsTableTable table)
      : super(TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$SkippedHabitsTableTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$SkippedHabitsTableTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$SkippedHabitsTableTableAnnotationComposer(
                  $db: db, $table: table),
          updateCompanionCallback: ({
            Value<String> dateIso = const Value.absent(),
            Value<String> habitId = const Value.absent(),
            Value<int> rowid = const Value.absent(),
          }) =>
              SkippedHabitsTableCompanion(
            dateIso: dateIso,
            habitId: habitId,
            rowid: rowid,
          ),
          createCompanionCallback: ({
            required String dateIso,
            required String habitId,
            Value<int> rowid = const Value.absent(),
          }) =>
              SkippedHabitsTableCompanion.insert(
            dateIso: dateIso,
            habitId: habitId,
            rowid: rowid,
          ),
          withReferenceMapper: (p0) => p0
              .map((e) => (
                    e.readTable<$SkippedHabitsTableTable, SkippedHabitRow>(
                        table),
                    BaseReferences<_$FormaDatabase, $SkippedHabitsTableTable,
                        SkippedHabitRow>(db, table, e)
                  ))
              .toList(),
          prefetchHooksCallback: null,
        ));
}

typedef $$SkippedHabitsTableTableProcessedTableManager = ProcessedTableManager<
    _$FormaDatabase,
    $SkippedHabitsTableTable,
    SkippedHabitRow,
    $$SkippedHabitsTableTableFilterComposer,
    $$SkippedHabitsTableTableOrderingComposer,
    $$SkippedHabitsTableTableAnnotationComposer,
    $$SkippedHabitsTableTableCreateCompanionBuilder,
    $$SkippedHabitsTableTableUpdateCompanionBuilder,
    (
      SkippedHabitRow,
      BaseReferences<_$FormaDatabase, $SkippedHabitsTableTable, SkippedHabitRow>
    ),
    SkippedHabitRow,
    PrefetchHooks Function()>;

class $FormaDatabaseManager {
  final _$FormaDatabase _db;
  $FormaDatabaseManager(this._db);
  $$HabitsTableTableTableManager get habitsTable =>
      $$HabitsTableTableTableManager(_db, _db.habitsTable);
  $$TimelineItemsTableTableTableManager get timelineItemsTable =>
      $$TimelineItemsTableTableTableManager(_db, _db.timelineItemsTable);
  $$HabitCompletionsTableTableTableManager get habitCompletionsTable =>
      $$HabitCompletionsTableTableTableManager(_db, _db.habitCompletionsTable);
  $$DailyReflectionsTableTableTableManager get dailyReflectionsTable =>
      $$DailyReflectionsTableTableTableManager(_db, _db.dailyReflectionsTable);
  $$FocusSessionsTableTableTableManager get focusSessionsTable =>
      $$FocusSessionsTableTableTableManager(_db, _db.focusSessionsTable);
  $$SkippedHabitsTableTableTableManager get skippedHabitsTable =>
      $$SkippedHabitsTableTableTableManager(_db, _db.skippedHabitsTable);
}
