package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;

/** Reconnects to the last multiplayer server after a disconnect screen appears. */
public final class AutoReconnectModule extends ClientModule {
    public static int delaySeconds = 8;
    private int ticks;
    private boolean attempted;

    public AutoReconnectModule() { super("AutoReconnect", "Reconnects to the last server after disconnect", Category.MISC); }
    @Override public void onEnable() { ticks = 0; attempted = false; }
    @Override public void onTick(MinecraftClient client) {
        if (!(client.currentScreen instanceof DisconnectedScreen)) { ticks = 0; attempted = false; return; }
        if (attempted || client.getCurrentServerEntry() == null) return;
        ticks++;
        if (ticks < Math.max(1, delaySeconds) * 20) return;
        attempted = true;
        var server = client.getCurrentServerEntry();
       ConnectScreen.connect(client.currentScreen, client, ServerAddress.parse(server.address), server, false, null);
    }
}
