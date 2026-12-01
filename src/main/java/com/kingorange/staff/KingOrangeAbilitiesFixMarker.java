package com.kingorange.staff;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.item.Items;

public final class KingOrangeAbilitiesFixMarker {
    private KingOrangeAbilitiesFixMarker() {}
    public static boolean supported() { return Items.REDSTONE_BLOCK != null && DustParticleOptions.RED != null; }
}
