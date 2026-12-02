package com.johnjewnior.tweaks.hud;

import com.johnjewnior.tweaks.JohnjewniorTweaksAddon;
import java.io.IOException;
import java.util.Base64;
import java.util.Locale;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.meteor.MouseClickEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.misc.input.KeyAction;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.class_1011;
import net.minecraft.class_1041;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_408;
import net.minecraft.class_437;
import org.joml.Matrix3x2fStack;

public final class MusicHud extends HudElement {
    public static final HudElementInfo<MusicHud> INFO = new HudElementInfo<>(JohnjewniorTweaksAddon.HUD_GROUP, "music", "Music", "Windows media playback, with album art, progress, and controls.", MusicHud::new);
    private static final WindowsMedia MEDIA = new WindowsMedia();
    private static final class_2960 COVER_TEXTURE = class_2960.method_60655("johnjewniortweaks", "music/cover");
    private static final int WIDTH = 174;
    private static final int HEIGHT = 44;
    private static final int CONTROLS_HEIGHT = 16;
    private static final int BUTTON_WIDTH = 26;
    private static final String[] ACTIONS = new String[]{"prev", "playpause", "next"};
    private static String currentCover = "";
    private static boolean coverReady;
    private static WindowsMedia.Track lastTrack;
    private final Setting<Boolean> background = this.toggle("background", "Draw a backdrop behind the music HUD.", true);
    private final Setting<Boolean> showCover = this.toggle("cover", "Show album art when the player provides it.", true);
    private final Setting<Boolean> controls = this.toggle("controls", "Show playback controls. Open chat to click them.", true);
    private final Setting<Boolean> hideWhenPaused = this.toggle("hide-when-paused", "Hide the HUD while playback is paused.", false);
    private final Setting<Boolean> chatMessage = this.toggle("chat-message", "Announce new tracks in local chat.", false);
    private final Setting<SettingColor> barColor = this.settings.getDefaultGroup().add(new ColorSetting.Builder()
        .name("bar-color")
        .description("Color of the playback progress bar.")
        .defaultValue(new SettingColor(29, 185, 84))
        .build());
    private class_437 renderedChat;

    public MusicHud() {
        super(INFO);
        this.resize();
    }

    public static void register() {
        Hud.get().register(INFO);
        MeteorClient.EVENT_BUS.subscribe(MusicHud.class);
    }

    private Setting<Boolean> toggle(String name, String description, boolean def) {
        return this.settings.getDefaultGroup().add(new BoolSetting.Builder().name(name).description(description).defaultValue(def).build());
    }

    @EventHandler
    public static void onTick(TickEvent.Post post) {
        boolean anyActive = false;
        boolean announce = false;
        Hud hud = Hud.get();
        if (hud.active && MeteorClient.mc.field_1724 != null) {
            for (HudElement element : hud) {
                if (!(element instanceof MusicHud musicHud) || !musicHud.isActive()) continue;
                anyActive = true;
                announce |= musicHud.chatMessage.get();
            }
        }
        if (!anyActive) {
            MEDIA.stop();
            MusicHud.updateCover("");
            lastTrack = null;
            return;
        }
        MEDIA.start();
        WindowsMedia.Track track = MEDIA.track();
        if (announce && !track.title().isBlank() && (lastTrack == null || !track.sameSong(lastTrack))) {
            String suffix = track.artist().isBlank() ? "" : " - " + track.artist();
            MeteorClient.mc.field_1705.method_1743().method_1812(class_2561.method_43470("Now playing: " + track.title() + suffix));
        }
        lastTrack = track;
    }

    @EventHandler
    public static void onClick(MouseClickEvent event) {
        if (event.button() != 0 || event.action != KeyAction.Press || !(MeteorClient.mc.field_1755 instanceof class_408) || !Hud.get().active || MeteorClient.mc.field_1690.field_1842) {
            return;
        }
        WindowsMedia.Track track = MEDIA.track();
        for (HudElement element : Hud.get()) {
            if (!(element instanceof MusicHud musicHud) || !musicHud.isActive() || musicHud.renderedChat != MeteorClient.mc.field_1755 || !musicHud.controls.get() || !musicHud.showing(track)) continue;
            int idx = musicHud.buttonAt(event.click.comp_4798(), event.click.comp_4799());
            if (idx >= 0 && MEDIA.send(ACTIONS[idx])) {
                event.cancel();
                return;
            }
        }
    }

    @Override
    public void tick(HudRenderer hudRenderer) {
        this.resize();
        if (this.isActive() && MeteorClient.mc.field_1724 != null) {
            MEDIA.start();
        }
    }

    private void resize() {
        int scale = MeteorClient.mc.method_22683().method_4495();
        this.setSize(WIDTH * scale, (HEIGHT + (this.controls.get() ? CONTROLS_HEIGHT : 0)) * scale);
    }

    private boolean showing(WindowsMedia.Track track) {
        return !track.title().isBlank() && (track.playing() || !this.hideWhenPaused.get());
    }

    @Override
    public void render(HudRenderer hudRenderer) {
        WindowsMedia.Track track = MEDIA.track();
        boolean show = this.showing(track);
        this.renderedChat = show && MeteorClient.mc.field_1755 instanceof class_408 ? MeteorClient.mc.field_1755 : null;
        if (!show && !this.isInEditor()) {
            return;
        }
        boolean hasCover = show && this.showCover.get() && MusicHud.updateCover(track.cover());
        class_1041 window = MeteorClient.mc.method_22683();
        float drawX = (float) this.x / (float) window.method_4495();
        float drawY = (float) this.y / (float) window.method_4495();
        int hovered = this.renderedChat == null ? -1 : this.buttonAt(MeteorClient.mc.field_1729.method_68879(window), MeteorClient.mc.field_1729.method_68883(window));
        hudRenderer.post(() -> {
            class_332 drawContext = hudRenderer.drawContext;
            Matrix3x2fStack matrices = drawContext.method_51448();
            matrices.pushMatrix();
            try {
                matrices.translate(drawX, drawY);
                this.draw(drawContext, track, show, hasCover, hovered);
            } finally {
                matrices.popMatrix();
            }
        });
    }

    private void draw(class_332 drawContext, WindowsMedia.Track track, boolean show, boolean hasCover, int hovered) {
        if (this.background.get()) {
            int h = HEIGHT + (this.controls.get() ? CONTROLS_HEIGHT : 0);
            drawContext.method_25294(0, 0, WIDTH, h, -535291103);
        }
        class_327 font = MeteorClient.mc.field_1772;
        if (hasCover) {
            drawContext.method_70845(COVER_TEXTURE, 6, 6, 38, 38, 0.0f, 1.0f, 0.0f, 1.0f);
        }
        int textX = hasCover ? 44 : 6;
        int maxW = WIDTH - textX - 6;
        String title = show ? track.title() : (WindowsMedia.SUPPORTED ? "Nothing playing" : "Music HUD requires Windows");
        MusicHud.text(drawContext, font, MusicHud.fit(font, title, maxW), textX, 6, -1);
        if (show) {
            String sub = track.artist().isBlank() ? track.app() : track.artist();
            MusicHud.text(drawContext, font, MusicHud.fit(font, sub, maxW), textX, 18, -4473925);
            if (track.duration() > 0.0) {
                this.drawProgress(drawContext, font, track, textX);
            }
        }
        if (!this.controls.get()) return;
        String[] labels = new String[]{"|<", track.playing() ? "||" : ">", ">|"};
        for (int i = 0; i < ACTIONS.length; i++) {
            int cx = MusicHud.buttonLeft() + BUTTON_WIDTH * i + 13;
            if (i == hovered) {
                drawContext.method_25294(cx - 11, 44, cx + 11, 57, 0x50FFFFFF);
            }
            MusicHud.text(drawContext, font, labels[i], cx - font.method_1727(labels[i]) / 2, 46, i == hovered ? -1 : -3355444);
        }
    }

    private void drawProgress(class_332 drawContext, class_327 font, WindowsMedia.Track track, int textX) {
        double pos = track.positionNow(System.currentTimeMillis());
        String left = MusicHud.time(pos);
        String right = MusicHud.time(track.duration());
        int rightX = 168 - font.method_1727(right);
        MusicHud.text(drawContext, font, left, textX, 31, -4473925);
        MusicHud.text(drawContext, font, right, rightX, 31, -4473925);
        int barLeft = textX + font.method_1727(left) + 4;
        int barRight = rightX - 4;
        if (barRight <= barLeft) return;
        drawContext.method_25294(barLeft, 34, barRight, 37, -12433841);
        int filled = (int) Math.round((double) (barRight - barLeft) * pos / track.duration());
        if (filled > 0) {
            drawContext.method_25294(barLeft, 34, barLeft + filled, 37, this.barColor.get().getPacked());
        }
    }

    private int buttonAt(double mx, double my) {
        double scale = MeteorClient.mc.method_22683().method_4495();
        double rx = mx - (double) this.x / scale - (double) MusicHud.buttonLeft();
        double ry = my - (double) this.y / scale;
        if (ry < 44.0 || ry >= 60.0 || rx < 0.0 || rx >= (double) (BUTTON_WIDTH * ACTIONS.length)) {
            return -1;
        }
        return (int) rx / BUTTON_WIDTH;
    }

    private static int buttonLeft() {
        return (WIDTH - BUTTON_WIDTH * ACTIONS.length) / 2;
    }

    private static boolean updateCover(String base64) {
        if (currentCover.equals(base64)) return coverReady;
        if (coverReady) {
            MeteorClient.mc.method_1531().method_4615(COVER_TEXTURE);
        }
        currentCover = base64;
        coverReady = false;
        if (base64.isEmpty()) return false;
        try {
            class_1011 image = class_1011.method_49277(Base64.getDecoder().decode(base64));
            MeteorClient.mc.method_1531().method_4616(COVER_TEXTURE, new class_1043(() -> "JohnjewniorTweaks album art", image));
            coverReady = true;
        } catch (IOException | IllegalArgumentException e) {
            MeteorClient.LOG.debug("Could not decode album art", e);
        }
        return coverReady;
    }

    private static void text(class_332 drawContext, class_327 font, String text, int x, int y, int color) {
        drawContext.method_51433(font, text, x, y, color, true);
    }

    private static String fit(class_327 font, String text, int maxW) {
        if (font.method_1727(text) <= maxW) return text;
        return font.method_27523(text, maxW - font.method_1727("\u2026")) + "\u2026";
    }

    private static String time(double seconds) {
        long s = Math.max(0L, Math.round(seconds));
        return s >= 3600L ? String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600L, s % 3600L / 60L, s % 60L) : String.format(Locale.ROOT, "%d:%02d", s / 60L, s % 60L);
    }
}
