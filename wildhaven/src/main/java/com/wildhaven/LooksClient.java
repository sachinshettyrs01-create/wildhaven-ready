package com.wildhaven;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

public class LooksClient {
    @EventBusSubscriber(modid = Wildhaven.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Layers {
        @SubscribeEvent
        @SuppressWarnings({"unchecked", "rawtypes"})
        static void addEyes(EntityRenderersEvent.AddLayers event) {
            for (EntityType<? extends Zombie> type : java.util.List.of(EntityType.ZOMBIE, EntityType.HUSK, EntityType.DROWNED)) {
                Object renderer = event.getRenderer(type);
                if (renderer instanceof LivingEntityRenderer living) eyes(living);
            }
        }

        private static <T extends LivingEntity, M extends EntityModel<T>> void eyes(LivingEntityRenderer<T, M> renderer) {
            RenderType glow = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(
                    Wildhaven.ID, "textures/entity/zombie_eyes.png"));
            renderer.addLayer(new EyesLayer<T, M>(renderer) {
                @Override
                public RenderType renderType() {
                    return glow;
                }
            });
        }
    }

    @EventBusSubscriber(modid = Wildhaven.ID, value = Dist.CLIENT)
    public static class Motion {
        // LOWEST: if another mod cancels the render, this never runs, so push and pop stay paired
        @SubscribeEvent(priority = EventPriority.LOWEST)
        static void before(RenderLivingEvent.Pre<?, ?> event) {
            LivingEntity e = event.getEntity();
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            if (!(e instanceof Mob) || !e.isAlive() || e.isSleeping()) return;
            float age = e.tickCount + event.getPartialTick() + e.getId() * 7;
            if (e instanceof Zombie) {
                float yaw = Mth.rotLerp(event.getPartialTick(), e.yBodyRotO, e.yBodyRot);
                // hunched forward, swaying, with a sudden twitch now and then
                float twitch = age % 70 < 5 ? Mth.sin(age * 2.5F) * 9 : 0;
                pose.mulPose(Axis.YP.rotationDegrees(-yaw));
                pose.mulPose(Axis.XP.rotationDegrees(12));
                pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(age * 0.12F) * 5 + twitch));
                pose.mulPose(Axis.YP.rotationDegrees(yaw));
            } else {
                float breath = Mth.sin(age * 0.09F) * 0.025F;
                pose.scale(1 - breath / 2, 1 + breath, 1 - breath / 2);
            }
        }

        @SubscribeEvent
        static void after(RenderLivingEvent.Post<?, ?> event) {
            event.getPoseStack().popPose();
        }
    }
}
