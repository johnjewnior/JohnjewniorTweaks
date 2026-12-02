/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.class_2338
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package com.johnjewnior.tweaks.navigation;

import com.johnjewnior.tweaks.JohnjewniorTweaksAddon;
import java.util.ArrayDeque;
import java.util.Deque;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.class_2338;
import net.minecraft.class_638;
import net.minecraft.class_746;

public abstract class RouteModule
extends Module {
    private static final int CAPACITY = 128;
    protected final Setting<Boolean> currentY;
    private final Setting<Double> tolerance;
    private final Deque<Stop> queue;
    private class_638 world;
    private class_746 player;
    private boolean preserveQueue;
    protected Stop stop;
    protected boolean paused;

    protected RouteModule(String string, String string2, double d, double d2) {
        super(JohnjewniorTweaksAddon.CATEGORY, string, string2);
        this.currentY = this.settings.getDefaultGroup().add(new BoolSetting.Builder().name("current-y").description("Use your current altitude for new destinations.").defaultValue(true).build());
        this.queue = new ArrayDeque<Stop>();
        this.runInMainMenu = true;
        this.tolerance = this.settings.getDefaultGroup().add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("arrival-tolerance")).description("Distance from the destination that counts as arrival, in blocks.")).defaultValue(d).range(0.5, d2).sliderRange(0.5, d2).build());
    }

    public final boolean go(int n, int n2, int n3, boolean bl, boolean bl2) {
        if (this.mc.field_1724 == null || this.mc.field_1687 == null) {
            this.warning("Join a world before adding a destination.", new Object[0]);
            return false;
        }
        if (!bl2 || !this.sameWorld()) {
            this.cancel();
        }
        if (this.size() >= 128) {
            this.warning("Queue full (%d destinations).", new Object[]{128});
            return false;
        }
        this.world = this.mc.field_1687;
        this.player = this.mc.field_1724;
        this.queue.addLast(this.createStop(n, n2, n3, bl));
        if (!bl2 || this.startWhenQueued()) {
            this.enable();
        } else {
            this.info("Destination queued (%d remaining).", new Object[]{this.size()});
        }
        return true;
    }

    private boolean sameWorld() {
        return this.world != null && this.world == this.mc.field_1687 && this.player == this.mc.field_1724;
    }

    public final int size() {
        return this.sameWorld() ? this.queue.size() + (this.stop == null ? 0 : 1) : 0;
    }

    public final void start() {
        if (this.isActive()) {
            return;
        }
        this.enable();
    }

    public final void skip() {
        if (this.isActive() && this.stop != null && this.sameWorld()) {
            this.advance();
        }
    }

    public final void cancel() {
        if (this.isActive()) {
            this.disable();
        } else {
            this.clear();
        }
    }

    public final void resume() {
        if (this.paused && this.sameWorld()) {
            this.beginCurrentStop();
        }
    }

    public final void onActivate() {
        if (!this.sameWorld() || this.queue.isEmpty()) {
            if (this.mc.field_1724 != null) {
                this.warning("Choose a destination on Xaero's map or use the route command.", new Object[0]);
            }
            this.disable();
            return;
        }
        try {
            this.prepareRoute();
        }
        catch (LinkageError | RuntimeException throwable) {
            this.warning("%s", new Object[]{RouteModule.reason(throwable)});
            this.preserveQueue = true;
            this.disable();
            return;
        }
        this.advance();
    }

    public final void onDeactivate() {
        try {
            this.stopLeg();
            this.releaseRoute();
        }
        finally {
            this.stop = null;
            this.paused = false;
            if (!this.preserveQueue) {
                this.clear();
            }
            this.preserveQueue = false;
        }
    }

    private void clear() {
        this.queue.clear();
        this.world = null;
        this.player = null;
    }

    private void advance() {
        this.stopLeg();
        this.stop = this.queue.pollFirst();
        if (this.stop == null) {
            this.info("Route complete.", new Object[0]);
            this.disable();
        } else if (!this.arrived()) {
            this.beginCurrentStop();
        }
    }

    private void beginCurrentStop() {
        try {
            this.paused = false;
            this.startLeg();
        }
        catch (LinkageError | RuntimeException throwable) {
            this.pause(RouteModule.reason(throwable));
        }
    }

    protected final void pause(String string) {
        this.stopLeg();
        this.paused = true;
        this.warning("%s The route is paused. Use Resume or Skip to continue.", new Object[]{string});
    }

    private static String reason(Throwable throwable) {
        return throwable.getMessage() == null ? throwable.getClass().getSimpleName() : throwable.getMessage();
    }

    @EventHandler(priority=100)
    private void onRouteTick(TickEvent.Pre pre) {
        if (!this.sameWorld()) {
            this.cancel();
        } else if (this.stop != null && this.arrived()) {
            this.advance();
        } else if (this.stop != null && !this.paused) {
            this.tickLeg();
        }
    }

    private boolean arrived() {
        double d;
        double d2;
        class_2338 class_23382 = this.stop.position();
        double d3 = this.targetX() - this.player.method_23317();
        return d3 * d3 + (d2 = this.targetZ() - this.player.method_23321()) * d2 <= (d = ((Double)this.tolerance.get()).doubleValue()) * d && (!this.stop.checkY() || Math.abs(this.player.method_23318() - (double)class_23382.method_10264()) <= d);
    }

    protected final double targetX() {
        return (double)this.stop.position().method_10263() + 0.5;
    }

    protected final double targetZ() {
        return (double)this.stop.position().method_10260() + 0.5;
    }

    public final String getInfoString() {
        return this.size() == 0 ? null : (this.paused ? "Paused " : "") + this.size() + " stops";
    }

    protected abstract Stop createStop(int var1, int var2, int var3, boolean var4);

    protected abstract boolean startWhenQueued();

    protected abstract void prepareRoute();

    protected abstract void startLeg();

    protected abstract void tickLeg();

    protected abstract void stopLeg();

    protected abstract void releaseRoute();

    protected record Stop(class_2338 position, boolean checkY) {
    }
}

