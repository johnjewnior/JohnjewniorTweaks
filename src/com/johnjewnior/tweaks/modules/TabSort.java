/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  bep.hax.util.EnemyManager
 *  meteordevelopment.meteorclient.MeteorClient
 *  meteordevelopment.meteorclient.systems.friends.Friends
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  net.minecraft.class_640
 */
package com.johnjewnior.tweaks.modules;

import bep.hax.util.EnemyManager;
import com.johnjewnior.tweaks.JohnjewniorTweaksAddon;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.class_640;

public final class TabSort
extends Module {
    private static final Pattern RUSHER_ENEMY = Pattern.compile("\\{[^{}]*\"username\"\\s*:\\s*\"([^\"]+)\"[^{}]*\"state\"\\s*:\\s*\"ENEMY\"[^{}]*\\}");

    public TabSort() {
        super(JohnjewniorTweaksAddon.CATEGORY, "tab-sort", "Sorts friends to the top of Tab and enemies to the bottom.");
        TabSort.importRusherEnemies();
    }

    public static int compare(class_640 a, class_640 b) {
        if (a == b) return 0;
        if (a == null) return 1;
        if (b == null) return -1;
        int n = Integer.compare(TabSort.rank(a), TabSort.rank(b));
        if (n != 0) return n;
        return TabSort.safeName(a).compareToIgnoreCase(TabSort.safeName(b));
    }

    private static String safeName(class_640 entry) {
        if (entry == null || entry.method_2966() == null || entry.method_2966().name() == null) return "";
        return entry.method_2966().name();
    }

    private static int rank(class_640 entry) {
        String name = TabSort.safeName(entry);
        if (name.isEmpty()) return 1;
        if (Friends.get() != null && Friends.get().get(name) != null) return 0;
        if (EnemyManager.get() != null && EnemyManager.get().isEnemy(name)) return 2;
        return 1;
    }

    private static void importRusherEnemies() {
        Path path = MeteorClient.mc.field_1697.toPath().resolve("rusherhack/config/relations.json");
        if (!Files.isRegularFile(path, new LinkOption[0])) {
            return;
        }
        try {
            Matcher matcher = RUSHER_ENEMY.matcher(Files.readString(path));
            while (matcher.find()) {
                EnemyManager.get().add(matcher.group(1));
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }
}

