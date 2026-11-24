# TODO

## 1. Exact alarm permission (bug, highest priority)

On Android 14+ `SCHEDULE_EXACT_ALARM` is denied by default for apps with targetSdk >= 33 (ours is 37).
`GrayscaleSwitchRepositoryImpl.setupAlarm` swallows the `SecurityException`, so the gray force timer
most likely never fires on a fresh install. Not verified on a device yet.

Decision: keep `SCHEDULE_EXACT_ALARM` (Google Play allows `USE_EXACT_ALARM` only for alarm/timer/calendar apps).

- [ ] Check `AlarmManager.canScheduleExactAlarms()`.
- [ ] If not granted, show a block on the settings screen with a button that opens
      `Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM`.
- [ ] Re-check the permission on resume (`SettingsEvent.Resumed`).
- [ ] Don't silently swallow `SecurityException`: block or warn when gray force is enabled without the permission.
- [ ] Optional: add `adb shell appops set machine7y.grayforce SCHEDULE_EXACT_ALARM allow` to the ADB instructions.

## 2. SOLID

- [ ] SRP: `GrayscaleSwitchRepositoryImpl` switches grayscale, schedules the alarm and refreshes the tile.
      Extract alarm scheduling (`AlarmScheduler` interface + impl), move the tile refresh to the callers
      and drop the `shouldUpdateMainTileService` flag.
- [ ] SRP: `AlertReceiver` checks `isGrayscaleEnabled()` and `grayForceEnabledFlow()` itself, duplicating
      the rules from `launchAlarmIfNeeded`. Move them into the repository (e.g. `enableGrayscaleOnAlarm()`)
      and leave a single call in the receiver.
- [x] SRP (minor): `IntUtils.kt` mixes the slider scale (`scaleValue`/`unscaleValue`) and duration formatting.
      (Already resolved: the scale moved to `DelayScale.kt`.)
- [x] ISP: `DeviceSettingsRepository.enableGrayscale()` is used only inside `switch()`.
      Remove it from the interface, make it private in the implementation.
- Known compromises, not planned now: `presentation` depends on `data` interfaces (no domain layer);
  `data` imports `AlertReceiver` and `MainTileService` from the root package.

## 3. Code style

Fixes:
- [x] Missing trailing commas: `DebouncedIconButton.kt:39`, three `modifier = Modifier...` chains in
      `SettingsScreen.kt` (`.size(...)`, `.align(...)`), `ShadowModifier.kt:20-23`, `ClipboardUtils.kt:15-16`,
      `RepositoryModule.bindDeviceSecureSettingsRepository`.
- [x] Magic numbers: `60f` in `IntUtils.kt:11,16` (already gone); `1`/`0`/`-1` in `DeviceSettingsRepositoryImpl`.
- [x] `DEBOUNCE` -> `DEBOUNCE_MILLIS` (`DebouncedIconButton.kt:14`).
- [x] `val h` -> `heightPx` (`ShadowModifier.kt:15`).
- [x] Names: `setGrayForceEnable(isEnable)` / `DEFAULT_GRAY_FORCE_ENABLE` -> `...Enabled`;
      `switch()` -> `toggleGrayscale()`; `SECOND_IN_HOUR` / `SECOND_IN_MINUTE` -> `SECONDS_...`.
- [ ] `// no operation` in `setupAlarm` catch: explain why (or remove together with item 1).
- [x] Minor: `InstallationInstructionsPreview` is public while `SettingsScreenPreview` is private;
      missing space before `:` in `class App: Application()` and `): DeviceSettingsRepository`.
