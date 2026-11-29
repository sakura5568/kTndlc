package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/** Client-side hit feedback. Entity highlight uses Minecraft's vanilla glowing outline. */
public final class HitMarkerModule extends ClientModule {
    public enum Effect { CROSSHAIR, OUTLINE, FILL, GLOW, PULSE }

    public static int durationMs = 450;
    public static float size = 7.0f;
    public static int thickness = 2;
    public static boolean playersOnly = false;
    public static Effect effect = Effect.CROSSHAIR;
    public static int color = 0xFF536D;
    public static float opacity = 0.90f;

    private static long lastHitAt;
    private static Entity highlighted;
    private static boolean wasGlowing;

    public HitMarkerModule() {
        super("HitMarker", "Shows configurable feedback when you hit an entity", Category.RENDER);
    }

    public static void registerHit(Entity target) {
        if (com.ktndlc.client.KTndlcClient.MODULES == null
                || !com.ktndlc.client.KTndlcClient.MODULES.enabled("HitMarker")
                || target == null || !target.isAlive()) return;
        if (playersOnly && !(target instanceof PlayerEntity)) return;
        clearHighlight();
        lastHitAt = System.currentTimeMillis();
        highlighted = target;
        wasGlowing = target.isGlowing();
        if (effect != Effect.CROSSHAIR) target.setGlowing(true);
    }

    public static float getAlpha() {
        if (lastHitAt == 0L) return 0.0f;
        long elapsed = System.currentTimeMillis() - lastHitAt;
        if (elapsed < 0 || elapsed >= durationMs) {
            clearHighlight();
            lastHitAt = 0L;
            return 0.0f;
        }
        float fade = 1.0f - (elapsed / (float) durationMs);
        if (effect == Effect.PULSE) fade *= (float)(0.45 + 0.55 * Math.abs(Math.sin(elapsed / 55.0)));
        return Math.max(0.0f, Math.min(1.0f, fade * opacity));
    }

    public static int colorWithAlpha(float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    public static String effectLabel() {
        return switch (effect) {
            case CROSSHAIR -> "Crosshair"; case OUTLINE -> "Outline"; case FILL -> "Full fill*";
            case GLOW -> "Glow"; case PULSE -> "Pulse";
        };
    }

    public static void nextEffect() { effect = Effect.values()[(effect.ordinal() + 1) % Effect.values().length]; }
    public static void nextColor() {
        int[] colors = {0xFF536D, 0xB45CFF, 0x42D9FF, 0x5CFF91, 0xFFD34E, 0xFFFFFF};
        int next = 0;
        for (int i = 0; i < colors.length; i++) if (colors[i] == color) { next = (i + 1) % colors.length; break; }
        color = colors[next];
    }

    private static void clearHighlight() {
        if (highlighted != null && !highlighted.isRemoved() && !wasGlowing) highlighted.setGlowing(false);
        highlighted = null;
        wasGlowing = false;
    }

    @Override public void onDisable() { clearHighlight(); lastHitAt = 0L; }
}
