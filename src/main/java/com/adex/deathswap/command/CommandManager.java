package com.adex.deathswap.command;

import com.adex.deathswap.Deathswap;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;

public class CommandManager {

    private static final LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(Deathswap.NAME_LOWER_CASE);

    private static final LiteralArgumentBuilder<CommandSourceStack> start = Commands.literal("start");
    private static final LiteralArgumentBuilder<CommandSourceStack> join = Commands.literal("join");
    private static final LiteralArgumentBuilder<CommandSourceStack> leave = Commands.literal("leave");

    private static void initialize() {
        root.then(
                start.executes(CommandStart::start));
    }

    public static void register(Commands registrar) {
        Deathswap.LOGGER.info("Registering commands for {}", Deathswap.NAME);
        initialize();

        registrar.register(root.build());
    }

}
