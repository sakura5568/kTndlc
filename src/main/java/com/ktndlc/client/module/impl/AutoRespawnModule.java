package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;

public final class AutoRespawnModule extends ClientModule {
    public AutoRespawnModule() { super("AutoRespawn", "Automatically respawns after death", Category.PLAYER); }
    @Override public void onTick(MinecraftClient client) {
        if (client.player != null && client.currentScreen instanceof DeathScreen) client.player.requestRespawn();
    }
}
