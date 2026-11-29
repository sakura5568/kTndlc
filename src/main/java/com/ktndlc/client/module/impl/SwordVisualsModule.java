package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;

/** First-person sword-only transform controls. These are cosmetic client-side transforms. */
public final class SwordVisualsModule extends ClientModule {
    public static float rotationX = 0.0f;
    public static float rotationY = 0.0f;
    public static float rotationZ = 0.0f;
    public static float scale = 1.0f;
    public static boolean mainHand = true;
    public static boolean offHand = true;

    public SwordVisualsModule() {
        super("SwordVisuals", "Custom first-person sword transform", Category.RENDER);
    }

    public static boolean applies(ItemStack stack, Hand hand) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof SwordItem)) return false;
        return hand == Hand.MAIN_HAND ? mainHand : offHand;
    }

    public static void setRotation(float x, float y, float z) {
        rotationX = clamp(x, -180.0f, 180.0f);
        rotationY = clamp(y, -180.0f, 180.0f);
        rotationZ = clamp(z, -180.0f, 180.0f);
    }

    public static void setScale(float value) {
        scale = clamp(value, 0.25f, 2.0f);
    }

    private static float clamp(float value, float min, float max) {
        if (Float.isNaN(value) || Float.isInfinite(value)) return 1.0f;
        return Math.max(min, Math.min(max, value));
    }

    /** Cycles through useful visual presets when right-clicked in ClickGUI. */
    public static void nextPreset() {
        if (Math.abs(rotationX) < 0.01f && Math.abs(rotationY) < 0.01f && Math.abs(rotationZ) < 0.01f && Math.abs(scale - 1.0f) < 0.01f) {
            setRotation(0, 0, 18); setScale(1.0f);
        } else if (Math.abs(rotationZ - 18.0f) < 0.01f) {
            setRotation(12, -8, 0); setScale(1.05f);
        } else if (Math.abs(rotationX - 12.0f) < 0.01f) {
            setRotation(-8, 15, -12); setScale(0.9f);
        } else {
            setRotation(0, 0, 0); setScale(1.0f);
        }
    }
}
