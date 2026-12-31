package com.wildhaven.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public class WildhavenPerformance {
    public static final double FULL_DETAIL_DIST_SQ = 28.0D * 28.0D;
    public static final double HEALTHBAR_DIST_SQ = 16.0D * 16.0D;
    public static final double MAX_RENDER_DIST_SQ = 72.0D * 72.0D;

    public static boolean isHighDetailRange(Entity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return true;
        return entity.distanceToSqr(mc.player) <= FULL_DETAIL_DIST_SQ;
    }

    public static boolean shouldRenderHealthBar(Entity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        return entity.distanceToSqr(mc.player) <= HEALTHBAR_DIST_SQ;
    }

    public static boolean shouldRunPeriodicAi(Entity entity, int intervalTicks) {
        return ((entity.tickCount + entity.getId()) % intervalTicks) == 0;
    }
}
