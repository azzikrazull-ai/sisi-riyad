#!/usr/bin/env bash
# Build APK Sisi Riyad tanpa Gradle.
# Butuh: JDK 17 ($JAVA_HOME) dan Android SDK ($ANDROID_SDK_ROOT) berisi
#        platforms/android-34 + build-tools/34.0.0.
set -euo pipefail
cd "$(dirname "$0")"

: "${ANDROID_SDK_ROOT:=$HOME/android-sdk}"
: "${JAVA_HOME:=$HOME/tools/jdk}"
BT="$ANDROID_SDK_ROOT/build-tools/34.0.0"
PLATFORM="$ANDROID_SDK_ROOT/platforms/android-34/android.jar"
export PATH="$JAVA_HOME/bin:$BT:$PATH"
export JAVA_HOME

APP_NAME="sisi-riyad.apk"
OUT="build"

rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex" assets

# Tampilan aplikasi diambil dari index.html di root repo (satu sumber),
# lalu disesuaikan untuk APK: chat disimpan lewat penyimpanan Android.
cp ../index.html assets/index.html
python3 tools/patch_assets.py assets/index.html

# Ikon launcher PNG dibuat ulang tiap build (tanpa pustaka luar).
python3 tools/make_icons.py

echo "== aapt2 compile res =="
"$BT/aapt2" compile --dir res -o "$OUT/res.zip"

echo "== aapt2 link =="
"$BT/aapt2" link \
  -o "$OUT/base.apk" \
  -I "$PLATFORM" \
  --manifest AndroidManifest.xml \
  -R "$OUT/res.zip" \
  -A assets \
  --java "$OUT/gen" \
  --min-sdk-version 23 \
  --target-sdk-version 34 \
  --version-code 2 \
  --version-name 1.1

echo "== javac =="
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$PLATFORM" \
  -d "$OUT/classes" $(find src "$OUT/gen" -name '*.java')

echo "== d8 =="
"$BT/d8" --lib "$PLATFORM" --min-api 23 --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class')

cp "$OUT/base.apk" "$OUT/app-unsigned.apk"
(cd "$OUT/dex" && zip -q ../app-unsigned.apk classes.dex)

echo "== zipalign =="
"$BT/zipalign" -f -p 4 "$OUT/app-unsigned.apk" "$OUT/app-aligned.apk"

echo "== tanda tangan =="
if [ ! -f debug.keystore ]; then
  keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10950 \
    -dname "CN=Sisi Riyad, O=Sisi Riyad, C=ID"
fi
"$BT/apksigner" sign \
  --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
  --min-sdk-version 23 \
  --out "../$APP_NAME" "$OUT/app-aligned.apk"

"$BT/apksigner" verify --print-certs "../$APP_NAME" | head -4
ls -la "../$APP_NAME"
echo "OK: ../$APP_NAME"
