package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Shows the online player roster. It deliberately does not claim to identify staff without reliable server signals. */
public final class StaffListModule extends ClientModule {
    private static final List<String> ONLINE = new ArrayList<>();
    public StaffListModule() { super("StaffList", "Displays online roster; staff labels require verified server data", Category.COMBAT); }
    @Override public void onTick(MinecraftClient client) {
        ONLINE.clear();
        if (client.getNetworkHandler() == null) return;
        client.getNetworkHandler().getPlayerList().forEach(entry -> ONLINE.add(entry.getProfile().getName()));
        Collections.sort(ONLINE, String.CASE_INSENSITIVE_ORDER);
    }
    public static List<String> onlinePlayers() { return Collections.unmodifiableList(ONLINE); }
}
