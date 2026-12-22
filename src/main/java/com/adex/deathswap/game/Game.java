package com.adex.deathswap.game;

import com.adex.deathswap.Deathswap;
import com.adex.deathswap.config.SettingKey;
import com.adex.deathswap.config.SettingsManager;
import com.adex.deathswap.util.Util;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.GameMode;
import org.bukkit.GameRules;
import org.bukkit.Location;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Random;

@SuppressWarnings("UnstableApiUsage")
public class Game {

    private final SettingsManager settingsManager;

    private final HashMap<Player, Location> respawnTeleports;

    private final Random random;

    private final Tag<BlockType> invalidSpawns;
    private final Tag<EntityType> removeOnSwap;

    private final ArrayList<Player> players;
    private final ArrayList<Player> dead;
    private final ArrayList<Player> nonParticipants;

    /**
     * Must be false when players are teleported to starting locations!
     * <p>
     * Otherwise, players from other dimensions will not be teleported if allowDimensionChange is false
     */
    private boolean isOn;


    private int untilSwap = -1;

    // game settings
    // the value of these is only updated when a new round starts

    private int spawnSize = 50_000;

    private int minSwapCooldown = 60 * 20;
    private int maxSwapCooldown = 180 * 20;

    private int startTime = 10_000; // negative value => don't modify time

    private boolean allowDimensionChange = false;
    private boolean removeEntities = true;
    private boolean showLocatorBar = false;
    private boolean instantRespawn = false;

    public Game(SettingsManager settingsManager) {
        this.settingsManager = settingsManager;

        respawnTeleports = new HashMap<>();

        random = new Random();

        invalidSpawns = getInvalidSpawns();
        removeOnSwap = getRemoveOnTeleport();

        players = new ArrayList<>();
        dead = new ArrayList<>();
        nonParticipants = new ArrayList<>();

        isOn = false;
    }

    @SuppressWarnings("PatternValidation")
    private Tag<BlockType> getInvalidSpawns() {
        TagKey<BlockType> key = TagKey.create(RegistryKey.BLOCK, Key.key(Deathswap.NAME_LOWER_CASE, "invalid_spawns"));
        Registry<BlockType> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.BLOCK);

        return registry.getTag(key);
    }

    @SuppressWarnings("PatternValidation")
    private Tag<EntityType> getRemoveOnTeleport() {
        TagKey<EntityType> key = TagKey.create(RegistryKey.ENTITY_TYPE, Key.key(Deathswap.NAME_LOWER_CASE, "remove_on_swap"));
        Registry<EntityType> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENTITY_TYPE);

        return registry.getTag(key);
    }

    public boolean isOn() {
        return isOn;
    }

    public boolean canStart() {
        return !isOn && players.size() >= 2;
    }

    public void start(World world) {
        loadSettings();

        init(world);
    }

    public void tick() {
        if (!isOn) return;

        if (--untilSwap <= 0) swap();
    }

    public int nextSwapCooldown() {
        return minSwapCooldown + random.nextInt(maxSwapCooldown - minSwapCooldown + 1);
    }

    private Vector3d randomValidStartPos(Random random, World world) {
        int x, y, z;
        while (true) {
            x = random.nextInt(spawnSize) - spawnSize / 2;
            z = random.nextInt(spawnSize) - spawnSize / 2;
            y = world.getHighestBlockYAt(x, z);

            Block block = world.getBlockAt(x, y, z);
            TypedKey<BlockType> key = TypedKey.create(RegistryKey.BLOCK, block.getType().key());

            if (!Util.doesTagContain(block.getType().key(), RegistryKey.BLOCK, invalidSpawns)) break;
        }

        return new Vector3d(x + 0.5d, y + 1, z + 0.5d);
    }

    private Location randomStartLocation(Random random, Location current, World world) {
        Vector3d pos = randomValidStartPos(random, world);

        return new Location(world, pos.x, pos.y, pos.z, current.getYaw(), current.getPitch());
    }

    private void init(World world) {
        respawnTeleports.clear();
        removeTeleportingEntities();
        resetSwapCooldown();

        Collections.shuffle(players);

        for (Player player : players) {
            teleport(player, randomStartLocation(random, player.getLocation(), world));
            player.setGameMode(GameMode.SURVIVAL);
        }

        world.setTime(startTime);
        isOn = true;
    }

    /**
     * Stops the current round and makes all dead players participants
     */
    public void reset() {
        isOn = false;
        players.addAll(dead);
        dead.clear();
    }

    /**
     * Stops the current round and removes all players and spectators from the game
     */
    public void clear() {
        isOn = false;

        players.clear();
        dead.clear();
        nonParticipants.clear();
        respawnTeleports.clear();
    }

    public void loadSettings() {
        spawnSize = settingsManager.getInt(SettingKey.SPAWN_SIZE);

        minSwapCooldown = settingsManager.getInt(SettingKey.MIN_SWAP_COOLDOWN);
        maxSwapCooldown = settingsManager.getInt(SettingKey.MAX_SWAP_COOLDOWN);

        startTime = settingsManager.getInt(SettingKey.START_TIME);


        allowDimensionChange = settingsManager.getBoolean(SettingKey.ALLOW_DIMENSION_CHANGE);
        removeEntities = settingsManager.getBoolean(SettingKey.REMOVE_ENTITIES);
        showLocatorBar = settingsManager.getBoolean(SettingKey.SHOW_LOCATOR_BAR);
        instantRespawn = settingsManager.getBoolean(SettingKey.INSTANT_RESPAWN);

        updateGameRules();
    }

    public void updateGameRules() {
        if (players.isEmpty()) return;
        World world = players.getFirst().getWorld();

        world.setGameRule(GameRules.LOCATOR_BAR, showLocatorBar);
        world.setGameRule(GameRules.IMMEDIATE_RESPAWN, instantRespawn);
    }

    public void resetSwapCooldown() {
        untilSwap = nextSwapCooldown();
    }

    public void swap() {
        removeTeleportingEntities();

        int playerCount = players.size();

        ArrayList<Location> locations = new ArrayList<>(playerCount + 1);

        for (Player player : players) locations.add(player.getLocation());
        locations.add(players.getFirst().getLocation());

        for (int i = 0; i < playerCount; i++) {
            Location source = locations.get(i);
            Location destination = locations.get(i + 1);

            Location teleportLocation = new Location(destination.getWorld(), destination.x(), destination.y(), destination.z(), source.getYaw(), source.getPitch());

            teleport(players.get(i), teleportLocation);
        }

        resetSwapCooldown();
    }

    private void teleport(Player player, Location location) {
        player.teleportAsync(location);
    }

    public void playerDied(Player player) {
        if (!isOn) return;

        if (players.remove(player)) {
            dead.add(player);
            playerBecameDead(player);
        }

        if (isOver()) {
            if (!players.isEmpty()) {
                endGame(players.getFirst());
            } else {
                endGame(null);
            }
        }
    }

    public void playerRespawn(PlayerRespawnEvent event) {
        Location location = respawnTeleports.remove(event.getPlayer());
        if (location != null) {
            event.setRespawnLocation(location);
        }
    }

    /**
     * If `winner` is null, will not display any message on the players
     *
     * @param winner winner to be displayed on everyone's screen.
     */
    public void endGame(@Nullable Player winner) {
        if (winner != null) {
            displayWinMessages(winner);

            //TODO: add scoreboard
        }

        reset();
    }

    private void displayWinMessages(Player winner) {
        MiniMessage mm = MiniMessage.miniMessage();

        Title forWinner = Title.title(mm.deserialize("<white>ROUND ENDED</white>"),
                mm.deserialize("<green>YOU WON!</green>"));

        winner.showTitle(forWinner);


        Title forOthers = Title.title(mm.deserialize("<white>ROUND ENDED</white>"),
                mm.deserialize("<green>" + winner.getName() + " WON!</green>"));

        ArrayList<Player> others = new ArrayList<>(players);
        others.remove(winner);
        others.addAll(dead);
        others.addAll(nonParticipants);

        for (Player player : others)
            player.showTitle(forOthers);
    }

    public boolean isOver() {
        return players.size() < 2;
    }

    private void playerBecameDead(Player player) {
        player.setGameMode(GameMode.SPECTATOR);

        respawnTeleports.put(player, player.getLocation());
    }

    private void playerBecameSpectator(Player player) {
        player.setGameMode(GameMode.SPECTATOR);
    }

    public void playerJoined(Player player) {
        if (isOn) {
            dead.add(player);
            playerBecameSpectator(player);

        } else players.add(player);
    }

    public void playerLeft(Player player) {
        nonParticipants.remove(player);

        if (isOn && players.contains(player)) playerDied(player);
        else players.remove(player);
    }

    public void joinGame(Player player) {
        nonParticipants.remove(player);
        playerJoined(player);
    }

    public void leaveGame(Player player) {
        playerLeft(player);
        nonParticipants.add(player);

        playerBecameSpectator(player);
    }

    public void playerTeleported(PlayerTeleportEvent event) {
        if (allowDimensionChange || !isOn) return;

        Player player = event.getPlayer();
        if (!players.contains(player)) return;

        Location from = event.getFrom();
        Location to = event.getTo();

        if (from.getWorld() != to.getWorld()) event.setCancelled(true);
    }

    public boolean isPlaying(Player player) {
        return players.contains(player);
    }

    public boolean isDead(Player player) {
        return dead.contains(player);
    }

    public boolean isSpectating(Player player) {
        return nonParticipants.contains(player);
    }


    /**
     * Removes teleporting entities (like ender pearls) of participating players
     */
    private void removeTeleportingEntities() {
        if (!removeEntities || players.isEmpty()) return;

        World world = players.getFirst().getWorld();
        for (Entity entity : world.getEntities()) {
            EntityType type = entity.getType();
            if (type != EntityType.PLAYER && Util.doesTagContain(type, RegistryKey.ENTITY_TYPE, removeOnSwap)) {
                entity.remove();
            }
        }
    }


    public void setSpawnSize(int spawnSize) {
        this.spawnSize = spawnSize;
    }
}
