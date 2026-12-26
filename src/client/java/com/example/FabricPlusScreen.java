package com.example;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class FabricPlusScreen extends Screen {
    private ButtonWidget enabledButton;

    public FabricPlusScreen() {
        super(Text.literal("Fabric Plus+ Menu"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        int top = height / 2 - 55;

        enabledButton = ButtonWidget.builder(enabledLabel(), button -> {
            AxeToMaceClient.setEnabled(!AxeToMaceClient.isEnabled());
            button.setMessage(enabledLabel());
        }).dimensions(center - 100, top + 55, 200, 24).build();
        addDrawableChild(enabledButton);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - 100, top + 95, 200, 20).build());
    }

    private Text enabledLabel() {
        return Text.literal(AxeToMaceClient.isEnabled() ? "Enabled" : "Disabled");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xC9101420);
        int center = width / 2;
        int top = height / 2 - 55;
        context.fill(center - 125, top, center + 125, top + 135, 0xFF171E2B);
        context.fill(center - 125, top, center + 125, top + 2, 0xFF55C7B5);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("FABRIC PLUS+"),
                center, top + 17, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("FEATURE"),
                center, top + 34, 0xFF9EADBF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
