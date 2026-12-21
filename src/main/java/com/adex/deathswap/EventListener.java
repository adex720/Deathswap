package com.adex.deathswap;

import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;

public class EventListener implements Listener {

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Deathswap.getGame().playerJoined(event.getPlayer());
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        Deathswap.getGame().playerLeft(event.getPlayer());
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Deathswap.getGame().playerDied(event.getPlayer());
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Deathswap.getGame().playerRespawn(event);
    }

    @EventHandler
    public void onServerTickEnd(ServerTickEndEvent event) {
        Deathswap.getGame().tick();
    }

    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Deathswap.LOGGER.info("event: {}", event.getTo().y());
        Deathswap.getGame().playerTeleported(event);
    }
}
