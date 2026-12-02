/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.IntegerArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  meteordevelopment.meteorclient.commands.Command
 *  meteordevelopment.meteorclient.commands.arguments.WaypointArgumentType
 *  meteordevelopment.meteorclient.systems.waypoints.Waypoint
 *  meteordevelopment.meteorclient.utils.world.Dimension
 *  net.minecraft.class_1937
 *  net.minecraft.class_2172
 *  net.minecraft.class_2338
 *  net.minecraft.class_5321
 */
package com.johnjewnior.tweaks.navigation;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.johnjewnior.tweaks.navigation.RouteModule;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.commands.arguments.WaypointArgumentType;
import meteordevelopment.meteorclient.systems.waypoints.Waypoint;
import meteordevelopment.meteorclient.utils.world.Dimension;
import net.minecraft.class_1937;
import net.minecraft.class_2172;
import net.minecraft.class_2338;
import net.minecraft.class_5321;

public final class RouteCommand
extends Command {
    private final RouteModule route;

    public RouteCommand(String string, RouteModule routeModule) {
        super(string, "Start, queue, or control a flight route.", new String[0]);
        this.route = routeModule;
    }

    public void build(LiteralArgumentBuilder<class_2172> literalArgumentBuilder) {
        literalArgumentBuilder.then(this.destination("here", false));
        literalArgumentBuilder.then(this.destination("queue", true));
        literalArgumentBuilder.then(RouteCommand.literal((String)"start").executes(commandContext -> {
            this.route.start();
            return 1;
        }));
        literalArgumentBuilder.then(RouteCommand.literal((String)"resume").executes(commandContext -> {
            this.route.resume();
            return 1;
        }));
        literalArgumentBuilder.then(RouteCommand.literal((String)"skip").executes(commandContext -> {
            this.route.skip();
            return 1;
        }));
        literalArgumentBuilder.then(RouteCommand.literal((String)"cancel").executes(commandContext -> {
            this.route.cancel();
            return 1;
        }));
    }

    private LiteralArgumentBuilder<class_2172> destination(String string, boolean bl) {
        return (LiteralArgumentBuilder)((LiteralArgumentBuilder)RouteCommand.literal((String)string).then(RouteCommand.argument((String)"x", (ArgumentType)IntegerArgumentType.integer((int)-30000000, (int)30000000)).then(RouteCommand.argument((String)"y", (ArgumentType)IntegerArgumentType.integer((int)-2048, (int)2048)).then(RouteCommand.argument((String)"z", (ArgumentType)IntegerArgumentType.integer((int)-30000000, (int)30000000)).executes(commandContext -> this.route.go(IntegerArgumentType.getInteger((CommandContext)commandContext, (String)"x"), IntegerArgumentType.getInteger((CommandContext)commandContext, (String)"y"), IntegerArgumentType.getInteger((CommandContext)commandContext, (String)"z"), true, bl) ? 1 : 0))))).then(RouteCommand.literal((String)"waypoint").then(RouteCommand.argument((String)"waypoint", (ArgumentType)WaypointArgumentType.create()).executes(commandContext -> {
            Waypoint waypoint = WaypointArgumentType.get((CommandContext)commandContext);
            if (RouteCommand.mc.field_1687 == null || !RouteCommand.inCurrentDimension(((Dimension)waypoint.dimension.get()).name())) {
                this.warning("Choose a waypoint from your current dimension.", new Object[0]);
                return 0;
            }
            class_2338 class_23382 = waypoint.getPos();
            return this.route.go(class_23382.method_10263(), class_23382.method_10264(), class_23382.method_10260(), true, bl) ? 1 : 0;
        })));
    }

    private static boolean inCurrentDimension(String string) {
        class_5321 class_53212 = RouteCommand.mc.field_1687.method_27983();
        return switch (string) {
            case "Overworld" -> class_53212.equals(class_1937.field_25179);
            case "Nether" -> class_53212.equals(class_1937.field_25180);
            case "End" -> class_53212.equals(class_1937.field_25181);
            default -> false;
        };
    }
}

