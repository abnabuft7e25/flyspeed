package com.example.flyspeed;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class FlySpeedClient implements ClientModInitializer {
    private static final float VANILLA_SPEED = 0.05f;
    private static final float STEP = 0.5f;
    private static final float MIN = 0.5f;
    private static final float MAX = 10.0f;

    private static float multiplier = 1.0f;

    private static KeyBinding speedUp;
    private static KeyBinding speedDown;
    private static KeyBinding reset;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category =
                KeyBinding.Category.create(Identifier.of("flyspeed", "main"));

        speedUp = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.flyspeed.up", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_BRACKET, category));
        speedDown = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.flyspeed.down", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_BRACKET, category));
        reset = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.flyspeed.reset", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_BACKSLASH, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (speedUp.wasPressed()) {
                multiplier = Math.min(MAX, multiplier + STEP);
                announce(client);
            }
            while (speedDown.wasPressed()) {
                multiplier = Math.max(MIN, multiplier - STEP);
                announce(client);
            }
            while (reset.wasPressed()) {
                multiplier = 1.0f;
                announce(client);
            }

            client.player.getAbilities().setFlySpeed(VANILLA_SPEED * multiplier);
        });
    }

    private static void announce(MinecraftClient client) {
        client.player.sendMessage(Text.literal("Fly speed: " + multiplier + "x"), true);
    }
}
