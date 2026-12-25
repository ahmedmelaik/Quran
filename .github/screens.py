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
    (OUT / 'crashes.txt').write_text(shell('logcat -d -b crash'))


main()
