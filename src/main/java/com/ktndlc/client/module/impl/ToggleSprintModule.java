package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;

public final class ToggleSprintModule extends ClientModule {
    public ToggleSprintModule() { super("ToggleSprint", "Maintain sprint while forward is held", Category.MOVEMENT); }
    @Override public void onTick(MinecraftClient client) {
        if (client.player != null && client.options.forwardKey.isPressed() && !client.player.isSneaking()) {
            client.player.setSprinting(true);
        }
    }
}
