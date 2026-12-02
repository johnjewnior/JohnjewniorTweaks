/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.systems.modules.render.NoRender
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.johnjewnior.tweaks.mixin;

import com.johnjewnior.tweaks.accessor.NoRenderActionbarAccessor;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.render.NoRender;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={NoRender.class}, remap=false)
public abstract class NoRenderActionbarMixin
implements NoRenderActionbarAccessor {
    @Shadow
    @Final
    private SettingGroup sgHUD;
    @Unique
    private Setting<Boolean> johnjewniortweaks$no2b2tActionbar;

    @Inject(method={"<init>"}, at={@At(value="TAIL")})
    private void johnjewniortweaks$addActionbarSetting(CallbackInfo callbackInfo) {
        this.johnjewniortweaks$no2b2tActionbar = this.sgHUD.add(new BoolSetting.Builder().name("no-2b2t-actionbar").description("Hide actionbar text containing 2b2t.org without hiding other actionbar messages.").defaultValue(false).build());
    }

    @Override
    public boolean johnjewniortweaks$hide2b2tActionbar() {
        return ((Module)(Object)this).isActive() && Boolean.TRUE.equals(this.johnjewniortweaks$no2b2tActionbar.get());
    }
}

