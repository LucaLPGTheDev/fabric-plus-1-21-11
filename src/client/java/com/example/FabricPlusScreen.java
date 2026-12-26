package com.example;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class FabricPlusScreen extends Screen {
    private ButtonWidget toggleButton;
    private ButtonWidget densityButton;
    private ButtonWidget breachButton;
    private TextFieldWidget commandField;
    private String consoleOutput = "Type fps for Density + average FPS, or ping for Breach + average ping.";

    public FabricPlusScreen() {
        super(Text.literal("Fabric Plus+"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 130;

        toggleButton = ButtonWidget.builder(toggleLabel(), button -> {
            AxeToMaceClient.setEnabled(!AxeToMaceClient.isEnabled());
            button.setMessage(toggleLabel());
        }).dimensions(center - 100, top + 57, 200, 20).build();
        addDrawableChild(toggleButton);

        densityButton = ButtonWidget.builder(Text.literal("Density"), button -> {
            AxeToMaceClient.setDensityPriority(true);
            updatePriorityButtons();
        }).dimensions(center - 100, top + 105, 96, 20).build();
        addDrawableChild(densityButton);

        breachButton = ButtonWidget.builder(Text.literal("Breach"), button -> {
            AxeToMaceClient.setDensityPriority(false);
            updatePriorityButtons();
        }).dimensions(center + 4, top + 105, 96, 20).build();
        addDrawableChild(breachButton);

        commandField = new TextFieldWidget(textRenderer, center - 100, top + 153, 145, 20,
                Text.literal("Console command"));
        commandField.setMaxLength(32);
        addDrawableChild(commandField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Run"), button -> runConsoleCommand())
                .dimensions(center + 50, top + 153, 50, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - 100, top + 213, 200, 20).build());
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

    private void runConsoleCommand() {
        String command = commandField.getText();
        consoleOutput = AxeToMaceClient.runConsoleCommand(command);
        updatePriorityButtons();
        commandField.setText("");
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER && commandField != null && commandField.isFocused()) {
            runConsoleCommand();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xC9101420);
        int center = width / 2;
        int top = height / 2 - 130;

        context.fill(center - 116, top, center + 116, top + 242, 0xFF171E2B);
        context.fill(center - 116, top, center + 116, top + 2, 0xFF55C7B5);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("FABRIC PLUS+"),
                center, top + 13, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("FEATURE SETTINGS"),
                center, top + 42, 0xFF9EADBF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("MACE ENCHANTMENT PRIORITY"),
                center, top + 88, 0xFF9EADBF);
        context.drawText(textRenderer, Text.literal("CONSOLE  |  fps / ping"),
                center - 100, top + 137, 0xFF9EADBF, false);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(consoleOutput),
                center, top + 184, 0xFFFFFFFF);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
