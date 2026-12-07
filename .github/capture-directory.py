import base64
import io
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

from PIL import Image

def adb(*args):
    return subprocess.check_output(["adb", *args], timeout=30)

def screen_nodes():
    adb("shell", "uiautomator", "dump", "/sdcard/directory-window.xml")
    return list(ET.fromstring(adb("exec-out", "cat", "/sdcard/directory-window.xml")).iter("node"))

def find(label, timeout=45, exact=True):
    end = time.monotonic() + timeout
    seen = []
    while time.monotonic() < end:
        nodes = screen_nodes()
        seen = [(n.get("text", ""), n.get("content-desc", "")) for n in nodes]
        for node, values in zip(nodes, seen):
            if any((v == label if exact else label in v) for v in values):
                return node
        time.sleep(1)
    raise RuntimeError(f"Missing {label!r}. Visible labels: {seen}")

def tap(node):
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
    adb("shell", "input", "tap", str((x1+x2)//2), str((y1+y2)//2))
    time.sleep(0.5)

def capture(name):
    # Wait for actual portrait pixels in the middle of the screen.
    end = time.monotonic() + 30
    while True:
        image = Image.open(io.BytesIO(adb("exec-out", "screencap", "-p"))).convert("RGB")
        w, h = image.size
        area = (0, h//11, w, h//2) if name == "detail" else (0, h*2//5, w, h*9//10)
        pixels = list(image.crop(area).resize((96, 96)).getdata())
        if sum(max(p)-min(p)>54 for p in pixels)>260:
            break
        if time.monotonic() > end:
            raise RuntimeError("Portraits did not render on " + name)
        time.sleep(1)
    image.thumbnail((720, 1600), Image.Resampling.LANCZOS)
    out = Path("docs/screenshots") / (name + ".webp")
    out.parent.mkdir(parents=True, exist_ok=True)
    image.save(out, "WEBP", quality=88, method=6)
    print(f"Captured {out} at {image.size}", flush=True)

adb("shell", "wm", "size", "864x1824")
adb("shell", "wm", "density", "320")
adb("shell", "settings", "put", "global", "sysui_demo_allowed", "1")
for command in (["enter"], ["clock","--es","hhmm","0941"], ["battery","--es","level","100","--es","plugged","false"], ["notifications","--es","visible","false"]):
    adb("shell","am","broadcast","-a","com.android.systemui.demo","--es","command",*command)
adb("install","-r","app/build/outputs/apk/debug/app-debug.apk")
adb("shell","am","start","-W","-n","com.example.cvstakehome/com.danrea.characterdirectory.MainActivity")
find("Rick Sanchez", timeout=70, exact=False)
tap(find("Filters"))
tap(find("Alive"))
find("Rick Sanchez", exact=False)
find("Clear All")
capture("directory")
tap(find("Rick Sanchez", exact=False))
find("Share")
find("Species")
capture("detail")
