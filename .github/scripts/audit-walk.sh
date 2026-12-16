#!/usr/bin/env bash
# جولة فحص الزائر على المحاكي: صورة + XML فكل خطوة، وفيديو مستمر ديال الجولة.
# كيتنادى من .github/workflows/audit.yml. ما كيبدلش لا فرع لا Play: غير كيصوّر.
set +e

PKG=com.etudiantsdroitmaroc.app
APK=app/build/outputs/apk/debug/app-debug.apk

mkdir -p ui-shots ui-video
: > ui-video/timeline.txt
T0=$(date +%s)

cat > /tmp/pick.py <<'PY'
import re, sys, io
xml = io.open('/tmp/ui.xml', encoding='utf-8', errors='ignore').read()
mode = sys.argv[1]
want = sys.argv[2] if len(sys.argv) > 2 else ''
nth = int(sys.argv[3]) if len(sys.argv) > 3 else 0
nodes = []
for m in re.finditer(r'<node[^>]*>', xml):
    tag = m.group(0)
    t = re.search(r'text="([^"]*)"', tag)
    i = re.search(r'resource-id="([^"]*)"', tag)
    b = re.search(r'bounds="\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]"', tag)
    if not b:
        continue
    text = t.group(1) if t else ''
    rid = i.group(1) if i else ''
    x1, y1, x2, y2 = map(int, b.groups())
    nodes.append((text, rid, x1, y1, x2, y2))

def hit(n):
    text, rid = n[0], n[1]
    if mode == 'text':
        return text.strip() == want
    if mode == 'textsub':
        return want in text
    if mode == 'id':
        return rid.endswith(want)
    return False

hits = [n for n in nodes if hit(n) and n[4] > n[2] and n[5] > n[3]]
if hits:
    n = hits[min(nth, len(hits) - 1)]
    print((n[2] + n[4]) // 2, (n[3] + n[5]) // 2)
PY

shot() { adb exec-out screencap -p > "ui-shots/$1.png"; }
dump() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  adb shell cat /sdcard/ui.xml > "ui-shots/$1.xml" 2>/dev/null
  cp "ui-shots/$1.xml" /tmp/ui.xml 2>/dev/null
}
mark() { echo "$(( $(date +%s) - T0 )) $1" >> ui-video/timeline.txt; }
step() { mark "$1"; sleep 1; dump "$1"; shot "$1"; echo "STEP $1"; }
probe() { dump tmp_probe; }
tapw() { # mode value label
  probe
  local c
  c=$(python3 /tmp/pick.py "$1" "$2" 2>/dev/null)
  if [ -n "$c" ]; then adb shell input tap $c; echo "TAP ok [$1:$2] -> $c"; else echo "TAP MISS [$1:$2]"; fi
}
has() { probe; python3 /tmp/pick.py "$1" "$2" 2>/dev/null | grep -q .; }
back() { adb shell input keyevent KEYCODE_BACK; sleep 2; }

# كيتأكد بلي التطبيق فالمقدمة، وإلا كيرجع يحلو (الزائر محفوظ، فكيدخل ديريكت للرئيسية)
resumed() { adb shell dumpsys activity activities | grep -m1 -E "ResumedActivity|mResumedActivity" | tr -d '\r'; }
ensure_app() {
  if ! resumed | grep -q "$PKG"; then
    echo "APP NOT IN FOREGROUND -> relaunch"
    adb shell am start -W -n "$PKG/.ui.SplashActivity"
    sleep 9
  fi
}


# ---------- الفيديو: تسجيل مستمر فـ قطع 170 ثانية ----------
REC_ON=/tmp/rec.on
touch "$REC_ON"
(
  n=1
  while [ -f "$REC_ON" ]; do
    adb shell screenrecord --size 720x1560 --bit-rate 4000000 --time-limit 170 "/sdcard/vid_$n.mp4"
    n=$((n+1))
  done
) &
REC_PID=$!

adb wait-for-device
adb install -r "$APK" || adb install -r -t "$APK"
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb shell settings put system screen_off_timeout 1800000
adb shell svc power stayon true
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard
adb shell am force-stop com.google.android.apps.nexuslauncher
sleep 2

echo "=== 1. splash + onboarding ==="
# pm clear كيمسح الإذن، فكنعطيوه من بعدو باش ديالوغ الإشعارات ما يغطيش الرئيسية
adb shell pm clear "$PKG"
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS
adb shell am start -W -n "$PKG/.ui.SplashActivity"
sleep 9
step 01_splash
sleep 3
step 02_onboarding_1
tapw text "التالي" onb_next_1
sleep 2
step 03_onboarding_2
tapw text "التالي" onb_next_2
sleep 2
step 04_onboarding_3
tapw text "متابعة" onb_continue
sleep 3
step 05_login

echo "=== 2. guest entry ==="
tapw id "btnGuest" guest_button
sleep 7
step 06_home_guest

echo "=== 3. promo card ==="
if has id "btnPromoClose"; then
  step 07_promo_card
  tapw id "btnPromoClose" promo_close
  sleep 2
  step 08_promo_dismissed
else
  step 07_promo_missing
fi

echo "=== 4. القانون الخاص: فصول -> مسالك -> مواد -> ملفات -> PDF ==="
tapw text "القانون الخاص" home_private
sleep 4
step 09_chapters_private
tapw textsub "الفصل 5" chapter_s5
sleep 4
step 10_parcours_private
tapw id "tvNavTitle" parcours_first
sleep 4
step 11_subjects_in_parcours
tapw id "tvNavTitle" subject_first
sleep 5
step 12_pdf_list
tapw id "tvPdfTitle" pdf_first
sleep 8
step 13_pdf_viewer
adb shell input tap 540 1200
sleep 2
step 14_pdf_viewer_toolbar
back
sleep 3
step 15_back_from_pdf
back
sleep 2
step 16_back_to_subjects
back
sleep 2
step 17_back_to_parcours
back
sleep 2
step 18_back_to_chapters
back
sleep 3
step 19_back_to_home

echo "=== 5. القانون العام ==="
tapw text "القانون العام" home_public
sleep 4
step 20_chapters_public
tapw textsub "الفصل 5" public_chapter_s5
sleep 4
step 21_parcours_public
tapw id "tvNavTitle" public_parcours_first
sleep 4
step 22_subjects_public
tapw id "tvNavTitle" public_subject_first
sleep 5
step 23_pdf_list_public
back; back; back
sleep 3
ensure_app
step 24_home_again

echo "=== 6. الفيديوهات ==="
ensure_app
tapw text "الفيديوهات" home_videos
sleep 5
step 25_videos_home
tapw text "فيديوهات القانون الخاص" videos_private
sleep 5
step 26_video_chapters
tapw textsub "S5" video_chapter_s5
sleep 6
step 27_video_parcours
tapw id "tvNavTitle" video_parcours_first
sleep 5
step 28_video_subjects
tapw id "tvVideoTitle" video_first
sleep 8
step 29_video_player
back
sleep 3
step 30_back_from_player
back; back; back
sleep 3
ensure_app
step 31_home_from_videos

echo "=== 7. بحوث ومقالات ==="
ensure_app
tapw text "بحوث ومقالات" home_research
sleep 6
step 32_research
back
sleep 3
step 33_home_from_research

echo "=== 8. البحث من الهيدر ==="
ensure_app
tapw id "btnHeaderSearch" header_search
sleep 3
step 34_search_dialog
adb shell input text "S5"
sleep 3
step 35_search_typed
back
sleep 2
step 36_search_closed

echo "=== 9. التابات: المنتدى / الأصدقاء / الدردشة / حسابي ==="
ensure_app
tapw text "المنتدى" tab_forum
sleep 4
step 37_forum_gate
tapw text "تسجيل الدخول" gate_signin
sleep 8
step 38_google_sheet
adb shell am force-stop com.google.android.gms
back
sleep 3
step 39_after_sheet
tapw text "الأصدقاء" tab_friends
sleep 4
step 40_friends_gate
tapw text "الدردشة" tab_chat
sleep 4
step 41_chat_gate
tapw text "حسابي" tab_profile
sleep 4
step 42_profile_guest
tapw text "مظهر التطبيق" profile_theme
sleep 3
step 43_theme_dialog
back
sleep 2
tapw text "الرئيسية" tab_home
sleep 3
step 44_home_final

echo "=== done ==="
adb logcat -d -t 1200 > ui-shots/logcat.txt
adb shell dumpsys activity activities > ui-shots/activities.txt 2>/dev/null

rm -f "$REC_ON"
adb shell pkill -INT screenrecord
sleep 3
kill "$REC_PID" 2>/dev/null
for f in $(adb shell ls /sdcard/vid_*.mp4 2>/dev/null | tr -d '\r'); do
  adb pull "$f" ui-video/ || true
done
ls -la ui-video ui-shots | head -40
exit 0
