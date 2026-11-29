package com.ktndlc.client.gui;

import com.ktndlc.client.KTndlcClient;
import com.ktndlc.client.config.HudLayout;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Simple drag editor for the left HUD stack and right module list. */
public final class HudEditorScreen extends Screen {
    private boolean draggingLeft;
    private boolean draggingRight;
    private int dragOffsetX, dragOffsetY;
    private static final int PURPLE = 0xFFB58BFF;

    public HudEditorScreen() { super(Text.literal("kTndlc HUD Editor")); }
    @Override public boolean shouldPause() { return false; }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x99060A12);
        ctx.drawCenteredTextWithShadow(textRenderer, "HUD EDITOR  •  DRAG PANELS TO MOVE", width / 2, 18, 0xFFF2F6FF);
        ctx.drawCenteredTextWithShadow(textRenderer, "LEFT: HUD WIDGETS     RIGHT: MODULE LIST     ESC: SAVE & EXIT", width / 2, 32, 0xFFB7C4D8);
        drawPanel(ctx, HudLayout.leftX, HudLayout.leftY, "KTNDLC  |  GLASS", "FPS  144", "XYZ  120.0  64.0  -32.0");
        int rightX = width - HudLayout.rightMargin - 132;
        ctx.fill(rightX, HudLayout.rightY, rightX + 132, HudLayout.rightY + 68, 0xC9101724);
        ctx.fill(rightX, HudLayout.rightY, rightX + 132, HudLayout.rightY + 2, PURPLE);
        ctx.drawText(textRenderer, "MODULE LIST", rightX + 7, HudLayout.rightY + 7, 0xFFF2F6FF, true);
        ctx.drawText(textRenderer, "AutoTotem", rightX + 7, HudLayout.rightY + 23, 0xFFB7C4D8, false);
        ctx.drawText(textRenderer, "Fullbright", rightX + 7, HudLayout.rightY + 38, 0xFFB7C4D8, false);
        ctx.drawText(textRenderer, "Sprint", rightX + 7, HudLayout.rightY + 53, 0xFFB7C4D8, false);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawPanel(DrawContext ctx, int x, int y, String... lines) {
        int h = lines.length * 16 + 8;
        ctx.fill(x, y, x + 154, y + h, 0xC9101724);
        ctx.fill(x, y, x + 154, y + 2, PURPLE);
        for (int i = 0; i < lines.length; i++) ctx.drawText(textRenderer, lines[i], x + 7, y + 7 + i * 16, 0xFFF2F6FF, true);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (inside(mouseX, mouseY, HudLayout.leftX, HudLayout.leftY, 154, 56)) {
                draggingLeft = true; dragOffsetX = (int) mouseX - HudLayout.leftX; dragOffsetY = (int) mouseY - HudLayout.leftY; return true;
            }
            int rightX = width - HudLayout.rightMargin - 132;
            if (inside(mouseX, mouseY, rightX, HudLayout.rightY, 132, 68)) {
                draggingRight = true; dragOffsetX = (int) mouseX - rightX; dragOffsetY = (int) mouseY - HudLayout.rightY; return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && draggingLeft) {
            HudLayout.leftX = clamp((int) mouseX - dragOffsetX, 0, width - 154);
            HudLayout.leftY = clamp((int) mouseY - dragOffsetY, 0, height - 64);
            return true;
        }
        if (button == 0 && draggingRight) {
            int x = clamp((int) mouseX - dragOffsetX, 0, width - 132);
            HudLayout.rightMargin = width - x - 132;
            HudLayout.rightY = clamp((int) mouseY - dragOffsetY, 0, height - 68);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) { draggingLeft = false; draggingRight = false; }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private boolean inside(double x, double y, int bx, int by, int w, int h) { return x >= bx && x <= bx + w && y >= by && y <= by + h; }
    private int clamp(int value, int min, int max) { return Math.max(min, Math.min(Math.max(min, max), value)); }

    private void saveAndClose() {
        if (KTndlcClient.CONFIG != null && KTndlcClient.MODULES != null) KTndlcClient.CONFIG.save(KTndlcClient.MODULES);
        if (client != null) client.setScreen(null);
    }
    @Override public void close() { saveAndClose(); }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_RIGHT_SHIFT) { saveAndClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
