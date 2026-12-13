"""Exercise the English dashboard on a fresh API 35 CI emulator."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET


def shell(*args):
    return subprocess.check_output(["adb", "shell", *map(str, args)], text=True)


def find(text):
    for _ in range(6):
        shell("uiautomator", "dump", "/sdcard/state.xml")
        xml = shell("cat", "/sdcard/state.xml")
        for node in ET.fromstring(xml).iter("node"):
            if text in node.get("text", ""):
                x, y, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
                return (x + right) // 2, (y + bottom) // 2
        shell("input", "swipe", 480, 1500, 480, 820, 450)
    raise AssertionError(text)


def tap(text):
    shell("input", "tap", *find(text))
    time.sleep(1)


tap("Start 60 s test")
find("Sampling")
tap("Cancel")
find("Cancelled")
tap("Schedule test")
find("Pending")
tap("Cancel")
find("Schedule test")
tap("Clear local results")
print("Pulse start/cancel and job schedule/cancel passed")
