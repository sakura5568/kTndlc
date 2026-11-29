package com.ktndlc.client.mixin;

import com.ktndlc.client.KTndlcClient;
import com.ktndlc.client.module.impl.AtmosphereModule;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true)
    private static void ktndlc$tintFog(Camera camera, float tickDelta, ClientWorld world,
                                        int clampedViewDistance, float skyDarkness,
                                        CallbackInfoReturnable<Vector4f> cir) {
        if (KTndlcClient.MODULES == null || !KTndlcClient.MODULES.enabled("Atmosphere") || !AtmosphereModule.tintFog) return;
        int rgb = AtmosphereModule.fogColor;
        Vector4f original = cir.getReturnValue();
        float r = ((rgb >> 16) & 255) / 255.0f;
        float g = ((rgb >> 8) & 255) / 255.0f;
        float b = (rgb & 255) / 255.0f;
        cir.setReturnValue(new Vector4f(r, g, b, original.w()));
    }

    @ModifyVariable(method = "applyFog", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static float ktndlc$fogDistance(float viewDistance) {
        if (KTndlcClient.MODULES == null || !KTndlcClient.MODULES.enabled("Atmosphere") || !AtmosphereModule.changeDistance) return viewDistance;
        return Math.max(4.0f, viewDistance / AtmosphereModule.density);
    }
}
