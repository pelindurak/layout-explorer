"""Tap every layer of the selection spike on the emulator and record which one was picked.

Needs the spike running, pico-cli and adb on PATH. Standard library only.
Usage: python tools/spike_sweep.py OUT.json SPACING:YAW:same|nested [...] [--offsets=0,-0.3,0.3]
"""

import colorsys
import json
import os
import shutil
import struct
import subprocess
import sys
import tempfile
import time
import zlib

PICO = shutil.which("pico-cli")
ENV = dict(os.environ, PICO_CLI_NO_TELEMETRY="1")
# Controller ray by default: an injected eye_hand tap lands where the PREVIOUS tap aimed, because
# gaze and pinch arrive together. See BOARD.md.
SOURCE = os.environ.get("SPIKE_SOURCE", "controller")
# Hue of layers 1..19 as the emulator renders them (differs from the texture, mostly in greens).
HUES = [124, 272, 53, 189, 322, 94, 235, 18, 146, 287, 65, 205, 341, 105, 252, 35, 168, 302, 78]
# Panel buttons, as fractions of the emulator view (measured from a screenshot).
SPACING_X = {2: 1466, 5: 1544, 10: 1623, 20: 1701, 40: 1780, 80: 1858}
YAW_X = {0: 1466, 25: 1544, 45: 1623, 65: 1701}
SPACING_Y, YAW_Y, MODE = 1259, 1339, (1505, 1392)
VIEW_W, VIEW_H = 1932, 1930
FRONT_FACE = (1130 / VIEW_W, 1000 / VIEW_H)
PANEL_LEFT = 1400 / VIEW_W


def run(args):
    return subprocess.run(args, env=ENV, capture_output=True, text=True, errors="replace").stdout


def tap(x, y):
    hand = ["--hand", "right"] if SOURCE == "controller" else []
    run([PICO, "emulator", "input", "tap", "--source", SOURCE, *hand,
         "--x", f"{x:.5f}", "--y", f"{y:.5f}", "--hold-ms", "150"])
    time.sleep(0.6)


def log_lines():
    return [l for l in run(["adb", "logcat", "-d", "-s", "Spike"]).splitlines() if "selected=" in l]


def screenshot_rows(wanted):
    """Returns (width, height, {y: [(r, g, b), ...]}) for the wanted height fractions."""
    path = os.path.join(tempfile.mkdtemp(), "s.png")
    run([PICO, "capture", "screenshot", "--out", path])
    data = open(path, "rb").read()
    pos, idat = 8, b""
    while pos < len(data):
        size, kind = struct.unpack(">I4s", data[pos:pos + 8])
        body = data[pos + 8:pos + 8 + size]
        if kind == b"IHDR":
            w, h, depth, colour = struct.unpack(">IIBB", body[:10])
            assert depth == 8 and colour in (2, 6)
            n = 3 if colour == 2 else 4
        elif kind == b"IDAT":
            idat += body
        pos += 12 + size
    raw = zlib.decompress(idat)
    ys = {int(f * h) for f in wanted}
    rows, prev = {}, bytearray(w * n)
    for y in range(max(ys) + 1):
        start = y * (w * n + 1)
        f, line = raw[start], bytearray(raw[start + 1:start + 1 + w * n])
        for i in range(len(line)):
            a = line[i - n] if i >= n else 0
            b = prev[i]
            c = prev[i - n] if i >= n else 0
            if f == 1:
                line[i] = (line[i] + a) & 255
            elif f == 2:
                line[i] = (line[i] + b) & 255
            elif f == 3:
                line[i] = (line[i] + (a + b) // 2) & 255
            elif f == 4:
                p = a + b - c
                pa, pb, pc = abs(p - a), abs(p - b), abs(p - c)
                line[i] = (line[i] + (a if pa <= pb and pa <= pc else b if pb <= pc else c)) & 255
        prev = line
        if y in ys:
            rows[y] = [tuple(line[x * n:x * n + 3]) for x in range(w)]
    return w, h, rows


def strips():
    """Longest visible horizontal run of each layer's colour: {layer: (x0, x1, y)} in fractions."""
    w, h, rows = screenshot_rows([0.40, 0.47, 0.54, 0.61, 0.68])
    hues = dict(enumerate(HUES, start=1))
    best = {}
    for y, row in rows.items():
        labels = []
        for r, g, b in row[:int(PANEL_LEFT * w)]:
            hue, sat, val = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            match = None
            if sat > 0.38 and val > 0.6 and len(labels) > 0.28 * w:
                n = min(hues, key=lambda k: abs((hues[k] - hue * 360 + 180) % 360 - 180))
                if abs((hues[n] - hue * 360 + 180) % 360 - 180) <= 4:
                    match = n
            labels.append(match)
        start = 0
        for x in range(1, len(labels) + 1):
            if x == len(labels) or labels[x] != labels[start]:
                n = labels[start]
                if n and x - start >= 2 and (n not in best or x - start > best[n][3]):
                    best[n] = (start / w, x / w, y / h, x - start)
                start = x
    return best


def main():
    offsets = [0.0]
    args = []
    for a in sys.argv[2:]:
        if a.startswith("--offsets="):
            offsets = [float(v) for v in a.split("=")[1].split(",")]
        else:
            args.append(a)
    results, nested = [], False
    for config in args:
        spacing, yaw, mode = config.split(":")
        spacing, yaw = int(spacing), int(yaw)
        tap(SPACING_X[spacing] / VIEW_W, SPACING_Y / VIEW_H)
        tap(YAW_X[yaw] / VIEW_W, YAW_Y / VIEW_H)
        if (mode == "nested") != nested:
            tap(MODE[0] / VIEW_W, MODE[1] / VIEW_H)
            nested = not nested
        tap(*FRONT_FACE)  # move the highlight to the front so it does not hide a target strip
        time.sleep(1.5)
        found = strips()
        layers = {}
        for n in range(1, 20):
            if n not in found:
                layers[n] = {"visible_px": 0, "hits": []}
                continue
            x0, x1, y, px = found[n]
            hits = []
            for off in offsets:
                before = len(log_lines())
                tap((x0 + x1) / 2 + off * (x1 - x0), y)
                after = log_lines()
                waited = time.time()
                while len(after) == before and time.time() - waited < 3:
                    time.sleep(0.3)
                    after = log_lines()
                if len(after) == before:
                    hits.append(None)
                    continue
                last = after[-1]
                assert f"spacingMm={spacing} yaw={yaw} nested={str(nested).lower()}" in last, last
                hits.append(int(last.split("selected=")[1].split()[0]))
                if hits[-1] == n:
                    tap(*FRONT_FACE)  # un-highlight, so the strips look the same for the next tap
            layers[n] = {"visible_px": px, "hits": hits}
        total = sum(len(v["hits"]) for v in layers.values())
        right = sum(h == n for n, v in layers.items() for h in v["hits"])
        widths = [v["visible_px"] for v in layers.values() if v["visible_px"]]
        summary = {
            "config": config, "source": SOURCE, "offsets": offsets,
            "layers_found": len(widths), "correct": right, "taps": total,
            "min_px": min(widths, default=0),
            "median_px": sorted(widths)[len(widths) // 2] if widths else 0,
        }
        print(json.dumps(summary), flush=True)
        results.append(dict(summary, layers=layers))
        json.dump(results, open(sys.argv[1], "w"), indent=1)
    if nested:
        tap(MODE[0] / VIEW_W, MODE[1] / VIEW_H)


main()
