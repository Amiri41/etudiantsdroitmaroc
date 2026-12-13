#!/bin/sh
# فحص بصري لكارت فيد المنتدى (fixtures فقط): كيبني APK ديال الفحص، كيشغلو فالـemulator، وكيجبد الصور.
# ما كيديرش تسجيل دخول، ما كيقراش Firestore، ما كيطلبش إعلانات، وما كيبدلش حتى إذن.
set -e
gradle :app:connectedDebugAndroidTest --stacktrace
rm -rf ui-card-shots
adb pull /sdcard/Android/data/com.etudiantsdroitmaroc.app/files/shots ui-card-shots || true
ls -l ui-card-shots || true
