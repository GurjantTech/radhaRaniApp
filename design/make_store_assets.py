#!/usr/bin/env python3
"""
Builds Google Play listing graphics for Radha Rani.

Input : <OUT>/source_screenshots/*.png  — raw 1080×2414 phone screenshots
Output: <OUT>/phone_screenshots/01_….png — 1080×1920 promotional screenshots
        <OUT>/feature_graphic_1024x500.png
        <OUT>/app_icon_512.png

Usage:  python3 design/make_store_assets.py /path/to/PlayStoreScreenshots/RadhaRani
Requires Pillow (with raqm for Devanagari).
"""
import os
import sys
from PIL import Image, ImageDraw, ImageFilter, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "store")
SRC = os.path.join(OUT, "source_screenshots")

BOLD = ("/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc", 0)
REGULAR = ("/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc", 0)
DEVANAGARI = ("/usr/share/fonts/truetype/lohit-devanagari/Lohit-Devanagari.ttf", 0)

# Device status bar / navigation bar (px) cropped from the raw screenshots.
STATUS_BAR, NAV_BAR_TOP = 121, 2282

W, H = 1080, 1920

SLIDES = [
    ("01_home", "Krishna stories for\nlittle hearts",
     "Moral stories, bhajans & mantras — made with love", ("#1B2A6B", "#3B4FC4"), "#FFCF6B"),
    ("02_feed", "Stories that teach\nkindness & courage",
     "Hand-picked videos with Krishna's wisdom", ("#7A2E00", "#E8892A"), "#FFF1D6"),
    ("03_shorts", "Bite-size Shorts\nkids love",
     "Quick stories & bhajans — Latest or Popular", ("#8E1F5B", "#FF7A59"), "#FFE0EA"),
    ("05_jaap", "Chant with your own\n108-bead mala",
     "Radhe Radhe & 4 more mantras, with daily counts", ("#2E1065", "#7B4FE0"), "#E4D8FF"),
    ("06_info", "Learn what every\nmantra means",
     "Word-by-word meanings, stories & how to chant", ("#8E1F5B", "#E05A8E"), "#FFD1DF"),
    ("04_player", "Watch, save\n& share",
     "Views, likes and one-tap favourites", ("#00403A", "#11A08F"), "#BDF2E8"),
    ("07_favs", "Keep the videos\nyou love",
     "Your favourites are always one tap away", ("#6B1240", "#8A47D6"), "#F1E6FF"),
    ("08_onboard", "A joyful world\nof bhakti",
     "Simple, colourful and made for young devotees", ("#0F1A52", "#4B3FB0"), "#FFCF6B"),
]


def font(spec, size):
    path, index = spec
    return ImageFont.truetype(path, size, index=index)


def hex_rgb(h, a=255):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def vertical_gradient(size, top, bottom):
    w, h = size
    img = Image.new("RGBA", size)
    d = ImageDraw.Draw(img)
    t, b = hex_rgb(top), hex_rgb(bottom)
    for y in range(h):
        f = y / (h - 1)
        d.line([(0, y), (w, y)], fill=tuple(round(t[i] + (b[i] - t[i]) * f) for i in range(4)))
    return img


def glow(canvas, center, radius, color, alpha, blur):
    layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    ImageDraw.Draw(layer).ellipse(
        (center[0] - radius, center[1] - radius, center[0] + radius, center[1] + radius),
        fill=hex_rgb(color, alpha))
    canvas.alpha_composite(layer.filter(ImageFilter.GaussianBlur(blur)))


def sparkles(canvas, points, color="#FFFFFF"):
    d = ImageDraw.Draw(canvas)
    for x, y, r, a in points:
        d.ellipse((x - r, y - r, x + r, y + r), fill=hex_rgb(color, a))


def rounded_mask(size, radius):
    m = Image.new("L", size, 0)
    ImageDraw.Draw(m).rounded_rectangle((0, 0, size[0] - 1, size[1] - 1), radius=radius, fill=255)
    return m


def phone(canvas, shot_path, x, y, screen_w, rotate=0.0):
    """Draws the screenshot inside a slim phone frame with a soft shadow."""
    raw = Image.open(shot_path).convert("RGBA")
    screen = raw.crop((0, STATUS_BAR, raw.width, NAV_BAR_TOP))
    screen_h = round(screen_w * screen.height / screen.width)
    screen = screen.resize((screen_w, screen_h), Image.LANCZOS)

    bezel = max(10, screen_w // 48)
    fw, fh = screen_w + 2 * bezel, screen_h + 2 * bezel
    radius = screen_w // 11

    device = Image.new("RGBA", (fw, fh), (0, 0, 0, 0))
    ImageDraw.Draw(device).rounded_rectangle((0, 0, fw - 1, fh - 1), radius=radius + bezel, fill=hex_rgb("#0A0E26"))
    ImageDraw.Draw(device).rounded_rectangle((2, 2, fw - 3, fh - 3), radius=radius + bezel - 2,
                                             outline=hex_rgb("#FFFFFF", 40), width=2)
    device.paste(screen, (bezel, bezel), rounded_mask(screen.size, radius))
    # punch-hole camera
    cx, cy, cr = fw // 2, bezel + max(14, screen_w // 40), max(6, screen_w // 70)
    ImageDraw.Draw(device).ellipse((cx - cr, cy - cr, cx + cr, cy + cr), fill=(8, 8, 12, 255))

    if rotate:
        device = device.rotate(rotate, resample=Image.BICUBIC, expand=True)

    shadow = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    sm = Image.new("L", device.size, 0)
    sm.paste(device.getchannel("A").point(lambda a: 150 if a > 0 else 0))
    shadow.paste((0, 0, 0, 255), (x + 10, y + 34), sm)
    canvas.alpha_composite(shadow.filter(ImageFilter.GaussianBlur(36)))
    canvas.alpha_composite(device, (x, y))


def draw_centered(d, text, y, fnt, fill, line_gap=10):
    for line in text.split("\n"):
        w = d.textlength(line, font=fnt)
        d.text(((W - w) / 2, y), line, font=fnt, fill=fill)
        y += fnt.size + line_gap
    return y


def brand_row(canvas, y, accent):
    icon = Image.open(os.path.join(OUT, "app_icon_512.png")).convert("RGBA").resize((64, 64), Image.LANCZOS)
    icon.putalpha(Image.composite(icon.getchannel("A"), Image.new("L", icon.size, 0), rounded_mask(icon.size, 16)))
    f = font(BOLD, 34)
    d = ImageDraw.Draw(canvas)
    label = "Radha Rani"
    total = 64 + 16 + d.textlength(label, font=f)
    x = (W - total) / 2
    canvas.alpha_composite(icon, (int(x), y))
    d.text((x + 80, y + 10), label, font=f, fill=hex_rgb(accent))


def make_slide(index, name, headline, sub, colors, accent):
    canvas = vertical_gradient((W, H), colors[0], colors[1])
    glow(canvas, (W * 0.85, 260), 320, "#FFFFFF", 50, 120)
    glow(canvas, (W * 0.1, H * 0.55), 300, accent, 60, 140)
    glow(canvas, (W / 2, H * 0.75), 420, "#000000", 60, 160)
    # Keep sparkles in the margins, clear of the headline and subline.
    sparkles(canvas, [(48, 150, 4, 150), (1030, 130, 3, 140), (40, 470, 3, 110), (1040, 500, 5, 120),
                      (70, 780, 3, 90), (1010, 860, 4, 100)], accent)

    brand_row(canvas, 64, accent)
    d = ImageDraw.Draw(canvas)
    y = draw_centered(d, headline, 160, font(BOLD, 76), (255, 255, 255, 255), line_gap=6)
    draw_centered(d, sub, y + 30, font(REGULAR, 36), (255, 255, 255, 215))

    phone(canvas, os.path.join(SRC, f"{name}.png"), x=(W - 780) // 2, y=y + 110, screen_w=760)
    path = os.path.join(OUT, "phone_screenshots", f"{index:02d}_{name.split('_', 1)[1]}.png")
    canvas.convert("RGB").save(path, optimize=True)
    return path


def make_feature_graphic():
    fw, fh = 1024, 500
    canvas = vertical_gradient((fw, fh), "#0E1547", "#2A3F9E")
    glow(canvas, (760, 240), 260, "#FFCF6B", 70, 110)
    glow(canvas, (120, 420), 200, "#E8457C", 60, 110)
    sparkles(canvas, [(60, 60, 3, 160), (470, 40, 2, 140), (980, 70, 3, 150), (520, 460, 3, 120), (300, 470, 2, 120)],
             "#FFE8A3")

    icon = Image.open(os.path.join(OUT, "app_icon_512.png")).convert("RGBA").resize((150, 150), Image.LANCZOS)
    icon.putalpha(Image.composite(icon.getchannel("A"), Image.new("L", icon.size, 0), rounded_mask(icon.size, 38)))
    canvas.alpha_composite(icon, (64, 92))

    d = ImageDraw.Draw(canvas)
    d.text((64, 262), "Radha Rani", font=font(BOLD, 64), fill=(255, 255, 255, 255))
    d.text((66, 352), "Krishna stories · Bhajans · Mantra Jaap", font=font(REGULAR, 23), fill=hex_rgb("#FFCF6B"))
    d.text((66, 396), "राधे राधे", font=font(DEVANAGARI, 30), fill=(255, 255, 255, 200))

    # Two tilted phones on the right, cropped by the edge.
    tmp = Image.new("RGBA", (fw, fh), (0, 0, 0, 0))
    phone(tmp, os.path.join(SRC, "05_jaap.png"), x=805, y=70, screen_w=230, rotate=-8)
    phone(tmp, os.path.join(SRC, "01_home.png"), x=610, y=40, screen_w=250, rotate=6)
    canvas.alpha_composite(tmp)
    path = os.path.join(OUT, "feature_graphic_1024x500.png")
    canvas.convert("RGB").save(path, optimize=True)
    return path


def diagonal_gradient(size, stops):
    """Left→right gradient through several colours."""
    w, h = size
    img = Image.new("RGBA", size)
    d = ImageDraw.Draw(img)
    cols = [(o, hex_rgb(c)) for o, c in stops]
    for x in range(w):
        t = x / (w - 1)
        for (o0, c0), (o1, c1) in zip(cols, cols[1:]):
            if o0 <= t <= o1:
                f = (t - o0) / (o1 - o0)
                c = tuple(round(c0[i] + (c1[i] - c0[i]) * f) for i in range(4))
                break
        d.line([(x, 0), (x, h)], fill=c)
    return img


def feather_eyes(canvas, center, scale, alpha):
    """Faint peacock-feather 'eye' watermark."""
    layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    cx, cy = center
    for rx, ry, col in [(1.0, 1.25, "#2FD3A4"), (0.78, 0.98, "#FFCF6B"), (0.6, 0.76, "#17C2B4"),
                        (0.42, 0.55, "#3D5FEA"), (0.22, 0.3, "#0B1240")]:
        d.ellipse((cx - rx * scale, cy - ry * scale, cx + rx * scale, cy + ry * scale), fill=hex_rgb(col, alpha))
    canvas.alpha_composite(layer.filter(ImageFilter.GaussianBlur(2)))


def card_from(shot, box, width, radius=26):
    """Crops a card (e.g. a Shorts tile) from a raw screenshot and rounds its corners."""
    img = Image.open(os.path.join(SRC, shot)).convert("RGBA").crop(box)
    h = round(width * img.height / img.width)
    img = img.resize((width, h), Image.LANCZOS)
    img.putalpha(rounded_mask(img.size, radius))
    framed = Image.new("RGBA", (width + 8, h + 8), (0, 0, 0, 0))
    ImageDraw.Draw(framed).rounded_rectangle((0, 0, width + 7, h + 7), radius=radius + 4, fill=(255, 255, 255, 235))
    framed.alpha_composite(img, (4, 4))
    return framed


def place(canvas, img, x, y, rotate=0.0, shadow=True):
    if rotate:
        img = img.rotate(rotate, resample=Image.BICUBIC, expand=True)
    if shadow:
        sh = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
        sh.paste((0, 0, 0, 255), (x + 6, y + 18), img.getchannel("A").point(lambda a: 140 if a else 0))
        canvas.alpha_composite(sh.filter(ImageFilter.GaussianBlur(18)))
    canvas.alpha_composite(img, (x, y))


def pill(canvas, x, y, text, fnt, fg, bg, pad_x=16, pad_y=7):
    """Translucent rounded label; drawn on its own layer so the background blends properly."""
    d = ImageDraw.Draw(canvas)
    w = d.textlength(text, font=fnt)
    h = fnt.size + 2 * pad_y
    layer = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
    ld = ImageDraw.Draw(layer)
    ld.rounded_rectangle((x, y, x + w + 2 * pad_x, y + h), radius=h // 2, fill=bg,
                         outline=hex_rgb("#FFCF6B", 90), width=2)
    canvas.alpha_composite(layer)
    ImageDraw.Draw(canvas).text((x + pad_x, y + pad_y - fnt.size * 0.12), text, font=fnt, fill=fg)
    return x + w + 2 * pad_x


def make_feature_graphic_v2():
    fw, fh = 1024, 500
    canvas = diagonal_gradient((fw, fh), [(0.0, "#0B1240"), (0.5, "#22338A"), (1.0, "#5B2F9E")])
    glow(canvas, (800, 250), 240, "#FFCF6B", 55, 100)
    glow(canvas, (90, 470), 180, "#E8457C", 55, 100)
    feather_eyes(canvas, (985, 70), 85, 28)
    feather_eyes(canvas, (560, 470), 55, 18)
    sparkles(canvas, [(40, 40, 3, 170), (430, 30, 2, 150), (600, 90, 2, 130), (990, 460, 3, 150),
                      (470, 470, 2, 120), (330, 60, 2, 120)], "#FFE8A3")

    # Right: real Shorts thumbnails fanned out, icon in front.
    left_card = card_from("03_shorts.png", (68, 1152, 512, 1944), 170)
    right_card = card_from("03_shorts.png", (568, 1272, 1012, 2064), 170)
    feat = card_from("02_feed.png", (60, 420, 1020, 960), 250, radius=22)
    place(canvas, left_card, 590, 70, rotate=12)
    place(canvas, right_card, 772, 74, rotate=-12)
    place(canvas, feat, 645, 250, rotate=-3)

    icon = Image.open(os.path.join(OUT, "app_icon_512.png")).convert("RGBA").resize((118, 118), Image.LANCZOS)
    icon.putalpha(Image.composite(icon.getchannel("A"), Image.new("L", icon.size, 0), rounded_mask(icon.size, 30)))
    ring = Image.new("RGBA", (146, 146), (0, 0, 0, 0))
    ImageDraw.Draw(ring).rounded_rectangle((0, 0, 145, 145), radius=40, fill=hex_rgb("#FFCF6B"))
    ImageDraw.Draw(ring).rounded_rectangle((5, 5, 140, 140), radius=36, fill=hex_rgb("#0E1547"))
    ring.alpha_composite(icon, (14, 14))
    place(canvas, ring, 520, 300)

    # Left: copy
    d = ImageDraw.Draw(canvas)
    pill(canvas, 60, 92, "राधे राधे", font(DEVANAGARI, 24), hex_rgb("#FFE8A3"), hex_rgb("#FFFFFF", 30))
    d = ImageDraw.Draw(canvas)
    d.text((58, 140), "Radha Rani", font=font(BOLD, 76), fill=(255, 255, 255, 255))
    d.text((62, 248), "Krishna stories, bhajans & mantras", font=font(REGULAR, 26), fill=hex_rgb("#FFFFFF", 225))
    d.text((62, 284), "for little devotees", font=font(REGULAR, 26), fill=hex_rgb("#FFFFFF", 225))
    x = 60
    for label in ("Moral Stories", "Shorts", "Mantra Jaap"):
        x = pill(canvas, x, 346, label, font(BOLD, 20), hex_rgb("#FFCF6B"), hex_rgb("#FFFFFF", 26)) + 10

    path = os.path.join(OUT, "feature_graphic_v2_1024x500.png")
    canvas.convert("RGB").save(path, optimize=True)
    return path


def main():
    os.makedirs(os.path.join(OUT, "phone_screenshots"), exist_ok=True)
    # App icon (generated by generate_icon.py)
    Image.open(os.path.join(HERE, "play_store_icon.png")).convert("RGBA").save(os.path.join(OUT, "app_icon_512.png"))
    for i, (name, headline, sub, colors, accent) in enumerate(SLIDES, start=1):
        print(make_slide(i, name, headline, sub, colors, accent))
    print(make_feature_graphic())
    print(make_feature_graphic_v2())


if __name__ == "__main__":
    main()
