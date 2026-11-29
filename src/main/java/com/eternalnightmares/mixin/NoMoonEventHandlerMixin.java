package com.eternalnightmares.mixin;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.mcreator.nomoon.procedures.EventHandlerProcedure", remap = false)
public class NoMoonEventHandlerMixin {
    @Inject(
            method = "onPlayerTick",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private static void eternalnightmares$skipOwnDimensions(PlayerTickEvent.Post event, CallbackInfo ci) {
        if (event.getEntity().level().dimension().location().getNamespace().equals("eternalnightmares")) {
            ci.cancel();
        }
    }
}
