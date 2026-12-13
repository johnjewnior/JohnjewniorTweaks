package com.johnjewnior.tweaks;

import com.johnjewnior.tweaks.gui.CrazyHacksGuiTheme;
import com.johnjewnior.tweaks.hud.BindListHud;
import com.johnjewnior.tweaks.hud.CombinedBindListHud;
import com.johnjewnior.tweaks.hud.MusicHud;
import com.johnjewnior.tweaks.modules.*;
import com.johnjewnior.tweaks.navigation.BounceHere;
import com.johnjewnior.tweaks.navigation.ElytraPath;
import com.johnjewnior.tweaks.navigation.RouteCommand;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.commands.Commands;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.class_1802;

public class JohnjewniorTweaksAddon extends MeteorAddon {
    public static final Category CATEGORY = new Category("JohnjewniorTweaks", class_1802.field_8833.method_7854());
    public static final HudGroup HUD_GROUP = new HudGroup("JohnjewniorTweaks");

    @Override public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override public void onInitialize() {
        Modules.get().add(new ExtraTooltips());
        Modules.get().add(new ExtraChest());
        Modules.get().add(new TabSort());
        Modules.get().add(new TabScroll());
        Modules.get().add(new TotemPlayerModelModule());
        SwingModule swing = new SwingModule();
        ViewModelModule viewModel = new ViewModelModule();
        Modules.get().add(swing);
        Modules.get().add(viewModel);
        swing.enable();
        viewModel.enable();

        BounceHere bounceHere = new BounceHere();
        ElytraPath elytraPath = new ElytraPath();
        Modules.get().add(bounceHere);
        Modules.get().add(elytraPath);
        Commands.add(new RouteCommand("autopilot", bounceHere));
        Commands.add(new RouteCommand("elytrapath", elytraPath));

        MusicHud.register();
        Hud.get().register(BindListHud.INFO);
        Hud.get().register(CombinedBindListHud.INFO);
        GuiThemes.add(new CrazyHacksGuiTheme());
    }

    @Override public String getPackage() {
        return "com.johnjewnior.tweaks";
    }
}
