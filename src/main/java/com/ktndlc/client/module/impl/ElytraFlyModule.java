package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;

/** Client-side elytra steering; servers may limit or correct modified movement. */
public final class ElytraFlyModule extends ClientModule {
    public static float horizontalSpeed = 1.05f;
    public static float verticalSpeed = 0.08f;

    public ElytraFlyModule() { super("ElytraFly", "Adjusts horizontal and vertical steering while gliding", Category.MOVEMENT); }

    @Override public void onTick(MinecraftClient client) {
        if (client.player == null || !client.player.isFallFlying()) return;
        var player = client.player;
        var velocity = player.getVelocity();
        double yaw = Math.toRadians(player.getYaw());
        double forward = player.input.movementForward;
        double sideways = player.input.movementSideways;
        double length = Math.sqrt(forward * forward + sideways * sideways);
        double vx = velocity.x;
        double vz = velocity.z;
        if (length > 0.01) {
            forward /= length;
            sideways /= length;
            double wishX = -Math.sin(yaw) * forward + Math.cos(yaw) * sideways;
            double wishZ = Math.cos(yaw) * forward + Math.sin(yaw) * sideways;
            vx = wishX * horizontalSpeed;
            vz = wishZ * horizontalSpeed;
        }
        double vy = velocity.y;
        if (client.options.jumpKey.isPressed()) vy = verticalSpeed;
        else if (client.options.sneakKey.isPressed()) vy = -verticalSpeed;
        player.setVelocity(vx, vy, vz);
    }
}
