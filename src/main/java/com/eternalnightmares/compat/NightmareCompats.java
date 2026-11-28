package com.eternalnightmares.compat;

import com.eternalnightmares.compat.thebrokenscript.TBSNightmareCompat;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public final class NightmareCompats {
    public static final List<NightmareCompat> compats = List.of(
            new TBSNightmareCompat()
    );

    private NightmareCompats() {

    }

    public static String activeMod(Player player) {
        for (NightmareCompat compat : compats) {
            if (compat.IsModLoaded() && compat.IsPlayerInExternalNightmare(player)) {
                return compat.modid();
            }
        }

        return null;
    }
}
