package com.adex.deathswap.command;

import com.adex.deathswap.Deathswap;
import com.adex.deathswap.config.SettingsManager;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;

import java.util.function.Supplier;

public class CommandManager {

    private static final LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(Deathswap.NAME_LOWER_CASE);

    private static final LiteralArgumentBuilder<CommandSourceStack> start = Commands.literal("start");
    private static final LiteralArgumentBuilder<CommandSourceStack> reset = Commands.literal("reset");

    private static final LiteralArgumentBuilder<CommandSourceStack> clear = Commands.literal("clear"); // reset leaderboard

    private static final LiteralArgumentBuilder<CommandSourceStack> join = Commands.literal("join");
    private static final LiteralArgumentBuilder<CommandSourceStack> leave = Commands.literal("leave");


    private static void initialize(Supplier<SettingsManager> settingsSupplier) {
        root
                .then(start.executes(CommandStart::start))
                .then(CommandSettings.createSettingsBranch(settingsSupplier));
    }

    public static void register(Commands registrar, Supplier<SettingsManager> settingsSupplier) {
        Deathswap.LOGGER.info("Registering commands for {}", Deathswap.NAME);
        initialize(settingsSupplier);

        registrar.register(root.build());
    }

}
