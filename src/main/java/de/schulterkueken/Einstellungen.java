package de.schulterkueken;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

final class Einstellungen {
    static int seite = 0;          // 0 rechts, 1 links, 2 aus
    static int farbe = 0;          // 0 gemäßigt, 1 warm, 2 kalt
    static float abstand = 7.5F;   // Pixel von der Körpermitte, 6 bis 10
    static int pause = 7;          // Sekunden zwischen Bewegungen, 2 bis 30
    static boolean blickFolgen = true;
    static final boolean[] bewegung = {true, true, true, true}; // Hüpfen, Flügel, Drehen, Kopf schief

    private static Path datei() {
        return FabricLoader.getInstance().getConfigDir().resolve("schulterkueken.properties");
    }

    static void laden() {
        if (!Files.exists(datei())) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(datei())) {
            p.load(in);
            seite = Math.floorMod(Integer.parseInt(p.getProperty("seite", "0")), 3);
            farbe = Math.floorMod(Integer.parseInt(p.getProperty("farbe", "0")), 3);
            abstand = Math.max(6.0F, Math.min(10.0F, Float.parseFloat(p.getProperty("abstand", "7.5"))));
            pause = Math.max(2, Math.min(30, Integer.parseInt(p.getProperty("pause", "7"))));
            blickFolgen = Boolean.parseBoolean(p.getProperty("blick", "true"));
            for (int i = 0; i < bewegung.length; i++) {
                bewegung[i] = Boolean.parseBoolean(p.getProperty("bewegung" + i, "true"));
            }
        } catch (IOException | NumberFormatException e) {
            // Kaputte Datei: Standardwerte behalten
        }
    }

    static void speichern() {
        Properties p = new Properties();
        p.setProperty("seite", "" + seite);
        p.setProperty("farbe", "" + farbe);
        p.setProperty("abstand", "" + abstand);
        p.setProperty("pause", "" + pause);
        p.setProperty("blick", "" + blickFolgen);
        for (int i = 0; i < bewegung.length; i++) p.setProperty("bewegung" + i, "" + bewegung[i]);
        try (OutputStream out = Files.newOutputStream(datei())) {
            p.store(out, "Schulterkueken");
        } catch (IOException e) {
            // Speichern ist nicht kritisch
        }
    }
}
