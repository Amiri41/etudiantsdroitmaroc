#!/usr/bin/env bash
# مسار الزائر على المحاكي: صور + XML فكل خطوة.
# كيتنادى من guest-walkthrough.yml فسطر واحد، حيت الـaction كيشغل كل سطر فشل بوحدو.
set +e

PKG=com.etudiantsdroitmaroc.app
APK=app/build/outputs/apk/debug/app-debug.apk

cat > /tmp/find.py <<'PY'
import re, sys, io
xml = io.open('/tmp/ui.xml', encoding='utf-8', errors='ignore').read()
want_text = sys.argv[1] if len(sys.argv) > 1 else ''
want_id = sys.argv[2] if len(sys.argv) > 2 else ''
for m in re.finditer(r'<node[^>]*>', xml):
    tag = m.group(0)
    t = re.search(r'text="([^"]*)"', tag)
    i = re.search(r'resource-id="([^"]*)"', tag)
    b = re.search(r'bounds="\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]"', tag)
    if not b:
        continue
    hit = False
    if want_id and i and i.group(1).endswith(want_id):
        hit = True
    elif want_text and t and t.group(1).strip() == want_text:
        hit = True
    if hit:
        x1, y1, x2, y2 = map(int, b.groups())
        print((x1 + x2) // 2, (y1 + y2) // 2)
        break
PY

cat > /tmp/indexpick.py <<'PY'
import json, sys
d = json.load(open('app/src/main/assets/library_index.json'))
what = sys.argv[1]
if what == 'subject':
    for s in d['subjects']:
        if s.get('parcoursIds'):
            print(s['id'], s['name'], sep='\t'); break
    else:
        s = d['subjects'][0]
        print(s['id'], s['name'], sep='\t')
elif what == 'pdf':
    for sid, lst in d['pdfs'].items():
        if lst:
            p = lst[0]
            print(sid, p['id'], p['title'], p['url'], sep='\t'); break
PY

mkdir -p ui-shots

adb wait-for-device
adb install -r "$APK" || adb install -r -t "$APK"
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb shell settings put system screen_off_timeout 1800000
adb shell svc power stayon true
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard

shot() { adb exec-out screencap -p > "ui-shots/$1.png"; }
dump() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  adb shell cat /sdcard/ui.xml > /tmp/ui.xml 2>/dev/null
  cp /tmp/ui.xml "ui-shots/$1.xml" 2>/dev/null
}
step() { sleep 1; dump "$1"; shot "$1"; echo "STEP $1"; }
has() { dump "tmp_probe"; python3 /tmp/find.py "$1" "$2" | grep -q .; }
tapw() {
  dump "tap_$3"
  c=$(python3 /tmp/find.py "$1" "$2")
  if [ -n "$c" ]; then adb shell input tap $c; echo "TAP ok [$1|$2] -> $c"; else echo "TAP miss [$1|$2]"; fi
}

echo "=== launch ==="
adb shell am start -W -n "$PKG/.ui.SplashActivity"
sleep 7
step 01_launch

for i in 1 2 3 4 5; do
  if has "" "btnGuest"; then echo "login screen reached"; break; fi
  tapw "متابعة" "" "onb_next_$i"
  sleep 2
  tapw "تخطي" "" "onb_skip_$i"
  sleep 2
  adb shell input swipe 540 1800 140 1800 250
  sleep 2
done
step 02_login

echo "=== guest entry ==="
tapw "" "btnGuest" 03a_guest_button
sleep 6
step 03_home_as_guest
adb shell dumpsys activity activities | grep -E "ResumedActivity|mResumedActivity" > ui-shots/03_activity.txt 2>/dev/null

echo "=== forum gate as guest ==="
tapw "المنتدى" "forumFragment" 04a_forum_tab
sleep 4
step 04_forum_gate_dialog

echo "=== sign-in from the dialog (Gmail sheet) ==="
tapw "تسجيل الدخول" "" 05a_signin_button
sleep 8
step 05_google_sheet
adb shell dumpsys activity activities | grep -E "ResumedActivity|mResumedActivity" > ui-shots/05_activity.txt 2>/dev/null

echo "=== index-driven lists and a PDF in the same guest session ==="
SUBJ=$(python3 /tmp/indexpick.py subject)
SID=$(echo "$SUBJ" | cut -f1)
SNAME=$(echo "$SUBJ" | cut -f2)
adb shell am start -W -n "$PKG/.ui.home.SectionActivity" --es section bachelor
sleep 6
step 06_section_list
adb shell am start -W -n "$PKG/.ui.subject.SubjectDetailActivity" --es subjectId "$SID" --es subjectName "$SNAME"
sleep 7
step 07_subject_files
PDF=$(python3 /tmp/indexpick.py pdf)
PURL=$(echo "$PDF" | cut -f4)
PTITLE=$(echo "$PDF" | cut -f3)
adb shell am start -W -n "$PKG/.ui.pdf.PdfViewerActivity" --es remoteUrl "$PURL" --es title "$PTITLE"
sleep 15
step 08_pdf_viewer
adb shell dumpsys activity activities | grep -E "ResumedActivity|mResumedActivity" > ui-shots/08_activity.txt 2>/dev/null

adb logcat -d -t 800 > ui-shots/logcat.txt
echo "=== walkthrough done ==="
exit 0
