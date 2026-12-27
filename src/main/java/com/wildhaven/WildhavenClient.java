package com.wildhaven;

import com.mojang.blaze3d.vertex.PoseStack;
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
                event.registerLayerDefinition(layer(k), () -> mesh(k)));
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

    static void box(PartDefinition root, String name, float x, float y, float z, int w, int h, int d,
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

    // The ground is at y = 24; the front of each animal faces negative z
    static LayerDefinition mesh(String key) {
        return mesh(Species.byId(key));
    }

    static LayerDefinition mesh(Species species) {
        String shape = species.shape();
        java.util.Set<String> look = species.look().isEmpty() ? java.util.Set.of()
                : java.util.Set.of(species.look().split("_"));
        boolean neck = look.contains("neck");
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        switch (shape) {
            case "quad" -> {
                box(r, "body", -4, -4, -7, 8, 8, 14, 0, 14, 0);
                box(r, "chest", -3.5F, -5, -4, 7, 7, 7, 0, 14, -4);
                box(r, "haunches", -3.5F, -4.5F, 2, 7, 6, 5, 0, 14, 3);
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
                            PartPose.offset(0, 12, -6));
                    lower.addOrReplaceChild("neck_upper",
                            CubeListBuilder.create().texOffs(0, 0)
                                    .addBox(-1.5F, -upperNeckLength + 1, -1.5F, 3, upperNeckLength, 3),
                            PartPose.offset(0, -lowerNeckLength + 1, -1));
                }
                for (int side : new int[] {-1, 1}) {
                    String n = side < 0 ? "l" : "r";
                    if (look.contains("ears")) part(h, "ear" + n, 0, side * 2 - 1, -5, -3, 2, 2, 1);
                    if (look.contains("bigears")) part(h, "bigear" + n, 0, side < 0 ? -6 : 3, -7, -3, 3, 7, 1);
                    if (look.contains("horns")) part(h, "horn" + n, 48, side * 2 - 0.5F, -7, -3, 1, 4, 1);
                    if (look.contains("tusks")) part(h, "tusk" + n, 48, side * 2 - 0.5F, 1, -7, 1, 5, 1);
                    if (look.contains("antlers")) {
                        part(h, "antler" + n, 48, side * 2 - 0.5F, -8, -3, 1, 5, 1);
                        part(h, "branch" + n, 48, side < 0 ? -6 : 2, -8, -3, 4, 1, 1);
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
                if (look.contains("mane")) part(h, "mane", 0, -5, -5, -3, 10, 10, 3);
                if (look.contains("hump")) box(r, "hump", -3, -7, -3, 6, 3, 6, 0, 14, 0);
                limb(r, "leg1", -2.5F, 18, -5, 1.4F);
                limb(r, "leg2", 2.5F, 18, -5, 1.4F);
                limb(r, "leg3", -2.5F, 18, 5, 1.0F);
                limb(r, "leg4", 2.5F, 18, 5, 1.0F);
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
                box(r, "body", -3, -4, -4, 6, 7, 9, 0, 16, 0);
                PartDefinition h = head(r, 4, 4, 4, neck ? 3 : 10, -2);
                part(h, "beak", 48, -1, -1, -6, 2, 2, 2);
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
                for (int i = 2; i <= 8; i++) {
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
        } else if (id.equals("white_rhino")) {
            PartDefinition head = root.getChild("head");
            part(head, "second_horn", 48, -0.5F, -5, -8, 1, 3, 1);
        } else if (id.equals("hippo")) {
            box(root, "wide_jaw", -4, -1, -5, 8, 3, 4, 0, 13, -9);
        } else if (id.equals("moose")) {
            PartDefinition head = root.getChild("head");
            for (int side : new int[] {-1, 1}) {
                head.addOrReplaceChild("palmate_antler_" + side,
                        CubeListBuilder.create().texOffs(48, 112)
                                .addBox(side < 0 ? -8 : 3, -10, -4, 5, 6, 1),
                        PartPose.ZERO);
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
        PartDefinition upper = root.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(0, 0).addBox(-width, 0, -width, width * 2, 4, width * 2),
                PartPose.offset(x, y, z));
        PartDefinition lower = upper.addOrReplaceChild("knee",
                CubeListBuilder.create().texOffs(0, 0).addBox(-width * 0.75F, 0, -width * 0.75F,
                        width * 1.5F, 4, width * 1.5F),
                PartPose.offset(0, 3.5F, 0));
        lower.addOrReplaceChild("foot",
                CubeListBuilder.create().texOffs(0, 0).addBox(-width, 0, -width * 1.4F,
                        width * 2, 2, width * 2.2F),
                PartPose.offset(0, 3.5F, -0.1F));
    }

    public static class Model extends HierarchicalModel<WildAnimal> {
        private final ModelPart root;
        private final SpeciesAnatomy.Profile anatomy;
        private float sitBlend;
        private float movementBlend;
        private float flightBlend;

        public Model(ModelPart root, Species species) {
            this.root = root;
            this.anatomy = SpeciesAnatomy.forSpecies(species.id());
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(WildAnimal a, float swing, float amount, float age, float yaw, float pitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            if (root.hasChild("saddle")) root.getChild("saddle").visible = a.isSaddled();
            float sitTarget = a.isSitting() ? 1 : 0;
            float movementTarget = a.isSitting() ? 0 : Mth.clamp(amount, 0, 1);
            float flightTarget = a.species().shape().equals("bird") && !a.onGround() ? 1 : 0;
            sitBlend = Mth.lerp(0.22F, sitBlend, sitTarget);
            movementBlend = Mth.lerp(0.28F, movementBlend, movementTarget);
            flightBlend = Mth.lerp(0.2F, flightBlend, flightTarget);

            ModelPart torso = root.getChild("body");
            torso.xScale = anatomy.bodyWidth();
            torso.yScale = anatomy.bodyHeight() + Mth.sin(age * 0.08F) * anatomy.idleSway();
            torso.zScale = anatomy.bodyLength();
            root.y = 4.0F * sitBlend;
            ModelPart head = root.getChild("head");
            head.xScale = anatomy.headScale();
            head.yScale = anatomy.headScale();
            head.zScale = anatomy.headScale();
            head.yRot = yaw * Mth.DEG_TO_RAD;
            float phase = swing * anatomy.strideFrequency() * 2.0F;
            float gaitBob = Mth.cos(phase) * movementBlend * anatomy.strideAmplitude();
            head.xRot = pitch * Mth.DEG_TO_RAD + Mth.sin(age * 0.11F) * 0.025F
                    - gaitBob * 0.025F + sitBlend * 0.16F;

            for (String name : new String[] {"leg1", "leg2", "leg3", "leg4"}) {
                if (!root.hasChild(name)) continue;
                ModelPart upper = root.getChild(name);
                upper.xScale = anatomy.limbScale();
                upper.zScale = anatomy.limbScale();
                upper.getChild("knee").xScale = anatomy.limbScale();
                upper.getChild("knee").zScale = anatomy.limbScale();
            }
            for (String tailName : new String[] {"tail", "tail_1"}) {
                if (!root.hasChild(tailName)) continue;
                root.getChild(tailName).xScale = anatomy.tailScale();
                root.getChild(tailName).zScale = anatomy.tailScale();
            }
            if (root.hasChild("chest")) {
                root.getChild("chest").yScale = 1 + Mth.sin(age * 0.08F) * anatomy.idleSway();
            }
            String shape = a.species().shape();
            if (shape.equals("quad")) {
                torso.xRot = 0.12F * sitBlend + gaitBob * 0.025F;
                animateQuadrupedLeg("leg1", -0.9F, 1.65F, -0.45F, phase, 0, true);
                animateQuadrupedLeg("leg2", -0.9F, 1.65F, -0.45F, phase, Mth.PI, true);
                animateQuadrupedLeg("leg3", 1.15F, -1.7F, 0.5F, phase, Mth.PI, false);
                animateQuadrupedLeg("leg4", 1.15F, -1.7F, 0.5F, phase, 0, false);
                animateTail(root.getChild("tail_1"), 0, age, 0.18F);
                if (root.hasChild("neck_lower")) {
                    ModelPart neck = root.getChild("neck_lower");
                    neck.xRot = -0.08F - gaitBob * 0.035F + Mth.sin(age * 0.07F) * anatomy.idleSway();
                    neck.getChild("neck_upper").xRot = 0.14F + gaitBob * 0.02F;
                }
                if (root.getChild("head").hasChild("trunk_1")) {
                    ModelPart trunk1 = root.getChild("head").getChild("trunk_1");
                    trunk1.xRot = 0.61F + Mth.sin(age * anatomy.tailSpeed()) * 0.045F;
                    ModelPart trunk2 = trunk1.getChild("trunk_2");
                    trunk2.xRot = 0.44F + Mth.sin(age * anatomy.tailSpeed() - 0.65F) * 0.04F;
                    ModelPart trunk3 = trunk2.getChild("trunk_3");
                    trunk3.xRot = 0.2F + Mth.sin(age * anatomy.tailSpeed() - 1.3F) * 0.035F;
                    trunk3.getChild("trunk_4").xRot = -0.1F
                            + Mth.sin(age * anatomy.tailSpeed() - 1.95F) * 0.03F;
                }
            } else if (shape.equals("bird")) {
                animateBirdLeg("leg1", phase, 0);
                animateBirdLeg("leg2", phase, Mth.PI);
                torso.xRot = 0.2F * sitBlend;
                float flap = Mth.sin(age * anatomy.strideFrequency()) * 1.1F * flightBlend;
                animateWing("left", flap, -1);
                animateWing("right", -flap, 1);
                animateTail(root.getChild("tail_1"), 0, age, 0.15F);
            } else if (shape.equals("fish")) {
                torso.xRot = 0.08F * sitBlend;
                float wave = Mth.sin(age * 0.22F) * 0.2F + Mth.clamp(yaw * Mth.DEG_TO_RAD, -0.5F, 0.5F) * 0.12F;
                root.getChild("tail_1").yRot = wave;
                root.getChild("tail_1").getChild("tail_2").yRot = Mth.sin(age * 0.22F - 0.65F) * 0.24F;
                ModelPart tail3 = root.getChild("tail_1").getChild("tail_2").getChild("tail_3");
                tail3.yRot = Mth.sin(age * 0.22F - 1.3F) * 0.28F;
                tail3.getChild("tail_fluke").yRot = Mth.sin(age * 0.22F - 1.95F) * 0.32F;
                root.getChild("pectoral_left").zRot = 0.12F + Mth.sin(age * 0.18F) * 0.08F;
                root.getChild("pectoral_right").zRot = -0.12F - Mth.sin(age * 0.18F) * 0.08F;
            } else if (shape.equals("reptile")) {
                torso.y += sitBlend * 2.0F;
                animateQuadrupedLeg("leg1", 0.2F, 0.4F, 0.1F, phase, 0, true);
                animateQuadrupedLeg("leg2", 0.2F, 0.4F, 0.1F, phase, Mth.PI, true);
                animateQuadrupedLeg("leg3", 0.2F, 0.4F, 0.1F, phase, Mth.PI, false);
                animateQuadrupedLeg("leg4", 0.2F, 0.4F, 0.1F, phase, 0, false);
                animateTail(root.getChild("tail_1"), 0, age, 0.12F);
                animateTailWave(root.getChild("tail_1"), 0, age);
            } else if (shape.equals("snake")) {
                ModelPart segment = root.getChild("body");
                segment.yRot = Mth.sin(age * 0.18F) * 0.035F;
                for (int i = 2; i <= 8; i++) {
                    segment = segment.getChild("body_" + i);
                    segment.yRot = Mth.sin(age * 0.18F - i * 0.55F) * 0.065F;
                }
                segment.getChild("tail_tip").yRot = Mth.sin(age * 0.18F - 5.2F) * 0.08F;
            } else {
                root.getChild("mid").yRot = Mth.sin(age * 0.2F) * 0.3F;
                animateTail(root.getChild("tail"), 0, age, 0.2F);
            }
        }

        private void animateQuadrupedLeg(String name, float restUpper, float restKnee,
                                         float restFoot, float phase, float phaseOffset, boolean foreleg) {
            ModelPart upper = root.getChild(name);
            float legPhase = phase + phaseOffset;
            float swing = Mth.cos(legPhase) * 1.05F * movementBlend * anatomy.strideAmplitude();
            float lift = Math.max(0.0F, Mth.sin(legPhase - 0.5F)) * movementBlend;
            upper.xRot = Mth.lerp(sitBlend, swing, restUpper);
            ModelPart knee = upper.getChild("knee");
            knee.xRot = Mth.lerp(sitBlend, lift * (foreleg ? 0.85F : 0.65F), restKnee);
            knee.getChild("foot").xRot = Mth.lerp(sitBlend, -swing * 0.35F - lift * 0.2F, restFoot);
        }

        private void animateBirdLeg(String name, float phase, float phaseOffset) {
            ModelPart upper = root.getChild(name);
            float legPhase = phase + phaseOffset;
            float stride = Mth.cos(legPhase) * movementBlend;
            float lift = Math.max(0, Mth.sin(legPhase - 0.5F)) * movementBlend;
            upper.xRot = Mth.lerp(sitBlend, stride * 0.4F, 1.4F);
            upper.getChild("knee").xRot = Mth.lerp(sitBlend, lift, -1.4F);
            upper.getChild("knee").getChild("foot").xRot = -upper.xRot * 0.35F;
        }

        private void animateWing(String side, float flap, int sign) {
            ModelPart inner = root.getChild("wing_" + side);
            ModelPart outer = inner.getChild("wing_outer_" + side);
            ModelPart feathers = outer.getChild("wing_feathers_" + side);
            inner.zRot = Mth.lerp(flightBlend, sign * 0.08F, flap);
            inner.xRot = Mth.lerp(flightBlend, -0.06F, Mth.sin(flap) * 0.22F);
            outer.zRot = Mth.lerp(flightBlend, sign * 0.04F, flap * 0.72F);
            feathers.zRot = Mth.lerp(flightBlend, 0, flap * 0.48F);
        }

        private void animateTail(ModelPart segment, int index, float age, float restAngle) {
            float segmentRest = restAngle * (float) Math.pow(0.75F, index);
            segment.xRot = segmentRest
                    + Mth.sin(age * anatomy.tailSpeed() - index * 0.65F) * (0.08F + index * 0.018F);
            segment.yRot = Mth.sin(age * anatomy.tailSpeed() * 0.85F - index * 0.65F)
                    * (0.035F + index * 0.018F);
            String next = "tail_" + (index + 2);
            if (segment.hasChild(next)) animateTail(segment.getChild(next), index + 1, age, restAngle * 0.75F);
        }

        private void animateTailWave(ModelPart segment, int index, float age) {
            segment.yRot = Mth.sin(age * 0.16F - index * 0.65F) * (0.12F + index * 0.035F);
            String next = "tail_" + (index + 2);
            if (segment.hasChild(next)) animateTailWave(segment.getChild(next), index + 1, age);
        }
    }
}
