package dev.dexter.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class DexterClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 310;
    private static final int PANEL_HEIGHT = 238;
    private int panelX;
    private int panelY;

    public DexterClickGuiScreen() {
        super(Text.literal("Professional Dexter Client"));
    }

    @Override
    protected void init() {
        panelX = (width - PANEL_WIDTH) / 2;
        panelY = (height - PANEL_HEIGHT) / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, 0xF20B0D14);
        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + 3, 0xFF8B5CF6);
        context.drawTextWithShadow(textRenderer, "DEXTER CLIENT", panelX + 18, panelY + 16, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "VISUAL SETTINGS", panelX + 18, panelY + 34, 0xFF9CA3AF);
        drawToggle(context, "HUD", DexterClient.SETTINGS.hudEnabled, 65);
        drawToggle(context, "Watermark", DexterClient.SETTINGS.watermark, 99);
        drawToggle(context, "Coordinates", DexterClient.SETTINGS.coordinates, 133);
        drawToggle(context, "FPS Counter", DexterClient.SETTINGS.fps, 167);
        drawToggle(context, "Armor Status", DexterClient.SETTINGS.armorStatus, 201);
        context.drawTextWithShadow(textRenderer, "RIGHT SHIFT  /  CLOSE", panelX + 18, panelY + PANEL_HEIGHT - 18, 0xFF737B8C);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawToggle(DrawContext context, String label, boolean enabled, int offsetY) {
        int x = panelX + 18;
        int y = panelY + offsetY;
        context.drawTextWithShadow(textRenderer, label, x, y, 0xFFE5E7EB);
        int color = enabled ? 0xFF8B5CF6 : 0xFF343846;
        context.fill(panelX + PANEL_WIDTH - 62, y - 3, panelX + PANEL_WIDTH - 18, y + 13, color);
        String state = enabled ? "ON" : "OFF";
        int textWidth = textRenderer.getWidth(state);
        context.drawTextWithShadow(textRenderer, state, panelX + PANEL_WIDTH - 40 - textWidth / 2, y, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= panelX + 12 && mouseX <= panelX + PANEL_WIDTH - 12) {
            int row = (int) ((mouseY - (panelY + 65)) / 34);
            if (row >= 0 && row <= 4) {
                switch (row) {
                    case 0 -> DexterClient.SETTINGS.hudEnabled = !DexterClient.SETTINGS.hudEnabled;
                    case 1 -> DexterClient.SETTINGS.watermark = !DexterClient.SETTINGS.watermark;
                    case 2 -> DexterClient.SETTINGS.coordinates = !DexterClient.SETTINGS.coordinates;
                    case 3 -> DexterClient.SETTINGS.fps = !DexterClient.SETTINGS.fps;
                    case 4 -> DexterClient.SETTINGS.armorStatus = !DexterClient.SETTINGS.armorStatus;
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
