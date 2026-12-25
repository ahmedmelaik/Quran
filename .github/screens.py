"""Walks through the debug app on an emulator and saves a picture of every screen."""
import pathlib
import re
import subprocess
import sys
import time

APP = 'com.quran.labs.androidquran.debug'
CODE = 'com.quran.labs.androidquran'
OUT = pathlib.Path('screens')


def adb(*args, check=False):
    return subprocess.run(['adb', *args], capture_output=True, check=check).stdout


def shell(command):
    return adb('shell', command).decode(errors='replace')


def shot(name):
    time.sleep(2)
    (OUT / f'{name}.png').write_bytes(adb('exec-out', 'screencap', '-p'))
    print('saved', name, flush=True)


def nodes():
    shell('uiautomator dump /sdcard/ui.xml')
    return re.findall(r'<node [^>]*>', shell('cat /sdcard/ui.xml'))


def tap(*labels):
    """Taps the lowest thing on the screen with one of these texts, descriptions or ids."""
    found = []
    for node in nodes():
        values = re.findall(r'(?:text|content-desc|resource-id)="([^"]*)"', node)
        if any(value in labels for value in values):
            left, top, right, bottom = map(int, re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node).groups())
            found.append(((top + bottom) // 2, (left + right) // 2))
    if not found:
        print('not on screen:', labels, flush=True)
        return False
    y, x = max(found)
    shell(f'input tap {x} {y}')
    time.sleep(1.5)
    return True


def on_screen(text):
    return any(f'"{text}"' in node for node in nodes())


def walk(prefix):
    shot(f'{prefix}-1-home')
    shell('input swipe 540 1700 540 700 300')
    shot(f'{prefix}-2-home-lower')
    tap('الفهرس')
    shot(f'{prefix}-3-index')
    tap('العلامات')
    shot(f'{prefix}-4-bookmarks')
    tap('الاستماع')
    shot(f'{prefix}-5-listen')
    tap('الإعدادات')
    shot(f'{prefix}-6-settings')
    tap('كل الإعدادات')
    shot(f'{prefix}-7-all-settings')
    shell('input keyevent 4')
    time.sleep(1)
    tap('افتح المصحف')
    time.sleep(6)
    shot(f'{prefix}-8-reader')
    shell('input tap 540 1300')
    shot(f'{prefix}-8-reader-tapped')
    shell('input keyevent 4')
    time.sleep(1)
    tap('الرئيسية')


def set_clock(time_of_day):
    """Moves the clock within 25 December 2026, when dhuhr in Riyadh is at 11:53."""
    shell(f'date 1225{time_of_day[0]}2026.{time_of_day[1]}')


def adhan_state():
    services = shell(f'dumpsys activity services {APP}')
    players = [line.strip() for line in shell('dumpsys audio').splitlines() if 'USAGE_ALARM' in line and 'state:started' in line]
    return f'service running: {"prayer.AdhanService" in services}\nalarm players: {players}\n'


def prayers():
    """The prayer times in Riyadh, and the adhan of dhuhr on a locked, idle phone with the app closed."""
    report = []
    shot('prayer-1-home-before')
    shell('settings put global auto_time 0; cmd alarm set-timezone Asia/Riyadh')
    set_clock(('0930', '00'))
    tap('مواقيت الصلاة')
    for _ in range(12):
        adb('emu', 'geo', 'fix', '46.6753', '24.7136')
        time.sleep(2)
        if on_screen('الظهر'):
            break
        tap('تحديد موقعي')
    shot('prayer-2-times')
    tap('العصر')
    shot('prayer-3-reminder')
    tap('إشعار')
    shell('input swipe 540 1900 540 500 300')
    shot('prayer-4-settings')
    tap('تذكير قبل الصلاة')
    shot('prayer-5-before')
    shell('input keyevent 4')
    time.sleep(1)
    tap('الهيئة')
    shot('prayer-6-method')
    shell('input keyevent 4')
    time.sleep(1)
    tap('استمع إلى الأذان')
    time.sleep(2)
    report.append('sample\n' + adhan_state())
    tap('إيقاف الأذان')
    shell('input keyevent 4')
    time.sleep(1)
    shot('prayer-7-home')

    # leaves the app, lets the system close it and puts the phone to sleep
    shell('input keyevent 3')
    time.sleep(6)
    shell(f'am kill {APP}')
    set_clock(('1152', '20'))
    time.sleep(3)
    shell(f'am kill {APP}')
    shell('dumpsys battery unplug; input keyevent 223')
    time.sleep(2)
    report.append('closed: ' + str(not shell(f'pidof {APP}').strip()) + '\nidle: ' + shell('dumpsys deviceidle force-idle'))
    report.append('alarm\n' + '\n'.join(
        line.strip() for line in shell('dumpsys alarm').splitlines() if 'PrayerAlarmReceiver' in line)[:600])
    time.sleep(50)
    report.append('dhuhr at ' + shell('date') + adhan_state())
    shell('dumpsys deviceidle unforce; dumpsys battery reset; input keyevent 224')
    shot('prayer-8-adhan-locked')
    shell('wm dismiss-keyguard')
    time.sleep(2)
    shell('cmd statusbar expand-notifications')
    shot('prayer-9-adhan')
    tap('إيقاف')
    time.sleep(2)
    report.append('after stop\n' + adhan_state())
    shell('cmd statusbar collapse')

    # asr was set to a notification
    set_clock(('1451', '40'))
    time.sleep(35)
    report.append('asr at ' + shell('date') + adhan_state())
    shell('cmd statusbar expand-notifications')
    shot('prayer-10-notification')
    shell('cmd statusbar collapse')

    # a silent phone shows maghrib without a sound
    shell('cmd media_session volume --stream 2 --set 0')
    set_clock(('1711', '40'))
    time.sleep(35)
    report.append('maghrib, silent, ' + shell('settings get global mode_ringer') + adhan_state())
    shell('cmd statusbar expand-notifications')
    shot('prayer-11-silent')
    shell('cmd statusbar collapse; cmd media_session volume --stream 2 --set 5')
    report.append('ringer again ' + shell('settings get global mode_ringer'))
    (OUT / 'prayer.txt').write_text('\n'.join(report))
    shell('settings put global auto_time 1')
    shell(f'am start -n {APP}/{CODE}.QuranDataActivity')
    time.sleep(6)
    shell('cmd uimode night yes')
    time.sleep(4)
    tap('العصر')
    shot('prayer-12-night')
    shell('input keyevent 4')
    time.sleep(1)
    shell('cmd uimode night no')
    time.sleep(4)
    shell('input swipe 540 700 540 1700 300')


def texts(prefix):
    """The adhkar with their counter, the forty hadiths of an-Nawawi and the hadiths by subject."""
    def open_part(label):
        # further down on the home screen after something was read
        for _ in range(3):
            if on_screen(label):
                break
            shell('input swipe 540 1700 540 900 300')
            time.sleep(1)
        tap(label)

    def count():
        # the button, which has no text of its own
        shell('input tap 540 2050')
        time.sleep(1.5)

    def back():
        shell('input keyevent 4')
        time.sleep(1.5)

    shell('input swipe 540 1900 540 300 300')
    time.sleep(1)
    shell('input swipe 540 1900 540 300 300')
    shot(f'{prefix}-20-texts')
    open_part('أذكار الصباح')
    shot(f'{prefix}-21-morning')
    count()
    shot(f'{prefix}-22-morning-second')
    count()
    shot(f'{prefix}-23-counted-one')
    count()
    count()
    shot(f'{prefix}-24-morning-third')
    back()
    open_part('أذكار المساء')
    shot(f'{prefix}-25-evening')
    back()
    open_part('الأذكار')
    shot(f'{prefix}-26-chapters')
    tap('دعاء دخول الخلاء')
    count()
    shot(f'{prefix}-27-complete')
    back()
    back()
    # keeps what was counted
    open_part('أذكار الصباح')
    shot(f'{prefix}-28-morning-again')
    back()
    open_part('الأربعون النووية')
    shot(f'{prefix}-29-nawawi')
    tap('بني الإسلام على خمس')
    shot(f'{prefix}-30-nawawi-hadith')
    back()
    back()
    open_part('الأحاديث')
    shot(f'{prefix}-31-subjects')
    tap('نزول القرآن وجمعه')
    time.sleep(2)
    shot(f'{prefix}-32-hadiths')
    shell('input tap 540 900')
    time.sleep(2)
    shot(f'{prefix}-33-hadith')
    back()
    back()
    back()
    shell('input swipe 540 500 540 1900 300; input swipe 540 500 540 1900 300')


def main():
    OUT.mkdir(exist_ok=True)
    adb('root')
    adb('wait-for-device')
    shell('setprop persist.sys.locale ar-EG; setprop ctl.restart zygote')
    time.sleep(20)
    while shell('getprop sys.boot_completed').strip() != '1' or 'package:' not in shell('pm path android'):
        time.sleep(3)
    time.sleep(10)
    adb('install', '-r', '-g', sys.argv[1], check=True)
    shell('settings put secure immersive_mode_confirmations confirmed')
    shell('cmd uimode night no')
    shell(f'am start -n {APP}/{CODE}.QuranDataActivity')
    time.sleep(8)
    shot('0-launch')
    for _ in range(40):
        if on_screen('افتح المصحف'):
            break
        tap('android:id/button1')
        time.sleep(6)
    else:
        shot('0-stuck')
    texts('day')
    prayers()
    walk('day')
    tap('الفهرس')
    tap('السور')
    tap('البقرة', 'سُورَةُ البَقَرَةِ')
    time.sleep(6)
    shot('day-9-reader-baqara')
    shell('input keyevent 4')
    time.sleep(1)
    tap('الاستماع')
    tap('السورة')
    shot('day-10-choose-sura')
    tap('البَقَرَةِ')
    tap('القارئ')
    shot('day-11-choose-reciter')
    tap('أبو بكر الشاطري')
    shot('day-12-chosen')
    tap('تشغيل السورة')
    time.sleep(25)
    shot('day-13-playing')
    tap('إيقاف مؤقت')
    time.sleep(3)
    shot('day-14-paused')
    tap('تشغيل السورة')
    shell('input keyevent 3')
    time.sleep(6)
    shell('cmd statusbar expand-notifications')
    time.sleep(2)
    shot('day-15-notification')
    shell('cmd statusbar collapse')
    shell(f'am start -n {APP}/{CODE}.ui.PagerActivity --ei page 3')
    time.sleep(6)
    shot('day-16-mushaf-while-listening')
    # what a tap on the notification opens
    shell(f'am start -n {APP}/{CODE}.ui.QuranActivity --ez listen true -f 0x24000000')
    time.sleep(3)
    shot('day-17-back-to-listen')
    tap('السورة التالية')
    time.sleep(12)
    shot('day-18-next-sura')
    tap('إيقاف مؤقت')
    time.sleep(2)
    shell('svc wifi disable; svc data disable')
    tap('السورة التالية')
    tap('تشغيل السورة')
    for part in range(1, 5):
        time.sleep(2)
        shot(f'day-19-offline-{part}')
    shell('svc wifi enable; svc data enable')
    time.sleep(5)
    tap('الرئيسية')
    shell('cmd uimode night yes')
    time.sleep(4)
    walk('night')
    texts('night')
    (OUT / 'crashes.txt').write_text(shell('logcat -d -b crash'))


main()
