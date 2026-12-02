package com.johnjewnior.tweaks.render;

import com.johnjewnior.tweaks.modules.ViewModelModule;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.mixininterface.IWorldRenderer;
import meteordevelopment.meteorclient.renderer.MeshRenderer;
import meteordevelopment.meteorclient.renderer.MeteorRenderPipelines;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.utils.render.CustomOutlineVertexConsumerProvider;
import meteordevelopment.meteorclient.utils.render.postprocess.OutlineUniforms;
import meteordevelopment.meteorclient.utils.render.postprocess.PostProcessShader;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.class_1059;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_4588;

public final class ViewModelShader {
    private static final ThreadLocal<Integer> HAND_DEPTH = ThreadLocal.withInitial(() -> 0);
    private static HandPostShader postShader;
    private static int lastWidth = -1;
    private static int lastHeight = -1;
    private static boolean subscribed;
    private static boolean hasFrameData;

    private ViewModelShader() {}

    public static void enterHands() {
        int depth = HAND_DEPTH.get();
        HAND_DEPTH.set(depth + 1);
        if (depth == 0 && shouldDraw()) {
            HandPostShader shader = ensureShader();
            if (shader != null) {
                int w = MeteorClient.mc.method_22683().method_4489();
                int h = MeteorClient.mc.method_22683().method_4506();
                if (w != lastWidth || h != lastHeight) {
                    shader.onResized(w, h);
                    lastWidth = w;
                    lastHeight = h;
                }
                shader.clearTexture();
                hasFrameData = false;
            }
        }
    }

    public static void exitHands() {
        int depth = HAND_DEPTH.get() - 1;
        if (depth <= 0) {
            HAND_DEPTH.remove();
            if (hasFrameData && postShader != null && shouldDraw()) {
                postShader.submitVertices();
            }
        } else {
            HAND_DEPTH.set(depth);
        }
    }

    public static boolean isRenderingHands() {
        return HAND_DEPTH.get() > 0;
    }

    public static boolean shouldDraw() {
        if (!ViewModelModule.fallbackActive()) return false;
        ViewModelModule module = ViewModelModule.get();
        return module != null && module.shader.get() && (module.outline.get() || module.fill.get());
    }

    public static class_4588 getBuffer(class_1921 renderType) {
        HandPostShader shader = ensureShader();
        if (shader == null) return null;
        hasFrameData = true;
        class_1921 target = renderType.method_24295()
            ? renderType
            : renderType.method_23289().orElseGet(() -> class_12249.method_76018(class_1059.field_5275));
        return shader.vertexConsumerProvider.method_73477(target);
    }

    public static int animatedColor(int base, boolean rainbow, boolean gradient, int index, int total) {
        if (!rainbow && !gradient) return base;
        float time = (System.currentTimeMillis() % 3500L) / 3500.0f;
        float hue = gradient
            ? time + (index / (float) Math.max(1, total)) * 0.85f
            : time;
        int rgb = java.awt.Color.HSBtoRGB(hue - (float) Math.floor(hue), 1.0f, 1.0f);
        return (base & 0xFF000000) | (rgb & 0x00FFFFFF);
    }

    private static HandPostShader ensureShader() {
        if (MeteorClient.mc == null || MeteorClient.mc.method_22683() == null) return null;
        if (postShader == null) {
            postShader = new HandPostShader();
            lastWidth = MeteorClient.mc.method_22683().method_4489();
            lastHeight = MeteorClient.mc.method_22683().method_4506();
        }
        if (!subscribed) {
            subscribed = true;
            MeteorClient.EVENT_BUS.subscribe(ViewModelShader.class);
        }
        return postShader;
    }

    @EventHandler
    public static void onRender2D(Render2DEvent event) {
        if (hasFrameData && postShader != null && shouldDraw()) {
            postShader.render();
            hasFrameData = false;
        }
    }

    private static final class HandPostShader extends PostProcessShader {
        final CustomOutlineVertexConsumerProvider vertexConsumerProvider = new CustomOutlineVertexConsumerProvider();

        HandPostShader() {
            super(MeteorRenderPipelines.POST_OUTLINE);
        }

        @Override protected boolean shouldDraw() {
            return ViewModelShader.shouldDraw();
        }

        @Override protected void preDraw() {
            ((IWorldRenderer) (Object) MeteorClient.mc.field_1769).meteor$pushEntityOutlineFramebuffer(this.framebuffer);
        }

        @Override protected void postDraw() {
            ((IWorldRenderer) (Object) MeteorClient.mc.field_1769).meteor$popEntityOutlineFramebuffer();
        }

        void submitVertices() {
            this.submitVertices(this.vertexConsumerProvider::draw);
        }

        @Override protected void setupPass(MeshRenderer renderer) {
            ViewModelModule module = ViewModelModule.get();
            boolean outline = module.outline.get();
            boolean fill = module.fill.get();
            ShapeMode shapeMode = outline && fill ? ShapeMode.Both : outline ? ShapeMode.Lines : ShapeMode.Sides;
            float fillOpacity = fill ? (module.opacity.get() / 255.0f) : 0.0f;
            float glow = module.fade.get() ? 1.5f : 100.0f;
            renderer.uniform("OutlineData", OutlineUniforms.write(module.width.get(), fillOpacity, shapeMode.ordinal(), glow));
        }
    }
}
