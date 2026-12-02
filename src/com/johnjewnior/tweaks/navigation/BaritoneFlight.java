/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  baritone.api.BaritoneAPI
 *  baritone.api.IBaritone
 *  baritone.api.Settings
 *  baritone.api.process.IElytraProcess
 *  meteordevelopment.meteorclient.MeteorClient
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2338
 */
package com.johnjewnior.tweaks.navigation;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.process.IElytraProcess;
import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;

final class BaritoneFlight {
    private final IBaritone bot = BaritoneAPI.getProvider().getPrimaryBaritone();
    private final IElytraProcess process = this.bot.getElytraProcess();
    private class_2338 ownedDestination;

    BaritoneFlight() {
    }

    void checkEquipment() {
        if (!this.process.isLoaded()) {
            throw new IllegalStateException("Baritone's Elytra process is unavailable on this installation.");
        }
        Settings settings = BaritoneAPI.getSettings();
        if (!((Boolean)settings.elytraTermsAccepted.value).booleanValue()) {
            throw new IllegalStateException("Accept Baritone's Elytra terms using its own command first.");
        }
        if (!MeteorClient.mc.field_1724.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833)) {
            throw new IllegalStateException("Equip an elytra first.");
        }
        int n = BaritoneFlight.rocketCount(MeteorClient.mc.field_1724.method_6079());
        for (int i = 0; i < 36; ++i) {
            n += BaritoneFlight.rocketCount(MeteorClient.mc.field_1724.method_31548().method_5438(i));
        }
        if (n <= (Integer)settings.elytraMinFireworksBeforeLanding.value) {
            throw new IllegalStateException("You need more fireworks than Baritone's configured landing reserve.");
        }
    }

    private static int rocketCount(class_1799 class_17992) {
        return class_17992.method_31574(class_1802.field_8639) ? class_17992.method_7947() : 0;
    }

    void checkIdle() {
        if (this.process.isActive() || this.bot.getPathingBehavior().isPathing()) {
            throw new IllegalStateException("Baritone is already controlling another route.");
        }
    }

    void start(class_2338 class_23382) {
        this.ownedDestination = class_23382;
        this.process.pathTo(class_23382);
    }

    boolean isFlying() {
        return this.ownedDestination != null && this.process.isActive() && this.ownedDestination.equals((Object)this.process.currentDestination());
    }

    void stop() {
        if (this.isFlying()) {
            this.process.onLostControl();
        }
        this.ownedDestination = null;
    }
}

