/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_1671
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package com.johnjewnior.tweaks.mixin.accessor;

import net.minecraft.class_1309;
import net.minecraft.class_1671;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_1671.class})
public interface FireworkRocketEntityAccessor {
    @Accessor(value="field_7616")
    public class_1309 getAttachedToEntity();

    @Accessor(value="field_7613")
    public int getLife();

    @Accessor(value="field_7612")
    public int getLifeTime();
}

