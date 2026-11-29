package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

/** Uses vanilla sneaking edge-clipping when the next horizontal step has no support. */
public final class SafeWalkModule extends ClientModule {
    public SafeWalkModule() { super("SafeWalk", "Automatically crouches near unsupported edges", Category.MOVEMENT); }

    @Override public void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        var player = client.player;
        if (!player.isOnGround() || player.isFallFlying() || player.isSneaking()) return;
        double dx = player.getVelocity().x;
        double dz = player.getVelocity().z;
        if (Math.abs(dx) + Math.abs(dz) < 0.015) return;
        BlockPos support = BlockPos.ofFloored(player.getX() + dx, player.getY() - 0.6, player.getZ() + dz);
        if (client.world.getBlockState(support).isAir()) player.setSneaking(true);
        else if (!client.options.sneakKey.isPressed()) player.setSneaking(false);
    }

    @Override public void onDisable() {
        // Do not force-release sneak: the player may be holding the vanilla sneak key.
    }
}
