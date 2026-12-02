/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.sugar.Local
 *  com.llamalad7.mixinextras.sugar.ref.LocalIntRef
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  meteordevelopment.meteorclient.systems.modules.render.BetterTab
 *  net.minecraft.class_310
 *  net.minecraft.class_355
 *  net.minecraft.class_640
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.johnjewnior.tweaks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.johnjewnior.tweaks.modules.TabScroll;
import com.johnjewnior.tweaks.modules.TabSort;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.render.BetterTab;
import net.minecraft.class_310;
import net.minecraft.class_355;
import net.minecraft.class_640;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_355.class})
public abstract class PlayerListHudMixin {
    @Shadow
    @Final
    private static Comparator<class_640> field_2156;
    @Shadow
    @Final
    private class_310 field_2155;

    @Shadow
    protected abstract List<class_640> method_48213();

    @Inject(method={"method_48213"}, at={@At(value="RETURN")}, cancellable=true, order=2000)
    private void johnjewniortweaks$sortAndScroll(CallbackInfoReturnable<List<class_640>> callbackInfoReturnable) {
        boolean bl;
        Modules modules = Modules.get();
        if (modules == null || this.field_2155.field_1724 == null || this.field_2155.field_1724.field_3944 == null) {
            return;
        }
        TabSort tabSort = (TabSort)modules.get(TabSort.class);
        TabScroll tabScroll = (TabScroll)modules.get(TabScroll.class);
        boolean bl2 = tabSort != null && tabSort.isActive();
        boolean bl3 = bl = tabScroll != null && tabScroll.isActive();
        if (!bl2 && !bl) {
            return;
        }
        BetterTab betterTab = (BetterTab)modules.get(BetterTab.class);
        int n = betterTab != null && betterTab.isActive() ? (Integer)betterTab.tabSize.get() : 80;
        Comparator<class_640> comparator = bl2 ? TabSort::compare : field_2156;
        List<class_640> list = new ArrayList<>(this.field_2155.field_1724.field_3944.method_45732());
        list.sort(comparator);
        int n2 = bl ? tabScroll.offset(list.size(), n) : 0;
        List<class_640> visible = new ArrayList<>(list.subList(Math.min(n2, list.size()), Math.min(list.size(), n2 + n)));
        callbackInfoReturnable.setReturnValue(visible);
    }

    @Inject(method={"method_1919"}, at={@At(value="INVOKE", target="Ljava/lang/Math;min(II)I", shift=At.Shift.BEFORE)}, order=1100)
    private void johnjewniortweaks$keepBetterTabHeight(CallbackInfo callbackInfo, @Local(ordinal=5) LocalIntRef localIntRef, @Local(ordinal=6) LocalIntRef localIntRef2) {
        int n;
        Modules modules = Modules.get();
        if (modules == null) {
            return;
        }
        TabSort tabSort = (TabSort)modules.get(TabSort.class);
        TabScroll tabScroll = (TabScroll)modules.get(TabScroll.class);
        BetterTab betterTab = (BetterTab)modules.get(BetterTab.class);
        if (!(tabSort != null && tabSort.isActive() || tabScroll != null && tabScroll.isActive())) {
            return;
        }
        if (betterTab == null || !betterTab.isActive()) {
            return;
        }
        int n2 = n = this.method_48213().size();
        int n3 = 1;
        while (n2 > (Integer)betterTab.tabHeight.get()) {
            n2 = (n + ++n3 - 1) / n3;
        }
        localIntRef.set(n2);
        localIntRef2.set(n3);
    }
}

