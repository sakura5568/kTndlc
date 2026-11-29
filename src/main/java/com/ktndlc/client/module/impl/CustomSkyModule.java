package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;

/** Replaces the vanilla sky color locally with a configurable RGB color. */
public final class CustomSkyModule extends ClientModule {
    public static int color = 0x6B4AA5;
    public CustomSkyModule() { super("CustomSky", "Overrides the client sky color", Category.RENDER); }
    public static void setColor(int rgb) { color = rgb & 0xFFFFFF; }
}
