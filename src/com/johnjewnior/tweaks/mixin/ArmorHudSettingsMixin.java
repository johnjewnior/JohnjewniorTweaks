package com.johnjewnior.tweaks.mixin;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.renderer.text.TextRenderer;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.systems.hud.elements.ArmorHud;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.class_1041;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_3486;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {ArmorHud.class}, remap = false)
public abstract class ArmorHudSettingsMixin extends HudElement {
    @Shadow @Final private Setting<?> orientation;
    @Shadow @Final private Setting<Boolean> durabilityShadow;
    @Unique private Setting<Boolean> grimdura$customPercent;
    @Unique private Setting<Double> grimdura$percentScale;
    @Unique private Setting<Integer> grimdura$percentYOffset;
    @Unique private Setting<Boolean> grimdura$hotbarLock;
    @Unique private Setting<Boolean> grimdura$autoAdjust;

    protected ArmorHudSettingsMixin(HudElementInfo<?> hudElementInfo) {
        super(hudElementInfo);
    }

    @Inject(method = {"<init>"}, at = {@At(value = "RETURN")})
    private void grimdura$addSettings(CallbackInfo ci) {
        SettingGroup group = this.settings.createGroup("JohnjewniorTweaks");
        this.grimdura$customPercent = group.add(new BoolSetting.Builder()
            .name("custom-percent")
            .description("Show color-coded durability percentages on armor icons.")
            .defaultValue(true)
            .build());
        this.grimdura$percentScale = group.add(new DoubleSetting.Builder()
            .name("percent-scale")
            .description("Scale of the custom durability percentages.")
            .defaultValue(0.45)
            .range(0.2, 1.5)
            .sliderRange(0.2, 1.0)
            .decimalPlaces(2)
            .visible(this.grimdura$customPercent::get)
            .build());
        this.grimdura$percentYOffset = group.add(new IntSetting.Builder()
            .name("percent-y-offset")
            .description("Vertical offset of the custom durability percentages.")
            .defaultValue(-7)
            .range(-24, 24)
            .sliderRange(-24, 24)
            .visible(() -> this.grimdura$customPercent.get() && this.grimdura$isHorizontal())
            .build());
        this.grimdura$hotbarLock = group.add(new BoolSetting.Builder()
            .name("hotbar-lock")
            .description("Pin horizontal armor icons above the right side of the hotbar.")
            .defaultValue(true)
            .visible(this::grimdura$isHorizontal)
            .build());
        this.grimdura$autoAdjust = group.add(new BoolSetting.Builder()
            .name("auto-adjust")
            .description("Move the pinned armor icons around air and mount bars.")
            .defaultValue(true)
            .visible(() -> this.grimdura$isHorizontal() && this.grimdura$hotbarLock.get())
            .build());
    }

    @Redirect(method = {"render", "lambda$render$6"}, at = {@At(value = "FIELD", opcode = 180, target = "Lmeteordevelopment/meteorclient/systems/hud/elements/ArmorHud;x:I")}, require = 2)
    private int grimdura$hotbarX(ArmorHud armorHud) {
        if (!this.grimdura$isLocked()) return armorHud.x;
        class_1041 window = MeteorClient.mc.method_22683();
        return (int) Math.round(((double) window.method_4486() / 2.0 + 11.0) * (double) window.method_4495());
    }

    @Redirect(method = {"render", "lambda$render$6"}, at = {@At(value = "FIELD", opcode = 180, target = "Lmeteordevelopment/meteorclient/systems/hud/elements/ArmorHud;y:I")}, require = 2)
    private int grimdura$hotbarY(ArmorHud armorHud) {
        if (!this.grimdura$isLocked()) return armorHud.y;
        class_1041 window = MeteorClient.mc.method_22683();
        return (window.method_4502() - 55 - this.grimdura$vanillaBarOffset()) * window.method_4495();
    }

    @Unique
    private boolean grimdura$isHorizontal() {
        return ((Enum<?>) this.orientation.get()).name().equals("Horizontal");
    }

    @Unique
    private boolean grimdura$isLocked() {
        return this.grimdura$hotbarLock.get() && this.grimdura$isHorizontal() && MeteorClient.mc.field_1724 != null && !this.isInEditor();
    }

    @Unique
    private int grimdura$vanillaBarOffset() {
        if (!this.grimdura$autoAdjust.get() || MeteorClient.mc.field_1761 == null) return 0;
        class_746 player = MeteorClient.mc.field_1724;
        if (player.method_68878()) return -16;
        int offset = player.method_5777(class_3486.field_15517) || player.method_5669() < player.method_5748() ? 10 : 0;
        class_1297 vehicle = player.method_5854();
        if (!(vehicle instanceof class_1309 living)) return offset;
        int hearts = living.method_5709() ? Math.min(30, (int) (living.method_6063() + 0.5f) / 2) : 0;
        int rows = (hearts + 9) / 10;
        if (rows == 0 && MeteorClient.mc.field_1761.method_2908()) rows = 1;
        return offset + 10 * (rows - 1);
    }

    @Redirect(method = {"lambda$render$6"}, at = {@At(value = "INVOKE", target = "Lmeteordevelopment/meteorclient/systems/hud/HudRenderer;item(Lnet/minecraft/class_1799;IIFZ)V")})
    private void grimdura$drawPercent(HudRenderer hudRenderer, class_1799 stack, int x, int y, float scale, boolean overlay) {
        hudRenderer.item(stack, x, y, scale, overlay);
        if (!this.grimdura$customPercent.get() || !stack.method_7963() || stack.method_7936() <= 0) return;

        float frac = Math.clamp(1.0f - (float) stack.method_7919() / (float) stack.method_7936(), 0.0f, 1.0f);
        String label = Math.round(frac * 100.0f) + "%";
        int r = 255 - Math.round(170.0f * Math.max(0.0f, frac * 2.0f - 1.0f));
        int g = 85 + Math.round(170.0f * Math.min(1.0f, frac * 2.0f));
        Color color = new Color(r, g, 0x2D, 255);
        boolean shadow = this.durabilityShadow.get();
        double textScale = scale * this.grimdura$percentScale.get();
        double drawX = this.grimdura$isHorizontal()
            ? (double) x + 8.0 * scale - hudRenderer.textWidth(label, shadow, textScale) / 2.0
            : (double) x + 19.0 * scale;
        double drawY = (double) y + (double) (this.grimdura$isHorizontal() ? this.grimdura$percentYOffset.get() : 4) * scale;
        hudRenderer.text(label, Math.round(drawX), Math.round(drawY), color, shadow, textScale);
    }

    @Redirect(method = {"lambda$render$6"}, at = {@At(value = "INVOKE", target = "Lmeteordevelopment/meteorclient/renderer/text/TextRenderer;render(Ljava/lang/String;DDLmeteordevelopment/meteorclient/utils/render/color/Color;Z)D")})
    private double grimdura$replaceNativeText(TextRenderer textRenderer, String text, double x, double y, Color color, boolean shadow) {
        return this.grimdura$customPercent.get() ? 0.0 : textRenderer.render(text, x, y, color, shadow);
    }
}
