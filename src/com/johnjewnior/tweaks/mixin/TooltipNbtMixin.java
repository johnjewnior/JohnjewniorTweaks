/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.game.ItemStackTooltipEvent
 *  net.minecraft.class_2561
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.johnjewnior.tweaks.mixin;

import meteordevelopment.meteorclient.events.game.ItemStackTooltipEvent;
import net.minecraft.class_2561;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ItemStackTooltipEvent.class}, remap=false)
public abstract class TooltipNbtMixin {
    @Inject(method={"appendEnd"}, at={@At(value="HEAD")}, cancellable=true)
    private void johnjewniortweaks$suppressNbtSize(class_2561 class_25612, CallbackInfo callbackInfo) {
        if (class_25612.getString().startsWith("Item NBT:")) {
            callbackInfo.cancel();
        }
    }
}

