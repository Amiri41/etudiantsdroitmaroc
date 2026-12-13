#!/bin/sh
# فحص بصري لكارت فيد المنتدى (fixtures فقط): كيبني APK ديال الفحص، كيشغلو فالـemulator، وكيجبد الصور.
# ما كيديرش تسجيل دخول، ما كيقراش Firestore، ما كيطلبش إعلانات، وما كيبدلش حتى إذن.
# كنشغلو بـam instrument يدوياً حيت gradle connectedDebugAndroidTest كيحيد التطبيق من الـemulator من بعد التشغيل،
# وبلا التطبيق ما نقدرش نجبد الصور من files/shots.
set -u
PKG=com.etudiantsdroitmaroc.app
RUNNER=$PKG.test/androidx.test.runner.AndroidJUnitRunner
status=0
gradle :app:assembleDebug :app:assembleDebugAndroidTest --stacktrace || status=$?
if [ "$status" -ne 0 ]; then
  echo "::error::assemble failed"
  exit $status
fi
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
OUT=$(adb shell am instrument -w -e class com.etudiantsdroitmaroc.app.PostCardRenderTest "$RUNNER" 2>&1)
echo "$OUT"
case "$OUT" in
  *"FAILURES!!!"*|*"Process crashed"*|*"Error:"*) status=1 ;;
esac
rm -rf ui-card-shots
mkdir -p ui-card-shots
echo "--- files/shots:"
adb shell run-as "$PKG" ls -l files/shots 2>&1 || true
for n in light_text_only light_with_image light_long_rtl_title dark_text_only dark_with_image; do
  adb exec-out run-as "$PKG" cat "files/shots/$n.png" > "ui-card-shots/$n.png" 2>/dev/null || true
done
echo "--- pulled:"
ls -l ui-card-shots || true
file ui-card-shots/*.png 2>/dev/null || true
if ! file ui-card-shots/*.png 2>/dev/null | grep -q "PNG image"; then
  echo "::error::no PNG screenshots were produced"
  status=1
fi
exit $status
