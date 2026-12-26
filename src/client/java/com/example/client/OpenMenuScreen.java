package com.example.client;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Non-combat configuration menu. This screen intentionally does not automate
 * attacks, target players, switch weapons, or interact with entities.
 */
public final class OpenMenuScreen extends Screen {
    public OpenMenuScreen() {
        super(Text.translatable("screen.fabricplus.open_menu"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("gui.back"),
                button -> this.close()
        ).dimensions(centerX - 100, centerY + 36, 200, 20).build());
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext context,
                       int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                this.height / 2 - 48,
                0xFFFFFF
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.translatable("screen.fabricplus.open_menu.description"),
                this.width / 2,
                this.height / 2 - 20,
                0xB0B0B0
        );
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
