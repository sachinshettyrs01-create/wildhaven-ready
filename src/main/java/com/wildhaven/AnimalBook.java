package com.wildhaven;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Searchable field reference with a live model preview and species-specific care information. */
public final class AnimalBook extends Screen {
    private static final int BOOK_W = 480;
    private static final int BOOK_H = 310;
    private static final int INK = 0xFF38271C;
    private static final int RED = 0xFF9B2F26;
    private static final int GOLD = 0xFFD8B44A;
    private static final int PURPLE = 0xFF4A1658;
    private static int selectedPage;

    private final List<Species> species = Species.ALL.stream()
            .sorted(Comparator.comparing(AnimalBook::name, String.CASE_INSENSITIVE_ORDER)).toList();
    private LivingEntity preview;
    private boolean baby;
    private boolean resting;
    private float scale;
    private int left;
    private int top;

    public AnimalBook() {
        super(Component.literal("Wildhaven Animal Book"));
        selectedPage = Math.floorMod(selectedPage, species.size());
    }

    @Override
    protected void init() {
        scale = Math.min((width - 24F) / BOOK_W, (height - 44F) / BOOK_H);
        left = (int) ((width - BOOK_W * scale) / 2);
        top = (int) ((height - 34F - BOOK_H * scale) / 2);
        int controlsY = Math.min(height - 22, top + (int) (BOOK_H * scale) + 5);
        addRenderableWidget(Button.builder(Component.literal("<"), button -> turn(-1))
                .bounds(width / 2 - 220, controlsY, 28, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), button -> turn(1))
                .bounds(width / 2 + 192, controlsY, 28, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Adult"), button -> {
            baby = !baby;
            button.setMessage(Component.literal(baby ? "Baby" : "Adult"));
            loadPreview();
        }).bounds(width / 2 - 95, controlsY, 64, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Stand"), button -> {
            resting = !resting;
            button.setMessage(Component.literal(resting ? "Rest" : "Stand"));
            loadPreview();
        }).bounds(width / 2 + 31, controlsY, 64, 20).build());
        EditBox search = new EditBox(font, width / 2 - 72, controlsY + 1, 140, 18,
                Component.literal("Search animals"));
        search.setHint(Component.literal("Search animals..."));
        search.setResponder(this::search);
        addRenderableWidget(search);
        loadPreview();
    }

    private static String name(Species animal) {
        return Component.translatable("entity.wildhaven." + animal.id()).getString();
    }

    private Species current() {
        return species.get(selectedPage);
    }

    private void turn(int direction) {
        selectedPage = Math.floorMod(selectedPage + direction, species.size());
        loadPreview();
    }

    private void search(String value) {
        String query = value.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) return;
        for (int pass = 0; pass < 2; pass++) {
            for (int index = 0; index < species.size(); index++) {
                String label = name(species.get(index)).toLowerCase(Locale.ROOT);
                if (pass == 0 ? label.startsWith(query) : label.contains(query)) {
                    selectedPage = index;
                    loadPreview();
                    return;
                }
            }
        }
    }

    private void loadPreview() {
        if (minecraft == null || minecraft.level == null) {
            preview = null;
            return;
        }
        var type = Wildhaven.ANIMALS.get(current());
        preview = type == null ? null : type.get().create(minecraft.level);
        if (preview != null) {
            if (preview instanceof AgeableMob ageable) ageable.setBaby(baby);
            if (preview instanceof WildAnimal animal) {
                animal.setSitting(resting);
                animal.setSaddled(false);
            }
        }
    }

    private ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Wildhaven.ID, path);
    }

    private static void heading(GuiGraphics graphics, String label, int x, int y) {
        graphics.drawString(net.minecraft.client.Minecraft.getInstance().font,
                Component.literal(label).withStyle(style -> style.withBold(true)), x, y, RED, false);
    }

    private int paragraph(GuiGraphics graphics, String text, int x, int y, int maxWidth) {
        for (var line : font.split(Component.literal(text), maxWidth)) {
            graphics.drawString(font, line, x, y, INK, false);
            y += 10;
        }
        return y;
    }

    private List<ItemStack> tameItems(Taming.Rule rule) {
        List<ItemStack> result = new ArrayList<>();
        if (rule != null) {
            for (Item item : rule.foods()) result.add(new ItemStack(item));
        }
        return result;
    }

    private List<ItemStack> otherItems(String animalId) {
        List<ItemStack> result = new ArrayList<>();
        if (SpeciesStats.isRideable(animalId)) result.add(new ItemStack(Items.SADDLE));
        result.add(new ItemStack(Wildhaven.WAR_ARMOUR.get()));
        result.add(new ItemStack(Wildhaven.ANIMAL_WHISTLE.get()));
        result.add(new ItemStack(Wildhaven.VETERINARY_SALVE.get()));
        Item loveFeed = BuiltInRegistries.ITEM.get(id("love_feed"));
        if (loveFeed != Items.AIR) result.add(new ItemStack(loveFeed));
        return result;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        Species animal = current();
        SpeciesStats.Stats stats = SpeciesStats.of(animal.id(), animal);
        Taming.Rule rule = Taming.of(animal.id());
        int bookMouseX = (int) ((mouseX - left) / scale);
        int bookMouseY = (int) ((mouseY - top) / scale);
        ItemStack hovered = ItemStack.EMPTY;

        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.fill(4, 4, BOOK_W - 4, BOOK_H - 4, PURPLE);
        graphics.renderOutline(4, 4, BOOK_W - 8, BOOK_H - 8, GOLD);
        graphics.fill(14, 14, 237, BOOK_H - 14, 0xFFF2E4C4);
        graphics.fill(243, 14, 466, BOOK_H - 14, 0xFFF2E4C4);
        graphics.fill(237, 10, 243, BOOK_H - 10, 0xFF967428);
        for (int cornerX : new int[] {7, BOOK_W - 17}) {
            for (int cornerY : new int[] {7, BOOK_H - 17}) {
                graphics.fill(cornerX, cornerY, cornerX + 10, cornerY + 10, GOLD);
                graphics.fill(cornerX + 3, cornerY + 3, cornerX + 7, cornerY + 7, PURPLE);
            }
        }

        Component title = Component.literal(name(animal).toUpperCase(Locale.ROOT))
                .withStyle(style -> style.withBold(true));
        graphics.drawString(font, title, 125 - font.width(title) / 2, 22, INK, false);
        graphics.fill(24, 40, 226, 190, 0xFF967428);
        graphics.fill(26, 42, 224, 188, 0xFFE0EEF5);
        graphics.drawCenteredString(font, "LIVE 3D MODEL", 125, 45, 0xFF33434A);

        graphics.fill(26, 196, 224, 216, 0xFFE8BE5A);
        String temperament = animal.carnivore() ? "WARY: may defend itself" : "CALM: peaceful unless hurt";
        graphics.drawCenteredString(font, temperament, 125, 202, INK);

        int y = 228;
        String[][] facts = {
            {"Found in", Habitats.ALL.getOrDefault(animal.id(), "Wild places")},
            {"Health", stats.hearts() + " hearts  /  " + stats.strengthTier()},
            {"Ride", stats.rideable() ? "Yes, with a saddle" : "No"},
            {"Armour", stats.armor() > 0 ? "Natural: " + (int) stats.armor() : "Beast armour compatible"}
        };
        for (String[] fact : facts) {
            graphics.drawString(font, Component.literal(fact[0]).withStyle(style -> style.withBold(true)),
                    26, y, RED, false);
            graphics.drawString(font, fact[1], 94, y, INK, false);
            y += 15;
        }

        heading(graphics, "ABOUT", 254, 24);
        String size = animal.size() < 0.6F ? "small" : animal.size() < 1.4F ? "medium-sized" : "large";
        String description = "A " + size + " " + (animal.aquatic() ? "aquatic" : "land") + " animal. "
                + (animal.carnivore() ? "It eats meat and may defend itself." : "It is generally peaceful.")
                + " Its social group is " + stats.socialType().toLowerCase(Locale.ROOT) + ".";
        int textY = paragraph(graphics, description, 254, 39, 195) + 5;

        heading(graphics, "HOW TO TAME", 254, textY);
        if (rule == null) {
            textY = paragraph(graphics, "This species cannot currently be tamed.", 254, textY + 14, 195);
        } else {
            String tamingText = (rule.sneak() ? "Crouch and hold " : "Hold ") + rule.foodNames()
                    + ", then right-click an adult. Each try has a 1 in " + rule.chance()
                    + " chance. Hearts mean it is yours. Use an empty hand to make it stay or follow.";
            textY = paragraph(graphics, tamingText, 254, textY + 14, 195);
        }

        heading(graphics, "TAME WITH", 254, 191);
        List<ItemStack> food = tameItems(rule);
        for (int index = 0; index < food.size(); index++) {
            int x = 258 + index * 29;
            graphics.fill(x, 203, x + 24, 227, 0xFFC6B28C);
            graphics.renderItem(food.get(index), x + 4, 207);
            if (bookMouseX >= x && bookMouseX < x + 24 && bookMouseY >= 203 && bookMouseY < 227) {
                hovered = food.get(index);
            }
        }
        heading(graphics, "BREEDING & BABY CARE", 254, 235);
        String babyText = stats.reproduction() + ". " + stats.babyCare() + ".";
        paragraph(graphics, babyText, 254, 248, 200);

        heading(graphics, "RIDE, PROTECT, CARE", 254, 276);
        List<ItemStack> other = otherItems(animal.id());
        for (int index = 0; index < other.size(); index++) {
            int x = 258 + index * 34;
            graphics.fill(x, 282, x + 26, 307, 0xFFC6B28C);
            graphics.renderItem(other.get(index), x + 5, 286);
            if (bookMouseX >= x && bookMouseX < x + 26 && bookMouseY >= 282 && bookMouseY < 307) {
                hovered = other.get(index);
            }
        }
        String pageText = "page " + (selectedPage + 1) + " / " + species.size();
        graphics.drawString(font, pageText, 462 - font.width(pageText), 295, 0xFF78603C, false);
        graphics.pose().popPose();

        if (preview != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics,
                    left + (int) (28 * scale), top + (int) (52 * scale),
                    left + (int) (222 * scale), top + (int) (187 * scale),
                    Math.max(12, (int) (43 * scale / Math.max(1.0F, preview.getBbHeight()))),
                    0.04F, mouseX, mouseY, preview);
        }
        if (!hovered.isEmpty()) graphics.renderTooltip(font, hovered, mouseX, mouseY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
