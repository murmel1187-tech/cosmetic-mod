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
    static boolean glint = false, regenbogen = false, fluegel = false, tauschen = false, zappeln = true;
    static int rot = 160, gruen = 80, blau = 255;
    static float groesse = 1.0F, tempo = 1.0F;
    static float glintStaerke = 1.0F; // 0,1 bis 3 (10 % bis 300 %)
    static int cape = 0;          // 0 aus, sonst Nummer des Motivs
    static int bandana = 0;       // 0 aus, sonst Nummer der Farbe
    static int bandanaStil = 0;   // 0 gefaltetes Stirnband, 1 schlicht
    static int lachs = 2;          // 0 rechts, 1 links, 2 aus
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
            glint = Boolean.parseBoolean(p.getProperty("glint", "false"));
            regenbogen = Boolean.parseBoolean(p.getProperty("regenbogen", "false"));
            fluegel = Boolean.parseBoolean(p.getProperty("fluegel", "false"));
            tauschen = Boolean.parseBoolean(p.getProperty("tauschen", "false"));
            zappeln = Boolean.parseBoolean(p.getProperty("zappeln", "true"));
            rot = Integer.parseInt(p.getProperty("rot", "160"));
            gruen = Integer.parseInt(p.getProperty("gruen", "80"));
            blau = Integer.parseInt(p.getProperty("blau", "255"));
            groesse = Float.parseFloat(p.getProperty("groesse", "1"));
            tempo = Float.parseFloat(p.getProperty("tempo", "1"));
            glintStaerke = Math.max(0.1F, Math.min(3.0F, Float.parseFloat(p.getProperty("glintStaerke", "1"))));
            cape = Math.floorMod(Integer.parseInt(p.getProperty("cape", "0")), 6);
            bandana = Math.floorMod(Integer.parseInt(p.getProperty("bandana", "0")), 6);
            bandanaStil = Math.floorMod(Integer.parseInt(p.getProperty("bandanaStil", "0")), 2);
            lachs = Math.floorMod(Integer.parseInt(p.getProperty("lachs", "2")), 3);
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
        p.setProperty("glint", "" + glint);
        p.setProperty("regenbogen", "" + regenbogen);
        p.setProperty("fluegel", "" + fluegel);
        p.setProperty("tauschen", "" + tauschen);
        p.setProperty("zappeln", "" + zappeln);
        p.setProperty("rot", "" + rot);
        p.setProperty("gruen", "" + gruen);
        p.setProperty("blau", "" + blau);
        p.setProperty("groesse", "" + groesse);
        p.setProperty("tempo", "" + tempo);
        p.setProperty("glintStaerke", "" + glintStaerke);
        p.setProperty("cape", "" + cape);
        p.setProperty("bandana", "" + bandana);
        p.setProperty("bandanaStil", "" + bandanaStil);
        p.setProperty("lachs", "" + lachs);
        for (int i = 0; i < bewegung.length; i++) p.setProperty("bewegung" + i, "" + bewegung[i]);
        try (OutputStream out = Files.newOutputStream(datei())) {
            p.store(out, "Schulterkueken");
        } catch (IOException e) {
            // Speichern ist nicht kritisch
        }
    }
}
