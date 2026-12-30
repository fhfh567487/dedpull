package dev.dexter.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class DexterClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 330;
    private static final int PANEL_HEIGHT = 270;
    private int panelX;
    private int panelY;

    public DexterClickGuiScreen() {
        super(Text.literal("Professional Dexter Client"));
    }

    @Override
    protected void init() {
        panelX = (width - PANEL_WIDTH) / 2;
        panelY = (height - PANEL_HEIGHT) / 2;
        clearChildren();

        addDrawableChild(toggleButton("HUD", 65, () -> DexterClient.SETTINGS.hudEnabled,
                () -> DexterClient.SETTINGS.hudEnabled = !DexterClient.SETTINGS.hudEnabled));
        addDrawableChild(toggleButton("Watermark", 101, () -> DexterClient.SETTINGS.watermark,
                () -> DexterClient.SETTINGS.watermark = !DexterClient.SETTINGS.watermark));
        addDrawableChild(toggleButton("Coordinates", 137, () -> DexterClient.SETTINGS.coordinates,
                () -> DexterClient.SETTINGS.coordinates = !DexterClient.SETTINGS.coordinates));
        addDrawableChild(toggleButton("FPS Counter", 173, () -> DexterClient.SETTINGS.fps,
                () -> DexterClient.SETTINGS.fps = !DexterClient.SETTINGS.fps));
        addDrawableChild(toggleButton("Armor Status", 209, () -> DexterClient.SETTINGS.armorStatus,
                () -> DexterClient.SETTINGS.armorStatus = !DexterClient.SETTINGS.armorStatus));
    }

    private ButtonWidget toggleButton(String name, int offsetY,
                                      java.util.function.BooleanSupplier enabled, Runnable toggle) {
        return ButtonWidget.builder(toggleText(name, enabled.getAsBoolean()), button -> {
            toggle.run();
            button.setMessage(toggleText(name, enabled.getAsBoolean()));
        }).dimensions(panelX + 18, panelY + offsetY, PANEL_WIDTH - 36, 25).build();
    }

    private Text toggleText(String name, boolean enabled) {
        return Text.literal(name + "   " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, 0xF20B0D14);
        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + 3, 0xFF8B5CF6);
        context.drawTextWithShadow(textRenderer, "DEXTER CLIENT", panelX + 18, panelY + 16, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "VISUAL SETTINGS", panelX + 18, panelY + 36, 0xFF9CA3AF);
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(textRenderer, "RIGHT SHIFT  /  CLOSE",
                panelX + 18, panelY + PANEL_HEIGHT - 18, 0xFF737B8C);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
