package com.ktndlc.client.mixin;

import com.ktndlc.client.module.impl.HitMarkerModule;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class HitMarkerAttackMixin {
    @Inject(method = "attackEntity", at = @At("TAIL"))
    private void ktndlc$onAttack(PlayerEntity player, Entity target, CallbackInfo ci) {
        HitMarkerModule.registerHit(target);
    }
}
