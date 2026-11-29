package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;

/** First-person item transform controls. Values are persisted in ktndlc.json. */
public final class ViewModelModule extends ClientModule {
    public static float x = 0.0f;
    public static float y = 0.0f;
    public static float z = 0.0f;
    public static float scale = 1.0f;

    public ViewModelModule() {
        super("ViewModel", "Adjusts first-person item position and scale", Category.RENDER);
    }

    public static void setPosition(float newX, float newY, float newZ) {
        x = clamp(newX, -2.0f, 2.0f);
        y = clamp(newY, -2.0f, 2.0f);
        z = clamp(newZ, -2.0f, 2.0f);
    }

    public static void setScale(float newScale) {
        scale = clamp(newScale, 0.25f, 2.0f);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
