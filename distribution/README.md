# Distribution candidates

Package com.onemoreint.magicosguardian · minSdk 26 · Apache-2.0 · José Lugo.

These are drafts. Never submit the one-time .preview package. Check https://izzyondroid.org/docs/general/AppInclusionPolicy/ before submission. Publish and verify the signed release before requesting inclusion. Capture screenshots from a real build without personal data for fastlane/metadata/android/<locale>/images/phoneScreenshots.

## F-Droid

Copy the YAML into metadata/ in a checkout of fdroiddata. Replace the tag with the immutable release commit after checking it, inspect Gradle detection and use Gradle 8.9. Run fdroid lint, fdroid scanner and fdroid build -v -l for this package with an isolated build environment. Confirm dependency licensing and submit a merge request or request for packaging. Do not assume the F-Droid signing certificate matches upstream.

## IzzyOnDroid

Submit to the app request tracker linked from https://izzyondroid.org/contact/ after verifying the permanent APK asset, license, metadata, scanner findings, size and certificate. Include the following text with the actual release link and SHA-256 certificate fingerprint.

> MagicOS Guardian is an independent offline diagnostic for Android 8+ by José Lugo. It samples its own process and measures Android scheduling delays without root, ads or trackers. Package com.onemoreint.magicosguardian. Source and localized metadata at https://github.com/onemoreint/magicos-guardian. Apache-2.0.

Both catalogs decide acceptance independently.
