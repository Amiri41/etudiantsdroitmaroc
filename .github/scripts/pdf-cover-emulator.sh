#!/usr/bin/env bash
set -euo pipefail
pkg=com.etudiantsdroitmaroc.app
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard
adb shell am instrument -w -r -e class "${pkg}.PdfCoverSmokeTest" "$pkg.test/androidx.test.runner.AndroidJUnitRunner" | tee evidence/instrumentation.txt
adb exec-out run-as "$pkg" cat files/subject-covers.png > evidence/subject-covers.png
grep -F 'OK (1 test)' evidence/instrumentation.txt
