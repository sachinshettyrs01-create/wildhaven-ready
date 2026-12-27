package com.wildhaven.client.model.species;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wildhaven.Species;
import com.wildhaven.WildAnimal;
import com.wildhaven.WildhavenClient;
import net.minecraft.client.model.geom.ModelPart;

/** Individually registered model entry for great white shark. */
public final class GreatWhiteSharkModel extends WildhavenClient.Model {
    public static final String SPECIES_ID = "great_white_shark";

    public GreatWhiteSharkModel(ModelPart root) {
        super(root, Species.byId(SPECIES_ID));
    }
}
