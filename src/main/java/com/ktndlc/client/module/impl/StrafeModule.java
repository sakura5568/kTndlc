package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;

/** Adds configurable air-control acceleration based on directional input. */
public final class StrafeModule extends ClientModule {
    public static float acceleration = 0.025f;
    public StrafeModule() { super("Strafe", "Adds configurable directional air control", Category.MOVEMENT); }

    @Override public void onTick(MinecraftClient client) {
        if (client.player == null || client.player.isOnGround() || client.player.isFallFlying()) return;
        var player = client.player;
        double forward = player.input.movementForward;
        double sideways = player.input.movementSideways;
        double length = Math.sqrt(forward * forward + sideways * sideways);
        if (length < 0.01) return;
        forward /= length;
        sideways /= length;
        double yaw = Math.toRadians(player.getYaw());
        double wishX = -Math.sin(yaw) * forward + Math.cos(yaw) * sideways;
        double wishZ = Math.cos(yaw) * forward + Math.sin(yaw) * sideways;
        var velocity = player.getVelocity();
        player.setVelocity(velocity.x + wishX * acceleration, velocity.y, velocity.z + wishZ * acceleration);
    }
}
