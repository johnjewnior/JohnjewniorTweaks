package com.johnjewnior.tweaks.gui;

import com.johnjewnior.tweaks.mixin.accessor.GuiThemeNameAccessor;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.tabs.TabScreen;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorGuiTheme;
import meteordevelopment.meteorclient.gui.themes.meteor.widgets.WMeteorModule;
import meteordevelopment.meteorclient.gui.themes.meteor.widgets.WMeteorWindow;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;

public final class CrazyHacksGuiTheme extends MeteorGuiTheme {
    private static final Color DIVIDER = new Color(255, 255, 255, 18);
    private static final Color HOVER_OVERLAY = new Color(255, 255, 255, 38);
    private static final Color HEADER_SHADOW = new Color(0, 0, 0, 80);

    public CrazyHacksGuiTheme() {
        super();
        ((GuiThemeNameAccessor) (Object) this).johnjewniortweaks$setName("CrazyHacks");

        // Exact CrazyHacks ClickGUI palette (guiColor=0x3394DB, guiOpacity=82%, body=0x101418/0x080A0D)
        accentColor.set(new SettingColor(51, 148, 219, 255));
        checkboxColor.set(new SettingColor(51, 148, 219, 255));
        plusColor.set(new SettingColor(85, 220, 140, 255));
        minusColor.set(new SettingColor(235, 85, 95, 255));
        favoriteColor.set(new SettingColor(255, 210, 75, 255));

        textColor.set(new SettingColor(255, 255, 255, 255));
        textSecondaryColor.set(new SettingColor(208, 208, 208, 255));
        textHighlightColor.set(new SettingColor(51, 148, 219, 100));
        titleTextColor.set(new SettingColor(255, 255, 255, 255));
        placeholderColor.set(new SettingColor(140, 140, 140, 255));

        backgroundColor.get().set(new SettingColor(16, 20, 24, 210));
        backgroundColor.get(false, true).set(new SettingColor(27, 33, 40, 224));
        backgroundColor.get(true, false).set(new SettingColor(38, 111, 164, 224));

        moduleBackground.set(new SettingColor(38, 111, 164, 192));

        outlineColor.get().set(new SettingColor(255, 255, 255, 36));
        outlineColor.get(false, true).set(new SettingColor(51, 148, 219, 180));
        outlineColor.get(true, false).set(new SettingColor(51, 148, 219, 255));

        separatorText.set(new SettingColor(176, 176, 176, 255));
        separatorCenter.set(new SettingColor(51, 148, 219, 200));
        separatorEdges.set(new SettingColor(16, 20, 24, 0));

        scrollbarColor.get().set(new SettingColor(51, 148, 219, 176));
        scrollbarColor.get(false, true).set(new SettingColor(51, 148, 219, 220));
        scrollbarColor.get(true, false).set(new SettingColor(82, 172, 238, 255));

        sliderHandle.get().set(new SettingColor(51, 148, 219, 255));
        sliderHandle.get(false, true).set(new SettingColor(82, 172, 238, 255));
        sliderHandle.get(true, false).set(new SettingColor(38, 111, 164, 255));
        sliderLeft.set(new SettingColor(51, 148, 219, 255));
        sliderRight.set(new SettingColor(8, 10, 13, 225));
    }

    @Override
    public TabScreen modulesScreen() {
        return new CrazyHacksModulesScreen(this);
    }

    @Override
    public WWindow window(WWidget icon, String title) {
        return w(new WCrazyWindow(icon, title));
    }

    @Override
    public WWidget module(Module module, String title) {
        return w(new WCrazyModule(module, title));
    }

    private final class WCrazyWindow extends WMeteorWindow {
        WCrazyWindow(WWidget icon, String title) {
            super(icon, title);
        }

        @Override
        protected WHeader header(WWidget icon) {
            return new WCrazyHeader(icon);
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            if (expanded || animProgress > 0.0) {
                renderer.quad(x, y + header.height, width, height - header.height, backgroundColor.get());
                renderer.quad(x, y + header.height, width, 1, HEADER_SHADOW);
            }
        }

        private final class WCrazyHeader extends WHeader {
            WCrazyHeader(WWidget icon) {
                super(icon);
            }

            @Override
            protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
                Color top = accentColor.get();
                Color bottom = new Color(top.r * 3 / 4, top.g * 3 / 4, top.b * 3 / 4, top.a);
                renderer.quad(x, y, width, height, top, top, bottom, bottom);
            }
        }
    }

    private final class WCrazyModule extends WMeteorModule {
        private final Module mod;
        private final String label;
        private double activeAnim;
        private double hoverAnim;

        WCrazyModule(Module module, String title) {
            super(module, title);
            this.mod = module;
            this.label = title;
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            double step = Math.min(1.0, delta * 10.0);
            activeAnim += ((mod.isActive() ? 1.0 : 0.0) - activeAnim) * step;
            hoverAnim += ((mouseOver ? 1.0 : 0.0) - hoverAnim) * Math.min(1.0, delta * 16.0);

            renderer.quad(x + 4, y, width - 8, 1, DIVIDER);

            if (activeAnim > 0.01) {
                Color fill = new Color(moduleBackground.get());
                fill.a = (int) Math.round(fill.a * (0.35 + 0.65 * activeAnim));
                renderer.quad(x, y, width * activeAnim, height, fill);
                Color bar = new Color(accentColor.get());
                bar.a = (int) Math.round(255 * activeAnim);
                renderer.quad(x, y, 2, height, bar);
            }

            if (hoverAnim > 0.01) {
                Color hover = new Color(HOVER_OVERLAY);
                hover.a = (int) Math.round(hover.a * hoverAnim);
                renderer.quad(x, y, width, height, hover);
                double barH = height * hoverAnim;
                renderer.quad(x, y + (height - barH) / 2.0, 2, barH, accentColor.get());
            }

            double pad = pad();
            double textX = x + pad + 3.0 * hoverAnim;
            double textY = y + (height - theme.textHeight()) / 2.0;
            int shade = (int) Math.round(208.0 + 47.0 * activeAnim);
            renderer.text(label, textX, textY, new Color(shade, shade, shade, 255), true);
        }
    }
}
