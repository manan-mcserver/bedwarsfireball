package com.bedwarsfireball;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;

public class FireballCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("fireball")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("give")
                    .then(Commands.argument("targets", EntityArgument.players())
                        .executes(ctx -> give(ctx, 1))
                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 64))
                            .executes(ctx -> give(ctx, IntegerArgumentType.getInteger(ctx, "count"))))))));
    }

    private static int give(CommandContext<CommandSourceStack> ctx, int count) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(ctx, "targets");

        for (ServerPlayer player : players) {
            ItemStack stack = new ItemStack(ExampleMod.BEDWARS_FIREBALL, count);
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }

        ctx.getSource().sendSuccess(
            () -> Component.literal("Gave " + count + " Fireball to " + players.size() + " player(s)"),
            true
        );
        return players.size();
    }
}
