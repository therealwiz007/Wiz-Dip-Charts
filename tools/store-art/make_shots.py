#!/usr/bin/env python3
"""Frames the 8 real emulator captures (store-assets/raw/N.png) into 1080x1920 store screenshots."""
import os, subprocess, sys
root = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
heads = ["Dip to litres in one tap", "Litres to dip too", "Today's stock, ready to share", "7 days of stock history",
         "21 tank charts, 10 to 70 KL", "Your tanks, your products", "Big numbers for outdoors", "Light and dark themes"]
tpl = open(os.path.join(root, "store-assets", "shot-frame.html")).read()
out_dirs = [os.path.join(root, "store-assets", "screenshots"), os.path.join(root, "fastlane/metadata/android/en-US/images/phoneScreenshots")]
for d in out_dirs: os.makedirs(d, exist_ok=True)
for i, h in enumerate(heads, 1):
    html = tpl.replace("{{HEAD}}", h.replace("&", "&amp;")).replace("{{IMG}}", f"raw/{i}.png")
    page = os.path.join(root, "store-assets", f"_frame{i}.html")
    open(page, "w").write(html)
    png = os.path.join(out_dirs[0], f"{i}.png")
    subprocess.run(["sh", os.path.join(root, "tools/store-art/render.sh"), page, png, "1080", "1920"], check=True)
    os.remove(page)
    subprocess.run(["cp", png, os.path.join(out_dirs[1], f"{i}.png")], check=True)
print("ok")
