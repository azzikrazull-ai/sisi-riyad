"""Membuat ikon launcher PNG untuk Sisi Riyad tanpa pustaka luar.

Jalankan dari folder android/:
    python3 tools/make_icons.py

Hasil: res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png
Ikon PNG (bukan vector) dipakai supaya semua launcher Android menampilkannya.
"""

import os
import struct
import zlib

OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "res")
SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}

BG_TOP = (244, 114, 182)
BG_BOT = (140, 47, 57)
HEART = (255, 241, 242)


def write_png(path, width, height, rows):
    raw = b"".join(b"\x00" + row for row in rows)

    def chunk(kind, data):
        return (struct.pack(">I", len(data)) + kind + data
                + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF))

    blob = (b"\x89PNG\r\n\x1a\n"
            + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
            + chunk(b"IDAT", zlib.compress(raw, 9))
            + chunk(b"IEND", b""))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as handle:
        handle.write(blob)


def inside_heart(u, v):
    x = u * 1.32
    y = v * 1.32 + 0.16
    a = x * x + y * y - 1.0
    return a * a * a - x * x * y * y * y <= 0.0


def render(px):
    radius = px * 0.2
    rows = []
    ss = 3
    for py in range(px):
        row = bytearray()
        for x in range(px):
            covered = 0
            acc_r = acc_g = acc_b = 0.0
            heart_hits = 0
            for sy in range(ss):
                for sx in range(ss):
                    fx = x + (sx + 0.5) / ss
                    fy = py + (sy + 0.5) / ss
                    cx = min(max(fx, radius), px - radius)
                    cy = min(max(fy, radius), px - radius)
                    if (fx - cx) ** 2 + (fy - cy) ** 2 > radius * radius:
                        continue
                    covered += 1
                    t = fy / px
                    acc_r += BG_TOP[0] + (BG_BOT[0] - BG_TOP[0]) * t
                    acc_g += BG_TOP[1] + (BG_BOT[1] - BG_TOP[1]) * t
                    acc_b += BG_TOP[2] + (BG_BOT[2] - BG_TOP[2]) * t
                    u = fx / px * 2 - 1
                    v = 1 - fy / px * 2
                    if inside_heart(u, v):
                        heart_hits += 1
            total = ss * ss
            if covered == 0:
                row += b"\x00\x00\x00\x00"
                continue
            mix = heart_hits / covered
            r = (acc_r / covered) * (1 - mix) + HEART[0] * mix
            g = (acc_g / covered) * (1 - mix) + HEART[1] * mix
            b = (acc_b / covered) * (1 - mix) + HEART[2] * mix
            row += bytes((int(round(r)), int(round(g)), int(round(b)),
                           int(round(255 * covered / total))))
        rows.append(bytes(row))
    return rows


for density, size in SIZES.items():
    path = os.path.join(OUT, "mipmap-" + density, "ic_launcher.png")
    write_png(path, size, size, render(size))
    print(path, os.path.getsize(path))
