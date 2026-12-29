package de.schulterkueken;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipFile;

/**
 * Holt die Original-Texturen aus dem offiziellen 26.1-Client von Mojangs Servern
 * (einmalig), damit die Mod selbst keine Mojang-Dateien enthalten muss.
 */
final class Texturen {
    private static final Logger LOG = LoggerFactory.getLogger("schulterkueken");
    private static final String MANIFEST = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";
    private static final String[] NAMEN = {"temperate", "warm", "cold"};
    static final Identifier[] IDS = new Identifier[3];

    static void laden() {
        Thread thread = new Thread(() -> {
            try {
                Path ordner = FabricLoader.getInstance().getConfigDir().resolve("schulterkueken");
                Files.createDirectories(ordner);
                for (String name : NAMEN) {
                    if (!Files.exists(datei(ordner, name))) {
                        herunterladen(ordner);
                        break;
                    }
                }
                Minecraft client = Minecraft.getInstance();
                for (int i = 0; i < NAMEN.length; i++) {
                    int index = i;
                    NativeImage bild;
                    try (InputStream in = Files.newInputStream(datei(ordner, NAMEN[i]))) {
                        bild = NativeImage.read(in);
                    }
                    client.execute(() -> {
                        Identifier id = Identifier.fromNamespaceAndPath("schulterkueken", "kueken_" + NAMEN[index]);
                        client.getTextureManager().register(id, new DynamicTexture(id::toString, bild));
                        IDS[index] = id;
                    });
                }
            } catch (Exception e) {
                LOG.error("Küken-Texturen konnten nicht geladen werden", e);
            }
        }, "schulterkueken-texturen");
        thread.setDaemon(true);
        thread.start();
    }

    private static Path datei(Path ordner, String name) {
        return ordner.resolve("chicken_" + name + "_baby.png");
    }

    private static void herunterladen(Path ordner) throws IOException {
        String versionUrl = null;
        for (JsonElement e : json(MANIFEST).getAsJsonArray("versions")) {
            JsonObject version = e.getAsJsonObject();
            if (version.get("id").getAsString().equals("26.1")) versionUrl = version.get("url").getAsString();
        }
        if (versionUrl == null) throw new IOException("Version 26.1 nicht gefunden");
        String jarUrl = json(versionUrl).getAsJsonObject("downloads").getAsJsonObject("client").get("url").getAsString();

        Path jar = Files.createTempFile("schulterkueken", ".jar");
        try {
            try (InputStream in = URI.create(jarUrl).toURL().openStream()) {
                Files.copy(in, jar, StandardCopyOption.REPLACE_EXISTING);
            }
            try (ZipFile zip = new ZipFile(jar.toFile())) {
                for (String name : NAMEN) {
                    var eintrag = zip.getEntry("assets/minecraft/textures/entity/chicken/chicken_" + name + "_baby.png");
                    if (eintrag == null) throw new IOException("Textur fehlt: " + name);
                    try (InputStream in = zip.getInputStream(eintrag)) {
                        Files.copy(in, datei(ordner, name), StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
        } finally {
            Files.deleteIfExists(jar);
        }
    }

    private static JsonObject json(String url) throws IOException {
        try (InputStream in = URI.create(url).toURL().openStream()) {
            return JsonParser.parseString(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
