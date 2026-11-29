package com.ktndlc.client.gui;

import com.ktndlc.client.KTndlcClient;
import com.ktndlc.client.module.ClientModule;
import com.ktndlc.client.module.impl.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Compact in-GUI controls for modules with configurable client-side options. */
public final class ModuleSettingsScreen extends Screen {
    private static final int PANEL_W = 330, ROW_H = 32;
    private static final int BG = 0xF016101D, EDGE = 0xFFE044FF, TEXT = 0xFFF8F1FF, MUTED = 0xFFB8AFC8;
    private final ClientModule module;
    private int panelX, panelY;
    private int activeSlider = -1;
    private final String[] labels;
    private final long openedAtNanos = System.nanoTime();

    private float openEase() {
        float t = Math.max(0.0f, Math.min(1.0f, (System.nanoTime() - openedAtNanos) / 220_000_000.0f));
        float inv = 1.0f - t;
        return 1.0f - inv * inv * inv;
    }

    public ModuleSettingsScreen(ClientModule module) {
        super(Text.literal("kTndlc Settings - " + module.name()));
        this.module = module;
        this.labels = labelsFor(module.name());
    }

    private static String[] labelsFor(String name) {
        return switch (name) {
            case "ElytraFly" -> new String[]{"Horizontal speed", "Vertical speed"};
            case "Strafe" -> new String[]{"Air acceleration"};
            case "ViewModel" -> new String[]{"Position X", "Position Y", "Position Z", "Scale"};
            case "SwordVisuals" -> new String[]{"Rotation X", "Rotation Y", "Rotation Z", "Scale", "Main hand", "Off hand", "Next preset"};
            case "AutoSwap" -> new String[]{"Mode", "Sphere keyword", "Talisman keyword", "Delay ticks", "SpookyTime only", "Swap key"};
            case "Killaura" -> new String[]{"Range", "Field of view", "Attack delay ticks", "Players only", "Rotate to target", "Require attack key"};
            case "Hitbox" -> new String[]{"Expansion size", "Players only"};
            case "BlockESP" -> new String[]{"Scan range", "Highlight ores", "Highlight chests", "Highlight spawners"};
            case "AimAssist" -> new String[]{"Range", "Field of view", "Strength", "Require attack key"};
            case "TriggerBot" -> new String[]{"Range", "Delay ticks", "Players only", "Require attack key"};
            case "HitMarker" -> new String[]{"Effect mode", "Effect color", "Duration (ms)", "Opacity", "Marker size", "Players only"};
            case "AutoTotem" -> new String[]{"Health threshold", "Include absorption", "SpookyTime only"};
            case "Atmosphere" -> new String[]{"Fog density", "Tint fog", "Change distance"};
            case "CustomSky" -> new String[]{"Sky color: next preset"};
            case "AutoSell" -> new String[]{"Sell command (cycle preset)", "Interval seconds", "Inventory fullness %"};
            case "AutoReconnect" -> new String[]{"Reconnect delay seconds"};
            case "FarmStats" -> new String[]{"Reset session statistics"};
            case "InfoHUD" -> new String[]{"Show FPS", "Show ping", "Show local time", "Show player UID", "Show coordinates", "Show active effects", "Show enabled modules", "Show warnings", "Warn low health", "Warn low food", "Warn low armor", "Warn expiring effects"};
            default -> new String[0];
        };
    }

    @Override public boolean shouldPause() { return false; }
    private int rowY(int index) { return panelY + 54 + index * ROW_H; }
    private boolean isSlider(int i) {
        return switch (module.name()) {
            case "ElytraFly" -> true;
            case "Strafe" -> true;
            case "ViewModel" -> i < 4;
            case "SwordVisuals" -> i < 4;
            case "AutoSwap" -> i == 3;
            case "Killaura" -> i < 3;
            case "Hitbox" -> i == 0;
            case "BlockESP" -> i == 0;
            case "AimAssist" -> i < 3;
            case "TriggerBot" -> i < 2;
            case "HitMarker" -> i >= 2 && i <= 4;
            case "AutoTotem" -> i == 0;
            case "AutoSell" -> i == 1 || i == 2;
            case "AutoReconnect" -> i == 0;
            case "Atmosphere" -> i == 0;
            default -> false;
        };
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        float progress = openEase();
        c.fill(0, 0, width, height, ((int) (0x99 * progress) << 24) | 0x00050910);
        var matrices = c.getMatrices();
        matrices.push();
        float scale = 0.97f + 0.03f * progress;
        matrices.translate(width / 2.0, height / 2.0, 0.0);
        matrices.scale(scale, scale, 1.0f);
        matrices.translate(-width / 2.0, -height / 2.0, 0.0);
        matrices.translate(0.0, (1.0f - progress) * 9.0f, 0.0);
        panelX = (width - PANEL_W) / 2;
        int panelH = 72 + Math.max(1, labels.length) * ROW_H + 24;
        panelY = Math.max(8, (height - panelH) / 2);
        c.fill(panelX, panelY, panelX + PANEL_W, panelY + panelH, BG);
        c.fill(panelX, panelY, panelX + PANEL_W, panelY + 2, EDGE);
        c.drawText(textRenderer, module.name() + " SETTINGS", panelX + 14, panelY + 10, TEXT, true);
        c.drawText(textRenderer, UiText.module(module.name()), panelX + 14, panelY + 23, 0xFFB8AFC8, false);
        c.drawText(textRenderer, "ЛКМ — изменить  |  ESC — назад", panelX + 14, panelY + 40, MUTED, false);
        if (module.name().equals("HitMarker")) c.drawText(textRenderer, "Заливка/свечение используют стандартную обводку", panelX + 14, panelY + 53, MUTED, false);
        if (labels.length == 0) {
            c.drawText(textRenderer, "У этого модуля пока нет доступных настроек.", panelX + 14, panelY + 65, MUTED, false);
        }
        for (int i = 0; i < labels.length; i++) {
            int y = rowY(i);
            c.fill(panelX + 9, y, panelX + PANEL_W - 9, y + ROW_H - 3, 0x6621262D);
            c.drawText(textRenderer, labels[i], panelX + 16, y + 2, TEXT, false);
            c.drawText(textRenderer, UiText.setting(labels[i]), panelX + 16, y + 15, 0xFFB8AFC8, false);
            if (isSlider(i)) {
                float value = sliderValue(i);
                float min = sliderMin(i), max = sliderMax(i);
                int sx = panelX + 190, ex = panelX + PANEL_W - 18;
                c.fill(sx, y + 23, ex, y + 27, 0xFF536176);
                int knob = sx + Math.round((value - min) / (max - min) * (ex - sx));
                c.fill(knob - 3, y + 18, knob + 3, y + 31, EDGE);
                c.drawText(textRenderer, format(value), panelX + PANEL_W - 58, y + 4, EDGE, false);
            } else {
                c.drawText(textRenderer, buttonValue(i), panelX + 196, y + 9, EDGE, false);
            }
        }
        super.render(c, mx, my, delta);
        matrices.pop();
    }

    private float sliderValue(int i) {
        return switch (module.name()) {
            case "ElytraFly" -> i == 0 ? ElytraFlyModule.horizontalSpeed : ElytraFlyModule.verticalSpeed;
            case "Strafe" -> StrafeModule.acceleration;
            case "ViewModel" -> switch (i) { case 0 -> ViewModelModule.x; case 1 -> ViewModelModule.y; case 2 -> ViewModelModule.z; default -> ViewModelModule.scale; };
            case "SwordVisuals" -> switch (i) { case 0 -> SwordVisualsModule.rotationX; case 1 -> SwordVisualsModule.rotationY; case 2 -> SwordVisualsModule.rotationZ; default -> SwordVisualsModule.scale; };
            case "AutoSwap" -> AutoSwapModule.delayTicks;
            case "Killaura" -> switch (i) { case 0 -> KillauraModule.range; case 1 -> KillauraModule.fieldOfView; default -> KillauraModule.attackDelayTicks; };
            case "Hitbox" -> HitboxModule.expansion;
            case "BlockESP" -> BlockEspModule.range;
            case "AimAssist" -> switch (i) { case 0 -> AimAssistModule.range; case 1 -> AimAssistModule.fieldOfView; default -> AimAssistModule.strength; };
            case "TriggerBot" -> i == 0 ? TriggerBotModule.range : TriggerBotModule.delayTicks;
            case "HitMarker" -> i == 2 ? HitMarkerModule.durationMs : i == 3 ? HitMarkerModule.opacity : HitMarkerModule.size;
            case "AutoTotem" -> AutoTotemModule.healthThreshold;
            case "Atmosphere" -> AtmosphereModule.density;
            case "AutoSell" -> i == 1 ? AutoSellModule.intervalSeconds : AutoSellModule.fullnessPercent;
            case "AutoReconnect" -> AutoReconnectModule.delaySeconds;
            default -> 0;
        };
    }
    private float sliderMin(int i) {
        return switch (module.name()) {
            case "ElytraFly" -> i == 0 ? 0.2f : 0.01f;
            case "Strafe" -> 0.005f;
            case "ViewModel" -> i == 3 ? 0.25f : -2f;
            case "SwordVisuals" -> i == 3 ? 0.25f : -180f;
            case "AutoSwap" -> 1f;
            case "Killaura" -> i == 0 ? 1f : i == 1 ? 10f : 0f;
            case "Hitbox" -> 0.0f;
            case "BlockESP" -> 4f;
            case "AimAssist" -> i == 0 ? 1f : i == 1 ? 5f : 0.5f;
            case "TriggerBot" -> 0f + (i == 0 ? 1f : 0f);
            case "HitMarker" -> i == 2 ? 100f : i == 3 ? 0.10f : 2f;
            case "AutoTotem" -> 1f;
            case "Atmosphere" -> 0.25f;
            case "AutoSell" -> i == 1 ? 10f : 50f;
            case "AutoReconnect" -> 3f;
            default -> 0f;
        };
    }
    private float sliderMax(int i) {
        return switch (module.name()) {
            case "ElytraFly" -> i == 0 ? 2.5f : 0.25f;
            case "Strafe" -> 0.12f;
            case "ViewModel" -> i == 3 ? 2f : 2f;
            case "SwordVisuals" -> i == 3 ? 2f : 180f;
            case "AutoSwap" -> 40f;
            case "Killaura" -> i == 0 ? 6f : i == 1 ? 360f : 20f;
            case "Hitbox" -> 1.0f;
            case "BlockESP" -> 48f;
            case "AimAssist" -> i == 0 ? 8f : i == 1 ? 180f : 10f;
            case "TriggerBot" -> i == 0 ? 6f : 20f;
            case "HitMarker" -> i == 2 ? 2000f : i == 3 ? 1.0f : 14f;
            case "AutoTotem" -> 20f;
            case "Atmosphere" -> 2f;
            case "AutoSell" -> i == 1 ? 600f : 100f;
            case "AutoReconnect" -> 60f;
            default -> 1f;
        };
    }
    private String format(float v) { return String.format(java.util.Locale.ROOT, "%.2f", v); }
    private String buttonValue(int i) {
        return switch (module.name()) {
            case "SwordVisuals" -> i == 4 ? onOff(SwordVisualsModule.mainHand) : i == 5 ? onOff(SwordVisualsModule.offHand) : "СМЕНИТЬ";
            case "Killaura" -> switch (i) { case 3 -> onOff(KillauraModule.playersOnly); case 4 -> onOff(KillauraModule.rotate); case 5 -> onOff(KillauraModule.requireAttackKey); default -> "—"; };
            case "Hitbox" -> i == 1 ? onOff(HitboxModule.playersOnly) : "—";
            case "BlockESP" -> switch (i) { case 1 -> onOff(BlockEspModule.ores); case 2 -> onOff(BlockEspModule.chests); case 3 -> onOff(BlockEspModule.spawners); default -> "—"; };
            case "AimAssist" -> i == 3 ? onOff(AimAssistModule.requireAttackKey) : "—";
            case "TriggerBot" -> i == 2 ? onOff(TriggerBotModule.playersOnly) : i == 3 ? onOff(TriggerBotModule.requireAttackKey) : "—";
            case "HitMarker" -> switch (i) { case 0 -> HitMarkerModule.effectLabel(); case 1 -> String.format("#%06X", HitMarkerModule.color); case 5 -> onOff(HitMarkerModule.playersOnly); default -> "—"; };
            case "AutoSwap" -> switch (i) {
                case 0 -> AutoSwapModule.mode.displayName;
                case 1 -> AutoSwapModule.sphereKeyword;
                case 2 -> AutoSwapModule.talismanKeyword;
                case 4 -> onOff(AutoSwapModule.onlyOnSpookyTime);
                default -> "Настройки > Управление";
            };
            case "AutoTotem" -> i == 1 ? onOff(AutoTotemModule.includeAbsorption) : onOff(AutoTotemModule.onlyOnSpookyTime);
            case "Atmosphere" -> i == 1 ? onOff(AtmosphereModule.tintFog) : onOff(AtmosphereModule.changeDistance);
            case "CustomSky" -> "СМЕНИТЬ";
            case "AutoSell" -> i == 0 ? AutoSellModule.command : "" + (i == 1 ? AutoSellModule.intervalSeconds + "s" : AutoSellModule.fullnessPercent + "%");
            case "AutoReconnect" -> AutoReconnectModule.delaySeconds + "s";
            case "FarmStats" -> "СБРОС";
            case "InfoHUD" -> switch (i) {
                case 0 -> onOff(InfoHudModule.showFps); case 1 -> onOff(InfoHudModule.showPing);
                case 2 -> onOff(InfoHudModule.showTime); case 3 -> onOff(InfoHudModule.showUid);
                case 4 -> onOff(InfoHudModule.showCoordinates); case 5 -> onOff(InfoHudModule.showEffects);
                case 6 -> onOff(InfoHudModule.showActiveModules); case 7 -> onOff(InfoHudModule.showWarnings);
                case 8 -> onOff(InfoHudModule.warnLowHealth); case 9 -> onOff(InfoHudModule.warnLowFood);
                case 10 -> onOff(InfoHudModule.warnLowArmor); default -> onOff(InfoHudModule.warnExpiringEffects);
            };
            default -> "—";
        };
    }
    private String onOff(boolean v) { return v ? "ВКЛ" : "ВЫКЛ"; }

    private void updateSlider(int index, double mouseX) {
        int sx = panelX + 190, ex = panelX + PANEL_W - 18;
        float t = (float)Math.max(0, Math.min(1, (mouseX - sx) / (double)(ex - sx)));
        float value = sliderMin(index) + t * (sliderMax(index) - sliderMin(index));
        switch (module.name()) {
            case "ElytraFly" -> { if (index == 0) ElytraFlyModule.horizontalSpeed = value; else ElytraFlyModule.verticalSpeed = value; }
            case "Strafe" -> StrafeModule.acceleration = value;
            case "ViewModel" -> {
                float x = ViewModelModule.x, y = ViewModelModule.y, z = ViewModelModule.z, scale = ViewModelModule.scale;
                if (index == 0) x = value; else if (index == 1) y = value; else if (index == 2) z = value; else scale = value;
                ViewModelModule.setPosition(x, y, z); ViewModelModule.setScale(scale);
            }
            case "SwordVisuals" -> {
                float x = SwordVisualsModule.rotationX, y = SwordVisualsModule.rotationY, z = SwordVisualsModule.rotationZ, scale = SwordVisualsModule.scale;
                if (index == 0) x = value; else if (index == 1) y = value; else if (index == 2) z = value; else scale = value;
                SwordVisualsModule.setRotation(x, y, z); SwordVisualsModule.setScale(scale);
            }
            case "AutoSwap" -> AutoSwapModule.delayTicks = Math.round(value);
            case "Killaura" -> { if (index == 0) KillauraModule.range = value; else if (index == 1) KillauraModule.fieldOfView = value; else KillauraModule.attackDelayTicks = Math.round(value); }
            case "Hitbox" -> HitboxModule.expansion = value;
            case "BlockESP" -> BlockEspModule.range = Math.round(value);
            case "AimAssist" -> { if (index == 0) AimAssistModule.range = value; else if (index == 1) AimAssistModule.fieldOfView = value; else AimAssistModule.strength = value; }
            case "TriggerBot" -> { if (index == 0) TriggerBotModule.range = value; else TriggerBotModule.delayTicks = Math.round(value); }
            case "HitMarker" -> { if (index == 2) HitMarkerModule.durationMs = Math.round(value); else if (index == 3) HitMarkerModule.opacity = value; else HitMarkerModule.size = value; }
            case "AutoTotem" -> AutoTotemModule.healthThreshold = value;
            case "Atmosphere" -> AtmosphereModule.setDensity(value);
            case "AutoSell" -> { if (index == 1) AutoSellModule.intervalSeconds = Math.round(value); else AutoSellModule.fullnessPercent = Math.round(value); }
            case "AutoReconnect" -> AutoReconnectModule.delaySeconds = Math.round(value);
        }
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            for (int i = 0; i < labels.length; i++) {
                int y = rowY(i);
                if (mx < panelX + 9 || mx > panelX + PANEL_W - 9 || my < y || my >= y + ROW_H - 3) continue;
                if (isSlider(i)) { activeSlider = i; updateSlider(i, mx); }
                else if (!(module.name().equals("AutoSwap") && i == 5)) changeButton(i);
                save(); return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }
    private void changeButton(int i) {
        switch (module.name()) {
            case "AutoSell" -> { if (i == 0) AutoSellModule.command = nextKeyword(AutoSellModule.command, new String[]{"sell all", "sell inventory", "sell hand"}); }
            case "AutoReconnect" -> { }
            case "FarmStats" -> FarmStatsModule.reset();
            case "SwordVisuals" -> { if (i == 4) SwordVisualsModule.mainHand = !SwordVisualsModule.mainHand; else if (i == 5) SwordVisualsModule.offHand = !SwordVisualsModule.offHand; else SwordVisualsModule.nextPreset(); }
            case "Killaura" -> { if (i == 3) KillauraModule.playersOnly = !KillauraModule.playersOnly; else if (i == 4) KillauraModule.rotate = !KillauraModule.rotate; else if (i == 5) KillauraModule.requireAttackKey = !KillauraModule.requireAttackKey; }
            case "Hitbox" -> { if (i == 1) HitboxModule.playersOnly = !HitboxModule.playersOnly; }
            case "BlockESP" -> { if (i == 1) BlockEspModule.ores = !BlockEspModule.ores; else if (i == 2) BlockEspModule.chests = !BlockEspModule.chests; else if (i == 3) BlockEspModule.spawners = !BlockEspModule.spawners; }
            case "AimAssist" -> { if (i == 3) AimAssistModule.requireAttackKey = !AimAssistModule.requireAttackKey; }
            case "TriggerBot" -> { if (i == 2) TriggerBotModule.playersOnly = !TriggerBotModule.playersOnly; else if (i == 3) TriggerBotModule.requireAttackKey = !TriggerBotModule.requireAttackKey; }
            case "HitMarker" -> { if (i == 0) HitMarkerModule.nextEffect(); else if (i == 1) HitMarkerModule.nextColor(); else if (i == 5) HitMarkerModule.playersOnly = !HitMarkerModule.playersOnly; }
            case "AutoSwap" -> {
                if (i == 0) AutoSwapModule.mode = AutoSwapModule.Mode.values()[(AutoSwapModule.mode.ordinal() + 1) % AutoSwapModule.Mode.values().length];
                else if (i == 1) AutoSwapModule.sphereKeyword = nextKeyword(AutoSwapModule.sphereKeyword, new String[]{"сфера", "sphere", "орб", "orb"});
                else if (i == 2) AutoSwapModule.talismanKeyword = nextKeyword(AutoSwapModule.talismanKeyword, new String[]{"талисман", "talisman", "амулет", "amulet"});
                else if (i == 4) AutoSwapModule.onlyOnSpookyTime = !AutoSwapModule.onlyOnSpookyTime;
            }
            case "AutoTotem" -> { if (i == 1) AutoTotemModule.includeAbsorption = !AutoTotemModule.includeAbsorption; else AutoTotemModule.onlyOnSpookyTime = !AutoTotemModule.onlyOnSpookyTime; }
            case "Atmosphere" -> { if (i == 1) AtmosphereModule.tintFog = !AtmosphereModule.tintFog; else AtmosphereModule.changeDistance = !AtmosphereModule.changeDistance; }
            case "InfoHUD" -> {
                switch (i) {
                    case 0 -> InfoHudModule.showFps = !InfoHudModule.showFps;
                    case 1 -> InfoHudModule.showPing = !InfoHudModule.showPing;
                    case 2 -> InfoHudModule.showTime = !InfoHudModule.showTime;
                    case 3 -> InfoHudModule.showUid = !InfoHudModule.showUid;
                    case 4 -> InfoHudModule.showCoordinates = !InfoHudModule.showCoordinates;
                    case 5 -> InfoHudModule.showEffects = !InfoHudModule.showEffects;
                    case 6 -> InfoHudModule.showActiveModules = !InfoHudModule.showActiveModules;
                    case 7 -> InfoHudModule.showWarnings = !InfoHudModule.showWarnings;
                    case 8 -> InfoHudModule.warnLowHealth = !InfoHudModule.warnLowHealth;
                    case 9 -> InfoHudModule.warnLowFood = !InfoHudModule.warnLowFood;
                    case 10 -> InfoHudModule.warnLowArmor = !InfoHudModule.warnLowArmor;
                    case 11 -> InfoHudModule.warnExpiringEffects = !InfoHudModule.warnExpiringEffects;
                }
            }
            case "CustomSky" -> { int[] colors = {0x6B4AA5,0x283B70,0x245B63,0x7A3F67,0x202838,0xD18A52}; int at = 0; for (int j=0;j<colors.length;j++) if (colors[j] == CustomSkyModule.color) at = (j+1)%colors.length; CustomSkyModule.setColor(colors[at]); }
        }
    }
    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (activeSlider >= 0 && button == 0) { updateSlider(activeSlider, mx); save(); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }
    @Override public boolean mouseReleased(double mx, double my, int button) {
        if (button == 0 && activeSlider >= 0) { activeSlider = -1; save(); return true; }
        return super.mouseReleased(mx, my, button);
    }
    private String nextKeyword(String current, String[] choices) {
        for (int i = 0; i < choices.length; i++) {
            if (choices[i].equalsIgnoreCase(current)) return choices[(i + 1) % choices.length];
        }
        return choices[0];
    }
    private void save() { if (KTndlcClient.CONFIG != null && KTndlcClient.MODULES != null) KTndlcClient.CONFIG.save(KTndlcClient.MODULES); }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_BACKSPACE) { save(); close(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
