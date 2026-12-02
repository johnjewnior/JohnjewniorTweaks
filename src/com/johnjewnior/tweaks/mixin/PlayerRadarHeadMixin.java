package com.johnjewnior.tweaks.mixin;

import java.util.List;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.hud.Alignment;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.systems.hud.elements.PlayerRadarHud;
import meteordevelopment.meteorclient.utils.player.PlayerUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.class_742;
import net.minecraft.class_7532;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {PlayerRadarHud.class}, remap = false)
public abstract class PlayerRadarHeadMixin extends HudElement {
    @Shadow @Final private Setting<Boolean> friends;
    @Shadow @Final private Setting<Boolean> distance;
    @Shadow @Final private Setting<Boolean> shadow;
    @Shadow @Final private Setting<SettingColor> primaryColor;
    @Shadow @Final private Setting<SettingColor> secondaryColor;
    @Shadow @Final private Setting<Alignment> alignment;
    @Shadow @Final private Setting<Integer> border;
    @Shadow @Final private Setting<Boolean> background;
    @Shadow @Final private Setting<SettingColor> backgroundColor;
    @Shadow @Final private Setting<Boolean> customScale;
    @Shadow @Final private Setting<Double> scale;
    @Shadow protected abstract List<class_742> getPlayers();
    @Unique private Setting<Boolean> grimdura$playerHeads;

    protected PlayerRadarHeadMixin(HudElementInfo<?> info) {
        super(info);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void grimdura$addHeadSetting(CallbackInfo ci) {
        SettingGroup group = this.settings.createGroup("JohnjewniorTweaks");
        this.grimdura$playerHeads = group.add(new BoolSetting.Builder()
            .name("player-heads")
            .description("Show player heads next to names in Player Radar.")
            .defaultValue(true)
            .build());
    }

    @Unique
    private double grimdura$scale() {
        return this.customScale.get() ? this.scale.get() : Hud.get().getTextScale();
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void grimdura$expandWidthForHeads(HudRenderer renderer, CallbackInfo ci) {
        if (this.grimdura$playerHeads == null || !this.grimdura$playerHeads.get()) return;
        double textH = renderer.textHeight(this.shadow.get(), this.grimdura$scale());
        this.setSize(this.getWidth() + textH + 4.0, this.getHeight());
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void grimdura$renderWithHeads(HudRenderer renderer, CallbackInfo ci) {
        if (this.grimdura$playerHeads == null || !this.grimdura$playerHeads.get()) return;
        ci.cancel();

        double s = this.grimdura$scale();
        double textH = renderer.textHeight(this.shadow.get(), s);
        double headPad = textH + 4.0;
        double y = this.y + this.border.get();

        if (this.background.get()) {
            renderer.quad(this.x, this.y, this.getWidth(), this.getHeight(), this.backgroundColor.get());
        }
        renderer.text("Players:", (double) (this.x + this.border.get()) + this.alignX(renderer.textWidth("Players:", this.shadow.get(), s), this.alignment.get()), y, this.secondaryColor.get(), this.shadow.get(), s);
        if (MeteorClient.mc.field_1687 == null) return;

        double spaceWidth = renderer.textWidth(" ", this.shadow.get(), s);
        int guiScale = Math.max(1, MeteorClient.mc.method_22683().method_4495());

        for (class_742 player : this.getPlayers()) {
            if (player.equals(MeteorClient.mc.field_1724) || (!this.friends.get() && Friends.get().isFriend(player))) continue;
            String name = player.method_5477().getString();
            Color color = PlayerUtils.getPlayerColor(player, this.primaryColor.get());
            String distText = this.distance.get() ? String.format("(%sm)", Math.round(MeteorClient.mc.method_1560().method_5739(player))) : null;

            double rowWidth = headPad + renderer.textWidth(name, this.shadow.get(), s);
            if (distText != null) {
                rowWidth += spaceWidth + renderer.textWidth(distText, this.shadow.get(), s);
            }

            y += textH + 2.0;
            double rowX = (double) (this.x + this.border.get()) + this.alignX(rowWidth, this.alignment.get());

            final int hx = (int) Math.round(rowX / guiScale);
            final int hy = (int) Math.round(y / guiScale);
            final int hSize = Math.max(6, (int) Math.round(textH / guiScale));
            renderer.post(() -> class_7532.method_52722(renderer.drawContext, player.method_52814(), hx, hy, hSize));

            double afterName = renderer.text(name, rowX + headPad, y, color, this.shadow.get(), s);
            if (distText != null) {
                renderer.text(distText, afterName + spaceWidth, y, this.secondaryColor.get(), this.shadow.get(), s);
            }
        }
    }
}
