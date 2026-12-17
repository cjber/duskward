# /// script
# requires-python = ">=3.11"
# dependencies = ["pillow>=11"]
# ///
"""Draws the mod icon from the Night Ember sprite and the portal texture from a pixel grid.

Run: uv run tools/make_art.py
Writes media/icon-400.png (stores) and the 128 px loader icon, both scaled with nearest neighbour,
and the animated portal strip with its .mcmeta.
"""

import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/duskward"
BACKGROUND = (24, 20, 46, 255)  # the dark end of the Duskslate texture
ICON_FILL = 0.85  # share of the icon the sprite may take up
GRID = 16

PORTAL_COLOURS = {
    "a": (52, 24, 112, 200),  # deep amethyst
    "b": (88, 52, 176, 200),  # amethyst
    "c": (126, 86, 214, 208),  # light amethyst
    "d": (190, 112, 255, 220),  # bright streak
    "e": (170, 240, 255, 235),  # ember spark
}

# One 16x16 tile that wraps top to bottom; each animation frame scrolls it up one row.
PORTAL = [
    "bbcccbbbaabbbcbb",
    "bcccdcbbaaabbbbb",
    "cccdddcbbaabbbbb",
    "bccdcccbbbbbcbbb",
    "bbcccbbbbbbcccbb",
    "bbbbbbaabbcccdcb",
    "abbbbaaaabbccdcc",
    "aabbbbaabbbbcccb",
    "aaabbbbbbbebbbbb",
    "baabbbcccbbbbaab",
    "bbbbbccdcbbbaaaa",
    "bbbbcccdccbbbaaa",
    "ebbbbccccbbbbbaa",
    "bbbbbbbbbbbcbbba",
    "bbcbbaabbbccdcbb",
    "bcccbaaabbbcccbb",
]
PORTAL_FRAMES = len(PORTAL)


def portal() -> Image.Image:
    strip = Image.new("RGBA", (GRID, GRID * PORTAL_FRAMES))
    for frame in range(PORTAL_FRAMES):
        for y in range(GRID):
            row = PORTAL[(y + frame) % GRID]
            for x, key in enumerate(row):
                strip.putpixel((x, frame * GRID + y), PORTAL_COLOURS[key])
    return strip


def icon(size: int) -> Image.Image:
    sprite = Image.open(ASSETS / "textures/item/night_ember.png").convert("RGBA")
    box = sprite.getbbox()
    cropped = sprite.crop(box)
    scale = int(size * ICON_FILL) // max(cropped.size)
    scaled = cropped.resize((cropped.width * scale, cropped.height * scale), Image.NEAREST)
    canvas = Image.new("RGBA", (size, size), BACKGROUND)
    canvas.alpha_composite(scaled, ((size - scaled.width) // 2, (size - scaled.height) // 2))
    return canvas


if __name__ == "__main__":
    icon(400).save(ROOT / "media/icon-400.png")
    icon(128).save(ASSETS / "icon.png")
    block = ASSETS / "textures/block/duskward_portal.png"
    portal().save(block)
    (block.parent / "duskward_portal.png.mcmeta").write_text(
        json.dumps({"animation": {"frametime": 3}}, indent=2) + "\n"
    )
