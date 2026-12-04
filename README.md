# Phone Vibrator

A simple Android app that vibrates your phone, with easy controls for strength, pattern and a timer.

- **Strength**: a slider from 5% to 100%, plus Low / Medium / High / Max quick picks.
- **Patterns**: Steady, Pulse, Heartbeat, Waves, Rapid and SOS.
- **Timer**: no limit, or 1, 5, 10, 15, 30 or 60 minutes.
- Keeps vibrating with the screen off or the app in the background. An ongoing notification has a Stop button.
- Light, Dark and "Same as phone" themes.

Kotlin, Jetpack Compose and Material 3. Android 8.0+ (minSdk 26), targeting SDK 37, compiled against SDK 37.2.

## Build

```bash
./gradlew assembleDebug
```

```bash
./gradlew testDebugUnitTest
```

## Releasing

Releases are automatic. To publish a new one, raise `versionName` (and `versionCode`) in `app/build.gradle.kts` and push to `main`. The [Release workflow](.github/workflows/release.yml) then:

1. Skips, if that version already has a release.
2. Runs the unit tests and builds the release APK, signed with your key.
3. Creates the `v<version>` tag and a GitHub release with the APK attached.

You can also run it by hand: **Actions → Release → Run workflow**.

It needs four repository secrets (**Settings → Secrets and variables → Actions**):

| Secret | Value |
| --- | --- |
| `KEYSTORE_BASE64` | The keystore file, base64-encoded: `base64 -w0 phone-vibrator-release.jks` |
| `KEYSTORE_PASSWORD` | `storePassword` from `keystore.properties` |
| `KEY_ALIAS` | `keyAlias` from `keystore.properties` |
| `KEY_PASSWORD` | `keyPassword` from `keystore.properties` |

For a signed build on your own computer, put `keystore.properties` and the keystore in the project's root folder (git ignores both) and run `./gradlew assembleRelease`.

## Project layout

```
app/src/main/java/com/sapremdonda/phonevibrator/
├── domain/        Pure Kotlin: patterns, strength, timer maths (unit tested)
├── vibration/     Vibrator access, foreground service, start/stop
├── data/          Saved settings (DataStore)
└── ui/
    ├── theme/Theme.kt            All colours, shape, spacing and type
    ├── components/Components.kt  Buttons, cards, chips, settings rows, tab bar
    ├── components/Sheets.kt      AppSheet, SheetDialog, ConfirmSheet
    ├── vibrate/                  Vibrate screen
    └── settings/                 Settings screen
```

## Notes on vibration

- The app calls the `Vibrator` directly (`VibratorManager.defaultVibrator` on Android 12+). It doesn't use Compose `HapticFeedback` or predefined effects like `EFFECT_CLICK`. Many motors can't play those, and some phones mute them when touch feedback is off.
- Every vibration is tagged with **alarm** usage (`VibrationAttributes` on Android 13+, `AudioAttributes` before). Without that, some phones (vivo) treat it as touch feedback and silence it. Alarm usage also keeps it buzzing after the screen turns off.
- Patterns use `VibrationEffect.createWaveform` with amplitudes when the motor supports them, and plain on/off timings when it doesn't.

## Brand colours

Black and white. In light mode the primary colour is black and the secondary is white. Dark mode swaps them, so the brand stays visible on the black background. Red, green and orange are used only where they mean something.

To change them, edit `LightAppColors` and `DarkAppColors` in `ui/theme/Theme.kt`, and `brand_primary` in `res/values/colors.xml`. The XML colour is only for the launcher icon and notification.

## Licences

Nunito is by the Nunito Project Authors, under the SIL Open Font License ([licenses/Nunito-OFL.txt](licenses/Nunito-OFL.txt)).
