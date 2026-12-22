package com.adex.deathswap.config;

public enum SettingKey {

    SPAWN_SIZE("spawn-size", 10_000, 0, 1_000_000),

    MIN_SWAP_COOLDOWN("min-swap-cooldown", 1 * 60 * 20, 0, 15 * 60 * 20),
    MAX_SWAP_COOLDOWN("max-swap-cooldown", 3 * 60 * 20, 5 * 20, 15 * 60 * 20),

    START_TIME("start_time", 10_000, -1, 24_000),


    ALLOW_DIMENSION_CHANGE("allow_dimension_change", false),
    REMOVE_ENTITIES("remove_entities", true),
    SHOW_LOCATOR_BAR("show_locator_bar", false),
    INSTANT_RESPAWN("instant_respawn", false);

    public final String name;
    public final Type type;

    public final Object defaultValue;
    public final int minValue;
    public final int maxValue;

    SettingKey(String name, Type type, int defaultValue, int minValue, int maxValue) {
        if (defaultValue < minValue || defaultValue > maxValue) {
            throw new IllegalArgumentException("Invalid bounds for " + name);
        }

        this.name = name;
        this.type = type;
        this.defaultValue = defaultValue;
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    SettingKey(String name, Type type, Object defaultValue) {
        this.name = name;
        this.type = type;
        this.defaultValue = defaultValue;
        this.minValue = type.defaultMin;
        this.maxValue = type.defaultMax;
    }

    SettingKey(String name, int defaultValue, int minValue, int maxValue) {
        this(name, Type.INT, defaultValue, minValue, maxValue);
    }

    SettingKey(String name, boolean defaultValue) {
        this(name, Type.BOOLEAN, defaultValue);
    }


    public int clamp(int value) {
        return Math.max(minValue, Math.min(maxValue, value));
    }


    public enum Type {

        INT(Integer.MIN_VALUE, Integer.MAX_VALUE),
        BOOLEAN(0, 1);

        public final int defaultMin;
        public final int defaultMax;

        Type(int defaultMin, int defaultMax) {
            this.defaultMin = defaultMin;
            this.defaultMax = defaultMax;
        }

    }

}
