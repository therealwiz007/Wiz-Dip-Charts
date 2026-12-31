"""Wiz Dip Charts v5: builds the shots config for one listing language. `python make_json.py` writes shots.json (en-US).
Crops are measured on the captures (the app's own card borders), so English and Hindi raws need no hand-typed numbers."""
import json, os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
THEME = {  # ui/theme/DipTokens.kt "Tank Steel & Signal Orange": DarkPal bg, surface, line, text, primary; LightPal primary
    "bgTop": "#2B3340", "bgMid": "#171B22", "bgBottom": "#0E1116", "glow": "#5A2E05",
    "accentHi": "#FFA94D", "accent": "#FF8A00", "accentLo": "#FF8A00", "stroke": "#FF8A00",
    "chipFill": "#33200A", "chipStroke": "#C25700", "chipText": "#FFC078", "sub": "#D5DBE4",
    "pillFill": "#EEF2F7", "pillText": "#0F141B", "tileFill": "#171B22", "tileStroke": "#3A4556",
    "rim": "#5B6B7F", "glowStroke": "rgba(255,138,0,.28)", "motif": "survey"}
BG, SURFACE = (0xF4, 0xF5, 0xF7), (255, 255, 255)


def near(p, q):
    return max(abs(a - b) for a, b in zip(p, q)) <= 5


def cards_in(im, x=86, low=150):
    """(top, bottom) of every white bordered card crossed by column x: page colour, border, white ... white, border, page colour."""
    kinds = ["B" if near(im.getpixel((x, y)), BG) else "S" if near(im.getpixel((x, y)), SURFACE) else "-" for y in range(im.height)]
    for y, k in enumerate(kinds):  # text edges can match a flat colour for a row or two; the page and the cards run longer
        if k != "-" and k != kinds[max(y - 1, 0)] and kinds[y:y + 4] != [k] * 4:
            kinds[y] = "-"
    out, top, last = [], None, None
    for y, k in enumerate(kinds):
        if k == "-":
            continue
        if last and k != last[0] and y - last[1] <= 10:
            if k == "S" and top is None:
                top = y
            elif k == "B" and top is not None:
                if last[1] - top >= low:
                    out.append((top, last[1]))
                top = None
        last = (k, y)
    return out


def fields_in(im):
    """(top, bottom) of the two borderless reading boxes on Find my chart."""
    run = None
    for y in range(500, im.height):
        if near(im.getpixel((64, y)), SURFACE):
            run = run or y
        else:
            if run and y - run >= 180:
                return run, y
            run = None
    raise SystemExit("Find my chart: reading boxes not found")


def no_cursor(loc, n, box):
    """Saves raw NN as NNclean.png without the blinking text cursor (nothing else changes). No cursor in box: plain copy."""
    im = Image.open(os.path.join(HERE, "raw", loc, n + ".png")).convert("RGB")
    x0, y0, x1, y1 = box
    hit = [(x, y) for y in range(y0, y1) for x in range(x0, x1) if near(im.getpixel((x, y)), (232, 106, 0))]
    if hit:
        xs, ys = [p[0] for p in hit], [p[1] for p in hit]
        if max(xs) - min(xs) > 6:
            raise SystemExit(f"{loc}/{n}: orange area is not a cursor")
        im.paste(im.getpixel((max(xs) + 4, min(ys))), (min(xs), min(ys), max(xs) + 2, max(ys) + 1))
    im.save(os.path.join(HERE, "raw", loc, n + "clean.png"))


def build(loc="en-US"):
    def raw(n):
        return f"raw/{loc}/{n}.png"

    def img(n):
        return Image.open(os.path.join(HERE, raw(n))).convert("RGB")

    def card(n, box, x, y, width=938, height=None, tilt=0):
        """box = (top, bottom) inside the app card's border; height cuts it shorter, always below a full text line."""
        top, bottom = box
        h = min(bottom - top + 1, height or 9999)
        return dict(raw=raw(n), crop=[45, top, 990, h], at=[x, y], width=width, tilt=tilt, radius=round(54 * width / 990))

    def region(n, top, bottom, x, y, width=938):
        return dict(raw=raw(n), crop=[24, top, 1032, bottom - top], at=[x, y], width=width, tilt=0)

    def pill(icon, text, x, y, right=False):
        return dict(icon=icon, text=text, at=[x, y], right=right)

    def shot(eyebrow, headline, subline, screen, cards, pills, **kw):
        return dict(eyebrow=eyebrow, headline=headline, subline=subline, screen=raw(screen), cards=cards, pills=pills, **kw)

    main, rev, big = cards_in(img("01")), cards_in(img("05")), cards_in(img("08"))
    f0, f1 = fields_in(img("02"))
    no_cursor(loc, "02", (560, f0 + 40, 900, f1 - 30))
    no_cursor(loc, "05", (340, 1360, 420, 1505))
    match = next(c for c in cards_in(img("02"), low=400) if c[0] > f1)
    stock = cards_in(img("03"), low=600)[0]
    names, days = cards_in(img("06"), low=300), cards_in(img("07"), low=120)
    for what, found, need in (("01", main, 3), ("05", rev, 3), ("08", big, 3), ("06", names, 3), ("07", days, 5)):
        print(loc, what, found)
        if len(found) < need:
            raise SystemExit(f"{loc}/{what}.png: {len(found)} cards found, {need} needed. Retake the capture.")

    def under(c):
        """Fade start that leaves solid background from this card's lower edge down: no half-hidden words between or below cards."""
        x, y, w, h = c["crop"]
        return c["at"][1] + round(h * c["width"] / w) - 85

    gauge = card("01", main[0], 71, 846)
    table = card("03", stock, 100, 852, width=880)
    modes = card("05clean", (rev[0][1] + 46, rev[1][0] - 46), 71, 1108)
    sizes = region("02clean", f0 - 174, f1 + 12, 71, 852)
    days_h = days[4][1] - days[0][0] + 44
    days_w = min(900, 950 * 1032 // days_h)  # Hindi rows are taller: keep the list above the pill
    history = region("07", days[0][0] - 22, days[4][1] + 22, 540 - days_w // 2, 852, width=days_w)
    named = [card("06", names[i], 115, 850 + i * 342, width=850) for i in range(3)]
    big_cards = [card("08", big[1], 71, 1100), card("08", big[2], 71, 1424, height=425)]

    shots = [
        shot("PETROL PUMP DIP CHART", ["Tank Dip in cm", "to Litres"],
             ["Type the dip and read the litres", "from your tank's dip chart."], "05clean",
             [gauge, card("01", main[1], 71, 1198), card("01", main[2], 71, 1460, height=345)],
             [pill("tick", "No account", 60, 1822), pill("file", "Charts are in the app", 1020, 1822, True)], fade=under(gauge)),
        shot("21 CHARTS  ·  10 TO 70 KL", ["Find the Chart", "for Your Tank"],
             ["Type 2 readings from your paper dip chart.", "The app finds the matching chart."], "02clean",
             [sizes, card("02", match, 71, 1296, height=510)],
             [pill("tick", "Check it with your own chart", 60, 1808)], fade=under(sizes)),
        shot("TODAY'S STOCK REPORT", ["Every Tank's Stock", "in One Report"],
             ["Litres in each tank and a total per product.", "Copy it or share it on WhatsApp."], "03",
             [table, region("03", stock[1] + 24, stock[1] + 190, 100, 868 + round((stock[1] - stock[0]) * 880 / 990), width=880)],
             [], headlineMax=1010, fade=under(table)),
        dict(eyebrow="ALL IN ONE", headline=["All You Need", "for Tank Dips"],
             subline=["For petrol pump dealers, managers and staff.", "Charts, stock and history in one place."],
             screen=raw("01"), cards=[], noPhone=True,
             tiles=[["target", "Dip to litres", "Decimals work, like 87.4"], ["repeat", "Litres to dip", "Before and after unloading"],
                    ["layers", "21 dip charts", "10, 15, 20, 50 and 70 KL"], ["sheet", "Today's stock", "With totals per product"],
                    ["file", "WhatsApp report", "Share your stock as text"], ["clock", "Stock history", "The last 7 days"],
                    ["tile", "Space left", "% full and litres free"], ["star", "Your own tanks", "Name each one"]],
             pills=[pill("tick", "No account", 60, 1700), pill("file", "Stock saved on phone", 1020, 1700, True)]),
        shot("LITRES TO DIP", ["Enter Litres,", "Get the Dip"],
             ["See the dip you should read,", "before and after a tanker unloads."], "05clean",
             [modes, card("05clean", rev[1], 71, 1254), card("05clean", rev[2], 71, 1518, height=345)],
             [], fade=under(modes)),
        shot("MY CHARTS", ["Only Your Tanks,", "Named Your Way"],
             ["Pick the charts used at your pump", "and name the product in each tank."], "06",
             named, [], fade=under(named[0])),
        shot("STOCK HISTORY", ["Look Back at", "the Last 7 Days"],
             ["Each day's stock report is saved on your phone.", "Open a day and share it again."], "07",
             [history],
             [pill("tick", "Saved automatically", 60, 1822)], fade=under(history)),
        shot("BIG NUMBERS", ["Easy to Read", "in Bright Light"],
             ["Dip and litres, 1.5 times larger.", "Light and dark theme."], "08dark",
             big_cards, [], fade=under(big_cards[0])),
    ]
    feature = dict(eyebrow="PETROL PUMP DIP CHART", headline=["Tank Dip in cm", "to Litres"],
                   subline="21 dip charts for 10 to 70 KL tanks.", chips=["Stock report", "Find my chart", "No account"],
                   icon="../icon-512.png",
                   cards=[card("01", main[0], 600, 44, width=392), card("01", main[1], 600, 196, width=392),
                          card("01", main[2], 600, 314, width=392, height=345)])
    return {"locale": loc, "theme": THEME, "feature": feature, "shots": shots}


def save(cfg, name):
    with open(os.path.join(HERE, name), "w", encoding="utf-8") as f:
        json.dump(cfg, f, ensure_ascii=False, indent=1)
    print(name)


if __name__ == "__main__":
    save(build(), "shots.json")
