package com.johnjewnior.tweaks.modules;

import com.johnjewnior.tweaks.JohnjewniorTweaksAddon;
import com.johnjewnior.tweaks.integration.RusherSupport;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.class_1268;

public final class SwingModule extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgNoSwing = settings.createGroup("noswing");

    public final Setting<Double> speed = sgGeneral.add(new DoubleSetting.Builder()
        .name("speed").description("Swing animation speed multiplier.").defaultValue(1.1)
        .range(0.1, 10.0).sliderRange(0.1, 3.0).decimalPlaces(2)
        .onChanged(value -> RusherSupport.setSetting("Swing", "speed", value)).build());

    public final Setting<Boolean> noSwing = sgNoSwing.add(new BoolSetting.Builder()
        .name("noswing").description("Suppress swing animations.").defaultValue(true)
        .onChanged(value -> RusherSupport.setSetting("Swing", "noswing", value)).build());

    public final Setting<Boolean> clientSide = sgNoSwing.add(new BoolSetting.Builder()
        .name("clientside").description("Only suppress the client-side animation.").defaultValue(false)
        .visible(noSwing::get)
        .onChanged(value -> RusherSupport.setSetting("Swing", "noswing/clientside", value)).build());

    public final Setting<Boolean> strict = sgNoSwing.add(new BoolSetting.Builder()
        .name("strict").description("Use strict no-swing behavior.").defaultValue(true)
        .visible(noSwing::get)
        .onChanged(value -> RusherSupport.setSetting("Swing", "noswing/strict", value)).build());

    public final Setting<Boolean> offhand = sgGeneral.add(new BoolSetting.Builder()
        .name("offhand").description("Apply no-swing to the offhand.").defaultValue(false)
        .onChanged(value -> RusherSupport.setSetting("Swing", "offhand", value)).build());

    public SwingModule() {
        super(JohnjewniorTweaksAddon.CATEGORY, "swing", "RusherHack-style swing speed and no-swing controls.");
    }

    @Override public void onActivate() { RusherSupport.setToggled("Swing", true); }
    @Override public void onDeactivate() { RusherSupport.setToggled("Swing", false); }

    public static SwingModule get() {
        return Modules.get().get(SwingModule.class);
    }

    public static boolean fallbackActive() {
        SwingModule module = get();
        return module != null && module.isActive() && !RusherSupport.hasModule("Swing");
    }

    public boolean suppresses(class_1268 hand) {
        return noSwing.get() && (hand == class_1268.field_5808 || offhand.get());
    }
}
