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
    shell('input swipe 540 1700 540 700 600')
    time.sleep(2)
    shot('day-10-reciters')
    tap('أبو بكر الشاطري')
    shot('day-10-reciter-chosen')
    shell('input swipe 540 700 540 1900 300')
    time.sleep(2)
    tap('تشغيل السورة')
    time.sleep(3)
    tap('android:id/button1')
    time.sleep(25)
    shell('input tap 540 1300')
    shot('day-11-playing')
    shell('input keyevent 4')
    time.sleep(1)
    tap('الرئيسية')
    shell('cmd uimode night yes')
    time.sleep(4)
    walk('night')
    (OUT / 'crashes.txt').write_text(shell('logcat -d -b crash'))


main()
