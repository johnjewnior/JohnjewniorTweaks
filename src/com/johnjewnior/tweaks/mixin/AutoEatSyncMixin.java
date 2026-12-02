package com.johnjewnior.tweaks.mixin;

import com.hunterbuddy.modules.AutoEatSync;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.player.AutoEat;
import net.minecraft.class_1799;
import net.minecraft.class_9334;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = AutoEatSync.class, remap = false)
public abstract class AutoEatSyncMixin {
    @Inject(method = "isEdible", at = @At("HEAD"), cancellable = true, require = 0)
    private void johnjewniortweaks$respectAutoEatList(class_1799 stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack == null || stack.method_7960() || stack.method_58694(class_9334.field_50075) == null) {
            cir.setReturnValue(false);
            return;
        }
        AutoEat autoEat = Modules.get() != null ? Modules.get().get(AutoEat.class) : null;
        if (autoEat != null && autoEat.blacklist.get().contains(stack.method_7909())) {
            cir.setReturnValue(false);
            return;
        }
        cir.setReturnValue(true);
    }
}
