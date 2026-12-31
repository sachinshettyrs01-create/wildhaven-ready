#!/usr/bin/env python3
"""Validate Wildhaven resource JSON, 128px textures, and sound references."""

from __future__ import annotations

import json
import re
import struct
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RESOURCES = ROOT / "src/main/resources"
ASSETS = RESOURCES / "assets/wildhaven"


def png_size(path: Path) -> tuple[int, int] | None:
    try:
        with path.open("rb") as stream:
            header = stream.read(24)
        if header[:8] != b"\x89PNG\r\n\x1a\n":
            return None
        return struct.unpack(">II", header[16:24])
    except OSError:
        return None


def main() -> int:
    errors: list[str] = []
    json_files = list(RESOURCES.rglob("*.json"))
    for path in json_files:
        try:
            json.loads(path.read_text(encoding="utf-8"))
        except Exception as error:
            errors.append(f"{path.relative_to(ROOT)}: invalid JSON: {error}")

    for path in ASSETS.rglob("*.png"):
        size = png_size(path)
        if size is None:
            errors.append(f"{path.relative_to(ROOT)}: invalid PNG")
        else:
            relative = path.relative_to(ASSETS)
            expected_size = (32, 32) if relative.parts[0] == "textures" and relative.parts[1] == "item" else (128, 128)
            if size != expected_size:
                errors.append(
                    f"{path.relative_to(ROOT)}: expected {expected_size[0]}x{expected_size[1]}, "
                    f"found {size[0]}x{size[1]}"
                )

    if (ASSETS / "sounds.json").is_file():
        sounds = json.loads((ASSETS / "sounds.json").read_text(encoding="utf-8"))
        for name, definition in sounds.items():
            entries = definition.get("sounds", []) if isinstance(definition, dict) else []
            for entry in entries:
                key = entry if isinstance(entry, str) else entry.get("name") if isinstance(entry, dict) else None
                if not key:
                    continue
                candidates = [
                    ASSETS / "sounds" / f"{key}.ogg",
                    ASSETS / "sounds" / f"{key}.wav",
                ]
                if not any(candidate.is_file() for candidate in candidates):
                    errors.append(f"Missing sound asset for {name}: {key}")

    if errors:
        print("\n".join(errors))
        return 1
    print(
        f"Validated {len(json_files)} JSON files, "
        f"{sum(1 for _ in ASSETS.rglob('*.png'))} PNG textures, "
        f"and Wildhaven sound references."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
