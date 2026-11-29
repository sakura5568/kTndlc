package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;

/** Client-side entity bounding-box expansion used by local targeting/raycasting. */
public final class HitboxModule extends ClientModule {
    public static float expansion = 0.20f;
    public static boolean playersOnly = true;

    public HitboxModule() {
        super("Hitbox", "Expands entity hitboxes on this client", Category.COMBAT);
    }
}
