package com.adex.deathswap.command;

import com.adex.deathswap.Deathswap;
import com.adex.deathswap.game.Game;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;

public class GameCommands {

    public static int start(CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.getSource().getSender();

        Entity executor = context.getSource().getExecutor();
        if (executor == null) {
            sender.sendMessage("Failed to get world to play the game in");
            return Command.SINGLE_SUCCESS;
        }

        Game game = Deathswap.getGame();

        if (game.isOn()) {
            sender.sendMessage("You cannot start a new game when one is already active!");

        } else if (!game.canStart()) {
            sender.sendMessage("At least 2 players are required to start a game!");

        } else {
            game.start(executor.getWorld());
            sender.sendMessage("Started game");
        }

        return Command.SINGLE_SUCCESS;
    }

    public static int reset(CommandContext<CommandSourceStack> context) {

        return Command.SINGLE_SUCCESS;
    }

    public static int clear(CommandContext<CommandSourceStack> context) {

        return Command.SINGLE_SUCCESS;
    }

    public static int join(CommandContext<CommandSourceStack> context) {

        return Command.SINGLE_SUCCESS;
    }

    public static int leave(CommandContext<CommandSourceStack> context) {

        return Command.SINGLE_SUCCESS;
    }
}
