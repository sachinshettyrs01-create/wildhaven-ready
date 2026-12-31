#!/usr/bin/env python3
"""Generate per-species geometry profiles without touching textures or gameplay."""

from __future__ import annotations

import hashlib
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SPECIES_SOURCE = ROOT / "src/main/java/com/wildhaven/Species.java"
CLIENT_SOURCE = ROOT / "src/main/java/com/wildhaven/WildhavenClient.java"
OUTPUT = ROOT / "src/main/java/com/wildhaven/SpeciesGeometryProfiles.java"
MODEL_DIR = ROOT / "src/main/java/com/wildhaven/client/model/species"
FACTORY = MODEL_DIR / "SpeciesModelFactory.java"

SPECIES_PATTERN = re.compile(
    r'new Species\("([^"]+)",\s*"([^"]+)",\s*(?:true|false),\s*([0-9.]+)f,'
    r'\s*[^,]+,\s*(?:true|false),\s*"([^"]*)"\)'
)


def family(species_id: str, shape: str, look: str) -> str:
    if shape == "bird":
        return "BIRD"
    if shape == "fish":
        return "AQUATIC"
    if shape == "snake":
        return "SNAKE"
    if shape == "reptile":
        return "REPTILE"
    if any(name in species_id for name in ("elephant", "mammoth")):
        return "ELEPHANT"
    if species_id in {"giraffe", "okapi"}:
        return "LONG_NECK"
    if species_id in {
        "lion", "cheetah", "leopard", "jaguar", "bengal_tiger", "siberian_tiger",
        "clouded_leopard", "ocelot_cat", "snow_leopard", "lynx", "sand_cat", "caracal",
        "serval",
    }:
        return "FELINE"
    if species_id in {
        "hippo", "white_rhino", "african_elephant", "american_bison", "cape_buffalo",
        "muskox", "yak", "moose", "walrus",
    }:
        return "HEAVY"
    if "bear" in species_id or "panda" in species_id:
        return "BEAR"
    if any(name in species_id for name in ("kangaroo", "wallaby")):
        return "MARSUPIAL"
    if "monkey" in species_id or species_id in {"chimpanzee", "gorilla", "orangutan", "mandrill"}:
        return "PRIMATE"
    if species_id in {"giant_anteater", "pangolin", "sloth"}:
        return "XENARTHRAN"
    if any(name in species_id for name in ("wolf", "fox", "coyote", "dingo", "wild_dog")):
        return "CANID"
    if any(name in species_id for name in (
        "squirrel", "chipmunk", "beaver", "capybara", "agouti", "marmot", "jerboa",
        "chinchilla", "lemming", "porcupine",
    )):
        return "RODENT"
    if "antler" in look or "horn" in look or any(name in species_id for name in (
        "deer", "reindeer", "antelope", "gazelle", "ibex", "bighorn", "addax", "oryx",
        "kudu", "eland", "saiga", "springbok", "wildebeest", "takin", "vicuna",
    )):
        return "HORNED"
    if any(name in species_id for name in ("spider", "scorpion", "beetle", "crab")):
        return "ARTHROPOD"
    return "QUADRUPED"


def records() -> list[tuple[str, str, float, str, str]]:
    source = SPECIES_SOURCE.read_text(encoding="utf-8")
    parsed = [
        (match.group(1), match.group(2), float(match.group(3)), match.group(4))
        for match in SPECIES_PATTERN.finditer(source)
    ]
    if len(parsed) != len({record[0] for record in parsed}) or not parsed:
        raise SystemExit(f"Expected unique registered species IDs; found {len(parsed)} records")
    return [
        (species_id, shape, size, look, family(species_id, shape, look))
        for species_id, shape, size, look in parsed
    ]


def generate(items: list[tuple[str, str, float, str, str]]) -> None:
    entries = []
    layer_cases = []
    for species_id, _, size, _, species_family in items:
        digest = hashlib.sha256(species_id.encode("utf-8")).digest()
        width = min(1.16, max(0.86, 0.94 + size * 0.035 + digest[0] / 2550))
        height = min(1.18, max(0.84, 0.92 + size * 0.04 + digest[1] / 2550))
        length = min(1.2, max(0.82, 0.93 + size * 0.03 + digest[2] / 2550))
        tail = 0.9 + digest[3] / 1275
        entries.append(
            f'            Map.entry("{species_id}", new Profile(Family.{species_family}, '
            f'{width:.3f}F, {height:.3f}F, {length:.3f}F, {tail:.3f}F))'
        )
        layer_cases.append(
            f'            case "{species_id}" -> WildhavenClient.mesh(Species.byId("{species_id}"));'
        )

    OUTPUT.write_text(
        """package com.wildhaven;

import java.util.Map;
import net.minecraft.client.model.geom.builders.LayerDefinition;

/** Generated geometry family and silhouette variation for every registered animal. */
final class SpeciesGeometryProfiles {
    enum Family {
        ELEPHANT, FELINE, LONG_NECK, HORNED, HEAVY, BEAR, BIRD, AQUATIC,
        REPTILE, SNAKE, MARSUPIAL, PRIMATE, XENARTHRAN, CANID, RODENT,
        ARTHROPOD, QUADRUPED
    }

    record Profile(Family family, float width, float height, float length, float tail) {}

    private static final Map<String, Profile> PROFILES = Map.ofEntries(
"""
        + ",\n".join(entries)
        + """
    );

    private SpeciesGeometryProfiles() {}

    static Profile forSpecies(String id) {
        Profile profile = PROFILES.get(id);
        if (profile == null) {
            throw new IllegalArgumentException("No geometry profile for registered species " + id);
        }
        return profile;
    }

    static LayerDefinition createLayerDefinition(String id) {
        return switch (id) {
"""
        + "\n".join(layer_cases)
        + """
            default -> throw new IllegalArgumentException("No model layer for registered species " + id);
        };
    }

    static int profileCount() {
        return PROFILES.size();
    }
}
""",
        encoding="utf-8",
    )


def main() -> None:
    items = records()
    client = CLIENT_SOURCE.read_text(encoding="utf-8")
    factory = FACTORY.read_text(encoding="utf-8")
    required_bindings = (
        "event.registerLayerDefinition(layer(k), () -> SpeciesGeometryProfiles.createLayerDefinition(k))",
        "ctx.bakeLayer(layer(key(s)))",
        "return LayerDefinition.create(mesh, 128, 128);",
    )
    if any(binding not in client for binding in required_bindings):
        raise SystemExit("Layer definitions, renderer bindings, or 128x128 meshes are not complete")
    missing = []
    for species_id, _, _, _, _ in items:
        class_name = "".join(part.capitalize() for part in species_id.split("_")) + "Model"
        model = MODEL_DIR / f"{class_name}.java"
        if not model.is_file() or f'SPECIES_ID = "{species_id}"' not in model.read_text(encoding="utf-8"):
            missing.append(f"{species_id}: model")
        if f'case "{species_id}" -> new {class_name}(root);' not in factory:
            missing.append(f"{species_id}: factory")
    if missing:
        raise SystemExit("Missing species model registrations: " + ", ".join(missing))
    generate(items)
    print(f"Generated 128x128 geometry profiles for all {len(items)} registered species.")


if __name__ == "__main__":
    main()
