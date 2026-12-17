"""Measure rendered keyboard geometry from the after-redesign screenshot.

Verifies: palette tokens, keycap height/width ratio, gaps, and that the
rendered keyboard matches the ThemeTokens budget (docs/01 section 3).
"""
from PIL import Image
from collections import Counter

img = Image.open(".artifacts/visual-verification/after-redesign.png").convert("RGB")
W, H = img.size
print(f"size: {W}x{H}")

px = img.load()

def hexc(c):
    return "#%02X%02X%02X" % c

# --- 1. Palette samples -------------------------------------------------
# Scan a horizontal line through the QWERTY row and a vertical line through
# a column between keys to find canvas / keycap / ink colours.
def most_common_in_row(y, x0, x1):
    c = Counter(px[x, y] for x in range(x0, x1))
    return c.most_common(3)

def most_common_in_col(x, y0, y1):
    c = Counter(px[x, y] for y in range(y0, y1))
    return c.most_common(3)

# toolbar band ~y 855/1560 of preview scaled; work in native pixels.
# Keyboard canvas starts just below the app: find the first row from the
# bottom-up that is not canvas-coloured, then sample.
canvas_sample = px[W // 2, H - 5]  # bottom edge = canvas
print("canvas(bottom):", hexc(canvas_sample))

# keycap: middle of the spacebar (widest key, easy to hit)
# scan bottom row band
# find rows: walk up from bottom, detect canvas-only rows (rows whose most
# common colour == canvas) to locate row bands.
def row_signature(y):
    c = Counter(px[x, y] for x in range(0, W, 4))
    return c.most_common(1)[0]

bands = []
in_key = False
start = 0
for y in range(H - 1, 0, -1):
    common, _count = row_signature(y)
    is_canvas = sum(abs(a - b) for a, b in zip(common, canvas_sample)) < 24
    if not is_canvas and not in_key:
        in_key, start = True, y
    elif is_canvas and in_key:
        in_key = False
        bands.append((y + 1, start))  # (top, bottom) going upward
if in_key:
    bands.append((0, start))

bands.reverse()
print("content bands (top,bottom,height):")
for t, b in bands:
    print(f"  y {t:4d}-{b:4d} h={b - t:4d}")
