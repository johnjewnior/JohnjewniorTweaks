package com.johnjewnior.tweaks.mixin;

import com.hunterbuddy.modules.KillAuraPlus;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.class_1303;
import net.minecraft.class_1799;
import net.minecraft.class_1893;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = KillAuraPlus.class, remap = false)
public abstract class KillAuraPlusScreenMixin extends Module {
    @Unique
    private Setting<Boolean> johnjewniortweaks$mendingHold;

    protected KillAuraPlusScreenMixin(Category category, String name, String description) {
        super(category, name, description);
    }

    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void johnjewniortweaks$addMendingSetting(CallbackInfo ci) {
        SettingGroup group = this.settings.createGroup("JohnjewniorTweaks");
        this.johnjewniortweaks$mendingHold = group.add(new BoolSetting.Builder()
            .name("mending-hold")
            .description("Hold the most damaged Mending item in your hotbar when XP orbs are nearby so AFK farming repairs your gear.")
            .defaultValue(true)
            .build());
    }

    @Inject(method = "runningReason", at = @At("RETURN"), cancellable = true, require = 0)
    private void johnjewniortweaks$allowInMenus(CallbackInfoReturnable<String> cir) {
        if ("screen".equals(cir.getReturnValue())) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "onTick", at = @At("TAIL"), require = 0)
    private void johnjewniortweaks$holdForMending(TickEvent.Pre event, CallbackInfo ci) {
        if (this.johnjewniortweaks$mendingHold == null || !this.johnjewniortweaks$mendingHold.get()) return;
        if (this.mc.field_1724 == null || this.mc.field_1687 == null || this.mc.field_1724.method_6115()) return;

        if (this.mc.field_1687.method_8390(class_1303.class, this.mc.field_1724.method_5829().method_1014(4.5), e -> true).isEmpty()) {
            return;
        }

        int bestSlot = -1;
        int mostDamage = 0;
        for (int slot = 0; slot < 9; slot++) {
            class_1799 stack = this.mc.field_1724.method_31548().method_5438(slot);
            if (stack.method_7960() || !stack.method_7963() || stack.method_7919() <= 0) continue;
            if (!Utils.hasEnchantment(stack, class_1893.field_9101)) continue;
            if (stack.method_7919() > mostDamage) {
                mostDamage = stack.method_7919();
                bestSlot = slot;
            }
        }
        if (bestSlot != -1) {
            InvUtils.swap(bestSlot, false);
        }
    }
}
