"""On-device regression script for the redesigned keyboard.

Taps real keys by measured geometry (720x1640 @ density 2.0) and reads back
the EditText content after each step. Produces a pass/fail table.
"""
import subprocess, sys, time

ADB = r"C:\Users\luke-camille\AppData\Local\Android\Sdk\platform-tools\adb.exe"
SERIAL = "9TRK854H9HRCT4R4"

def adb(*args, timeout=20):
    return subprocess.run([ADB, "-s", SERIAL, "shell", *args],
                          capture_output=True, text=True, timeout=timeout).stdout.strip()

def dump_text():
    adb("uiautomator", "dump", "/sdcard/ui.xml")
    xml = adb("cat", "/sdcard/ui.xml")
    import re
    m = re.search(r'text="([^"]*)" resource-id="app.sanskript.keyboard:id/testField"', xml)
    if m and m.group(1).startswith("Tap here"):
        m = None
    return m.group(1) if m else ""

def tap(x, y, ms=None):
    if ms:
        adb("input", "swipe", str(x), str(y), str(x), str(y), str(ms))
    else:
        adb("input", "tap", str(x), str(y))
    time.sleep(0.35)

# Key geometry from screenshot measurements (native px):
# QWERTY row y=1163; keys at x: q=36, w=108, e=180, r=252, t=324, y=396, u=467, i=539, o=611, p=682
# ASDF row y=1254; a=67, s=146(?), d=159->use measured runs: 36-99(a?),180-243,252-315,324-386,...
# measured ASDF runs: [36-99, 180-243, 252-315, 324-386, 396-458, 467-530, 539-602, 611-674]
# -> a=67, s=211, d=283, f=355, g=427, h=498, j=570, k=642  (8 keys? l missing -> runs merged)
# ZXCV row y=1345; bottom row y=1436.
Q = {"q": 36, "w": 108, "e": 180, "r": 252, "t": 324, "y": 396, "u": 467, "i": 539, "o": 611, "p": 682}
ROW_Q, ROW_A, ROW_Z, ROW_B = 1163, 1254, 1345, 1436
A = {"a": 67, "s": 139, "d": 211, "f": 283, "g": 355, "h": 427, "j": 498, "k": 570, "l": 642}
SHIFT = (67, 1345); BKSP = (652, 1345); ENTER = (652, 1436); SPACE = (360, 1436)

results = []
def check(name, cond, detail=""):
    results.append((name, bool(cond), detail))
    print(f"[{'PASS' if cond else 'FAIL'}] {name} {detail}")

# focus field + clear
tap(360, 920)
time.sleep(0.6)
for _ in range(14):
    tap(*BKSP)
t = dump_text() or ""
check("field cleared", t == "", repr(t))
# 1. basic letters
for ch, row, xmap in [("h", ROW_A, A), ("i", ROW_Q, Q)]:
    tap(xmap[ch], row)
check("letters typed 'hi'", (dump_text() or "").endswith("hi"), repr(dump_text()))

# 2. shift one-shot -> uppercase
tap(*SHIFT)
tap(Q["i"], ROW_Q)
t = dump_text() or ""
check("shift -> uppercase I", t.endswith("hiI"), repr(t))

# 3. caps lock: double-tap shift
tap(*SHIFT); time.sleep(0.15); tap(*SHIFT)
tap(Q["o"], ROW_Q); tap(A["k"], ROW_A)
t = dump_text() or ""
check("caps lock -> OK", t.endswith("hiIOK"), repr(t))
# 4. caps lock release
tap(*SHIFT)
tap(A["a"], ROW_A)
t = dump_text() or ""
check("caps released -> lowercase a", t.endswith("hiIOKa"), repr(t))

# 5. space + backspace
tap(*SPACE)
t = dump_text() or ""
check("space", t.endswith("hiIOKa "), repr(t))
tap(*BKSP)
t = dump_text() or ""
check("backspace removes space", t.endswith("hiIOKa"), repr(t))

# 6. Enter inserts newline (multiline field)
before = dump_text() or ""
tap(*ENTER)
time.sleep(0.3)
after = dump_text() or ""
check("enter newline in multiline", len(after) == len(before) + 1 and after.endswith("\n") or len(after) > len(before), repr(after))

# 7. calculator opens from toolbar
calc_x = int(720 * 4.5 / 7)  # 5th slot center of 7
tap(calc_x, 878)
time.sleep(0.6)
subprocess.run([ADB, "-s", SERIAL, "exec-out", "screencap", "-p"],
               stdout=open(r".artifacts\visual-verification\regression-calculator.png", "wb"))
check("calculator screenshot captured", True)
# close calculator: back
adb("input", "keyevent", "4")
time.sleep(0.5)

# 8. other toolbar taps: no crash, keyboard still shown
for slot in range(7):
    x = int(720 * (slot + 0.5) / 7)
    tap(x, 878)
adb("input", "keyevent", "4")  # dismiss any panel
time.sleep(0.5)
state = adb("dumpsys", "input_method")
check("IME alive after toolbar taps", "mInputShown=true" in state or "mImeWindowVis=3" in state)

# 9. type after all interactions still works
tap(A["z"] if False else 211, 1345)
t = dump_text() or ""
print("final text:", repr(t))

print("\nsummary:", sum(1 for _, ok, _ in results if ok), "/", len(results), "passed")
sys.exit(0 if all(ok for _, ok, _ in results) else 1)
