package com.eternalnightmares.compat.thebrokenscript;

import com.eternalnightmares.compat.NightmareCompat;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.Set;

public class TBSNightmareCompat implements NightmareCompat {
    private static final Set<ResourceLocation> Nightmare_Dimensions = Set.of(
            ResourceLocation.parse("thebrokenscript:library"),
            ResourceLocation.parse("thebrokenscript:concrete"),
            ResourceLocation.parse("thebrokenscript:limbo"),
            ResourceLocation.parse("thebrokenscript:nothing")
    ); // ^^ the list of tbs nightmare dimensions

    @Override
    public String modid() {
        return "thebrokenscript";
    }

    @Override
    public boolean IsPlayerInExternalNightmare(Player player) {
        return Nightmare_Dimensions.contains(player.level().dimension().location());
    }

    public static boolean IsNightmareDimension(ResourceKey<Level> key) {
        return Nightmare_Dimensions.contains(key.location());
    }
}
