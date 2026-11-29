package com.ktndlc.client.mixin;

import com.ktndlc.client.KTndlcClient;
import com.ktndlc.client.module.impl.CustomSkyModule;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void ktndlc$customSky(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Integer> cir) {
        if (KTndlcClient.MODULES != null && KTndlcClient.MODULES.enabled("CustomSky")) {
            cir.setReturnValue(CustomSkyModule.color);
        }
    }
}
