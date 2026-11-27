#!/usr/bin/env python3
"""
Generates the Radha Rani app icon from one geometry definition:

  • Adaptive-icon vector layers (Android 8+):  res/drawable/ic_launcher_background.xml,
    res/drawable/ic_launcher_foreground.xml, res/drawable/ic_launcher_monochrome.xml
  • In-app logo vector:                         res/drawable/ic_app_icon.xml
  • Legacy PNG icons (Android 7.x):             res/mipmap-*/ic_launcher.png, ic_launcher_round.png
  • Play Store icon (512×512):                  design/play_store_icon.png

Design: a single peacock feather (mor pankh — Krishna's crown feather) in teal & gold
on a deep Krishna-blue background. Simple, bold, readable at small sizes.

Run from the project root:  python3 design/generate_icon.py
Requires only Pillow.
"""
import math
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")

# ───────────────────────────── Geometry (108-unit adaptive canvas) ─────────────────────────────

TILT_DEG = 28          # feather leans to the right
SAFE_RADIUS = 30.5     # keep artwork inside the 66-unit safe circle (radius 33)


def vane_outline(width_scale=1.0, n=160, fringe=True):
    """Peacock-feather vane: rounded top, tapering to the quill. Local units, y grows downward."""
    tip, base = -31.0, 14.0
    left, right = [], []
    for i in range(n + 1):
        t = i / n
        y = tip + (base - tip) * t
        w = 15.5 * math.sin(math.pi * t ** 0.6) ** 0.72 * width_scale
        if fringe:
            # Fine feathery edge, a little looser toward the base where barbs separate.
            w *= 1 + (0.008 + 0.035 * t) * math.sin(t * 110)
        sway = 1.0 * math.sin(math.pi * t)
        left.append((sway - w, y))
        right.append((sway + w, y))
    return left + right[::-1]


def barbs(n_per_side=8, width=0.5):
    """Thin barbs fanning out from the quill inside the lower vane."""
    out = []
    for side in (-1, 1):
        for i in range(n_per_side):
            t = i / (n_per_side - 1)
            y0 = -6 + 18 * t
            x0 = 1.0 * math.sin(math.pi * ((y0 + 31) / 45))
            length = 11 - 6 * t
            ang = math.radians(-48 + 14 * t)  # angled upward/outward
            x1 = x0 + side * length * math.cos(ang)
            y1 = y0 + length * math.sin(ang)
            nx, ny = -(y1 - y0), (x1 - x0)
            ln = math.hypot(nx, ny)
            nx, ny = nx / ln * width / 2, ny / ln * width / 2
            out.append([(x0 + nx, y0 + ny), (x1 + nx * 0.3, y1 + ny * 0.3), (x1 - nx * 0.3, y1 - ny * 0.3), (x0 - nx, y0 - ny)])
    return out


def ellipse(cx, cy, rx, ry, n=72):
    return [(cx + rx * math.cos(2 * math.pi * i / n), cy + ry * math.sin(2 * math.pi * i / n)) for i in range(n)]


def quill(width=1.6, n=48):
    """Quill running through the lower vane and curving out below it (thickened Bézier)."""
    p0, p1, p2 = (0.8, -6.0), (2.4, 18.0), (-2.8, 35.0)
    pts, normals = [], []
    for i in range(n + 1):
        t = i / n
        x = (1 - t) ** 2 * p0[0] + 2 * (1 - t) * t * p1[0] + t ** 2 * p2[0]
        y = (1 - t) ** 2 * p0[1] + 2 * (1 - t) * t * p1[1] + t ** 2 * p2[1]
        dx = 2 * (1 - t) * (p1[0] - p0[0]) + 2 * t * (p2[0] - p1[0])
        dy = 2 * (1 - t) * (p1[1] - p0[1]) + 2 * t * (p2[1] - p1[1])
        length = math.hypot(dx, dy)
        w = width * (1 - 0.55 * t) / 2  # tapers toward the end
        pts.append((x, y))
        normals.append((-dy / length * w, dx / length * w))
    a = [(x + nx, y + ny) for (x, y), (nx, ny) in zip(pts, normals)]
    b = [(x - nx, y - ny) for (x, y), (nx, ny) in zip(pts, normals)]
    return a + b[::-1]


EYE = (0.0, -16.0)
LOCAL = {
    "vane_glow": vane_outline(1.07, fringe=False),
    "vane": vane_outline(1.0),
    "quill": quill(),
    "eye_gold": ellipse(EYE[0] + 1.3, EYE[1], 7.8, 9.8),
    "eye_teal": ellipse(EYE[0] + 1.3, EYE[1] + 0.3, 6.0, 7.7),
    "eye_blue": ellipse(EYE[0] + 1.3, EYE[1] + 0.9, 4.2, 5.5),
    "eye_core": ellipse(EYE[0] + 1.3, EYE[1] + 1.4, 2.4, 3.2),
    "highlight": ellipse(EYE[0], EYE[1] - 2.0, 1.0, 1.0, 24),
}
BARBS_LOCAL = barbs()


def build_transform():
    th = math.radians(TILT_DEG)

    def rot(p):
        x, y = p
        return (x * math.cos(th) - y * math.sin(th), x * math.sin(th) + y * math.cos(th))

    all_pts = [rot(p) for k in ("vane_glow", "quill") for p in LOCAL[k]]
    cx = (min(p[0] for p in all_pts) + max(p[0] for p in all_pts)) / 2
    cy = (min(p[1] for p in all_pts) + max(p[1] for p in all_pts)) / 2
    radius = max(math.hypot(p[0] - cx, p[1] - cy) for p in all_pts)
    k = SAFE_RADIUS / radius

    def tf(p):
        x, y = rot(p)
        return (54 + (x - cx) * k, 54 + (y - cy) * k)

    return tf


TF = build_transform()
SHAPES = {name: [TF(p) for p in pts] for name, pts in LOCAL.items()}
BARBS = [[TF(p) for p in b] for b in BARBS_LOCAL]
TIP, BASE = TF((0, -31)), TF((0, 14))
QUILL_START, QUILL_END = TF((0.8, -6)), TF((-2.8, 35))
EYE_TOP, EYE_BOTTOM = TF((0, -26.6)), TF((0, -5.4))
EYE_CENTER = TF(EYE)

# Colours (ARGB hex)
BG_STOPS = [(0.0, "#FF3D56CF"), (0.55, "#FF22338A"), (1.0, "#FF0D1442")]
HALO_STOPS = [(0.0, "#55FFD978"), (0.6, "#14FFD978"), (1.0, "#00FFD978")]
VANE_STOPS = [(0.0, "#FF2FD3A4"), (0.55, "#FF12998A"), (1.0, "#FF0A5F63")]
QUILL_STOPS = [(0.0, "#FFFFE6A3"), (1.0, "#FFE8A93A")]
GOLD_STOPS = [(0.0, "#FFFFD86B"), (1.0, "#FFF29E1F")]
TEAL_STOPS = [(0.0, "#FF17C2B4"), (1.0, "#FF0B847D")]
BLUE_STOPS = [(0.0, "#FF3D5FEA"), (1.0, "#FF1D2F99")]

# ───────────────────────────── Vector (XML) output ─────────────────────────────


def path_data(points, dx=0.0, dy=0.0):
    pts = [f"{x + dx:.2f},{y + dy:.2f}" for x, y in points]
    return "M" + pts[0] + " L" + " ".join(pts[1:]) + " Z"


def lin(p0, p1, stops):
    items = "\n".join(
        f'                <item android:offset="{o}" android:color="{c}" />' for o, c in stops)
    return (f'            <gradient android:type="linear" android:startX="{p0[0]:.2f}" android:startY="{p0[1]:.2f}"'
            f' android:endX="{p1[0]:.2f}" android:endY="{p1[1]:.2f}">\n{items}\n            </gradient>')


def rad(c, r, stops):
    items = "\n".join(
        f'                <item android:offset="{o}" android:color="{c_}" />' for o, c_ in stops)
    return (f'            <gradient android:type="radial" android:centerX="{c[0]:.2f}" android:centerY="{c[1]:.2f}"'
            f' android:gradientRadius="{r}">\n{items}\n            </gradient>')


def gpath(points, gradient, dx=0.0, dy=0.0):
    return (f'    <path android:pathData="{path_data(points, dx, dy)}">\n'
            f'        <aapt:attr name="android:fillColor">\n{gradient}\n        </aapt:attr>\n    </path>')


def spath(points, color, dx=0.0, dy=0.0, alpha=None):
    a = f' android:fillAlpha="{alpha}"' if alpha is not None else ""
    return f'    <path android:pathData="{path_data(points, dx, dy)}" android:fillColor="{color}"{a} />'


def shift(p, dx, dy):
    return (p[0] + dx, p[1] + dy)


SQUARE = [(0, 0), (108, 0), (108, 108), (0, 108)]


def background_paths(dx=0.0, dy=0.0):
    return [
        gpath(SQUARE, rad(shift((54, 34), dx, dy), 86, BG_STOPS), dx, dy),
        gpath(ellipse(EYE_CENTER[0], EYE_CENTER[1], 34, 34), rad(shift(EYE_CENTER, dx, dy), 34, HALO_STOPS), dx, dy),
    ]


def foreground_paths(dx=0.0, dy=0.0):
    s = SHAPES
    return [
        spath(s["vane_glow"], "#FF6FF2C9", dx, dy, alpha=0.22),
        gpath(s["vane"], lin(shift(TIP, dx, dy), shift(BASE, dx, dy), VANE_STOPS), dx, dy),
        *[spath(b, "#FFBFFFF0", dx, dy, alpha=0.28) for b in BARBS],
        gpath(s["quill"], lin(shift(QUILL_START, dx, dy), shift(QUILL_END, dx, dy), QUILL_STOPS), dx, dy),
        gpath(s["eye_gold"], lin(shift(EYE_TOP, dx, dy), shift(EYE_BOTTOM, dx, dy), GOLD_STOPS), dx, dy),
        gpath(s["eye_teal"], lin(shift(EYE_TOP, dx, dy), shift(EYE_BOTTOM, dx, dy), TEAL_STOPS), dx, dy),
        gpath(s["eye_blue"], lin(shift(EYE_TOP, dx, dy), shift(EYE_BOTTOM, dx, dy), BLUE_STOPS), dx, dy),
        spath(s["eye_core"], "#FF0B1240", dx, dy),
        spath(s["highlight"], "#FFFFFFFF", dx, dy, alpha=0.9),
    ]


def vector(paths, size_dp, viewport):
    body = "\n".join(paths)
    return f'''<?xml version="1.0" encoding="utf-8"?>
<!-- Generated by design/generate_icon.py — edit the script, not this file. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="{size_dp}dp"
    android:height="{size_dp}dp"
    android:viewportWidth="{viewport}"
    android:viewportHeight="{viewport}">
{body}
</vector>
'''


def monochrome():
    """Single-colour silhouette for Android 13 themed icons (eye drawn as a ring)."""
    s = SHAPES
    ring = path_data(s["vane"]) + " " + path_data(s["eye_teal"])
    return f'''<?xml version="1.0" encoding="utf-8"?>
<!-- Generated by design/generate_icon.py — edit the script, not this file. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path android:fillType="evenOdd" android:fillColor="#FFFFFFFF" android:pathData="{ring}" />
    <path android:fillColor="#FFFFFFFF" android:pathData="{path_data(s["eye_blue"])}" />
    <path android:fillColor="#FFFFFFFF" android:pathData="{path_data(s["quill"])}" />
</vector>
'''


# ───────────────────────────── Raster (PNG) output ─────────────────────────────

RENDER = 1536            # px for the full 108-unit canvas
U = RENDER / 108.0


def hex_rgba(h):
    h = h.lstrip("#")
    a, r, g, b = (int(h[i:i + 2], 16) for i in (0, 2, 4, 6))
    return r, g, b, a


def lut(stops):
    tables = [[], [], [], []]
    cols = [(o, hex_rgba(c)) for o, c in stops]
    for v in range(256):
        t = v / 255
        for (o0, c0), (o1, c1) in zip(cols, cols[1:]):
            if o0 <= t <= o1:
                f = 0 if o1 == o0 else (t - o0) / (o1 - o0)
                c = tuple(round(c0[i] + (c1[i] - c0[i]) * f) for i in range(4))
                break
        else:
            c = cols[-1][1] if t > cols[-1][0] else cols[0][1]
        for i in range(4):
            tables[i].append(c[i])
    return tables


def colorize(gray, stops):
    t = lut(stops)
    return Image.merge("RGBA", [gray.point(t[i]) for i in range(4)])


def radial_fill(center, radius, stops):
    r = max(1, int(radius * U))
    # PIL's radial gradient reaches only 179 at its edge; rescale so 255 lands exactly at the radius.
    g = Image.radial_gradient("L").point(lambda v: min(255, round(v * 255 / 179)))
    g = g.resize((2 * r, 2 * r), Image.BILINEAR)
    canvas = Image.new("L", (RENDER, RENDER), 255)
    canvas.paste(g, (int(center[0] * U) - r, int(center[1] * U) - r))
    return colorize(canvas, stops)


def linear_fill(p0, p1, stops):
    x0, y0, x1, y1 = p0[0] * U, p0[1] * U, p1[0] * U, p1[1] * U
    length = max(1.0, math.hypot(x1 - x0, y1 - y0))
    big = int(RENDER * 3)
    col = bytes(
        max(0, min(255, int((y - (big / 2 - length / 2)) / length * 255))) for y in range(big))
    g = Image.frombytes("L", (1, big), col).resize((big, big), Image.NEAREST)
    angle = math.degrees(math.atan2(x1 - x0, y1 - y0))  # rotate +y axis onto p0→p1
    g = g.rotate(angle, resample=Image.BILINEAR)
    mx, my = (x0 + x1) / 2, (y0 + y1) / 2
    left, top = int(big / 2 - mx), int(big / 2 - my)
    return colorize(g.crop((left, top, left + RENDER, top + RENDER)), stops)


def solid_fill(color, alpha=1.0):
    r, g, b, a = hex_rgba(color)
    return Image.new("RGBA", (RENDER, RENDER), (r, g, b, int(a * alpha)))


def mask(points):
    m = Image.new("L", (RENDER, RENDER), 0)
    ImageDraw.Draw(m).polygon([(x * U, y * U) for x, y in points], fill=255)
    return m


def layer(canvas, fill, points):
    m = mask(points)
    a = fill.getchannel("A")
    a = Image.composite(a, Image.new("L", a.size, 0), m)
    fill = fill.copy()
    fill.putalpha(a)
    canvas.alpha_composite(fill)


def render_full():
    c = Image.new("RGBA", (RENDER, RENDER), (0, 0, 0, 0))
    s = SHAPES
    layer(c, radial_fill((54, 34), 86, BG_STOPS), SQUARE)
    layer(c, radial_fill(EYE_CENTER, 34, HALO_STOPS), ellipse(EYE_CENTER[0], EYE_CENTER[1], 34, 34))
    layer(c, solid_fill("#FF6FF2C9", 0.22), s["vane_glow"])
    layer(c, linear_fill(TIP, BASE, VANE_STOPS), s["vane"])
    for b in BARBS:
        layer(c, solid_fill("#FFBFFFF0", 0.28), b)
    layer(c, linear_fill(QUILL_START, QUILL_END, QUILL_STOPS), s["quill"])
    layer(c, linear_fill(EYE_TOP, EYE_BOTTOM, GOLD_STOPS), s["eye_gold"])
    layer(c, linear_fill(EYE_TOP, EYE_BOTTOM, TEAL_STOPS), s["eye_teal"])
    layer(c, linear_fill(EYE_TOP, EYE_BOTTOM, BLUE_STOPS), s["eye_blue"])
    layer(c, solid_fill("#FF0B1240"), s["eye_core"])
    layer(c, solid_fill("#FFFFFFFF", 0.9), s["highlight"])
    return c


def legacy_icons(full):
    # The adaptive icon shows the centre 72 of 108 units; legacy icons use the same crop.
    crop = int(18 * U)
    art = full.crop((crop, crop, RENDER - crop, RENDER - crop))
    n = art.size[0]
    sq = Image.new("L", (n, n), 0)
    margin = int(n * 0.04)
    ImageDraw.Draw(sq).rounded_rectangle((margin, margin, n - margin, n - margin), radius=int(n * 0.22), fill=255)
    rd = Image.new("L", (n, n), 0)
    ImageDraw.Draw(rd).ellipse((margin, margin, n - margin, n - margin), fill=255)

    def masked(m):
        out = Image.new("RGBA", (n, n), (0, 0, 0, 0))
        out.paste(art, (0, 0), m)
        return out

    square, round_ = masked(sq), masked(rd)
    sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
    for density, px in sizes.items():
        folder = os.path.join(RES, f"mipmap-{density}")
        os.makedirs(folder, exist_ok=True)
        square.resize((px, px), Image.LANCZOS).save(os.path.join(folder, "ic_launcher.png"))
        round_.resize((px, px), Image.LANCZOS).save(os.path.join(folder, "ic_launcher_round.png"))

    # Play Store: full-bleed square, 512 px (Play applies its own mask).
    art.resize((512, 512), Image.LANCZOS).save(os.path.join(ROOT, "design", "play_store_icon.png"))
    # A large preview for reviewing the design.
    square.resize((512, 512), Image.LANCZOS).save(os.path.join(ROOT, "design", "icon_preview.png"))


def main():
    drawable = os.path.join(RES, "drawable")
    with open(os.path.join(drawable, "ic_launcher_background.xml"), "w") as f:
        f.write(vector(background_paths(), 108, 108))
    with open(os.path.join(drawable, "ic_launcher_foreground.xml"), "w") as f:
        f.write(vector(foreground_paths(), 108, 108))
    with open(os.path.join(drawable, "ic_launcher_monochrome.xml"), "w") as f:
        f.write(monochrome())
    # In-app logo: the visible 72-unit square of the adaptive icon.
    with open(os.path.join(drawable, "ic_app_icon.xml"), "w") as f:
        f.write(vector(background_paths(-18, -18) + foreground_paths(-18, -18), 72, 72))
    legacy_icons(render_full())
    print("Icon generated.")


if __name__ == "__main__":
    main()
