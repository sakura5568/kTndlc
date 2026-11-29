package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.InputUtil;

/** Mirrors physical movement keys while a non-chat GUI is open. */
public final class InventoryMoveModule extends ClientModule {
    public InventoryMoveModule() { super("InventoryMove", "Allows movement while inventory and other screens are open", Category.MOVEMENT); }

    @Override public void onTick(MinecraftClient client) {
        if (client.player == null || client.currentScreen == null || client.currentScreen instanceof ChatScreen) return;
        long window = client.getWindow().getHandle();
        var options = client.options;
        options.forwardKey.setPressed(pressed(window, options.forwardKey));
        options.backKey.setPressed(pressed(window, options.backKey));
        options.leftKey.setPressed(pressed(window, options.leftKey));
        options.rightKey.setPressed(pressed(window, options.rightKey));
        options.jumpKey.setPressed(pressed(window, options.jumpKey));
        options.sprintKey.setPressed(pressed(window, options.sprintKey));
    }

    private boolean pressed(long window, net.minecraft.client.option.KeyBinding binding) {
 int code = InputUtil.fromTranslationKey(binding.getBoundKeyTranslationKey()).getCode();
        if (code < 0) return false;
        return InputUtil.isKeyPressed(window, code);
    }
}
