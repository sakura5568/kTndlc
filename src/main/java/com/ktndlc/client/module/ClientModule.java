package com.ktndlc.client.module;

import net.minecraft.client.MinecraftClient;

public abstract class ClientModule {
    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;
    private int keyCode = -1;

    protected ClientModule(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }
    public final String name() { return name; }
    public final String description() { return description; }
    public final Category category() { return category; }
    public final boolean enabled() { return enabled; }
    public final int keyCode() { return keyCode; }
    public final void setKeyCode(int value) { keyCode = value; }
    public final void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }
    public final void toggle() { setEnabled(!enabled); }
    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient client) {}
}
