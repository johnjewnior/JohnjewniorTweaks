package com.johnjewnior.tweaks.mixin;

import net.minecraft.class_332;
import net.minecraft.class_4717;
import net.minecraft.class_768;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_4717.class_464.class)
public abstract class ChatSuggestionBackgroundMixin {
    @Shadow @Final private class_768 field_2771;

    @Inject(method = "method_2373", at = @At("HEAD"))
    private void johnjewniortweaks$drawOpaqueSuggestionBackdrop(class_332 drawContext, int mouseX, int mouseY, CallbackInfo ci) {
        drawContext.method_71048();
        if (this.field_2771.method_3321() < 4) {
            this.field_2771.method_35778(4);
        }
        int x = this.field_2771.method_3321();
        int y = this.field_2771.method_3322();
        int w = this.field_2771.method_3319();
        int h = this.field_2771.method_3320();
        drawContext.method_25294(x - 2, y - 2, x + w + 2, y + h + 2, 0xFA101418);
        drawContext.method_25294(x - 2, y - 2, x + w + 2, y - 1, 0xCC3394DB);
        drawContext.method_25294(x - 2, y + h + 1, x + w + 2, y + h + 2, 0xCC3394DB);
        drawContext.method_25294(x - 2, y - 1, x - 1, y + h + 1, 0xCC3394DB);
        drawContext.method_25294(x + w + 1, y - 1, x + w + 2, y + h + 1, 0xCC3394DB);
    }
}
