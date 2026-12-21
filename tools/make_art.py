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
import math
from pathlib import Path

from PIL import Image, ImageDraw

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


def _render_voxels(
    voxels: dict[tuple[int, int, int], tuple[int, int, int]],
    bg: tuple[int, int, int],
    size: int,
    yaw_deg: float = 34.0,
    pitch_deg: float = 22.0,
    margin: float = 0.09,
    emissive: set[tuple[int, int, int]] | None = None,
) -> Image.Image:
    emissive = emissive or set()
    xs = [p[0] for p in voxels]
    ys = [p[1] for p in voxels]
    zs = [p[2] for p in voxels]
    cx = (min(xs) + max(xs) + 1) / 2.0
    cy = (min(ys) + max(ys) + 1) / 2.0
    cz = (min(zs) + max(zs) + 1) / 2.0

    yaw = math.radians(yaw_deg)
    pitch = math.radians(pitch_deg)
    cam_dir = (
        math.sin(yaw) * math.cos(pitch),
        math.sin(pitch),
        math.cos(yaw) * math.cos(pitch),
    )
    ux, uy, uz = math.cos(yaw), 0.0, -math.sin(yaw)
    vx = cam_dir[1] * uz - cam_dir[2] * uy
    vy = cam_dir[2] * ux - cam_dir[0] * uz
    vz = cam_dir[0] * uy - cam_dir[1] * ux

    min_u = min_v = 1e9
    max_u = max_v = -1e9
    for x in (min(xs), max(xs) + 1):
        for y in (min(ys), max(ys) + 1):
            for z in (min(zs), max(zs) + 1):
                dx, dy, dz = x - cx, y - cy, z - cz
                pu = dx * ux + dy * uy + dz * uz
                pv = dx * vx + dy * vy + dz * vz
                min_u, max_u = min(min_u, pu), max(max_u, pu)
                min_v, max_v = min(min_v, pv), max(max_v, pv)

    span = max(max_u - min_u, max_v - min_v)
    mid_u = (min_u + max_u) / 2.0
    mid_v = (min_v + max_v) / 2.0
    scale = (size * (1.0 - 2 * margin)) / span

    shade = {
        (0, 1, 0): 1.04,
        (0, -1, 0): 0.52,
        (0, 0, 1): 0.90,
        (0, 0, -1): 0.68,
        (1, 0, 0): 0.72,
        (-1, 0, 0): 0.84,
    }
    faces = [
        ((0, 1, 0), [(0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)]),
        ((0, -1, 0), [(0, 0, 0), (0, 0, 1), (1, 0, 1), (1, 0, 0)]),
        ((0, 0, 1), [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)]),
        ((0, 0, -1), [(0, 0, 0), (0, 1, 0), (1, 1, 0), (1, 0, 0)]),
        ((1, 0, 0), [(1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)]),
        ((-1, 0, 0), [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)]),
    ]

    quads = []
    for (x, y, z), col in voxels.items():
        is_em = (x, y, z) in emissive
        for (nx, ny, nz), verts in faces:
            if nx * cam_dir[0] + ny * cam_dir[1] + nz * cam_dir[2] <= 1e-6:
                continue
            if (x + nx, y + ny, z + nz) in voxels:
                continue
            pts = []
            depth_sum = 0.0
            for dx, dy, dz in verts:
                wx, wy, wz = (x + dx) - cx, (y + dy) - cy, (z + dz) - cz
                su = (wx * ux + wy * uy + wz * uz - mid_u) * scale + size / 2.0
                sv = -(wx * vx + wy * vy + wz * vz - mid_v) * scale + size / 2.0
                pts.append((su, sv))
                depth_sum += wx * cam_dir[0] + wy * cam_dir[1] + wz * cam_dir[2]
            mult = 1.0 if is_em else shade[(nx, ny, nz)]
            c = tuple(max(0, min(255, int(round(ch * mult)))) for ch in col)
            quads.append((depth_sum / 4.0, pts, c))

    quads.sort(key=lambda q: q[0])
    img = Image.new("RGB", (size, size), bg)
    draw = ImageDraw.Draw(img)
    for _, pts, c in quads:
        draw.polygon(pts, fill=c)
    return img


def icon(size: int) -> Image.Image:
    """Isometric voxel Dawn Lantern rendered from Duskward's Duskslate and amethyst palette."""
    vox: dict[tuple[int, int, int], tuple[int, int, int]] = {}
    em: set[tuple[int, int, int]] = set()

    dark_slate = [(28, 22, 50), (38, 30, 68), (50, 40, 86), (66, 54, 108)]
    trim_slate = [(62, 50, 104), (82, 68, 130), (104, 88, 158)]
    speck = (156, 136, 204)
    amethyst_out = (142, 90, 232)
    amethyst_mid = (188, 138, 250)
    amethyst_hi = (234, 210, 255)
    amethyst_core = (252, 246, 255)

    def slate_col(x: int, y: int, z: int, rim: bool = False) -> tuple[int, int, int]:
        h = (x * 73 + y * 137 + z * 199) & 15
        if h == 0:
            return speck
        if rim:
            return trim_slate[h % len(trim_slate)]
        return dark_slate[h % len(dark_slate)]

    for x in range(12):
        for z in range(12):
            if x in (0, 11) and z in (0, 11):
                continue
            vox[(x, 0, z)] = slate_col(x, 0, z, rim=True)
            vox[(x, 1, z)] = slate_col(x, 1, z)
    for x in range(1, 11):
        for z in range(1, 11):
            vox[(x, 2, z)] = slate_col(x, 2, z, rim=(x in (1, 10) or z in (1, 10)))

    for y in range(3, 13):
        for px in (1, 2, 9, 10):
            for pz in (1, 2, 9, 10):
                if px in (1, 10) and pz in (1, 10):
                    vox[(px, y, pz)] = slate_col(px, y, pz, rim=True)
                elif ((px in (1, 10) and pz in (2, 9)) or (pz in (1, 10) and px in (2, 9))) and y in (3, 12):
                    vox[(px, y, pz)] = slate_col(px, y, pz, rim=True)
        for i in range(2, 10):
            if y in (3, 12):
                for edge in (1, 10):
                    vox[(i, y, edge)] = slate_col(i, y, edge, rim=True)
                    vox[(edge, y, i)] = slate_col(edge, y, i, rim=True)
        if 4 <= y <= 11:
            for x in range(2, 10):
                for z in range(2, 10):
                    if x in (2, 9) or z in (2, 9):
                        dy = abs(y - 7.5)
                        dist = max(abs(x - 5.5) if z in (2, 9) else abs(z - 5.5), dy)
                        if dist <= 1.2:
                            c = amethyst_core
                        elif dist <= 2.3:
                            c = amethyst_hi
                        elif dist <= 3.1:
                            c = amethyst_mid
                        else:
                            c = amethyst_out
                        if x in (2, 9) and z in (2, 9):
                            c = (104, 62, 178)
                        vox[(x, y, z)] = c
                        em.add((x, y, z))

    for x in range(12):
        for z in range(12):
            if x in (0, 11) and z in (0, 11):
                continue
            vox[(x, 13, z)] = slate_col(x, 13, z, rim=(x in (0, 11) or z in (0, 11)))
    for x in range(2, 10):
        for z in range(2, 10):
            vox[(x, 14, z)] = slate_col(x, 14, z, rim=True)
    for x in range(3, 9):
        for z in range(3, 9):
            vox[(x, 15, z)] = slate_col(x, 15, z)

    # Clean wrought-Duskslate hanging bail on top (aligned cleanly with no z-peek).
    for x in range(4, 8):
        for z in (5, 6):
            vox[(x, 18, z)] = trim_slate[2]
    for y in (16, 17):
        for z in (5, 6):
            vox[(4, y, z)] = trim_slate[1]
            vox[(7, y, z)] = trim_slate[1]
    # Solid dark Duskslate inner cap under the bail so no diagonal seam peeks through.
    for x in (5, 6):
        for z in (5, 6):
            vox[(x, 16, z)] = dark_slate[0]

    return _render_voxels(vox, bg=(18, 14, 34), size=size, yaw_deg=34, pitch_deg=22, margin=0.09, emissive=em)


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
