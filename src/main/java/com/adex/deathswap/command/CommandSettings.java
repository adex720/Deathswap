package com.adex.deathswap.command;

import com.adex.deathswap.config.SettingKey;
import com.adex.deathswap.config.SettingsManager;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.function.Supplier;

public class CommandSettings {

    public static LiteralArgumentBuilder<CommandSourceStack> createSettingsBranch(Supplier<SettingsManager> settingsSupplier) {

        // set
        LiteralArgumentBuilder<CommandSourceStack> setNode = Commands.literal("set");
        for (SettingKey key : SettingKey.values()) {
            LiteralArgumentBuilder<CommandSourceStack> keyBranch = Commands.literal(key.name);

            switch (key.type) {
                case SettingKey.Type.BOOLEAN -> keyBranch.then(
                        Commands.argument("value", BoolArgumentType.bool())
                                .executes(ctx -> {

                                    boolean value = BoolArgumentType.getBool(ctx, "value");
                                    settingsSupplier.get().set(key, value);

                                    ctx.getSource().getSender().sendMessage(Component.text(
                                            "Set " + key.name + " to " + value, NamedTextColor.GREEN));
                                    return Command.SINGLE_SUCCESS;
                                })
                );

                case SettingKey.Type.INT -> keyBranch.then(
                        Commands.argument("value", IntegerArgumentType.integer(key.minValue, key.maxValue))
                                .suggests((_, builder) -> {
                                    int current = settingsSupplier.get().getInt(key);
                                    int defaultValue = (int) key.defaultValue;

                                    builder.suggest(String.valueOf(current));
                                    if (defaultValue != current) {
                                        builder.suggest(String.valueOf(defaultValue));
                                    }

                                    return builder.buildFuture();
                                })
                                .executes(ctx -> {
                                    int val = IntegerArgumentType.getInteger(ctx, "value");
                                    settingsSupplier.get().set(key, val);

                                    ctx.getSource().getSender().sendMessage(Component.text(
                                            "Set " + key.name + " to " + val, NamedTextColor.GREEN));
                                    return Command.SINGLE_SUCCESS;
                                })
                );
            }

            setNode.then(keyBranch);
        }

        // get
        LiteralArgumentBuilder<CommandSourceStack> getNode = Commands.literal("get");
        for (SettingKey key : SettingKey.values()) {
            getNode.then(Commands.literal(key.name).executes(ctx -> {

                Object current = key.type == SettingKey.Type.INT ? settingsSupplier.get().getInt(key) : settingsSupplier.get().getBoolean(key);

                ctx.getSource().getSender().sendMessage(Component.text(
                        key.name + " = " + current, NamedTextColor.AQUA));
                return Command.SINGLE_SUCCESS;
            }));
        }

        // reload
        LiteralArgumentBuilder<CommandSourceStack> reloadNode = Commands.literal("reload")
                .executes(ctx -> {
                    settingsSupplier.get().reload();
                    ctx.getSource().getSender().sendMessage(Component.text(
                            "Reloaded settings from config.yml.", NamedTextColor.GREEN));
                    return Command.SINGLE_SUCCESS;
                });

        return Commands.literal("settings")
                .then(setNode)
                .then(getNode)
                .then(reloadNode);
    }
}
