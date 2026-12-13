# Validation plan

Run `gradle :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintDebug`. Check the merged manifest and permission list with `aapt dump permissions`. The debug APK is disposable. Never use its signature for a public release.

## Device matrix

Test Android 8, 13 and 15+ including a physical HONOR running MagicOS. Record model, Android and MagicOS versions, charging state and power mode without serial numbers.

1. Launch offline in English, Spanish, Portuguese and Simplified Chinese. Check large fonts, rotation, TalkBack, contrast, navigation bars and app settings return. Check notification state against system settings. There is no notification request or background service notification.
2. Run the pulse in foreground for one minute. Expect up to 12 distinct windows. Cancel halfway, rotate and restart. Lock for 90 seconds and reopen. A suspended process may finish late. A killed process should show interrupted on return.
3. Schedule the job and leave the app. Check pending state before 15 minutes. Reopen after execution and record delay in ms. Cancel another job. Reboot during a pending job and verify interruption. The job does not survive reboot.
4. Repeat each scenario three times on battery with identical conditions, changing only battery saver. Do not infer another app's delivery rate. Verify clear resets results after both tests stop.
5. Test a clean install of the signed APK and compare the certificate with the offline backup. Never uninstall a user's installed copy without consent.
