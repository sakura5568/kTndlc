package com.ktndlc.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

/**
 * Safe account dashboard. It displays the profile already authenticated by the
 * official Minecraft Launcher and never reads, stores, or handles access tokens.
 */
public final class AccountManagerScreen extends Screen {
    private static final int PANEL_W = 440;
    private static final int PANEL_H = 218;
    private static final int BG = 0xE8101217;
    private static final int EDGE = 0xFFE04444;
    private static final int TEXT = 0xFFF2F6FF;
    private static final int MUTED = 0xFF9EADC2;
    private int panelX;
    private int panelY;

    public AccountManagerScreen() {
        super(Text.literal("kTndlc Account Manager"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA6070B13);
        panelX = (width - PANEL_W) / 2;
        panelY = (height - PANEL_H) / 2;
        context.fill(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, BG);
        context.fill(panelX, panelY, panelX + PANEL_W, panelY + 2, EDGE);
        context.drawText(textRenderer, "KTNDLC ACCOUNT MANAGER  •  МЕНЕДЖЕР АККАУНТОВ", panelX + 16, panelY + 14, TEXT, true);
        context.drawText(textRenderer, "CURRENT LAUNCHER PROFILE  •  ПРОФИЛЬ ИЗ ЛАУНЧЕРА", panelX + 16, panelY + 43, EDGE, false);

        String username = client != null && client.getSession() != null
                ? client.getSession().getUsername() : "Недоступно";
        context.fill(panelX + 14, panelY + 60, panelX + PANEL_W - 14, panelY + 91, 0x992B394D);
        context.drawText(textRenderer, "Minecraft username  •  ИМЯ ИГРОКА", panelX + 23, panelY + 68, MUTED, false);
        context.drawText(textRenderer, username, panelX + 190, panelY + 68, TEXT, true);

        context.drawText(textRenderer, "ACCOUNT SWITCHING  •  СМЕНА АККАУНТА", panelX + 16, panelY + 105, EDGE, false);
        context.drawText(textRenderer, "В целях безопасности kTndlc не собирает и не хранит", panelX + 16, panelY + 123, MUTED, false);
        context.drawText(textRenderer, "пароли Microsoft, токены или ключи сессии.", panelX + 16, panelY + 136, MUTED, false);
        context.drawText(textRenderer, "Смените профиль в официальном Minecraft Launcher,", panelX + 16, panelY + 154, TEXT, false);
        context.drawText(textRenderer, "затем перезапустите игру для входа в аккаунт.", panelX + 16, panelY + 167, TEXT, false);

        drawButton(context, panelX + 16, panelY + 188, 250, 20,
                "ACCOUNT PAGE  •  СТРАНИЦА АККАУНТА", mouseX, mouseY);
        drawButton(context, panelX + PANEL_W - 94, panelY + 188, 78, 20,
                "BACK  •  НАЗАД", mouseX, mouseY);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawButton(DrawContext context, int x, int y, int w, int h,
                            String label, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        context.fill(x, y, x + w, y + h, hovered ? 0xFF54272B : 0xFF292D35);
        context.fill(x, y, x + w, y + 1, EDGE);
        context.drawText(textRenderer, label, x + 7, y + 6, TEXT, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int y = panelY + 188;
            if (mouseY >= y && mouseY <= y + 20) {
                if (mouseX >= panelX + 16 && mouseX <= panelX + 266) {
                    Util.getOperatingSystem().open("https://www.minecraft.net/msaprofile");
                    return true;
                }
                if (mouseX >= panelX + PANEL_W - 94 && mouseX <= panelX + PANEL_W - 16) {
                    close();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
