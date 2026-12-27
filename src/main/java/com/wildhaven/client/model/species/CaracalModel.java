package com.wildhaven.client.model.species;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wildhaven.Species;
import com.wildhaven.WildAnimal;
import com.wildhaven.WildhavenClient;
import net.minecraft.client.model.geom.ModelPart;

/** Individually registered model entry for caracal. */
public final class CaracalModel extends WildhavenClient.Model {
    public static final String SPECIES_ID = "caracal";

    public CaracalModel(ModelPart root) {
        super(root, Species.byId(SPECIES_ID));
    }
}
