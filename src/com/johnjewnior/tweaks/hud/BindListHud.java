/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.ColorSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.systems.hud.HudElement
 *  meteordevelopment.meteorclient.systems.hud.HudElementInfo
 *  meteordevelopment.meteorclient.systems.hud.HudRenderer
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 */
package com.johnjewnior.tweaks.hud;

import com.johnjewnior.tweaks.JohnjewniorTweaksAddon;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;

public final class BindListHud
extends HudElement {
    public static final HudElementInfo<BindListHud> INFO = new HudElementInfo(JohnjewniorTweaksAddon.HUD_GROUP, "bind-list", "Bind List", "Shows Meteor module keybinds and their current activation state.", BindListHud::new);
    private final Setting<Boolean> activeOnly = this.toggle("active-only", "Only show active modules.", false);
    private final Setting<Boolean> includeUnbound = this.toggle("include-unbound", "Also list active modules without a keybind.", false);
    private final Setting<Boolean> addonOnly = this.toggle("johnjewniortweaks-only", "Only show modules in the JohnjewniorTweaks category.", false);
    private final Setting<Boolean> background = this.toggle("background", "Draw a background behind the list.", true);
    private final Setting<Boolean> shadow = this.toggle("shadow", "Draw a shadow under the text.", true);
    private final Setting<SettingColor> activeColor = this.color("active-color", "Text color for active modules.", new SettingColor(137, 226, 163));
    private final Setting<SettingColor> inactiveColor = this.color("inactive-color", "Text color for inactive modules.", new SettingColor(190, 195, 205));
    private static final Color BACKGROUND = new Color(20, 23, 28, 190);
    private static final Color KEYS = new Color(223, 226, 232);
    private List<Row> rows = List.of();

    public BindListHud() {
        super(INFO);
        this.setSize(72.0, 20.0);
    }

    private Setting<Boolean> toggle(String string, String string2, boolean bl) {
        return this.settings.getDefaultGroup().add(new BoolSetting.Builder().name(string).description(string2).defaultValue(bl).build());
    }

    private Setting<SettingColor> color(String string, String string2, SettingColor settingColor) {
        return this.settings.getDefaultGroup().add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name(string)).description(string2)).defaultValue(settingColor).build());
    }

    public void tick(HudRenderer hudRenderer) {
        ArrayList<Row> arrayList = new ArrayList<Row>();
        for (Module module : Modules.get().getAll()) {
            boolean bl = module.keybind.isSet();
            boolean bl2 = module.isActive();
            if (((Boolean)this.addonOnly.get()).booleanValue() && module.category != JohnjewniorTweaksAddon.CATEGORY || ((Boolean)this.activeOnly.get()).booleanValue() && !bl2 || !bl && (!((Boolean)this.includeUnbound.get()).booleanValue() || !bl2)) continue;
            arrayList.add(new Row(module.title, bl ? module.keybind.toString() : "", bl2));
        }
        arrayList.sort(Comparator.comparing(Row::title, String.CASE_INSENSITIVE_ORDER));
        this.rows = arrayList;
        double d = hudRenderer.textWidth("Bind List", ((Boolean)this.shadow.get()).booleanValue());
        double d2 = 0.0;
        for (Row row : this.rows) {
            d = Math.max(d, hudRenderer.textWidth(row.title, ((Boolean)this.shadow.get()).booleanValue()));
            if (row.key.isEmpty()) continue;
            d2 = Math.max(d2, hudRenderer.textWidth(row.key, ((Boolean)this.shadow.get()).booleanValue()));
        }
        double d3 = hudRenderer.textHeight(((Boolean)this.shadow.get()).booleanValue()) + 3.0;
        this.setSize(d + (d2 > 0.0 ? d2 + 12.0 : 0.0) + 12.0, d3 * (double)Math.max(1, this.rows.size()) + 9.0);
    }

    public void render(HudRenderer hudRenderer) {
        if (this.rows.isEmpty() && !this.isInEditor()) {
            return;
        }
        if (((Boolean)this.background.get()).booleanValue()) {
            hudRenderer.quad((double)this.x, (double)this.y, (double)this.getWidth(), (double)this.getHeight(), BACKGROUND);
        }
        if (this.rows.isEmpty()) {
            hudRenderer.text("Bind List", (double)(this.x + 6), (double)(this.y + 5), KEYS, ((Boolean)this.shadow.get()).booleanValue());
            return;
        }
        double d = this.y + 5;
        double d2 = hudRenderer.textHeight(((Boolean)this.shadow.get()).booleanValue()) + 3.0;
        for (Row row : this.rows) {
            hudRenderer.text(row.title, (double)(this.x + 6), d, row.active ? (Color)this.activeColor.get() : (Color)this.inactiveColor.get(), ((Boolean)this.shadow.get()).booleanValue());
            if (!row.key.isEmpty()) {
                double d3 = (double)(this.x + this.getWidth() - 6) - hudRenderer.textWidth(row.key, ((Boolean)this.shadow.get()).booleanValue());
                hudRenderer.text(row.key, d3, d, KEYS, ((Boolean)this.shadow.get()).booleanValue());
            }
            d += d2;
        }
    }

    private record Row(String title, String key, boolean active) {
    }
}

