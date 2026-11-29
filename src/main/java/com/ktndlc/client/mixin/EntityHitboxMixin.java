package com.ktndlc.client.mixin;

import com.ktndlc.client.KTndlcClient;
import com.ktndlc.client.module.impl.HitboxModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Expands client-side bounding boxes only; the server still validates attack reach. */
@Mixin(Entity.class)
public abstract class EntityHitboxMixin {
    @Inject(method = "getBoundingBox", at = @At("RETURN"), cancellable = true)
    private void ktndlc$expandHitbox(CallbackInfoReturnable<Box> cir) {
        Entity entity = (Entity) (Object) this;
        if (!(entity instanceof LivingEntity living)) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || living == client.player || living.isRemoved()) return;
        if (KTndlcClient.MODULES == null || !KTndlcClient.MODULES.enabled("Hitbox")) return;
        if (HitboxModule.playersOnly && !(living instanceof PlayerEntity)) return;
        float amount = Math.max(0.0f, Math.min(1.0f, HitboxModule.expansion));
        if (amount <= 0.0f) return;
        cir.setReturnValue(cir.getReturnValue().expand(amount, amount * 0.5, amount));
    }
}
