package com.eternalnightmares.nightmares;

import com.eternalnightmares.EternalNightmares;
import com.eternalnightmares.compat.ExtNightmareMsg;
import com.eternalnightmares.compat.NightmareCompats;
import com.eternalnightmares.nightmares.data.Nightmare;
import com.eternalnightmares.nightmares.data.NightmareData;
import com.eternalnightmares.util.MarkerNBT;
import com.eternalnightmares.util.Scheduler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.Optional;

public class HappyHomeDimensionScript implements Nightmare {
    boolean found = false;
    BlockPos finalpos = null;

    public static final NightmareData DEF = new NightmareData(
            "eternalnightmares:happyhome",
            30,
            true,
            false,
            15,
            true
    );

    @Override
    public NightmareData data() {
        return DEF;
    }

    @Override
    public void Main(ServerPlayer player) {
        if (NightmareCompats.activeMod(player) != null || ExtNightmareMsg.remove(player) != null) {
            return;
        }

        ServerLevel level = player.serverLevel();
        Scheduler.schedule(5, () -> {
            if (NightmareCompats.activeMod(player) != null || ExtNightmareMsg.remove(player) != null) {
                return;
            }

            Optional<BlockPos> target = BlockPos.findClosestMatch(
                    player.blockPosition(),
                    100, 100,
                    pos -> level.getBlockState(pos).is(EternalNightmares.marker.get())
            );

            if (target.isEmpty()) {
                EternalNightmares.LOGGER.warn("happyhome nightmare: no marker found");
                return;
            }

            BlockPos pos = target.get();
            player.teleportTo(level, pos.getX(), pos.getY(), pos.getZ(), player.getYRot(), player.getXRot());
        });
    }

    public void Tick(ServerPlayer player) {
        if (player.blockPosition().getY() < 19) {
            player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 3, 4, true, false, false));
        }
    }
}
