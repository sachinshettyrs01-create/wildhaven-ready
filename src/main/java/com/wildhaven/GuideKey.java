package com.wildhaven;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

public class GuideKey {
    static final KeyMapping OPEN = new KeyMapping("key.wildhaven.guide", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_P, "key.categories.wildhaven");

    @EventBusSubscriber(modid = Wildhaven.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Register {
        @SubscribeEvent
        static void keys(RegisterKeyMappingsEvent event) {
            event.register(OPEN);
        }
    }

    @EventBusSubscriber(modid = Wildhaven.ID, value = Dist.CLIENT)
    public static class Use {
        @SubscribeEvent
        static void tick(ClientTickEvent.Post event) {
            while (OPEN.consumeClick()) Minecraft.getInstance().setScreen(new GuideScreen());
        }

        @SubscribeEvent
        static void join(ClientPlayerNetworkEvent.LoggingIn event) {
            event.getPlayer().displayClientMessage(
                    Component.literal("Wildhaven: press P to open the Animal Guide"), false);
        }
    }
}
