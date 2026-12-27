package com.wildhaven.client.model.species;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wildhaven.Species;
import com.wildhaven.WildAnimal;
import com.wildhaven.WildhavenClient;
import net.minecraft.client.model.geom.ModelPart;

/** Individually registered model entry for snow leopard. */
public final class SnowLeopardModel extends WildhavenClient.Model {
    public static final String SPECIES_ID = "snow_leopard";

    public SnowLeopardModel(ModelPart root) {
        super(root, Species.byId(SPECIES_ID));
    }
}
