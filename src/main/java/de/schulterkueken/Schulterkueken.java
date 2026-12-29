package de.schulterkueken;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Schulterkueken implements ClientModInitializer {
    /** 0 = rechts, 1 = links, 2 = aus */
    static int seite = 0;
    static int variante = 0;

    @Override
    public void onInitializeClient() {
        Texturen.laden();

        KeyMapping.Category kategorie = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("schulterkueken", "main"));
        KeyMapping seiteTaste = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.schulterkueken.seite", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, kategorie));
        KeyMapping farbTaste = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.schulterkueken.variante", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, kategorie));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (seiteTaste.consumeClick()) {
                seite = (seite + 1) % 3;
                melden(client, "Küken: " + new String[]{"rechte Schulter", "linke Schulter", "aus"}[seite]);
            }
            while (farbTaste.consumeClick()) {
                variante = (variante + 1) % 3;
                melden(client, "Küken: " + new String[]{"gemäßigt", "warm", "kalt"}[variante]);
            }
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((typ, renderer, helfer, kontext) -> {
            if (renderer instanceof AvatarRenderer<?> spieler) {
                helfer.register(new KuekenLayer(spieler));
            }
        });
    }

    private static void melden(Minecraft client, String text) {
        if (client.player != null) client.player.displayClientMessage(Component.literal(text), true);
    }
}
