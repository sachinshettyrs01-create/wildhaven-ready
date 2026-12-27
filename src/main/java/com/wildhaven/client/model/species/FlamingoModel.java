package com.wildhaven.client.model.species;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wildhaven.Species;
import com.wildhaven.WildAnimal;
import com.wildhaven.WildhavenClient;
import net.minecraft.client.model.geom.ModelPart;

/** Individually registered model entry for flamingo. */
public final class FlamingoModel extends WildhavenClient.Model {
    public static final String SPECIES_ID = "flamingo";

    public FlamingoModel(ModelPart root) {
        super(root, Species.byId(SPECIES_ID));
    }
}
