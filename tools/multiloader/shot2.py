# Minecraft's own screenshot: posts F2 to the game window (no focus change), copies the newest file.
import ctypes, ctypes.wintypes as W, sys, time, os, glob, shutil
u = ctypes.windll.user32
def find():
    found = []
    @ctypes.WINFUNCTYPE(ctypes.c_bool, W.HWND, W.LPARAM)
    def cb(h, l):
        n = u.GetWindowTextLengthW(h); b = ctypes.create_unicode_buffer(n + 1); u.GetWindowTextW(h, b, n + 1)
        if b.value.startswith('Minecraft') and u.IsWindowVisible(h): found.append(h)
        return True
    u.EnumWindows(cb, 0); return found[0] if found else None
h = find(); out = sys.argv[1]; shots = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'run', 'screenshots')
if not h: print('no window'); sys.exit(1)
if u.IsIconic(h): u.ShowWindow(h, 4)  # SW_SHOWNOACTIVATE
before = set(glob.glob(shots + '/*.png'))
VK_F2 = 0x71; scan = 0x3C
u.PostMessageW(h, 0x0100, VK_F2, 1 | (scan << 16)); time.sleep(0.1)
u.PostMessageW(h, 0x0101, VK_F2, 1 | (scan << 16) | (0xC0 << 24))
for i in range(40):
    new = set(glob.glob(shots + '/*.png')) - before
    if new: time.sleep(0.5); os.makedirs(os.path.dirname(out) or '.', exist_ok=True); shutil.copy(sorted(new)[-1], out); print('ok', out); break
    time.sleep(0.25)
else: print('no screenshot')
