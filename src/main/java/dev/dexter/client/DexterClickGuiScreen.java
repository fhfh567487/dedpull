package dev.dexter.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class DexterClickGuiScreen extends Screen {
    private static final int BG = 0xF20A0B11;
    private static final int PANEL = 0xF9141721;
    private static final int CARD = 0xE51A1D29;
    private static final int MUTED = 0xFF85899B;
    private static final int WHITE = 0xFFF2F1F7;
    private static final String[] TABS = {"Visuals", "HUD", "Interface", "Theme"};
    private int tab;
    private int x, y, w, h;
    private long openedAt;
    private boolean draggingGlow;
    private boolean draggingSpeed;

    public DexterClickGuiScreen() {
        super(Text.literal("Professional Dexter Client"));
    }

    @Override
    protected void init() {
        w = Math.min(690, width - 34);
        h = Math.min(420, height - 34);
        x = (width - w) / 2;
        y = (height - h) / 2;
        openedAt = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // A darkened, softly layered backdrop keeps the menu readable over the world.
        ctx.fillGradient(0, 0, width, height, 0xA9000000, 0xD9000000);
        long elapsed = System.currentTimeMillis() - openedAt;
        int duration = 500 - DexterClient.SETTINGS.animationSpeed * 4;
        float raw = Math.min(1.0f, elapsed / (float)Math.max(80, duration));
        float appear = DexterClient.SETTINGS.smoothAnimations ? raw * raw * (3.0f - 2.0f * raw) : 1.0f;
        int lift = (int)((1.0f - appear) * 9.0f);
        int py = y + lift;

        if (DexterClient.SETTINGS.glow) {
            int alpha = Math.max(8, DexterClient.SETTINGS.glowStrength * 2);
            int glowColor = (alpha << 24) | (DexterClient.SETTINGS.accent & 0x00FFFFFF);
            for (int i = 7; i >= 1; i--) {
                rounded(ctx, x - i * 2, py - i, w + i * 4, h + i * 2, 18 + i, glowColor);
            }
        }
        if (DexterClient.SETTINGS.particles) {
            long t = System.currentTimeMillis() / 35L;
            for (int i = 0; i < 18; i++) {
                int px = x + 12 + Math.floorMod((int)(i * 97 + t * (i % 3 + 1)), Math.max(1, w - 24));
                int pyy = py + 8 + Math.floorMod((int)(i * 53 + t * (i % 4 + 1)), Math.max(1, h - 16));
                ctx.fill(px, pyy, px + 2, pyy + 2, 0x558F82B8);
            }
        }
        shadow(ctx, x, py, w, h, 14);
        rounded(ctx, x, py, w, h, 12, BG);
        rounded(ctx, x + 1, py + 1, w - 2, h - 2, 11,
                DexterClient.SETTINGS.blur ? 0xE90D0F17 : 0xFF10131C);

        // Accent rail and header
        rounded(ctx, x + 1, py + 1, 4, h - 2, 2, DexterClient.SETTINGS.accent);
        ctx.drawTextWithShadow(textRenderer, "D", x + 22, py + 17, DexterClient.SETTINGS.accent);
        ctx.drawTextWithShadow(textRenderer, "DEXTER", x + 39, py + 15, WHITE);
        ctx.drawText(textRenderer, "CLIENT  /  VISUAL EDITION", x + 39, py + 29, MUTED, false);
        ctx.fill(x + 18, py + 48, x + w - 18, py + 49, 0x263D4050);

        // Left navigation
        int navX = x + 16;
        int navY = py + 66;
        ctx.drawText(textRenderer, "WORKSPACE", navX + 8, navY - 13, 0xFF666B7C, false);
        for (int i = 0; i < TABS.length; i++) {
            int by = navY + i * 36;
            boolean selected = tab == i;
            boolean hover = inside(mouseX, mouseY, navX, by, 128, 29);
            if (selected) {
                rounded(ctx, navX, by, 128, 29, 6, 0xFF29243A);
                rounded(ctx, navX, by + 5, 3, 19, 1, DexterClient.SETTINGS.accent);
            } else if (hover) {
                rounded(ctx, navX, by, 128, 29, 6, 0xFF20232E);
            }
            ctx.drawTextWithShadow(textRenderer, tabGlyph(i), navX + 10, by + 10,
                    selected ? DexterClient.SETTINGS.accent : MUTED);
            ctx.drawText(textRenderer, TABS[i], navX + 29, by + 10,
                    selected ? WHITE : 0xFFB6B8C4, false);
            if (selected) ctx.drawText(textRenderer, "›", navX + 113, by + 8, DexterClient.SETTINGS.accent, false);
        }

        // Profile / status footer
        int footerY = py + h - 58;
        rounded(ctx, navX, footerY, 128, 42, 7, 0xFF171A24);
        rounded(ctx, navX + 8, footerY + 8, 25, 25, 7, 0xFF302744);
        ctx.drawTextWithShadow(textRenderer, "D", navX + 17, footerY + 16, DexterClient.SETTINGS.accent);
        ctx.drawText(textRenderer, "LOCAL PROFILE", navX + 40, footerY + 10, WHITE, false);
        ctx.drawText(textRenderer, "Fabric 1.21.11", navX + 40, footerY + 23, MUTED, false);

        int contentX = x + 164;
        int contentW = w - 184;
        ctx.drawTextWithShadow(textRenderer, pageTitle(), contentX, py + 68, WHITE);
        ctx.drawText(textRenderer, pageSubtitle(), contentX, py + 83, MUTED, false);
        ctx.drawText(textRenderer, "RIGHT SHIFT", x + w - 100, py + 17, 0xFF777B8B, false);
        rounded(ctx, x + w - 29, py + 13, 14, 14, 4, 0xFF252936);
        ctx.drawText(textRenderer, "×", x + w - 25, py + 16, WHITE, false);

        switch (tab) {
            case 0 -> renderVisuals(ctx, contentX, py + 112, contentW, mouseX, mouseY);
            case 1 -> renderHud(ctx, contentX, py + 112, contentW, mouseX, mouseY);
            case 2 -> renderInterface(ctx, contentX, py + 112, contentW, mouseX, mouseY);
            case 3 -> renderTheme(ctx, contentX, py + 112, contentW, mouseX, mouseY);
        }

        ctx.fill(contentX, py + h - 31, x + w - 18, py + h - 30, 0x263D4050);
        ctx.drawText(textRenderer, "PROFESSIONAL DEXTER CLIENT", contentX, py + h - 20, 0xFF686D7D, false);
        ctx.drawText(textRenderer, "VISUAL BUILD  •  0.2", x + w - 111, py + h - 20, 0xFF686D7D, false);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderVisuals(DrawContext c, int cx, int cy, int cw, int mx, int my) {
        card(c, cx, cy, cw, 62, "Array List", "Animated list of enabled visual modules", DexterClient.SETTINGS.arrayList, mx, my, "array");
        card(c, cx, cy + 70, cw, 62, "Potion Effects", "Compact active effect indicators", DexterClient.SETTINGS.potionEffects, mx, my, "potions");
        card(c, cx, cy + 140, cw, 62, "Keystrokes", "Minimal keyboard and mouse display", DexterClient.SETTINGS.keystrokes, mx, my, "keys");
        card(c, cx, cy + 210, cw, 62, "Crosshair", "Custom crosshair styling", DexterClient.SETTINGS.crosshair, mx, my, "cross");
    }

    private void renderHud(DrawContext c, int cx, int cy, int cw, int mx, int my) {
        card(c, cx, cy, cw, 46, "HUD Overlay", "Master switch for the on-screen interface", DexterClient.SETTINGS.hudEnabled, mx, my, "hud");
        card(c, cx, cy + 52, cw, 46, "Watermark", "Dexter branding and client status", DexterClient.SETTINGS.watermark, mx, my, "watermark");
        card(c, cx, cy + 104, cw, 46, "Coordinates", "Player position with clean typography", DexterClient.SETTINGS.coordinates, mx, my, "coords");
        card(c, cx, cy + 156, cw, 46, "FPS Counter", "Live frame-rate indicator", DexterClient.SETTINGS.fps, mx, my, "fps");
        card(c, cx, cy + 208, cw, 46, "Armor Status", "Armor value indicator", DexterClient.SETTINGS.armorStatus, mx, my, "armor");
    }

    private void renderInterface(DrawContext c, int cx, int cy, int cw, int mx, int my) {
        option(c, cx, cy, cw, "Glass backdrop", "Layered translucent panel treatment", DexterClient.SETTINGS.blur, mx, my, "blur");
        option(c, cx, cy + 43, cw, "Glow effects", "Soft accent lighting around active UI", DexterClient.SETTINGS.glow, mx, my, "glow");
        option(c, cx, cy + 86, cw, "Ambient particles", "Subtle floating particles in the background", DexterClient.SETTINGS.particles, mx, my, "particles");
        option(c, cx, cy + 129, cw, "Smooth animations", "Ease transitions and hover states", DexterClient.SETTINGS.smoothAnimations, mx, my, "smooth");
        option(c, cx, cy + 172, cw, "Compact layout", "Reduce spacing between visual elements", DexterClient.SETTINGS.compactMode, mx, my, "compact");
        slider(c, cx, cy + 220, cw, "Glow intensity", DexterClient.SETTINGS.glowStrength, mx, my, true);
        slider(c, cx, cy + 263, cw, "Animation speed", DexterClient.SETTINGS.animationSpeed, mx, my, false);
    }

    private void renderTheme(DrawContext c, int cx, int cy, int cw, int mx, int my) {
        c.drawText(textRenderer, "ACCENT COLOR", cx, cy, MUTED, false);
        int[] colors = {0xFF9B72FF, 0xFF65A9FF, 0xFF55D6B0, 0xFFFFB45E, 0xFFFF6F91, 0xFFE7E9F2};
        String[] names = {"Violet", "Blue", "Mint", "Amber", "Rose", "Ice"};
        for (int i = 0; i < colors.length; i++) {
            int bx = cx + i * (cw / 6);
            boolean selected = DexterClient.SETTINGS.accent == colors[i];
            rounded(c, bx, cy + 24, 42, 42, 9, 0xFF242735);
            rounded(c, bx + 5, cy + 29, 32, 32, 7, colors[i]);
            if (selected) {
                c.fill(bx + 15, cy + 39, bx + 27, cy + 41, 0xFFFFFFFF);
                c.fill(bx + 20, cy + 35, bx + 22, cy + 45, 0xFFFFFFFF);
            }
            c.drawText(textRenderer, names[i], bx - 1, cy + 74, selected ? WHITE : MUTED, false);
        }
        rounded(c, cx, cy + 112, cw, 106, 9, CARD);
        c.drawTextWithShadow(textRenderer, "LIVE PREVIEW", cx + 14, cy + 126, WHITE);
        c.drawText(textRenderer, "The selected accent is used across the client UI.", cx + 14, cy + 143, MUTED, false);
        rounded(c, cx + 14, cy + 165, cw - 28, 35, 7, 0xFF252936);
        rounded(c, cx + 23, cy + 174, 18, 18, 5, DexterClient.SETTINGS.accent);
        c.drawText(textRenderer, "Dexter visual system", cx + 51, cy + 180, WHITE, false);
        rounded(c, cx, cy + 234, cw, 64, 9, CARD);
        c.drawText(textRenderer, "DESIGN PRESET", cx + 14, cy + 247, MUTED, false);
        c.drawTextWithShadow(textRenderer, "Nursultan-inspired / Dexter identity", cx + 14, cy + 266, WHITE);
    }

    private void card(DrawContext c, int x, int y, int w, int h, String title, String desc,
                      boolean enabled, int mx, int my, String id) {
        boolean hover = inside(mx, my, x, y, w, h);
        rounded(c, x, y, w, h, 8, hover ? 0xFF222633 : CARD);
        c.fill(x + 1, y + 1, x + 3, y + h - 1, enabled ? DexterClient.SETTINGS.accent : 0xFF353947);
        c.drawTextWithShadow(textRenderer, title, x + 13, y + 15, WHITE);
        c.drawText(textRenderer, desc, x + 13, y + 32, MUTED, false);
        toggle(c, x + w - 48, y + (h - 20) / 2, enabled);
    }

    private void option(DrawContext c, int x, int y, int w, String title, String desc,
                        boolean enabled, int mx, int my, String id) {
        rounded(c, x, y, w, 44, 7, inside(mx, my, x, y, w, 44) ? 0xFF222633 : CARD);
        c.drawTextWithShadow(textRenderer, title, x + 12, y + 8, WHITE);
        c.drawText(textRenderer, desc, x + 12, y + 23, MUTED, false);
        toggle(c, x + w - 48, y + 12, enabled);
    }

    private void slider(DrawContext c, int x, int y, int w, String label, int value, int mx, int my, boolean glow) {
        rounded(c, x, y, w, 40, 7, CARD);
        c.drawText(textRenderer, label, x + 12, y + 7, WHITE, false);
        c.drawText(textRenderer, value + "%", x + w - 42, y + 7, DexterClient.SETTINGS.accent, false);
        int sx = x + 12, sy = y + 25, sw = w - 24;
        rounded(c, sx, sy, sw, 4, 2, 0xFF343846);
        rounded(c, sx, sy, Math.max(4, sw * value / 100), 4, 2, DexterClient.SETTINGS.accent);
        rounded(c, sx + sw * value / 100 - 3, sy - 3, 10, 10, 5, 0xFFF2F0FA);
    }

    private void toggle(DrawContext c, int x, int y, boolean on) {
        rounded(c, x, y, 36, 20, 10, on ? DexterClient.SETTINGS.accent : 0xFF3A3E4C);
        rounded(c, on ? x + 19 : x + 3, y + 3, 14, 14, 7, 0xFFF7F5FC);
    }

    private void shadow(DrawContext c, int x, int y, int w, int h, int r) {
        for (int i = 8; i >= 1; i--) {
            rounded(c, x - i, y - i / 2, w + i * 2, h + i, r + i, (Math.max(3, 17 - i) << 24));
        }
    }

    private void rounded(DrawContext c, int x, int y, int w, int h, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) { c.fill(x, y, x + w, y + h, color); return; }
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (row < r) {
                double dy = r - row - 0.5;
                inset = r - (int)Math.sqrt(Math.max(0, r * r - dy * dy));
            } else if (row >= h - r) {
                double dy = row - (h - r) + 0.5;
                inset = r - (int)Math.sqrt(Math.max(0, r * r - dy * dy));
            }
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    private boolean inside(double mx, double my, int rx, int ry, int rw, int rh) {
        return mx >= rx && mx <= rx + rw && my >= ry && my <= ry + rh;
    }

    private String tabGlyph(int index) {
        return switch (index) { case 0 -> "✦"; case 1 -> "▦"; case 2 -> "◈"; default -> "◉"; };
    }
    private String pageTitle() {
        return switch (tab) { case 0 -> "Visual modules"; case 1 -> "HUD elements"; case 2 -> "Interface effects"; default -> "Appearance"; };
    }
    private String pageSubtitle() {
        return switch (tab) {
            case 0 -> "A clean collection of client-side visual features.";
            case 1 -> "Choose what information appears on your screen.";
            case 2 -> "Tune motion, lighting and interface density.";
            default -> "Make the Dexter visual identity yours.";
        };
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mx = click.x(), my = click.y();
        if (inside(mx, my, x + w - 34, y + 8, 25, 25)) { close(); return true; }
        int navX = x + 16, navY = y + 66;
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, navX, navY + i * 36, 128, 29)) { tab = i; return true; }
        }
        int cx = x + 164, cw = w - 184, cy = y + 112;
        if (tab == 0) {
            if (inside(mx,my,cx,cy,cw,62)) DexterClient.SETTINGS.arrayList = !DexterClient.SETTINGS.arrayList;
            else if (inside(mx,my,cx,cy+70,cw,62)) DexterClient.SETTINGS.potionEffects = !DexterClient.SETTINGS.potionEffects;
            else if (inside(mx,my,cx,cy+140,cw,62)) DexterClient.SETTINGS.keystrokes = !DexterClient.SETTINGS.keystrokes;
            else if (inside(mx,my,cx,cy+210,cw,62)) DexterClient.SETTINGS.crosshair = !DexterClient.SETTINGS.crosshair;
            else return super.mouseClicked(click, doubled);
            return true;
        }
        if (tab == 1) {
            if (inside(mx,my,cx,cy,cw,46)) DexterClient.SETTINGS.hudEnabled = !DexterClient.SETTINGS.hudEnabled;
            else if (inside(mx,my,cx,cy+52,cw,46)) DexterClient.SETTINGS.watermark = !DexterClient.SETTINGS.watermark;
            else if (inside(mx,my,cx,cy+104,cw,46)) DexterClient.SETTINGS.coordinates = !DexterClient.SETTINGS.coordinates;
            else if (inside(mx,my,cx,cy+156,cw,46)) DexterClient.SETTINGS.fps = !DexterClient.SETTINGS.fps;
            else if (inside(mx,my,cx,cy+208,cw,46)) DexterClient.SETTINGS.armorStatus = !DexterClient.SETTINGS.armorStatus;
            else return super.mouseClicked(click, doubled);
            return true;
        }
        if (tab == 2) {
            if (inside(mx,my,cx,cy,cw,44)) DexterClient.SETTINGS.blur = !DexterClient.SETTINGS.blur;
            else if (inside(mx,my,cx,cy+43,cw,39)) DexterClient.SETTINGS.glow = !DexterClient.SETTINGS.glow;
            else if (inside(mx,my,cx,cy+86,cw,39)) DexterClient.SETTINGS.particles = !DexterClient.SETTINGS.particles;
            else if (inside(mx,my,cx,cy+129,cw,39)) DexterClient.SETTINGS.smoothAnimations = !DexterClient.SETTINGS.smoothAnimations;
            else if (inside(mx,my,cx,cy+172,cw,39)) DexterClient.SETTINGS.compactMode = !DexterClient.SETTINGS.compactMode;
            else if (inside(mx,my,cx,cy+220,cw,40)) DexterClient.SETTINGS.glowStrength = valueFromMouse(mx,cx,cw);
            else if (inside(mx,my,cx,cy+263,cw,40)) DexterClient.SETTINGS.animationSpeed = valueFromMouse(mx,cx,cw);
            else return super.mouseClicked(click, doubled);
            return true;
        }
        if (tab == 3) {
            int[] colors = {0xFF9B72FF,0xFF65A9FF,0xFF55D6B0,0xFFFFB45E,0xFFFF6F91,0xFFE7E9F2};
            for (int i=0;i<colors.length;i++) {
                int bx=cx+i*(cw/6);
                if (inside(mx,my,bx,cy+24,42,42)) { DexterClient.SETTINGS.accent=colors[i]; return true; }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private int valueFromMouse(double mx, int x, int w) {
        return Math.max(0, Math.min(100, (int)(((mx - x - 12) / (w - 24)) * 100)));
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (tab == 2) {
            int cx = x + 164, cw = w - 184, cy = y + 112;
            if (inside(click.x(), click.y(), cx, cy + 220, cw, 40)) {
                DexterClient.SETTINGS.glowStrength = valueFromMouse(click.x(), cx, cw); return true;
            }
            if (inside(click.x(), click.y(), cx, cy + 263, cw, 40)) {
                DexterClient.SETTINGS.animationSpeed = valueFromMouse(click.x(), cx, cw); return true;
            }
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean shouldPause() { return false; }
}
