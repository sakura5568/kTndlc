package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;

public final class SprintModule extends ClientModule {
    public SprintModule() { super("Sprint", "Automatically sprint while moving forward", Category.MOVEMENT); }
    @Override public void onTick(MinecraftClient client) {
        if (client.player != null && client.player.forwardSpeed > 0.0F && !client.player.isSneaking()) {
            client.player.setSprinting(true);
        }
    }
}
