package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;

/** Client-side fall-distance suppression; servers may still apply their own fall damage. */
public final class NoFallModule extends ClientModule {
    public NoFallModule() { super("NoFall", "Resets local fall distance while active; server behavior may vary", Category.MOVEMENT); }
    @Override public void onTick(MinecraftClient client) {
        if (client.player != null && client.player.fallDistance > 0.0f) client.player.fallDistance = 0.0f;
    }
}
