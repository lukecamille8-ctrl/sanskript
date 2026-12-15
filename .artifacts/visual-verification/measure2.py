"""Precise keycap measurement: scan through the G key column and the QWERTY row."""
from PIL import Image

img = Image.open(".artifacts/visual-verification/after-redesign.png").convert("RGB")
W, H = img.size
px = img.load()
canvas = px[W // 2, H - 5]

def is_canvas(c, tol=16):
    return sum(abs(a - b) for a, b in zip(c, canvas)) <= tol

# Vertical scan through a key column. 'G' key: QWERTY row center y ~1164.
# G is 4th key of ASDF row: content starts at sidePadding; estimate x by
# scanning the ASDF row (y=1164) for key runs first.
def runs_along_row(y, min_len=6):
    runs, start = [], None
    for x in range(W):
        k = not is_canvas(px[x, y])
        if k and start is None:
            start = x
        elif not k and start is not None:
            if x - start >= min_len:
                runs.append((start, x - 1))
            start = None
    if start is not None:
        runs.append((start, W - 1))
    return runs

def runs_along_col(x, y0, y1, min_len=6):
    runs, start = [], None
    for y in range(y0, y1):
        k = not is_canvas(px[x, y])
        if k and start is None:
            start = y
        elif not k and start is not None:
            if y - start >= min_len:
                runs.append((start, y - 1))
            start = None
    if start is not None:
        runs.append((start, y1 - 1))
    return runs

# ASDF row scan at its vertical center (band 1220-1289 measured earlier → wait
# that was number/qwerty/asdf/zxcv/bottom = bands at 1046,1128,1220,1311,1401)
asdf_y = 1254
qwerty_y = 1163
print("ASDF row runs (x0,x1,w_px,w_dp):")
for r in runs_along_row(asdf_y):
    print(f"  {r[0]:4d}-{r[1]:4d} w={r[1]-r[0]+1:3d}px {((r[1]-r[0]+1)/2):5.1f}dp")
print("QWERTY row runs:")
for r in runs_along_row(qwerty_y):
    print(f"  {r[0]:4d}-{r[1]:4d} w={r[1]-r[0]+1:3d}px {((r[1]-r[0]+1)/2):5.1f}dp")

# Vertical scan through the D key (4th run of ASDF, safe glyph)
runs = runs_along_row(asdf_y)
if len(runs) >= 4:
    dx = (runs[3][0] + runs[3][1]) // 2
    print(f"\nVertical scan through x={dx} (D key), y 1040..1520:")
    for r in runs_along_col(dx, 1040, 1520):
        print(f"  {r[0]:4d}-{r[1]:4d} h={r[1]-r[0]+1:3d}px {((r[1]-r[0]+1)/2):5.1f}dp")

# Keycap colour sample at QWERTY row, inside a key
print("\nkeycap colour:", "#%02X%02X%02X" % px[runs[1][0] + 10, qwerty_y] if len(runs) > 1 else "n/a")
# Ink colour: darkest pixel inside the W key
best = (255, 255, 255)
for x in range(runs[1][0], runs[1][1]):
    for y in range(1130, 1200):
        c = px[x, y]
        if sum(c) < sum(best):
            best = c
print("ink colour (darkest in W key):", "#%02X%02X%02X" % best)
