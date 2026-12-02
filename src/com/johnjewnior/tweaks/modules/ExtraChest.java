package com.johnjewnior.tweaks.modules;

import com.johnjewnior.tweaks.JohnjewniorTweaksAddon;
import java.util.Locale;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.class_1703;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_465;
import net.minecraft.class_490;

public final class ExtraChest extends Module {
    public enum Action { NONE, STEAL, FILL, DROP }

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgSearch = settings.createGroup("Search");

    public final Setting<Boolean> buttons = sgGeneral.add(new BoolSetting.Builder()
        .name("buttons")
        .description("Add Steal, Fill, and Drop buttons to container screens.")
        .defaultValue(true)
        .build());

    public final Setting<Integer> delay = sgGeneral.add(new IntSetting.Builder()
        .name("delay")
        .description("Ticks between slot transfers when using Steal, Fill, or Drop.")
        .defaultValue(1)
        .range(0, 10)
        .sliderRange(0, 5)
        .build());

    public final Setting<Boolean> searchBar = sgSearch.add(new BoolSetting.Builder()
        .name("search-bar")
        .description("Add a search bar to container screens to highlight matching items.")
        .defaultValue(true)
        .build());

    public final Setting<Boolean> saveSearch = sgSearch.add(new BoolSetting.Builder()
        .name("save-search")
        .description("Remember the search text when closing and reopening containers.")
        .defaultValue(false)
        .visible(searchBar::get)
        .build());

    public final Setting<Boolean> shulkerSearch = sgSearch.add(new BoolSetting.Builder()
        .name("shulker-highlight")
        .description("Also search inside shulker box contents.")
        .defaultValue(true)
        .visible(searchBar::get)
        .build());

    public final Setting<Boolean> dimNonMatching = sgSearch.add(new BoolSetting.Builder()
        .name("dim-non-matching")
        .description("Dim slots that do not match the search query.")
        .defaultValue(true)
        .visible(searchBar::get)
        .build());

    public final Setting<Boolean> filterButtons = sgSearch.add(new BoolSetting.Builder()
        .name("filter-buttons")
        .description("Only Steal/Fill/Drop items matching the current search query.")
        .defaultValue(true)
        .visible(searchBar::get)
        .build());

    public final Setting<SettingColor> highlightColor = sgSearch.add(new ColorSetting.Builder()
        .name("highlight-color")
        .description("Highlight color for slots matching the search query.")
        .defaultValue(new SettingColor(0, 255, 170, 110))
        .visible(searchBar::get)
        .build());

    private String query = "";
    private Action activeAction = Action.NONE;
    private int timer;

    public ExtraChest() {
        super(JohnjewniorTweaksAddon.CATEGORY, "extra-chest", "RusherHack-style container search bar, shulker highlighting, and Steal/Fill/Drop buttons.");
    }

    @Override
    public void onDeactivate() {
        this.activeAction = Action.NONE;
        this.timer = 0;
    }

    public String getQuery() {
        return this.query;
    }

    public void setQuery(String text) {
        this.query = text == null ? "" : text;
    }

    public void onScreenClosed() {
        this.activeAction = Action.NONE;
        if (!this.saveSearch.get()) {
            this.query = "";
        }
    }

    public void startAction(Action action) {
        this.activeAction = this.activeAction == action ? Action.NONE : action;
        this.timer = 0;
    }

    public boolean matches(class_1799 stack) {
        if (this.query.isBlank()) return true;
        if (stack == null || stack.method_7960()) return false;
        String q = this.query.trim().toLowerCase(Locale.ROOT);
        if (stack.method_7964().getString().toLowerCase(Locale.ROOT).contains(q)) return true;
        if (stack.method_7909().toString().toLowerCase(Locale.ROOT).contains(q)) return true;
        if (this.shulkerSearch.get() && Utils.hasItems(stack)) {
            class_1799[] items = new class_1799[27];
            Utils.getItemsInContainerItem(stack, items);
            for (class_1799 inner : items) {
                if (inner == null || inner.method_7960()) continue;
                if (inner.method_7964().getString().toLowerCase(Locale.ROOT).contains(q)) return true;
                if (inner.method_7909().toString().toLowerCase(Locale.ROOT).contains(q)) return true;
            }
        }
        return false;
    }

    @EventHandler
    public void onTick(TickEvent.Pre event) {
        if (this.activeAction == Action.NONE) return;
        if (this.mc.field_1724 == null || !(this.mc.field_1755 instanceof class_465<?> screen) || screen instanceof class_490) {
            this.activeAction = Action.NONE;
            return;
        }
        if (this.timer > 0) {
            --this.timer;
            return;
        }
        class_1703 handler = this.mc.field_1724.field_7512;
        if (handler == null || handler == this.mc.field_1724.field_7498) {
            this.activeAction = Action.NONE;
            return;
        }

        int totalSlots = handler.field_7761.size();
        int containerSlots = Math.max(0, totalSlots - 36);
        boolean filter = this.filterButtons.get() && !this.query.isBlank();

        int start = this.activeAction == Action.FILL ? containerSlots : 0;
        int end = this.activeAction == Action.FILL ? totalSlots : containerSlots;

        for (int i = start; i < end; i++) {
            class_1735 slot = handler.field_7761.get(i);
            class_1799 stack = slot.method_7677();
            if (stack.method_7960()) continue;
            if (filter && !this.matches(stack)) continue;

            if (this.activeAction == Action.DROP) {
                InvUtils.drop().slotId(i);
            } else {
                InvUtils.shiftClick().slotId(i);
            }
            this.timer = this.delay.get();
            return;
        }

        this.activeAction = Action.NONE;
    }
}
