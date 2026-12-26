package com.example;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

public class FabricPlusDebugScreen extends Screen {
    private enum Tab { DEBUG, CONSOLE, SETTINGS }
    private Tab activeTab = Tab.DEBUG;
    private TextFieldWidget commandField;
    private ButtonWidget runButton;
    private ButtonWidget gradientButton;
    private String consoleOutput = "Enter fps or ping.";
    private int gradientIndex = 0;

    private static final int[][] GRADIENTS = {
            {0xFF0A0A0A, 0xFF2B2B2B},
            {0xFF0D1B2A, 0xFF1B263B},
            {0xFF000000, 0xFF1A1A1A},
            {0xFF1A0000, 0xFF330000},
            {0xFF001A00, 0xFF003300},
            {0xFF10002B, 0xFF240046}
    };
    private static final String[] GRADIENT_NAMES = {
            "Black / Dark Gray", "Blue", "Black", "Red", "Green", "Purple"
    };

    public FabricPlusDebugScreen() {
        super(Text.literal("Fabric Plus+ Debug"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        int left = center - 160;

        addDrawableChild(ButtonWidget.builder(Text.literal("Debug"), b -> setTab(Tab.DEBUG))
                .dimensions(left, 42, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Console"), b -> setTab(Tab.CONSOLE))
                .dimensions(left + 105, 42, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Settings"), b -> setTab(Tab.SETTINGS))
                .dimensions(left + 210, 42, 110, 20).build());

        commandField = new TextFieldWidget(textRenderer, center - 145, height / 2 - 5,
                220, 20, Text.literal("Command"));
        commandField.setMaxLength(32);
        addDrawableChild(commandField);

        runButton = ButtonWidget.builder(Text.literal("Run"), b -> runCommand())
                .dimensions(center + 80, height / 2 - 5, 65, 20).build();
        addDrawableChild(runButton);

        gradientButton = ButtonWidget.builder(gradientLabel(), b -> {
            gradientIndex = (gradientIndex + 1) % GRADIENT_NAMES.length;
            b.setMessage(gradientLabel());
        }).dimensions(center - 100, height / 2 - 5, 200, 22).build();
        addDrawableChild(gradientButton);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(center - 100, height - 42, 200, 20).build());
        refreshTab();
    }

    private Text gradientLabel() {
        return Text.literal("Background: " + GRADIENT_NAMES[gradientIndex]);
    }

    private void setTab(Tab tab) {
        activeTab = tab;
        refreshTab();
    }

    private void refreshTab() {
        if (commandField != null) {
            commandField.visible = activeTab == Tab.CONSOLE;
            runButton.visible = activeTab == Tab.CONSOLE;
            gradientButton.visible = activeTab == Tab.SETTINGS;
        }
    }

    private void runCommand() {
        consoleOutput = AxeToMaceClient.runConsoleCommand(commandField.getText());
        commandField.setText("");
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() ==  GLFW.GLFW_KEY_ENTER && activeTab == Tab.CONSOLE && commandField.isFocused()) {
            runCommand();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int[] gradient = GRADIENTS[gradientIndex];
        context.fillGradient(0, 0, width, height, gradient[0], gradient[1]);
        int center = width / 2;
        int left = center - 160;
        int top = 25;
        context.fill(left - 12, top, left + 332, height - 30, 0xE8171E2B);
        context.fill(left - 12, top, left + 332, top + 2, 0xFF55C7B5);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("FABRIC PLUS+"),
                center, top + 12, 0xFFFFFFFF);

        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(activeTab == Tab.DEBUG ? "DEBUG CONSOLE" :
                        activeTab == Tab.CONSOLE ? "COMMAND CONSOLE" : "APPEARANCE SETTINGS"),
                center, 78, 0xFF9EADBF);

        if (activeTab == Tab.DEBUG) {
            int fps = AxeToMaceClient.getAverageFps();
            int ping = AxeToMaceClient.getAveragePing();
            String fpsText = fps < 0 ? "Collecting samples..." : fps + " FPS";
            String pingText = ping < 0 ? "Unavailable (join a server)" : ping + " ms";
            context.drawText(textRenderer, Text.literal("Average FPS (last 10 seconds): " + fpsText),
                    left + 8, 118, 0xFF55FF55, false);
            context.drawText(textRenderer, Text.literal("Average ping (last 10 seconds): " + pingText),
                    left + 8, 140, 0xFF55C7B5, false);
            context.drawText(textRenderer, Text.literal("Metrics update once per second."),
                    left + 8, 174, 0xFFB8C2D0, false);
        } else if (activeTab == Tab.CONSOLE) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.literal("Commands: fps = Density  |  ping = Breach"),
                    center, height / 2 - 35, 0xFFB8C2D0);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(consoleOutput),
                    center, height / 2 + 30, 0xFFFFFFFF);
        } else {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.literal("Choose a background gradient."),
                    center, height / 2 - 35, 0xFFB8C2D0);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
