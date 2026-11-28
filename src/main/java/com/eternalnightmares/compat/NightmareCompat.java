package com.eternalnightmares.compat;

import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

public interface NightmareCompat {
    String modid();
    boolean IsPlayerInExternalNightmare(Player player);
    default boolean IsModLoaded() {
        return ModList.get().isLoaded(modid());
    }
}
