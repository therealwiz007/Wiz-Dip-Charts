"""Captures for Wiz Dip Charts v5. Usage: python capture.py LOCALE [LOCALE ...]   (e.g. gu bn-BD; no default, so old raws are never retaken by accident)
Needs one running emulator (AVD wiz35, 1080x2400, density 420) with the 2.3.0 (15) DEBUG build installed.
Sample data goes in through run-as (debug builds only); the app code is not touched. Everything on screen is the real app."""
import datetime, html, io, json, os, re, subprocess, sys, tempfile, time
from PIL import Image

ADB = r"C:\Users\theaa\tools\sdk\platform-tools\adb.exe"
PKG = "com.wizlabs.wizdipcharts"
HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "..", "app", "src", "main")
TANKS = {t["id"]: t for t in json.load(open(os.path.join(RES, "assets", "charts.json"), encoding="utf-8"))}
# id, product, label as Tank.label builds it, minutes after 09:00, dips: 6 days ago ... yesterday, today
PUMP = [("20-2100-6000-16", "Petrol (MS)", "20 KL - 210×600 DW: 18 L", 42, [130.1, 117.6, 104.9, 92.5, 169.8, 156.2, 142.5]),
        ("20-2100-6250-13", "Diesel (HSD)", "20 KL - 210×625 DW: 16 L", 47, [117.3, 102.4, 88.1, 165.2, 149.0, 133.5, 118.0]),
        ("50-3000-7500-15", "Diesel (HSD)", "50 KL - 300×750 DW: 57 L", 53, [180.1, 172.5, 164.6, 157.0, 149.2, 141.5, 134.0])]


def adb(*a):
    return subprocess.run([ADB, *a], capture_output=True, encoding="utf-8", errors="replace").stdout


def sh(cmd):
    return adb("shell", cmd)


def volume(tank, dip):  # same straight-line reading between whole centimetres as Calibration.chartVolume
    v, lo = TANKS[tank]["volumes"], int(dip)
    return v[lo] + (dip - lo) * (v[lo + 1] - v[lo])


def push(name, text, dest):
    p = os.path.join(tempfile.gettempdir(), name)
    with open(p, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)
    adb("push", p, "/data/local/tmp/" + name)
    sh(f"run-as {PKG} cp /data/local/tmp/{name} {dest}/{name}; rm /data/local/tmp/{name}")
    os.remove(p)


def seed(theme=1, big=False):
    """Three tanks of one pump: today's dips and six earlier days with sales and one tanker refill per 20 KL tank."""
    sh(f"am force-stop {PKG}")
    sh(f"run-as {PKG} mkdir -p shared_prefs files/stock")
    day, hh, mm, ss, now = sh("date '+%Y-%m-%d %H %M %S %s'").split()
    midnight = int(now) - int(hh) * 3600 - int(mm) * 60 - int(ss)
    today = datetime.date.fromisoformat(day)
    ids = [p[0] for p in PUMP]
    x = [f'<set name="my_chart_ids">{"".join(f"<string>{i}</string>" for i in ids)}</set>',
         '<boolean name="my_charts_configured" value="true" />', '<boolean name="first_run_done" value="true" />',
         f'<string name="last_chart_id">{ids[0]}</string>', f'<string name="favourite_chart_ids">{",".join(ids)}</string>',
         f'<boolean name="big_numbers" value="{str(big).lower()}" />', f'<int name="theme_mode" value="{theme}" />',
         f'<string name="last_seen_day">{day}</string>']
    for tank, product, _, minute, dips in PUMP:
        x += [f'<string name="product_name_{tank}">{product}</string>', f'<string name="dip_{tank}">{dips[-1]:g}</string>',
              f'<long name="dip_at_{tank}" value="{(midnight + 9 * 3600 + minute * 60) * 1000}" />']
    push("tankdip_prefs.xml", "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n" + "\n".join(x) + "\n</map>\n", "shared_prefs")
    for back in range(1, 7):
        at = [(midnight - back * 86400 + 9 * 3600 + p[3] * 60) * 1000 for p in PUMP]
        rows = [f"v1\t{at[-1]}"]
        for (tank, product, label, _, dips), t in zip(PUMP, at):
            rows.append("\t".join(map(str, (tank, label, product, dips[-1 - back], volume(tank, dips[-1 - back]), TANKS[tank]["volumes"][-1], t))))
        push(f"{today - datetime.timedelta(days=back)}.txt", "\n".join(rows) + "\n", "files/stock")


def nodes():
    sh("uiautomator dump /sdcard/u.xml")
    out = []
    for tag in re.findall(r"<node [^>]*>", adb("exec-out", "cat", "/sdcard/u.xml")):
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', tag)
        for attr in ("text", "content-desc"):
            t = re.search(attr + r'="([^"]*)"', tag)
            if b and t and t[1]:
                out.append((html.unescape(t[1]), [int(v) for v in b.groups()]))
    return out


def tap(want, dy=0, wait=1.5):
    for _ in range(6):
        for text, (x0, y0, x1, y1) in nodes():
            if text == want:
                sh(f"input tap {(x0 + x1) // 2} {(y0 + y1) // 2 + dy}")
                time.sleep(wait)
                return
        time.sleep(1.5)
    raise SystemExit(f"NOT FOUND: {want!r}. Look at the emulator, fix the step and rerun this language.")


def type_in(label, value):
    tap(label, dy=95)
    sh(f"input text {value}")
    time.sleep(1)


def hide_keyboard():
    if "mInputShown=true" in sh("dumpsys input_method"):
        sh("input keyevent 4")
        time.sleep(1.5)


def launch(route=""):
    sh(f"am force-stop {PKG}")
    sh(f"am start -n {PKG}/.MainActivity " + (f"--es route {route}" if route else ""))
    time.sleep(5)


def capture(loc):
    lang = "values" if loc == "en-US" else "values-" + loc.split("-")[0]
    words = {k: html.unescape(v).replace("\\'", "'") for k, v in re.findall(
        r'<string name="(\w+)"[^>]*>([^<]*)</string>', open(os.path.join(RES, "res", lang, "strings.xml"), encoding="utf-8").read())}
    out = os.path.join(HERE, "raw", loc)
    os.makedirs(out, exist_ok=True)

    def shot(name):
        sh("am broadcast -a com.android.systemui.demo -e command notifications -e visible false")
        time.sleep(1.2)
        png = subprocess.run([ADB, "exec-out", "screencap", "-p"], capture_output=True).stdout
        im = Image.open(io.BytesIO(png)).convert("RGB")
        if im.size != (1080, 2400):
            raise SystemExit(f"screen is {im.size}, need 1080x2400")
        im.save(os.path.join(out, name + ".png"))
        print("captured", loc, name)

    sh(f"cmd locale set-app-locales {PKG} --user 0 --locales {loc}")
    seed()
    launch(); shot("01")
    tap(words["mode_vol_to_dip"]); type_in(words["label_volume"].upper(), "18000"); hide_keyboard()
    sh("input swipe 540 800 540 1500 300"); time.sleep(1); shot("05")
    launch("stock"); shot("03")
    tap(words["history"]); shot("07")
    launch(); tap(words["nav_more_options"]); tap(words["menu_manage"]); shot("06")
    launch(); tap(words["nav_more_options"]); tap(words["menu_find"]); tap("20")
    type_in(words["find_at50"].upper(), "3787.85"); type_in(words["find_at100"].upper(), "9752.21"); hide_keyboard(); shot("02")
    seed(theme=2); launch(); shot("08dark")
    seed(big=True); launch(); shot("08")


def main():
    info = sh(f"dumpsys package {PKG}")
    found = [m.strip() for m in re.findall(r"(?:versionCode=\d+|versionName=\S+|lastUpdateTime=[^\n]+)", info)]
    if "versionCode=15" not in found or "versionName=2.3.0" not in found:
        raise SystemExit(f"wrong or missing build: {found}")
    if "420" not in sh("wm density"):
        raise SystemExit("density must be 420")
    with open(os.path.join(HERE, "CAPTURE_LOG.txt"), "a", encoding="utf-8") as f:
        f.write(f"{datetime.datetime.now():%Y-%m-%d %H:%M} {found}\n")
    scales = ("animator_duration_scale", "window_animation_scale", "transition_animation_scale")
    before = {s: sh(f"settings get global {s}").strip() for s in scales}
    try:
        for s in scales:  # still frames; uiautomator also needs an idle screen
            sh(f"settings put global {s} 0")
        sh("svc wifi disable; svc data disable")  # no Play update card in a capture
        sh("settings put global sysui_demo_allowed 1")
        for c in ("exit", "enter", "clock -e hhmm 1000", "battery -e level 100 -e plugged false",
                  "network -e wifi show -e level 4 -e fully true", "network -e mobile hide", "notifications -e visible false"):
            sh("am broadcast -a com.android.systemui.demo -e command " + c)
        for loc in sys.argv[1:]:
            capture(loc)
    finally:
        for s, v in before.items():
            sh(f"settings delete global {s}" if v == "null" else f"settings put global {s} {v}")
        sh("svc wifi enable; svc data enable")
        sh("am broadcast -a com.android.systemui.demo -e command exit")
        sh(f"cmd locale set-app-locales {PKG} --user 0 --locales ''")


if __name__ == "__main__":
    main()
