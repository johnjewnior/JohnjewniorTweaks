package com.johnjewnior.tweaks.mixin;

import meteordevelopment.meteorclient.renderer.text.TextRenderer;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.render.Nametags;
import meteordevelopment.meteorclient.utils.render.RenderUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.class_1799;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Nametags.class, remap = false)
public abstract class NametagsDurabilityMixin extends Module {
    @Unique
    private Setting<Boolean> grimdura$customPercent;
    @Unique
    private Setting<Integer> grimdura$percentYOffset;

    protected NametagsDurabilityMixin(Category category, String name, String description) {
        super(category, name, description);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void grimdura$addSettings(CallbackInfo ci) {
        SettingGroup group = this.settings.createGroup("JohnjewniorTweaks");
        this.grimdura$customPercent = group.add(new BoolSetting.Builder()
            .name("custom-percent")
            .description("Show color-coded durability percentages on nametag armor and items.")
            .defaultValue(true)
            .build());
        this.grimdura$percentYOffset = group.add(new IntSetting.Builder()
            .name("percent-y-offset")
            .description("Vertical offset of the custom durability percentages.")
            .defaultValue(-7)
            .range(-24, 24)
            .sliderRange(-24, 24)
            .visible(this.grimdura$customPercent::get)
            .build());
    }

    @Redirect(
        method = "renderNametagPlayer",
        at = @At(value = "INVOKE", target = "Lmeteordevelopment/meteorclient/utils/render/RenderUtils;drawItem(Lnet/minecraft/class_332;Lnet/minecraft/class_1799;IIFZLjava/lang/String;Z)V")
    )
    private void grimdura$drawNametagPercent(class_332 drawContext, class_1799 stack, int x, int y, float scale, boolean overlay, String countOverride, boolean disableGuiLighting) {
        RenderUtils.drawItem(drawContext, stack, x, y, scale, overlay, countOverride, disableGuiLighting);
        if (!this.grimdura$customPercent.get() || !stack.method_7963() || stack.method_7936() <= 0) return;

        float frac = Math.clamp(1.0f - (float) stack.method_7919() / (float) stack.method_7936(), 0.0f, 1.0f);
        String label = Math.round(frac * 100.0f) + "%";
        int r = 255 - Math.round(170.0f * Math.max(0.0f, frac * 2.0f - 1.0f));
        int g = 85 + Math.round(170.0f * Math.min(1.0f, frac * 2.0f));
        Color color = new Color(r, g, 0x2D, 255);

        TextRenderer text = TextRenderer.get();
        text.begin(0.75, false, true);
        double drawX = x + 8.0 * scale - text.getWidth(label, true) / 2.0;
        double drawY = y + this.grimdura$percentYOffset.get() * scale;
        text.render(label, drawX, drawY, color, true);
        text.end();
    }

    @Redirect(
        method = "renderNametagPlayer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1799;method_7963()Z")
    )
    private boolean grimdura$skipNativeDurability(class_1799 stack) {
        return !this.grimdura$customPercent.get() && stack.method_7963();
    }
}
