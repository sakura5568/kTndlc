package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

import java.util.Locale;

/** Manual, key-triggered swapping between named sphere and talisman items. */
public final class AutoSwapModule extends ClientModule {
    public enum Mode {
        SPHERE_TO_SPHERE("Sphere -> Sphere", "сфера", "сфера"),
        TALISMAN_TO_TALISMAN("Talisman -> Talisman", "талисман", "талисман"),
        SPHERE_TO_TALISMAN("Sphere -> Talisman", "сфера", "талисман"),
        TALISMAN_TO_SPHERE("Talisman -> Sphere", "талисман", "сфера");

        public final String displayName;
        public final String sourceKeyword;
        public final String targetKeyword;
        Mode(String displayName, String sourceKeyword, String targetKeyword) {
            this.displayName = displayName;
            this.sourceKeyword = sourceKeyword;
            this.targetKeyword = targetKeyword;
        }
    }

    public static Mode mode = Mode.SPHERE_TO_SPHERE;
    public static String sphereKeyword = "сфера";
    public static String talismanKeyword = "талисман";
    public static boolean onlyOnSpookyTime = true;
    public static int delayTicks = 4;

    private int cooldown;

    public AutoSwapModule() {
        super("AutoSwap", "Press the assigned key to swap the held sphere/talisman", Category.COMBAT);
    }

    @Override public void onDisable() { cooldown = 0; }

    @Override public void onTick(MinecraftClient client) {
        if (cooldown > 0) cooldown--;
    }

    /** Called by the registered AutoSwap key binding. */
    public void swapFromKey(MinecraftClient client) {
        if (!enabled() || client.player == null || client.interactionManager == null || cooldown > 0) return;
        if (client.currentScreen != null) return;
        if (onlyOnSpookyTime && !isSpookyTime(client)) return;

        ItemStack held = client.player.getMainHandStack();
        if (held.isEmpty()) return;

        String sourceKeyword = mode.sourceKeyword.equals("сфера") ? sphereKeyword : talismanKeyword;
        String targetKeyword = mode.targetKeyword.equals("сфера") ? sphereKeyword : talismanKeyword;
        if (!contains(normalizedName(held), sourceKeyword)) return;

        int replacementSlot = findReplacement(client, targetKeyword);
        if (replacementSlot < 0) return;

        int selectedHotbarSlot = client.player.getInventory().getSelectedSlot();
        client.interactionManager.clickSlot(
                client.player.currentScreenHandler.syncId,
                replacementSlot,
                selectedHotbarSlot,
                SlotActionType.SWAP,
                client.player
        );
        cooldown = Math.max(1, Math.min(40, delayTicks));
    }

    private int findReplacement(MinecraftClient client, String keyword) {
        if (keyword == null || keyword.isBlank()) return -1;
        int selected = client.player.getInventory().getSelectedSlot();
        for (int inventoryIndex = 0; inventoryIndex < 36; inventoryIndex++) {
            if (inventoryIndex == selected) continue;
            ItemStack stack = client.player.getInventory().getStack(inventoryIndex);
            if (stack.isEmpty() || !contains(normalizedName(stack), keyword)) continue;
            return inventoryIndex < 9 ? 36 + inventoryIndex : inventoryIndex;
        }
        return -1;
    }

    private static String normalizedName(ItemStack stack) {
        return stack.getName().getString().toLowerCase(Locale.ROOT);
    }

    private static boolean contains(String name, String keyword) {
        return name != null && keyword != null && !keyword.isBlank()
                && name.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }

    private boolean isSpookyTime(MinecraftClient client) {
        if (client.getCurrentServerEntry() == null) return false;
        return client.getCurrentServerEntry().address.toLowerCase(Locale.ROOT).contains("spookytime");
    }
}
