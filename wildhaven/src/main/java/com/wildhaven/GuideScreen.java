package com.wildhaven;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public class GuideScreen extends Screen {
    private Animals list;
    private Species selected;
    private String query = "";
    private int scroll;
    private int maxScroll;

    public GuideScreen() {
        super(Component.literal("Wildhaven Animal Guide"));
    }

    static String name(Species s) {
        return Component.translatable("entity.wildhaven." + s.id()).getString();
    }

    @Override
    protected void init() {
        int left = width / 3;
        EditBox search = new EditBox(font, 10, 24, left, 18, Component.literal("Search"));
        search.setHint(Component.literal("Search name or biome..."));
        search.setValue(query);
        search.setResponder(text -> {
            query = text;
            list.filter(text);
        });
        list = new Animals(minecraft, left, height - 56, 48);
        list.setX(10);
        list.filter(query);
        addRenderableWidget(search);
        addRenderableWidget(list);
        setInitialFocus(search);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(font, title, width / 2, 8, 0xFFD700);
        int x = width / 3 + 30;
        if (list.children().isEmpty()) {
            g.drawString(font, "No animals found", x, 50, 0xAAAAAA);
        } else if (selected == null) {
            g.drawString(font, "Click an animal", x, 50, 0xAAAAAA);
        } else {
            Species s = selected;
            String[] lines = {
                name(s),
                "Found in: " + Habitats.ALL.getOrDefault(s.id(), "Spawn egg only"),
                "Lives: " + (s.aquatic() ? "In water" : "On land"),
                "Health: " + (int) (6 + 14 * s.size()) / 2 + " hearts",
                "Size: " + (s.size() < 0.6F ? "Small" : s.size() < 1.4F ? "Medium" : "Large"),
                "Behaviour: Never attacks. " + (s.aquatic() ? "Swims around and follows its food." : "Wanders, runs away when hurt and follows you if you hold its food."),
                "Special: " + (s.shape().equals("bird") ? "Flutters down slowly and takes no fall damage." : s.aquatic() ? "Breathes underwater." : "Stays afloat in water."),
                "Favourite food: " + Taming.of(s.id()).foodNames(),
                "Taming: " + (Taming.of(s.id()).sneak() ? "Crouch and right-click" : "Right-click") + " an adult with its food. 1 in " + Taming.of(s.id()).chance() + " chance each try.",
                "Once tamed: Follows you. Right-click with an empty hand to make it stay or follow." + (s.aquatic() ? " It can only follow through water." : ""),
                "Breeding: " + "Tame both adults, then feed both again." + " Babies are born wild.",
                "Drops: No items, only XP.",
                "Spawn: /summon wildhaven:" + s.id()
            };
            int y = 50 - scroll;
            g.enableScissor(x, 48, width, height - 8);
            for (String line : lines) {
                for (FormattedCharSequence part : font.split(Component.literal(line), width - x - 10)) {
                    g.drawString(font, part, x, y, 0xFFFFFF);
                    y += 11;
                }
                y += 4;
            }
            g.disableScissor();
            maxScroll = Math.max(0, y + scroll - (height - 8));
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseX > width / 3 + 20) {
            scroll = net.minecraft.util.Mth.clamp(scroll - (int) (scrollY * 12), 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class Animals extends ObjectSelectionList<Row> {
        Animals(Minecraft mc, int w, int h, int y) {
            super(mc, w, h, y, 16);
        }

        void filter(String text) {
            String q = text.trim().toLowerCase(Locale.ROOT);
            clearEntries();
            Species.ALL.stream()
                    .filter(s -> (name(s) + " " + Habitats.ALL.getOrDefault(s.id(), "")).toLowerCase(Locale.ROOT).contains(q))
                    .sorted(java.util.Comparator.comparing((Species s) -> name(s)))
                    .forEach(s -> addEntry(new Row(s)));
            setScrollAmount(0);
        }

        @Override
        public int getRowWidth() {
            return width - 16;
        }
    }

    private class Row extends ObjectSelectionList.Entry<Row> {
        private final Species species;

        Row(Species species) {
            this.species = species;
        }

        @Override
        public void render(GuiGraphics g, int index, int top, int left, int w, int h,
                           int mouseX, int mouseY, boolean hovering, float partial) {
            g.drawString(font, font.plainSubstrByWidth(name(species), w - 4), left + 2, top + 2,
                    species == selected ? 0xFFD700 : 0xFFFFFF);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            selected = species;
            scroll = 0;
            list.setSelected(this);
            return true;
        }

        @Override
        public Component getNarration() {
            return Component.literal(name(species));
        }
    }
}
