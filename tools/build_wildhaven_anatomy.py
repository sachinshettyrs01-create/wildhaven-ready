#!/usr/bin/env python3
"""Generate stable, per-species proportions consumed by Wildhaven's model builder."""

from __future__ import annotations

import hashlib
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "src/main/java/com/wildhaven/Species.java"
OUTPUT = ROOT / "src/main/java/com/wildhaven/SpeciesAnatomy.java"


def species_records() -> list[tuple[str, str, float]]:
    source = SOURCE.read_text(encoding="utf-8")
    pattern = re.compile(
        r'new Species\("([^"]+)",\s*"([^"]+)",\s*(?:true|false),\s*([0-9.]+)f,'
    )
    records = [(match.group(1), match.group(2), float(match.group(3))) for match in pattern.finditer(source)]
    if len(records) != len({record[0] for record in records}) or len(records) < 200:
        raise SystemExit(f"Expected 200+ unique species records; found {len(records)}")
    return records


def profile(species_id: str, shape: str, size: float) -> tuple[float, ...]:
    digest = hashlib.sha256(species_id.encode("utf-8")).digest()
    variation = [0.88 + byte / 255.0 * 0.24 for byte in digest[:6]]
    if shape == "bird":
        base = (0.78, 0.84, 0.82, 0.82, 0.76, 0.92)
    elif shape == "fish":
        base = (0.92, 0.84, 1.12, 0.82, 0.92, 1.08)
    elif shape == "snake":
        base = (0.68, 0.72, 0.92, 0.82, 1.26, 1.35)
    elif shape == "reptile":
        base = (1.04, 0.74, 1.14, 0.88, 1.08, 1.25)
    else:
        base = (1.0, 1.0, 1.0, 1.0, 1.0, 1.0)
    scale = min(1.18, max(0.82, 0.92 + size * 0.055))
    anatomy = [round(base[index] * variation[index] * (scale if index < 3 else 1), 3)
               for index in range(6)]
    if any(term in species_id for term in ("kangaroo", "wallaby", "hare", "jerboa", "frog")):
        stride_frequency = 0.88
    elif any(term in species_id for term in ("elephant", "rhino", "hippo", "whale", "moose", "bison")):
        stride_frequency = 0.48
    elif any(term in species_id for term in ("lion", "tiger", "leopard", "cheetah", "jaguar", "lynx")):
        stride_frequency = 0.76
    elif shape == "bird":
        stride_frequency = 0.82
    else:
        stride_frequency = 0.60
    stride_frequency *= 0.92 + digest[6] / 255.0 * 0.16
    stride_amplitude = 0.9 + digest[7] / 255.0 * 0.28
    tail_speed = 0.10 + digest[8] / 255.0 * 0.08
    idle_sway = 0.012 + digest[9] / 255.0 * 0.018
    return tuple(anatomy + [round(stride_frequency, 3), round(stride_amplitude, 3),
                            round(tail_speed, 3), round(idle_sway, 3)])


def main() -> None:
    records = species_records()
    entries = []
    for species_id, shape, size in records:
        factors = ", ".join(f"{value:.3f}F" for value in profile(species_id, shape, size))
        entries.append(f'            Map.entry("{species_id}", new Profile({factors}))')

    OUTPUT.write_text(
        """package com.wildhaven;

import java.util.Map;

/** Generated per-species proportions used to give every registered animal its own silhouette. */
final class SpeciesAnatomy {
    record Profile(float bodyWidth, float bodyHeight, float bodyLength, float headScale,
                   float limbScale, float tailScale, float strideFrequency, float strideAmplitude,
                   float tailSpeed, float idleSway) {}

    private static final Profile DEFAULT = new Profile(1, 1, 1, 1, 1, 1, 0.6F, 1, 0.13F, 0.02F);
    private static final Map<String, Profile> PROFILES = Map.ofEntries(
"""
        + ",\n".join(entries)
        + """);

    private SpeciesAnatomy() {}

    static Profile forSpecies(String id) {
        return PROFILES.getOrDefault(id, DEFAULT);
    }

    static int profileCount() {
        return PROFILES.size();
    }
}
""",
        encoding="utf-8",
    )
    print(f"Generated individual anatomy profiles for {len(records)} species: {OUTPUT.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
