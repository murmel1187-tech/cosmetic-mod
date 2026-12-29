package de.schulterkueken;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Schulterkueken implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Einstellungen.laden();
        Texturen.laden();

        KeyMapping.Category kategorie = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("schulterkueken", "main"));
        KeyMapping menueTaste = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.schulterkueken.menue", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, kategorie));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menueTaste.consumeClick()) {
                client.setScreen(new CosmeticMenue());
            }
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((typ, renderer, helfer, kontext) -> {
            if (renderer instanceof AvatarRenderer<?> spieler) {
                helfer.register(new KuekenLayer(spieler));
                helfer.register(new ExtrasLayer(spieler, kontext.bakeLayer(ModelLayers.SALMON)));
            }
        });
    }
}
