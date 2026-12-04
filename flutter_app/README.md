# Forma Sanctuary (Flutter Edition)

Clean Architecture Flutter port of **Forma Sanctuary** using **Riverpod**, **Drift (SQLite)**, and **GoRouter** targeting Android (`com.forma.app`).

## Architecture

- `lib/core/`: Design system (5 light/dark palettes, `Plus Jakarta Sans` typography, `FormaMotion` spring curves, Bauhaus `FormaEmblem` custom painter, curated Material Rounded icons), acoustic soundscape engine (`assets/audio/*.ogg`), zero-knowledge AES-256-GCM vault (`CryptoVaultManager`), NLP habit parser, biometrics (`local_auth`), and local notifications.
- `lib/domain/`: Immutable entities (`Habit`, `TimelineItem`, `HabitCompletion`, `DailyReflection`, `HabitTemplate` with 19 curated blueprints, `HabitCircle`), repository interfaces, and analytics/streak/timeline use cases.
- `lib/data/`: Drift SQLite database (`FormaDatabase` with 10 tables) and repository implementations (`DriftHabitRepository`, `DriftTimelineRepository`, `LocalUserPreferencesRepository`, `GeminiAiPlannerRepository`, etc.).
- `lib/presentation/`: Today flow dashboard, Routines & Blueprints library, Focus Timer & Pomodoro Clock, Stats & Rhythm heatmaps, Mindfulness sheets, Soundscape player, AI Flow Architect, Inbox, Circles, Onboarding, Lock screen, and Settings.

## Setup & Verification

Because the Flutter SDK was not installed on this workstation when the project was generated, run these commands once Flutter SDK (`>=3.24` / Dart `^3.5.0`) is on your `PATH`:

```powershell
cd flutter_app
flutter pub get
dart run build_runner build --delete-conflicting-outputs
flutter analyze
flutter test
flutter build apk --debug
```
