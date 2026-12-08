import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

ADB = os.path.join(os.environ["LOCALAPPDATA"], "Android", "Sdk", "platform-tools", "adb.exe")
SHOTS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "out", "droid")
os.makedirs(SHOTS, exist_ok=True)
sys.stdout.reconfigure(encoding="utf-8")


def adb(*args, capture=True):
    return subprocess.run([ADB, *args], capture_output=capture, text=False).stdout


def nodes():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    raw = adb("exec-out", "cat", "/sdcard/ui.xml").decode("utf-8", "replace")
    raw = raw[raw.find("<?xml"):]
    return list(ET.fromstring(raw).iter("node"))


def center(node):
    numbers = list(map(int, re.findall(r"\d+", node.get("bounds"))))
    return (numbers[0] + numbers[2]) // 2, (numbers[1] + numbers[3]) // 2


def find(key, wait=8):
    end = time.time() + wait
    while time.time() < end:
        for node in nodes():
            rid = node.get("resource-id", "")
            if rid.endswith(":id/" + key) or node.get("text") == key or (key.startswith("~") and key[1:] in node.get("text", "")):
                return node
        time.sleep(0.7)
    raise SystemExit("NOT FOUND: " + key)


def tap(key):
    x, y = center(find(key))
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(1.2)


def long_tap(key):
    x, y = center(find(key))
    adb("shell", "input", "swipe", str(x), str(y), str(x), str(y), "900")
    time.sleep(1.2)


def type_into(key, text):
    tap(key)
    adb("shell", "input", "keyevent", "KEYCODE_MOVE_END")
    for _ in range(40):
        adb("shell", "input", "keyevent", "KEYCODE_DEL")
    adb("shell", "input", "text", text.replace(" ", "%s"))
    time.sleep(0.4)


def screen_size():
    #last "WxH" wins, so an override size is used when one is set
    sizes = re.findall(r"(\d+)x(\d+)", adb("shell", "wm", "size").decode())
    width, height = sizes[-1]
    return int(width), int(height)


def scroll_down():
    width, height = screen_size()
    x = str(width // 2)
    adb("shell", "input", "swipe", x, str(height * 8 // 10), x, str(height * 3 // 10), "500")
    time.sleep(1)


def back():
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.2)


def shot(name):
    adb("shell", "screencap", "-p", "/sdcard/s.png")
    data = adb("exec-out", "cat", "/sdcard/s.png")
    open(os.path.join(SHOTS, name + ".png"), "wb").write(data)


def texts():
    return [node.get("text") for node in nodes() if node.get("text")]


def toast_wait():
    time.sleep(1.5)


#usage: python -I tools/droid.py my_steps.py  (the steps file calls tap, type_into, shot, texts...)
if __name__ == "__main__":
    exec(open(sys.argv[1], encoding="utf-8").read())
