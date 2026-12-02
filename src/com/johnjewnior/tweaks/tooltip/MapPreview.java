/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.MeteorClient
 *  meteordevelopment.meteorclient.utils.tooltip.MeteorTooltipData
 *  net.minecraft.class_10090
 *  net.minecraft.class_1806
 *  net.minecraft.class_1937
 *  net.minecraft.class_22
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_5684
 *  net.minecraft.class_9209
 *  org.joml.Matrix3x2fStack
 */
package com.johnjewnior.tweaks.tooltip;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.utils.tooltip.MeteorTooltipData;
import net.minecraft.class_10090;
import net.minecraft.class_1806;
import net.minecraft.class_1937;
import net.minecraft.class_22;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5684;
import net.minecraft.class_9209;
import org.joml.Matrix3x2fStack;

public record MapPreview(class_9209 id, int size) implements MeteorTooltipData,
class_5684
{
    public class_5684 getComponent() {
        return this;
    }

    public int method_32661(class_327 class_3272) {
        return this.size + 2;
    }

    public int method_32664(class_327 class_3272) {
        return this.size + 2;
    }

    public void method_32666(class_327 class_3272, int n, int n2, int n3, int n4, class_332 class_3322) {
        this.draw(class_3322, n, n2, this.size);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean draw(class_332 class_3322, int n, int n2, int n3) {
        if (MeteorClient.mc.field_1687 == null) {
            return false;
        }
        class_22 class_222 = class_1806.method_7997((class_9209)this.id, (class_1937)MeteorClient.mc.field_1687);
        if (class_222 == null) {
            return false;
        }
        class_10090 class_100902 = new class_10090();
        MeteorClient.mc.method_61965().method_62230(this.id, class_222, class_100902);
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        matrix3x2fStack.pushMatrix();
        try {
            matrix3x2fStack.translate((float)n, (float)n2);
            matrix3x2fStack.scale((float)n3 / 128.0f);
            class_3322.method_70857(class_100902);
        }
        finally {
            matrix3x2fStack.popMatrix();
        }
        return true;
    }
}

