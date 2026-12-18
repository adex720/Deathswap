package com.adex.deathswap.command;

import com.adex.deathswap.Deathswap;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;

public class CommandStart {

    public static int start(CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.getSource().getSender();

        Entity executor = context.getSource().getExecutor();
        if (executor == null) {
            sender.sendMessage("Failed to get world to play the game in");
            return Command.SINGLE_SUCCESS;
        }

        Deathswap.getGame().start(executor.getWorld());
        sender.sendMessage("Started game");

        return Command.SINGLE_SUCCESS;
    }
}
