package com.wildhaven;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.BlockItem;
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
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static DeferredHolder<Item, Item> simpleItem(String id) {
        return ITEMS.register(id, () -> new Item(new Item.Properties()));
    }

    static final DeferredHolder<Item, Item> FIELD_GUIDE = ITEMS.register("field_guide",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> WILDLIFE_FIELD_GUIDE = ITEMS.register("wildlife_field_guide",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> ANIMAL_WHISTLE = simpleItem("animal_whistle");
    public static final DeferredHolder<Item, Item> VETERINARY_SALVE = simpleItem("veterinary_salve");
    public static final DeferredHolder<Item, Item> CAPTURE_NET = simpleItem("capture_net");
    public static final DeferredHolder<Item, Item> WILDLIFE_BINOCULARS = simpleItem("wildlife_binoculars");
    public static final DeferredHolder<Item, Item> LOVE_FEED = simpleItem("love_feed");
    public static final DeferredHolder<Item, Item> WAR_ARMOUR = simpleItem("war_armour");
    public static final DeferredHolder<Item, Item> LEATHER_BEAST_ARMOR = simpleItem("leather_beast_armor");
    public static final DeferredHolder<Item, Item> IRON_BEAST_ARMOR = simpleItem("iron_beast_armor");
    public static final DeferredHolder<Item, Item> GOLD_BEAST_ARMOR = simpleItem("gold_beast_armor");
    public static final DeferredHolder<Item, Item> DIAMOND_BEAST_ARMOR = simpleItem("diamond_beast_armor");
    static final Map<Species, DeferredHolder<EntityType<?>, EntityType<WildAnimal>>> ANIMALS = new LinkedHashMap<>();
    static final DeferredHolder<Block, WildhavenEggBlock> WILDHAVEN_EGG =
            BLOCKS.register("wildhaven_egg", () -> new WildhavenEggBlock(
                    Block.Properties.ofFullCopy(Blocks.TURTLE_EGG)));
    static final DeferredHolder<Item, BlockItem> WILDHAVEN_EGG_ITEM =
            ITEMS.register("wildhaven_egg", () -> new BlockItem(WILDHAVEN_EGG.get(),
                    new Item.Properties()));

    static {
        for (String id : List.of("banana", "banana_bunch", "eucalyptus_leaf", "acacia_pod", "marula_fruit",
                "termite_chunk", "fresh_krill", "raw_bushmeat", "cooked_bushmeat", "nectar_vial",
                "shed_antler", "shark_tooth", "crocodile_scute", "peacock_feather", "eagle_plume")) {
            ITEMS.register(id, () -> new Item(new Item.Properties()));
        }
        for (Species s : Species.ALL) {
            var type = ENTITIES.register(s.id(), () -> EntityType.Builder
                    .<WildAnimal>of(WildAnimal::new, s.aquatic() ? MobCategory.WATER_CREATURE : MobCategory.CREATURE)
                    .sized(Math.min(2.5F, 0.7F * s.size()), Math.min(3.0F, 0.9F * s.size()))
                    .build(s.id()));
            ANIMALS.put(s, type);
            ITEMS.register(s.id() + "_spawn_egg",
                    () -> new DeferredSpawnEggItem(type, s.color(), 0x222222, new Item.Properties()));
        }
        TABS.register("gear", () -> CreativeModeTab.builder()
                .title(Component.literal("Wildhaven Gear & Foods"))
                .icon(() -> new ItemStack(WILDLIFE_FIELD_GUIDE.get()))
                .displayItems((params, out) -> {
                    out.accept(FIELD_GUIDE.get());
                    out.accept(WILDLIFE_FIELD_GUIDE.get());
                    out.accept(ANIMAL_WHISTLE.get());
                    out.accept(VETERINARY_SALVE.get());
                    out.accept(CAPTURE_NET.get());
                    out.accept(WILDLIFE_BINOCULARS.get());
                    out.accept(LOVE_FEED.get());
                    out.accept(WAR_ARMOUR.get());
                    out.accept(LEATHER_BEAST_ARMOR.get());
                    out.accept(IRON_BEAST_ARMOR.get());
                    out.accept(GOLD_BEAST_ARMOR.get());
                    out.accept(DIAMOND_BEAST_ARMOR.get());
                    for (String id : List.of("banana", "banana_bunch", "eucalyptus_leaf", "acacia_pod",
                            "marula_fruit", "termite_chunk", "fresh_krill", "raw_bushmeat", "cooked_bushmeat",
                            "nectar_vial", "shed_antler", "shark_tooth", "crocodile_scute", "peacock_feather",
                            "eagle_plume")) {
                        out.accept(ITEMS.getEntries().stream()
                                .filter(item -> item.getId().getPath().equals(id))
                                .findFirst().orElseThrow().get());
                    }
                    out.accept(Items.SADDLE);
                    out.accept(WILDHAVEN_EGG_ITEM.get());
                })
                .build());
        TABS.register("animals", () -> CreativeModeTab.builder()
                .title(Component.literal("Wildhaven Animals"))
                .icon(() -> new ItemStack(Items.EGG))
                .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> {
                    if (i.getId().getPath().endsWith("_spawn_egg")) out.accept(i.get());
                }))
                .build());
    }

    public Wildhaven(IEventBus bus) {
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::placements);
    }

    private void attributes(EntityAttributeCreationEvent event) {
        ANIMALS.forEach((s, type) -> {
            SpeciesStats.Stats stats = SpeciesStats.of(s.id(), s);
            float health = stats.hearts() * 2.0F;
            event.put(type.get(), Mob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, health)
                    .add(Attributes.ATTACK_DAMAGE, stats.attackDamage())
                    .add(Attributes.ARMOR, stats.armor())
                    .add(Attributes.MOVEMENT_SPEED, s.aquatic() ? 0.9 : 0.25)
                    .build());
        });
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
