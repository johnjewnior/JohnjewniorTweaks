package com.johnjewnior.tweaks.navigation;

import java.util.ArrayList;
import java.util.Locale;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.class_1937;
import net.minecraft.class_2561;
import net.minecraft.class_437;
import net.minecraft.class_5321;
import xaero.map.gui.IRightClickableElement;
import xaero.map.gui.dropdown.rightclick.RightClickOption;

public final class MapRoutes {
    private MapRoutes() {}

    public static void add(ArrayList<RightClickOption> options, IRightClickableElement target, int x, int y, int z, boolean hasY, class_5321<class_1937> dim) {
        if (options == null || target == null || dim == null || MeteorClient.mc.field_1687 == null || !dim.equals(MeteorClient.mc.field_1687.method_27983())) {
            return;
        }
        // Remove duplicate XaeroPlus Baritone Elytra option so only our ElytraPath appears
        options.removeIf(opt -> {
            if (opt == null) return false;
            class_2561 name = opt.getDisplayName();
            if (name == null) return false;
            String s = name.getString().toLowerCase(Locale.ROOT);
            return s.contains("baritone elytra") || (s.contains("elytra") && s.contains("here") && !s.contains("elytra path"));
        });
        Modules modules = Modules.get();
        MapRoutes.addRoute(options, target, modules.get(BounceHere.class), "Bounce Here", "Queue Bounce Here", x, y, z, hasY);
        MapRoutes.addRoute(options, target, modules.get(ElytraPath.class), "Elytra Path Here", "Queue Elytra Path", x, y, z, hasY);
    }

    private static void addRoute(ArrayList<RightClickOption> options, IRightClickableElement target, RouteModule module, String goLabel, String queueLabel, int x, int y, int z, boolean hasY) {
        if (module == null) return;
        MapRoutes.addOption(options, target, goLabel, true, () -> module.go(x, y, z, hasY, false));
        MapRoutes.addOption(options, target, queueLabel, module instanceof BounceHere, () -> module.go(x, y, z, hasY, true));
        if (module.size() == 0) return;
        if (module.isActive()) {
            MapRoutes.addOption(options, target, "Resume " + module.title, true, module::resume);
            MapRoutes.addOption(options, target, "Skip " + module.title + " Stop", true, module::skip);
        } else {
            MapRoutes.addOption(options, target, "Start " + module.title + " (" + module.size() + ")", true, module::start);
        }
        MapRoutes.addOption(options, target, "Cancel " + module.title, false, module::cancel);
    }

    private static void addOption(ArrayList<RightClickOption> options, IRightClickableElement target, final String label, final boolean closeScreen, final Runnable action) {
        options.add(new RightClickOption(label, options.size(), target) {
            @Override
            public class_2561 getDisplayName() {
                return class_2561.method_43470(label);
            }

            @Override
            public void onAction(class_437 screen) {
                if (closeScreen) {
                    MeteorClient.mc.method_1507(null);
                }
                action.run();
            }
        });
    }

    public interface DimensionView {
        class_5321<class_1937> johnjewniortweaks$viewDimension();
    }
}
