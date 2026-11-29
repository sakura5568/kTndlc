package com.ktndlc.client;

import com.ktndlc.client.config.ClientConfig;
import com.ktndlc.client.gui.ClickGuiScreen;
import com.ktndlc.client.gui.AccountManagerScreen;
import com.ktndlc.client.gui.HudEditorScreen;
import com.ktndlc.client.gui.WaypointScreen;
import com.ktndlc.client.module.impl.WaypointModule;
import com.ktndlc.client.module.ModuleManager;
import com.ktndlc.client.module.impl.AutoSwapModule;
import com.ktndlc.client.module.impl.FarmStatsModule;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;

public final class KTndlcClient implements ClientModInitializer {
    public static final String NAME = "kTndlc";
    public static ModuleManager MODULES;
    public static ClientConfig CONFIG;
    private static KeyBinding clickGuiKey;
    private static KeyBinding hudEditorKey;
    private static KeyBinding autoSwapKey;
    private static KeyBinding addWaypointKey;
    private static KeyBinding waypointManagerKey;
    private static final Map<String, KeyBinding> moduleToggleKeys = new LinkedHashMap<>();
    private static String pendingModuleKeybind;

    public static void beginModuleKeybind(String moduleName) { pendingModuleKeybind = moduleName; }
    public static boolean isWaitingForModuleKeybind() { return pendingModuleKeybind != null; }
    public static String pendingModuleKeybind() { return pendingModuleKeybind; }
    public static void cancelModuleKeybind() { pendingModuleKeybind = null; }
    public static void applyModuleKeybind(int keyCode, int scanCode) {
        if (pendingModuleKeybind == null) return;
        var module = MODULES == null ? null : MODULES.byName(pendingModuleKeybind);
        KeyBinding binding = moduleToggleKeys.get(pendingModuleKeybind);
        if (module != null && binding != null) {
            module.setKeyCode(keyCode);
            binding.setBoundKey(keyCode < 0 ? InputUtil.UNKNOWN_KEY : InputUtil.fromKeyCode(keyCode, scanCode));
            KeyBinding.updateKeysByCode();
            if (CONFIG != null) CONFIG.save(MODULES);
        }
        pendingModuleKeybind = null;
    }

    @Override
    public void onInitializeClient() {
        MODULES = new ModuleManager();
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> FarmStatsModule.acceptMessage(message.getString()));
        CONFIG = new ClientConfig();
        CONFIG.load(MODULES);
        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ktndlc.clickgui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.ktndlc"));
        hudEditorKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ktndlc.hud_editor", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H,
                "category.ktndlc"));
        autoSwapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ktndlc.autoswap", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V,
                "category.ktndlc"));
        addWaypointKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ktndlc.add_waypoint", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M,
                "category.ktndlc"));
        waypointManagerKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ktndlc.waypoint_manager", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B,
                "category.ktndlc"));

        // Every module gets its own rebindable toggle in Minecraft Controls.
        for (var module : MODULES.all()) {
            String key = "key.ktndlc.module." + module.name().toLowerCase(Locale.ROOT);
            KeyBinding binding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                    key, InputUtil.Type.KEYSYM, module.keyCode() < 0 ? GLFW.GLFW_KEY_UNKNOWN : module.keyCode(), "category.ktndlc"));
            moduleToggleKeys.put(module.name(), binding);
        }

        // Add an Account Manager entry to the vanilla main menu. Authentication itself
        // remains delegated to the official Minecraft Launcher.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
           Screens.getButtons(screen).add(net.minecraft.client.gui.widget.ButtonWidget.builder(
                        net.minecraft.text.Text.literal("kTndlc Accounts • Аккаунты"),
                        button -> client.setScreen(new AccountManagerScreen()))
                        .dimensions(scaledWidth / 2 - 100, scaledHeight - 30, 200, 20)
                        .build());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (clickGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            while (hudEditorKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new HudEditorScreen());
            }
            while (addWaypointKey.wasPressed()) {
                if (MODULES != null && MODULES.enabled("Waypoints")) WaypointModule.addCurrent(client, null);
            }
            while (waypointManagerKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new WaypointScreen());
            }
            while (autoSwapKey.wasPressed()) {
                if (MODULES != null) {
                    var module = MODULES.byName("AutoSwap");
                    if (module instanceof AutoSwapModule autoSwap) autoSwap.swapFromKey(client);
                }
            }
            if (client.currentScreen == null) {
                for (var entry : moduleToggleKeys.entrySet()) {
                    KeyBinding binding = entry.getValue();
                    while (binding.wasPressed()) {
                        var module = MODULES.byName(entry.getKey());
                        if (module != null) {
                            module.toggle();
                            CONFIG.save(MODULES);
                        }
                    }
                }
            }
            MODULES.tick(client);
        });
    }
}
