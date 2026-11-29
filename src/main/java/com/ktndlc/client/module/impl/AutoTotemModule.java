package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;

/** Best-effort inventory totem swap. Uses display-name matching for server-customized items. */
public final class AutoTotemModule extends ClientModule {
    public static float healthThreshold = 8.0f;
    public static boolean includeAbsorption = true;
    public static boolean onlyOnSpookyTime = true;
    private int cooldown;

    public AutoTotemModule() { super("AutoTotem", "Moves a matching totem into the offhand at low health", Category.COMBAT); }

    @Override public void onTick(MinecraftClient client) {
        if (cooldown > 0) { cooldown--; return; }
        if (client.player == null || client.interactionManager == null || client.player.currentScreenHandler == null) return;
        if (onlyOnSpookyTime && !isSpookyTime(client)) return;
        float hp = client.player.getHealth() + (includeAbsorption ? client.player.getAbsorptionAmount() : 0.0f);
        if (hp > healthThreshold) return;
        ItemStack offhand = client.player.getOffHandStack();
        if (isTotem(offhand)) return;
        int slot = findTotem(client);
        if (slot < 0) return;
        client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, slot, 40, SlotActionType.SWAP, client.player);
        cooldown = 8;
    }

    private int findTotem(MinecraftClient client) {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (isTotem(stack)) return i < 9 ? 36 + i : i;
        }
        return -1;
    }
    private boolean isTotem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        String name = stack.getName().getString().toLowerCase(java.util.Locale.ROOT);
        return name.contains("тотем") || name.contains("totem");
    }
    private boolean isSpookyTime(MinecraftClient client) {
        if (client.getCurrentServerEntry() == null) return false;
        String address = client.getCurrentServerEntry().address.toLowerCase(java.util.Locale.ROOT);
        return address.contains("spookytime");
    }
}
