#!/usr/bin/env python3
"""Original 64x64 staff textures and a 128x128 mod icon. UV 0-16 covers the image."""

import struct
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src" / "main" / "resources" / "assets" / "avmwandmod"
SIZE = 64


def write_png(path: Path, width: int, height: int, pixels) -> None:
    raw = bytearray()
    for y in range(height):
        raw.append(0)
        for x in range(width):
            raw.extend(pixels[y][x])

    def chunk(tag: bytes, data: bytes) -> bytes:
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(bytes(raw), 9)) + chunk(b"IEND", b"")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(png)


def blank(width, height, color):
    return [[color for _ in range(width)] for _ in range(height)]


def clamp(value):
    return max(0, min(255, int(value)))


def mix(a, b, t):
    return tuple(clamp(a[i] + (b[i] - a[i]) * t) for i in range(4))


def uv_rect(image, u0, v0, u1, v1, color):
    scale = len(image) / 16.0
    x0, x1 = sorted((int(round(u0 * scale)), int(round(u1 * scale))))
    y0, y1 = sorted((int(round(v0 * scale)), int(round(v1 * scale))))
    x0 = max(0, x0)
    y0 = max(0, y0)
    x1 = min(len(image), x1)
    y1 = min(len(image), y1)
    for y in range(y0, y1):
        for x in range(x0, x1):
            image[y][x] = color


def shade_rect(image, u0, v0, u1, v1, dark, light):
    scale = len(image) / 16.0
    x0, x1 = sorted((int(round(u0 * scale)), int(round(u1 * scale))))
    y0, y1 = sorted((int(round(v0 * scale)), int(round(v1 * scale))))
    x0 = max(0, x0)
    y0 = max(0, y0)
    x1 = min(len(image), max(x0 + 1, x1))
    y1 = min(len(image), max(y0 + 1, y1))
    width = max(1, x1 - x0)
    height = max(1, y1 - y0)
    for y in range(y0, y1):
        for x in range(x0, x1):
            tx = (x - x0) / width
            ty = (y - y0) / height
            edge = min(tx, 1 - tx, ty, 1 - ty)
            band = 0.18 if edge < 0.12 else 0.0
            highlight = max(0.0, 1.0 - abs(tx - 0.28) * 3.2) * (1.0 - ty * 0.35)
            color = mix(dark, light, min(1.0, highlight + band))
            if (x + y) % 7 == 0:
                color = mix(color, dark, 0.25)
            image[y][x] = color


def rod(image, dark, light):
    shade_rect(image, 0, 0, 1.5, 10, dark, light)
    shade_rect(image, 1.5, 0, 3, 10, mix(dark, light, 0.15), light)
    shade_rect(image, 3, 0, 4.5, 10, dark, mix(dark, light, 0.7))
    shade_rect(image, 4.5, 0, 6, 10, mix(dark, (0, 0, 0, 255), 0.2), light)


def prongs(image, metal, edge):
    shade_rect(image, 6, 0, 11.5, 11, metal, edge)


def gem(image, dark, mid, core):
    faces = [
        (9, 12.5, 12.5, 16),
        (9, 9, 12.5, 12.5),
        (2, 12.5, 5.5, 16),
        (5.5, 12.5, 9, 16),
        (12.5, 9, 16, 12.5),
        (12.5, 12.5, 16, 16),
    ]
    for face in faces:
        shade_rect(image, *face, dark, mid)
        u0, v0, u1, v1 = face
        cu0 = u0 + (u1 - u0) * 0.28
        cv0 = v0 + (v1 - v0) * 0.28
        cu1 = u0 + (u1 - u0) * 0.72
        cv1 = v0 + (v1 - v0) * 0.72
        uv_rect(image, cu0, cv0, cu1, cv1, core)


def staff_texture(dark_rod, light_rod, metal, edge, gem_dark, gem_mid, gem_core, fill):
    image = blank(SIZE, SIZE, fill)
    rod(image, dark_rod, light_rod)
    prongs(image, metal, edge)
    gem(image, gem_dark, gem_mid, gem_core)
    return image


def lapis_texture():
    navy = (12, 22, 58, 255)
    gold_dark = (92, 62, 18, 255)
    gold = (232, 186, 74, 255)
    lapis = (36, 78, 196, 255)
    lapis_light = (126, 176, 255, 255)
    core = (236, 246, 255, 255)
    image = blank(SIZE, SIZE, navy)
    shade_rect(image, 5, 0, 9, 11, gold_dark, gold)
    shade_rect(image, 0, 0, 5, 10, (18, 42, 120, 255), lapis_light)
    shade_rect(image, 10, 0, 15, 2, gold_dark, gold)
    command_faces = [
        (4, 12, 8, 16),
        (12, 12, 16, 16),
        (8, 12, 12, 16),
        (12, 8, 16, 12),
        (12, 4, 16, 8),
    ]
    for face in command_faces:
        shade_rect(image, *face, (18, 36, 110, 255), lapis)
        u0, v0, u1, v1 = face
        uv_rect(image, u0 + (u1 - u0) * 0.35, v0 + (v1 - v0) * 0.35, u0 + (u1 - u0) * 0.65, v0 + (v1 - v0) * 0.65, core)
        uv_rect(image, u0, v0 + (v1 - v0) * 0.45, u1, v0 + (v1 - v0) * 0.55, gold)
    shade_rect(image, 1, 10, 2, 14.5, gold_dark, gold)
    shade_rect(image, 9, 0, 10, 9, (20, 48, 130, 255), lapis_light)
    return image


def icon():
    scale = 8
    art = [
        "................",
        "......####......",
        ".....######.....",
        ".....######.....",
        "......####......",
        ".......##.......",
        ".......##.......",
        ".......##.......",
        ".......##.......",
        ".......##.......",
        ".......##.......",
        "......####......",
        "......####......",
        "................",
        "................",
        "................",
    ]
    pixels = blank(128, 128, (18, 14, 22, 255))
    for y, row in enumerate(art):
        for x, cell in enumerate(row):
            if cell == ".":
                continue
            color = (255, 214, 92, 255) if y < 4 else (214, 92, 28, 255) if y < 5 else (92, 48, 28, 255)
            if y < 4 and 6 <= x <= 9 and 1 <= y <= 2:
                color = (255, 244, 210, 255)
            for dy in range(scale):
                for dx in range(scale):
                    pixels[y * scale + dy][x * scale + dx] = color
    return pixels


def main():
    textures = ROOT / "textures" / "item"
    write_png(textures / "red.png", SIZE, SIZE, staff_texture(
        (72, 16, 32, 255), (255, 92, 122, 255), (48, 18, 28, 255), (196, 64, 88, 255),
        (92, 12, 28, 255), (214, 36, 64, 255), (255, 186, 196, 255), (28, 8, 14, 255),
    ))
    write_png(textures / "creative.png", SIZE, SIZE, staff_texture(
        (64, 36, 16, 255), (232, 164, 64, 255), (48, 28, 16, 255), (255, 196, 72, 255),
        (140, 48, 8, 255), (255, 122, 24, 255), (255, 236, 170, 255), (32, 16, 8, 255),
    ))
    write_png(textures / "commandblock.png", SIZE, SIZE, staff_texture(
        (58, 28, 22, 255), (196, 92, 48, 255), (42, 24, 18, 255), (232, 168, 84, 255),
        (92, 48, 24, 255), (196, 96, 36, 255), (255, 214, 120, 255), (28, 14, 10, 255),
    ))
    write_png(textures / "lapiswand.png", SIZE, SIZE, lapis_texture())
    write_png(ROOT / "icon.png", 128, 128, icon())
    print("wrote textures")


if __name__ == "__main__":
    main()
