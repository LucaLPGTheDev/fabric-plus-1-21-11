package com.example;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class FabricPlusScreen extends Screen {
    private ButtonWidget toggleButton;
    private ButtonWidget densityButton;
    private ButtonWidget breachButton;

    public FabricPlusScreen() {
        super(Text.literal("Fabric Plus+"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 78;

        toggleButton = ButtonWidget.builder(toggleLabel(), button -> {
            AxeToMaceClient.setEnabled(!AxeToMaceClient.isEnabled());
            button.setMessage(toggleLabel());
        }).dimensions(center - 100, top + 34, 200, 22).build();
        addDrawableChild(toggleButton);

        densityButton = ButtonWidget.builder(Text.literal("Density"), button -> {
            AxeToMaceClient.setDensityPriority(true);
            updatePriorityButtons();
        }).dimensions(center - 100, top + 91, 96, 22).build();
        addDrawableChild(densityButton);

        breachButton = ButtonWidget.builder(Text.literal("Breach"), button -> {
            AxeToMaceClient.setDensityPriority(false);
            updatePriorityButtons();
        }).dimensions(center + 4, top + 91, 96, 22).build();
        addDrawableChild(breachButton);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - 100, top + 129, 200, 20).build());
        updatePriorityButtons();
    }

    private Text toggleLabel() {
        return Text.literal("Axe to Mace: " + (AxeToMaceClient.isEnabled() ? "ON" : "OFF"));
    }

    private void updatePriorityButtons() {
        boolean density = AxeToMaceClient.isDensityPriority();
        densityButton.setMessage(Text.literal(density ? "✓ Density" : "Density"));
        breachButton.setMessage(Text.literal(density ? "Breach" : "✓ Breach"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xC9101420);
        int center = width / 2;
        int top = height / 2 - 92;

        context.fill(center - 116, top, center + 116, top + 177, 0xFF171E2B);
        context.fill(center - 116, top, center + 116, top + 2, 0xFF55C7B5);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("FABRIC PLUS+"),
                center, top + 13, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("FEATURE SETTINGS"),
                center, top + 59, 0xFF9EADBF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("MACE ENCHANTMENT PRIORITY"),
                center, top + 105, 0xFF9EADBF);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
