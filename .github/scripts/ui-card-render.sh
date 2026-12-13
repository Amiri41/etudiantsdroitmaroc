#!/bin/sh
# فحص بصري لكارت فيد المنتدى (fixtures فقط): كيبني APK ديال الفحص، كيشغلو فالـemulator، وكيجبد الصور.
# ما كيديرش تسجيل دخول، ما كيقراش Firestore، ما كيطلبش إعلانات، وما كيبدلش حتى إذن.
set -u
status=0
gradle :app:connectedDebugAndroidTest --stacktrace || status=$?
rm -rf ui-card-shots
mkdir -p ui-card-shots
PKG=$(adb shell pm list packages | tr -d '\r' | grep etudiantsdroitmaroc | sed 's/^package://' | head -1)
echo "package: $PKG"
adb shell run-as "$PKG" ls -l files/shots || true
for n in light_text_only light_with_image light_long_rtl_title dark_text_only dark_with_image; do
  adb exec-out run-as "$PKG" cat "files/shots/$n.png" > "ui-card-shots/$n.png" || true
done
ls -l ui-card-shots || true
file ui-card-shots/*.png 2>/dev/null || true
exit $status
