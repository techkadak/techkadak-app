#!/usr/bin/env bash
# Flutter release build ke liye android/ scaffolding: signing + applicationId + internet.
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
    compileSdk 36

    defaultConfig {
        applicationId "in.techkadak.app"
        minSdk 24
        targetSdk 36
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

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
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

python3 - <<'PY'
import os, re
p = "android/app/src/main/AndroidManifest.xml"
perm = '    <uses-permission android:name="android.permission.INTERNET" />\n'
if os.path.exists(p):
    s = open(p).read()
    if perm.strip() not in s:
        # manifest opening tag (<manifest ...>) ke BAAD insert karo — multiline safe
        s = re.sub(r'(<manifest[^>]*>)', r'\1\n' + perm, s, count=1)
        open(p, "w").write(s)
PY
echo "android patched"
