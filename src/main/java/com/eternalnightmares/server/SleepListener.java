package com.eternalnightmares.server;

import com.eternalnightmares.Config;
import com.eternalnightmares.EternalNightmares;
import com.eternalnightmares.compat.NightmareCompats;
import com.eternalnightmares.compat.nomoon.NoMoonCompat;
import com.eternalnightmares.util.NightmareCore;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

@EventBusSubscriber(modid = EternalNightmares.MODID)
public class SleepListener {
    public static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void PlayerWakesUp(PlayerWakeUpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) { // it has to be a server player
            return;
        }

        LOGGER.info("Player woke up.");

        if (!player.isSleepingLongEnough()) {
            return; // cant start if you stop sleeping early
        }

        if (NightmareCore.IsPlayerInNightmare(player)) {
            return; // cant start if youre somehow already in a nightmare
        }

        if (NightmareCompats.activeMod(player) != null) {
            return; // cant start if youre in a different mod's nightmare (if has compat)
        }

        if (!Config.NIGHTMARES_ENABLED.get()) {
            LOGGER.info("Nightmares cannot trigger because the config has it off");
            return;
        }

        if (player.getRandom().nextInt(100) < Config.NIGHTMARE_CHANCE.get()) { // roll below chance % -> nightmare starts
            LOGGER.info("Nightmare chance roll succeeded");
            NightmareCore.StartNightmareForPlayer(player);
        } else {
            LOGGER.info("Nightmare chance roll failed");
        }
    }

    @SubscribeEvent
    public static void PlayerTriesToSleep(CanPlayerSleepEvent event) {
        if (event.getProblem() != null || event.getVanillaProblem() != null) {
            return;
        }

        ServerPlayer player = event.getEntity();

        if (NoMoonCompat.IsChaoticNight(player.level())) {
            event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
            player.displayClientMessage(Component.translatable("eternalnightmares.message.cannot_sleep.scared"), true);
            return;
        }
    }
}