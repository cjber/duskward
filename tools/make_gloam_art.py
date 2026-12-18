# /// script
# requires-python = ">=3.11"
# dependencies = ["pillow>=11"]
# ///
"""Draws the Duskward dimension's own art from pixel grids: Gloam Turf (top and side), the Duskbloom,
the Dusk Mote particle and the Gloamhound skin and eyes. Every pixel is placed by hand in the grids
below, at the game's native resolution.

Run: uv run tools/make_gloam_art.py
"""

from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).resolve().parent.parent / "src/main/resources/assets/duskward"

TURF_COLOURS = {
    "a": (28, 32, 56, 255),
    "b": (40, 52, 80, 255),
    "c": (56, 78, 104, 255),
    "d": (80, 112, 126, 255),
    "e": (120, 160, 156, 255),
    "r": (88, 66, 62, 255),
    "s": (72, 52, 52, 255),
    "t": (104, 80, 72, 255),
    "u": (56, 40, 44, 255),
}
TURF_TOP = [
    "bbcbbbcbbabbcbbb",
    "bcbbabbbcbbbbcbb",
    "bbbcbbbabbcbbbab",
    "abbbbcbbbbbbdbbb",
    "bbcbbbbcbabbbbcb",
    "bbbbdbbbbbcbbabb",
    "cbbabbbcbbbbbbbb",
    "bbbbbbbbbdbbcbbb",
    "bbcbbabbbbbbbbab",
    "bbbbbbcbbcbbbbbb",
    "bacbbbbbbbbbebbb",
    "bbbbcbbbabbcbbbb",
    "bbbbbbdbbbbbbcbb",
    "cbbbabbbbcbbbbab",
    "bbbbbbbcbbbbbbbb",
    "bbabbbbbbbdbbcbb",
]
TURF_SIDE = [
    "bbcbbbcbbabbcbbb",
    "bcbbabbbcbbbbcbb",
    "cbsbbcbsbbbsbbcb",
    "rsbrsrbsrsrbsrsb",
    "rsrrtrsrrsrtrsrr",
    "srrsrrsutrrsrrsr",
    "rtrrsrrrsrrurrtr",
    "rrsrrurrsrtrrsrr",
    "srrtrrsrrrsrrrus",
    "rrsrrrsrurrtrrsr",
    "rurrsrrrsrrrsrtr",
    "rrsrtrrsrrrrsrru",
    "srrrsrurrtrrrsrr",
    "rrtrrsrrrsrurrsr",
    "rsrrrrtrrsrrrrsr",
    "rrsrurrrsrrtrsrr",
]

BLOOM_COLOURS = {
    ".": (0, 0, 0, 0),
    "A": (70, 40, 140, 255),
    "B": (120, 76, 210, 255),
    "C": (176, 132, 250, 255),
    "W": (244, 232, 255, 255),
    "s": (30, 78, 82, 255),
    "t": (48, 112, 108, 255),
    "u": (76, 150, 140, 255),
}
BLOOM = [
    "................",
    "......ABBA......",
    ".....ABCCBA.....",
    "....ABCWWCBA....",
    "....ABCWWCBA....",
    ".....ABCCBA.....",
    "......ABBA......",
    ".......st.......",
    "..t....st....u..",
    "..ut...st...tu..",
    "...ut..st..tu...",
    "....utsst.tu....",
    ".....usstu......",
    "......sst.......",
    "......sst.......",
    "......sst.......",
]

MOTE_COLOURS = {
    ".": (0, 0, 0, 0),
    "c": (150, 110, 230, 190),
    "d": (200, 170, 255, 230),
    "e": (255, 250, 255, 255),
}
MOTE = [
    "........",
    "...cc...",
    "..cddc..",
    ".cdeedc.",
    ".cdeedc.",
    "..cddc..",
    "...cc...",
    "........",
]

HOUND_COLOURS = {
    "k": (12, 10, 24, 255),
    "a": (24, 22, 44, 255),
    "b": (38, 36, 66, 255),
    "c": (56, 54, 92, 255),
    "d": (82, 80, 124, 255),
    "m": (126, 84, 210, 255),  # violet markings
    "E": (170, 245, 255, 255),
    "F": (240, 255, 255, 255),
    "t": (214, 214, 232, 255),  # teeth
    "n": (22, 14, 30, 255),  # nose
}
# Each box is (u, v, width, height, depth) as in the model, with its six faces drawn by hand.
HEAD = dict(
    top=["abccba", "bcddcb", "bcdmcb", "bccccb", "abbbba"],
    bottom=["aaaaaa"] * 5,
    right=["abbcc", "bcccd", "bcdcb", "bbccb", "abbba"],
    front=["abccba", "bcddcb", "bEccEb", "bcnncb", "abttba"],
    left=["ccbba", "dcccb", "bcdcb", "bccbb", "abbba"],
    back=["abccba", "bccccb", "bcbbcb", "bbccbb", "abbbba"],
)
SNOUT = dict(
    top=["bcb", "bdb", "bcb", "bbb"],
    bottom=["ata", "aaa", "ata", "aaa"],
    right=["bcdc", "bbtb"],
    front=["bnb", "btb"],
    left=["cdcb", "btbb"],
    back=["bbb", "bbb"],
)
EAR_SIDE = ["b", "c", "b"]
EAR = dict(
    top=["bb"],
    bottom=["aa"],
    right=EAR_SIDE,
    front=["bc", "bd", "bb"],
    left=EAR_SIDE,
    back=["bb", "bc", "bb"],
)
BODY_SIDE = [
    "abcccdccccba",
    "bccdcccdcccb",
    "bcbcmcbcmcbb",
    "bbcbbcbbcbbb",
    "abbbbbbbbbba",
    "aaaabaaabaaa",
]
BODY = dict(
    top=[
        "abccba", "bccdcb", "bcdmdb", "bcdccb", "bccdcb", "bcdmdb",
        "bcdccb", "bccdcb", "bcdmdb", "bcdccb", "bccccb", "abbbba",
    ],
    bottom=["aaaaaa"] * 12,
    right=BODY_SIDE,
    front=["abccba", "bcddcb", "bcdccb", "bccdcb", "bbccbb", "abbbba"],
    left=BODY_SIDE[::1],
    back=["abccba", "bccccb", "bcbbcb", "bbccbb", "bbbbbb", "abbbba"],
)
LEG_FACE = ["bc", "cb", "bc", "bb", "aa", "kk"]
LEG = dict(
    top=["bb", "bb"], bottom=["kk", "kk"], right=LEG_FACE, front=LEG_FACE, left=LEG_FACE, back=LEG_FACE
)
TAIL_SIDE = ["bcdccb", "bbbbaa"]
TAIL = dict(
    top=["bc", "cb", "bc", "cb", "bb", "aa"],
    bottom=["aa"] * 6,
    right=TAIL_SIDE,
    front=["bb", "bb"],
    left=TAIL_SIDE,
    back=["aa", "aa"],
)
CREST_SIDE = ["bcbcbcbc", "bbbbbbbb", "aaaaaaaa"]
CREST = dict(
    top=["mb", "bm", "mb", "bm", "mb", "bm", "mb", "bm"],
    bottom=["aa"] * 8,
    right=CREST_SIDE,
    front=["bb", "bb", "aa"],
    left=CREST_SIDE,
    back=["bb", "bb", "aa"],
)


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
        "top": (u + d, v, w, d),
        "bottom": (u + d + w, v, w, d),
        "right": (u, v + d, d, h),
        "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h),
        "back": (u + 2 * d + w, v + d, w, h),
    }
    for name, (x, y, fw, fh) in spots.items():
        rows = faces[name]
        assert (len(rows[0]), len(rows)) == (fw, fh), f"{name} of box at {u},{v}: {len(rows[0])}x{len(rows)} not {fw}x{fh}"
        paint(image, HOUND_COLOURS, x, y, rows)


def hound() -> Image.Image:
    image = Image.new("RGBA", (64, 64))
    box(image, 0, 0, 6, 5, 5, HEAD)
    box(image, 24, 0, 3, 2, 4, SNOUT)
    box(image, 40, 0, 2, 3, 1, EAR)
    box(image, 46, 0, 2, 3, 1, EAR)
    box(image, 0, 10, 6, 6, 12, BODY)
    for u, v in ((40, 10), (48, 10), (56, 10), (40, 18)):
        box(image, u, v, 2, 6, 2, LEG)
    box(image, 48, 18, 2, 2, 6, TAIL)
    box(image, 0, 30, 2, 3, 8, CREST)
    return image


def hound_eyes() -> Image.Image:
    """Only the two eyes, drawn over the skin at full brightness."""
    image = Image.new("RGBA", (64, 64))
    for x in (6, 9):
        image.putpixel((x, 7), HOUND_COLOURS["E"])
    return image


def save(image: Image.Image, relative: str) -> None:
    path = ASSETS / relative
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path)


if __name__ == "__main__":
    save(sprite(TURF_COLOURS, TURF_TOP), "textures/block/gloam_turf_top.png")
    save(sprite(TURF_COLOURS, TURF_SIDE), "textures/block/gloam_turf_side.png")
    save(sprite(BLOOM_COLOURS, BLOOM), "textures/block/duskbloom.png")
    save(sprite(MOTE_COLOURS, MOTE), "textures/particle/dusk_mote.png")
    save(hound(), "textures/entity/gloamhound.png")
    save(hound_eyes(), "textures/entity/gloamhound_eyes.png")
