package com.eternalnightmares.compat;

import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ExtNightmareMsg {
    private record Message(String modId, long tick) {}
    private static final Map<UUID, Message> MESSAGES = new HashMap<>();
    private ExtNightmareMsg() {}

    public static void report(Player player, String modId) {
        MESSAGES.put(player.getUUID(), new Message(modId, player.level().getGameTime()));
    }

    public static String remove(Player player) {
        Message msg = MESSAGES.remove(player.getUUID());
        if (msg == null) {
            return null;
        }
        if (player.level().getGameTime() - msg.tick() > 40) {
            return null;
        }
        return msg.modId();
    }
}
