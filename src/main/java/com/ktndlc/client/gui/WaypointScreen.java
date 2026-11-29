package com.ktndlc.client.gui;

import com.ktndlc.client.module.impl.WaypointModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.List;

/** Simple waypoint manager: add at current position and remove saved entries. */
public final class WaypointScreen extends Screen {
    private static final int PANEL_W = 390, ROW_H = 25;
    private static final int BG = 0xF016101D, EDGE = 0xFFE044FF, TEXT = 0xFFF8F1FF, MUTED = 0xFFB8AFC8;
    private int panelX, panelY;
    public WaypointScreen() { super(Text.literal("kTndlc Waypoints")); }
    @Override public boolean shouldPause() { return false; }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x99050910);
        panelX = (width - PANEL_W) / 2;
        List<WaypointModule.Waypoint> points = WaypointModule.all();
        int visible = Math.min(10, points.size());
        int panelH = 102 + visible * ROW_H;
        panelY = Math.max(8, (height - panelH) / 2);
        c.fill(panelX, panelY, panelX + PANEL_W, panelY + panelH, BG);
        c.fill(panelX, panelY, panelX + PANEL_W, panelY + 2, EDGE);
        c.drawText(textRenderer, "WAYPOINT MANAGER  •  МЕНЕДЖЕР ТОЧЕК", panelX + 14, panelY + 12, TEXT, true);
        c.drawText(textRenderer, "КНОПКА — ДОБАВИТЬ  |  НАЖМИ НА ТОЧКУ — УДАЛИТЬ", panelX + 14, panelY + 30, MUTED, false);
        int bx = panelX + 14, by = panelY + 52;
        c.fill(bx, by, panelX + PANEL_W - 14, by + 23, 0xFF30203D);
        c.drawText(textRenderer, "ADD WAYPOINT  •  ДОБАВИТЬ", bx + 8, by + 7, EDGE, false);
        if (points.isEmpty()) c.drawText(textRenderer, "Точек пока нет", panelX + 16, by + 36, MUTED, false);
        for (int i = 0; i < visible; i++) {
            WaypointModule.Waypoint point = points.get(i);
            int y = by + 31 + i * ROW_H;
            c.fill(panelX + 10, y, panelX + PANEL_W - 10, y + ROW_H - 2, 0x882A1C35);
            String label = point.name() + "  " + point.x() + ", " + point.y() + ", " + point.z();
            c.drawText(textRenderer, label, panelX + 17, y + 7, TEXT, false);
            String dim = point.dimension().substring(point.dimension().indexOf(':') + 1);
            c.drawText(textRenderer, dim, panelX + 245, y + 7, MUTED, false);
            c.drawText(textRenderer, "УДАЛИТЬ", panelX + PANEL_W - 62, y + 7, 0xFFFF9B9B, false);
        }
        if (points.size() > visible) c.drawText(textRenderer, "+" + (points.size() - visible) + " ещё сохранено", panelX + 16, by + 31 + visible * ROW_H, MUTED, false);
        super.render(c, mx, my, delta);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        int bx = panelX + 14, by = panelY + 52;
        if (mx >= bx && mx <= panelX + PANEL_W - 14 && my >= by && my <= by + 23) { WaypointModule.addCurrent(client, null); return true; }
        int startY = by + 31;
        List<WaypointModule.Waypoint> points = WaypointModule.all();
        for (int i = 0; i < Math.min(10, points.size()); i++) {
            int y = startY + i * ROW_H;
            if (my >= y && my < y + ROW_H - 2 && mx >= panelX + 10 && mx <= panelX + PANEL_W - 10) { WaypointModule.remove(points.get(i).id()); return true; }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_BACKSPACE) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
