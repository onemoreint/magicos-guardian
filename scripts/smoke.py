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
        with open("state-" + text.replace(" ", "-") + ".txt", "w") as file:
            file.write(xml)
        for node in ET.fromstring(xml).iter("node"):
            value = node.get("text", "")
            if value == text or value.startswith(text + " "):
                x, y, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
                return (x + right) // 2, (y + bottom) // 2
        if "Cancel" == text and "Start 60 s test" in xml and "Sampling" in xml:
            raise AssertionError("Start button stale")
        shell("input", "swipe", 480, 1500, 480, 990, 450)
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
