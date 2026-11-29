package com.ktndlc.client.gui;

import com.ktndlc.client.KTndlcClient;
import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Redline dashboard for kTndlc modules. */
public final class ClickGuiScreen extends Screen {
    private static final Identifier LOGO = Identifier.of("ktndlc", "textures/gui/ktndlc_logo.png");
    private static final int PANEL_W = 790;
    private static final int PANEL_H = 500;
    private static final int SIDEBAR_W = 154;
    private static final int ACCENT = 0xFFB98CFF;
    private static final int TEXT = 0xFFF4F0FF;
    private static final int MUTED = 0xFF9DA8BC;
    private static final int PANEL = 0xF0121827;
    private static final int CARD = 0xD91D2638;
    private static final int HOVER = 0xFF303B52;
    private Category selectedCategory = Category.COMBAT;
    private int panelX, panelY;

    public ClickGuiScreen() { super(Text.literal("kTndlc Client")); }
    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    private int panelX() { return Math.max(8, (width - Math.min(PANEL_W, width - 16)) / 2); }
    private int panelY() { return Math.max(8, (height - Math.min(PANEL_H, height - 16)) / 2); }
    private void box(DrawContext c, int x, int y, int w, int h, int fill, int border) {
        c.fill(x, y, x + w, y + h, fill);
        c.fill(x, y, x + w, y + 1, border);
        c.fill(x, y + h - 1, x + w, y + h, border);
        c.fill(x, y, x + 1, y + h, border);
        c.fill(x + w - 1, y, x + w, y + h, border);
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x99050A14);
        panelX = panelX(); panelY = panelY();
        int pw = Math.min(PANEL_W, width - 16), ph = Math.min(PANEL_H, height - 16);
        box(c, panelX, panelY, pw, ph, PANEL, 0xCC8D69C9);
        c.fill(panelX + 1, panelY + 1, panelX + pw - 1, panelY + 4, ACCENT);

        // Header with the supplied kTndlc emblem. The icon is kept separate from
        // the text so it remains crisp and readable at the compact GUI size.
        c.drawTexture(RenderLayer::getGuiTextured, LOGO, panelX + 17, panelY + 9,
                0.0f, 0.0f, 34, 34, 256, 256);
        c.drawText(textRenderer, "kTndlc Client", panelX + 59, panelY + 12, TEXT, true);
        c.drawText(textRenderer, "CUSTOM CLIENT", panelX + 59, panelY + 27, MUTED, false);
        c.drawText(textRenderer, "1.21.4", panelX + pw - 76, panelY + 19, ACCENT, false);
        c.fill(panelX + 18, panelY + 42, panelX + pw - 18, panelY + 43, 0x665B6680);

        // Sidebar
        int sideX = panelX + 12, sideY = panelY + 56;
        c.drawText(textRenderer, "CATEGORIES", sideX + 10, sideY + 3, MUTED, true);
        for (int i = 0; i < Category.values().length; i++) {
            Category cat = Category.values()[i];
            int y = sideY + 24 + i * 39;
            boolean active = cat == selectedCategory;
            boolean over = mx >= sideX + 2 && mx <= sideX + SIDEBAR_W - 8 && my >= y && my < y + 32;
            if (active) {
                box(c, sideX + 2, y, SIDEBAR_W - 10, 32, 0xCC382B55, 0xAA9D75D5);
                c.fill(sideX + 3, y + 5, sideX + 5, y + 27, ACCENT);
            } else if (over) {
                c.fill(sideX + 2, y, sideX + SIDEBAR_W - 8, y + 32, HOVER);
            }
            int count = KTndlcClient.MODULES.in(cat).size();
            c.drawText(textRenderer, cat.title(), sideX + 13, y + 11, active ? TEXT : MUTED, active);
            c.drawText(textRenderer, String.valueOf(count), sideX + SIDEBAR_W - 30, y + 11, active ? ACCENT : MUTED, false);
        }
        c.fill(panelX + SIDEBAR_W + 10, panelY + 56, panelX + SIDEBAR_W + 11, panelY + ph - 18, 0x665B6680);

        // Main module area
        int contentX = panelX + SIDEBAR_W + 28;
        int contentY = panelY + 61;
        int contentW = pw - SIDEBAR_W - 48;
        List<ClientModule> modules = KTndlcClient.MODULES.in(selectedCategory);
        long enabled = modules.stream().filter(ClientModule::enabled).count();
        c.drawText(textRenderer, selectedCategory.title().toUpperCase(), contentX, contentY, TEXT, true);
        c.drawText(textRenderer, enabled + " ACTIVE  /  " + modules.size() + " MODULES", contentX, contentY + 18, MUTED, false);

        int gap = 10;
        int cardW = Math.max(150, (contentW - gap) / 2);
        int cardY = contentY + 43;
        for (int i = 0; i < modules.size(); i++) {
            ClientModule module = modules.get(i);
            int col = i % 2, row = i / 2;
            int x = contentX + col * (cardW + gap);
            int y = cardY + row * 48;
            boolean over = mx >= x && mx <= x + cardW && my >= y && my <= y + 40;
            int fill = over ? HOVER : CARD;
            box(c, x, y, cardW, 40, fill, module.enabled() ? 0xFF8F6AC7 : 0x665B6680);
            if (module.enabled()) c.fill(x + 1, y + 5, x + 3, y + 35, ACCENT);
            c.drawText(textRenderer, module.name(), x + 11, y + 8, module.enabled() ? TEXT : MUTED, module.enabled());
            String state = module.enabled() ? "ON" : "OFF";
            int stateColor = module.enabled() ? ACCENT : 0xFF738097;
            c.drawText(textRenderer, state, x + cardW - 34, y + 8, stateColor, true);
            String hint = "Right-click: settings";
            c.drawText(textRenderer, hint, x + 11, y + 24, 0xFF8290A7, false);
        }

        int footerY = panelY + ph - 27;
        c.drawText(textRenderer, "LEFT CLICK  Toggle     RIGHT CLICK  Settings", panelX + 22, footerY, MUTED, false);
        c.drawText(textRenderer, "RIGHT SHIFT  Close", panelX + pw - 150, footerY, ACCENT, false);
        super.render(c, mx, my, delta);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        int sideX = panelX + 12, sideY = panelY + 56;
        if (button == 0) {
            for (int i = 0; i < Category.values().length; i++) {
                int y = sideY + 24 + i * 39;
                if (mx >= sideX + 2 && mx <= sideX + SIDEBAR_W - 8 && my >= y && my < y + 32) {
                    selectedCategory = Category.values()[i];
                    return true;
                }
            }
            int pw = Math.min(PANEL_W, width - 16);
            if (mx >= panelX + pw - 92 && my >= panelY + 8 && my <= panelY + 40) {
                client.setScreen(new AccountManagerScreen());
                return true;
            }
        }
        if (button == 0 || button == 1) {
            int contentX = panelX + SIDEBAR_W + 28;
            int contentY = panelY + 61 + 43;
            int contentW = Math.min(PANEL_W, width - 16) - SIDEBAR_W - 48;
            int cardW = Math.max(150, (contentW - 10) / 2);
            List<ClientModule> modules = KTndlcClient.MODULES.in(selectedCategory);
            for (int i = 0; i < modules.size(); i++) {
                int x = contentX + (i % 2) * (cardW + 10);
                int y = contentY + (i / 2) * 48;
                if (mx >= x && mx <= x + cardW && my >= y && my <= y + 40) {
                    ClientModule module = modules.get(i);
                    if (button == 0) {
                        module.toggle();
                        KTndlcClient.CONFIG.save(KTndlcClient.MODULES);
                    } else {
                        client.setScreen(new ModuleSettingsScreen(module));
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
