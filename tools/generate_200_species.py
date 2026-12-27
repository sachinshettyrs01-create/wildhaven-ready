#!/usr/bin/env python3
"""Generate one renderer model class and one shaded 128px texture per species."""

from __future__ import annotations

import importlib.util
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SPECIES_SOURCE = ROOT / "src/main/java/com/wildhaven/Species.java"
MODEL_DIR = ROOT / "src/main/java/com/wildhaven/client/model/species"
FACTORY = MODEL_DIR / "SpeciesModelFactory.java"
TEXTURE_DIR = ROOT / "src/main/resources/assets/wildhaven/textures/entity"


def species_ids() -> list[str]:
    records = re.findall(r'new Species\("([^"]+)"', SPECIES_SOURCE.read_text(encoding="utf-8"))
    if len(records) != len(set(records)) or len(records) < 200:
        raise SystemExit(f"Species registry must contain 200+ unique IDs; found {len(records)}")
    return records


def class_name(species_id: str) -> str:
    return "".join(part.capitalize() for part in species_id.split("_")) + "Model"


def generate_models(ids: list[str]) -> None:
    MODEL_DIR.mkdir(parents=True, exist_ok=True)
    factory_cases = []
    for species_id in ids:
        name = class_name(species_id)
        destination = MODEL_DIR / f"{name}.java"
        destination.write_text(
            f"""package com.wildhaven.client.model.species;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wildhaven.Species;
import com.wildhaven.WildAnimal;
import com.wildhaven.WildhavenClient;
import net.minecraft.client.model.geom.ModelPart;

/** Individually registered model entry for {species_id.replace('_', ' ')}. */
public final class {name} extends WildhavenClient.Model {{
    public static final String SPECIES_ID = "{species_id}";

    public {name}(ModelPart root) {{
        super(root, Species.byId(SPECIES_ID));
    }}
}}
""",
            encoding="utf-8",
        )
        factory_cases.append(f'            case "{species_id}" -> new {name}(root);')

    FACTORY.write_text(
        """package com.wildhaven.client.model.species;

import com.wildhaven.Species;
import com.wildhaven.WildhavenClient;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

/** Exhaustive mapping from registered species IDs to their dedicated model class. */
public final class SpeciesModelFactory {
    private SpeciesModelFactory() {}

    public static WildhavenClient.Model create(ModelPart root, Species species) {
        return switch (species.id()) {
"""
        + "\n".join(factory_cases)
        + """
            default -> throw new IllegalArgumentException("No Wildhaven model registered for " + species.id());
        };
    }

    public static int registeredModelCount() {
        return """
        + str(len(ids))
        + """;
    }
}
""",
        encoding="utf-8",
    )


def generate_textures() -> None:
    texture_module = ROOT / "scripts/upgrade_textures.py"
    spec = importlib.util.spec_from_file_location("wildhaven_texture_upgrade", texture_module)
    if spec is None or spec.loader is None:
        raise SystemExit(f"Unable to load texture generator: {texture_module}")
    module = importlib.util.module_from_spec(spec)
    sys.modules[spec.name] = module
    spec.loader.exec_module(module)
    missing = []
    for species_id in species_ids():
        texture = TEXTURE_DIR / f"{species_id}.png"
        if not texture.is_file():
            missing.append(species_id)
            continue
        module.shade(texture)
    if missing:
        raise SystemExit(f"Missing textures for: {', '.join(missing)}")
    print(f"Generated shaded 128x128 textures for {len(species_ids())} species.")


def main() -> None:
    ids = species_ids()
    generate_models(ids)
    from build_wildhaven_anatomy import main as generate_profiles

    generate_profiles()
    generate_textures()
    print(f"Generated {len(ids)} dedicated species model classes and factory: {MODEL_DIR.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
