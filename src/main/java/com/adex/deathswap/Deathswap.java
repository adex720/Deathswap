package com.adex.deathswap;

import com.adex.deathswap.game.Game;
import io.papermc.paper.datapack.Datapack;
import org.bukkit.Bukkit;
import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Deathswap extends JavaPlugin {

    public static final Logger LOGGER = LoggerFactory.getLogger(Deathswap.class);

    public static final String NAME = "Deathswap";
    public static final String NAME_LOWER_CASE = NAME.toLowerCase();

    private static Game GAME = null;

    @Override
    public void onEnable() {
        LOGGER.info("Initializing {}", NAME);

        GAME = new Game();

        this.getServer().getPluginManager().registerEvents(new EventListener(), this);

        initGameRules();
    }

    @Override
    public void onDisable() {
        if (GAME == null) return;

        GAME.reset();
        GAME = null;
    }

    @Override
    public void onLoad() {
        final Datapack pack = this.getServer().getDatapackManager().getPack(this.getPluginMeta().getName() + "/provided");
        if (pack != null && pack.isEnabled()) {
            this.getSLF4JLogger().info("The datapack loaded successfully!");
        } else {
            this.getSLF4JLogger().warn("The datapack failed to load.");
        }
    }

    public static Game getGame() {
        if (GAME == null) GAME = new Game();

        return GAME;
    }

    private void initGameRules() {
        Bukkit.getScheduler().runTask(this, () ->
                this.getServer().getWorlds().forEach(this::initGameRules));
    }

    private void initGameRules(World world) {
        world.setGameRule(GameRules.LOCATOR_BAR, false);
    }
}
