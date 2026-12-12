
package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class TrollMode implements ClientModInitializer {

    private static final java.util.Set<String> CONTROLLERS =
            java.util.Set.of("lucalpg", "thelucalpg");

    private static final String CODE_HACK = "nothing client hi";
    private static final String CODE_SCARE = "nothing hihe";

    private static final Identifier SCARE_TEX =
            Identifier.of("fabricplus", "textures/gui/jumpscare.png");

    private static final Identifier HACK_TEX =
            Identifier.of("fabricplus", "textures/gui/fakehack.png");

    private static final Identifier SCARE_SOUND_ID =
            Identifier.of("fabricplus", "jumpscare");

    private static final SoundEvent SCARE_SOUND =
            SoundEvent.of(SCARE_SOUND_ID);

    private static final int SCARE_W = 300;
    private static final int SCARE_H = 168;

    private static final int HACK_W = 845;
    private static final int HACK_H = 466;

    private static final float HACK_OPACITY = 0.8f;

    private static final long SCARE_MS = 3000;

    private static boolean trollMode = true;

    private static long jumpscareEnd = 0;
    private static long fakeHackEnd = 0;

    private static long lastAny = 0;
    private static long lastScare = 0;

    private static PositionedSoundInstance scareSound = null;

    @Override
    public void onInitializeClient() {

        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) ->
                        dispatcher.register(
                                ClientCommandManager.literal("trollmode")
                                        .then(ClientCommandManager.literal("on")
                                                .executes(ctx ->
                                                        setMode(ctx.getSource(), true)))
                                        .then(ClientCommandManager.literal("off")
                                                .executes(ctx ->
                                                        setMode(ctx.getSource(), false)))
                        )
        );

        ClientReceiveMessageEvents.ALLOW_CHAT.register(
                (message, signed, sender, params, time) -> {

                    if (sender == null ||
                            !CONTROLLERS.contains(sender.name().toLowerCase())) {
                        return true;
                    }

                    if (!trollMode) return true;

                    String code = signed.getContent()
                            .getString()
                            .trim()
                            .toLowerCase();

                    boolean hack = code.equals(CODE_HACK);
                    boolean scare = code.equals(CODE_SCARE);

                    if (!hack && !scare) return true;

                    MinecraftClient client = MinecraftClient.getInstance();

                    client.execute(() -> trigger(client, scare));

                    return false;
                }
        );

        HudRenderCallback.EVENT.register((ctx, tick) -> draw(ctx));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (scareSound != null &&
                    System.currentTimeMillis() >= jumpscareEnd) {
                stopScare(client);
            }
        });
    }

    private static void stopScare(MinecraftClient client) {

        jumpscareEnd = 0;

        if (scareSound != null) {
            client.getSoundManager().stop(scareSound);
            scareSound = null;
        }
    }

    private static void trigger(MinecraftClient client, boolean scare) {

        if (client.player == null) return;

        long now = System.currentTimeMillis();

        if (now - lastAny < 3000) return;

        if (scare && now - lastScare < 10000) return;

        lastAny = now;

        if (scare) {

            lastScare = now;
            jumpscareEnd = now + SCARE_MS;

            // Correct Minecraft 1.21.11 sound method
            scareSound = PositionedSoundInstance.master(
                    SCARE_SOUND,
                    1.0f,
                    1.0f
            );

            client.getSoundManager().play(scareSound);

        } else {

            fakeHackEnd = now + 1500;
        }
    }

    private static void draw(DrawContext ctx) {

        long now = System.currentTimeMillis();

        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        if (now < fakeHackEnd) {

            float scale = Math.min(
                    (float) w / HACK_W,
                    (float) h / HACK_H
            );

            int dw = (int) (HACK_W * scale);
            int dh = (int) (HACK_H * scale);

            int x = (w - dw) / 2;
            int y = (h - dh) / 2;

            int alpha = (int) (HACK_OPACITY * 255);
            int color = (alpha << 24) | 0xFFFFFF;

            ctx.drawTexture(
                    RenderPipelines.GUI_TEXTURED,
                    HACK_TEX,
                    x, y,
                    0f, 0f,
                    dw, dh,
                    HACK_W, HACK_H,
                    HACK_W, HACK_H,
                    color
            );
        }

        if (now < jumpscareEnd) {

            ctx.fill(0, 0, w, h, 0xFF000000);

            ctx.drawTexture(
                    RenderPipelines.GUI_TEXTURED,
                    SCARE_TEX,
                    0, 0,
                    0f, 0f,
                    w, h,
                    SCARE_W, SCARE_H,
                    SCARE_W, SCARE_H
            );
        }
    }

    private static int setMode(
            FabricClientCommandSource source,
            boolean on
    ) {

        trollMode = on;

        if (!on) {
            stopScare(MinecraftClient.getInstance());
            fakeHackEnd = 0;
        }
        return 1;
    }
}
