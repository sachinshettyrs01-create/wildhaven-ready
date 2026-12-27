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
        parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, u == 0 ? 0 : 56).addBox(x, y, z, w, h, d),
                PartPose.ZERO);
    }

    static PartDefinition head(PartDefinition root, int w, int h, int d, float py, float pz) {
        return root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-w / 2F, -h / 2F, -d, w, h, d)
                .texOffs(0, 56).addBox(-w / 2F - 0.1F, -h / 4F, -d + 1, 1, 1, 1)
                .texOffs(0, 56).addBox(w / 2F - 0.9F, -h / 4F, -d + 1, 1, 1, 1),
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
                PartDefinition h = head(r, 6, 6, 6, neck ? 1 : 11, neck ? -6 : -7);
                if (neck) box(r, "neck", -2, -12, -2, 4, 12, 4, 0, 13, -6);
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
                if (look.contains("trunk")) part(h, "trunk", 0, -1, 0, -8, 2, 9, 2);
                if (look.contains("nosehorn")) part(h, "nosehorn", 48, -0.5F, -7, -6, 1, 4, 1);
                if (look.contains("mane")) part(h, "mane", 0, -5, -5, -3, 10, 10, 3);
                if (look.contains("hump")) box(r, "hump", -3, -7, -3, 6, 3, 6, 0, 14, 0);
                box(r, "leg1", -1.5F, 0, -1.5F, 3, 6, 3, -2.5F, 18, -5);
                box(r, "leg2", -1.5F, 0, -1.5F, 3, 6, 3, 2.5F, 18, -5);
                box(r, "leg3", -1.5F, 0, -1.5F, 3, 6, 3, -2.5F, 18, 5);
                box(r, "leg4", -1.5F, 0, -1.5F, 3, 6, 3, 2.5F, 18, 5);
                int t = look.contains("bushy") ? 4 : 2;
                box(r, "tail", -t / 2F, 0, 0, t, 8, t, 0, 11, 7);
            }
            case "bird" -> {
                box(r, "body", -3, -4, -4, 6, 7, 9, 0, 16, 0);
                PartDefinition h = head(r, 4, 4, 4, neck ? 3 : 10, -2);
                part(h, "beak", 48, -1, -1, -6, 2, 2, 2);
                if (neck) box(r, "neck", -1, -10, -1, 2, 10, 2, 0, 13, -3);
                box(r, "leg1", -0.5F, 0, -0.5F, 1, 5, 1, -1.5F, 19, 0);
                box(r, "leg2", -0.5F, 0, -0.5F, 1, 5, 1, 1.5F, 19, 0);
                box(r, "wing1", -1, 0, -3, 1, 5, 7, -3, 13, 0);
                box(r, "wing2", 0, 0, -3, 1, 5, 7, 3, 13, 0);
                box(r, "tail", -2, 0, 0, 4, 1, 5, 0, 14, 5);
            }
            case "fish" -> {
                box(r, "body", -3, -4, -7, 6, 8, 14, 0, 19, 0);
                PartDefinition h = head(r, 5, 6, 4, 19, -7);
                if (look.contains("lance")) part(h, "lance", 48, -0.5F, -1, -11, 1, 1, 7);
                box(r, "fin", -0.5F, -4, -2, 1, 4, 5, 0, 15, 0);
                box(r, "wing1", -5, 0, -2, 5, 1, 4, -3, 21, -2);
                box(r, "wing2", 0, 0, -2, 5, 1, 4, 3, 21, -2);
                box(r, "tail", -0.5F, -5, 0, 1, 10, 6, 0, 19, 7);
            }
            default -> {
                box(r, "body", -2, -2, -6, 4, 4, 10, 0, 22, 0);
                PartDefinition h = head(r, 5, 3, 5, 21.5F, -6);
                if (look.contains("hood")) part(h, "hood", 0, -4, -3, -1, 8, 6, 1);
                box(r, "mid", -1.5F, -1.5F, 0, 3, 3, 8, 0, 22.5F, 4);
                box(r, "tail", -1, -1, 0, 2, 2, 8, 0, 23, 12);
            }
        }
        return LayerDefinition.create(mesh, 64, 64);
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
            String shape = a.species().shape();
            if (shape.equals("quad")) {
                root.getChild("leg1").xRot = step;
                root.getChild("leg4").xRot = step;
                root.getChild("leg2").xRot = -step;
                root.getChild("leg3").xRot = -step;
                root.getChild("tail").xRot = 0.5F;
            } else if (shape.equals("bird")) {
                root.getChild("leg1").xRot = step;
                root.getChild("leg2").xRot = -step;
                float flap = a.onGround() ? 0 : Mth.abs(Mth.sin(age * 0.8F)) * 1.4F;
                root.getChild("wing1").zRot = flap;
                root.getChild("wing2").zRot = -flap;
            } else if (shape.equals("fish")) {
                root.getChild("tail").yRot = Mth.sin(age * 0.3F) * 0.4F;
            } else {
                root.getChild("mid").yRot = Mth.sin(age * 0.2F) * 0.3F;
                root.getChild("tail").yRot = -Mth.sin(age * 0.2F) * 0.4F;
            }
        }
    }
}
