package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;

/** Sends a configurable server sell command when the inventory reaches a chosen fullness. */
public final class AutoSellModule extends ClientModule {
    public static String command = "sell all";
    public static int intervalSeconds = 60;
    public static int fullnessPercent = 90;
    private int ticks;

    public AutoSellModule() { super("AutoSell", "Runs the configured sell command when inventory is nearly full", Category.PLAYER); }

    @Override public void onTick(MinecraftClient client) {
        if (client.player == null || client.getNetworkHandler() == null) return;
        ticks++;
        if (ticks < Math.max(1, intervalSeconds) * 20) return;
        ticks = 0;
        int occupied = 0;
        for (int i = 0; i < 36; i++) if (!client.player.getInventory().getStack(i).isEmpty()) occupied++;
        if (occupied * 100 / 36 < fullnessPercent) return;
        String value = command == null ? "" : command.trim();
        if (value.isBlank()) return;
        if (value.startsWith("/")) value = value.substring(1);
        client.getNetworkHandler().sendChatCommand(value);
    }
}
