package com.wildhaven.event;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import com.wildhaven.WildAnimal;
import com.wildhaven.Wildhaven;

@EventBusSubscriber(modid = Wildhaven.ID)
public final class WildhavenPolishEvents {
    private WildhavenPolishEvents() {}

    @SubscribeEvent
    public static void giveStarterKit(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity().getPersistentData().getBoolean("wildhaven_started")) return;
        event.getEntity().getInventory().add(new ItemStack(Wildhaven.WILDLIFE_FIELD_GUIDE.get()));
        event.getEntity().getInventory().add(new ItemStack(Wildhaven.ANIMAL_WHISTLE.get()));
        event.getEntity().getInventory().add(new ItemStack(Wildhaven.VETERINARY_SALVE.get()));
        event.getEntity().getPersistentData().putBoolean("wildhaven_started", true);
        event.getEntity().sendSystemMessage(Component.literal(
                "Wildhaven: Welcome! Press P to open the Animal Field Guide."));
    }

    @SubscribeEvent
    public static void usePolishTools(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        if (stack.is(Wildhaven.ANIMAL_WHISTLE.get())) {
            boolean sitting = event.getEntity().isShiftKeyDown();
            for (WildAnimal animal : nearbyTamedAnimals(event.getLevel(), event.getEntity(), 32)) {
                if (animal.isOwnedBy(event.getEntity())) {
                    if (sitting) {
                        animal.setOrderedToSit(true);
                        animal.setInSittingPose(true);
                        animal.getNavigation().stop();
                    } else {
                        animal.setOrderedToSit(false);
                        animal.setInSittingPose(false);
                    }
                }
            }
            event.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(
                    event.getLevel().isClientSide));
            event.setCanceled(true);
        } else if (stack.is(Wildhaven.VETERINARY_SALVE.get())) {
            for (WildAnimal animal : nearbyTamedAnimals(event.getLevel(), event.getEntity(), 32)) {
                if (animal.isOwnedBy(event.getEntity()) && animal.getHealth() < animal.getMaxHealth()) {
                    animal.heal(20.0F);
                    animal.level().broadcastEntityEvent(animal, (byte) 7);
                    if (!event.getEntity().getAbilities().instabuild) stack.shrink(1);
                    event.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(
                            event.getLevel().isClientSide));
                    event.setCanceled(true);
                    break;
                }
            }
        }
    }

    private static java.util.List<WildAnimal> nearbyTamedAnimals(Level level, LivingEntity owner,
                                                                  double radius) {
        if (!(owner instanceof net.minecraft.world.entity.player.Player player)) return java.util.List.of();
        return level.getEntitiesOfClass(WildAnimal.class, owner.getBoundingBox().inflate(radius),
                animal -> animal.isOwnedBy(player));
    }
}
