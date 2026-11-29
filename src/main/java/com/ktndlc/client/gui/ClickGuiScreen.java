package com.ktndlc.client.gui;

import com.ktndlc.client.KTndlcClient;
import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Glass-style purple kTndlc dashboard. No blur shader is used. */
public final class ClickGuiScreen extends Screen {
    private static final int ACCENT = 0xFFE044FF;
    private static final int ACCENT_SOFT = 0xFFB52BE8;
    private static final int TEXT = 0xFFF8F1FF;
    private static final int MUTED = 0xFFB8AFC8;
    private static final int PANEL = 0xF016101D;
    private static final int CARD = 0xE91E1728;
    private static final int CARD_HOVER = 0xFF30203D;
    private static final int BORDER = 0x885D426E;
    private static final int SIDEBAR_W = 188;
    private static final int RIGHT_W = 250;
    private int x, y, w, h, cardScroll;
    private Category selectedCategory = Category.COMBAT;
    private ClientModule selectedModule;
    private String search = "";
    private boolean searchFocused;
    private long openedAtNanos = System.nanoTime();
    private long categoryChangedAtNanos = openedAtNanos;
    private long selectionChangedAtNanos = openedAtNanos;
    private static final long OPEN_ANIM_NS = 260_000_000L;
    private static final long SWITCH_ANIM_NS = 190_000_000L;

    private float easeOutCubic(long elapsed, long duration) {
        float t = Math.max(0.0f, Math.min(1.0f, (float) elapsed / (float) duration));
        float inv = 1.0f - t;
        return 1.0f - inv * inv * inv;
    }

    public ClickGuiScreen() { super(Text.literal("kTndlc Client")); }
    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    private void panel(DrawContext c, int px, int py, int pw, int ph, int fill, int edge) {
        c.fill(px, py, px + pw, py + ph, fill);
        c.fill(px, py, px + pw, py + 1, edge);
        c.fill(px, py + ph - 1, px + pw, py + ph, edge);
        c.fill(px, py, px + 1, py + ph, edge);
        c.fill(px + pw - 1, py, px + pw, py + ph, edge);
    }
    private boolean inside(double mx,double my,int px,int py,int pw,int ph) {
        return mx >= px && mx <= px + pw && my >= py && my <= py + ph;
    }
    private List<ClientModule> visibleModules() {
        List<ClientModule> result = new ArrayList<>();
        for (ClientModule m : KTndlcClient.MODULES.in(selectedCategory)) {
            if (search.isEmpty() || m.name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))
                    || UiText.module(m.name()).toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))) result.add(m);
        }
        return result;
    }
    private void selectFirstIfNeeded(List<ClientModule> modules) {
        if (selectedModule == null || !modules.contains(selectedModule)) selectedModule = modules.isEmpty() ? null : modules.get(0);
    }
    private int sidebarX() { return x + 14; }
    private int contentX() { return x + SIDEBAR_W + 26; }
    private int rightX() { return x + w - RIGHT_W - 14; }
    private int contentW() { return rightX() - contentX() - 14; }
    private int cardW() { return Math.max(110, (contentW() - 20) / 3); }
    private int cardY() { return y + 160; }
    private int cardH() { return 94; }
    private int cardGapY() { return 10; }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        // Smooth entrance and category transitions. The world remains sharp: no blur shader.
        long now = System.nanoTime();
        float open = easeOutCubic(now - openedAtNanos, OPEN_ANIM_NS);
        float switchProgress = easeOutCubic(now - categoryChangedAtNanos, SWITCH_ANIM_NS);
        float selectionProgress = easeOutCubic(now - selectionChangedAtNanos, 150_000_000L);
        c.fill(0, 0, width, height, ((int) (0x88 * open) << 24) | 0x00070010);
        w = Math.min(1380, width - 28);
        h = Math.min(720, height - 28);
        x = (width - w) / 2; y = (height - h) / 2;
        var matrices = c.getMatrices();
        matrices.push();
        float scale = 0.965f + 0.035f * open;
        matrices.translate(width / 2.0, height / 2.0, 0.0);
        matrices.scale(scale, scale, 1.0f);
        matrices.translate(-width / 2.0, -height / 2.0, 0.0);
        float switchOffset = (1.0f - switchProgress) * 10.0f;
        matrices.translate(switchOffset, 0.0, 0.0);
        panel(c, x, y, w, h, PANEL, ACCENT);
        c.fill(x + 1, y + 1, x + w - 1, y + 4, ACCENT);
        c.fill(x + 16, y + 70, x + w - 16, y + 71, 0x665D426E);

        // Header / navigation
        c.drawText(textRenderer, "✦", x + 22, y + 20, ACCENT, true);
        c.drawText(textRenderer, "kTndlc Client", x + 48, y + 15, TEXT, true);
        c.drawText(textRenderer, "v1.4.0  |  Minecraft 1.21.4", x + 48, y + 32, MUTED, false);
        int navY = y + 23;
        drawNav(c, x + 300, navY, 112, "▦  MODULES", true, mx, my);
        drawNav(c, x + 422, navY, 112, "▣  HUD EDITOR", false, mx, my);
        drawNav(c, x + 544, navY, 112, "⌖  WAYPOINTS", false, mx, my);
        drawNav(c, x + 666, navY, 100, "♙  ACCOUNTS", false, mx, my);
        drawNav(c, x + 776, navY, 94, "▤  CONFIGS", false, mx, my);
        c.drawText(textRenderer, "—", x + w - 58, y + 20, ACCENT, true);
        c.drawText(textRenderer, "×", x + w - 30, y + 17, ACCENT, true);

        // Left categories
        int sx = sidebarX();
        c.drawText(textRenderer, "CATEGORIES", sx + 12, y + 88, MUTED, true);
        c.drawText(textRenderer, "КАТЕГОРИИ", sx + 12, y + 101, 0xFF8F829F, false);
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            Category cat = cats[i];
            int cy = y + 122 + i * 49;
            boolean active = cat == selectedCategory;
            boolean hover = inside(mx,my,sx + 4,cy,SIDEBAR_W - 22,42);
            if (active) {
                panel(c, sx + 4, cy, SIDEBAR_W - 22, 42, 0xCC48205B, ACCENT);
                c.fill(sx + 5, cy + 7, sx + 8, cy + 35, ACCENT);
            } else if (hover) c.fill(sx + 4, cy, sx + SIDEBAR_W - 18, cy + 42, CARD_HOVER);
            c.drawText(textRenderer, categoryGlyph(cat), sx + 15, cy + 12, active ? ACCENT : MUTED, true);
            c.drawText(textRenderer, cat.title(), sx + 38, cy + 6, active ? TEXT : MUTED, active);
            c.drawText(textRenderer, UiText.category(cat), sx + 38, cy + 21, 0xFF9F93AD, false);
            c.drawText(textRenderer, String.valueOf(KTndlcClient.MODULES.in(cat).size()), sx + SIDEBAR_W - 42, cy + 15, active ? ACCENT : MUTED, false);
        }
        c.fill(x + SIDEBAR_W + 10, y + 82, x + SIDEBAR_W + 11, y + h - 18, BORDER);

        // Main area title + search strip
        int cx = contentX();
        c.drawText(textRenderer, selectedCategory.title().toUpperCase(Locale.ROOT), cx, y + 88, TEXT, true);
        c.drawText(textRenderer, UiText.category(selectedCategory), cx, y + 103, MUTED, false);
        List<ClientModule> modules = visibleModules();
        selectFirstIfNeeded(modules);
        long enabled = modules.stream().filter(ClientModule::enabled).count();
        c.drawText(textRenderer, enabled + " ВКЛ  /  " + modules.size() + " МОДУЛЕЙ", cx, y + 120, MUTED, false);
        int searchY = y + 140;
        panel(c, cx, searchY, contentW() - 6, 30, 0xE922192D, BORDER);
        c.drawText(textRenderer, "⌕", cx + 10, searchY + 8, ACCENT, true);
        c.drawText(textRenderer, search.isEmpty() ? "Поиск модуля..." : search, cx + 30, searchY + 9, search.isEmpty() ? MUTED : TEXT, false);
        c.drawText(textRenderer, "Все модули  ▾", cx + contentW() - 112, searchY + 9, MUTED, false);

        // Module cards
        int cw = cardW();
        int rowsVisible = Math.max(1, (y + h - 82 - cardY()) / (cardH() + cardGapY()));
        int start = cardScroll * 3;
        for (int i = start; i < modules.size() && i < start + rowsVisible * 3; i++) {
            ClientModule m = modules.get(i);
            int local = i - start, col = local % 3, row = local / 3;
            int px = cx + col * (cw + 10);
            int py = cardY() + row * (cardH() + cardGapY());
            boolean hover = inside(mx,my,px,py,cw,cardH());
            boolean active = m == selectedModule;
            int edge = active ? ACCENT : (m.enabled() ? ACCENT_SOFT : BORDER);
            panel(c, px, py, cw, cardH(), hover ? CARD_HOVER : CARD, edge);
            if (active) c.fill(px + 1, py + 5, px + 4, py + cardH() - 5, ACCENT);
            c.drawText(textRenderer, moduleGlyph(m.name()), px + 13, py + 17, ACCENT, true);
            c.drawText(textRenderer, m.name(), px + 42, py + 12, TEXT, true);
            c.drawText(textRenderer, UiText.module(m.name()), px + 42, py + 30, MUTED, false);
            String status = m.enabled() ? "ВКЛ" : "ВЫКЛ";
            c.drawText(textRenderer, status, px + cw - textRenderer.getWidth(status) - 10, py + 12, m.enabled() ? ACCENT : MUTED, true);
            c.fill(px + 12, py + cardH() - 20, px + cw - 12, py + cardH() - 19, 0x665D426E);
            String bind = m.keyCode() < 0 ? "НЕТ БИНДА" : InputUtil.fromKeyCode(m.keyCode(), 0).getLocalizedText().getString();
            c.drawText(textRenderer, "БИНД: " + bind + "  •  СКМ — НАЗНАЧИТЬ", px + 12, py + cardH() - 13, 0xFFC7BBD4, false);
            // Toggle pill
            int tx = px + cw - 42, ty = py + 52;
            c.fill(tx, ty, tx + 30, ty + 13, m.enabled() ? 0xFF8E22C8 : 0xFF51465C);
            c.fill(m.enabled() ? tx + 17 : tx + 2, ty + 2, m.enabled() ? tx + 28 : tx + 13, ty + 11, 0xFFFDF8FF);
        }

        // Right-hand module detail/settings dock. Slightly settles when selection changes.
        int rx = rightX(), ry = y + 84, rh = h - 104;
        matrices.push();
        matrices.translate((1.0f - selectionProgress) * 7.0f, 0.0, 0.0);
        panel(c, rx, ry, RIGHT_W, rh, 0xF0181120, ACCENT_SOFT);
        if (selectedModule != null) {
            c.drawText(textRenderer, moduleGlyph(selectedModule.name()), rx + 16, ry + 20, ACCENT, true);
            c.drawText(textRenderer, selectedModule.name(), rx + 48, ry + 17, TEXT, true);
            c.drawText(textRenderer, UiText.module(selectedModule.name()), rx + 16, ry + 43, MUTED, false);
            c.drawText(textRenderer, selectedModule.enabled() ? "● ВКЛЮЧЕНО" : "○ ВЫКЛЮЧЕНО", rx + 16, ry + 67, selectedModule.enabled() ? ACCENT : MUTED, true);
            c.fill(rx + 14, ry + 88, rx + RIGHT_W - 14, ry + 89, BORDER);
            c.drawText(textRenderer, "УПРАВЛЕНИЕ", rx + 16, ry + 103, ACCENT, true);
            c.drawText(textRenderer, "ЛКМ — включить / выключить", rx + 16, ry + 125, TEXT, false);
            c.drawText(textRenderer, "ПКМ — открыть настройки", rx + 16, ry + 143, MUTED, false);
            c.drawText(textRenderer, "СКМ — назначить клавишу", rx + 16, ry + 161, MUTED, false);
            String bind = selectedModule.keyCode() < 0 ? "Не назначена" : InputUtil.fromKeyCode(selectedModule.keyCode(), 0).getLocalizedText().getString();
            c.drawText(textRenderer, "ТЕКУЩИЙ БИНД", rx + 16, ry + 197, ACCENT, true);
            panel(c, rx + 14, ry + 214, RIGHT_W - 28, 30, 0xE92B2036, BORDER);
            c.drawText(textRenderer, bind, rx + 25, ry + 224, TEXT, true);
            int by = ry + rh - 48;
            panel(c, rx + 14, by, RIGHT_W - 28, 32, 0xFF382044, ACCENT);
            c.drawCenteredTextWithShadow(textRenderer, "⚙  НАСТРОЙКИ МОДУЛЯ", rx + RIGHT_W / 2, by + 11, TEXT);
        } else {
            c.drawCenteredTextWithShadow(textRenderer, "Выбери модуль", rx + RIGHT_W / 2, ry + 28, MUTED);
        }
        matrices.pop();

        // A brief soft veil makes category changes read as one continuous transition.
        if (switchProgress < 1.0f) {
            int alpha = Math.max(0, Math.min(42, Math.round((1.0f - switchProgress) * 42)));
            c.fill(contentX(), y + 78, rightX() + RIGHT_W, y + h - 32, (alpha << 24) | 0x00130A1B);
        }

        // Footer
        int footerY = y + h - 25;
        c.drawText(textRenderer, "ЛКМ — Вкл/выкл   •   ПКМ — Настройки   •   СКМ — Бинд", x + 22, footerY, MUTED, false);
        c.drawText(textRenderer, "RIGHT SHIFT — Закрыть", x + w - 156, footerY, ACCENT, false);
        if (KTndlcClient.isWaitingForModuleKeybind()) {
            String prompt = "НАЖМИ КЛАВИШУ ДЛЯ: " + KTndlcClient.pendingModuleKeybind() + "  •  ESC — ОТМЕНА  •  DELETE — СБРОС";
            int pw = textRenderer.getWidth(prompt) + 24, px = (width - pw) / 2, py = Math.max(4, y - 30);
            panel(c, px, py, pw, 24, 0xF0201429, ACCENT);
            c.drawText(textRenderer, prompt, px + 12, py + 8, TEXT, true);
        }
        super.render(c, mx, my, delta);
        matrices.pop();
    }
    private void drawNav(DrawContext c,int nx,int ny,int nw,String label,boolean active,int mx,int my) {
        if (active) panel(c,nx,ny-10,nw,34,0xFF49205F,ACCENT);
        else if (inside(mx,my,nx,ny-10,nw,34)) c.fill(nx,ny-10,nx+nw,ny+24,CARD_HOVER);
        c.drawCenteredTextWithShadow(textRenderer,label,nx+nw/2,ny+2,active?TEXT:MUTED);
    }
    private String categoryGlyph(Category cat) {
        return switch (cat) { case COMBAT -> "⚔"; case MOVEMENT -> "➤"; case PLAYER -> "♙"; case RENDER -> "◉"; case WORLD -> "◇"; case MISC -> "⚙"; case HUD -> "▥"; case CLIENT -> "✦"; };
    }
    private String moduleGlyph(String name) {
        return switch (name) { case "Killaura","AutoTotem","TriggerBot" -> "⚔"; case "AimAssist","TargetHUD" -> "◎"; case "AutoSwap" -> "⇄"; case "StaffList" -> "♟"; case "HitMarker" -> "✹"; default -> "✦"; };
    }

    @Override public boolean mouseClicked(double mx,double my,int button) {
        if (button == 0) {
            // Header destinations are real screens, not decorative tabs.
            int navY = y + 13;
            if (inside(mx,my,x+422,navY,112,34)) { client.setScreen(new HudEditorScreen()); return true; }
            if (inside(mx,my,x+544,navY,112,34)) { client.setScreen(new WaypointScreen()); return true; }
            if (inside(mx,my,x+666,navY,100,34)) { client.setScreen(new AccountManagerScreen()); return true; }
            if (inside(mx,my,x+776,navY,94,34)) {
                if (KTndlcClient.CONFIG != null && KTndlcClient.MODULES != null) KTndlcClient.CONFIG.save(KTndlcClient.MODULES);
                if (client.player != null) client.player.sendMessage(Text.literal("§d[kTndlc] §fКонфигурация сохранена"), true);
                return true;
            }
            if (inside(mx,my,x+w-66,y+8,54,34)) { close(); return true; }
            int sx = sidebarX();
            for (int i=0;i<Category.values().length;i++) {
                int cy=y+122+i*49;
                if (inside(mx,my,sx+4,cy,SIDEBAR_W-22,42)) {
                    if (selectedCategory != Category.values()[i]) {
                        selectedCategory = Category.values()[i];
                        categoryChangedAtNanos = System.nanoTime();
                        selectionChangedAtNanos = categoryChangedAtNanos;
                    }
                    cardScroll=0; selectedModule=null; return true;
                }
            }
            List<ClientModule> modules=visibleModules();
            int cx=contentX(), cw=cardW(), start=cardScroll*3;
            int rowsVisible=Math.max(1,(y+h-82-cardY())/(cardH()+cardGapY()));
            for(int i=start;i<modules.size()&&i<start+rowsVisible*3;i++) {
                int local=i-start, px=cx+(local%3)*(cw+10), py=cardY()+(local/3)*(cardH()+cardGapY());
                if(inside(mx,my,px,py,cw,cardH())) {
                    ClientModule m=modules.get(i); selectedModule=m; selectionChangedAtNanos=System.nanoTime(); m.toggle(); KTndlcClient.CONFIG.save(KTndlcClient.MODULES); return true;
                }
            }
            int rx=rightX(), by=y+h-68;
            if(selectedModule!=null && inside(mx,my,rx+14,by,RIGHT_W-28,32)) { client.setScreen(new ModuleSettingsScreen(selectedModule)); return true; }
            if(inside(mx,my,contentX(),y+140,contentW()-6,30)) { searchFocused=true; return true; }
            searchFocused=false;
        } else if (button == 1 || button == 2) {
            List<ClientModule> modules=visibleModules();
            int cx=contentX(),cw=cardW(),start=cardScroll*3;
            int rowsVisible=Math.max(1,(y+h-82-cardY())/(cardH()+cardGapY()));
            for(int i=start;i<modules.size()&&i<start+rowsVisible*3;i++) {
                int local=i-start,px=cx+(local%3)*(cw+10),py=cardY()+(local/3)*(cardH()+cardGapY());
                if(inside(mx,my,px,py,cw,cardH())) {
                    ClientModule m=modules.get(i); selectedModule=m; selectionChangedAtNanos=System.nanoTime();
                    if(button==1) client.setScreen(new ModuleSettingsScreen(m));
                    else KTndlcClient.beginModuleKeybind(m.name());
                    return true;
                }
            }
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical) {
        if (inside(mx,my,contentX(),cardY(),contentW(),h-180)) {
            int max=Math.max(0,(visibleModules().size()+2)/3-1);
            cardScroll=Math.max(0,Math.min(max,cardScroll+(vertical<0?1:-1)));
            return true;
        }
        return super.mouseScrolled(mx,my,horizontal,vertical);
    }
    @Override public boolean charTyped(char chr,int modifiers) {
        if(searchFocused && !Character.isISOControl(chr)) { search += chr; cardScroll=0; selectedModule=null; return true; }
        return super.charTyped(chr,modifiers);
    }
    @Override public boolean keyPressed(int key,int scan,int mods) {
        if(KTndlcClient.isWaitingForModuleKeybind()) {
            if(key==GLFW.GLFW_KEY_ESCAPE) KTndlcClient.cancelModuleKeybind();
            else if(key==GLFW.GLFW_KEY_BACKSPACE||key==GLFW.GLFW_KEY_DELETE) KTndlcClient.applyModuleKeybind(-1,0);
            else KTndlcClient.applyModuleKeybind(key,scan);
            return true;
        }
        if(searchFocused && key==GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) { search=search.substring(0,search.length()-1); cardScroll=0; return true; }
        if(key==GLFW.GLFW_KEY_ESCAPE||key==GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(key,scan,mods);
    }
}
