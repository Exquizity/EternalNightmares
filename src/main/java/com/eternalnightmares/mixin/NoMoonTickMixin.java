package com.eternalnightmares.mixin;

import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.mcreator.nomoon.procedures.WorldTickProcedure", remap = false)
public class NoMoonTickMixin {
    @Inject(
            method = "onWorldTick",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private static void eternalnightmares$skipOwnDimensions(LevelTickEvent.Post event, CallbackInfo ci) {
        if (event.getLevel().dimension().location().getNamespace().equals("eternalnightmares")) {
            ci.cancel();
        }
    }
}
