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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;
import java.util.Deque;

public class AxeToMaceClient implements ClientModInitializer {
    private static final int DELAY_TICKS = 1;

    private static boolean enabled = true;
    private static boolean preferDensity = true;
    private static boolean wasAttackDown = false;
    private static int axeCountdown = 0;

    private static KeyBinding menuKey;
    private static KeyBinding debugKey;
    private static final Deque<Integer> fpsSamples = new ArrayDeque<>();
    private static final Deque<Integer> pingSamples = new ArrayDeque<>();
    private static int metricTickCounter = 0;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("fabricplus", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fabricplus.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                category));
        debugKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fabricplus.open_debug",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F8,
                category));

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

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++metricTickCounter >= 20) {
                metricTickCounter = 0;
                addSample(fpsSamples, client.getCurrentFps());
                if (client.player != null && client.getNetworkHandler() != null) {
                    var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                    if (entry != null) addSample(pingSamples, entry.getLatency());
                    else pingSamples.clear();
                } else {
                    pingSamples.clear();
                }
            }
        });

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new FabricPlusScreen());
                } else if (client.currentScreen instanceof FabricPlusScreen) {
                    client.setScreen(null);
                }
            }
            while (debugKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new FabricPlusDebugScreen());
                } else if (client.currentScreen instanceof FabricPlusDebugScreen) {
                    client.setScreen(null);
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

            if (axeCountdown > 0) {
                axeCountdown--;
                if (axeCountdown == 0) autoAxeHit(client);
            }

            if (!clicked) return;

            ItemStack held = client.player.getMainHandStack();

            // Only swap between axe and mace while targeting another player.
            if (!(client.crosshairTarget instanceof EntityHitResult hit)
                    || !(hit.getEntity() instanceof PlayerEntity target)
                    || target == client.player) {
                return;
            }

            if (held.isIn(ItemTags.AXES)) {
                int best = -1, bestScore = -1;
                for (int i = 0; i < 9; i++) {
                    int score = maceScore(client.player.getInventory().getStack(i));
                    if (score > bestScore) { bestScore = score; best = i; }
                }
                if (best != -1) client.player.getInventory().setSelectedSlot(best);
            } else if (held.isOf(Items.MACE) && target.isBlocking()) {
                // Only use the axe when the targeted player is actually blocking.
                axeCountdown = DELAY_TICKS;
            }
        });
    }

    private static void autoAxeHit(MinecraftClient client) {
        if (!(client.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof PlayerEntity target)
                || target == client.player || !target.isBlocking()) {
            return;
        }

        int maceSlot = client.player.getInventory().getSelectedSlot();
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isIn(ItemTags.AXES)) {
                client.player.getInventory().setSelectedSlot(i);
                client.interactionManager.attackEntity(client.player, target);
                client.player.swingHand(Hand.MAIN_HAND);
                // Return to the mace after sending the axe attack.
                client.player.getInventory().setSelectedSlot(maceSlot);
                return;
            }
        }
    }

    private static void addSample(Deque<Integer> samples, int value) {
        samples.addLast(value);
        while (samples.size() > 10) samples.removeFirst();
    }

    private static int average(Deque<Integer> samples) {
        if (samples.isEmpty()) return -1;
        return (int) Math.round(samples.stream().mapToInt(Integer::intValue).average().orElse(-1));
    }

    public static int getAverageFps() {
        return average(fpsSamples);
    }

    public static int getFpsSampleCount() {
        return fpsSamples.size();
    }

    public static int getAveragePing() {
        return average(pingSamples);
    }

    public static int getPingSampleCount() {
        return pingSamples.size();
    }

    public static String runConsoleCommand(String command) {
        String normalized = command.trim().toLowerCase(java.util.Locale.ROOT);
        if (normalized.equals("fps")) {
            preferDensity = true;
            int value = getAverageFps();
            String metric = value < 0 ? "Collecting FPS samples..." :
                    "Average FPS (last 10 seconds): " + value +
                    (getFpsSampleCount() < 10 ? " (warming up: " + getFpsSampleCount() + "/10 seconds)" : "");
            return "Density selected | " + metric;
        }
        if (normalized.equals("ping")) {
            preferDensity = false;
            int value = getAveragePing();
            String metric = value < 0 ? "Ping unavailable; join a server to collect samples." :
                    "Average ping (last 10 seconds): " + value + " ms" +
                    (getPingSampleCount() < 10 ? " (warming up: " + getPingSampleCount() + "/10 seconds)" : "");
            return "Breach selected | " + metric;
        }
        return "Unknown command. Available commands: fps, ping";
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        axeCountdown = 0;
    }

    public static boolean isDensityPriority() {
        return preferDensity;
    }

    public static void setDensityPriority(boolean value) {
        preferDensity = value;
    }

    private static int setPriority(FabricClientCommandSource source, boolean density) {
        preferDensity = density;
        source.sendFeedback(Text.literal("Mace priority: " + (density ? "Density" : "Breach")));
        return 1;
    }

    private static int maceScore(ItemStack stack) {
        if (!stack.isOf(Items.MACE)) return -1;
        RegistryKey<Enchantment> wanted = preferDensity ? Enchantments.DENSITY : Enchantments.BREACH;
        boolean has = stack.getEnchantments().getEnchantments()
                .stream().anyMatch(e -> e.matchesKey(wanted));
        return has ? 2 : 1;
    }
}
