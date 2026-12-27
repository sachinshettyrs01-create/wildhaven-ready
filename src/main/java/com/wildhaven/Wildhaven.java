package com.wildhaven;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Wildhaven.ID)
public class Wildhaven {
    public static final String ID = "wildhaven";
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    static final DeferredHolder<Item, Item> FIELD_GUIDE = ITEMS.register("field_guide",
            () -> new Item(new Item.Properties().stacksTo(1)));
    static final Map<Species, DeferredHolder<EntityType<?>, EntityType<WildAnimal>>> ANIMALS = new LinkedHashMap<>();

    static {
        for (Species s : Species.ALL) {
            var type = ENTITIES.register(s.id(), () -> EntityType.Builder
                    .<WildAnimal>of(WildAnimal::new, s.aquatic() ? MobCategory.WATER_CREATURE : MobCategory.CREATURE)
                    .sized(Math.min(2.5F, 0.7F * s.size()), Math.min(3.0F, 0.9F * s.size()))
                    .build(s.id()));
            ANIMALS.put(s, type);
            ITEMS.register(s.id() + "_spawn_egg",
                    () -> new DeferredSpawnEggItem(type, s.color(), 0x222222, new Item.Properties()));
        }
        TABS.register("animals", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.wildhaven"))
                .icon(() -> new ItemStack(Items.EGG))
                .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
                .build());
    }

    public Wildhaven(IEventBus bus) {
        ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::placements);
    }

    private void attributes(EntityAttributeCreationEvent event) {
        ANIMALS.forEach((s, type) -> event.put(type.get(), Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 6 + 14 * s.size())
                .add(Attributes.MOVEMENT_SPEED, s.aquatic() ? 0.9 : 0.25)
                .build()));
    }

    private void placements(RegisterSpawnPlacementsEvent event) {
        ANIMALS.forEach((s, type) -> {
            if (s.aquatic()) {
                event.register(type.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        (t, level, reason, pos, random) -> level.getFluidState(pos).is(FluidTags.WATER),
                        RegisterSpawnPlacementsEvent.Operation.REPLACE);
            } else {
                event.register(type.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        (t, level, reason, pos, random) -> Mob.checkMobSpawnRules(t, level, reason, pos, random)
                                && level.getRawBrightness(pos, 0) > 8,
                        RegisterSpawnPlacementsEvent.Operation.REPLACE);
            }
        });
    }
}
