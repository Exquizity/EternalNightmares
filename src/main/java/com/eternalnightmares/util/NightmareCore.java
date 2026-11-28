package com.eternalnightmares.util;

import com.eternalnightmares.EternalNightmares;
import com.eternalnightmares.compat.ExtNightmareMsg;
import com.eternalnightmares.compat.NightmareCompats;
import com.eternalnightmares.nightmares.FamiliarDimensionScript;
import com.eternalnightmares.nightmares.HappyHomeDimensionScript;
import com.eternalnightmares.nightmares.StaircaseDimensionScript;
import com.eternalnightmares.nightmares.VoidDimensionScript;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.logging.LogUtils;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import com.eternalnightmares.nightmares.data.Nightmare;

import java.util.List;
import net.minecraft.world.level.Level;

@EventBusSubscriber(modid = EternalNightmares.MODID)
public class NightmareCore {
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final List<Nightmare> NIGHTMARES = List.of( // note to self, I need to add to the list WHEN I ADD A NEW NIGHTMARE
            new HappyHomeDimensionScript(),
            new StaircaseDimensionScript(),
            new VoidDimensionScript(),
            new FamiliarDimensionScript()

    );

    public static void NightmareResultActionForPlayer(ServerPlayer player, int type) {
        FoodData food = player.getFoodData();
        if (type == 0) { // fail
            // heartbeat sfx
            player.playNotifySound(EternalNightmares.heartbeat.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            // effects
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 1, false, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 2, false, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2, false, false, false));
            food.setFoodLevel(Math.max(0, food.getFoodLevel() - 9)); // removes 4.5 bars of hunger
        } else if (type == 2) { // win
            food.setFoodLevel(Math.max(0, food.getFoodLevel() + 6));
            player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 2, 1, false, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1, false, false, false));
        }
    }

    public static void EndNightmareForPlayer(ServerPlayer player, int type) {
        // type is how the nightmare ends, 0 is lost, 1 is neutral, 2 is won
        BlockPos pos = player.getRespawnPosition();
        if (pos == null) {
            return;
        }

        player.teleportTo(player.server.overworld(), pos.getX(), pos.getY(), pos.getZ(), player.getYRot(), player.getXRot());
        player.getAbilities().invulnerable = false;
        player.onUpdateAbilities();
        NightmareResultActionForPlayer(player, type);
    }

    public static void NightmareTimeoutForPlayer(ServerPlayer player, Nightmare selected) {
        if (!player.level().dimension().location().toString().equals(selected.data().target())) { // (if players current dimension != the nightmare data's target)
            return;
        }

        int type = 0; // default is loss
        if (selected.data().neutral()) { // is nightmare neutral
            type = 1;
        } else {
            if (!selected.data().timeoutIsLoss()) { // is timeoutIsLoss false
                type = 2;
            }
        }

        EndNightmareForPlayer(player, type);
    }

    public static void StartNightmareForPlayer(ServerPlayer player) {
        if (NIGHTMARES.isEmpty()) { // this should never happen anyway
            return;
        }

        Nightmare selected = NIGHTMARES.get(player.getRandom().nextInt(NIGHTMARES.size()));

        // take the player to the dimension 2 ticks after waking up
        Scheduler.schedule(2, () -> {
            String ext = NightmareCompats.activeMod(player); // ext = external mod
            String messaged = ExtNightmareMsg.remove(player);
            String externalnightmare = ext != null ? ext : messaged;
            if (externalnightmare != null) {
                LOGGER.info("Cancelling nightmare because another compatible mod is taking over > {}", externalnightmare);
                return;
            }
            // This code up here ^^ handles cancelling the nightmare if a compatible mod triggers their own nightmare

            ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(selected.data().target()));
            ServerLevel dimension = player.server.getLevel(key);
            if (dimension == null) {
                LOGGER.error("nightmare dimension was null");
                return;
            }
            // take player to the dimension
            player.teleportTo(dimension, player.getX(), selected.data().spawnY(), player.getZ(), player.getYRot(), player.getXRot());

            selected.Main(player); // starts the nightmares main func
            player.getAbilities().invulnerable = true;
            player.onUpdateAbilities(); // makes ^^ happen

            Scheduler.schedule(selected.data().duration() * 20, () -> { // schedule NightmareTimeoutForPlayer after nightmare data duration * 20 (ticks)
                NightmareTimeoutForPlayer(player, selected);
            });

        });
    }

    public static boolean IsPlayerInNightmare(Player player) {
        // Is the player in a nightmare (duh)
        String dimension = player.level().dimension().location().toString();

        for (Nightmare nightmare : NIGHTMARES) {
            if (nightmare.data().target().equals(dimension)) {
                return true;
            }
        }

        return false;
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        String from = event.getFrom().location().toString();
        boolean leftOwnNightmare = false;

        for (Nightmare nightmare : NIGHTMARES) {
            if (nightmare.data().target().equals(from)) {
                leftOwnNightmare = true;
                break;
            }
        }

        if (leftOwnNightmare || NightmareCompats.activeMod(player) != null) {
            player.getAbilities().invulnerable = false;
            player.onUpdateAbilities();
        }
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) { // cancel block breaking in nightmares
        if (IsPlayerInNightmare(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) { // cancel block placing in nightmares
        if (event.getEntity() instanceof Player player && IsPlayerInNightmare(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) { // cancel right clicking
        if (!IsPlayerInNightmare(event.getEntity())) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) { // ^^^^^^^^^ (but for items)
        if (!IsPlayerInNightmare(event.getEntity())) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        // Runs the Tick() in the nightmare dimension if the option is enabled + they are actually there
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            String dimension = player.serverLevel().dimension().location().toString();

            for (Nightmare nightmare : NIGHTMARES) {
                if (nightmare.data().target().equals(dimension) && nightmare.data().containsTickFunction()) {
                    nightmare.Tick(player);
                }
            }
        }
    }
}
