# Eieruhr

Offline Android 8+ app. Use the same pan, water level, number of cold eggs and burner setting for repeat cooks. Tap **Wasser kocht** on the first cook. **Aufheizzeit zurücksetzen** clears only the boil time after confirmation. The next cook measures again. The countdown on repeat cooks includes heating. Feedback adjusts that size and yolk by 15 seconds per cook, up to two minutes either way.

For fridge-cold eggs, start timing the preset at a rolling boil. The full measured warm-up is added on repeat cooks. No temperature sensing. Storage stays on the device. Clearing app data resets it. Force-stop, reboot, clock changes and system power restrictions can interrupt timing or alerts.

A foreground service loops the phone’s default alarm sound on the alarm stream. It stops on **Alarm aus** in the app or notification. Opening the app does not acknowledge the alarm. If notifications are denied, stop in the app. Ringer silence is separate from alarm volume. Do Not Disturb can block alarms. The volume keys in Eieruhr control alarm volume.

## Timing estimates

[St. Ewe](https://steweeggs.com/recipe/the-perfect-soft-boiled-egg-recipe-with-st-ewe-eggs/) gives M and L soft timings of 3 and 4 minutes from a rolling boil, plus 30 seconds from the fridge. We use 3:30 for M and estimate 30 seconds per adjacent size across all three settings. That gives 4:00 for L soft and 4:30 for XL soft. A 6:00 warm-up gives 10:00 total for L soft before feedback. [British Lion](https://www.egginfo.co.uk/recipes/how-boil-egg) gives 5 and 8 minutes for medium and hard results with a large egg started in cold water. We add the same 30 seconds for refrigeration, also suggested by the [British Dietetic Association](https://www.bda.uk.com/resource/perfect-boiled-eggs.html). The [preset table](web/index.html) is a starting point for feedback, untested in our kitchen.

## Build and check

On Linux with JDK 21, aapt, dalvik-exchange, zipalign and apksigner, set ANDROID_JAR to an Android 35 platform jar and run `./build.sh`. For older aapt versions that cannot read Android 35 resources, also set RESOURCE_JAR to an Android 30 platform jar. Output is a debug-signed `build/EggTimer.apk`. Keep the local debug key for upgrades.

Run `node test.cjs` with Playwright and its Chromium installed. CHROMIUM optionally selects a browser executable. On a device, test the notification grant and denial paths, check cancellation, rotate, and try large fonts with TalkBack. Test silent ringer with alarm volume up and Do Not Disturb off. Lock during a countdown, wait past 60 seconds and open the alert. Verify continued sound until **Alarm aus**. Repeat using the notification action, then check feedback on return.
