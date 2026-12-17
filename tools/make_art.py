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


def icon() -> Image.Image:
    sprite = Image.open(ASSETS / "textures/item/night_ember.png").convert("RGBA")
    box = sprite.getbbox()
    cropped = sprite.crop(box)
    canvas = Image.new("RGBA", (GRID, GRID), BACKGROUND)
    left = (GRID - cropped.width) // 2
    top = (GRID - cropped.height) // 2
    canvas.alpha_composite(cropped, (left, top))
    return canvas


def save(grid: Image.Image, path: Path, size: int) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    grid.resize((size, size), Image.NEAREST).save(path)


if __name__ == "__main__":
    art = icon()
    save(art, ROOT / "media/icon-400.png", 400)
    save(art, ASSETS / "icon.png", 128)
    block = ASSETS / "textures/block/duskward_portal.png"
    portal().save(block)
    (block.parent / "duskward_portal.png.mcmeta").write_text(
        json.dumps({"animation": {"frametime": 3}}, indent=2) + "\n"
    )
