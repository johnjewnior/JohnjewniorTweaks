package com.johnjewnior.tweaks.navigation;

import com.hunterbuddy.modules.ElytraAutoFly;
import com.hunterbuddy.modules.ElytraBounce;
import com.hunterbuddy.modules.Fly300km;
import com.hunterbuddy.modules.RocketFly;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.movement.AutoWalk;
import meteordevelopment.meteorclient.systems.modules.movement.elytrafly.ElytraFly;
import meteordevelopment.meteorclient.systems.modules.player.Rotation;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1268;
import net.minecraft.class_1802;
import net.minecraft.class_2338;

public final class ElytraPath extends RouteModule {
    private final Setting<Boolean> silentRockets;
    private final Setting<Integer> rocketDelay;
    private BaritoneFlight flight;
    private int graceTicks;
    private int rocketCooldown;

    public ElytraPath() {
        super("elytra-path", "Fly queued destinations using HunterBuddy Baritone Elytra and silent-swap fireworks.", 3.0, 16.0);
        this.silentRockets = this.settings.getDefaultGroup().add(new BoolSetting.Builder()
            .name("silent-rockets")
            .description("Use firework rockets with silent hotbar swap (like MiddleClickExtra).")
            .defaultValue(true)
            .build());
        this.rocketDelay = this.settings.getDefaultGroup().add(new IntSetting.Builder()
            .name("rocket-delay")
            .description("Ticks between silent-swap firework boosts while gliding.")
            .defaultValue(30)
            .range(5, 100)
            .sliderRange(10, 60)
            .visible(this.silentRockets::get)
            .build());
    }

    @Override
    protected RouteModule.Stop createStop(int x, int y, int z, boolean hasY) {
        int targetY = this.currentY.get() || !hasY ? (int) Math.floor(this.mc.field_1724.method_23318()) : y;
        return new RouteModule.Stop(new class_2338(x, targetY, z), true);
    }

    @Override
    protected boolean startWhenQueued() {
        return false;
    }

    @Override
    protected void prepareRoute() {
        FabricLoader fabricLoader = FabricLoader.getInstance();
        if (!fabricLoader.isModLoaded("baritone-meteor") && !fabricLoader.isModLoaded("baritone")) {
            throw new IllegalStateException("Elytra Path needs HunterBuddy Baritone for Fabric 1.21.11.");
        }
        BaritoneFlight baritoneFlight = new BaritoneFlight();
        baritoneFlight.checkEquipment();
        baritoneFlight.checkIdle();
        this.flight = baritoneFlight;
        this.rocketCooldown = 0;
        ElytraPath.suspendOtherControllers();
    }

    private static void suspendOtherControllers() {
        Modules modules = Modules.get();
        BounceHere bounceHere = modules.get(BounceHere.class);
        if (bounceHere != null) bounceHere.cancel();
        ElytraPath.disable(modules, ElytraFly.class);
        ElytraPath.disable(modules, AutoWalk.class);
        ElytraPath.disable(modules, Rotation.class);
        ElytraPath.disable(modules, ElytraBounce.class);
        ElytraPath.disable(modules, RocketFly.class);
        ElytraPath.disable(modules, ElytraAutoFly.class);
        ElytraPath.disable(modules, Fly300km.class);
    }

    @Override
    protected void startLeg() {
        this.flight.checkEquipment();
        this.flight.checkIdle();
        ElytraPath.suspendOtherControllers();
        this.flight.start(this.stop.position());
        this.graceTicks = 20;
        this.rocketCooldown = 0;
    }

    @Override
    protected void tickLeg() {
        if (this.graceTicks > 0) {
            --this.graceTicks;
        } else if (!this.flight.isFlying()) {
            this.pause("Baritone stopped before arrival.");
            return;
        }

        if (this.silentRockets.get() && this.mc.field_1724 != null && this.mc.field_1761 != null && this.mc.field_1724.method_6128()) {
            if (this.rocketCooldown > 0) {
                --this.rocketCooldown;
            } else {
                FindItemResult rocket = InvUtils.findInHotbar(class_1802.field_8639);
                if (rocket.found()) {
                    if (rocket.isOffhand()) {
                        this.mc.field_1761.method_2919(this.mc.field_1724, class_1268.field_5810);
                    } else {
                        InvUtils.swap(rocket.slot(), true);
                        this.mc.field_1761.method_2919(this.mc.field_1724, class_1268.field_5808);
                        InvUtils.swapBack();
                    }
                    this.rocketCooldown = this.rocketDelay.get();
                }
            }
        }
    }

    @Override
    protected void stopLeg() {
        if (this.flight != null) {
            this.flight.stop();
        }
    }

    @Override
    protected void releaseRoute() {
        this.flight = null;
        this.rocketCooldown = 0;
    }

    private static void disable(Modules modules, Class<? extends Module> clazz) {
        Module module = modules.get(clazz);
        if (module != null) {
            module.disable();
        }
    }
}
