/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_2940
 *  net.minecraft.class_4050
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package com.johnjewnior.tweaks.mixin.accessor;

import net.minecraft.class_1297;
import net.minecraft.class_2940;
import net.minecraft.class_4050;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_1297.class})
public interface EntityTrackedDataAccessor {
    @Accessor(value="field_5990")
    public static class_2940<Byte> sharedFlags() {
        throw new AssertionError();
    }

    @Accessor(value="field_18064")
    public static class_2940<class_4050> pose() {
        throw new AssertionError();
    }
}

