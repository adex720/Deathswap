package com.adex.deathswap.command;

import com.adex.deathswap.config.SettingKey;
import com.adex.deathswap.config.SettingsManager;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.function.Supplier;

public class CommandSettings {

    private static RequiredArgumentBuilder<CommandSourceStack, Boolean> setBoolean(Supplier<SettingsManager> settingsSupplier, SettingKey key) {
        return Commands.argument("value", BoolArgumentType.bool())
                .executes(ctx -> {

                    boolean value = BoolArgumentType.getBool(ctx, "value");
                    settingsSupplier.get().set(key, value);

                    ctx.getSource().getSender().sendMessage(Component.text(
                            "Set " + key.name + " to " + value, NamedTextColor.GREEN));
                    return Command.SINGLE_SUCCESS;
                });
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Integer> setInt(Supplier<SettingsManager> settingsSupplier, SettingKey key) {
        return Commands.argument("value", IntegerArgumentType.integer(key.minValue, key.maxValue))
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
                });
    }

    private static LiteralArgumentBuilder<CommandSourceStack> set(Supplier<SettingsManager> settingsSupplier) {
        LiteralArgumentBuilder<CommandSourceStack> node = Commands.literal("set");

        for (SettingKey key : SettingKey.values()) {
            LiteralArgumentBuilder<CommandSourceStack> keyBranch = Commands.literal(key.name);

            switch (key.type) {
                case SettingKey.Type.BOOLEAN -> keyBranch.then(setBoolean(settingsSupplier, key));
                case SettingKey.Type.INT -> keyBranch.then(setInt(settingsSupplier, key));
            }

            node.then(keyBranch);
        }

        return node.requires(CommandManager.Permission.SETTINGS_MODIFY.req());
    }

    private static LiteralArgumentBuilder<CommandSourceStack> get(Supplier<SettingsManager> settingsSupplier) {
        LiteralArgumentBuilder<CommandSourceStack> node = Commands.literal("get");
        for (SettingKey key : SettingKey.values()) {
            node.then(Commands.literal(key.name).executes(ctx -> {
                SettingsManager settingsManager = settingsSupplier.get();

                Object current = key.type == SettingKey.Type.INT ? settingsManager.getInt(key) : settingsManager.getBoolean(key);

                ctx.getSource().getSender().sendMessage(Component.text(
                        "Value of " + key.name + " is " + current, NamedTextColor.AQUA));
                return Command.SINGLE_SUCCESS;
            }));
        }

        return node.requires(CommandManager.Permission.SETTINGS_VIEW.req());
    }

    private static LiteralArgumentBuilder<CommandSourceStack> reload(Supplier<SettingsManager> settingsSupplier) {
        return Commands.literal("reload")
                .executes(ctx -> {
                    settingsSupplier.get().reload();
                    ctx.getSource().getSender().sendMessage(Component.text(
                            "Reloaded settings from config.yml.", NamedTextColor.GREEN));
                    return Command.SINGLE_SUCCESS;
                })
                .requires(CommandManager.Permission.SETTINGS_MODIFY.req());
    }

    private static Component settingDescription(SettingsManager settings, SettingKey key) {
        return switch (key.type) {
            case SettingKey.Type.BOOLEAN -> {
                boolean value = settings.getBoolean(key);
                yield Component.text("• " + key.name + ": ", NamedTextColor.GRAY)
                        .append(Component.text(String.valueOf(value), value ? NamedTextColor.GREEN : NamedTextColor.RED))
                        .append(Component.text(" (default: " + key.defaultValue + ")", NamedTextColor.DARK_GRAY));
            }
            case SettingKey.Type.INT -> {
                String range = (key.minValue == Integer.MIN_VALUE && key.maxValue == Integer.MAX_VALUE)
                        ? ""
                        : " [" + key.minValue + "–" + key.maxValue + "]";
                yield Component.text("• " + key.name + ": ", NamedTextColor.GRAY)
                        .append(Component.text(String.valueOf(settings.getInt(key)), NamedTextColor.AQUA))
                        .append(Component.text(" (default: " + key.defaultValue + ")" + range, NamedTextColor.DARK_GRAY));
            }
        };
    }

    private static LiteralArgumentBuilder<CommandSourceStack> list(Supplier<SettingsManager> settingsSupplier) {
        return Commands.literal("list")
                .executes(ctx -> {
                    SettingsManager settings = settingsSupplier.get();
                    var sender = ctx.getSource().getSender();

                    sender.sendMessage(Component.text("=== Deathswap Settings ===", NamedTextColor.GOLD));

                    for (SettingKey key : SettingKey.values()) {
                        sender.sendMessage(settingDescription(settings, key));
                    }

                    return Command.SINGLE_SUCCESS;
                })
                .requires(CommandManager.Permission.SETTINGS_VIEW.req());
    }

    public static LiteralArgumentBuilder<CommandSourceStack> createSettingsBranch(Supplier<SettingsManager> settingsSupplier) {
        return Commands.literal("settings")
                .then(set(settingsSupplier))
                .then(get(settingsSupplier))
                .then(reload(settingsSupplier))
                .then(list(settingsSupplier));
    }
}
