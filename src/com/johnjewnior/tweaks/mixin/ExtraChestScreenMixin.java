package com.johnjewnior.tweaks.mixin;

import com.johnjewnior.tweaks.modules.ExtraChest;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.class_11908;
import net.minecraft.class_1735;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_490;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_465.class)
public abstract class ExtraChestScreenMixin extends class_437 {
    @Shadow protected int field_2776;
    @Shadow protected int field_2800;
    @Shadow protected int field_2792;
    @Unique private class_342 grimdura$searchField;

    protected ExtraChestScreenMixin(class_2561 title) {
        super(title);
    }

    @Unique
    private boolean grimdura$isContainer() {
        return !(((Object) this) instanceof class_490);
    }

    @Inject(method = "method_25426", at = @At("TAIL"))
    private void grimdura$initExtraChest(CallbackInfo ci) {
        this.grimdura$searchField = null;
        if (!this.grimdura$isContainer()) return;
        ExtraChest extraChest = Modules.get() != null ? Modules.get().get(ExtraChest.class) : null;
        if (extraChest == null || !extraChest.isActive()) return;

        int topY = Math.max(2, this.field_2800 - 18);
        int curX = this.field_2776;

        if (extraChest.buttons.get()) {
            this.method_37063(class_4185.method_46430(class_2561.method_43470("Steal"), b -> extraChest.startAction(ExtraChest.Action.STEAL))
                .method_46434(curX, topY, 34, 15).method_46431());
            curX += 36;
            this.method_37063(class_4185.method_46430(class_2561.method_43470("Fill"), b -> extraChest.startAction(ExtraChest.Action.FILL))
                .method_46434(curX, topY, 28, 15).method_46431());
            curX += 30;
            this.method_37063(class_4185.method_46430(class_2561.method_43470("Drop"), b -> extraChest.startAction(ExtraChest.Action.DROP))
                .method_46434(curX, topY, 32, 15).method_46431());
            curX += 35;
        }

        if (extraChest.searchBar.get()) {
            int searchW = Math.max(60, this.field_2776 + this.field_2792 - curX);
            class_342 field = new class_342(this.field_22793, curX, topY, searchW, 15, class_2561.method_43470("Search"));
            field.method_47404(class_2561.method_43470("Search..."));
            field.method_1852(extraChest.getQuery());
            field.method_1863(extraChest::setQuery);
            this.grimdura$searchField = this.method_37063(field);
        }
    }

    @Inject(method = "method_25404", at = @At("HEAD"), cancellable = true)
    private void grimdura$searchKeyPressed(class_11908 input, CallbackInfoReturnable<Boolean> cir) {
        if (this.grimdura$searchField != null && this.grimdura$searchField.method_25370()) {
            if (input.comp_4795() == 256) {
                this.grimdura$searchField.method_25365(false);
                cir.setReturnValue(true);
                return;
            }
            if (this.grimdura$searchField.method_25404(input)) {
                cir.setReturnValue(true);
                return;
            }
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "method_2385", at = @At("TAIL"))
    private void grimdura$highlightSearchSlot(class_332 drawContext, class_1735 slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (!this.grimdura$isContainer()) return;
        ExtraChest extraChest = Modules.get() != null ? Modules.get().get(ExtraChest.class) : null;
        if (extraChest == null || !extraChest.isActive() || !extraChest.searchBar.get()) return;
        if (extraChest.getQuery().isBlank()) return;

        int sx = slot.field_7873;
        int sy = slot.field_7872;
        if (extraChest.matches(slot.method_7677())) {
            drawContext.method_25294(sx, sy, sx + 16, sy + 16, extraChest.highlightColor.get().getPacked());
        } else if (extraChest.dimNonMatching.get()) {
            drawContext.method_25294(sx, sy, sx + 16, sy + 16, 0x90000000);
        }
    }

    @Inject(method = "method_25419", at = @At("HEAD"))
    private void grimdura$onCloseExtraChest(CallbackInfo ci) {
        ExtraChest extraChest = Modules.get() != null ? Modules.get().get(ExtraChest.class) : null;
        if (extraChest != null) extraChest.onScreenClosed();
    }
}
