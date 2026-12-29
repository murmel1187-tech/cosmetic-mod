package de.schulterkueken;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

class CosmeticMenue extends Screen {
    private static final String[] SEITEN = {"Rechts", "Links", "Aus"};
    private static final String[] FARBEN = {"Gemäßigt", "Warm", "Kalt"};
    private static final String[] BEWEGUNGEN = {"Hüpfen", "Flügel", "Drehen", "Kopf schief"};

    CosmeticMenue() {
        super(Component.literal("COSMETICS"));
    }

    private static final String[] TABS = {"Küken", "Glint", "Flügel", "Lachs", "Capes", "Bandana"};
    private static final String[] BANDANAS = {"Keins", "Weiß", "Schwarz", "Rot", "Rosa", "Blau"};
    private static final String[] CAPES = {"Kein Cape", "Abendsee", "Kirschnacht", "Tiefsee", "Glühwald", "Regenstadt"};
    private static int tab = 0;

    @Override
    protected void init() {
        for (int i = 0; i < TABS.length; i++) {
            int nr = i;
            addRenderableWidget(new Knopf(width / 2 - 134 + i * 45, 26, 44, () -> TABS[nr], () -> tab == nr, true, () -> {
                tab = nr;
                rebuildWidgets();
            }));
        }
        int l = 10;
        int r = width - 130;
        if (tab == 0) {
            knopf(l, 58, () -> "Schulter: " + SEITEN[Einstellungen.seite],
                    () -> Einstellungen.seite = (Einstellungen.seite + 1) % 3);
            knopf(l, 82, () -> "Farbe: " + FARBEN[Einstellungen.farbe],
                    () -> Einstellungen.farbe = (Einstellungen.farbe + 1) % 3);
            regler(l, 106, (Einstellungen.abstand - 6) / 4.0, () -> "Abstand: " + Einstellungen.abstand,
                    w -> Einstellungen.abstand = 6.0F + Math.round(w * 8) / 2.0F);
            knopf(l, 130, () -> "Blick folgen: " + anAus(Einstellungen.blickFolgen),
                    () -> Einstellungen.blickFolgen = !Einstellungen.blickFolgen);
            regler(r, 58, (Einstellungen.pause - 2) / 28.0, () -> "Alle " + Einstellungen.pause + " Sek.",
                    w -> Einstellungen.pause = 2 + (int) Math.round(w * 28));
            for (int i = 0; i < BEWEGUNGEN.length; i++) {
                int nr = i;
                knopf(r, 82 + i * 24, () -> BEWEGUNGEN[nr] + ": " + anAus(Einstellungen.bewegung[nr]),
                        () -> Einstellungen.bewegung[nr] = !Einstellungen.bewegung[nr]);
            }
        } else if (tab == 1) {
            knopf(l, 58, () -> "Glint: " + anAus(Einstellungen.glint), () -> Einstellungen.glint = !Einstellungen.glint);
            knopf(l, 82, () -> "Regenbogen: " + anAus(Einstellungen.regenbogen),
                    () -> Einstellungen.regenbogen = !Einstellungen.regenbogen);
            regler(r, 58, Einstellungen.rot / 255.0, () -> "Rot: " + Einstellungen.rot,
                    w -> Einstellungen.rot = (int) (w * 255));
            regler(r, 82, Einstellungen.gruen / 255.0, () -> "Grün: " + Einstellungen.gruen,
                    w -> Einstellungen.gruen = (int) (w * 255));
            regler(r, 106, Einstellungen.blau / 255.0, () -> "Blau: " + Einstellungen.blau,
                    w -> Einstellungen.blau = (int) (w * 255));
            regler(l, 106, (Einstellungen.glintStaerke - 0.1) / 2.9,
                    () -> "Stärke: " + Math.round(Einstellungen.glintStaerke * 100) + "%",
                    w -> Einstellungen.glintStaerke = (float) (0.1 + w * 2.9));
        } else if (tab == 2) {
            knopf(l, 58, () -> "Flügel: " + anAus(Einstellungen.fluegel),
                    () -> Einstellungen.fluegel = !Einstellungen.fluegel);
            knopf(l, 82, () -> "Weiß: " + (Einstellungen.tauschen ? "Rechts" : "Links"),
                    () -> Einstellungen.tauschen = !Einstellungen.tauschen);
            regler(r, 58, Einstellungen.groesse - 0.5, () -> "Größe: " + Math.round(Einstellungen.groesse * 100) + "%",
                    w -> Einstellungen.groesse = (float) (0.5 + w));
            regler(r, 82, Einstellungen.tempo / 3.0, () -> "Schlagtempo: " + Math.round(Einstellungen.tempo * 100) + "%",
                    w -> Einstellungen.tempo = (float) (w * 3));
        } else if (tab == 4) {
            for (int i = 0; i < CAPES.length; i++) {
                int nr = i;
                addRenderableWidget(new Knopf(l, 58 + i * 24, 120, () -> CAPES[nr], () -> Einstellungen.cape == nr,
                        true, () -> Einstellungen.cape = nr));
            }
        } else if (tab == 5) {
            for (int i = 0; i < BANDANAS.length; i++) {
                int nr = i;
                addRenderableWidget(new Knopf(l, 58 + i * 24, 120, () -> BANDANAS[nr], () -> Einstellungen.bandana == nr,
                        true, () -> Einstellungen.bandana = nr));
            }
            knopf(r, 58, () -> "Stil: " + (Einstellungen.bandanaStil == 0 ? "Gefaltet" : "Schlicht"),
                    () -> Einstellungen.bandanaStil = (Einstellungen.bandanaStil + 1) % 2);
        } else {
            knopf(l, 58, () -> "Lachs: " + SEITEN[Einstellungen.lachs],
                    () -> Einstellungen.lachs = (Einstellungen.lachs + 1) % 3);
            knopf(l, 82, () -> "Zappeln: " + anAus(Einstellungen.zappeln),
                    () -> Einstellungen.zappeln = !Einstellungen.zappeln);
        }
        addRenderableWidget(new Knopf(width / 2 - 60, height - 28, 120, () -> "Fertig", () -> true, true, this::onClose));
    }

    private void regler(int x, int y, double start, Supplier<String> text, java.util.function.DoubleConsumer setzen) {
        addRenderableWidget(new Regler(x, y, start, text, setzen));
    }

    private static String anAus(boolean an) {
        return an ? "An" : "Aus";
    }

    private void knopf(int x, int y, Supplier<String> text, Runnable klick) {
        addRenderableWidget(new Knopf(x, y, 120, text, () -> text.get().endsWith(": An"), false, klick));
    }

    @Override
    public void render(GuiGraphics g, int mausX, int mausY, float delta) {
        // Seitenkarten, die Mitte bleibt frei für den Spieler
        int zeilenLinks = tab == 0 ? 4 : tab == 1 ? 3 : tab >= 4 ? 6 : 2;
        int zeilenRechts = tab == 0 ? 5 : tab == 1 ? 3 : tab == 2 ? 2 : tab == 5 ? 1 : 0;
        karte(g, 4, 52, zeilenLinks);
        if (zeilenRechts > 0) karte(g, width - 136, 52, zeilenRechts);

        // Kopfleiste mit Titel
        g.fillGradient(width / 2 - 136, 3, width / 2 + 136, 50, 0xE0161222, 0xC00C0A14);
        rahmenLinie(g, width / 2 - 136, 3, 272);
        g.pose().pushMatrix();
        g.pose().translate(width / 2.0F, 9.0F);
        g.pose().scale(1.5F, 1.5F);
        g.drawCenteredString(font, "✦ " + title.getString() + " ✦", 0, 0, akzent(0));
        g.pose().popMatrix();

        if (tab == 4 && Einstellungen.cape > 0) vorschau(g);

        super.render(g, mausX, mausY, delta);
    }

    /** Große, laufende Vorschau des gewählten Capes rechts. */
    private void vorschau(GuiGraphics g) {
        int x = width - 110, y = 58;
        int bild = (int) (System.currentTimeMillis() / 200 % ExtrasLayer.CAPE_BILDER);
        g.fill(x - 6, y - 6, x + 86, y + 134, 0xE0161222);
        rahmenLinie(g, x - 6, y - 6, 92);
        g.blit(RenderPipelines.GUI_TEXTURED, ExtrasLayer.CAPES[Einstellungen.cape - 1], x, y,
                (bild % 8) * 200.0F, (bild / 8) * 320.0F, 80, 128, 200, 320, 1600, 2560);
    }

    private void karte(GuiGraphics g, int x, int y, int zeilen) {
        int h = zeilen * 24 + 8;
        g.fillGradient(x, y, x + 132, y + h, 0xE0161222, 0xD00C0A14);
        rahmenLinie(g, x, y, 132);
        g.fill(x, y + h - 1, x + 132, y + h, 0x60FFFFFF);
    }

    /** 2 Pixel hohe Linie mit wanderndem Farbverlauf. */
    private static void rahmenLinie(GuiGraphics g, int x, int y, int breite) {
        for (int i = 0; i < breite; i += 4) {
            g.fill(x + i, y, x + Math.min(i + 4, breite), y + 2, akzent(i));
        }
    }

    /** Pendelt zwischen Lila und Türkis. */
    private static int akzent(int versatz) {
        double t = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 600.0 + versatz / 40.0);
        int r = (int) (170 - 120 * t);
        int gr = (int) (90 + 130 * t);
        return 0xFF000000 | r << 16 | gr << 8 | 255;
    }

    /** Kein Abdunkeln, damit man das Küken beim Einstellen sieht. */
    @Override
    public void renderBackground(GuiGraphics grafik, int mausX, int mausY, float delta) {
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        Einstellungen.speichern();
    }

    /** Eigener Knopf: dunkel, leuchtet beim Drüberfahren, Schalter leuchten wenn an. */
    private class Knopf extends AbstractWidget {
        private final Supplier<String> text;
        private final java.util.function.BooleanSupplier aktiv;
        private final boolean mittig;
        private final Runnable klick;

        Knopf(int x, int y, int breite, Supplier<String> text, java.util.function.BooleanSupplier aktiv,
              boolean mittig, Runnable klick) {
            super(x, y, breite, 20, Component.literal(text.get()));
            this.text = text;
            this.aktiv = aktiv;
            this.mittig = mittig;
            this.klick = klick;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mausX, int mausY, float delta) {
            int x = getX(), y = getY(), w = getWidth();
            boolean an = aktiv.getAsBoolean();
            g.fill(x, y, x + w, y + 20, isHovered() ? 0xF0342B52 : 0xE0221D33);
            if (an) g.fill(x, y + 18, x + w, y + 20, akzent(x));
            if (isHovered()) g.fill(x, y, x + 2, y + 20, akzent(y));
            String s = text.get();
            if (mittig) {
                g.drawCenteredString(font, s, x + w / 2, y + 6, an ? 0xFFFFFFFF : 0xFFA9A4BC);
                return;
            }
            boolean schalter = !s.startsWith("Schulter") && !s.startsWith("Lachs")
                    && (s.endsWith(": An") || s.endsWith(": Aus"));
            if (schalter) s = s.substring(0, s.lastIndexOf(':'));
            g.drawString(font, s, x + 7, y + 6, 0xFFFFFFFF);
            if (schalter) {
                int sx = x + w - 24;
                g.fill(sx, y + 5, sx + 18, y + 15, an ? akzent(x) : 0xFF4A4658);
                int kx = an ? sx + 10 : sx + 2;
                g.fill(kx, y + 7, kx + 6, y + 13, 0xFFFFFFFF);
            }
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doppelt) {
            klick.run();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput ausgabe) {
            defaultButtonNarrationText(ausgabe);
        }
    }

    private class Regler extends AbstractWidget {
        private final Supplier<String> text;
        private final java.util.function.DoubleConsumer setzen;
        private double wert;

        Regler(int x, int y, double start, Supplier<String> text, java.util.function.DoubleConsumer setzen) {
            super(x, y, 120, 20, Component.literal(text.get()));
            this.text = text;
            this.setzen = setzen;
            this.wert = Math.max(0.0, Math.min(1.0, start));
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mausX, int mausY, float delta) {
            int x = getX(), y = getY(), w = getWidth();
            g.fill(x, y, x + w, y + 20, isHovered() ? 0xF0342B52 : 0xE0221D33);
            int griff = x + (int) (wert * (w - 3));
            g.fill(x, y + 16, x + w, y + 19, 0xFF4A4658);
            g.fill(x, y + 16, griff, y + 19, akzent(x));
            g.fill(griff, y + 13, griff + 3, y + 20, 0xFFFFFFFF);
            g.drawCenteredString(font, text.get(), x + w / 2, y + 4, 0xFFFFFFFF);
        }

        private void ziehen(double mausX) {
            wert = Math.max(0.0, Math.min(1.0, (mausX - getX() - 1.5) / (getWidth() - 3)));
            setzen.accept(wert);
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doppelt) {
            ziehen(event.x());
        }

        @Override
        protected void onDrag(MouseButtonEvent event, double dx, double dy) {
            ziehen(event.x());
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput ausgabe) {
            defaultButtonNarrationText(ausgabe);
        }
    }
}
