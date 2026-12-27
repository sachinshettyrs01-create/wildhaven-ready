#!/usr/bin/env python3
"""Upscale Wildhaven entity textures and add deterministic material shading."""

from pathlib import Path
import hashlib
import random

from PIL import Image, ImageChops, ImageDraw, PngImagePlugin


TEXTURES = Path(__file__).parents[1] / "src/main/resources/assets/wildhaven/textures/entity"
SIZE = 128


def species_pattern(name: str) -> str:
    if any(word in name for word in ("tiger", "zebra", "wildebeest", "tapir", "skunk")):
        return "stripes"
    if any(word in name for word in ("leopard", "jaguar", "cheetah", "hyena", "whale_shark")):
        return "spots"
    if any(word in name for word in ("snake", "python", "viper", "cobra", "mamba", "anaconda")):
        return "scales"
    if any(word in name for word in ("bird", "eagle", "owl", "macaw", "penguin", "duck", "swan",
                                     "falcon", "raven", "toucan", "heron", "stork", "crane", "parrot")):
        return "feathers"
    if any(word in name for word in ("fish", "shark", "whale", "dolphin", "ray", "eel", "tuna",
                                     "salmon", "pike", "piranha", "arapaima", "sturgeon", "catfish",
                                     "koi", "manatee", "seal", "walrus")):
        return "scales"
    if any(word in name for word in ("elephant", "rhino", "hippo", "boar", "hog", "bison", "buffalo")):
        return "hide"
    return "fur"


def shade(path: Path) -> None:
    with Image.open(path) as source:
        if source.info.get("wildhaven_texture_pass") == "shade-v2":
            return
        original = source.convert("RGBA").resize((SIZE, SIZE), Image.Resampling.NEAREST)
    name = path.stem
    pattern = species_pattern(name)
    seed = int.from_bytes(hashlib.sha256(name.encode()).digest()[:8], "big")
    rng = random.Random(seed)
    pixels = original.load()
    overlay = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    draw = ImageDraw.Draw(overlay)

    for y in range(SIZE):
        for x in range(SIZE):
            red, green, blue, alpha = pixels[x, y]
            if alpha == 0:
                continue
            edge = 1.0 - 0.18 * abs(x - SIZE / 2) / (SIZE / 2) - 0.13 * y / SIZE
            grain = rng.randint(-10, 10)
            shade = max(0.62, min(1.16, edge + grain / 255))
            pixels[x, y] = (int(red * shade), int(green * shade), int(blue * shade), alpha)

    if pattern == "stripes":
        for x in range(7, SIZE, 19):
            draw.polygon([(x, 0), (x + 5, 0), (x - 3, SIZE), (x - 8, SIZE)],
                         fill=(25, 20, 16, 25))
    elif pattern == "spots":
        for _ in range(115):
            x, y = rng.randrange(SIZE), rng.randrange(SIZE)
            radius = rng.choice((1, 2, 3))
            draw.ellipse((x, y, x + radius * 2, y + radius), fill=(24, 19, 15, 42))
    elif pattern == "scales":
        for y in range(3, SIZE, 8):
            for x in range((y // 8 % 2) * 4, SIZE, 8):
                draw.arc((x, y, x + 8, y + 8), 190, 350, fill=(230, 230, 230, 24), width=1)
    elif pattern == "feathers":
        for y in range(4, SIZE, 11):
            draw.line((0, y, SIZE, y - 5), fill=(242, 235, 220, 22), width=1)
        for x in range(8, SIZE, 16):
            draw.line((x, 0, x - 5, SIZE), fill=(30, 25, 20, 18), width=1)
    else:
        for y in range(5, SIZE, 13):
            draw.line((0, y, SIZE, y), fill=(245, 230, 210, 14), width=1)

    overlay.putalpha(ImageChops.multiply(overlay.getchannel("A"), original.getchannel("A")))
    original = Image.alpha_composite(original, overlay)
    eye = ImageDraw.Draw(original)
    eye.rectangle((0, 112, 2, 114), fill=(230, 218, 188, 255))
    eye.point((1, 113), fill=(20, 15, 11, 255))
    eye.point((1, 112), fill=(255, 255, 244, 255))
    metadata = PngImagePlugin.PngInfo()
    metadata.add_text("wildhaven_texture_pass", "shade-v2")
    original.save(path, format="PNG", optimize=True, pnginfo=metadata)


def main() -> None:
    files = sorted(TEXTURES.glob("*.png"))
    if not files:
        raise SystemExit(f"No entity textures found in {TEXTURES}")
    for texture in files:
        shade(texture)
    wrong_sizes = [str(file) for file in files if Image.open(file).size != (SIZE, SIZE)]
    if wrong_sizes:
        raise SystemExit(f"Textures not upgraded to {SIZE}x{SIZE}: {wrong_sizes}")
    print(f"Upgraded {len(files)} entity textures to {SIZE}x{SIZE}.")


if __name__ == "__main__":
    main()
