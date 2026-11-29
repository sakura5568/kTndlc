package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Basic PvP aura: selects the nearest visible target in range/FOV and attacks on cooldown. */
public final class KillauraModule extends ClientModule {
    public static float range = 4.2f;
    public static float fieldOfView = 120.0f;
    public static int attackDelayTicks = 0;
    public static boolean playersOnly = true;
    public static boolean rotate = true;
    public static boolean requireAttackKey = false;

    private int attackDelay;

    public KillauraModule() {
        super("Killaura", "Automatically attacks nearby targets", Category.COMBAT);
    }

    @Override public void onDisable() { attackDelay = 0; }

    @Override public void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) return;
        if (client.currentScreen != null || client.player.isUsingItem()) return;
        if (requireAttackKey && !client.options.attackKey.isPressed()) return;
        if (attackDelay > 0) { attackDelay--; return; }

        LivingEntity target = findTarget(client);
        if (target == null) return;

        if (rotate) faceTarget(client.player, target);
        if (client.player.getAttackCooldownProgress(0.0f) < 1.0f) return;

        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);
        attackDelay = Math.max(0, Math.min(20, attackDelayTicks));
    }

    private LivingEntity findTarget(MinecraftClient client) {
        PlayerEntity player = client.player;
        double maxDistanceSq = range * range;
        double halfFov = Math.max(1.0, Math.min(360.0, fieldOfView)) * 0.5;
        Vec3d eyes = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0f).normalize();
        LivingEntity best = null;
        double bestAngle = halfFov;
        double bestDistance = Double.MAX_VALUE;

        for (LivingEntity candidate : client.world.getEntitiesByClass(
                LivingEntity.class, player.getBoundingBox().expand(range), entity -> isValidTarget(player, entity))) {
            double distanceSq = player.squaredDistanceTo(candidate);
            if (distanceSq > maxDistanceSq || !player.canSee(candidate)) continue;
            Vec3d direction = candidate.getBoundingBox().getCenter().subtract(eyes).normalize();
            double dot = MathHelper.clamp(look.dotProduct(direction), -1.0, 1.0);
            double angle = Math.toDegrees(Math.acos(dot));
            if (angle > bestAngle) continue;
            if (angle < bestAngle || distanceSq < bestDistance) {
                best = candidate;
                bestAngle = angle;
                bestDistance = distanceSq;
            }
        }
        return best;
    }

    private boolean isValidTarget(PlayerEntity player, LivingEntity entity) {
        if (entity == player || !entity.isAlive() || entity.isSpectator()) return false;
        if (entity instanceof PlayerEntity target && (target.isCreative() || target.isSpectator())) return false;
        return !playersOnly || entity instanceof PlayerEntity;
    }

    private void faceTarget(PlayerEntity player, LivingEntity target) {
        Vec3d delta = target.getBoundingBox().getCenter().subtract(player.getEyePos());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float yaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        player.setYaw(yaw);
        player.setPitch(MathHelper.clamp(pitch, -90.0f, 90.0f));
    }
}
