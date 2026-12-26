#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
sdk=${ANDROID_JAR:-${ANDROID_HOME:-/opt/android-sdk}/platforms/android-35/android.jar}
test -f "$sdk" || { echo "Set ANDROID_JAR to an Android 35 platform jar"; exit 1; }
mkdir -p build
out=$(mktemp -d build/run.XXXXXXXX)
mkdir "$out/classes"
aapt package -f -M AndroidManifest.xml -S res -A web -I "${RESOURCE_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}" -J "$out" -F "$out/app.apk"
javac -source 8 -target 8 -bootclasspath "$sdk" -d "$out/classes" src/*.java "$out/R.java"
dalvik-exchange --dex --output="$out/classes.dex" "$out/classes"
(cd "$out" && aapt add app.apk classes.dex)
zipalign -f 4 "$out/app.apk" "$out/aligned.apk"
if ! test -f build/debug.jks; then
 keytool -genkeypair -keystore build/debug.jks -storepass android -keypass android -alias androiddebugkey -keyalg RSA -validity 3650 -dname CN=AndroidDebug
fi
apksigner sign --ks build/debug.jks --ks-pass pass:android --out build/EggTimer.apk "$out/aligned.apk"
apksigner verify --verbose build/EggTimer.apk
