package com.johnjewnior.tweaks.mixin;

import com.hunterbuddy.modules.ElytraBounce;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import net.minecraft.class_2653;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = ElytraBounce.class, remap = false)
public abstract class ElytraBounceViaFixMixin {
    @Shadow private int fakeFlyPendingSequence;
    @Shadow private long fakeFlyAckedAt;
    @Shadow private boolean fakeFlyDesynced;

    @Inject(method = "onReceivePacket", at = @At("HEAD"), require = 0)
    private void johnjewniortweaks$acceptSlotUpdateForVia(PacketEvent.Receive event, CallbackInfo ci) {
        if (event.packet instanceof class_2653 slotUpdate && slotUpdate.method_11450() == 0) {
            int slot = slotUpdate.method_11452();
            if (slot == 6 || (slot >= 36 && slot <= 45)) {
                this.fakeFlyPendingSequence = -1;
                this.fakeFlyAckedAt = -1L;
                this.fakeFlyDesynced = false;
            }
        }
    }

    @Inject(method = "serviceFakeFlyBurst", at = @At("HEAD"), require = 0)
    private void johnjewniortweaks$preventViaFalseDesync(CallbackInfo ci) {
        if (this.fakeFlyPendingSequence >= 0 && this.fakeFlyAckedAt >= 0) {
            this.fakeFlyPendingSequence = -1;
            this.fakeFlyAckedAt = -1L;
            this.fakeFlyDesynced = false;
        }
    }
}
