/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1937
 *  net.minecraft.class_5321
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  xaero.map.gui.IRightClickableElement
 *  xaero.map.gui.dropdown.rightclick.RightClickOption
 */
package com.johnjewnior.tweaks.mixin;

import com.johnjewnior.tweaks.navigation.MapRoutes;
import java.util.ArrayList;
import net.minecraft.class_1937;
import net.minecraft.class_5321;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.map.gui.IRightClickableElement;
import xaero.map.gui.dropdown.rightclick.RightClickOption;

@Pseudo
@Mixin(targets={"xaero.map.gui.GuiMap"}, remap=false)
public abstract class XaeroMapRoutesMixin
implements MapRoutes.DimensionView {
    @Shadow
    private int rightClickX;
    @Shadow
    private int rightClickY;
    @Shadow
    private int rightClickZ;
    @Shadow
    private class_5321<class_1937> rightClickDim;
    @Shadow
    private class_5321<class_1937> lastViewedDimensionId;

    @Override
    public class_5321<class_1937> johnjewniortweaks$viewDimension() {
        return this.lastViewedDimensionId;
    }

    @Inject(method={"getRightClickOptions"}, at={@At(value="RETURN")}, require=0)
    private void johnjewniortweaks$addRoutes(CallbackInfoReturnable<ArrayList<RightClickOption>> callbackInfoReturnable) {
        MapRoutes.add((ArrayList)callbackInfoReturnable.getReturnValue(), (IRightClickableElement)this, this.rightClickX, this.rightClickY, this.rightClickZ, false, this.rightClickDim);
    }
}

