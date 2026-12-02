package com.johnjewnior.tweaks.mixin;

import com.hunterbuddy.util.PingSampler;
import meteordevelopment.meteorclient.utils.misc.MeteorStarscript;
import org.meteordev.starscript.value.Value;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MeteorStarscript.class, remap = false)
public abstract class StarscriptPingMixin {
    @Inject(method = "ping", at = @At("RETURN"), cancellable = true)
    private static void johnjewniortweaks$fallbackToPingSampler(CallbackInfoReturnable<Value> cir) {
        Value current = cir.getReturnValue();
        if (current != null && current.isNumber() && current.getNumber() > 0.0) return;
        try {
            PingSampler sampler = PingSampler.get();
            if (sampler != null && sampler.hasLatency()) {
                cir.setReturnValue(Value.number(sampler.current()));
            }
        } catch (Throwable ignored) {}
    }
}
