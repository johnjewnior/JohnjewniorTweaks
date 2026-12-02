package com.johnjewnior.tweaks.gui;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.screens.ModulesScreen;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WContainer;
import meteordevelopment.meteorclient.gui.widgets.containers.WVerticalList;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import meteordevelopment.meteorclient.gui.widgets.input.WTextBox;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class CrazyHacksModulesScreen extends ModulesScreen {
    private static final Set<String> EXPANDED = new HashSet<>();
    private static final Color SUB_BG = new Color(8, 10, 13, 225);
    private String filter = "";

    public CrazyHacksModulesScreen(GuiTheme theme) {
        super(theme);
    }

    @Override
    public void initWidgets() {
        WTextBox search = this.add(this.theme.textBox(this.filter, "Search...")).minWidth(220).centerX().padTop(6).widget();
        search.setFocused(false);
        search.action = () -> {
            this.filter = search.get().trim().toLowerCase(Locale.ROOT);
            this.reload();
        };

        super.initWidgets();
    }

    @Override
    protected WWindow createCategory(WContainer c, Category category, List<Module> moduleList) {
        WWindow w = this.theme.window(category.name);
        w.id = category.name;
        w.padding = 0.0;
        w.spacing = 0.0;
        c.add(w);
        w.view.scrollOnlyWhenMouseOver = true;
        w.view.hasScrollBar = true;
        w.view.spacing = 0.0;

        for (Module module : moduleList) {
            if (!this.filter.isEmpty() && !module.title.toLowerCase(Locale.ROOT).contains(this.filter)
                && !module.name.toLowerCase(Locale.ROOT).contains(this.filter)) {
                continue;
            }
            boolean expanded = EXPANDED.contains(module.name);
            w.add(new CrazyModuleRow(module, expanded)).expandX();
            if (expanded) {
                WVerticalList sub = w.add(new SubSettingsList()).expandX().pad(4).widget();
                sub.spacing = 2.0;
                sub.add(this.theme.settings(module.settings)).expandX();
            }
        }
        return w;
    }

    private final class CrazyModuleRow extends WWidget {
        private final Module module;
        private final boolean expanded;
        private double activeAnim;
        private double hoverAnim;

        CrazyModuleRow(Module module, boolean expanded) {
            this.module = module;
            this.expanded = expanded;
            this.activeAnim = module.isActive() ? 1.0 : 0.0;
        }

        @Override
        protected void onCalculateSize() {
            double pad = theme.pad();
            width = pad + theme.textWidth(module.title) + pad + 16;
            height = pad + theme.textHeight() + pad;
        }

        @Override
        public boolean onMouseClicked(net.minecraft.class_11909 click, boolean doubled) {
            if (!mouseOver) return false;
            int button = click.method_74245();
            if (button == 0) {
                module.toggle();
                return true;
            }
            if (button == 1) {
                if (!EXPANDED.add(module.name)) EXPANDED.remove(module.name);
                CrazyHacksModulesScreen.this.reload();
                return true;
            }
            return false;
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            CrazyHacksGuiTheme ch = (CrazyHacksGuiTheme) theme;
            activeAnim += ((module.isActive() ? 1.0 : 0.0) - activeAnim) * Math.min(1.0, delta * 10.0);
            hoverAnim += ((mouseOver ? 1.0 : 0.0) - hoverAnim) * Math.min(1.0, delta * 16.0);

            renderer.quad(x + 4, y, width - 8, 1, new Color(255, 255, 255, 18));

            if (activeAnim > 0.01) {
                Color fill = new Color(ch.moduleBackground.get());
                fill.a = (int) Math.round(fill.a * (0.35 + 0.65 * activeAnim));
                renderer.quad(x, y, width * activeAnim, height, fill);
                Color bar = new Color(ch.accentColor.get());
                bar.a = (int) Math.round(255 * activeAnim);
                renderer.quad(x, y, 2, height, bar);
            }

            if (hoverAnim > 0.01) {
                renderer.quad(x, y, width, height, new Color(255, 255, 255, (int) Math.round(38 * hoverAnim)));
                double barH = height * hoverAnim;
                renderer.quad(x, y + (height - barH) / 2.0, 2, barH, ch.accentColor.get());
            }

            double pad = theme.pad();
            double textX = x + pad + 3.0 * hoverAnim;
            double textY = y + (height - theme.textHeight()) / 2.0;
            int shade = (int) Math.round(208.0 + 47.0 * activeAnim);
            renderer.text(module.title, textX, textY, new Color(shade, shade, shade, 255), true);

            String arrow = expanded ? "\u25be" : "\u25b8";
            Color arrowColor = mouseOver ? Color.WHITE : new Color(160, 160, 160, 200);
            renderer.text(arrow, x + width - pad - theme.textWidth(arrow), textY, arrowColor, true);
        }
    }

    private final class SubSettingsList extends WVerticalList {
        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            CrazyHacksGuiTheme ch = (CrazyHacksGuiTheme) theme;
            renderer.quad(x, y, width, height, SUB_BG);
            Color bar = new Color(ch.accentColor.get());
            bar.a = 216;
            renderer.quad(x, y, 2, height, bar);
        }
    }
}
