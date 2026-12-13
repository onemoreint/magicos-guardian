# MagicOS Guardian 🛡️

**Open-source Android diagnostics for HONOR MagicOS and other Android devices.**

MagicOS Guardian measures how reliably your phone performs background work. It helps you inspect notification permission, battery optimization and background scheduling, then compare results before and after adjusting your device settings.

> [!IMPORTANT]
> This is an independent community project, **not affiliated with HONOR**. Android restricts third-party apps from controlling other apps' background process policies. Guardian provides diagnostics and guided access to settings, not magical fixes.

## Features (MVP)

- Native Android UI, Kotlin + Jetpack Compose, dark theme.
- Local diagnostic for notification and battery optimization status.
- Run a foreground-service sampling benchmark, with explicit notification and user controls.
- View expected vs. executed samples and local previous results.
- Open appropriate Android settings for corrective action.
- No account, no analytics, no network permission.

## Build

Requires JDK 17 and Android SDK 35. From Android Studio, open this repository and run `app`. From the command line with Gradle installed, run `gradle :app:assembleDebug`. CI builds a debug APK automatically on pushes to `main`.

## Inspiration and attribution

Inspired by the problem space and benchmark methodology of [DontKillMyApp](https://github.com/urbandroid-team/dontkillmy-app) (Apache-2.0). The Guardian MVP uses original code; no DontKillMyApp source files are copied. Their benchmark includes foreground services, wake locks and scheduled alarms; our MVP intentionally uses a smaller scope for transparent local sampling.

## Privacy

Measurements are stored locally in private app preferences. No telemetry, tracking, ads, registration or internet permission.

## License

Apache License 2.0. See [LICENSE](LICENSE).
