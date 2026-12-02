package com.johnjewnior.tweaks.modules;

import com.mojang.serialization.DynamicOps;
import com.johnjewnior.tweaks.JohnjewniorTweaksAddon;
import com.johnjewnior.tweaks.tooltip.MapPreview;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.ItemStackTooltipEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.KeybindSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.meteorclient.utils.player.EChestMemory;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.tooltip.BookTooltipComponent;
import meteordevelopment.meteorclient.utils.tooltip.BundleTooltipComponent;
import meteordevelopment.meteorclient.utils.tooltip.ContainerTooltipComponent;
import meteordevelopment.meteorclient.utils.tooltip.MeteorTooltipData;
import meteordevelopment.meteorclient.utils.tooltip.TextTooltipComponent;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.class_10706;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1806;
import net.minecraft.class_22;
import net.minecraft.class_2509;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3620;
import net.minecraft.class_8000;
import net.minecraft.class_8001;
import net.minecraft.class_9209;
import net.minecraft.class_9276;
import net.minecraft.class_9301;
import net.minecraft.class_9302;
import net.minecraft.class_9334;
import org.joml.Vector2i;

public final class ExtraTooltips extends Module {
    private final SettingGroup previews;
    private final Setting<Position> position;
    private final Setting<Boolean> lock;
    private final Setting<Boolean> lockAll;
    private final Setting<Keybind> lockKey;
    private final Setting<Boolean> shulkers;
    private final Setting<Boolean> enderChests;
    private final Setting<Boolean> bundles;
    private final Setting<Boolean> maps;
    private final Setting<Integer> mapSize;
    private final Setting<Boolean> mapSlots;
    private final Setting<Boolean> saveMaps;
    private final Setting<Boolean> books;
    private final Setting<Boolean> bees;
    private final Setting<Boolean> size;
    private final Map<Integer, MapPreview> slotMapCache = new HashMap<>();
    private long nextExport;

    public ExtraTooltips() {
        super(JohnjewniorTweaksAddon.CATEGORY, "extra-tooltips", "Preview item contents and pin inventory tooltips.");
        this.previews = this.settings.createGroup("Previews");
        this.position = this.settings.getDefaultGroup().add(new EnumSetting.Builder<Position>()
            .name("position").description("Where item previews appear relative to the cursor.").defaultValue(Position.Above).build());
        this.lock = ExtraTooltips.toggle(this.settings.getDefaultGroup(), "lock", "Hold the lock key to pin a tooltip.", true);
        this.lockAll = ExtraTooltips.toggle(this.settings.getDefaultGroup(), "lock-all", "Also pin tooltips without a preview.", false);
        this.lockKey = this.settings.getDefaultGroup().add(new KeybindSetting.Builder()
            .name("lock-key").description("Hold to keep the tooltip at its current position.")
            .defaultValue(Keybind.fromKey(340)).visible(this.lock::get).build());
        this.shulkers = ExtraTooltips.toggle(this.previews, "shulkers", "Show the contents of shulkers and other stored containers.", true);
        this.enderChests = ExtraTooltips.toggle(this.previews, "ender-chests", "Show the last opened ender chest inventory.", true);
        this.bundles = ExtraTooltips.toggle(this.previews, "bundles", "Show all items in bundles.", true);
        this.maps = ExtraTooltips.toggle(this.previews, "maps", "Show a preview of loaded filled maps.", true);
        this.mapSize = this.previews.add(new IntSetting.Builder()
            .name("map-size").description("Width of map previews in GUI pixels.")
            .defaultValue(128).range(32, 256).sliderRange(32, 256).visible(this.maps::get).build());
        this.mapSlots = ExtraTooltips.toggle(this.previews, "map-in-slot", "Show loaded map art inside its inventory slot.", false);
        this.saveMaps = ExtraTooltips.toggle(this.previews, "save-map-images", "Save hovered map artwork to johnjewniortweaks/maps as PNG files.", false);
        this.books = ExtraTooltips.toggle(this.previews, "books", "Preview the first page of written and writable books.", false);
        this.bees = ExtraTooltips.toggle(this.previews, "bees", "Show the number of stored bees.", false);
        this.size = ExtraTooltips.toggle(this.previews, "size", "Show the encoded item NBT size.", false);
    }

    private static Setting<Boolean> toggle(SettingGroup group, String name, String desc, boolean def) {
        return group.add(new BoolSetting.Builder().name(name).description(desc).defaultValue(def).build());
    }

    public boolean isLockHeld() {
        return this.lock.get() && this.lockKey.get().isPressed();
    }

    public boolean canLockPlainTooltip() {
        return this.lockAll.get();
    }

    public class_8000 position(boolean hasPreview) {
        if (!hasPreview || this.position.get() == Position.Vanilla) {
            return class_8001.field_41687;
        }
        boolean above = this.position.get() == Position.Above;
        return (sw, sh, mx, my, w, h) -> new Vector2i(
            Math.clamp((long) (mx + 12), 4, Math.max(4, sw - w - 4)),
            Math.clamp(above ? (long) (my - h - 12) : (long) (my + 12), 4, Math.max(4, sh - h - 4))
        );
    }

    public MeteorTooltipData preview(class_1799 stack) {
        if (this.shulkers.get() && Utils.hasItems(stack)) {
            class_1799[] items = new class_1799[27];
            Utils.getItemsInContainerItem(stack, items);
            return new ContainerTooltipComponent(items, Utils.getShulkerColor(stack));
        }
        if (this.enderChests.get() && stack.method_31574(class_1802.field_8466)) {
            return EChestMemory.isKnown()
                ? new ContainerTooltipComponent(EChestMemory.ITEMS.toArray(new class_1799[0]), new Color(95, 165, 155))
                : new TextTooltipComponent(ExtraTooltips.line("Open an ender chest to load its contents."));
        }
        class_9276 bundle = stack.method_58694(class_9334.field_49650);
        if (this.bundles.get() && bundle != null && !bundle.method_57429()) {
            return new BundleTooltipComponent(bundle.method_59707().toArray(class_1799[]::new), bundle);
        }
        class_9209 mapId = stack.method_58694(class_9334.field_49646);
        if (this.maps.get() && mapId != null) {
            if (this.mc.field_1687 == null || class_1806.method_7997(mapId, this.mc.field_1687) == null) {
                return new TextTooltipComponent(ExtraTooltips.line("Map data unavailable."));
            }
            this.exportMap(mapId);
            return new MapPreview(mapId, this.mapSize.get());
        }
        if (!this.books.get()) return null;
        class_9302 written = stack.method_58694(class_9334.field_49606);
        if (written != null && !written.comp_2422().isEmpty()) {
            return new BookTooltipComponent(written.comp_2422().getFirst().method_57140(false));
        }
        class_9301 writable = stack.method_58694(class_9334.field_49653);
        if (writable != null && !writable.comp_2422().isEmpty()) {
            return new BookTooltipComponent(class_2561.method_43470(writable.comp_2422().getFirst().method_57140(false)));
        }
        return null;
    }

    public void drawSlotMap(class_332 drawContext, class_1799 stack, int x, int y) {
        if (!this.maps.get() || !this.mapSlots.get() || stack.method_7960()) return;
        class_9209 mapId = stack.method_58694(class_9334.field_49646);
        if (mapId != null) {
            if (this.slotMapCache.size() > 128) this.slotMapCache.clear();
            this.slotMapCache.computeIfAbsent(mapId.comp_2315(), id -> new MapPreview(mapId, 16)).draw(drawContext, x, y, 16);
        }
    }

    @EventHandler
    public void onTooltipText(ItemStackTooltipEvent event) {
        class_1799 stack = event.itemStack();
        if (this.bees.get()) {
            class_10706 beesComp = stack.method_58694(class_9334.field_49624);
            if (beesComp != null) {
                event.appendEnd(ExtraTooltips.line("Bees: " + beesComp.comp_3585().size()));
            }
        }
        if (this.size.get() && this.mc.field_1724 != null) {
            DynamicOps<?> ops = this.mc.field_1724.method_56673().method_57093(class_2509.field_11560);
            class_1799.field_24671.encodeStart((DynamicOps) ops, stack).result()
                .ifPresent(tag -> event.appendEnd(ExtraTooltips.line("Item NBT: " + ((net.minecraft.class_2520) tag).method_47988() + " bytes")));
        }
    }

    private static class_2561 line(String text) {
        return class_2561.method_43470(text).method_27692(class_124.field_1080);
    }

    private void exportMap(class_9209 mapId) {
        long now = System.currentTimeMillis();
        if (!this.saveMaps.get() || now < this.nextExport) return;
        this.nextExport = now + 1000L;
        class_22 state = class_1806.method_7997(mapId, this.mc.field_1687);
        if (state == null) return;
        byte[] colors = state.field_122.clone();
        Path dir = this.mc.field_1697.toPath().resolve("johnjewniortweaks/maps");
        Path file = dir.resolve("map-" + mapId.comp_2315() + "-" + Integer.toHexString(Arrays.hashCode(colors)) + ".png");
        if (Files.exists(file)) return;
        Thread.ofVirtual().name("JohnjewniorTweaks map export").start(() -> {
            try {
                Files.createDirectories(dir);
                BufferedImage img = new BufferedImage(128, 128, 2);
                for (int i = 0; i < colors.length; i++) {
                    img.setRGB(i % 128, i / 128, class_3620.method_38480(colors[i]));
                }
                ImageIO.write(img, "png", file.toFile());
            } catch (IOException e) {
                MeteorClient.LOG.warn("Could not export a map preview", e);
            }
        });
    }

    private enum Position {
        Above, Below, Vanilla
    }
}
