package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class AxeToMaceClient implements ClientModInitializer {
    private static final int DELAY_TICKS = 1; // 1 tick = 50ms, 10 = 500ms

    private static boolean enabled = true;
    private static boolean preferDensity = true;
    private static boolean wasAttackDown = false;
    private static int axeCountdown = 0; // >0 = axe hit pending

    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fabricplus.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyBinding.Category.create(Identifier.of("fabricplus", "main"))));

        // /priority Density Mace  or  /priority Breach Mace
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            for (String name : new String[]{"Density", "density", "Breach", "breach"}) {
                boolean density = name.equalsIgnoreCase("density");
                dispatcher.register(ClientCommandManager.literal("priority")
                        .then(ClientCommandManager.literal(name)
                                .executes(ctx -> setPriority(ctx.getSource(), density))
                                .then(ClientCommandManager.literal("Mace")
                                        .executes(ctx -> setPriority(ctx.getSource(), density)))
                                .then(ClientCommandManager.literal("mace")
                                        .executes(ctx -> setPriority(ctx.getSource(), density)))));
            }
        });

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                axeCountdown = 0;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal(
                            "Fabric Plus+: " + (enabled ? "ON" : "OFF")), true);
                }
            }

            if (client.player == null || client.interactionManager == null) return;

            boolean down = client.options.attackKey.isPressed();
            boolean clicked = down && !wasAttackDown;
            wasAttackDown = down;

            if (!enabled || client.currentScreen != null) {
                axeCountdown = 0;
                return;
            }

            // pending auto-hit with the axe
            if (axeCountdown > 0) {
                axeCountdown--;
                if (axeCountdown == 0) autoAxeHit(client);
            }

            if (!clicked) return;

            ItemStack held = client.player.getMainHandStack();

            if (held.isIn(ItemTags.AXES)) {
                // axe in hand: swap to best mace, this click lands with the mace
                int best = -1, bestScore = -1;
                for (int i = 0; i < 9; i++) {
                    int score = maceScore(client.player.getInventory().getStack(i));
                    if (score > bestScore) { bestScore = score; best = i; }
                }
                if (best != -1) client.player.getInventory().setSelectedSlot(best);
            } else if (held.isOf(Items.MACE)) {
                // mace in hand: manual click lands, then auto swap to axe + click
                axeCountdown = DELAY_TICKS;
            }
        });
    }

    private static void autoAxeHit(MinecraftClient client) {
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isIn(ItemTags.AXES)) {
                client.player.getInventory().setSelectedSlot(i);
                if (client.crosshairTarget instanceof EntityHitResult hit) {
                    client.interactionManager.attackEntity(client.player, hit.getEntity());
                }
                client.player.swingHand(Hand.MAIN_HAND);
                return;
            }
        }
    }

    private static int setPriority(FabricClientCommandSource source, boolean density) {
        preferDensity = density;
        source.sendFeedback(Text.literal("Mace priority: " + (density ? "Density" : "Breach")));
        return 1;
    }

    // -1 = not a mace, 1 = any mace, 2 = has the preferred enchant
    private static int maceScore(ItemStack stack) {
        if (!stack.isOf(Items.MACE)) return -1;
        RegistryKey<Enchantment> wanted = preferDensity ? Enchantments.DENSITY : Enchantments.BREACH;
        boolean has = stack.getEnchantments().getEnchantments()
                .stream().anyMatch(e -> e.matchesKey(wanted));
        return has ? 2 : 1;
    }
}
