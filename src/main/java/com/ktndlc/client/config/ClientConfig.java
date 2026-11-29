package com.ktndlc.client.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ktndlc.client.module.ClientModule;
import com.ktndlc.client.module.ModuleManager;
import com.ktndlc.client.module.impl.AutoSwapModule;
import com.ktndlc.client.module.impl.AutoTotemModule;
import com.ktndlc.client.module.impl.AutoSellModule;
import com.ktndlc.client.module.impl.AutoReconnectModule;
import com.ktndlc.client.module.impl.CustomSkyModule;
import com.ktndlc.client.module.impl.AtmosphereModule;
import com.ktndlc.client.module.impl.ViewModelModule;
import com.ktndlc.client.module.impl.SwordVisualsModule;
import com.ktndlc.client.module.impl.AimAssistModule;
import com.ktndlc.client.module.impl.TriggerBotModule;
import com.ktndlc.client.module.impl.KillauraModule;
import com.ktndlc.client.module.impl.HitMarkerModule;
import com.ktndlc.client.module.impl.HitboxModule;
import com.ktndlc.client.module.impl.WaypointModule;
import com.ktndlc.client.module.impl.InfoHudModule;
import net.fabricmc.loader.api.FabricLoader;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientConfig {
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("ktndlc.json");
    public void load(ModuleManager manager) {
        if (!Files.exists(file)) return;
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("waypoints") && root.get("waypoints").isJsonArray()) {
                java.util.List<WaypointModule.Waypoint> points = new java.util.ArrayList<>();
                for (var element : root.getAsJsonArray("waypoints")) {
                    if (!element.isJsonObject()) continue;
                    JsonObject point = element.getAsJsonObject();
                    if (point.has("id") && point.has("name") && point.has("dimension") && point.has("x") && point.has("y") && point.has("z")) {
                        points.add(new WaypointModule.Waypoint(point.get("id").getAsInt(), point.get("name").getAsString(), point.get("dimension").getAsString(), point.get("x").getAsInt(), point.get("y").getAsInt(), point.get("z").getAsInt()));
                    }
                }
                WaypointModule.load(points);
            }
            if (root.has("modules")) {
                JsonObject modules = root.getAsJsonObject("modules");
                for (ClientModule module : manager.all()) {
                    if (modules.has(module.name())) module.setEnabled(modules.get(module.name()).getAsBoolean());
                }
            }
            if (root.has("moduleKeys") && root.get("moduleKeys").isJsonObject()) {
                JsonObject keys = root.getAsJsonObject("moduleKeys");
                for (ClientModule module : manager.all()) {
                    if (keys.has(module.name())) module.setKeyCode(keys.get(module.name()).getAsInt());
                }
            }
            if (root.has("infoHud")) {
                JsonObject info = root.getAsJsonObject("infoHud");
                if (info.has("showFps")) InfoHudModule.showFps = info.get("showFps").getAsBoolean();
                if (info.has("showPing")) InfoHudModule.showPing = info.get("showPing").getAsBoolean();
                if (info.has("showTime")) InfoHudModule.showTime = info.get("showTime").getAsBoolean();
                if (info.has("showUid")) InfoHudModule.showUid = info.get("showUid").getAsBoolean();
                if (info.has("showCoordinates")) InfoHudModule.showCoordinates = info.get("showCoordinates").getAsBoolean();
                if (info.has("showEffects")) InfoHudModule.showEffects = info.get("showEffects").getAsBoolean();
                if (info.has("showActiveModules")) InfoHudModule.showActiveModules = info.get("showActiveModules").getAsBoolean();
                if (info.has("showWarnings")) InfoHudModule.showWarnings = info.get("showWarnings").getAsBoolean();
                if (info.has("warnLowHealth")) InfoHudModule.warnLowHealth = info.get("warnLowHealth").getAsBoolean();
                if (info.has("warnLowFood")) InfoHudModule.warnLowFood = info.get("warnLowFood").getAsBoolean();
                if (info.has("warnLowArmor")) InfoHudModule.warnLowArmor = info.get("warnLowArmor").getAsBoolean();
                if (info.has("warnExpiringEffects")) InfoHudModule.warnExpiringEffects = info.get("warnExpiringEffects").getAsBoolean();
            }
            if (root.has("hud")) {
                JsonObject hud = root.getAsJsonObject("hud");
                if (hud.has("leftX")) HudLayout.leftX = Math.max(0, hud.get("leftX").getAsInt());
                if (hud.has("leftY")) HudLayout.leftY = Math.max(0, hud.get("leftY").getAsInt());
                if (hud.has("rightMargin")) HudLayout.rightMargin = Math.max(0, hud.get("rightMargin").getAsInt());
                if (hud.has("rightY")) HudLayout.rightY = Math.max(0, hud.get("rightY").getAsInt());
            }
            if (root.has("autoSwap")) {
                JsonObject swap = root.getAsJsonObject("autoSwap");
                if (swap.has("mode")) {
                    try { AutoSwapModule.mode = AutoSwapModule.Mode.valueOf(swap.get("mode").getAsString()); }
                    catch (IllegalArgumentException ignored) { }
                }
                if (swap.has("sphereKeyword")) AutoSwapModule.sphereKeyword = swap.get("sphereKeyword").getAsString();
                else if (swap.has("sourceKeyword")) AutoSwapModule.sphereKeyword = swap.get("sourceKeyword").getAsString();
                if (swap.has("talismanKeyword")) AutoSwapModule.talismanKeyword = swap.get("talismanKeyword").getAsString();
                else if (swap.has("replacementKeyword")) AutoSwapModule.talismanKeyword = swap.get("replacementKeyword").getAsString();
                if (swap.has("delayTicks")) AutoSwapModule.delayTicks = Math.max(1, Math.min(40, swap.get("delayTicks").getAsInt()));
                if (swap.has("onlyOnSpookyTime")) AutoSwapModule.onlyOnSpookyTime = swap.get("onlyOnSpookyTime").getAsBoolean();
            }
            if (root.has("swordVisuals")) {
                JsonObject sword = root.getAsJsonObject("swordVisuals");
                float rx = sword.has("rotationX") ? sword.get("rotationX").getAsFloat() : SwordVisualsModule.rotationX;
                float ry = sword.has("rotationY") ? sword.get("rotationY").getAsFloat() : SwordVisualsModule.rotationY;
                float rz = sword.has("rotationZ") ? sword.get("rotationZ").getAsFloat() : SwordVisualsModule.rotationZ;
                float scale = sword.has("scale") ? sword.get("scale").getAsFloat() : SwordVisualsModule.scale;
                SwordVisualsModule.setRotation(rx, ry, rz);
                SwordVisualsModule.setScale(scale);
                if (sword.has("mainHand")) SwordVisualsModule.mainHand = sword.get("mainHand").getAsBoolean();
                if (sword.has("offHand")) SwordVisualsModule.offHand = sword.get("offHand").getAsBoolean();
            }
            if (root.has("viewModel")) {
                JsonObject view = root.getAsJsonObject("viewModel");
                float vx = view.has("x") ? view.get("x").getAsFloat() : ViewModelModule.x;
                float vy = view.has("y") ? view.get("y").getAsFloat() : ViewModelModule.y;
                float vz = view.has("z") ? view.get("z").getAsFloat() : ViewModelModule.z;
                float scale = view.has("scale") ? view.get("scale").getAsFloat() : ViewModelModule.scale;
                ViewModelModule.setPosition(vx, vy, vz);
                ViewModelModule.setScale(scale);
            }
            if (root.has("aimAssist")) {
                JsonObject aim = root.getAsJsonObject("aimAssist");
                if (aim.has("range")) AimAssistModule.range = Math.max(1.0f, Math.min(8.0f, aim.get("range").getAsFloat()));
                if (aim.has("fieldOfView")) AimAssistModule.fieldOfView = Math.max(5.0f, Math.min(180.0f, aim.get("fieldOfView").getAsFloat()));
                if (aim.has("strength")) AimAssistModule.strength = Math.max(0.5f, Math.min(10.0f, aim.get("strength").getAsFloat()));
                if (aim.has("requireAttackKey")) AimAssistModule.requireAttackKey = aim.get("requireAttackKey").getAsBoolean();
            }
            if (root.has("killaura")) {
                JsonObject aura = root.getAsJsonObject("killaura");
                if (aura.has("range")) KillauraModule.range = Math.max(1.0f, Math.min(6.0f, aura.get("range").getAsFloat()));
                if (aura.has("fieldOfView")) KillauraModule.fieldOfView = Math.max(10.0f, Math.min(360.0f, aura.get("fieldOfView").getAsFloat()));
                if (aura.has("attackDelayTicks")) KillauraModule.attackDelayTicks = Math.max(0, Math.min(20, aura.get("attackDelayTicks").getAsInt()));
                if (aura.has("playersOnly")) KillauraModule.playersOnly = aura.get("playersOnly").getAsBoolean();
                if (aura.has("rotate")) KillauraModule.rotate = aura.get("rotate").getAsBoolean();
                if (aura.has("requireAttackKey")) KillauraModule.requireAttackKey = aura.get("requireAttackKey").getAsBoolean();
            }
            if (root.has("hitbox")) {
                JsonObject hitbox = root.getAsJsonObject("hitbox");
                if (hitbox.has("expansion")) HitboxModule.expansion = Math.max(0.0f, Math.min(1.0f, hitbox.get("expansion").getAsFloat()));
                if (hitbox.has("playersOnly")) HitboxModule.playersOnly = hitbox.get("playersOnly").getAsBoolean();
            }
            if (root.has("triggerBot")) {
                JsonObject trigger = root.getAsJsonObject("triggerBot");
                if (trigger.has("range")) TriggerBotModule.range = Math.max(1.0f, Math.min(6.0f, trigger.get("range").getAsFloat()));
                if (trigger.has("delayTicks")) TriggerBotModule.delayTicks = Math.max(0, Math.min(20, trigger.get("delayTicks").getAsInt()));
                if (trigger.has("playersOnly")) TriggerBotModule.playersOnly = trigger.get("playersOnly").getAsBoolean();
                if (trigger.has("requireAttackKey")) TriggerBotModule.requireAttackKey = trigger.get("requireAttackKey").getAsBoolean();
            }
            if (root.has("hitMarker")) {
                JsonObject hit = root.getAsJsonObject("hitMarker");
                if (hit.has("durationMs")) HitMarkerModule.durationMs = Math.max(100, Math.min(1500, hit.get("durationMs").getAsInt()));
                if (hit.has("size")) HitMarkerModule.size = Math.max(2.0f, Math.min(14.0f, hit.get("size").getAsFloat()));
                if (hit.has("thickness")) HitMarkerModule.thickness = Math.max(1, Math.min(4, hit.get("thickness").getAsInt()));
                if (hit.has("playersOnly")) HitMarkerModule.playersOnly = hit.get("playersOnly").getAsBoolean();
                if (hit.has("effect")) { try { HitMarkerModule.effect = HitMarkerModule.Effect.valueOf(hit.get("effect").getAsString()); } catch (IllegalArgumentException ignored) { } }
                if (hit.has("color")) HitMarkerModule.color = hit.get("color").getAsInt() & 0x00FFFFFF;
                if (hit.has("opacity")) HitMarkerModule.opacity = Math.max(0.10f, Math.min(1.0f, hit.get("opacity").getAsFloat()));
            }
            if (root.has("autoSell")) {
                JsonObject sell = root.getAsJsonObject("autoSell");
                if (sell.has("command")) AutoSellModule.command = sell.get("command").getAsString();
                if (sell.has("intervalSeconds")) AutoSellModule.intervalSeconds = Math.max(10, Math.min(600, sell.get("intervalSeconds").getAsInt()));
                if (sell.has("fullnessPercent")) AutoSellModule.fullnessPercent = Math.max(50, Math.min(100, sell.get("fullnessPercent").getAsInt()));
            }
            if (root.has("autoReconnect")) {
                JsonObject reconnect = root.getAsJsonObject("autoReconnect");
                if (reconnect.has("delaySeconds")) AutoReconnectModule.delaySeconds = Math.max(3, Math.min(60, reconnect.get("delaySeconds").getAsInt()));
            }
            if (root.has("autoTotem")) {
                JsonObject totem = root.getAsJsonObject("autoTotem");
                if (totem.has("healthThreshold")) AutoTotemModule.healthThreshold = Math.max(1.0f, totem.get("healthThreshold").getAsFloat());
                if (totem.has("includeAbsorption")) AutoTotemModule.includeAbsorption = totem.get("includeAbsorption").getAsBoolean();
                if (totem.has("onlyOnSpookyTime")) AutoTotemModule.onlyOnSpookyTime = totem.get("onlyOnSpookyTime").getAsBoolean();
            }
            if (root.has("customSky")) {
                JsonObject sky = root.getAsJsonObject("customSky");
                if (sky.has("color")) CustomSkyModule.setColor(sky.get("color").getAsInt());
            }
            if (root.has("atmosphere")) {
                JsonObject atmosphere = root.getAsJsonObject("atmosphere");
                if (atmosphere.has("fogColor")) AtmosphereModule.setFogColor(atmosphere.get("fogColor").getAsInt());
                if (atmosphere.has("density")) AtmosphereModule.setDensity(atmosphere.get("density").getAsFloat());
                if (atmosphere.has("tintFog")) AtmosphereModule.tintFog = atmosphere.get("tintFog").getAsBoolean();
                if (atmosphere.has("changeDistance")) AtmosphereModule.changeDistance = atmosphere.get("changeDistance").getAsBoolean();
            }
        } catch (Exception exception) {
            System.err.println("[kTndlc] Could not load config: " + exception.getMessage());
        }
    }
    public void save(ModuleManager manager) {
        try {
            Files.createDirectories(file.getParent());
            JsonObject root = new JsonObject();
            root.addProperty("profile", "spookytime");
            root.addProperty("theme", "purple");
            JsonObject modules = new JsonObject();
            for (ClientModule module : manager.all()) modules.addProperty(module.name(), module.enabled());
            root.add("modules", modules);
            JsonObject moduleKeys = new JsonObject();
            for (ClientModule module : manager.all()) moduleKeys.addProperty(module.name(), module.keyCode());
            root.add("moduleKeys", moduleKeys);
            com.google.gson.JsonArray waypoints = new com.google.gson.JsonArray();
            for (WaypointModule.Waypoint point : WaypointModule.all()) {
                JsonObject item = new JsonObject();
                item.addProperty("id", point.id()); item.addProperty("name", point.name());
                item.addProperty("dimension", point.dimension()); item.addProperty("x", point.x());
                item.addProperty("y", point.y()); item.addProperty("z", point.z());
                waypoints.add(item);
            }
            root.add("waypoints", waypoints);
            JsonObject hud = new JsonObject();
            hud.addProperty("leftX", HudLayout.leftX);
            hud.addProperty("leftY", HudLayout.leftY);
            hud.addProperty("rightMargin", HudLayout.rightMargin);
            hud.addProperty("rightY", HudLayout.rightY);
            root.add("hud", hud);
            JsonObject info = new JsonObject();
            info.addProperty("showFps", InfoHudModule.showFps);
            info.addProperty("showPing", InfoHudModule.showPing);
            info.addProperty("showTime", InfoHudModule.showTime);
            info.addProperty("showUid", InfoHudModule.showUid);
            info.addProperty("showCoordinates", InfoHudModule.showCoordinates);
            info.addProperty("showEffects", InfoHudModule.showEffects);
            info.addProperty("showActiveModules", InfoHudModule.showActiveModules);
            info.addProperty("showWarnings", InfoHudModule.showWarnings);
            info.addProperty("warnLowHealth", InfoHudModule.warnLowHealth);
            info.addProperty("warnLowFood", InfoHudModule.warnLowFood);
            info.addProperty("warnLowArmor", InfoHudModule.warnLowArmor);
            info.addProperty("warnExpiringEffects", InfoHudModule.warnExpiringEffects);
            root.add("infoHud", info);
            JsonObject swap = new JsonObject();
            swap.addProperty("mode", AutoSwapModule.mode.name());
            swap.addProperty("sphereKeyword", AutoSwapModule.sphereKeyword);
            swap.addProperty("talismanKeyword", AutoSwapModule.talismanKeyword);
            swap.addProperty("delayTicks", AutoSwapModule.delayTicks);
            swap.addProperty("onlyOnSpookyTime", AutoSwapModule.onlyOnSpookyTime);
            root.add("autoSwap", swap);
            JsonObject sword = new JsonObject();
            sword.addProperty("rotationX", SwordVisualsModule.rotationX);
            sword.addProperty("rotationY", SwordVisualsModule.rotationY);
            sword.addProperty("rotationZ", SwordVisualsModule.rotationZ);
            sword.addProperty("scale", SwordVisualsModule.scale);
            sword.addProperty("mainHand", SwordVisualsModule.mainHand);
            sword.addProperty("offHand", SwordVisualsModule.offHand);
            root.add("swordVisuals", sword);
            JsonObject view = new JsonObject();
            view.addProperty("x", ViewModelModule.x);
            view.addProperty("y", ViewModelModule.y);
            view.addProperty("z", ViewModelModule.z);
            view.addProperty("scale", ViewModelModule.scale);
            root.add("viewModel", view);
            JsonObject aim = new JsonObject();
            aim.addProperty("range", AimAssistModule.range);
            aim.addProperty("fieldOfView", AimAssistModule.fieldOfView);
            aim.addProperty("strength", AimAssistModule.strength);
            aim.addProperty("requireAttackKey", AimAssistModule.requireAttackKey);
            root.add("aimAssist", aim);
            JsonObject aura = new JsonObject();
            aura.addProperty("range", KillauraModule.range);
            aura.addProperty("fieldOfView", KillauraModule.fieldOfView);
            aura.addProperty("attackDelayTicks", KillauraModule.attackDelayTicks);
            aura.addProperty("playersOnly", KillauraModule.playersOnly);
            aura.addProperty("rotate", KillauraModule.rotate);
            aura.addProperty("requireAttackKey", KillauraModule.requireAttackKey);
            root.add("killaura", aura);
            JsonObject hitbox = new JsonObject();
            hitbox.addProperty("expansion", HitboxModule.expansion);
            hitbox.addProperty("playersOnly", HitboxModule.playersOnly);
            root.add("hitbox", hitbox);
            JsonObject trigger = new JsonObject();
            trigger.addProperty("range", TriggerBotModule.range);
            trigger.addProperty("delayTicks", TriggerBotModule.delayTicks);
            trigger.addProperty("playersOnly", TriggerBotModule.playersOnly);
            trigger.addProperty("requireAttackKey", TriggerBotModule.requireAttackKey);
            root.add("triggerBot", trigger);
            JsonObject hit = new JsonObject();
            hit.addProperty("durationMs", HitMarkerModule.durationMs);
            hit.addProperty("size", HitMarkerModule.size);
            hit.addProperty("thickness", HitMarkerModule.thickness);
            hit.addProperty("playersOnly", HitMarkerModule.playersOnly);
            hit.addProperty("effect", HitMarkerModule.effect.name());
            hit.addProperty("color", HitMarkerModule.color);
            hit.addProperty("opacity", HitMarkerModule.opacity);
            root.add("hitMarker", hit);
            JsonObject sell = new JsonObject();
            sell.addProperty("command", AutoSellModule.command);
            sell.addProperty("intervalSeconds", AutoSellModule.intervalSeconds);
            sell.addProperty("fullnessPercent", AutoSellModule.fullnessPercent);
            root.add("autoSell", sell);
            JsonObject reconnect = new JsonObject();
            reconnect.addProperty("delaySeconds", AutoReconnectModule.delaySeconds);
            root.add("autoReconnect", reconnect);
            JsonObject totem = new JsonObject();
            totem.addProperty("healthThreshold", AutoTotemModule.healthThreshold);
            totem.addProperty("includeAbsorption", AutoTotemModule.includeAbsorption);
            totem.addProperty("onlyOnSpookyTime", AutoTotemModule.onlyOnSpookyTime);
            root.add("autoTotem", totem);
            JsonObject sky = new JsonObject();
            sky.addProperty("color", CustomSkyModule.color);
            root.add("customSky", sky);
            JsonObject atmosphere = new JsonObject();
            atmosphere.addProperty("fogColor", AtmosphereModule.fogColor);
            atmosphere.addProperty("density", AtmosphereModule.density);
            atmosphere.addProperty("tintFog", AtmosphereModule.tintFog);
            atmosphere.addProperty("changeDistance", AtmosphereModule.changeDistance);
            root.add("atmosphere", atmosphere);
            try (Writer writer = Files.newBufferedWriter(file)) { writer.write(root.toString()); }
        } catch (Exception exception) {
            System.err.println("[kTndlc] Could not save config: " + exception.getMessage());
        }
    }
}
