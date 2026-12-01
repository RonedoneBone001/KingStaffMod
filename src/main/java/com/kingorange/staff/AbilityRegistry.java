package com.kingorange.staff;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;

public final class AbilityRegistry {
    private static final Map<Item, Ability> ABILITIES = new LinkedHashMap<>();

    private AbilityRegistry() {}

    public static void register(Item item, Ability ability) {
        if (item == null || ability == null) throw new IllegalArgumentException("Ability registration cannot contain nulls");
        if (ABILITIES.put(item, ability) != null) {
            throw new IllegalStateException("Duplicate staff ability registration for " + item);
        }
    }

    public static Ability get(Item item) {
        return ABILITIES.get(item);
    }

    public static Map<Item, Ability> all() {
        return Collections.unmodifiableMap(ABILITIES);
    }
}
