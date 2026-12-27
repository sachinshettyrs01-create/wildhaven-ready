package com.wildhaven;

import com.mojang.blaze3d.vertex.PoseStack;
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
                new MobRenderer<WildAnimal, Model>(ctx, new Model(ctx.bakeLayer(layer(key(s)))), 0.4F * s.size()) {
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
        return s.look().isEmpty() ? s.shape() : s.shape() + "_" + s.look();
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
        String[] parts = key.split("_");
        String shape = parts[0];
        java.util.Set<String> look = java.util.Set.of(java.util.Arrays.copyOfRange(parts, 1, parts.length));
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
                    PartDefinition lower = r.addOrReplaceChild("neck_lower",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-2, -8, -2, 4, 9, 4),
                            PartPose.offset(0, 12, -6));
                    lower.addOrReplaceChild("neck_upper",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -7, -1.5F, 3, 8, 3),
                            PartPose.offset(0, -7, -1));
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
                    PartDefinition trunk = h.addOrReplaceChild("trunk",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-1, -0.5F, -3, 2, 2, 4),
                            PartPose.offset(0, 1, -5));
                    PartDefinition middle = trunk.addOrReplaceChild("trunk_mid",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-0.9F, -0.5F, -4, 1.8F, 1.8F, 4),
                            PartPose.offset(0, 0, -3));
                    middle.addOrReplaceChild("trunk_tip",
                            CubeListBuilder.create().texOffs(0, 0).addBox(-0.75F, -0.5F, -3, 1.5F, 1.5F, 3),
                            PartPose.offset(0, 0, -3.5F));
                }
                if (look.contains("nosehorn")) part(h, "nosehorn", 48, -0.5F, -7, -6, 1, 4, 1);
                if (look.contains("mane")) part(h, "mane", 0, -5, -5, -3, 10, 10, 3);
                if (look.contains("hump")) box(r, "hump", -3, -7, -3, 6, 3, 6, 0, 14, 0);
                limb(r, "leg1", -2.5F, 18, -5, 1.4F);
                limb(r, "leg2", 2.5F, 18, -5, 1.4F);
                limb(r, "leg3", -2.5F, 18, 5, 1.0F);
                limb(r, "leg4", 2.5F, 18, 5, 1.0F);
                int t = look.contains("bushy") ? 4 : 2;
                PartDefinition tail = r.addOrReplaceChild("tail",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-t / 2F, 0, 0, t, 5, t),
                        PartPose.offset(0, 11, 7));
                tail.addOrReplaceChild("tail_tip",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-t / 2F, 0, 0, t, 4, t),
                        PartPose.offset(0, 4, 0));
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
                    wing.addOrReplaceChild("wing_tip_" + side,
                            CubeListBuilder.create().texOffs(0, 0).addBox(sign < 0 ? -3 : 1, -0.5F, -2, 2, 2, 6),
                            PartPose.offset(sign * 1.5F, 0, 0));
                }
                box(r, "tail", -2, 0, 0, 4, 1, 5, 0, 14, 5);
            }
            case "fish" -> {
                box(r, "body", -3, -4, -7, 6, 8, 11, 0, 19, 0);
                PartDefinition trunk = r.addOrReplaceChild("body_rear",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -3, 0, 5, 6, 7),
                        PartPose.offset(0, 19, 3));
                trunk.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 0)
                                .addBox(-0.5F, -1, 0, 1, 2, 4),
                        PartPose.offset(0, 0, 6));
                PartDefinition h = head(r, 5, 6, 4, 19, -7);
                if (look.contains("lance")) part(h, "lance", 48, -0.5F, -1, -11, 1, 1, 7);
                box(r, "dorsal_fin", -0.5F, -4, -1, 1, 4, 4, 0, 15, 0);
                box(r, "pectoral_left", -5, 0, -2, 5, 1, 4, -3, 21, -2);
                box(r, "pectoral_right", 0, 0, -2, 5, 1, 4, 3, 21, -2);
                box(r, "tail_fluke", -0.5F, -5, 0, 1, 10, 6, 0, 19, 9);
            }
            case "reptile" -> {
                box(r, "body", -3, -3, -7, 6, 6, 13, 0, 18, 0);
                box(r, "belly", -2.5F, 0, -6, 5, 2, 11, 0, 20, 0);
                PartDefinition h = head(r, 5, 4, 7, 18, -7);
                h.addOrReplaceChild("jaw",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -0.5F, -5, 5, 1.5F, 5),
                        PartPose.offset(0, 1.5F, -1));
                limb(r, "leg1", -2, 20, -4, 0.9F);
                limb(r, "leg2", 2, 20, -4, 0.9F);
                limb(r, "leg3", -2, 20, 4, 0.9F);
                limb(r, "leg4", 2, 20, 4, 0.9F);
                PartDefinition tail = r.addOrReplaceChild("tail",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-2, -2, 0, 4, 4, 6),
                        PartPose.offset(0, 18, 6));
                PartDefinition mid = tail.addOrReplaceChild("tail_mid",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, 0, 3, 3, 6),
                        PartPose.offset(0, 0, 5));
                mid.addOrReplaceChild("tail_tip",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-1, -1, 0, 2, 2, 6),
                        PartPose.offset(0, 0, 5));
            }
            default -> {
                box(r, "body", -2, -2, -6, 4, 4, 10, 0, 22, 0);
                PartDefinition h = head(r, 5, 3, 5, 21.5F, -6);
                if (look.contains("hood")) part(h, "hood", 0, -4, -3, -1, 8, 6, 1);
                box(r, "mid", -1.5F, -1.5F, 0, 3, 3, 8, 0, 22.5F, 4);
                box(r, "tail", -1, -1, 0, 2, 2, 8, 0, 23, 12);
            }
        }
        return LayerDefinition.create(mesh, 128, 128);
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

    static class Model extends HierarchicalModel<WildAnimal> {
        private final ModelPart root;

        Model(ModelPart root) {
            this.root = root;
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(WildAnimal a, float swing, float amount, float age, float yaw, float pitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            ModelPart head = root.getChild("head");
            head.yRot = yaw * Mth.DEG_TO_RAD;
            head.xRot = pitch * Mth.DEG_TO_RAD;
            float step = Mth.cos(swing * 0.66F) * 1.2F * amount;
            float breathe = Mth.sin(age * 0.08F) * 0.025F;
            root.getChild("body").yScale = 1 + breathe;
            String shape = a.species().shape();
            if (shape.equals("quad")) {
                for (String name : new String[] {"leg1", "leg4"}) root.getChild(name).xRot = step;
                for (String name : new String[] {"leg2", "leg3"}) root.getChild(name).xRot = -step;
                for (String name : new String[] {"leg1", "leg3"}) root.getChild(name).getChild("knee").xRot = Math.max(0, -step) * 0.75F;
                for (String name : new String[] {"leg2", "leg4"}) root.getChild(name).getChild("knee").xRot = Math.max(0, step) * 0.75F;
                ModelPart tail = root.getChild("tail");
                tail.xRot = 0.35F + Mth.sin(age * 0.12F) * 0.12F;
                tail.getChild("tail_tip").xRot = Mth.sin(age * 0.17F) * 0.18F;
                if (root.hasChild("neck_lower")) {
                    root.getChild("neck_lower").xRot = Mth.sin(age * 0.06F) * 0.04F;
                    root.getChild("neck_lower").getChild("neck_upper").xRot = -0.12F;
                }
            } else if (shape.equals("bird")) {
                root.getChild("leg1").xRot = step;
                root.getChild("leg2").xRot = -step;
                float flap = a.onGround() ? 0 : Mth.abs(Mth.sin(age * 0.8F)) * 1.4F;
                root.getChild("wing_left").zRot = flap;
                root.getChild("wing_right").zRot = -flap;
                root.getChild("wing_left").getChild("wing_tip_left").zRot = flap * 0.45F;
                root.getChild("wing_right").getChild("wing_tip_right").zRot = -flap * 0.45F;
            } else if (shape.equals("fish")) {
                float wave = Mth.sin(age * 0.3F) * 0.4F;
                root.getChild("body_rear").yRot = wave;
                root.getChild("body_rear").getChild("tail").yRot = wave * 1.4F;
                root.getChild("pectoral_left").zRot = Mth.sin(age * 0.18F) * 0.12F;
                root.getChild("pectoral_right").zRot = -Mth.sin(age * 0.18F) * 0.12F;
            } else if (shape.equals("reptile")) {
                root.getChild("leg1").xRot = step;
                root.getChild("leg4").xRot = step;
                root.getChild("leg2").xRot = -step;
                root.getChild("leg3").xRot = -step;
                float wave = Mth.sin(age * 0.16F) * 0.16F;
                root.getChild("tail").yRot = wave;
                root.getChild("tail").getChild("tail_mid").yRot = wave * 1.25F;
                root.getChild("tail").getChild("tail_mid").getChild("tail_tip").yRot = wave * 1.5F;
            } else {
                root.getChild("mid").yRot = Mth.sin(age * 0.2F) * 0.3F;
                root.getChild("tail").yRot = -Mth.sin(age * 0.2F) * 0.4F;
            }
        }
    }
}
