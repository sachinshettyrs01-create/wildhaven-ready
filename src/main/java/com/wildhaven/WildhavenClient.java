package com.wildhaven;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wildhaven.client.WildhavenPerformance;
import java.util.Set;
import com.wildhaven.client.model.species.SpeciesModelFactory;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = Wildhaven.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class WildhavenClient {
    static ModelLayerLocation layer(String shape) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Wildhaven.ID, shape), "main");
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        Species.ALL.stream().map(WildhavenClient::key).distinct().forEach(k ->
                event.registerLayerDefinition(layer(k), () -> SpeciesGeometryProfiles.createLayerDefinition(k)));
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        Wildhaven.ANIMALS.forEach((s, type) -> event.registerEntityRenderer(type.get(), ctx ->
                new MobRenderer<WildAnimal, Model>(ctx,
                        SpeciesModelFactory.create(ctx.bakeLayer(layer(key(s))), s), 0.4F * s.size()) {
                    private final ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(
                            Wildhaven.ID, "textures/entity/" + s.id() + ".png");

                    @Override
                    public ResourceLocation getTextureLocation(WildAnimal animal) {
                        return texture;
                    }

                    @Override
                    protected void scale(WildAnimal animal, PoseStack pose, float partial) {
                        float k = s.size() * (animal.isBaby() ? 0.5F : 1.0F);
                        pose.scale(k, k, k);
                    }
                }));
    }

    static String key(Species s) {
        return s.id();
    }

    static void box(PartDefinition root, String name, float x, float y, float z, float w, float h, float d,
                    float px, float py, float pz) {
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(0, 0).addBox(x, y, z, w, h, d),
                PartPose.offset(px, py, pz));
    }

    static void part(PartDefinition parent, String name, int u, float x, float y, float z, int w, int h, int d) {
        parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u * 2, u == 0 ? 0 : 112).addBox(x, y, z, w, h, d),
                PartPose.ZERO);
    }

    static PartDefinition head(PartDefinition root, int w, int h, int d, float py, float pz) {
        return root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-w / 2F, -h / 2F, -d, w, h, d)
                .texOffs(0, 112).addBox(-w / 2F - 0.1F, -h / 4F, -d + 1, 1, 1, 1)
                .texOffs(0, 112).addBox(w / 2F - 0.9F, -h / 4F, -d + 1, 1, 1, 1),
                PartPose.offset(0, py, pz));
    }

    private static ModelPart safeChild(ModelPart parent, String name) {
        return parent != null && parent.hasChild(name) ? parent.getChild(name) : null;
    }

    // The ground is at y = 24; the front of each animal faces negative z
    static LayerDefinition mesh(Species species) {
        String shape = species.shape();
        java.util.Set<String> look = species.look().isEmpty() ? java.util.Set.of()
                : java.util.Set.of(species.look().split("_"));
        SpeciesGeometryProfiles.Profile geometry = SpeciesGeometryProfiles.forSpecies(species.id());
        SpeciesGeometryProfiles.Family family = geometry.family();
        boolean neck = look.contains("neck");
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        switch (shape) {
            case "quad" -> {
                float bodyWidth = family == SpeciesGeometryProfiles.Family.HEAVY
                        || family == SpeciesGeometryProfiles.Family.ELEPHANT ? 4.8F : 4.0F;
                float bodyHeight = family == SpeciesGeometryProfiles.Family.HEAVY
                        || family == SpeciesGeometryProfiles.Family.BEAR ? 8.5F : 8.0F;
                if (family == SpeciesGeometryProfiles.Family.RODENT) bodyWidth = 3.6F;
                if (family == SpeciesGeometryProfiles.Family.XENARTHRAN) bodyWidth = 4.4F;
                box(r, "body", -bodyWidth, -4, -7, bodyWidth * 2, bodyHeight, 14, 0, 14, 0);
                box(r, "chest", -bodyWidth + 0.5F, -5, -4, bodyWidth * 2 - 1, 7, 7, 0, 14, -4);
                box(r, "haunches", -bodyWidth + 0.5F, -4.5F, 2, bodyWidth * 2 - 1, 6, 5, 0, 14, 3);
                PartDefinition h = head(r, 6, 6, 6, neck ? -5 : 10, neck ? -8 : -7);
                h.addOrReplaceChild("muzzle",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-2, -1.5F, -4, 4, 3, 4),
                        PartPose.offset(0, 1, -3));
                h.addOrReplaceChild("jaw",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-1.75F, -0.5F, -3.5F, 3.5F, 1, 3),
                        PartPose.offset(0, 2.3F, -3));
                if (neck) {
                    float lowerNeckLength = species.id().equals("giraffe") ? 16 : 9;
                    float upperNeckLength = species.id().equals("giraffe") ? 13 : 8;
                    PartDefinition lower = r.addOrReplaceChild("neck_lower",
                            CubeListBuilder.create().texOffs(0, 0)
                                    .addBox(-2, -lowerNeckLength + 1, -2, 4, lowerNeckLength, 4),
                            PartPose.offsetAndRotation(0, 12, -6, -0.16F,
                                    species.id().equals("giraffe") ? 0.08F : 0, 0));
                    lower.addOrReplaceChild("neck_upper",
                            CubeListBuilder.create().texOffs(0, 0)
                                    .addBox(-1.5F, -upperNeckLength + 1, -1.5F, 3, upperNeckLength, 3),
                            PartPose.offset(0, -lowerNeckLength + 1, -1));
                }
                for (int side : new int[] {-1, 1}) {
                    String n = side < 0 ? "l" : "r";
                    if (look.contains("ears")) part(h, "ear" + n, 0, side * 2 - 1, -5, -3, 2, 2, 1);
                    if (look.contains("bigears")) part(h, "bigear" + n, 0, side < 0 ? -6 : 3, -7, -3, 3, 7, 1);
                    if (look.contains("horns") && family != SpeciesGeometryProfiles.Family.HORNED)
                        part(h, "horn" + n, 48, side * 2 - 0.5F, -7, -3, 1, 4, 1);
                    if (look.contains("tusks") && family != SpeciesGeometryProfiles.Family.ELEPHANT)
                        part(h, "tusk" + n, 48, side * 2 - 0.5F, 1, -7, 1, 5, 1);
                    if (look.contains("antlers") && !species.id().equals("moose")) {
                        part(h, "antler" + n, 48, side * 2 - 0.5F, -8, -3, 1, 5, 1);
                        part(h, "branch" + n, 48, side < 0 ? -6 : 2, -8, -3, 4, 1, 1);
                    }
                }
                if (family == SpeciesGeometryProfiles.Family.ELEPHANT) {
                    for (int side : new int[] {-1, 1}) {
                        h.addOrReplaceChild("tusk_base_" + side,
                                CubeListBuilder.create().texOffs(48, 112)
                                        .addBox(-0.65F, 0, -0.65F, 1.3F, 2.4F, 1.3F),
                                PartPose.offset(side * 2.2F, 1.7F, -6));
                        h.addOrReplaceChild("tusk_tip_" + side,
                                CubeListBuilder.create().texOffs(48, 112)
                                        .addBox(-0.45F, -1.8F, -0.45F, 0.9F, 2.2F, 0.9F),
                                PartPose.offsetAndRotation(side * 2.45F, 3.5F, -6, 0, 0, side * 0.18F));
                        h.addOrReplaceChild("ear_" + side,
                                CubeListBuilder.create().texOffs(0, 0)
                                        .addBox(side < 0 ? -7 : 2, -4, -1, 5, 8, 1),
                                PartPose.offsetAndRotation(0, -1, -1, 0, 0, side * 0.24F));
                    }
                    box(r, "sloped_crown", -4, -7, -5, 8, 3, 7, 0, 10, -5);
                }
                if (species.id().equals("white_rhino")) {
                    h.addOrReplaceChild("rhino_brow",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-3.8F, -3.2F, -5.2F, 7.6F, 4.2F, 4.4F),
                            PartPose.offset(0, 0, -1.5F));
                    h.addOrReplaceChild("rhino_muzzle",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-3.6F, -0.6F, -6.5F, 7.2F, 3.2F, 5.5F),
                            PartPose.offset(0, 1, -3));
                    for (int side : new int[] {-1, 1}) {
                        h.addOrReplaceChild("rhino_ear_" + side,
                                CubeListBuilder.create().texOffs(0, 0)
                                        .addBox(-1.1F, -3.6F, -0.6F, 2.2F, 3.8F, 1.2F),
                                PartPose.offsetAndRotation(side * 3.3F, -4.5F, -1, 0, 0, side * 0.18F));
                    }
                    box(r, "rhino_shoulders", -5.4F, -7.5F, -5.5F, 10.8F, 8.5F, 8, 0, 13, -4);
                }
                if (family == SpeciesGeometryProfiles.Family.HORNED && look.contains("horns")) {
                    for (int side : new int[] {-1, 1}) {
                        PartDefinition horn = h.addOrReplaceChild("horn_base_" + side,
                                CubeListBuilder.create().texOffs(48, 112)
                                        .addBox(-0.65F, -0.5F, -0.65F, 1.3F, 3.2F, 1.3F),
                                PartPose.offset(side * 1.8F, -5.2F, -3));
                        horn.addOrReplaceChild("horn_curve_" + side,
                                CubeListBuilder.create().texOffs(48, 112)
                                        .addBox(-0.45F, -2.6F, -0.45F, 0.9F, 2.8F, 0.9F),
                                PartPose.offsetAndRotation(side * 0.25F, -1.5F, 0, 0, 0, side * 0.24F));
                    }
                }
                if (look.contains("trunk")) {
                    PartDefinition trunk = h.addOrReplaceChild("trunk_1",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-1, -0.5F, -3, 2, 2, 4),
                            PartPose.offset(0, 1, -5));
                    PartDefinition middle = trunk.addOrReplaceChild("trunk_2",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -0.5F, -4, 1.8F, 1.8F, 4),
                            PartPose.offset(0, 0, -3));
                    PartDefinition upper = middle.addOrReplaceChild("trunk_3",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-0.8F, -0.5F, -3.5F, 1.6F, 1.6F, 3.5F),
                            PartPose.offset(0, 0, -3.5F));
                    upper.addOrReplaceChild("trunk_4",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-0.75F, -0.5F, -3, 1.5F, 1.5F, 3),
                            PartPose.offset(0, 0, -3));
                }
                if (look.contains("nosehorn")) part(h, "nosehorn", 48, -0.5F, -7, -6, 1, 4, 1);
                if (look.contains("mane")) {
                    part(h, "mane", 0, -5, -5, -3, 10, 10, 3);
                    box(r, "mane_chest", -4.5F, -6, -6, 9, 9, 5, 0, 13, -5);
                }
                if (look.contains("hump")) box(r, "hump", -3, -7, -3, 6, 3, 6, 0, 14, 0);
                if (family == SpeciesGeometryProfiles.Family.MARSUPIAL) {
                    PartDefinition pouch = r.addOrReplaceChild("pouch",
                            CubeListBuilder.create().texOffs(32, 112)
                                    .addBox(-2.2F, -1, -0.6F, 4.4F, 3.4F, 1.2F),
                            PartPose.offset(0, 13.5F, -4.7F));
                    pouch.addOrReplaceChild("pouch_rim",
                            CubeListBuilder.create().texOffs(32, 120)
                                    .addBox(-2.4F, -1.2F, -0.8F, 4.8F, 0.8F, 1.6F),
                            PartPose.ZERO);
                }
                if (family == SpeciesGeometryProfiles.Family.FELINE) {
                    box(r, "deep_chest", -3.7F, -5.3F, -6.5F, 7.4F, 7.2F, 5, 0, 14, -5);
                    box(h, "lower_jaw", -2, 1.7F, -5, 4, 1.4F, 3, 0, 0, 0);
                }
                if (family == SpeciesGeometryProfiles.Family.CANID) {
                    box(r, "canid_chest", -3.5F, -5.3F, -6.5F, 7, 7, 5, 0, 14, -5);
                    box(h, "canid_muzzle", -1.6F, -1.1F, -7, 3.2F, 2.2F, 4, 0, 0, 0);
                }
                if (family == SpeciesGeometryProfiles.Family.RODENT) {
                    box(h, "cheek_left", -3, -1.2F, -3.4F, 2, 2.2F, 2, 0, 0, 0);
                    box(h, "cheek_right", 1, -1.2F, -3.4F, 2, 2.2F, 2, 0, 0, 0);
                    if (species.id().equals("beaver") || species.id().equals("capybara")) {
                        h.addOrReplaceChild("incisors",
                                CubeListBuilder.create().texOffs(48, 112)
                                        .addBox(-0.75F, 1.3F, -5.1F, 1.5F, 1, 1),
                                PartPose.ZERO);
                    }
                }
                if (species.id().equals("giant_anteater")) {
                    h.addOrReplaceChild("long_muzzle",
                            CubeListBuilder.create().texOffs(0, 0)
                                    .addBox(-1.25F, -1.1F, -9, 2.5F, 2.2F, 9),
                            PartPose.offset(0, 0.7F, -3));
                    h.addOrReplaceChild("nose_tip",
                            CubeListBuilder.create().texOffs(48, 112).addBox(-0.8F, -0.5F, -2, 1.6F, 1, 2),
                            PartPose.offset(0, 0.7F, -12));
                }
                if (species.id().equals("pangolin")) {
                    for (int i = 0; i < 6; i++) {
                        box(r, "back_scale_" + i, -3.4F, -5.2F, -3.5F + i * 1.4F,
                                6.8F, 1.3F, 1.8F, 0, 14, 0);
                    }
                }
                if (family == SpeciesGeometryProfiles.Family.BEAR) {
                    for (int side : new int[] {-1, 1}) {
                        box(r, "fore_claw_" + side, side < 0 ? -3.6F : 2.7F,
                                22, -6.5F, 0.9F, 0.9F, 1.8F, 0, 0, 0);
                        box(r, "hind_claw_" + side, side < 0 ? -3.2F : 2.3F,
                                22, 3.8F, 0.9F, 0.9F, 1.8F, 0, 0, 0);
                    }
                }
                if (species.id().equals("sloth")) {
                    for (int side : new int[] {-1, 1}) {
                        PartDefinition claw = r.addOrReplaceChild("sloth_claw_" + side,
                                CubeListBuilder.create().texOffs(48, 112)
                                        .addBox(-0.4F, 0, -0.5F, 0.8F, 2.8F, 1),
                                PartPose.offsetAndRotation(side * 2.2F, 20, -5.7F, -0.45F, 0, 0));
                    }
                }
                float legScale = family == SpeciesGeometryProfiles.Family.LONG_NECK
                        || species.id().equals("sloth") ? 1.45F
                        : family == SpeciesGeometryProfiles.Family.HEAVY
                                || family == SpeciesGeometryProfiles.Family.ELEPHANT ? 1.15F : 1.0F;
                limb(r, "leg1", -2.5F, 18, -5, 1.4F, legScale);
                limb(r, "leg2", 2.5F, 18, -5, 1.4F, legScale);
                limb(r, "leg3", -2.5F, 18, 5, 1.0F, legScale);
                limb(r, "leg4", 2.5F, 18, 5, 1.0F, legScale);
                int t = look.contains("bushy") ? 4 : 2;
                PartDefinition tail = r.addOrReplaceChild("tail_1",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-t / 2F, 0, 0, t, 5, t),
                        PartPose.offset(0, 11, 7));
                for (int i = 2; i <= 4; i++) {
                    tail = tail.addOrReplaceChild("tail_" + i,
                            CubeListBuilder.create().texOffs(0, 0).addBox(-t / 2F, 0, 0, t, 4, t),
                            PartPose.offset(0, 3.5F, 0));
                }
            }
            case "bird" -> {
                box(r, "body", -3.4F, -4.2F, -4.5F, 6.8F, 7.4F, 10, 0, 16, 0);
                PartDefinition h = head(r, 4, 4, 4, neck ? 3 : 10, -2);
                h.addOrReplaceChild("beak",
                        CubeListBuilder.create().texOffs(48, 112).addBox(-1.2F, -1.1F, -7, 2.4F, 2.2F,
                                species.id().equals("toucan") || species.id().equals("hornbill") ? 4 : 2),
                        PartPose.ZERO);
                if (neck) {
                    PartDefinition n = r.addOrReplaceChild("neck",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-1, -7, -1, 2, 7, 2),
                            PartPose.offset(0, 13, -3));
                    n.addOrReplaceChild("neck_tip",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-0.75F, -4, -0.75F, 1.5F, 4, 1.5F),
                            PartPose.offset(0, -6, -0.5F));
                }
                limb(r, "leg1", -1.5F, 19, 0, 0.6F);
                limb(r, "leg2", 1.5F, 19, 0, 0.6F);
                for (String side : new String[] {"left", "right"}) {
                    float sign = side.equals("left") ? -1 : 1;
                    PartDefinition wing = r.addOrReplaceChild("wing_" + side,
                            CubeListBuilder.create().texOffs(0, 0).addBox(-1, -1, -3, 2, 3, 7),
                            PartPose.offset(sign * 3, 13, 0));
                    PartDefinition outer = wing.addOrReplaceChild("wing_outer_" + side,
                            CubeListBuilder.create().texOffs(0, 0).addBox(sign < 0 ? -4 : 2, -0.5F, -2, 2, 2, 6),
                            PartPose.offset(sign * 1.5F, 0, 0));
                    outer.addOrReplaceChild("wing_feathers_" + side,
                            CubeListBuilder.create().texOffs(0, 0)
                                    .addBox(sign < 0 ? -5 : 3, 0, -1, 2, 1, 6),
                            PartPose.offset(sign * 1.5F, 0, 0));
                }
                PartDefinition tail = r.addOrReplaceChild("tail_1",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-2, 0, 0, 4, 1, 3),
                        PartPose.offset(0, 14, 5));
                tail.addOrReplaceChild("tail_2",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-2, 0, 0, 4, 1, 3),
                        PartPose.offset(0, 0, 2.5F));
            }
            case "fish" -> {
                box(r, "body", -3, -4, -7, 6, 8, 11, 0, 19, 0);
                PartDefinition trunk = r.addOrReplaceChild("tail_1",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -3, 0, 5, 6, 7),
                        PartPose.offset(0, 19, 3));
                PartDefinition tail2 = trunk.addOrReplaceChild("tail_2",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-2, -2.5F, 0, 4, 5, 6),
                        PartPose.offset(0, 0, 6));
                PartDefinition tail3 = tail2.addOrReplaceChild("tail_3",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-1, -1.5F, 0, 2, 3, 5),
                        PartPose.offset(0, 0, 5));
                tail3.addOrReplaceChild("tail_fluke",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -5, 0, 1, 10, 5),
                        PartPose.offset(0, 0, 4));
                PartDefinition spine = r.getChild("body").addOrReplaceChild("spine_mid",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -3, 0, 5, 6, 5),
                        PartPose.offset(0, 0, 3));
                spine.addOrReplaceChild("spine_rear",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-1.8F, -2.2F, 0, 3.6F, 4.4F, 5),
                        PartPose.offset(0, 0, 4.5F));
                PartDefinition h = head(r, 5, 6, 4, 19, -7);
                if (look.contains("lance")) part(h, "lance", 48, -0.5F, -1, -11, 1, 1, 7);
                box(r, "dorsal_fin", -0.5F, -4, -1, 1, 4, 4, 0, 15, 0);
                box(r, "pectoral_left", -5, 0, -2, 5, 1, 4, -3, 21, -2);
                box(r, "pectoral_right", 0, 0, -2, 5, 1, 4, 3, 21, -2);
            }
            case "reptile" -> {
                box(r, "body", -3, -3, -7, 6, 6, 13, 0, 18, 0);
                box(r, "belly", -2.5F, 0, -6, 5, 2, 11, 0, 20, 0);
                PartDefinition h = head(r, 5, 4, 7, 18, -7);
                h.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 0)
                                .addBox(-2.5F, -0.5F, -5, 5, 1.5F, 5),
                        PartPose.offset(0, 1.5F, -1));
                limb(r, "leg1", -2, 20, -4, 0.9F);
                limb(r, "leg2", 2, 20, -4, 0.9F);
                limb(r, "leg3", -2, 20, 4, 0.9F);
                limb(r, "leg4", 2, 20, 4, 0.9F);
                PartDefinition tail = r.addOrReplaceChild("tail_1",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-2, -2, 0, 4, 4, 6),
                        PartPose.offset(0, 18, 6));
                PartDefinition mid = tail.addOrReplaceChild("tail_2",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, 0, 3, 3, 6),
                        PartPose.offset(0, 0, 5));
                PartDefinition tail3 = mid.addOrReplaceChild("tail_3",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-1.2F, -1.2F, 0, 2.4F, 2.4F, 5),
                        PartPose.offset(0, 0, 5));
                tail3.addOrReplaceChild("tail_4",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-1, -1, 0, 2, 2, 6),
                        PartPose.offset(0, 0, 4));
            }
            case "snake" -> {
                box(r, "body", -2, -2, -4, 4, 4, 8, 0, 21, 0);
                PartDefinition h = head(r, 4, 3, 5, 21, -4);
                if (look.contains("hood")) part(h, "hood", 0, -4, -3, -1, 8, 6, 1);
                PartDefinition segment = r.getChild("body");
                for (int i = 2; i <= 6; i++) {
                    segment = segment.addOrReplaceChild("body_" + i,
                            CubeListBuilder.create().texOffs(0, 0).addBox(-1.7F, -1.7F, 0, 3.4F, 3.4F, 4),
                            PartPose.offset(0, 0, 3.5F));
                }
                segment.addOrReplaceChild("tail_tip",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-0.8F, -0.8F, 0, 1.6F, 1.6F, 4),
                        PartPose.offset(0, 0, 3));
            }
            default -> {
                box(r, "body", -2, -2, -6, 4, 4, 10, 0, 22, 0);
                PartDefinition h = head(r, 5, 3, 5, 21.5F, -6);
                if (look.contains("hood")) part(h, "hood", 0, -4, -3, -1, 8, 6, 1);
                box(r, "mid", -1.5F, -1.5F, 0, 3, 3, 8, 0, 22.5F, 4);
                box(r, "tail", -1, -1, 0, 2, 2, 8, 0, 23, 12);
            }
        }
        PartDefinition armor = r.addOrReplaceChild("beast_armor",
                CubeListBuilder.create().texOffs(88, 0)
                        .addBox(-4.5F, -1.2F, -5.5F, 9, 2.2F, 11)
                        .texOffs(88, 14).addBox(-5.3F, -0.5F, -4.5F, 1, 5, 9)
                        .addBox(4.3F, -0.5F, -4.5F, 1, 5, 9),
                PartPose.offset(0, 9.5F, 0));
        addSpeciesDetails(r, species);
        if (species.rideable()) addSaddle(r);
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addSpeciesDetails(PartDefinition root, Species species) {
        String id = species.id();
        if (id.equals("lion")) {
            PartDefinition head = root.getChild("head");
            for (int i = 0; i < 3; i++) {
                float radius = 4.5F - i * 0.65F;
                head.addOrReplaceChild("mane_layer_" + i,
                        CubeListBuilder.create().texOffs(0, 0)
                                .addBox(-radius, -radius, -2.0F - i * 0.35F, radius * 2, radius * 2, 2),
                        PartPose.offset(0, 0, 0));
            }
        } else if (id.equals("bengal_tiger") || id.equals("siberian_tiger")) {
            PartDefinition head = root.getChild("head");
            for (int side : new int[] {-1, 1}) {
                head.addOrReplaceChild("cheek_ruff_" + side,
                        CubeListBuilder.create().texOffs(0, 0).addBox(side < 0 ? -4 : 2, -1, -3, 2, 4, 3),
                        PartPose.ZERO);
            }
        } else if (id.equals("brown_bear") || id.equals("black_bear") || id.equals("polar_bear")
                || id.equals("giant_panda") || id.equals("sun_bear")) {
            box(root, "shoulder_hump", -4, -7, -4, 8, 4, 8, 0, 12, -2);
            box(root, "round_muzzle", -2, -2, -3, 4, 3, 3, 0, 10, -8);
            for (int side : new int[] {-1, 1}) {
                box(root.getChild("head"), "round_ear_" + side, side < 0 ? -4 : 2.5F,
                        -4.5F, -1, 1.5F, 1.5F, 1, 0, 0, 0);
            }
        } else if (id.equals("white_rhino")) {
            PartDefinition head = root.getChild("head");
            PartDefinition horn = head.addOrReplaceChild("front_horn",
                    CubeListBuilder.create().texOffs(48, 112).addBox(-1, -3, -0.8F, 2, 4, 1.6F),
                    PartPose.offset(0, -4, -7));
            horn.addOrReplaceChild("front_horn_tip",
                    CubeListBuilder.create().texOffs(48, 112).addBox(-0.55F, -2.4F, -0.5F, 1.1F, 2.6F, 1),
                    PartPose.offsetAndRotation(0, -2, 0, 0, 0, 0.08F));
            part(head, "second_horn", 48, -0.5F, -5, -8, 1, 3, 1);
        } else if (id.equals("hippo")) {
            root.addOrReplaceChild("wide_jaw",
                    CubeListBuilder.create().texOffs(0, 0).addBox(-4, -1, -5, 8, 3, 4),
                    PartPose.offset(0, 13, -9));
        } else if (id.equals("moose")) {
            PartDefinition head = root.getChild("head");
            for (int side : new int[] {-1, 1}) {
                head.addOrReplaceChild("palmate_antler_" + side,
                        CubeListBuilder.create().texOffs(48, 112)
                                .addBox(side < 0 ? -8 : 3, -10, -4, 5, 6, 1),
                        PartPose.ZERO);
            }
        } else if (id.equals("american_bison") || id.equals("cape_buffalo") || id.equals("muskox")
                || id.equals("yak")) {
            PartDefinition head = root.getChild("head");
            box(root, "shoulder_ridge", -4.5F, -7, -5, 9, 6, 8, 0, 12, -4);
            for (int side : new int[] {-1, 1}) {
                PartDefinition horn = head.addOrReplaceChild("curved_horn_base_" + side,
                        CubeListBuilder.create().texOffs(48, 112)
                                .addBox(-0.8F, -0.5F, -0.8F, 1.6F, 2.6F, 1.6F),
                        PartPose.offset(side * 2.2F, -5, -2));
                horn.addOrReplaceChild("curved_horn_tip_" + side,
                        CubeListBuilder.create().texOffs(48, 112)
                                .addBox(-0.55F, -2.4F, -0.55F, 1.1F, 2.6F, 1.1F),
                        PartPose.offsetAndRotation(side * 0.2F, -1.7F, 0, 0, 0, side * 0.2F));
            }
        } else if (id.equals("white_tailed_deer") || id.equals("red_deer")
                || id.equals("reindeer") || id.equals("wildebeest") || id.equals("kudu")
                || id.equals("oryx") || id.equals("impala") || id.equals("thomson_gazelle")
                || id.equals("addax") || id.equals("ibex") || id.equals("bighorn_sheep")) {
            PartDefinition head = root.getChild("head");
            for (int side : new int[] {-1, 1}) {
                PartDefinition base = head.addOrReplaceChild("horn_base_" + side,
                        CubeListBuilder.create().texOffs(48, 112)
                                .addBox(-0.55F, -0.5F, -0.55F, 1.1F, 3.4F, 1.1F),
                        PartPose.offset(side * 1.8F, -5, -3));
                base.addOrReplaceChild("horn_branch_" + side,
                        CubeListBuilder.create().texOffs(48, 112)
                                .addBox(side < 0 ? -0.5F : 0, -2.7F, -0.5F, 0.9F, 3, 0.9F),
                        PartPose.offsetAndRotation(side * 0.25F, -0.8F, 0, 0, 0, side * 0.22F));
            }
        } else if (id.equals("peacock")) {
            for (int i = 0; i < 7; i++) {
                float spread = (i - 3) * 1.15F;
                root.addOrReplaceChild("tail_fan_" + i,
                        CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -7, 0, 1, 8, 1),
                        PartPose.offset(spread, 13, 6));
            }
        } else if (id.equals("hammerhead_shark")) {
            box(root.getChild("head"), "hammer_head", -6, -1, -3, 12, 2, 3, 0, 0, -2);
        } else if (id.equals("manta_ray")) {
            box(root, "ray_disc", -8, -1, -6, 16, 2, 12, 0, 19, -1);
        } else if (id.equals("saltwater_crocodile") || id.equals("american_alligator")
                || id.equals("gharial") || id.equals("monitor_lizard")) {
            for (int i = 0; i < 5; i++) {
                box(root, "scute_" + i, -2.5F, -0.5F, -3, 5, 1, 2, 0, 14, i * 2 - 3);
            }
        } else if (id.equals("spider_monkey") || id.equals("howler_monkey")
                || id.equals("binturong") || id.equals("opossum")) {
            PartDefinition tail = root.getChild("tail_1");
            tail.addOrReplaceChild("tail_curl",
                    CubeListBuilder.create().texOffs(48, 112).addBox(-0.6F, -0.6F, 0, 1.2F, 1.2F, 4),
                    PartPose.offsetAndRotation(0, 3, 0, -0.7F, 0, 0.25F));
        }
    }

    private static void addSaddle(PartDefinition root) {
        PartDefinition saddle = root.addOrReplaceChild("saddle",
                CubeListBuilder.create().texOffs(64, 0).addBox(-3, -1, -2, 6, 2, 5),
                PartPose.offset(0, 9.5F, 0));
        saddle.addOrReplaceChild("saddle_seat",
                CubeListBuilder.create().texOffs(64, 8).addBox(-2.5F, -1.5F, -1.5F, 5, 1, 4),
                PartPose.ZERO);
        for (int side : new int[] {-1, 1}) {
            saddle.addOrReplaceChild("stirrup_" + side,
                    CubeListBuilder.create().texOffs(80, 0).addBox(side < 0 ? -4 : 3, 2, -1, 1, 3, 1),
                    PartPose.ZERO);
            saddle.addOrReplaceChild("girth_" + side,
                    CubeListBuilder.create().texOffs(84, 0).addBox(side < 0 ? -3 : 2.5F, 0, 1, 0.5F, 6, 1),
                    PartPose.ZERO);
        }
    }

    private static void limb(PartDefinition root, String name, float x, float y, float z, float width) {
        limb(root, name, x, y, z, width, 1.0F);
    }

    private static void limb(PartDefinition root, String name, float x, float y, float z,
                             float width, float lengthScale) {
        PartDefinition upper = root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(0, 0).addBox(-width, 0, -width, width * 2, 3.5F * lengthScale, width * 2),
                PartPose.offset(x, y, z));
        PartDefinition lower = upper.addOrReplaceChild("knee",
                CubeListBuilder.create().texOffs(0, 0).addBox(-width * 0.75F, 0, -width * 0.75F,
                        width * 1.5F, 3.0F * lengthScale, width * 1.5F),
                PartPose.offset(0, 3.0F * lengthScale, 0));
        PartDefinition hock = lower.addOrReplaceChild("hock",
                CubeListBuilder.create().texOffs(0, 0).addBox(-width * 0.65F, 0, -width * 0.65F,
                        width * 1.3F, 2.6F * lengthScale, width * 1.3F),
                PartPose.offset(0, 2.6F * lengthScale, 0));
        hock.addOrReplaceChild("foot",
                CubeListBuilder.create().texOffs(0, 0).addBox(-width, 0, -width * 1.4F,
                        width * 2, 2, width * 2.2F),
                PartPose.offset(0, 2.4F * lengthScale, -0.1F));
    }

    public static class Model extends HierarchicalModel<WildAnimal> {
        private final ModelPart root;
        private final SpeciesAnatomy.Profile anatomy;
        private final SpeciesGeometryProfiles.Profile geometry;
        private float sitBlend;
        private float movementBlend;
        private float flightBlend;

        public Model(ModelPart root, Species species) {
            this.root = root;
            this.anatomy = SpeciesAnatomy.forSpecies(species.id());
            this.geometry = SpeciesGeometryProfiles.forSpecies(species.id());
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(WildAnimal a, float swing, float amount, float age, float yaw, float pitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            boolean highDetail = WildhavenPerformance.isHighDetailRange(a);
            ModelPart saddle = safeChild(root, "saddle");
            if (saddle != null) saddle.visible = a.isSaddled();
            ModelPart armor = safeChild(root, "beast_armor");
            if (armor != null) armor.visible = a.armorTier() > 0;
            float sitTarget = a.isSitting() ? 1 : 0;
            float movementTarget = a.isSitting() ? 0 : Mth.clamp(amount, 0, 1);
            float flightTarget = a.species().shape().equals("bird") && !a.onGround() ? 1 : 0;
            sitBlend = Mth.lerp(0.22F, sitBlend, sitTarget);
            movementBlend = Mth.lerp(0.28F, movementBlend, movementTarget);
            flightBlend = Mth.lerp(0.2F, flightBlend, flightTarget);

            ModelPart torso = safeChild(root, "body");
            if (torso != null) {
                torso.xScale = anatomy.bodyWidth() * geometry.width();
                torso.yScale = anatomy.bodyHeight() * geometry.height()
                        + (highDetail ? Mth.sin(age * 0.08F) * anatomy.idleSway() : 0);
                torso.zScale = anatomy.bodyLength() * geometry.length();
                if (a.isBaby()) {
                    torso.xScale *= 0.62F;
                    torso.yScale *= 0.62F;
                    torso.zScale *= 0.62F;
                }
            }
            String speciesId = a.species().id();
            boolean camelStyle = Set.of(
                    "african_elephant", "white_rhino", "hippo", "giraffe", "dromedary_camel",
                    "bactrian_camel", "american_bison", "cape_buffalo", "muskox", "yak",
                    "moose", "white_tailed_deer", "red_deer", "reindeer", "eland",
                    "kudu", "oryx", "springbok", "thomson_gazelle", "impala",
                    "wild_donkey", "zebra").contains(speciesId);
            root.y = Mth.lerp(sitBlend, 0, camelStyle ? -7.0F : 4.0F);
            ModelPart head = safeChild(root, "head");
            if (head != null) {
                head.xScale = anatomy.headScale();
                head.yScale = anatomy.headScale();
                head.zScale = anatomy.headScale();
                if (a.isBaby()) {
                    head.xScale *= 1.28F;
                    head.yScale *= 1.28F;
                    head.zScale *= 1.28F;
                }
                head.yRot = yaw * Mth.DEG_TO_RAD;
            }
            float phase = swing * anatomy.strideFrequency() * 2.0F;
            float gaitBob = Mth.cos(phase) * movementBlend * anatomy.strideAmplitude();
            if (head != null) {
                head.xRot = pitch * Mth.DEG_TO_RAD + Mth.sin(age * 0.11F) * 0.025F
                        - gaitBob * 0.025F + sitBlend * 0.16F;
            }

            for (String name : new String[] {"leg1", "leg2", "leg3", "leg4"}) {
                ModelPart upper = safeChild(root, name);
                if (upper == null) continue;
                upper.xScale = anatomy.limbScale();
                upper.zScale = anatomy.limbScale();
                ModelPart knee = safeChild(upper, "knee");
                if (knee != null) {
                    knee.xScale = anatomy.limbScale();
                    knee.zScale = anatomy.limbScale();
                    ModelPart hock = safeChild(knee, "hock");
                    if (hock != null) {
                        hock.xScale = anatomy.limbScale();
                        hock.zScale = anatomy.limbScale();
                    }
                }
            }
            for (String tailName : new String[] {"tail", "tail_1"}) {
                ModelPart tail = safeChild(root, tailName);
                if (tail == null) continue;
                tail.xScale = anatomy.tailScale() * geometry.tail();
                tail.zScale = anatomy.tailScale() * geometry.tail();
            }
            ModelPart chest = safeChild(root, "chest");
            if (chest != null) {
                chest.yScale = 1 + (highDetail ? Mth.sin(age * 0.08F) * anatomy.idleSway() : 0);
            }
            if (a.isBaby()) {
                for (String hidden : new String[] {"mane", "mane_chest", "tuskl", "tuskr",
                        "antlerl", "antlerr", "hornl", "hornr", "nosehorn", "front_horn",
                        "front_horn_tip", "second_horn", "tusk_base_-1", "tusk_base_1",
                        "tusk_tip_-1", "tusk_tip_1", "palmate_antler_-1", "palmate_antler_1"}) {
                    ModelPart part = safeChild(root, hidden);
                    if (part != null) part.visible = false;
                }
                ModelPart babyHead = safeChild(root, "head");
                if (babyHead != null) {
                    for (String hidden : new String[] {"mane", "mane_layer_0", "mane_layer_1",
                            "mane_layer_2", "tuskl", "tuskr", "antlerl", "antlerr",
                            "hornl", "hornr", "nosehorn", "front_horn", "front_horn_tip",
                            "second_horn", "tusk_base_-1", "tusk_base_1", "tusk_tip_-1",
                            "tusk_tip_1", "palmate_antler_-1", "palmate_antler_1",
                            "curved_horn_base_-1", "curved_horn_base_1"}) {
                        ModelPart part = safeChild(babyHead, hidden);
                        if (part != null) part.visible = false;
                    }
                }
            }
            ModelPart tail = safeChild(root, "tail_1");
            String shape = a.species().shape();
            if (shape.equals("quad")) {
                if (torso != null) torso.xRot = 0.12F * sitBlend + gaitBob * 0.025F;
                animateQuadrupedLeg("leg1", -0.9F, 1.65F, -0.45F, phase, 0, true);
                animateQuadrupedLeg("leg2", -0.9F, 1.65F, -0.45F, phase, Mth.PI, true);
                animateQuadrupedLeg("leg3", 1.15F, -1.7F, 0.5F, phase, Mth.PI, false);
                animateQuadrupedLeg("leg4", 1.15F, -1.7F, 0.5F, phase, 0, false);
                if (sitBlend > 0 && camelStyle) {
                    for (String legName : new String[] {"leg1", "leg2", "leg3", "leg4"}) {
                        ModelPart upper = safeChild(root, legName);
                        if (upper == null) continue;
                        upper.xRot = Mth.lerp(sitBlend, upper.xRot, legName.endsWith("1")
                                || legName.endsWith("2") ? 1.48F : -1.48F);
                        ModelPart knee = safeChild(upper, "knee");
                        if (knee != null) {
                            knee.xRot = Mth.lerp(sitBlend, knee.xRot,
                                    legName.endsWith("1") || legName.endsWith("2") ? -2.65F : 2.65F);
                            ModelPart hock = safeChild(knee, "hock");
                            if (hock != null) hock.xRot = Mth.lerp(sitBlend, hock.xRot, 1.35F);
                        }
                    }
                    if (torso != null) torso.yScale = Mth.lerp(sitBlend, torso.yScale, anatomy.bodyHeight() * 0.72F);
                    if (head != null) head.xRot = Mth.lerp(sitBlend, head.xRot, 0.32F);
                }
                if (a.isBaby() && a.isPassenger()) {
                    for (String legName : new String[] {"leg1", "leg2", "leg3", "leg4"}) {
                        ModelPart leg = safeChild(root, legName);
                        if (leg == null) continue;
                        leg.xRot = Mth.lerp(0.65F, leg.xRot,
                                legName.endsWith("1") || legName.endsWith("3") ? -0.95F : 0.95F);
                        ModelPart knee = safeChild(leg, "knee");
                        if (knee != null) knee.xRot = Mth.lerp(0.65F, knee.xRot, -1.3F);
                        ModelPart hock = safeChild(knee, "hock");
                        if (hock != null) hock.xRot = Mth.lerp(0.65F, hock.xRot, 1.1F);
                    }
                }
                if (tail != null) {
                    if (highDetail) animateTail(tail, 0, age, 0.18F);
                    else {
                        tail.xRot = 0.18F;
                        tail.yRot = 0;
                        tail.zRot = 0;
                    }
                }
                ModelPart neck = safeChild(root, "neck_lower");
                if (neck != null) {
                    neck.xRot = -0.08F - gaitBob * 0.035F + Mth.sin(age * 0.07F) * anatomy.idleSway();
                    ModelPart upperNeck = safeChild(neck, "neck_upper");
                    if (upperNeck != null) upperNeck.xRot = 0.14F + gaitBob * 0.02F;
                }
                ModelPart trunk1 = safeChild(head, "trunk_1");
                if (trunk1 != null && highDetail) {
                    trunk1.xRot = Mth.lerp(0.55F, trunk1.xRot,
                            0.35F + Mth.sin(age * anatomy.tailSpeed()) * 0.045F);
                    ModelPart trunk2 = safeChild(trunk1, "trunk_2");
                    if (trunk2 != null) {
                        trunk2.xRot = Mth.lerp(0.55F, trunk2.xRot,
                                0.25F + Mth.sin(age * anatomy.tailSpeed() - 0.65F) * 0.04F);
                        ModelPart trunk3 = safeChild(trunk2, "trunk_3");
                        if (trunk3 != null) {
                            trunk3.xRot = Mth.lerp(0.55F, trunk3.xRot,
                                    -0.20F + Mth.sin(age * anatomy.tailSpeed() - 1.3F) * 0.035F);
                            ModelPart trunk4 = safeChild(trunk3, "trunk_4");
                            if (trunk4 != null) trunk4.xRot = Mth.lerp(0.55F, trunk4.xRot,
                                    -0.35F + Mth.sin(age * anatomy.tailSpeed() - 1.95F) * 0.03F);
                        }
                    }
                }
                if (a.species().id().equals("hippo")) {
                    ModelPart jaw = safeChild(root, "wide_jaw");
                    if (jaw != null) jaw.xRot = Mth.lerp(0.55F, jaw.xRot,
                            0.06F + Math.max(0, Mth.sin(age * 0.08F)) * 0.28F + gaitBob * 0.08F);
                }
            } else if (shape.equals("bird")) {
                animateBirdLeg("leg1", phase, 0);
                animateBirdLeg("leg2", phase, Mth.PI);
                if (torso != null) torso.xRot = 0.2F * sitBlend;
                float flap = Mth.sin(age * anatomy.strideFrequency()) * 1.1F * flightBlend;
                animateWing("left", flap, -1);
                animateWing("right", -flap, 1);
                if (tail != null) {
                    if (highDetail) animateTail(tail, 0, age, 0.15F);
                    else {
                        tail.xRot = 0.15F;
                        tail.yRot = 0;
                        tail.zRot = 0;
                    }
                }
            } else if (shape.equals("fish")) {
                if (torso != null) torso.xRot = 0.08F * sitBlend;
                float wave = Mth.sin(age * 0.22F) * 0.2F + Mth.clamp(yaw * Mth.DEG_TO_RAD, -0.5F, 0.5F) * 0.12F;
                ModelPart tail2 = safeChild(tail, "tail_2");
                ModelPart tail3 = safeChild(tail2, "tail_3");
                if (tail != null) tail.yRot = Mth.lerp(0.5F, tail.yRot, highDetail ? wave : 0);
                if (tail2 != null) tail2.yRot = highDetail ? Mth.sin(age * 0.22F - 0.65F) * 0.24F : 0;
                if (tail3 != null) {
                    tail3.yRot = highDetail ? Mth.sin(age * 0.22F - 1.3F) * 0.28F : 0;
                    ModelPart fluke = safeChild(tail3, "tail_fluke");
                    if (fluke != null) fluke.yRot = highDetail ? Mth.sin(age * 0.22F - 1.95F) * 0.32F : 0;
                }
                ModelPart pectoralLeft = safeChild(root, "pectoral_left");
                ModelPart pectoralRight = safeChild(root, "pectoral_right");
                if (pectoralLeft != null) pectoralLeft.zRot = 0.12F + Mth.sin(age * 0.18F) * 0.08F;
                if (pectoralRight != null) pectoralRight.zRot = -0.12F - Mth.sin(age * 0.18F) * 0.08F;
                ModelPart bodySpine = torso;
                for (String part : new String[] {"spine_mid", "spine_rear"}) {
                    bodySpine = safeChild(bodySpine, part);
                    if (bodySpine == null) break;
                    bodySpine.yRot = Mth.sin(age * 0.22F - (part.equals("spine_mid") ? 0.55F : 1.05F)) * 0.08F;
                }
            } else if (shape.equals("reptile")) {
                if (torso != null) torso.y += sitBlend * 2.0F;
                animateQuadrupedLeg("leg1", 0.2F, 0.4F, 0.1F, phase, 0, true);
                animateQuadrupedLeg("leg2", 0.2F, 0.4F, 0.1F, phase, Mth.PI, true);
                animateQuadrupedLeg("leg3", 0.2F, 0.4F, 0.1F, phase, Mth.PI, false);
                animateQuadrupedLeg("leg4", 0.2F, 0.4F, 0.1F, phase, 0, false);
                if (tail != null) {
                    if (highDetail) {
                        animateTail(tail, 0, age, 0.12F);
                        animateTailWave(tail, 0, age);
                    } else {
                        tail.xRot = 0.12F;
                        tail.yRot = 0;
                        tail.zRot = 0;
                    }
                }
            } else if (shape.equals("snake")) {
                ModelPart segment = torso;
                if (segment != null) segment.yRot = highDetail ? Mth.sin(age * 0.18F) * 0.035F : 0;
                for (int i = 2; i <= 6 && segment != null; i++) {
                    segment = safeChild(segment, "body_" + i);
                    if (segment == null) break;
                    segment.yRot = highDetail ? Mth.sin(age * 0.18F - i * 0.55F) * 0.065F : 0;
                }
                ModelPart tip = safeChild(segment, "tail_tip");
                if (tip != null) tip.yRot = Mth.sin(age * 0.18F - 5.2F) * 0.08F;
            } else {
                ModelPart mid = safeChild(root, "mid");
                if (mid != null) mid.yRot = Mth.sin(age * 0.2F) * 0.3F;
                ModelPart simpleTail = safeChild(root, "tail");
                if (simpleTail != null) animateTail(simpleTail, 0, age, 0.2F);
            }
        }

        private void animateQuadrupedLeg(String name, float restUpper, float restKnee,
                                         float restFoot, float phase, float phaseOffset, boolean foreleg) {
            ModelPart upper = safeChild(root, name);
            if (upper == null) return;
            float legPhase = phase + phaseOffset;
            float swing = Mth.cos(legPhase) * 1.05F * movementBlend * anatomy.strideAmplitude();
            float lift = Math.max(0.0F, Mth.sin(legPhase - 0.5F)) * movementBlend;
            upper.xRot = Mth.lerp(sitBlend, swing, restUpper);
            ModelPart knee = safeChild(upper, "knee");
            if (knee == null) return;
            knee.xRot = Mth.lerp(sitBlend, lift * (foreleg ? 0.85F : 0.65F), restKnee);
            ModelPart hock = safeChild(knee, "hock");
            if (hock == null) return;
            hock.xRot = Mth.lerp(sitBlend, -lift * 0.35F, foreleg ? -0.18F : -0.72F);
            ModelPart foot = safeChild(hock, "foot");
            if (foot != null) foot.xRot = Mth.lerp(sitBlend, -swing * 0.35F - lift * 0.2F, restFoot);
        }

        private void animateBirdLeg(String name, float phase, float phaseOffset) {
            ModelPart upper = safeChild(root, name);
            if (upper == null) return;
            float legPhase = phase + phaseOffset;
            float stride = Mth.cos(legPhase) * movementBlend;
            float lift = Math.max(0, Mth.sin(legPhase - 0.5F)) * movementBlend;
            upper.xRot = Mth.lerp(sitBlend, stride * 0.4F, 1.4F);
            ModelPart knee = safeChild(upper, "knee");
            if (knee == null) return;
            knee.xRot = Mth.lerp(sitBlend, lift, -1.4F);
            ModelPart hock = safeChild(knee, "hock");
            if (hock == null) return;
            hock.xRot = Mth.lerp(sitBlend, -lift * 0.3F, -0.2F);
            ModelPart foot = safeChild(hock, "foot");
            if (foot != null) foot.xRot = -upper.xRot * 0.35F;
        }

        private void animateWing(String side, float flap, int sign) {
            ModelPart inner = safeChild(root, "wing_" + side);
            ModelPart outer = safeChild(inner, "wing_outer_" + side);
            ModelPart feathers = safeChild(outer, "wing_feathers_" + side);
            if (inner == null || outer == null || feathers == null) return;
            inner.zRot = Mth.lerp(flightBlend, sign * 0.08F, flap);
            inner.xRot = Mth.lerp(flightBlend, -0.06F, Mth.sin(flap) * 0.22F);
            outer.zRot = Mth.lerp(flightBlend, sign * 0.04F, flap * 0.72F);
            feathers.zRot = Mth.lerp(flightBlend, 0, flap * 0.48F);
        }

        private void animateTail(ModelPart segment, int index, float age, float restAngle) {
            float segmentRest = restAngle * (float) Math.pow(0.75F, index);
            segment.xRot = Mth.lerp(0.65F, segment.xRot, segmentRest
                    + Mth.sin(age * anatomy.tailSpeed() - index * 0.65F) * (0.08F + index * 0.018F));
            segment.yRot = Mth.lerp(0.65F, segment.yRot, Mth.sin(
                    age * anatomy.tailSpeed() * 0.85F - index * 0.65F) * (0.035F + index * 0.018F));
            String next = "tail_" + (index + 2);
            ModelPart nextSegment = safeChild(segment, next);
            if (nextSegment != null) animateTail(nextSegment, index + 1, age - 1.5F, restAngle * 0.75F);
        }

        private void animateTailWave(ModelPart segment, int index, float age) {
            segment.yRot = Mth.lerp(0.6F, segment.yRot,
                    Mth.sin(age * 0.16F - index * 0.65F) * (0.12F + index * 0.035F));
            String next = "tail_" + (index + 2);
            ModelPart nextSegment = safeChild(segment, next);
            if (nextSegment != null) animateTailWave(nextSegment, index + 1, age - 2.0F);
        }
    }
}
