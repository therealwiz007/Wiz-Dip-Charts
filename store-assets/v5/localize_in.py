"""Writes shots-<loc>.json for the Indian languages added in 2.3.0. Usage: python localize_in.py gu bn-BD ...
Text comes from frames-<loc>.json; crops come from make_json.build() on that language's own captures."""
import io, json, os, sys
from PIL import Image
import make_json
from make_json import HERE, build, near, save

ORANGE = (232, 106, 0)


def no_cursor(loc, n, box):
    """Right-to-left and taller scripts move the text cursor, so look for a thin upright orange bar around the usual rows."""
    im = Image.open(os.path.join(HERE, "raw", loc, n + ".png")).convert("RGB")
    y0, y1 = box[1] - 60, box[3] + 90
    cols = {}
    for x in range(60, 1020):
        ys = [y for y in range(y0, min(y1, im.height)) if near(im.getpixel((x, y)), ORANGE)]
        if len(ys) >= 40 and ys[-1] - ys[0] == len(ys) - 1:
            cols[x] = ys
    xs = sorted(cols)
    bars = [[x for x in xs if 0 <= x - start <= 6] for start in xs if start - 1 not in cols]
    bars = [b for b in bars if b and b[-1] + 1 not in cols]
    if len(bars) == 1:
        b = bars[0]
        ys = cols[b[0]]
        im.paste(im.getpixel((b[-1] + 4, ys[0])), (b[0] - 1, ys[0], b[-1] + 2, ys[-1] + 1))
    else:
        print(loc, n, "cursor not removed, bars found:", len(bars))
    im.save(os.path.join(HERE, "raw", loc, n + "clean.png"))


make_json.no_cursor = no_cursor

for loc in sys.argv[1:]:
    lang = loc.split("-")[0]
    t = json.load(io.open(os.path.join(HERE, f"frames-{loc}.json"), encoding="utf-8"))
    cfg = build(loc)
    b = t["banner"]
    cfg["feature"].update(eyebrow=b["eyebrow"], headline=[b["headline"][0], b["headline"][1] + "\u00a0"],
                          subline=b["subline"], chips=b["chips"], lang=lang)
    for s, f in zip(cfg["shots"], t["frames"], strict=True):
        s.update(eyebrow=f["eyebrow"], headline=[f["headline"][0], "\u00a0" + f["headline"][1] + "\u00a0"],
                 subline=f["subline"], lang=lang)
        for p, text in zip(s["pills"], f["pills"], strict=True):
            p["text"] = text
        if s.get("tiles"):
            s["tiles"] = [[old[0], *new] for old, new in zip(s["tiles"], t["tiles"], strict=True)]
    cfg["shots"][1]["headlineMax"] = 640
    save(cfg, f"shots-{loc}.json")
