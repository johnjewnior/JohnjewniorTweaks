package com.johnjewnior.tweaks.mixin;

import com.johnjewnior.tweaks.modules.SwingModule;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1309.class)
public abstract class SwingLivingEntityMixin {
    @Inject(method = "method_6022", at = @At("RETURN"), cancellable = true)
    private void johnjewniortweaks$swingSpeed(CallbackInfoReturnable<Integer> cir) {
        if (!SwingModule.fallbackActive()) return;
        double speed = SwingModule.get().speed.get();
        if (speed > 0.0) cir.setReturnValue(Math.max(1, (int) Math.round(cir.getReturnValue() / speed)));
    }

    @Inject(method = "method_23667", at = @At("HEAD"), cancellable = true)
    private void johnjewniortweaks$noSwing(class_1268 hand, boolean fromServerPlayer, CallbackInfo ci) {
        if (!SwingModule.fallbackActive() || !((Object) this instanceof class_746)) return;
        if (SwingModule.get().suppresses(hand)) ci.cancel();
    }
}
