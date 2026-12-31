#!/usr/bin/env python3
"""Generate and validate item/block models and small pixel-art icons."""

from __future__ import annotations

import json
import re
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "src/main/java/com/wildhaven"
ASSETS = ROOT / "src/main/resources/assets/wildhaven"
SIZE = 32
BLOCK_SIZE = 128

SPECIES_RE = re.compile(
    r'new Species\("([^"]+)",\s*"[^"]+",\s*(?:true|false),\s*[0-9.]+f,\s*(0x[0-9a-fA-F]+)'
)

PALETTES = {
    "book": ((89, 29, 103), (229, 191, 70), (244, 224, 172)),
    "whistle": ((212, 170, 52), (118, 83, 38), (255, 230, 120)),
    "net": ((129, 97, 63), (225, 214, 178), (79, 67, 55)),
    "binocular": ((53, 65, 69), (177, 143, 63), (91, 147, 156)),
    "armor": ((91, 76, 62), (180, 161, 130), (67, 81, 93)),
    "feed": ((194, 66, 92), (246, 190, 81), (117, 153, 63)),
    "fruit": ((197, 104, 35), (238, 181, 66), (64, 139, 59)),
    "food": ((145, 91, 49), (215, 164, 94), (87, 124, 54)),
    "material": ((117, 112, 99), (192, 180, 151), (77, 89, 81)),
    "salve": ((166, 62, 69), (239, 213, 159), (86, 145, 92)),
}


def species_colors() -> dict[str, tuple[int, int, int]]:
    source = (JAVA / "Species.java").read_text(encoding="utf-8")
    return {
        match.group(1): tuple(
            (int(match.group(2), 16) >> shift) & 255 for shift in (16, 8, 0)
        )
        for match in SPECIES_RE.finditer(source)
    }


def registry_ids() -> tuple[set[str], set[str]]:
    source = (JAVA / "Wildhaven.java").read_text(encoding="utf-8")
    items = set(re.findall(r'ITEMS\.register\("([^"]+)"', source))
    items.update(re.findall(r'simpleItem\("([^"]+)"\)', source))
    for values in re.findall(r'for \(String id : List\.of\((.*?)\)\)', source, re.DOTALL):
        items.update(re.findall(r'"([^"]+)"', values))
    species = set(species_colors())
    items.update(f"{species_id}_spawn_egg" for species_id in species)
    blocks = set(re.findall(r'BLOCKS\.register\("([^"]+)"', source))
    if "wildhaven_egg" in source:
        blocks.add("wildhaven_egg")
    if not items or not blocks:
        raise SystemExit("Could not discover the registered item and block IDs")
    return items, blocks


def palette(item_id: str) -> tuple[tuple[int, int, int], ...]:
    if item_id.endswith("_spawn_egg"):
        return (PALETTES["material"][1], (31, 31, 29), (217, 51, 42))
    if "guide" in item_id:
        return ((89, 29, 103), (229, 191, 70), (244, 224, 172))
    if "whistle" in item_id:
        return PALETTES["whistle"]
    if "net" in item_id:
        return PALETTES["net"]
    if "binocular" in item_id:
        return PALETTES["binocular"]
    if "armor" in item_id or "armour" in item_id:
        return PALETTES["armor"]
    if "feed" in item_id:
        return PALETTES["feed"]
    if any(word in item_id for word in ("banana", "fruit", "pod", "leaf", "nectar")):
        return PALETTES["fruit"]
    if any(word in item_id for word in ("bushmeat", "krill", "termite")):
        return PALETTES["food"]
    if "salve" in item_id:
        return PALETTES["salve"]
    return PALETTES["material"]


def draw_spawn_egg(draw: ImageDraw.ImageDraw, colors: tuple, accent: tuple) -> None:
    shell, spots, shine = colors
    draw.ellipse((8, 3, 24, 29), fill=shell, outline=(43, 38, 34))
    draw.ellipse((10, 5, 22, 27), fill=shine)
    for x, y, radius in ((11, 10, 2), (18, 8, 2), (14, 17, 3), (19, 21, 2), (10, 23, 1)):
        draw.rectangle((x, y, x + radius, y + radius), fill=spots)
    draw.rectangle((11, 6, 12, 8), fill=accent)


def draw_icon(item_id: str, colors: tuple[tuple[int, int, int], ...],
              species_colors_by_id: dict[str, tuple[int, int, int]]) -> Image.Image:
    image = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    dark, mid, light = colors
    if item_id.endswith("_spawn_egg"):
        species_id = item_id.removesuffix("_spawn_egg")
        accent = species_colors_by_id.get(species_id, dark)
        draw_spawn_egg(draw, (light, accent, (255, 248, 220)), dark)
    elif "guide" in item_id:
        draw.rectangle((6, 4, 25, 28), fill=dark, outline=(37, 22, 43))
        draw.rectangle((9, 7, 24, 25), fill=mid)
        draw.rectangle((10, 8, 12, 24), fill=light)
        draw.rectangle((15, 11, 21, 12), fill=dark)
        draw.rectangle((15, 15, 21, 16), fill=dark)
        draw.rectangle((15, 19, 20, 20), fill=dark)
    elif "whistle" in item_id:
        draw.rectangle((9, 12, 24, 20), fill=mid, outline=dark)
        draw.rectangle((21, 10, 26, 17), fill=light, outline=dark)
        draw.rectangle((7, 14, 10, 17), fill=light)
    elif "net" in item_id:
        draw.line((8, 26, 20, 8), fill=dark, width=3)
        draw.line((19, 8, 27, 8), fill=mid, width=2)
        draw.line((24, 8, 27, 14), fill=mid, width=2)
        for offset in range(0, 7, 3):
            draw.line((20 + offset, 9, 24 + offset, 13), fill=light)
    elif "binocular" in item_id:
        for x in (6, 18):
            draw.rectangle((x, 9, x + 8, 24), fill=dark, outline=(27, 32, 34))
            draw.rectangle((x + 2, 12, x + 6, 20), fill=light)
        draw.rectangle((13, 12, 19, 17), fill=mid)
    elif "armor" in item_id or "armour" in item_id:
        draw.polygon(((7, 7), (12, 9), (20, 9), (25, 7), (27, 13),
                      (23, 18), (22, 26), (10, 26), (9, 18), (5, 13)),
                     fill=mid, outline=dark)
        draw.rectangle((13, 11, 19, 23), fill=light)
        draw.rectangle((9, 18, 11, 24), fill=dark)
        draw.rectangle((21, 18, 23, 24), fill=dark)
    elif "salve" in item_id or "nectar_vial" in item_id:
        draw.rectangle((11, 5, 21, 9), fill=light, outline=dark)
        draw.rectangle((9, 10, 23, 27), fill=mid, outline=dark)
        draw.rectangle((13, 15, 19, 22), fill=dark if "salve" in item_id else light)
        draw.rectangle((15, 13, 17, 24), fill=light if "salve" in item_id else dark)
    else:
        draw.rectangle((8, 11, 24, 25), fill=mid, outline=dark)
        draw.rectangle((10, 8, 22, 12), fill=light)
        draw.rectangle((12, 6, 15, 9), fill=dark)
        draw.rectangle((17, 5, 19, 8), fill=dark)
        draw.rectangle((10, 18, 13, 21), fill=light)
    return image


def write_json(path: Path, content: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(content, indent=2) + "\n", encoding="utf-8")


def generate_items(items: set[str], species: dict[str, tuple[int, int, int]]) -> None:
    (ASSETS / "textures/item").mkdir(parents=True, exist_ok=True)
    for item_id in sorted(items):
        if item_id.endswith("_spawn_egg"):
            model = {
                "parent": "minecraft:item/template_spawn_egg",
                "textures": {"layer0": "minecraft:item/spawn_egg"},
            }
        elif item_id == "wildhaven_egg":
            model = {"parent": "minecraft:block/turtle_egg"}
        else:
            model = {
                "parent": "minecraft:item/generated",
                "textures": {"layer0": f"wildhaven:item/{item_id}"},
            }
        write_json(ASSETS / "models/item" / f"{item_id}.json", model)
        draw_icon(item_id, palette(item_id), species).save(
            ASSETS / "textures/item" / f"{item_id}.png"
        )


def generate_blocks(blocks: set[str]) -> None:
    (ASSETS / "textures/block").mkdir(parents=True, exist_ok=True)
    for block_id in sorted(blocks):
        if block_id == "wildhaven_egg":
            variants = {
                f"hatch={hatch},eggs={eggs}": {"model": "minecraft:block/turtle_egg"
                    if hatch == 0 else
                    "minecraft:block/turtle_egg_slightly_cracked"
                    if hatch == 1 else "minecraft:block/turtle_egg_very_cracked"}
                for hatch in range(3)
                for eggs in range(1, 5)
            }
            write_json(ASSETS / "models/block" / f"{block_id}.json",
                       {"parent": "minecraft:block/turtle_egg"})
        else:
            variants = {"": {"model": f"wildhaven:block/{block_id}"}}
            write_json(ASSETS / "models/block" / f"{block_id}.json", {
                "parent": "minecraft:block/cube_all",
                "textures": {"all": f"wildhaven:block/{block_id}"},
            })
        write_json(ASSETS / "blockstates" / f"{block_id}.json", {"variants": variants})
        image = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
        draw = ImageDraw.Draw(image)
        draw.rectangle((0, 0, 31, 31), fill=(127, 104, 69))
        draw.ellipse((5, 4, 26, 28), fill=(222, 216, 196), outline=(74, 62, 46))
        draw.ellipse((9, 8, 22, 25), fill=(245, 237, 211))
        draw.rectangle((13, 13, 16, 17), fill=(151, 129, 90))
        image.resize((BLOCK_SIZE, BLOCK_SIZE), Image.Resampling.NEAREST).save(
            ASSETS / "textures/block" / f"{block_id}.png"
        )


def validate(items: set[str], blocks: set[str]) -> None:
    errors = []
    for item_id in sorted(items):
        model = ASSETS / "models/item" / f"{item_id}.json"
        texture = ASSETS / "textures/item" / f"{item_id}.png"
        try:
            json.loads(model.read_text(encoding="utf-8"))
        except (OSError, json.JSONDecodeError) as error:
            errors.append(f"{item_id}: invalid/missing item model: {error}")
        try:
            with Image.open(texture) as icon:
                if icon.size != (SIZE, SIZE):
                    errors.append(f"{item_id}: expected a {SIZE}x{SIZE} item texture, got {icon.size}")
        except OSError as error:
            errors.append(f"{item_id}: invalid/missing item texture: {error}")
    for block_id in sorted(blocks):
        for path in (ASSETS / "blockstates" / f"{block_id}.json",
                     ASSETS / "models/block" / f"{block_id}.json",
                     ASSETS / "textures/block" / f"{block_id}.png"):
            try:
                if path.suffix == ".json":
                    json.loads(path.read_text(encoding="utf-8"))
                else:
                    with Image.open(path) as texture:
                        if texture.size != (BLOCK_SIZE, BLOCK_SIZE):
                            errors.append(f"{block_id}: expected a {BLOCK_SIZE}x{BLOCK_SIZE} block texture")
            except (OSError, json.JSONDecodeError) as error:
                errors.append(f"{block_id}: invalid/missing asset {path.name}: {error}")
    if errors:
        raise SystemExit("\n".join(errors))
    print(f"Generated and validated {len(items)} item icons/models and {len(blocks)} block assets.")


def main() -> None:
    items, blocks = registry_ids()
    species = species_colors()
    generate_items(items, species)
    generate_blocks(blocks)
    validate(items, blocks)


if __name__ == "__main__":
    main()
