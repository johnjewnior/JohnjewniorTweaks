/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  meteordevelopment.meteorclient.MeteorClient
 */
package com.johnjewnior.tweaks.hud;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Locale;
import meteordevelopment.meteorclient.MeteorClient;

final class WindowsMedia {
    static final boolean SUPPORTED = System.getProperty("os.name", "").startsWith("Windows");
    private static final String SCRIPT = "/assets/johnjewniortweaks/music/media.ps1";
    private static final Track EMPTY = new Track("", "", "", "", false, 0.0, 0.0, 0L, "");
    private volatile Track track = EMPTY;
    private Process process;
    private Path directory;
    private long retryAfter;
    private long commandNumber;

    WindowsMedia() {
    }

    Track track() {
        return this.track;
    }

    synchronized void start() {
        if (!SUPPORTED || this.process != null || System.currentTimeMillis() < this.retryAfter) {
            return;
        }
        Path path = null;
        try (InputStream inputStream = WindowsMedia.class.getResourceAsStream(SCRIPT);){
            if (inputStream == null) {
                throw new IOException("Missing /assets/johnjewniortweaks/music/media.ps1");
            }
            path = Files.createTempDirectory("johnjewniortweaks-media-", new FileAttribute[0]);
            Path path2 = path.resolve("media.ps1");
            Files.copy(inputStream, path2, new CopyOption[0]);
            this.directory = path;
            Process process = this.process = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-WindowStyle", "Hidden", "-ExecutionPolicy", "Bypass", "-File", path2.toString(), Long.toString(ProcessHandle.current().pid())).redirectErrorStream(true).start();
            Path path3 = this.directory;
            Thread.ofVirtual().name("JohnjewniorTweaks Windows media").start(() -> this.read(process, path3));
        }
        catch (IOException iOException) {
            MeteorClient.LOG.warn("Could not start the JohnjewniorTweaks music reader", (Throwable)iOException);
            this.retryAfter = System.currentTimeMillis() + 10000L;
            this.directory = null;
            WindowsMedia.clean(path);
        }
    }

    synchronized void stop() {
        if (this.process != null) {
            this.process.destroy();
        }
        this.process = null;
        this.directory = null;
        this.track = EMPTY;
        this.retryAfter = 0L;
    }

    synchronized boolean send(String string) {
        if (this.process == null || !this.process.isAlive()) {
            return false;
        }
        String string2 = String.format(Locale.ROOT, "%016d", this.commandNumber++);
        Path path = this.directory.resolve(string2 + ".tmp");
        try {
            Files.writeString(path, (CharSequence)string, StandardCharsets.UTF_8, new OpenOption[0]);
            Files.move(path, this.directory.resolve(string2 + ".cmd"), StandardCopyOption.ATOMIC_MOVE);
            return true;
        }
        catch (IOException iOException) {
            MeteorClient.LOG.debug("Could not send a Windows media command", (Throwable)iOException);
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void read(Process process, Path path) {
        String error = null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("{")) {
                    try {
                        this.accept(process, JsonParser.parseString(line).getAsJsonObject());
                    } catch (RuntimeException runtimeException) {
                        MeteorClient.LOG.debug("Invalid Windows media update", runtimeException);
                    }
                    continue;
                }
                if (error == null && !line.isBlank()) {
                    error = line;
                }
            }
        } catch (IOException ioException) {
            error = ioException.getMessage();
        } finally {
            synchronized (this) {
                if (process == this.process) {
                    MeteorClient.LOG.warn("Windows media reader exited: {}", error == null ? "no details" : error);
                    this.stop();
                    this.retryAfter = System.currentTimeMillis() + 10000L;
                }
            }
            process.onExit().thenRun(() -> WindowsMedia.clean(path));
        }
    }

    private synchronized void accept(Process process, JsonObject jsonObject) {
        boolean bl;
        Track track;
        if (process != this.process) {
            return;
        }
        if (jsonObject.has("none")) {
            this.track = EMPTY;
            return;
        }
        String string = jsonObject.get("title").getAsString();
        String string2 = jsonObject.get("artist").getAsString();
        String string3 = jsonObject.get("app").getAsString();
        String string4 = jsonObject.get("appName").getAsString();
        if (string4.isBlank()) {
            string4 = string3.substring(string3.lastIndexOf(33) + 1).replaceFirst("(?i)\\.exe$", "");
        }
        boolean bl2 = jsonObject.get("playing").getAsBoolean();
        long l = System.currentTimeMillis();
        long l2 = jsonObject.get("upd").getAsLong();
        double d = jsonObject.get("pos").getAsDouble();
        double d2 = jsonObject.get("dur").getAsDouble();
        if (bl2 && l2 > 0L && l2 <= l) {
            d += (double)(l - l2) / 1000.0;
        }
        boolean bl3 = string.equals((track = this.track).title()) && string2.equals(track.artist()) && string3.equals(track.source());
        boolean bl4 = bl = bl3 && bl2 == track.playing() && Math.abs(d - track.positionNow(l)) < 1.5;
        String string5 = jsonObject.has("cover") ? jsonObject.get("cover").getAsString() : (bl3 ? track.cover() : "");
        this.track = new Track(string, string2, string3, string4, bl2, bl ? track.position() : d, d2, bl ? track.updatedAt() : l, string5);
    }

    private static void clean(Path path) {
        if (path == null) {
            return;
        }
        try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(path);){
            for (Path path2 : directoryStream) {
                Files.deleteIfExists(path2);
            }
        }
        catch (IOException iOException) {
            MeteorClient.LOG.debug("Could not clear Windows media files", (Throwable)iOException);
        }
        try {
            Files.deleteIfExists(path);
        }
        catch (IOException iOException) {
            MeteorClient.LOG.debug("Could not remove the Windows media directory", (Throwable)iOException);
        }
    }

    record Track(String title, String artist, String source, String app, boolean playing, double position, double duration, long updatedAt, String cover) {
        double positionNow(long l) {
            double d = this.position + (this.playing ? (double)Math.max(0L, l - this.updatedAt) / 1000.0 : 0.0);
            return this.duration > 0.0 ? Math.clamp(d, 0.0, this.duration) : Math.max(0.0, d);
        }

        boolean sameSong(Track track) {
            return this.title.equals(track.title) && this.artist.equals(track.artist) && this.source.equals(track.source);
        }
    }
}

