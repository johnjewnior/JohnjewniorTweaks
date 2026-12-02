package com.johnjewnior.tweaks.mixin;

import com.johnjewnior.tweaks.modules.ExtraTooltips;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.tooltip.ContainerTooltipComponent;
import meteordevelopment.meteorclient.utils.tooltip.MeteorTooltipData;
import net.minecraft.class_1703;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_465;
import net.minecraft.class_5481;
import net.minecraft.class_5632;
import net.minecraft.class_5684;
import net.minecraft.class_8000;
import net.minecraft.class_8001;
import net.minecraft.class_9334;
import org.joml.Vector2ic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {class_465.class}, remap = false)
public abstract class InventoryTooltipMixin {
    @Shadow protected class_1735 field_2787;
    @Shadow @Final protected class_1703 field_2797;
    @Unique private class_1799 johnjewniortweaks$pinnedStack;
    @Unique private class_5632 johnjewniortweaks$pinnedData;
    @Unique private int johnjewniortweaks$pinnedX;
    @Unique private int johnjewniortweaks$pinnedY;
    @Unique private int johnjewniortweaks$previewLeft;
    @Unique private int johnjewniortweaks$previewTop;
    @Unique private class_5632 johnjewniortweaks$nestedBase;
    @Unique private int johnjewniortweaks$nestedSlot = -1;
    @Unique private class_2561 johnjewniortweaks$nestedName;
    @Unique private class_5632 johnjewniortweaks$nestedData;
    @Unique private int johnjewniortweaks$nestedLeft;
    @Unique private int johnjewniortweaks$nestedTop;
    @Unique private int johnjewniortweaks$nestedAnchorX;
    @Unique private int johnjewniortweaks$nestedAnchorY;
    @Unique private class_1799 johnjewniortweaks$cachedStack;
    @Unique private class_5632 johnjewniortweaks$cachedData;
    @Unique private static Field johnjewniortweaks$containerItems;

    @Shadow protected abstract List<class_2561> method_51454(class_1799 stack);

    @Inject(method = {"method_2380"}, at = {@At(value = "HEAD")}, cancellable = true)
    private void johnjewniortweaks$previewTooltip(class_332 drawContext, int mouseX, int mouseY, CallbackInfo ci) {
        int rawX = mouseX;
        int rawY = mouseY;
        ExtraTooltips extraTooltips = Modules.get().get(ExtraTooltips.class);
        boolean active = extraTooltips != null && extraTooltips.isActive() && this.field_2797.method_34255().method_7960();
        boolean lockHeld = active && extraTooltips.isLockHeld();
        boolean insidePinned = this.johnjewniortweaks$pinnedData instanceof ContainerTooltipComponent
            && (this.johnjewniortweaks$insidePreview(rawX, rawY, 16) || this.johnjewniortweaks$insideNested(rawX, rawY, 12));
        if (!lockHeld && !insidePinned) {
            this.johnjewniortweaks$clearPin();
        }
        if (!active) {
            this.johnjewniortweaks$cachedStack = null;
            this.johnjewniortweaks$cachedData = null;
            return;
        }
        class_1799 stack = this.johnjewniortweaks$pinnedStack;
        class_5632 data = this.johnjewniortweaks$pinnedData;
        if (stack == null) {
            if (this.field_2787 == null || !this.field_2787.method_7681()) {
                this.johnjewniortweaks$cachedStack = null;
                this.johnjewniortweaks$cachedData = null;
                return;
            }
            stack = this.field_2787.method_7677();
            if (stack != this.johnjewniortweaks$cachedStack) {
                this.johnjewniortweaks$cachedStack = stack;
                this.johnjewniortweaks$cachedData = extraTooltips.preview(stack);
            }
            data = this.johnjewniortweaks$cachedData;
            if (!(data != null || lockHeld && extraTooltips.canLockPlainTooltip())) {
                return;
            }
            if (data == null) {
                data = stack.method_32347().orElse(null);
            }
            if (lockHeld || data instanceof ContainerTooltipComponent) {
                this.johnjewniortweaks$pinnedStack = stack;
                this.johnjewniortweaks$pinnedData = data;
                this.johnjewniortweaks$pinnedX = rawX;
                this.johnjewniortweaks$pinnedY = rawY;
            }
        }
        if (this.johnjewniortweaks$pinnedStack != null) {
            mouseX = this.johnjewniortweaks$pinnedX;
            mouseY = this.johnjewniortweaks$pinnedY;
        }
        class_310 mc = class_310.method_1551();
        class_327 font = mc.field_1772;
        ArrayList<class_5684> components = new ArrayList<>();
        boolean isContainer = data instanceof ContainerTooltipComponent;
        if (!isContainer) {
            for (class_2561 line : this.method_51454(stack)) {
                class_5684 comp = class_5684.method_32662(line.method_30937());
                if (comp != null) components.add(comp);
            }
        }
        class_5684 previewComp = null;
        if (data != null) {
            previewComp = data instanceof MeteorTooltipData ? ((MeteorTooltipData) data).getComponent() : class_5684.method_32663(data);
            if (previewComp != null) {
                components.add(Math.min(1, components.size()), previewComp);
            }
        }
        components.removeIf(Objects::isNull);
        if (components.isEmpty()) return;

        class_8000 positioner = extraTooltips.position(data != null);
        drawContext.method_51435(font, components, mouseX, mouseY, positioner, stack.method_58694(class_9334.field_54198));
        ci.cancel();
        if (isContainer && previewComp != null) {
            int w = previewComp.method_32664(font);
            int h = previewComp.method_32661(font) - 2;
            Vector2ic pos = positioner.method_47944(drawContext.method_51421(), drawContext.method_51443(), mouseX, mouseY, w, h);
            this.johnjewniortweaks$previewLeft = pos.x();
            this.johnjewniortweaks$previewTop = pos.y();
            if (this.johnjewniortweaks$insidePreview(rawX, rawY, 0)) {
                this.johnjewniortweaks$drawHoveredItem(drawContext, font, extraTooltips, data, rawX, rawY);
            } else if (this.johnjewniortweaks$insideNested(rawX, rawY, 0)) {
                this.johnjewniortweaks$drawPinnedNested(drawContext, font, rawX, rawY);
            }
        }
    }

    @Unique
    private boolean johnjewniortweaks$insidePreview(int x, int y, int pad) {
        return x >= this.johnjewniortweaks$previewLeft - pad && x < this.johnjewniortweaks$previewLeft + 176 + pad
            && y >= this.johnjewniortweaks$previewTop - pad && y < this.johnjewniortweaks$previewTop + 67 + pad;
    }

    @Unique
    private boolean johnjewniortweaks$insideNested(int x, int y, int pad) {
        return this.johnjewniortweaks$nestedData instanceof ContainerTooltipComponent
            && x >= this.johnjewniortweaks$nestedLeft - pad && x < this.johnjewniortweaks$nestedLeft + 176 + pad
            && y >= this.johnjewniortweaks$nestedTop - pad && y < this.johnjewniortweaks$nestedTop + 67 + pad;
    }

    @Unique
    private void johnjewniortweaks$drawPinnedNested(class_332 drawContext, class_327 font, int mouseX, int mouseY) {
        if (!(this.johnjewniortweaks$nestedData instanceof ContainerTooltipComponent) || this.johnjewniortweaks$nestedName == null) return;
        ArrayList<class_5684> components = new ArrayList<>();
        class_5684 nameComp = class_5684.method_32662(this.johnjewniortweaks$nestedName.method_30937());
        if (nameComp != null) components.add(nameComp);
        class_5684 nestedComp = ((MeteorTooltipData) this.johnjewniortweaks$nestedData).getComponent();
        if (nestedComp != null) components.add(nestedComp);
        components.removeIf(Objects::isNull);
        if (!components.isEmpty()) {
            drawContext.method_51435(font, components, this.johnjewniortweaks$nestedAnchorX, this.johnjewniortweaks$nestedAnchorY, class_8001.field_41687, null);
        }
        class_1799[] items = this.johnjewniortweaks$items(this.johnjewniortweaks$nestedData);
        if (items == null) return;
        int rx = mouseX - this.johnjewniortweaks$nestedLeft - 8;
        int ry = mouseY - this.johnjewniortweaks$nestedTop - 7;
        if (rx < 0 || ry < 0 || rx % 18 >= 16 || ry % 18 >= 16) return;
        int col = rx / 18;
        int row = ry / 18;
        if (col >= 9 || row >= 3) return;
        int slot = row * 9 + col;
        if (slot >= items.length) return;
        class_1799 item = items[slot];
        if (item == null || item.method_7960()) return;
        class_5684 itemName = class_5684.method_32662(item.method_7964().method_30937());
        if (itemName != null) {
            drawContext.method_51435(font, List.of(itemName), mouseX, mouseY, class_8001.field_41687, item.method_58694(class_9334.field_54198));
        }
    }

    @Unique
    private void johnjewniortweaks$drawHoveredItem(class_332 drawContext, class_327 font, ExtraTooltips extraTooltips, class_5632 data, int mouseX, int mouseY) {
        class_1799[] items = this.johnjewniortweaks$items(data);
        if (items == null) return;
        int rx = mouseX - this.johnjewniortweaks$previewLeft - 8;
        int ry = mouseY - this.johnjewniortweaks$previewTop - 7;
        if (rx < 0 || ry < 0 || rx % 18 >= 16 || ry % 18 >= 16) return;
        int col = rx / 18;
        int row = ry / 18;
        if (col >= 9 || row >= 3) return;
        int slot = row * 9 + col;
        if (slot >= items.length) return;
        class_1799 item = items[slot];
        if (item == null || item.method_7960()) return;
        if (this.johnjewniortweaks$nestedBase != data || this.johnjewniortweaks$nestedSlot != slot) {
            this.johnjewniortweaks$nestedBase = data;
            this.johnjewniortweaks$nestedSlot = slot;
            this.johnjewniortweaks$nestedName = item.method_7964();
            this.johnjewniortweaks$nestedData = extraTooltips.preview(item);
        }
        ArrayList<class_5684> components = new ArrayList<>();
        class_5684 nameComp = class_5684.method_32662(this.johnjewniortweaks$nestedName.method_30937());
        if (nameComp != null) components.add(nameComp);
        if (this.johnjewniortweaks$nestedData != null) {
            class_5684 nestedComp = this.johnjewniortweaks$nestedData instanceof MeteorTooltipData
                ? ((MeteorTooltipData) this.johnjewniortweaks$nestedData).getComponent()
                : class_5684.method_32663(this.johnjewniortweaks$nestedData);
            if (nestedComp != null) components.add(nestedComp);
        }
        components.removeIf(Objects::isNull);
        if (!components.isEmpty()) {
            drawContext.method_51435(font, components, mouseX, mouseY, class_8001.field_41687, item.method_58694(class_9334.field_54198));
            if (this.johnjewniortweaks$nestedData instanceof ContainerTooltipComponent) {
                class_5684 nc = ((MeteorTooltipData) this.johnjewniortweaks$nestedData).getComponent();
                int nw = nc != null ? nc.method_32664(font) : 176;
                int nh = nc != null ? nc.method_32661(font) + 10 : 77;
                Vector2ic npos = class_8001.field_41687.method_47944(drawContext.method_51421(), drawContext.method_51443(), mouseX, mouseY, nw, nh);
                this.johnjewniortweaks$nestedLeft = npos.x();
                this.johnjewniortweaks$nestedTop = npos.y() + 10;
                this.johnjewniortweaks$nestedAnchorX = mouseX;
                this.johnjewniortweaks$nestedAnchorY = mouseY;
            }
        }
    }

    @Unique
    private class_1799[] johnjewniortweaks$items(class_5632 data) {
        if (!(data instanceof ContainerTooltipComponent)) return null;
        try {
            if (johnjewniortweaks$containerItems == null) {
                johnjewniortweaks$containerItems = ContainerTooltipComponent.class.getDeclaredField("items");
                johnjewniortweaks$containerItems.setAccessible(true);
            }
            return (class_1799[]) johnjewniortweaks$containerItems.get(data);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    @Unique
    private void johnjewniortweaks$clearPin() {
        this.johnjewniortweaks$pinnedStack = null;
        this.johnjewniortweaks$pinnedData = null;
    }

    @Inject(method = {"method_2385"}, at = {@At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_51432(Lnet/minecraft/class_327;Lnet/minecraft/class_1799;IILjava/lang/String;)V")})
    private void johnjewniortweaks$previewSlotMap(class_332 drawContext, class_1735 slot, int x, int y, CallbackInfo ci) {
        ExtraTooltips extraTooltips = Modules.get().get(ExtraTooltips.class);
        if (extraTooltips != null && extraTooltips.isActive()) {
            extraTooltips.drawSlotMap(drawContext, slot.method_7677(), slot.field_7873, slot.field_7872);
        }
    }
}
