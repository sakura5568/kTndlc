package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;

/** Client-side fog tint and distance controls. */
public final class AtmosphereModule extends ClientModule {
    public static int fogColor = 0x574477;
    /** 0.25 = farther/less fog, 1 = vanilla distance, 2 = denser fog. */
    public static float density = 1.0f;
    public static boolean tintFog = true;
    public static boolean changeDistance = true;

    public AtmosphereModule() { super("Atmosphere", "Custom fog color and fog distance", Category.RENDER); }
    public static void setFogColor(int rgb) { fogColor = rgb & 0xFFFFFF; }
    public static void setDensity(float value) { density = Math.max(0.25f, Math.min(2.0f, value)); }
}
