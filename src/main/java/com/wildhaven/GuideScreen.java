package com.wildhaven;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public class GuideScreen extends Screen {
    private Animals list;
    private Species selected;
    private String query = "";
    private int scroll;
    private int maxScroll;
    private String category = "All";
    private float previewZoom = 28;
    private float previewYaw;
    private double dragX;
    private boolean draggingPreview;
    private int previewPose;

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
        list = new Animals(minecraft, left, height - 60, 54);
        list.setX(10);
        list.filter(query);
        addRenderableWidget(search);
        addRenderableWidget(list);
        String[] categories = {"All", "Mammals", "Birds", "Aquatic", "Reptiles"};
        int tabX = left + 10;
        int tabWidth = Math.max(43, (width - tabX - 10) / categories.length - 2);
        for (String tab : categories) {
            addRenderableWidget(Button.builder(Component.literal(tab), button -> {
                category = tab;
                list.filter(query);
            }).bounds(tabX, 24, tabWidth, 20).build());
            tabX += tabWidth + 2;
        }
        addRenderableWidget(Button.builder(Component.literal("Pose: " + poseName()), button -> {
            previewPose = (previewPose + 1) % 4;
            button.setMessage(Component.literal("Pose: " + poseName()));
        }).bounds(width / 3 + 18, 46, 104, 18).build());
        setInitialFocus(search);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(font, title, width / 2, 8, 0xFFD700);
        int x = width / 3 + 18;
        g.fill(6, 20, width / 3 + 4, height - 6, 0xAA17130D);
        g.fill(width / 3 + 8, 48, width - 8, height - 6, 0xAA17130D);
        if (list.children().isEmpty()) {
            g.drawString(font, "No animals found", x, 190, 0xAAAAAA);
        } else if (selected == null) {
            g.drawString(font, "Choose an animal from the field index", x, 190, 0xAAAAAA);
        } else {
            Species s = selected;
            renderPreview(g, s, mouseX, mouseY);
            String[] lines = {
                name(s),
                "Naturalist name: " + naturalistGroup(s),
                "Habitat: " + Habitats.ALL.getOrDefault(s.id(), "Wild places; often biome-dependent"),
                "Diet & taming: " + Taming.of(s.id()).foodNames(),
                "Temperament: " + (s.carnivore() ? "Wary predator; approaches cautiously" : "Generally peaceful; startles when hurt"),
                "Vitality: " + (int) (6 + 14 * s.size()) / 2 + " hearts    Travel: " + (s.aquatic() ? "Aquatic" : "0.25 blocks/tick"),
                "Damage: " + (s.carnivore() ? "Natural attacks are not yet enabled" : "No attack damage"),
                "Taming: " + (Taming.of(s.id()).sneak() ? "Crouch and right-click" : "Right-click")
                        + " an adult with its food (" + Taming.of(s.id()).chance() + " chance: 1 in " + Taming.of(s.id()).chance() + ").",
                "Breeding: Tame two adults, then feed both their preferred food. Babies are born wild.",
                "Field note: " + fieldNote(s),
                "Drops: No items; ordinary experience only.",
                "Spawn: /summon wildhaven:" + s.id()
            };
            int y = 181 - scroll;
            g.enableScissor(x, 178, width - 12, height - 8);
            for (String line : lines) {
                for (FormattedCharSequence part : font.split(Component.literal(line), width - x - 22)) {
                    g.drawString(font, part, x, y, 0xFFFFFF);
                    y += 12;
                }
                y += 4;
            }
            g.disableScissor();
            maxScroll = Math.max(0, y + scroll - (height - 8));
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseX > width / 3 + 8 && mouseY >= 52 && mouseY <= 170) {
            previewZoom = net.minecraft.util.Mth.clamp(previewZoom + (float) scrollY * 2, 16, 48);
            return true;
        }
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

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && selected != null && mouseX > width / 3 + 8 && mouseY >= 52 && mouseY <= 170) {
            draggingPreview = true;
            dragX = mouseX;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingPreview && button == 0) {
            previewYaw += (float) (mouseX - this.dragX) * 1.4F;
            this.dragX = mouseX;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingPreview = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void renderPreview(GuiGraphics graphics, Species species, int mouseX, int mouseY) {
        int centerX = width * 2 / 3 + 10;
        graphics.fill(width / 3 + 18, 54, width - 18, 169, 0x663B352A);
        graphics.drawCenteredString(font, "LIVE FIELD OBSERVATION  •  drag to turn, scroll to zoom",
                centerX, 58, 0xE2D6B8);
        if (minecraft.level == null) return;
        var type = Wildhaven.ANIMALS.get(species);
        if (type == null) return;
        WildAnimal animal = type.get().create(minecraft.level);
        if (animal != null) {
            animal.setYRot(previewYaw);
            animal.setSitting(previewPose == 2);
            animal.setSaddled(previewPose == 3 && species.rideable());
            animal.walkAnimation.update(previewPose == 1 ? 1 : 0, 1);
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, centerX - 40, 64, centerX + 40, 164,
                    (int) previewZoom, previewYaw * net.minecraft.util.Mth.DEG_TO_RAD, mouseX, mouseY, animal);
        }
    }

    private String poseName() {
        return switch (previewPose) {
            case 1 -> "Walking";
            case 2 -> "Sitting";
            case 3 -> "Saddled";
            default -> "Standing";
        };
    }

    private static String naturalistGroup(Species species) {
        return switch (species.shape()) {
            case "bird" -> "Aves (bird)";
            case "fish" -> "Aquatic vertebrate";
            case "snake" -> "Reptile";
            case "reptile" -> "Reptile / amphibian";
            default -> isReptile(species) ? "Reptile / amphibian" : "Mammal";
        };
    }

    private static String fieldNote(Species species) {
        return switch (species.shape()) {
            case "bird" -> "Watch for short bursts of wing motion and careful head turns while it searches its surroundings.";
            case "fish" -> "A steady body wave carries it through water; the tail supplies most of its forward thrust.";
            case "snake" -> "A low, sinuous posture helps it thread through ground cover and sheltered places.";
            case "reptile" -> "A low profile and flexible tail help it move through sheltered shoreline habitat.";
            default -> species.aquatic()
                    ? "It is adapted to spend its time in water and follows aquatic foods."
                    : "Observe its gait, feeding preference, and preferred biome; startled animals may flee.";
        };
    }

    private static boolean isReptile(Species species) {
        String id = species.id();
        return id.contains("snake") || id.contains("python") || id.contains("viper") || id.contains("cobra")
                || id.contains("mamba") || id.contains("anaconda") || id.contains("crocodile")
                || id.contains("alligator") || id.contains("gharial") || id.contains("lizard")
                || id.contains("komodo") || id.contains("gila") || id.contains("bullfrog")
                || id.contains("salamander");
    }

    private class Animals extends ObjectSelectionList<Row> {
        Animals(Minecraft mc, int w, int h, int y) {
            super(mc, w, h, y, 16);
        }

        void filter(String text) {
            String q = text.trim().toLowerCase(Locale.ROOT);
            clearEntries();
            Species.ALL.stream()
                    .filter(s -> switch (category) {
                        case "Mammals" -> !s.aquatic() && !s.shape().equals("bird") && !isReptile(s);
                        case "Birds" -> s.shape().equals("bird");
                        case "Aquatic" -> s.aquatic();
                        case "Reptiles" -> isReptile(s);
                        default -> true;
                    })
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
