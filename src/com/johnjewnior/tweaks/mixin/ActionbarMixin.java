/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  meteordevelopment.meteorclient.systems.modules.render.NoRender
 *  net.minecraft.class_2561
 *  net.minecraft.class_329
 *  net.minecraft.class_332
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.johnjewnior.tweaks.mixin;

import com.johnjewnior.tweaks.accessor.NoRenderActionbarAccessor;
import java.util.Locale;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.render.NoRender;
import net.minecraft.class_2561;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_329.class})
public abstract class ActionbarMixin {
    @Shadow
    private class_2561 field_2018;

    @Inject(method={"method_55800"}, at={@At(value="HEAD")}, cancellable=true)
    private void johnjewniortweaks$hide2b2tActionbar(class_332 class_3322, class_9779 class_97792, CallbackInfo callbackInfo) {
        Modules modules = Modules.get();
        if (modules == null || this.field_2018 == null) {
            return;
        }
        NoRender noRender = (NoRender)modules.get(NoRender.class);
        if (noRender != null && ((NoRenderActionbarAccessor)noRender).johnjewniortweaks$hide2b2tActionbar() && this.field_2018.getString().toLowerCase(Locale.ROOT).contains("2b2t.org")) {
            callbackInfo.cancel();
        }
    }
}

