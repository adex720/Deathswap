package com.adex.deathswap.util;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.tag.Tag;
import net.kyori.adventure.key.Key;
import org.bukkit.Keyed;

public class Util {

    public static <T extends Keyed> boolean doesTagContain(T value, RegistryKey<T> registryKey, Tag<T> tag) {
        return tag.contains(TypedKey.create(registryKey, value.key()));
    }

    public static <T extends Keyed> boolean doesTagContain(Key key, RegistryKey<T> registryKey, Tag<T> tag) {
        return tag.contains(TypedKey.create(registryKey, key));
    }

}
