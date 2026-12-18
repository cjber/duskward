# /// script
# requires-python = ">=3.11"
# dependencies = ["pillow>=11"]
# ///
"""Draws the mod's art from pixel grids: the portal strip, the Duskwraith skin and eyes, the Dusk
Essence sprite and the Dawn Lantern textures, plus the icon from the Dawn Lantern sprite.

Run: uv run tools/make_art.py
Writes media/icon-400.png (stores) and the 128 px loader icon, both scaled with nearest neighbour,
the animated portal strip with its .mcmeta, and the other textures under the mod's assets.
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


# Duskwraith skin. One letter per pixel; "." is transparent. Each face is a list of rows.
WRAITH_COLOURS = {
    "k": (10, 8, 20, 255),
    "a": (24, 18, 44, 255),
    "b": (40, 30, 72, 255),
    "c": (60, 46, 104, 255),
    "d": (88, 70, 140, 255),
    "e": (118, 98, 176, 255),
    "E": (160, 240, 255, 255),  # eye
    "F": (235, 255, 255, 255),  # eye core
    "h": (176, 172, 214, 255),  # hand
    "i": (120, 116, 170, 255),  # hand shadow
    "m": (200, 150, 255, 255),  # clasp
    ".": (0, 0, 0, 0),
}

HEAD_TOP = [
    "kaaaaaak",
    "akbbbbka",
    "abbccbba",
    "abccddba",
    "abccddba",
    "abbccbba",
    "akbbbbka",
    "kaaaaaak",
]
HEAD_BOTTOM = ["kkkkkkkk"] * 8
HEAD_SIDE = [
    "aabbbbaa",
    "abbccbba",
    "bbccccbb",
    "bccddccb",
    "bccdcccb",
    "bbccccbb",
    "abbccbba",
    "aabbbbaa",
]
HEAD_FRONT = [
    "aabbbbaa",
    "abkkkkba",
    "abkkkkba",
    "akEkkEka",
    "akkkkkka",
    "abkkkkba",
    "abbkkbba",
    "aabbbbaa",
]
HEAD_BACK = [
    "aabbbbaa",
    "abbccbba",
    "bbccccbb",
    "bcccdccb",
    "bbcccdcb",
    "bbccccbb",
    "abbccbba",
    "aabbbbaa",
]
BODY_TOP = ["abbbbbba", "bccddccb", "bccddccb", "abbbbbba"]
BODY_BOTTOM = ["aaaaaaaa"] * 4
BODY_SIDE = [
    "bccb",
    "bcdb",
    "bccb",
    "bbcb",
    "bccb",
    "bcdb",
    "bccb",
    "bbcb",
    "bccb",
    "bcdb",
    "bccb",
    "bbcb",
    "bccb",
    "bbbb",
]
BODY_FRONT = [
    "bcddddcb",
    "bccdmdcb",
    "bcccdccb",
    "bccbbccb",
    "bcbcdbcb",
    "bcbcdbcb",
    "bccbbccb",
    "bccdcccb",
    "bcbcdbcb",
    "bcbcdbcb",
    "bccbbccb",
    "bcccdccb",
    "bccdcccb",
    "bbbbbbbb",
]
BODY_BACK = [
    "bcddddcb",
    "bcccdccb",
    "bccdcccb",
    "bcbcdbcb",
    "bcbcdbcb",
    "bccdcccb",
    "bcccdccb",
    "bcbcdbcb",
    "bcbcdbcb",
    "bccdcccb",
    "bcccdccb",
    "bcbcdbcb",
    "bccdcccb",
    "bbbbbbbb",
]
ARM_TOP = ["bcb", "ccc", "bcb"]
ARM_BOTTOM = ["iii", "ihi", "iii"]
ARM_FACE = [
    "bcb",
    "cdc",
    "bcb",
    "bcb",
    "cdc",
    "bcb",
    "bcb",
    "cdc",
    "bcb",
    "bcb",
    "ihi",
    "hhh",
    "hih",
    "i.i",
]
ARM_SIDE = [
    "bcb",
    "ccb",
    "bcb",
    "bbb",
    "ccb",
    "bcb",
    "bcb",
    "ccb",
    "bbb",
    "bcb",
    "ihi",
    "hhi",
    "ihh",
    "i.i",
]
CLOAK_TOP = ["bbbbbbbbbb"] + ["bccccccccb"] * 4 + ["bbbbbbbbbb"]
CLOAK_BOTTOM = ["aaaaaaaaaa"] * 6
CLOAK_SIDE = [
    "bcdccb",
    "bccdcb",
    "bcdccb",
    "bccdcb",
    "bcdccb",
    "bccdcb",
    "bcdcc.",
    "bcc.cb",
    "bc..cb",
    "b.b..b",
]
CLOAK_FRONT = [
    "bccdddccbb",
    "bcccdcccbb",
    "bccbdbcccb",
    "bcbcdcbccb",
    "bccbdbcccb",
    "bcbcdcbccb",
    "bccbdbcccb",
    "bcbcd.bccb",
    "bc.bd..ccb",
    "b..b...b.b",
]
CLOAK_BACK = [
    "bccdddccbb",
    "bcccdcccbb",
    "bcbcdcbccb",
    "bccbdbcccb",
    "bcbcdcbccb",
    "bccbdbcccb",
    "bcbcdcbccb",
    "bccbd.cccb",
    "bcbc..bccb",
    "b.b..b..bb",
]

# Dusk Essence: a drop of amethyst light.
ESSENCE_COLOURS = {
    ".": (0, 0, 0, 0),
    "a": (60, 40, 120, 255),
    "b": (110, 70, 190, 255),
    "c": (170, 120, 240, 255),
    "d": (225, 190, 255, 255),
    "e": (250, 240, 255, 255),
}
ESSENCE = [
    "................",
    ".......a........",
    "......aba.......",
    "......abba......",
    ".....abccba.....",
    ".....abccba.....",
    "....abccdcba....",
    "....abcddcba....",
    "...abccdeecba...",
    "...abccdeecba...",
    "...abbcddcbba...",
    "....abbccbba....",
    "....aabbbbaa....",
    ".....aaaaaa.....",
    "................",
    "................",
]

# Dawn Lantern: a Duskslate frame around glass that holds the charge.
LANTERN_COLOURS = {
    "k": (14, 11, 28, 255),
    "a": (24, 20, 46, 255),
    "b": (36, 30, 62, 255),
    "c": (52, 44, 86, 255),
    "d": (74, 62, 114, 255),
    "g": (60, 40, 110, 255),  # dark glass
    "h": (84, 56, 150, 255),
    "j": (150, 100, 235, 255),  # lit glass
    "l": (205, 160, 255, 255),
    "n": (245, 230, 255, 255),
    ".": (0, 0, 0, 0),
}
LANTERN_FRAME = [
    "dcbbbbbbbbbbbbcd",
    "cbaaaaaaaaaaaabc",
    "baakaaaaaaaakaab",
    "baaaabbbbbbaaaab",
    "baaabcccccbbaaab",
    "baaabcddddcbaaab",
    "baaabcdccdcbaaab",
    "baaabcddddcbaaab",
    "baaabcccccbbaaab",
    "baaaabbbbbbaaaab",
    "baakaaaaaaaakaab",
    "bcaaaaaaaaaaaacb",
    "cdcbbbbbbbbbbcdc",
    "dcbaaaaaaaaaabcd",
    "cbaakkkkkkkkaabc",
    "bbaaaaaaaaaaaabb",
]
LANTERN_GLASS_LIT = [
    "jjjjjjjjjjjjjjjj",
    "jllllllllllllllj",
    "jllnnnnnnnnnnllj",
    "jlnnnnnnnnnnnnlj",
    "jlnnnnllllnnnnlj",
    "jlnnnllnnllnnnlj",
    "jlnnllnnnnllnnlj",
    "jlnnllnnnnllnnlj",
    "jlnnnllnnllnnnlj",
    "jlnnnnllllnnnnlj",
    "jlnnnnnnnnnnnnlj",
    "jllnnnnnnnnnnllj",
    "jllllllllllllllj",
    "jjjjjjjjjjjjjjjj",
    "hjjjjjjjjjjjjjjh",
    "hhjjjjjjjjjjjjhh",
]
LANTERN_GLASS_OFF = [
    "gggggggggggggggg",
    "ghhhhhhhhhhhhhhg",
    "ghggggggggggggkg",
    "ghggggggggggggkg",
    "ghggggkkkkgggggg",
    "ghgggkkggkkggkgg",
    "ghggkkggggkkgkgg",
    "ghggkkggggkkgkgg",
    "ghgggkkggkkgggkg",
    "ghggggkkkkggggkg",
    "ghggggggggggggkg",
    "ghggggggggggggkg",
    "gkkkkkkkkkkkkkkg",
    "gggggggggggggggg",
    "gggggggggggggggg",
    "gggggggggggggggg",
]
# The icon's lantern, seen from the front.
LANTERN_ICON = [
    ".....cddddc.....",
    "....d......d....",
    "....d......d....",
    "...kbbbbbbbbk...",
    "..kbccccccccbk..",
    "..bcjlnnnnljcb..",
    "..bcjnnnnnnjcb..",
    "..bcjnnllnnjcb..",
    "..bcjnnllnnjcb..",
    "..bcjnnnnnnjcb..",
    "..bcjlnnnnljcb..",
    "..bchjjjjjjhcb..",
    "..kbccccccccbk..",
    "...kbbbbbbbbk...",
    "....cddddddc....",
    ".....kkkkkk.....",
]


def paint(image: Image.Image, colours: dict, x: int, y: int, rows: list[str]) -> None:
    assert len({len(row) for row in rows}) == 1, f"ragged rows: {rows}"
    for dy, row in enumerate(rows):
        for dx, key in enumerate(row):
            image.putpixel((x + dx, y + dy), colours[key])


def sprite(colours: dict, rows: list[str]) -> Image.Image:
    image = Image.new("RGBA", (len(rows[0]), len(rows)))
    paint(image, colours, 0, 0, rows)
    return image


def box(image: Image.Image, u: int, v: int, w: int, h: int, d: int, faces: dict) -> None:
    """Paints the six faces of a model box at its texOffs(u, v), in Minecraft's unfolded layout."""
    spots = {
        "top": (u + d, v),
        "bottom": (u + d + w, v),
        "right": (u, v + d),
        "front": (u + d, v + d),
        "left": (u + d + w, v + d),
        "back": (u + 2 * d + w, v + d),
    }
    for name, (x, y) in spots.items():
        paint(image, WRAITH_COLOURS, x, y, faces[name])


def wraith() -> Image.Image:
    image = Image.new("RGBA", (64, 64))
    box(image, 0, 0, 8, 8, 8, dict(top=HEAD_TOP, bottom=HEAD_BOTTOM, right=HEAD_SIDE, front=HEAD_FRONT, left=HEAD_SIDE, back=HEAD_BACK))
    box(image, 0, 16, 8, 14, 4, dict(top=BODY_TOP, bottom=BODY_BOTTOM, right=BODY_SIDE, front=BODY_FRONT, left=BODY_SIDE, back=BODY_BACK))
    for u in (32, 44):
        box(image, u, 16, 3, 14, 3, dict(top=ARM_TOP, bottom=ARM_BOTTOM, right=ARM_SIDE, front=ARM_FACE, left=ARM_SIDE, back=ARM_FACE))
    box(image, 0, 36, 10, 10, 6, dict(top=CLOAK_TOP, bottom=CLOAK_BOTTOM, right=CLOAK_SIDE, front=CLOAK_FRONT, left=CLOAK_SIDE, back=CLOAK_BACK))
    return image


def wraith_eyes() -> Image.Image:
    """Only the two eyes, drawn over the skin at full brightness."""
    image = Image.new("RGBA", (64, 64))
    for x in (10, 13):
        image.putpixel((x, 11), WRAITH_COLOURS["E"])
    image.putpixel((10, 11), WRAITH_COLOURS["F"])
    image.putpixel((13, 11), WRAITH_COLOURS["F"])
    return image


def icon(size: int) -> Image.Image:
    cropped = sprite(LANTERN_COLOURS, LANTERN_ICON)
    cropped = cropped.crop(cropped.getbbox())
    scale = int(size * ICON_FILL) // max(cropped.size)
    scaled = cropped.resize((cropped.width * scale, cropped.height * scale), Image.NEAREST)
    canvas = Image.new("RGBA", (size, size), BACKGROUND)
    canvas.alpha_composite(scaled, ((size - scaled.width) // 2, (size - scaled.height) // 2))
    return canvas


def save(image: Image.Image, relative: str) -> None:
    path = ASSETS / relative
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path)


if __name__ == "__main__":
    icon(400).save(ROOT / "media/icon-400.png")
    icon(128).save(ASSETS / "icon.png")
    block = ASSETS / "textures/block/duskward_portal.png"
    portal().save(block)
    (block.parent / "duskward_portal.png.mcmeta").write_text(
        json.dumps({"animation": {"frametime": 3}}, indent=2) + "\n"
    )
    save(wraith(), "textures/entity/duskwraith.png")
    save(wraith_eyes(), "textures/entity/duskwraith_eyes.png")
    save(sprite(ESSENCE_COLOURS, ESSENCE), "textures/item/dusk_essence.png")
    save(sprite(LANTERN_COLOURS, LANTERN_FRAME), "textures/block/dawn_lantern_frame.png")
    save(sprite(LANTERN_COLOURS, LANTERN_GLASS_LIT), "textures/block/dawn_lantern_lit.png")
    save(sprite(LANTERN_COLOURS, LANTERN_GLASS_OFF), "textures/block/dawn_lantern_off.png")
