# /// script
# requires-python = ">=3.11"
# dependencies = ["pillow>=11"]
# ///
"""Draws the mod icon from the Night Ember sprite on a flat background.

Run: uv run tools/make_art.py
Writes media/icon-400.png (stores) and the 128 px loader icon, both scaled with nearest neighbour.
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/duskward"
BACKGROUND = (24, 20, 46, 255)  # the dark end of the Duskslate texture
GRID = 16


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
