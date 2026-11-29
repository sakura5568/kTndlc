package com.ktndlc.client.gui;

import com.ktndlc.client.KTndlcClient;
import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Redline dashboard for kTndlc modules. */
public final class ClickGuiScreen extends Screen {
    private static final Identifier LOGO = Identifier.of("ktndlc", "textures/gui/ktndlc_logo.png");
    private static final int PANEL_W = 790;
    private static final int PANEL_H = 500;
    private static final int SIDEBAR_W = 154;
    private static final int ACCENT = 0xFFE04444;
    private static final int TEXT = 0xFFF2F2F2;
    private static final int MUTED = 0xFF9DA8BC;
    private static final int PANEL = 0xF0101217;
    private static final int CARD = 0xD91B1E24;
    private static final int HOVER = 0xFF292D35;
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
        box(c, panelX, panelY, pw, ph, PANEL, 0xFFE04444);
        c.fill(panelX + 1, panelY + 1, panelX + pw - 1, panelY + 4, ACCENT);

        // Header with the supplied kTndlc emblem. The icon is kept separate from
        // the text so it remains crisp and readable at the compact GUI size.
        c.drawTexture(RenderLayer::getGuiTextured, LOGO, panelX + 17, panelY + 9,
                0.0f, 0.0f, 34, 34, 256, 256);
        c.drawText(textRenderer, "kTndlc Client", panelX + 59, panelY + 12, TEXT, true);
        c.drawText(textRenderer, "CUSTOM CLIENT  •  КЛИЕНТ ДЛЯ MINECRAFT", panelX + 59, panelY + 27, MUTED, false);
        c.drawText(textRenderer, "1.21.4", panelX + pw - 76, panelY + 19, ACCENT, false);
        c.fill(panelX + 18, panelY + 42, panelX + pw - 18, panelY + 43, 0x665B6680);

        // Sidebar
        int sideX = panelX + 12, sideY = panelY + 56;
        c.drawText(textRenderer, "CATEGORIES  •  КАТЕГОРИИ", sideX + 10, sideY + 3, MUTED, true);
        for (int i = 0; i < Category.values().length; i++) {
            Category cat = Category.values()[i];
            int y = sideY + 24 + i * 39;
            boolean active = cat == selectedCategory;
            boolean over = mx >= sideX + 2 && mx <= sideX + SIDEBAR_W - 8 && my >= y && my < y + 32;
            if (active) {
                box(c, sideX + 2, y, SIDEBAR_W - 10, 32, 0xCC3A2024, 0xFFE04444);
                c.fill(sideX + 3, y + 5, sideX + 5, y + 27, ACCENT);
            } else if (over) {
                c.fill(sideX + 2, y, sideX + SIDEBAR_W - 8, y + 32, HOVER);
            }
            int count = KTndlcClient.MODULES.in(cat).size();
            c.drawText(textRenderer, cat.title(), sideX + 13, y + 5, active ? TEXT : MUTED, active);
            c.drawText(textRenderer, UiText.category(cat), sideX + 13, y + 17, 0xFF9B9FA8, false);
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
        c.drawText(textRenderer, UiText.category(selectedCategory), contentX, contentY + 13, 0xFF9B9FA8, false);
        c.drawText(textRenderer, enabled + " ВКЛ  /  " + modules.size() + " МОДУЛЕЙ", contentX, contentY + 27, MUTED, false);

        int gap = 10;
        int cardW = Math.max(120, (contentW - gap * 2) / 3);
        int cardY = contentY + 49;
        for (int i = 0; i < modules.size(); i++) {
            ClientModule module = modules.get(i);
            int col = i % 3, row = i / 3;
            int x = contentX + col * (cardW + gap);
            int y = cardY + row * 54;
            boolean over = mx >= x && mx <= x + cardW && my >= y && my <= y + 48;
            int fill = over ? HOVER : CARD;
            box(c, x, y, cardW, 48, fill, module.enabled() ? ACCENT : 0x66535A66);
            if (module.enabled()) c.fill(x + 1, y + 5, x + 3, y + 43, ACCENT);
            c.drawText(textRenderer, module.name(), x + 11, y + 5, module.enabled() ? TEXT : MUTED, module.enabled());
            c.drawText(textRenderer, UiText.module(module.name()), x + 11, y + 19, 0xFF9B9FA8, false);
            String state = module.enabled() ? "ВКЛ" : "ВЫКЛ";
            int stateColor = module.enabled() ? ACCENT : 0xFF738097;
            c.drawText(textRenderer, state, x + cardW - 38, y + 5, stateColor, true);
            String bindLabel = module.keyCode() < 0 ? "БЕЗ БИНДА" : InputUtil.fromKeyCode(module.keyCode(), 0).getLocalizedText().getString();
            c.drawText(textRenderer, "БИНД: " + bindLabel + "  •  СКМ — назначить", x + 11, y + 34, 0xFFB0B5BE, false);
        }

        int footerY = panelY + ph - 27;
        c.drawText(textRenderer, "ЛКМ — Вкл/выкл   •   ПКМ — Настройки   •   СКМ — Бинд клавиши", panelX + 22, footerY, MUTED, false);
        if (KTndlcClient.isWaitingForModuleKeybind()) {
            String prompt = "НАЖМИ КЛАВИШУ ДЛЯ: " + KTndlcClient.pendingModuleKeybind() + "  •  ESC — ОТМЕНА  •  BACKSPACE — СБРОС";
            int w = textRenderer.getWidth(prompt) + 28;
            int x = (width - w) / 2;
            int y = Math.max(8, panelY - 34);
            box(c, x, y, w, 24, 0xF01A1D23, ACCENT);
            c.drawText(textRenderer, prompt, x + 14, y + 8, TEXT, true);
        }
        c.drawText(textRenderer, "RIGHT SHIFT — Закрыть", panelX + pw - 150, footerY, ACCENT, false);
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
        if (button == 0 || button == 1 || button == 2) {
            int contentX = panelX + SIDEBAR_W + 28;
            int contentY = panelY + 61 + 49;
            int contentW = Math.min(PANEL_W, width - 16) - SIDEBAR_W - 48;
            int cardW = Math.max(120, (contentW - 20) / 3);
            List<ClientModule> modules = KTndlcClient.MODULES.in(selectedCategory);
            for (int i = 0; i < modules.size(); i++) {
                int x = contentX + (i % 3) * (cardW + 10);
                int y = contentY + (i / 3) * 54;
                if (mx >= x && mx <= x + cardW && my >= y && my <= y + 48) {
                    ClientModule module = modules.get(i);
                    if (button == 0) {
                        module.toggle();
                        KTndlcClient.CONFIG.save(KTndlcClient.MODULES);
                    } else if (button == 1) {
                        client.setScreen(new ModuleSettingsScreen(module));
                    } else {
                        KTndlcClient.beginModuleKeybind(module.name());
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (KTndlcClient.isWaitingForModuleKeybind()) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                KTndlcClient.cancelModuleKeybind();
            } else if (key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) {
                KTndlcClient.applyModuleKeybind(-1, 0);
            } else {
                KTndlcClient.applyModuleKeybind(key, scan);
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
