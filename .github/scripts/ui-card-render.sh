#!/bin/sh
# فحص بصري لكارت فيد المنتدى (fixtures فقط): كيبني APK ديال الفحص، كيشغلو فالـemulator، وكيجبد الصور.
# ما كيديرش تسجيل دخول، ما كيقراش Firestore، ما كيطلبش إعلانات، وما كيبدلش حتى إذن.
set -u
PKG=com.etudiantsdroitmaroc.app
status=0
gradle :app:connectedDebugAndroidTest --stacktrace || status=$?
rm -rf ui-card-shots
mkdir -p ui-card-shots
echo "--- installed packages matching etudiant:"
adb shell pm list packages 2>&1 | grep -i etudiant || true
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
