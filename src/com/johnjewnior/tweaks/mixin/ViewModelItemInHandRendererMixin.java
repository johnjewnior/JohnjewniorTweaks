package com.johnjewnior.tweaks.mixin;

import com.johnjewnior.tweaks.modules.ViewModelModule;
import com.johnjewnior.tweaks.render.ViewModelShader;
import net.minecraft.class_11659;
import net.minecraft.class_1306;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_759.class)
public abstract class ViewModelItemInHandRendererMixin {
    @Inject(method = "method_22976", at = @At("HEAD"))
    private void johnjewniortweaks$enterHands(float tickDelta, class_4587 matrices, class_11659 consumers, class_746 player, int light, CallbackInfo ci) {
        ViewModelShader.enterHands();
    }

    @Inject(method = "method_22976", at = @At("RETURN"))
    private void johnjewniortweaks$exitHands(float tickDelta, class_4587 matrices, class_11659 consumers, class_746 player, int light, CallbackInfo ci) {
        ViewModelShader.exitHands();
    }

    @Inject(method = "method_3217", at = @At("RETURN"))
    private void johnjewniortweaks$applyViewModel(class_4587 matrices, class_1306 arm, float swingProgress, CallbackInfo ci) {
        if (!ViewModelModule.fallbackActive()) return;
        class_746 player = class_310.method_1551().field_1724;
        ViewModelModule.get().apply(matrices, arm, player != null && player.method_6115());
    }

    @Inject(method = "method_3216", at = @At("HEAD"), cancellable = true)
    private void johnjewniortweaks$hideEmptyArm(class_4587 matrices, class_11659 consumers, int light, class_1306 arm, CallbackInfo ci) {
        if (ViewModelModule.fallbackActive() && !ViewModelModule.get().hands.get()) ci.cancel();
    }
}
