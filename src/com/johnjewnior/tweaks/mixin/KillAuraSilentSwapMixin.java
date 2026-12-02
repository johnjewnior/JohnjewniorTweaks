package com.johnjewnior.tweaks.mixin;

import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.combat.KillAura;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.class_1297;
import net.minecraft.class_1799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KillAura.class, remap = false)
public abstract class KillAuraSilentSwapMixin extends Module {
    @Shadow protected abstract boolean acceptableWeapon(class_1799 stack);

    @Unique private Setting<Boolean> grimdura$silentSwap;
    @Unique private int grimdura$pendingSlot = -1;
    @Unique private boolean grimdura$didSilentSwap;

    protected KillAuraSilentSwapMixin(Category category, String name, String description) {
        super(category, name, description);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void grimdura$addSilentSwapSetting(CallbackInfo ci) {
        SettingGroup group = this.settings.createGroup("JohnjewniorTweaks");
        this.grimdura$silentSwap = group.add(new BoolSetting.Builder()
            .name("silent-swap")
            .description("Silently swap to your weapon only on the attack tick and swap back immediately (requires Auto Switch).")
            .defaultValue(false)
            .build());
    }

    @Redirect(method = "onTick", at = @At(value = "INVOKE", target = "Lmeteordevelopment/meteorclient/utils/player/InvUtils;swap(IZ)Z"))
    private boolean grimdura$deferSwapToAttack(int slot, boolean swapBack) {
        if (this.grimdura$silentSwap != null && this.grimdura$silentSwap.get()) {
            this.grimdura$pendingSlot = slot;
            return true;
        }
        this.grimdura$pendingSlot = -1;
        return InvUtils.swap(slot, swapBack);
    }

    @Redirect(method = "onTick", at = @At(value = "INVOKE", target = "Lmeteordevelopment/meteorclient/systems/modules/combat/KillAura;acceptableWeapon(Lnet/minecraft/class_1799;)Z"))
    private boolean grimdura$checkPendingWeapon(KillAura self, class_1799 mainHand) {
        if (this.grimdura$silentSwap != null && this.grimdura$silentSwap.get() && this.grimdura$pendingSlot >= 0 && this.mc.field_1724 != null) {
            return this.acceptableWeapon(this.mc.field_1724.method_31548().method_5438(this.grimdura$pendingSlot));
        }
        return this.acceptableWeapon(mainHand);
    }

    @Inject(method = "attack", at = @At("HEAD"))
    private void grimdura$silentSwapBeforeHit(class_1297 target, CallbackInfo ci) {
        this.grimdura$didSilentSwap = false;
        if (this.grimdura$silentSwap == null || !this.grimdura$silentSwap.get()) return;
        if (this.grimdura$pendingSlot < 0 || this.mc.field_1724 == null) return;
        if (this.grimdura$pendingSlot != this.mc.field_1724.method_31548().method_67532()) {
            InvUtils.swap(this.grimdura$pendingSlot, true);
            this.grimdura$didSilentSwap = true;
        }
    }

    @Inject(method = "attack", at = @At("RETURN"))
    private void grimdura$silentSwapAfterHit(class_1297 target, CallbackInfo ci) {
        if (this.grimdura$didSilentSwap) {
            InvUtils.swapBack();
            this.grimdura$didSilentSwap = false;
        }
    }
}
