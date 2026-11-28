package com.eternalnightmares.mixin;

import com.eternalnightmares.compat.ExtNightmareMsg;
import com.eternalnightmares.compat.thebrokenscript.TBSNightmareCompat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public class TBSTeleportMixin {
    @Inject(
            method = "changeDimension(Lnet/minecraft/world/level/portal/DimensionTransition;)Lnet/minecraft/world/entity/Entity;",
            at = @At("HEAD")
    )
    private void eternalnightmares$onChangeDimension(DimensionTransition transition, CallbackInfoReturnable<Entity> cir) {
        if (TBSNightmareCompat.IsNightmareDimension(transition.newLevel().dimension())) {
            ExtNightmareMsg.report((ServerPlayer) (Object) this, "thebrokenscript");
        }
    }
}
