#!/usr/bin/env bash
# Flutter release build ke liye android/ scaffolding bent: signing + applicationId + internet.
set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
APP_GRADLE="android/app/build.gradle"
cat > "$APP_GRADLE" <<'GRADLE'
plugins {
    id "com.android.application"
    id "kotlin-android"
    id "dev.flutter.flutter-gradle-plugin"
}

def ksPath = System.getenv("TK_KEYSTORE_PATH")
def hasSigning = ksPath != null && new File(ksPath).exists()

android {
    namespace "in.techkadak.tech_kadak_flutter"
    compileSdk 34

    defaultConfig {
        applicationId "in.techkadak.app"
        minSdk 24
        targetSdk 34
        versionCode flutter.versionCode
        versionName flutter.versionName
    }

    signingConfigs {
        if (hasSigning) {
            release {
                storeFile file(ksPath)
                storePassword System.getenv("TK_KEYSTORE_PASSWORD")
                keyAlias System.getenv("TK_KEY_ALIAS")
                keyPassword System.getenv("TK_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfig hasSigning ? signingConfigs.release : null
        }
    }
}

flutter {
    source "../.."
}
GRADLE

MANIFEST="android/app/src/main/AndroidManifest.xml"
if [ -f "$MANIFEST" ] && ! grep -q "uses-permission android:name=\"android.permission.INTERNET\"" "$MANIFEST"; then
  sed -i 's|<manifest |<manifest \n    <uses-permission android:name="android.permission.INTERNET" />|' "$MANIFEST"
fi
echo "android patched"
