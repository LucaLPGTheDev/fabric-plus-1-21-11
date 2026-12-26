package com.example;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class FabricPlusDebugScreen extends Screen {
    public FabricPlusDebugScreen() {
        super(Text.literal("Fabric Plus+ Debug"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xD9000000);
        int center = width / 2;
        int top = height / 2 - 65;
        context.fill(center - 150, top, center + 150, top + 130, 0xFF171E2B);
        context.fill(center - 150, top, center + 150, top + 2, 0xFF55C7B5);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("FABRIC PLUS+ DEBUG"),
                center, top + 14, 0xFFFFFFFF);

        int fps = AxeToMaceClient.getAverageFps();
        int ping = AxeToMaceClient.getAveragePing();
        String fpsText = fps < 0 ? "Collecting samples..." : fps + " FPS";
        String pingText = ping < 0 ? "Unavailable (join a server)" : ping + " ms";

        context.drawText(textRenderer, Text.literal("Average FPS (last 10 seconds): " + fpsText),
                center - 130, top + 48, 0xFF55FF55, false);
        context.drawText(textRenderer, Text.literal("Average ping (last 10 seconds): " + pingText),
                center - 130, top + 70, 0xFF55C7B5, false);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Press ESC to close"),
                center, top + 105, 0xFF9EADBF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
