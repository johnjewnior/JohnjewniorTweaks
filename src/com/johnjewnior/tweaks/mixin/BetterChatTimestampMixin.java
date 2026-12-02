package com.johnjewnior.tweaks.mixin;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import meteordevelopment.meteorclient.events.game.ReceiveMessageEvent;
import meteordevelopment.meteorclient.mixininterface.IChatHudLine;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.misc.BetterChat;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_5250;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {BetterChat.class}, remap = false)
public abstract class BetterChatTimestampMixin extends Module {
    @Unique
    private static final Pattern TIMESTAMP = Pattern.compile("^<\\d{1,2}:\\d{1,2}(?::\\d{1,2})?> ");
    @Shadow @Final private Setting<Boolean> timestamps;
    @Shadow @Final private Setting<Boolean> playerHeads;
    @Unique private Setting<Boolean> johnjewniortweaks$headAtStart;
    @Unique private Setting<Integer> johnjewniortweaks$headSpaces;
    @Unique private Setting<Integer> johnjewniortweaks$headXOffset;
    @Unique private boolean johnjewniortweaks$headOffset;

    protected BetterChatTimestampMixin(Category category, String name, String description) {
        super(category, name, description);
    }

    @Inject(method = {"<init>"}, at = {@At(value = "RETURN")})
    private void johnjewniortweaks$addHeadPositionSetting(CallbackInfo ci) {
        SettingGroup group = this.settings.createGroup("JohnjewniorTweaks");
        this.johnjewniortweaks$headAtStart = group.add(new BoolSetting.Builder()
            .name("head-at-start")
            .description("Place the player head at the very beginning of the chat line (before the timestamp).")
            .defaultValue(true)
            .visible(() -> this.timestamps.get() && this.playerHeads.get())
            .build());
        this.johnjewniortweaks$headSpaces = group.add(new IntSetting.Builder()
            .name("head-spaces")
            .description("Number of spaces inserted after the timestamp to make room for the player head.")
            .defaultValue(5)
            .range(2, 10)
            .sliderRange(2, 10)
            .visible(() -> this.timestamps.get() && this.playerHeads.get() && !this.johnjewniortweaks$headAtStart.get())
            .build());
        this.johnjewniortweaks$headXOffset = group.add(new IntSetting.Builder()
            .name("head-x-offset")
            .description("Horizontal pixel adjustment for the player head after the timestamp.")
            .defaultValue(-2)
            .range(-16, 16)
            .sliderRange(-10, 10)
            .visible(() -> this.timestamps.get() && this.playerHeads.get() && !this.johnjewniortweaks$headAtStart.get())
            .build());
    }

    @Inject(method = {"onMessageReceive"}, at = {@At(value = "RETURN")})
    private void johnjewniortweaks$makeRoomForHeadAfterTimestamp(ReceiveMessageEvent event, CallbackInfo ci) {
        if (!this.timestamps.get() || !this.playerHeads.get()) return;
        if (this.johnjewniortweaks$headAtStart != null && this.johnjewniortweaks$headAtStart.get()) return;
        class_2561 message = event.getMessage();
        List<class_2561> siblings = message.method_10855();
        if (siblings.size() < 2 || !TIMESTAMP.matcher(siblings.getFirst().getString()).find()) return;
        int spaces = this.johnjewniortweaks$headSpaces != null ? this.johnjewniortweaks$headSpaces.get() : 5;
        class_5250 rebuilt = message.method_27662();
        rebuilt.method_10852(siblings.getFirst());
        rebuilt.method_10852(class_2561.method_43470(" ".repeat(spaces)).method_27692(class_124.field_1080));
        for (int i = 1; i < siblings.size(); i++) {
            rebuilt.method_10852(siblings.get(i));
        }
        event.setMessage(rebuilt);
    }

    @ModifyVariable(method = {"getSender"}, at = @At(value = "HEAD"), argsOnly = true)
    private String johnjewniortweaks$removeTimestampForSenderLookup(String text) {
        return TIMESTAMP.matcher(text).replaceFirst("").stripLeading();
    }

    @Inject(method = {"drawTexture"}, at = {@At(value = "HEAD")})
    private void johnjewniortweaks$moveHeadAfterTimestamp(class_332 drawContext, IChatHudLine line, int x, int y, CallbackInfo ci) {
        if (this.johnjewniortweaks$headAtStart != null && this.johnjewniortweaks$headAtStart.get()) return;
        Matcher matcher = TIMESTAMP.matcher(line.meteor$getText().trim());
        if (!matcher.find()) return;
        int tsWidth = class_310.method_1551().field_1772.method_1727(matcher.group());
        int offset = this.johnjewniortweaks$headXOffset != null ? this.johnjewniortweaks$headXOffset.get() : -2;
        drawContext.method_51448().pushMatrix();
        drawContext.method_51448().translate((float) Math.max(0, tsWidth + offset), 0.0f);
        this.johnjewniortweaks$headOffset = true;
    }

    @Inject(method = {"drawTexture"}, at = {@At(value = "RETURN")})
    private void johnjewniortweaks$restoreHeadPosition(class_332 drawContext, IChatHudLine line, int x, int y, CallbackInfo ci) {
        if (!this.johnjewniortweaks$headOffset) return;
        drawContext.method_51448().popMatrix();
        this.johnjewniortweaks$headOffset = false;
    }
}
