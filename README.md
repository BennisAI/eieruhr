# Eieruhr

Offline Android 8+ app. Use the same pan, water level, number of cold eggs and burner setting for repeat cooks. Tap **Wasser kocht** on the first cook. **Aufheizzeit neu messen** replaces the stored time at the next boil. The countdown on repeat cooks includes heating. Feedback adjusts that size and yolk by 15 seconds per cook, up to two minutes either way.

Times are unvalidated estimates. The initial model subtracts a quarter of the heating time from the simmer estimate with a 30-second minimum. No temperature sensing. Storage stays on the device. Clearing app data resets it. Force-stop, reboot, clock changes, muted alarms or disabled notifications can interrupt timing or alerts.

## Build and check

On Linux with JDK 21, aapt, android-sdk-platform-23 (resource symbols), dalvik-exchange, zipalign and apksigner, set ANDROID_JAR to an Android 35 platform jar and run `./build.sh`. Output is a debug-signed `build/EggTimer.apk`. Keep the local debug key for upgrades.

Run `node test.cjs` with Playwright and its Chromium installed. CHROMIUM optionally selects a browser executable. On a device, test the notification grant and denial paths, lock the screen during a countdown, reopen from the alert, check cancellation, rotate, and try large fonts with TalkBack.
