# SPDX-FileCopyrightText: 2026 Eset
# SPDX-License-Identifier: MIT
"""Generate the bundled digit SDF from DejaVu Sans Bold using Pillow and NumPy.

Usage: python3 tools/font.py /path/to/DejaVuSans-Bold.ttf
Source: https://dejavu-fonts.github.io/ (DejaVu Sans 2.37)
The generated assets are committed; normal builds need neither Python nor the TTF.
"""
import math
import sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw, ImageFont


def distance(coverage, spread):
    """Encode signed distances in alpha with the contour at one half."""
    inside = coverage >= 0.5
    border = np.pad(inside, spread, constant_values=False)
    height, width = inside.shape
    result = np.full(inside.shape, float(spread))
    for vertical in range(-spread, spread + 1):
        for horizontal in range(-spread, spread + 1):
            radius = math.hypot(horizontal, vertical)
            if radius <= spread:
                neighbor = border[spread + vertical:spread + vertical + height,
                                  spread + horizontal:spread + horizontal + width]
                result = np.minimum(result, np.where(inside != neighbor, radius, spread))
    result = (result - 0.5) * np.where(inside, 1, -1)
    result = np.where((coverage > 0) & (coverage < 1), coverage - 0.5, result)
    return np.clip(127.5 + result * 255 / (2 * spread), 0, 255).astype(np.uint8)


def generate(source, destination):
    """Write a padded BMFont atlas and metrics for the ten decimal glyphs."""
    font = ImageFont.truetype(source, 256)
    atlas = Image.new('RGBA', (512, 256), (255, 255, 255, 0))
    lines = [
        'info face="2048 Digits" size=64 bold=1 italic=0 charset="" unicode=1 '
        'stretchH=100 smooth=1 aa=1 padding=10,10,10,10 spacing=0,0',
        'common lineHeight=76 base=60 scaleW=512 scaleH=256 pages=1 packed=0',
        'page id=0 file="digits.png"', 'chars count=10'
    ]
    for index, digit in enumerate('0123456789'):
        left, top, right, bottom = font.getbbox(digit, anchor='ls')
        width = math.ceil((right - left) / 4) + 20
        height = math.ceil((bottom - top) / 4) + 20
        mask = Image.new('L', (width * 4, height * 4))
        ImageDraw.Draw(mask).text((40 - left, 40 - top), digit, font=font, fill=255, anchor='ls')
        coverage = np.asarray(mask.resize((width, height), Image.Resampling.LANCZOS)) / 255
        glyph = Image.new('RGBA', (width, height), (255, 255, 255, 0))
        glyph.putalpha(Image.fromarray(distance(coverage, 8)))
        column, row = (index % 5) * 96, (index // 5) * 112
        atlas.paste(glyph, (column, row))
        lines.append(
            f'char id={ord(digit)} x={column} y={row} width={width} height={height} '
            f'xoffset={math.floor(left / 4) - 10} yoffset={60 + math.floor(top / 4) - 10} '
            f'xadvance={round(font.getlength(digit) / 4)} page=0 chnl=15'
        )
    destination.mkdir(parents=True, exist_ok=True)
    atlas.save(destination / 'digits.png')
    (destination / 'digits.fnt').write_text('\n'.join(lines) + '\n', encoding='utf-8')


if __name__ == '__main__':
    generate(sys.argv[1], Path(__file__).resolve().parents[1] / 'game/src/main/resources/fonts')
