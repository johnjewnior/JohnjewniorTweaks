package com.johnjewnior.tweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.johnjewnior.tweaks.modules.ViewModelModule;
import com.johnjewnior.tweaks.render.ViewModelShader;
import net.minecraft.class_10444;
import net.minecraft.class_11661;
import net.minecraft.class_1921;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_777;
import net.minecraft.class_811;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(class_11661.class)
public abstract class ViewModelShaderMixin {
    @WrapMethod(method = "method_73480")
    private void johnjewniortweaks$renderViewModelShader(class_4587 matrices, class_811 displayContext, int light, int overlay,
            int tint, int[] tintLayers, List<class_777> quads, class_1921 renderType,
            class_10444.class_10445 outlineMode, Operation<Void> operation) {
        operation.call(matrices, displayContext, light, overlay, tint, tintLayers, quads, renderType, outlineMode);
        if (!ViewModelShader.isRenderingHands() || !ViewModelShader.shouldDraw()) return;

        class_4588 consumer = ViewModelShader.getBuffer(renderType);
        if (consumer == null) return;

        ViewModelModule module = ViewModelModule.get();
        class_4587.class_4665 pose = matrices.method_23760();
        int baseColor = module.color.get().getPacked();
        boolean rainbow = module.color.get().rainbow;
        boolean gradient = module.rainbowGradient.get();
        int total = quads.size();
        for (int i = 0; i < total; i++) {
            int rgba = ViewModelShader.animatedColor(baseColor, rainbow, gradient, i, total);
            consumer.method_22919(pose, quads.get(i),
                ((rgba >>> 16) & 0xFF) / 255.0f,
                ((rgba >>> 8) & 0xFF) / 255.0f,
                (rgba & 0xFF) / 255.0f,
                1.0f,
                light, overlay);
        }
    }
}
