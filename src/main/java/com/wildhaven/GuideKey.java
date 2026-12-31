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
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.lwjgl.glfw.GLFW;

public class GuideKey {
    static final KeyMapping OPEN = new KeyMapping("key.wildhaven.open_field_guide", InputConstants.Type.KEYSYM,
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
            while (OPEN.consumeClick()) Minecraft.getInstance().setScreen(new AnimalBook());
        }

        @SubscribeEvent
        static void join(ClientPlayerNetworkEvent.LoggingIn event) {
            event.getPlayer().displayClientMessage(
                    Component.literal("Wildhaven: press P to open the Animal Guide"), false);
        }

        @SubscribeEvent
        static void openBook(PlayerInteractEvent.RightClickItem event) {
            if (event.getLevel().isClientSide && (event.getItemStack().is(Wildhaven.FIELD_GUIDE.get())
                    || event.getItemStack().is(Wildhaven.WILDLIFE_FIELD_GUIDE.get()))) {
                Minecraft.getInstance().setScreen(new AnimalBook());
                event.setCanceled(true);
            }
        }
    }
}
