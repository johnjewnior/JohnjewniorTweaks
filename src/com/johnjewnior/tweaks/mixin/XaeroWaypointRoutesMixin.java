/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.MeteorClient
 *  net.minecraft.class_437
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  xaero.map.gui.IRightClickableElement
 *  xaero.map.gui.dropdown.rightclick.RightClickOption
 *  xaero.map.mods.gui.Waypoint
 */
package com.johnjewnior.tweaks.mixin;

import com.johnjewnior.tweaks.navigation.MapRoutes;
import java.util.ArrayList;
import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.map.gui.IRightClickableElement;
import xaero.map.gui.dropdown.rightclick.RightClickOption;
import xaero.map.mods.gui.Waypoint;

@Pseudo
@Mixin(targets={"xaero.map.mods.gui.WaypointReader"}, remap=false)
public abstract class XaeroWaypointRoutesMixin {
    @Inject(method={"getRightClickOptions(Lxaero/map/mods/gui/Waypoint;Lxaero/map/gui/IRightClickableElement;)Ljava/util/ArrayList;"}, at={@At(value="RETURN")}, require=0)
    private void johnjewniortweaks$addRoutes(Waypoint waypoint, IRightClickableElement iRightClickableElement, CallbackInfoReturnable<ArrayList<RightClickOption>> callbackInfoReturnable) {
        class_437 class_4372;
        if (waypoint == null || !((class_4372 = MeteorClient.mc.field_1755) instanceof MapRoutes.DimensionView)) {
            return;
        }
        MapRoutes.DimensionView dimensionView = (MapRoutes.DimensionView)class_4372;
        MapRoutes.add((ArrayList)callbackInfoReturnable.getReturnValue(), iRightClickableElement, (int)Math.floor(waypoint.getRenderX() - 0.5), waypoint.getY(), (int)Math.floor(waypoint.getRenderZ() - 0.5), waypoint.isyIncluded(), dimensionView.johnjewniortweaks$viewDimension());
    }
}

