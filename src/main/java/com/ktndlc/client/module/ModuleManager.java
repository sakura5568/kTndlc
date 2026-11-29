package com.ktndlc.client.module;

import com.ktndlc.client.module.impl.*;
import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private final List<ClientModule> modules = new ArrayList<>();
    public ModuleManager() {
        register(new SprintModule());
        register(new SafeWalkModule());
        register(new InventoryMoveModule());
        register(new ElytraFlyModule());
        register(new StrafeModule());
        register(new ToggleSprintModule());
        register(new NoFallModule());
        register(new AutoRespawnModule());
        register(new AutoSwapModule());
        register(new KillauraModule());
        register(new HitboxModule());
        register(new BlockEspModule());
        register(new AimAssistModule());
        register(new TriggerBotModule());
        register(new HitMarkerModule());
        register(new AutoTotemModule());
        register(new AutoSellModule());
        register(new FarmStatsModule());
        register(new AutoReconnectModule());
        register(new StaffListModule());
        register(new ViewModelModule());
        register(new SwordVisualsModule());
        register(new CustomSkyModule());
        register(new AtmosphereModule());
        register(new FullbrightModule());
        register(new CoordinatesModule());
        register(new WaypointModule());
        register(new HudWidgetModule("Watermark", "Shows kTndlc branding"));
        register(new HudWidgetModule("ModuleList", "Shows enabled modules"));
        register(new HudWidgetModule("Armor", "Displays equipped armor durability"));
        register(new HudWidgetModule("Potions", "Displays active potion effects"));
        register(new HudWidgetModule("Keybinds", "Displays enabled client modules"));
        register(new HudWidgetModule("Cooldowns", "Displays attack cooldown progress"));
        register(new HudWidgetModule("ProjectileTracker", "Lists nearby projectiles and their distance"));
        register(new HudWidgetModule("PearlPredict", "Estimates an ender pearl landing point"));
        register(new HudWidgetModule("PotionTracker", "Shows active effects on nearby players"));
        register(new HudWidgetModule("ProjectileESP", "Shows directional indicators for nearby projectiles"));
        register(new HudWidgetModule("TargetHUD", "Displays the entity under your crosshair"));
        register(new HudWidgetModule("Ping", "Displays your current server latency"));
        register(new HudWidgetModule("FPS", "Displays client frame rate"));
        register(new InfoHudModule());
    }
    private void register(ClientModule module) { modules.add(module); }
    public List<ClientModule> all() { return Collections.unmodifiableList(modules); }
    public List<ClientModule> in(Category category) { return modules.stream().filter(m -> m.category() == category).toList(); }
    public ClientModule byName(String name) { return modules.stream().filter(m -> m.name().equalsIgnoreCase(name)).findFirst().orElse(null); }
    public boolean enabled(String name) { ClientModule m = byName(name); return m != null && m.enabled(); }
    public void tick(MinecraftClient client) { for (ClientModule module : modules) if (module.enabled()) module.onTick(client); }
}
