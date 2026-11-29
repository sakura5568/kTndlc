package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;

public final class FullbrightModule extends ClientModule {
    private Double previousGamma;

    public FullbrightModule() {
        super("Fullbright", "Raises client gamma while enabled", Category.RENDER);
    }

    @Override
    public void onEnable() {
        apply(MinecraftClient.getInstance());
    }

    @Override
    public void onTick(MinecraftClient client) {
        if (previousGamma == null) apply(client);
        else if (client.options != null) client.options.getGamma().setValue(16.0);
    }

    private void apply(MinecraftClient client) {
        if (client.options == null) return;
        if (previousGamma == null) previousGamma = client.options.getGamma().getValue();
        client.options.getGamma().setValue(16.0);
    }

    @Override
    public void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (previousGamma != null && client.options != null) {
            client.options.getGamma().setValue(previousGamma);
        }
        previousGamma = null;
    }
}
