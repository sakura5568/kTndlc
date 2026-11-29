package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

/** Automatically attacks a valid entity already under the crosshair. */
public final class TriggerBotModule extends ClientModule {
    public static float range = 4.5f;
    public static int delayTicks = 2;
    public static boolean playersOnly = true;
    public static boolean requireAttackKey = false;

    private int cooldown;

    public TriggerBotModule() {
        super("TriggerBot", "Attacks a valid crosshair target when the weapon is ready", Category.COMBAT);
    }

    @Override public void onDisable() { cooldown = 0; }

    @Override public void onTick(MinecraftClient client) {
        if (cooldown > 0) cooldown--;
        if (cooldown > 0 || client.player == null || client.world == null || client.interactionManager == null) return;
        if (client.currentScreen != null) return;
        if (requireAttackKey && !client.options.attackKey.isPressed()) return;
        if (!(client.crosshairTarget instanceof EntityHitResult hit)) return;

        Entity target = hit.getEntity();
        if (!target.isAlive() || target == client.player || target.isSpectator()) return;
        if (playersOnly && !(target instanceof PlayerEntity)) return;
        if (client.player.squaredDistanceTo(target) > range * range) return;
        if (client.player.getAttackCooldownProgress(0.0f) < 1.0f) return;

        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);
        cooldown = Math.max(0, Math.min(20, delayTicks));
    }
}
