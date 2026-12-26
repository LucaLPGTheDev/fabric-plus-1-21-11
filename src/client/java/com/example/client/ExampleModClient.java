package com.example.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class ExampleModClient implements ClientModInitializer {
    private static KeyBinding openMenuKey;

    // Silent feature toggle state; no chat message, toast, or screen is opened.
    private static boolean featureEnabled;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fabricplus.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_SEMICOLON,
                KeyBinding.Category.create(Identifier.of("fabricplus", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                featureEnabled = !featureEnabled;
            }
        });
    }

    public static boolean isFeatureEnabled() {
        return featureEnabled;
    }
}
