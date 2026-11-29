package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;

/** Selectable information dashboard and player-status warnings. */
public final class InfoHudModule extends ClientModule {
    public static boolean showFps = true;
    public static boolean showPing = true;
    public static boolean showTime = true;
    public static boolean showUid = false;
    public static boolean showCoordinates = true;
    public static boolean showEffects = true;
    public static boolean showActiveModules = true;
    public static boolean showWarnings = true;
    public static boolean warnLowHealth = true;
    public static boolean warnLowFood = true;
    public static boolean warnLowArmor = true;
    public static boolean warnExpiringEffects = true;

    public InfoHudModule() {
        super("InfoHUD", "Selectable information dashboard and status warnings", Category.HUD);
    }
}
