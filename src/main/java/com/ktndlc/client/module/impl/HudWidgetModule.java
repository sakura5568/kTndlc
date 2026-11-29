package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;

/** Enables one independently-rendered HUD widget. */
public final class HudWidgetModule extends ClientModule {
    public HudWidgetModule(String name, String description) { super(name, description, Category.HUD); }
}
