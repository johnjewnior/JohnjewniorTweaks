package com.johnjewnior.tweaks.modules;

import com.johnjewnior.tweaks.JohnjewniorTweaksAddon;
import meteordevelopment.meteorclient.events.meteor.MouseScrollEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;

public final class TabScroll extends Module {
    private final Setting<Integer> scrollSpeed;
    private int offset;

    public TabScroll() {
        super(JohnjewniorTweaksAddon.CATEGORY, "tab-scroll", "Scroll through every player in the Tab list.");
        this.scrollSpeed = this.settings.getDefaultGroup().add(new IntSetting.Builder()
            .name("scroll-speed")
            .description("Players scrolled per mouse-wheel step.")
            .defaultValue(1)
            .range(1, 20)
            .sliderRange(1, 5)
            .build());
    }

    @Override
    public void onDeactivate() {
        this.offset = 0;
    }

    @EventHandler
    public void onScroll(MouseScrollEvent event) {
        if (this.mc.field_1755 != null || this.mc.field_1690 == null || !this.mc.field_1690.field_1907.method_1436()) {
            return;
        }
        int delta = event.value > 0.0 ? -1 : (event.value < 0.0 ? 1 : 0);
        this.offset = Math.max(0, this.offset + delta * this.scrollSpeed.get());
        event.cancel();
    }

    @EventHandler
    public void onTick(TickEvent.Pre event) {
        if (this.mc.field_1690 == null || !this.mc.field_1690.field_1907.method_1436()) {
            this.offset = 0;
        }
    }

    public int offset(int totalPlayers, int tabSize) {
        this.offset = Math.clamp((long) this.offset, 0, Math.max(0, totalPlayers - tabSize));
        return this.offset;
    }
}
