package com.johnjewnior.tweaks.navigation;

import com.hunterbuddy.modules.ElytraBounce;
import java.lang.reflect.Field;
import meteordevelopment.meteorclient.events.entity.player.PlayerMoveEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.movement.AutoWalk;
import meteordevelopment.meteorclient.systems.modules.movement.elytrafly.ElytraFly;
import meteordevelopment.meteorclient.systems.modules.player.Rotation;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.class_2338;
import net.minecraft.class_243;

public final class BounceHere extends RouteModule {
    private final Setting<Boolean> customY;
    private final Setting<Integer> y;
    private final Setting<Boolean> stopModules;
    private ElytraBounce flight;
    private Rotation rotation;
    private Setting<Boolean> bounceSetting;
    private Setting<Boolean> lockYawSetting;
    private Setting<Boolean> useCustomYawSetting;
    private Setting<Double> flightYawSetting;
    private Setting<Rotation.LockMode> rotationYawLockSetting;
    private Setting<Double> rotationYawSetting;
    private boolean previousBounce;
    private boolean previousLockYaw;
    private boolean previousUseCustomYaw;
    private double previousFlightYaw;
    private Rotation.LockMode previousRotationYawLock;
    private double previousRotationYaw;
    private boolean rotationWasActive;
    private boolean flying;

    public BounceHere() {
        super("autopilot", "Steer HunterBuddy ElytraBounce to queued destinations with Meteor Rotation.", 1.0, 5.0);
        this.customY = this.settings.getDefaultGroup().add(new BoolSetting.Builder()
            .name("custom-y")
            .description("Require a configured altitude for arrival.")
            .defaultValue(false)
            .visible(() -> !this.currentY.get())
            .build());
        this.y = this.settings.getDefaultGroup().add(new IntSetting.Builder()
            .name("y")
            .description("Altitude for new destinations when Custom Y is on.")
            .defaultValue(120)
            .range(-2048, 2048)
            .sliderRange(-64, 319)
            .visible(() -> !this.currentY.get() && this.customY.get())
            .build());
        this.stopModules = this.settings.getDefaultGroup().add(new BoolSetting.Builder()
            .name("stop-modules")
            .description("Turn off HunterBuddy ElytraBounce when the route ends.")
            .defaultValue(true)
            .build());
    }

    @Override
    protected RouteModule.Stop createStop(int x, int y, int z, boolean hasY) {
        boolean useCustomY = !this.currentY.get() && this.customY.get();
        return new RouteModule.Stop(new class_2338(x, useCustomY ? this.y.get() : y, z), !this.currentY.get() && (useCustomY || hasY));
    }

    @Override
    protected boolean startWhenQueued() {
        return true;
    }

    @Override
    protected void prepareRoute() {
        Modules modules = Modules.get();
        ElytraPath elytraPath = modules.get(ElytraPath.class);
        if (elytraPath != null) elytraPath.cancel();
        BounceHere.disable(modules, ElytraFly.class);
        BounceHere.disable(modules, AutoWalk.class);
        this.flight = modules.get(ElytraBounce.class);
        this.rotation = modules.get(Rotation.class);
        if (this.flight == null || this.rotation == null) {
            throw new IllegalStateException("AutoPilot needs HunterBuddy ElytraBounce and Meteor Rotation.");
        }
        this.bounceSetting = BounceHere.setting(this.flight, "bounce");
        this.lockYawSetting = BounceHere.setting(this.flight, "lockYaw");
        this.useCustomYawSetting = BounceHere.setting(this.flight, "useCustomYaw");
        this.flightYawSetting = BounceHere.setting(this.flight, "yaw");
        this.rotationYawLockSetting = BounceHere.setting(this.rotation, "yawLockMode");
        this.rotationYawSetting = BounceHere.setting(this.rotation, "yawAngle");
        this.previousBounce = this.bounceSetting.get();
        this.previousLockYaw = this.lockYawSetting.get();
        this.previousUseCustomYaw = this.useCustomYawSetting.get();
        this.previousFlightYaw = this.flightYawSetting.get();
        this.previousRotationYawLock = this.rotationYawLockSetting.get();
        this.previousRotationYaw = this.rotationYawSetting.get();
        this.rotationWasActive = this.rotation.isActive();
    }

    @Override
    protected void startLeg() {
        this.bounceSetting.set(true);
        this.lockYawSetting.set(false);
        this.useCustomYawSetting.set(true);
        this.rotationYawLockSetting.set(Rotation.LockMode.Simple);
        this.steer();
        if (!this.rotation.isActive()) {
            this.rotation.enable();
        }
        if (!this.flight.isActive()) {
            this.flight.enable();
        }
        this.flying = true;
    }

    @Override
    protected void tickLeg() {
        if (!this.flying) {
            this.startLeg();
        } else if (!this.flight.isActive()) {
            this.pause("HunterBuddy ElytraBounce was stopped.");
        } else if (!this.rotation.isActive()) {
            this.pause("Meteor Rotation was stopped.");
        } else if (this.mc.field_1755 == null) {
            this.steer();
        }
    }

    private void steer() {
        double dx = this.targetX() - this.mc.field_1724.method_23317();
        double dz = this.targetZ() - this.mc.field_1724.method_23321();
        double yaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
        this.flightYawSetting.set(yaw);
        this.rotationYawSetting.set(yaw);
        this.mc.field_1724.method_36456((float) yaw);
    }

    @EventHandler(priority = -100)
    public void onMove(PlayerMoveEvent event) {
        if (!this.flying || this.paused || this.stop == null || this.mc.field_1724 == null || this.mc.field_1755 != null) {
            return;
        }
        double dist = Math.hypot(this.targetX() - this.mc.field_1724.method_23317(), this.targetZ() - this.mc.field_1724.method_23321());
        if (dist >= 12.0) {
            return;
        }
        class_243 movement = event.movement;
        double speed = Math.hypot(movement.field_1352, movement.field_1350);
        double maxSpeed = Math.max(0.05, dist * 0.25);
        if (speed > maxSpeed) {
            double scale = maxSpeed / speed;
            event.movement = new class_243(movement.field_1352 * scale, movement.field_1351, movement.field_1350 * scale);
        }
    }

    @Override
    protected void stopLeg() {}

    @Override
    protected void releaseRoute() {
        if (this.flight == null) {
            return;
        }
        if (this.stopModules.get()) {
            this.flight.disable();
        }
        if (!this.rotationWasActive) {
            this.rotation.disable();
        }
        this.bounceSetting.set(this.previousBounce);
        this.lockYawSetting.set(this.previousLockYaw);
        this.useCustomYawSetting.set(this.previousUseCustomYaw);
        this.flightYawSetting.set(this.previousFlightYaw);
        this.rotationYawLockSetting.set(this.previousRotationYawLock);
        this.rotationYawSetting.set(this.previousRotationYaw);
        this.flight = null;
        this.rotation = null;
        this.flying = false;
    }

    private static void disable(Modules modules, Class<? extends Module> clazz) {
        Module module = modules.get(clazz);
        if (module != null) {
            module.disable();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> Setting<T> setting(Object object, String name) {
        try {
            Field field = object.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return (Setting<T>) field.get(object);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing setting " + object.getClass().getSimpleName() + "." + name, e);
        }
    }
}
