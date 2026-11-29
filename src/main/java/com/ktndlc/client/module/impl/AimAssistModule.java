package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Smoothly assists the player's view toward the closest valid player while attack is held. */
public final class AimAssistModule extends ClientModule {
    public static float range = 4.5f;
    public static float fieldOfView = 45.0f;
    public static float strength = 5.0f;
    public static boolean requireAttackKey = true;

    public AimAssistModule() {
        super("AimAssist", "Smoothly assists aim toward nearby players", Category.COMBAT);
    }

    @Override public void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        if (requireAttackKey && !client.options.attackKey.isPressed()) return;

        PlayerEntity player = client.player;
        double maxDistanceSq = range * range;
        double maxAngle = Math.max(1.0, Math.min(180.0, fieldOfView)) * 0.5;
        PlayerEntity best = null;
        double bestAngle = maxAngle;
        Vec3d eyes = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0f).normalize();

        for (PlayerEntity candidate : client.world.getPlayers()) {
            if (candidate == player || !candidate.isAlive() || candidate.isSpectator() || !player.canSee(candidate)) continue;
            if (player.squaredDistanceTo(candidate) > maxDistanceSq) continue;
            Vec3d direction = candidate.getBoundingBox().getCenter().subtract(eyes).normalize();
            double dot = MathHelper.clamp(look.dotProduct(direction), -1.0, 1.0);
            double angle = Math.toDegrees(Math.acos(dot));
            if (angle < bestAngle) {
                bestAngle = angle;
                best = candidate;
            }
        }
        if (best == null) return;

        Vec3d target = best.getBoundingBox().getCenter().subtract(eyes);
        double horizontal = Math.sqrt(target.x * target.x + target.z * target.z);
        float desiredYaw = (float)(Math.toDegrees(Math.atan2(target.z, target.x)) - 90.0);
        float desiredPitch = (float)-Math.toDegrees(Math.atan2(target.y, horizontal));
        float factor = MathHelper.clamp(strength / 20.0f, 0.01f, 0.5f);
        player.setYaw(player.getYaw() + MathHelper.wrapDegrees(desiredYaw - player.getYaw()) * factor);
        player.setPitch(MathHelper.clamp(player.getPitch() + (desiredPitch - player.getPitch()) * factor, -90.0f, 90.0f));
    }
}
