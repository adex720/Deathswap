package com.adex;

import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Deathswap extends JavaPlugin {

    public static final Logger LOGGER = LoggerFactory.getLogger(Deathswap.class);

    @Override
    public void onEnable() {
        // Plugin startup logic
        LOGGER.info("Initializing Deathswap");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
