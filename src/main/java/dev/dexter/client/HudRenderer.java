package dev.dexter.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

public final class HudRenderer {
    private HudRenderer() {}

    public static void register() {
        HudElementRegistry.addLast(DexterClient.id("main_hud"), HudRenderer::render);
    }

    private static void render(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        DexterSettings settings = DexterClient.SETTINGS;
        if (!settings.hudEnabled) return;

        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null) return;

        int x = 10;
        int y = 10;
        if (settings.watermark) {
            drawPanel(context, x, y, 154, 23);
            context.fill(x, y, x + 3, y + 23, 0xFF9B6DFF);
            context.drawTextWithShadow(client.textRenderer, "DEXTER", x + 11, y + 7, 0xFFFFFFFF);
            context.drawTextWithShadow(client.textRenderer, "CLIENT", x + 65, y + 7, 0xFFBCA7FF);
            y += 29;
        }

        if (settings.coordinates) {
            BlockPos pos = player.getBlockPos();
            String coords = "XYZ  " + pos.getX() + "  " + pos.getY() + "  " + pos.getZ();
            drawPanel(context, x, y, client.textRenderer.getWidth(coords) + 18, 21);
            context.drawTextWithShadow(client.textRenderer, coords, x + 9, y + 6, 0xFFE9E7F2);
        }

        if (settings.fps) {
            String fps = client.getCurrentFps() + " FPS";
            int right = client.getWindow().getScaledWidth() - 10;
            int width = client.textRenderer.getWidth(fps) + 18;
            drawPanel(context, right - width, 10, width, 22);
            context.drawTextWithShadow(client.textRenderer, fps, right - width + 9, 17, 0xFFE9E7F2);
        }

        if (settings.armorStatus) {
            String armor = "ARMOR  " + player.getArmor();
            int right = client.getWindow().getScaledWidth() - 10;
            int width = client.textRenderer.getWidth(armor) + 18;
            drawPanel(context, right - width, 38, width, 22);
            context.drawTextWithShadow(client.textRenderer, armor, right - width + 9, 45, 0xFFE9E7F2);
        }
    }

    private static void drawPanel(DrawContext context, int x, int y, int width, int height) {
        context.fill(x, y, x + width, y + height, 0xB90B0D16);
        context.fill(x, y + height - 1, x + width, y + height, 0xFF383044);
    }
}
