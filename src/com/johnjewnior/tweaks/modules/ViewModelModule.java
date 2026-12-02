package com.johnjewnior.tweaks.modules;

import com.johnjewnior.tweaks.JohnjewniorTweaksAddon;
import com.johnjewnior.tweaks.integration.RusherSupport;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.class_1306;
import net.minecraft.class_4587;
import org.joml.Quaternionf;

public final class ViewModelModule extends Module {
    public enum Filling { FLAT, GRADIENT }

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgShader = settings.createGroup("shader");
    private final SettingGroup sgLeft = settings.createGroup("left");
    private final SettingGroup sgLeftScale = settings.createGroup("left-scale");
    private final SettingGroup sgLeftRotate = settings.createGroup("left-rotate");
    private final SettingGroup sgLeftOffset = settings.createGroup("left-offset");
    private final SettingGroup sgRight = settings.createGroup("right");
    private final SettingGroup sgRightScale = settings.createGroup("right-scale");
    private final SettingGroup sgRightRotate = settings.createGroup("right-rotate");
    private final SettingGroup sgRightOffset = settings.createGroup("right-offset");

    public final Setting<Boolean> shader = bool(sgShader, "shader", "Enable the RusherHack item shader.", true, "shader");
    public final Setting<SettingColor> color = color("color", new SettingColor(255, 0, 0).rainbow(true), "shader/color");
    public final Setting<Boolean> rainbowGradient = bool(sgShader, "rainbowgradient", "Use a rainbow shader gradient.", true, "shader/rainbowgradient");
    public final Setting<Boolean> fill = bool(sgShader, "fill", "Fill the item shader.", false, "shader/fill");
    public final Setting<Filling> filling = enumSetting(sgShader, "filling", "Shader fill style.", Filling.FLAT, "shader/fill/filling");
    public final Setting<Integer> opacity = intSetting(sgShader, "opacity", "Shader fill opacity.", 80, 0, 255, "shader/fill/opacity");
    public final Setting<Boolean> outline = bool(sgShader, "outline", "Draw the item shader outline.", true, "shader/outline");
    public final Setting<Integer> width = intSetting(sgShader, "width", "Shader outline width.", 3, 1, 10, "shader/outline/width");
    public final Setting<Boolean> fade = bool(sgShader, "fade", "Fade the shader outline.", true, "shader/outline/fade");

    public final Setting<Double> fov = doubleSetting(sgGeneral, "fov", "First-person field of view.", 91.0, 30.0, 170.0, "fov");
    public final Setting<Boolean> hands = bool(sgGeneral, "hands", "Render empty player arms.", false, "hands");
    public final Setting<Boolean> sway = bool(sgGeneral, "sway", "Enable camera sway.", true, "sway");
    public final Setting<Boolean> shadow = bool(sgGeneral, "shadow", "Render item shadows.", true, "shadow");

    public final Setting<Boolean> left = bool(sgLeft, "left", "Transform the left hand.", true, "left");
    public final Setting<Boolean> leftScale = bool(sgLeftScale, "scale", "Scale the left hand.", true, "left/scale");
    public final Setting<Double> leftScaleX = doubleSetting(sgLeftScale, "x", "Left X scale.", 0.3, 0.0, 3.0, "left/scale/x");
    public final Setting<Double> leftScaleY = doubleSetting(sgLeftScale, "y", "Left Y scale.", 0.4, 0.0, 3.0, "left/scale/y");
    public final Setting<Double> leftScaleZ = doubleSetting(sgLeftScale, "z", "Left Z scale.", 0.3, 0.0, 3.0, "left/scale/z");
    public final Setting<Boolean> leftRotate = bool(sgLeftRotate, "rotate", "Rotate the left hand.", false, "left/rotate");
    public final Setting<Double> leftRotateX = doubleSetting(sgLeftRotate, "x", "Left X rotation.", 0.0, -180.0, 180.0, "left/rotate/x");
    public final Setting<Double> leftRotateY = doubleSetting(sgLeftRotate, "y", "Left Y rotation.", 0.0, -180.0, 180.0, "left/rotate/y");
    public final Setting<Double> leftRotateZ = doubleSetting(sgLeftRotate, "z", "Left Z rotation.", 0.0, -180.0, 180.0, "left/rotate/z");
    public final Setting<Boolean> leftOffset = bool(sgLeftOffset, "offset", "Offset the left hand.", true, "left/offset");
    public final Setting<Boolean> leftWhileEating = bool(sgLeftOffset, "whileeating", "Apply the left offset while eating.", false, "left/offset/whileeating");
    public final Setting<Double> leftX = doubleSetting(sgLeftOffset, "x", "Left X offset.", 0.0, -3.0, 3.0, "left/offset/x");
    public final Setting<Double> leftY = doubleSetting(sgLeftOffset, "y", "Left Y offset.", 0.3, -3.0, 3.0, "left/offset/y");
    public final Setting<Double> leftZ = doubleSetting(sgLeftOffset, "z", "Left Z offset.", 0.0, -3.0, 3.0, "left/offset/z");

    public final Setting<Boolean> right = bool(sgRight, "right", "Transform the right hand.", true, "right");
    public final Setting<Boolean> rightScale = bool(sgRightScale, "scale", "Scale the right hand.", true, "right/scale");
    public final Setting<Double> rightScaleX = doubleSetting(sgRightScale, "x", "Right X scale.", 0.3, 0.0, 3.0, "right/scale/x");
    public final Setting<Double> rightScaleY = doubleSetting(sgRightScale, "y", "Right Y scale.", 0.4, 0.0, 3.0, "right/scale/y");
    public final Setting<Double> rightScaleZ = doubleSetting(sgRightScale, "z", "Right Z scale.", 0.3, 0.0, 3.0, "right/scale/z");
    public final Setting<Boolean> rightRotate = bool(sgRightRotate, "rotate", "Rotate the right hand.", false, "right/rotate");
    public final Setting<Double> rightRotateX = doubleSetting(sgRightRotate, "x", "Right X rotation.", 0.0, -180.0, 180.0, "right/rotate/x");
    public final Setting<Double> rightRotateY = doubleSetting(sgRightRotate, "y", "Right Y rotation.", 0.0, -180.0, 180.0, "right/rotate/y");
    public final Setting<Double> rightRotateZ = doubleSetting(sgRightRotate, "z", "Right Z rotation.", 0.0, -180.0, 180.0, "right/rotate/z");
    public final Setting<Boolean> rightOffset = bool(sgRightOffset, "offset", "Offset the right hand.", true, "right/offset");
    public final Setting<Boolean> rightWhileEating = bool(sgRightOffset, "whileeating", "Apply the right offset while eating.", false, "right/offset/whileeating");
    public final Setting<Double> rightX = doubleSetting(sgRightOffset, "x", "Right X offset.", 0.0, -3.0, 3.0, "right/offset/x");
    public final Setting<Double> rightY = doubleSetting(sgRightOffset, "y", "Right Y offset.", 0.3, -3.0, 3.0, "right/offset/y");
    public final Setting<Double> rightZ = doubleSetting(sgRightOffset, "z", "Right Z offset.", 0.0, -3.0, 3.0, "right/offset/z");

    public ViewModelModule() {
        super(JohnjewniorTweaksAddon.CATEGORY, "viewmodel", "RusherHack-style first-person hand and item transformations.");
    }

    @Override public void onActivate() { RusherSupport.setToggled("ViewModel", true); }
    @Override public void onDeactivate() { RusherSupport.setToggled("ViewModel", false); }

    public static ViewModelModule get() { return Modules.get().get(ViewModelModule.class); }

    public static boolean fallbackActive() {
        ViewModelModule module = get();
        return module != null && module.isActive() && !RusherSupport.hasModule("ViewModel");
    }

    public void apply(class_4587 matrices, class_1306 arm, boolean eating) {
        boolean isLeft = arm == class_1306.field_6182;
        if (isLeft ? !left.get() : !right.get()) return;
        Setting<Boolean> offsetEnabled = isLeft ? leftOffset : rightOffset;
        Setting<Boolean> whileEating = isLeft ? leftWhileEating : rightWhileEating;
        if (offsetEnabled.get() && (!eating || whileEating.get())) {
            matrices.method_46416((isLeft ? leftX : rightX).get().floatValue(),
                (isLeft ? leftY : rightY).get().floatValue(), (isLeft ? leftZ : rightZ).get().floatValue());
        }
        if ((isLeft ? leftRotate : rightRotate).get()) {
            float x = (isLeft ? leftRotateX : rightRotateX).get().floatValue();
            float y = (isLeft ? leftRotateY : rightRotateY).get().floatValue();
            float z = (isLeft ? leftRotateZ : rightRotateZ).get().floatValue();
            matrices.method_22907(new Quaternionf().rotationXYZ((float) Math.toRadians(x), (float) Math.toRadians(y), (float) Math.toRadians(z)));
        }
        if ((isLeft ? leftScale : rightScale).get()) {
            matrices.method_22905((isLeft ? leftScaleX : rightScaleX).get().floatValue(),
                (isLeft ? leftScaleY : rightScaleY).get().floatValue(), (isLeft ? leftScaleZ : rightScaleZ).get().floatValue());
        }
    }

    private Setting<Boolean> bool(SettingGroup group, String name, String description, boolean value, String path) {
        return group.add(new BoolSetting.Builder().name(name).description(description).defaultValue(value)
            .onChanged(v -> RusherSupport.setSetting("ViewModel", path, v)).build());
    }

    private Setting<Double> doubleSetting(SettingGroup group, String name, String description, double value, double min, double max, String path) {
        return group.add(new DoubleSetting.Builder().name(name).description(description).defaultValue(value)
            .range(min, max).sliderRange(min, max).decimalPlaces(2)
            .onChanged(v -> RusherSupport.setSetting("ViewModel", path, v)).build());
    }

    private Setting<Integer> intSetting(SettingGroup group, String name, String description, int value, int min, int max, String path) {
        return group.add(new IntSetting.Builder().name(name).description(description).defaultValue(value)
            .range(min, max).sliderRange(min, max)
            .onChanged(v -> RusherSupport.setSetting("ViewModel", path, v)).build());
    }

    private <T extends Enum<T>> Setting<T> enumSetting(SettingGroup group, String name, String description, T value, String path) {
        return group.add(new EnumSetting.Builder<T>().name(name).description(description).defaultValue(value)
            .onChanged(v -> RusherSupport.setSetting("ViewModel", path, v.name())).build());
    }

    private Setting<SettingColor> color(String name, SettingColor value, String path) {
        return sgShader.add(new ColorSetting.Builder().name(name).description("Shader color.").defaultValue(value)
            .onChanged(v -> RusherSupport.setSetting("ViewModel", path, v.getPacked())).build());
    }
}
