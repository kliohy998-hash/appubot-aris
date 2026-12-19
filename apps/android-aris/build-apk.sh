#!/usr/bin/env bash
# Constroi o APK do Aris sem Gradle: aapt2 (recursos/manifesto) + javac + d8 + zipalign + apksigner.
# Uso local ou no GitHub Actions (ver .github/workflows/aris-android.yml na raiz deste fork).
set -eu
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
for cand in /usr/local/lib/android/sdk "$HOME/Android/Sdk" "$HOME/android-sdk"; do
  if [ -z "$SDK" ] || [ ! -d "$SDK/platforms" ]; then
    if [ -d "$cand/platforms" ]; then SDK="$cand"; fi
  fi
done
if [ -z "$SDK" ] || [ ! -d "$SDK/platforms" ]; then
  echo "Android SDK nao encontrado (defina ANDROID_HOME)." >&2; exit 1
fi
PLATFORM_JAR=$(ls -d "$SDK"/platforms/android-*/android.jar 2>/dev/null | sort -V | tail -1)
BUILD_TOOLS=""
for d in $(ls -d "$SDK"/build-tools/*/ 2>/dev/null | sort -V -r); do
  if [ -x "$d/aapt2" ] && [ -x "$d/d8" ] && [ -x "$d/apksigner" ] && [ -x "$d/zipalign" ]; then BUILD_TOOLS="$d"; break; fi
done
if [ -z "$PLATFORM_JAR" ] || [ -z "$BUILD_TOOLS" ]; then
  echo "SDK incompleto: platforms/build-tools com aapt2, d8, apksigner e zipalign sao necessarios." >&2; exit 1
fi
echo "SDK=$SDK"
echo "Plataforma=$PLATFORM_JAR"
echo "Build-tools=$BUILD_TOOLS"

B=build
rm -rf "$B"
mkdir -p "$B/classes" "$B/dex" "$B/stage/lib/arm64-v8a" out

"$BUILD_TOOLS/aapt2" compile --dir res -o "$B/res.zip"
"$BUILD_TOOLS/aapt2" link -o "$B/app-base.apk" \
  -I "$PLATFORM_JAR" \
  --manifest AndroidManifest.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 1 --version-name 1.0.0 \
  --auto-add-overlay "$B/res.zip"

# Java 8 (sem lambdas no codigo) para o d8 aceitar sem desugar extra.
find src -name '*.java' > "$B/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -cp "$PLATFORM_JAR" -d "$B/classes" @"$B/sources.txt"
"$BUILD_TOOLS/d8" --lib "$PLATFORM_JAR" --release --output "$B/dex" $(find "$B/classes" -name '*.class')

# Biblioteca nativa arm64 minima (funcao JNI da tela Sobre).
NATIVE_OK=""
if command -v aarch64-linux-gnu-gcc >/dev/null 2>&1; then
  aarch64-linux-gnu-gcc -shared -fPIC -nostdlib -Wl,-soname,libarisnative.so \
    -o "$B/stage/lib/arm64-v8a/libarisnative.so" native/aris_native.c && NATIVE_OK=1
elif command -v clang >/dev/null 2>&1; then
  clang --target=aarch64-linux-android26 -shared -fPIC -nostdlib -Wl,-soname,libarisnative.so \
    -o "$B/stage/lib/arm64-v8a/libarisnative.so" native/aris_native.c && NATIVE_OK=1 || true
fi
if [ -z "$NATIVE_OK" ]; then
  echo "AVISO: compilador cruzado arm64 nao encontrado; APK sai sem a .so nativa." >&2
  rm -rf "$B/stage/lib"
else
  echo "Biblioteca nativa:"; ls -l "$B/stage/lib/arm64-v8a/"
fi

MERGED_ABS="$(pwd)/$B/merged.apk"
cp "$B/app-base.apk" "$B/merged.apk"
zip -q -j "$B/merged.apk" "$B/dex/classes.dex"
if [ -n "$NATIVE_OK" ]; then
  ( cd "$B/stage" && zip -q "$MERGED_ABS" lib/arm64-v8a/libarisnative.so )
fi

"$BUILD_TOOLS/zipalign" -f 4 "$B/merged.apk" "$B/app-aligned.apk"

KS="$B/debug.keystore"
if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -storepass android -alias androiddebugkey -keypass android \
    -dname "CN=Android Debug,O=Android,C=US" -keyalg RSA -keysize 2048 -validity 10000 >/dev/null 2>&1
fi
"$BUILD_TOOLS/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android \
  --out out/Aris-1.0.0-arm64.apk "$B/app-aligned.apk"
"$BUILD_TOOLS/apksigner" verify --verbose out/Aris-1.0.0-arm64.apk

{
  echo "== aapt dump badging =="
  "$BUILD_TOOLS/aapt" dump badging out/Aris-1.0.0-arm64.apk || "$BUILD_TOOLS/aapt2" dump badging out/Aris-1.0.0-arm64.apk
  echo "== conteudo =="
  unzip -l out/Aris-1.0.0-arm64.apk
  echo "== sha256 =="
  sha256sum out/Aris-1.0.0-arm64.apk
} | tee "$B/validation.txt"

echo "APK pronto: apps/android-aris/out/Aris-1.0.0-arm64.apk"
