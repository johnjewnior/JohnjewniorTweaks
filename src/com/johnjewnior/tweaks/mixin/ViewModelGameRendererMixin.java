package com.johnjewnior.tweaks.mixin;

import com.johnjewnior.tweaks.modules.ViewModelModule;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_757.class)
public abstract class ViewModelGameRendererMixin {
    @Inject(method = "method_3196", at = @At("RETURN"), cancellable = true)
    private void johnjewniortweaks$viewModelFov(class_4184 camera, float tickDelta, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
        if (!useFovSetting && ViewModelModule.fallbackActive()) cir.setReturnValue(ViewModelModule.get().fov.get().floatValue());
    }

    @Inject(method = "method_3198", at = @At("HEAD"), cancellable = true)
    private void johnjewniortweaks$disableSway(class_4587 matrices, float tickDelta, CallbackInfo ci) {
        if (ViewModelModule.fallbackActive() && !ViewModelModule.get().sway.get()) ci.cancel();
    }
}
