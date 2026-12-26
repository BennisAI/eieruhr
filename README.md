# Eieruhr

Offline Android 8+ app. Use the same pan, water level, number of cold eggs and burner setting for repeat cooks. Tap **Wasser kocht** on the first cook. **Aufheizzeit zurücksetzen** clears only the boil time after confirmation. The next cook measures again. The countdown on repeat cooks includes heating. Feedback adjusts that size and yolk by 15 seconds per cook, up to two minutes either way.

Times are unvalidated estimates. The initial model subtracts 48% of the heating time from the simmer estimate with a 30-second minimum. No temperature sensing. Storage stays on the device. Clearing app data resets it. Force-stop, reboot, clock changes and system power restrictions can interrupt timing or alerts.

A foreground service loops the phone’s default alarm sound on the alarm stream. It stops on **Alarm aus** in the app or notification. Opening the app does not acknowledge the alarm. If notifications are denied, stop in the app. Ringer silence is separate from alarm volume. Do Not Disturb can block alarms. The volume keys in Eieruhr control alarm volume.

## Build and check

On Linux with JDK 21, aapt, dalvik-exchange, zipalign and apksigner, set ANDROID_JAR to an Android 35 platform jar and run `./build.sh`. For older aapt versions that cannot read Android 35 resources, also set RESOURCE_JAR to an Android 30 platform jar. Output is a debug-signed `build/EggTimer.apk`. Keep the local debug key for upgrades.

Run `node test.cjs` with Playwright and its Chromium installed. CHROMIUM optionally selects a browser executable. On a device, test the notification grant and denial paths, check cancellation, rotate, and try large fonts with TalkBack. Test silent ringer with alarm volume up and Do Not Disturb off. Lock during a countdown, wait past 60 seconds and open the alert. Verify continued sound until **Alarm aus**. Repeat using the notification action, then check feedback on return.
