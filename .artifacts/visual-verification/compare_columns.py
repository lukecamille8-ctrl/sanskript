"""Scan true keycap extents through key-center columns on both images.

Both images are 720px wide at density 2.0, so px == 0.5dp in both.
Columns chosen to pass through the horizontal CENTER of a key in each row.
"""
from PIL import Image

def scan(path, cols, y0, y1):
    img = Image.open(path).convert("RGB")
    W, H = img.size
    px = img.load()
    canvas = px[W // 2, H - 5]
    def is_canvas(c, tol=16):
        return sum(abs(a - b) for a, b in zip(c, canvas)) <= tol
    out = {}
    for label, x in cols.items():
        x = min(x, W - 1)
        runs, start = [], None
        for y in range(y0, min(y1, H)):
            k = not is_canvas(px[x, y])
            if k and start is None:
                start = y
            elif not k and start is not None:
                if y - start >= 6:
                    runs.append((start, y - 1, y - start))
                start = None
        if start is not None:
            runs.append((start, min(y1, H) - 1, min(y1, H) - start))
        out[label] = runs
    return out

# Column x that passes through a key centre for each row (same 10-col grid in both).
cols = {
    "number/x-col-180": 180,   # digit 3 / e centre
    "letters-col-180": 180,    # QWERTY e
    "asdf-col-211": 211,       # d / c centre
    "bottom-col-360": 360,     # spacebar centre
}

print("== OWNER REFERENCE ==")
for label, runs in scan("owner-reference.png", cols, 80, 521).items():
    print(f"  {label}: {[(t, b, f'{h}px={h/2}dp') for t, b, h in runs]}")
print("== OURS (after CR-0004) ==")
for label, runs in scan("after-cr0004.png", cols, 1000, 1640).items():
    print(f"  {label}: {[(t, b, f'{h}px={h/2}dp') for t, b, h in runs]}")
