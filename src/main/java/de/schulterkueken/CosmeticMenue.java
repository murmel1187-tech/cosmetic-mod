package de.schulterkueken;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

class CosmeticMenue extends Screen {
    private static final String[] SEITEN = {"Rechts", "Links", "Aus"};
    private static final String[] FARBEN = {"Gemäßigt", "Warm", "Kalt"};
    private static final String[] BEWEGUNGEN = {"Hüpfen", "Flügel", "Drehen", "Kopf schief"};

    CosmeticMenue() {
        super(Component.literal("Cosmetics 1.3"));
    }

    private static final String[] TABS = {"Küken", "Glint", "Flügel", "Lachs"};
    private static int tab = 0;

    @Override
    protected void init() {
        for (int i = 0; i < TABS.length; i++) {
            int nr = i;
            addRenderableWidget(Button.builder(Component.literal(i == tab ? "> " + TABS[i] + " <" : TABS[i]), b -> {
                tab = nr;
                rebuildWidgets();
            }).bounds(width / 2 - 128 + i * 64, 22, 62, 20).build());
        }
        int l = 8;
        int r = width - 128;
        if (tab == 0) {
            knopf(l, 50, () -> "Schulter: " + SEITEN[Einstellungen.seite],
                    () -> Einstellungen.seite = (Einstellungen.seite + 1) % 3);
            knopf(l, 74, () -> "Farbe: " + FARBEN[Einstellungen.farbe],
                    () -> Einstellungen.farbe = (Einstellungen.farbe + 1) % 3);
            regler(l, 98, (Einstellungen.abstand - 6) / 4.0, () -> "Abstand: " + Einstellungen.abstand,
                    w -> Einstellungen.abstand = 6.0F + Math.round(w * 8) / 2.0F);
            knopf(l, 122, () -> "Blick folgen: " + anAus(Einstellungen.blickFolgen),
                    () -> Einstellungen.blickFolgen = !Einstellungen.blickFolgen);
            regler(r, 50, (Einstellungen.pause - 2) / 28.0, () -> "Alle " + Einstellungen.pause + " Sek.",
                    w -> Einstellungen.pause = 2 + (int) Math.round(w * 28));
            for (int i = 0; i < BEWEGUNGEN.length; i++) {
                int nr = i;
                knopf(r, 74 + i * 24, () -> BEWEGUNGEN[nr] + ": " + anAus(Einstellungen.bewegung[nr]),
                        () -> Einstellungen.bewegung[nr] = !Einstellungen.bewegung[nr]);
            }
        } else if (tab == 1) {
            knopf(l, 50, () -> "Glint: " + anAus(Einstellungen.glint), () -> Einstellungen.glint = !Einstellungen.glint);
            knopf(l, 74, () -> "Regenbogen: " + anAus(Einstellungen.regenbogen),
                    () -> Einstellungen.regenbogen = !Einstellungen.regenbogen);
            regler(r, 50, Einstellungen.rot / 255.0, () -> "Rot: " + Einstellungen.rot,
                    w -> Einstellungen.rot = (int) (w * 255));
            regler(r, 74, Einstellungen.gruen / 255.0, () -> "Grün: " + Einstellungen.gruen,
                    w -> Einstellungen.gruen = (int) (w * 255));
            regler(r, 98, Einstellungen.blau / 255.0, () -> "Blau: " + Einstellungen.blau,
                    w -> Einstellungen.blau = (int) (w * 255));
        } else if (tab == 2) {
            knopf(l, 50, () -> "Flügel: " + anAus(Einstellungen.fluegel),
                    () -> Einstellungen.fluegel = !Einstellungen.fluegel);
            knopf(l, 74, () -> "Weiß: " + (Einstellungen.tauschen ? "Links" : "Rechts"),
                    () -> Einstellungen.tauschen = !Einstellungen.tauschen);
            regler(r, 50, Einstellungen.groesse - 0.5, () -> "Größe: " + Math.round(Einstellungen.groesse * 100) + "%",
                    w -> Einstellungen.groesse = (float) (0.5 + w));
            regler(r, 74, Einstellungen.tempo / 3.0, () -> "Schlagtempo: " + Math.round(Einstellungen.tempo * 100) + "%",
                    w -> Einstellungen.tempo = (float) (w * 3));
        } else {
            knopf(l, 50, () -> "Lachs: " + SEITEN[Einstellungen.lachs],
                    () -> Einstellungen.lachs = (Einstellungen.lachs + 1) % 3);
            knopf(l, 74, () -> "Zappeln: " + anAus(Einstellungen.zappeln),
                    () -> Einstellungen.zappeln = !Einstellungen.zappeln);
        }
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(width / 2 - 60, height - 28, 120, 20).build());
    }

    private void regler(int x, int y, double start, Supplier<String> text, java.util.function.DoubleConsumer setzen) {
        addRenderableWidget(new Regler(x, y, start, text, setzen));
    }

    private static String anAus(boolean an) {
        return an ? "An" : "Aus";
    }

    private void knopf(int x, int y, Supplier<String> text, Runnable klick) {
        addRenderableWidget(Button.builder(Component.literal(text.get()), b -> {
            klick.run();
            b.setMessage(Component.literal(text.get()));
        }).bounds(x, y, 120, 20).build());
    }

    @Override
    public void render(GuiGraphics grafik, int mausX, int mausY, float delta) {
        super.render(grafik, mausX, mausY, delta);
        grafik.drawCenteredString(font, title, width / 2, 10, 0xFFFFFFFF);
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

    private static class Regler extends AbstractSliderButton {
        private final Supplier<String> text;
        private final java.util.function.DoubleConsumer setzen;

        Regler(int x, int y, double start, Supplier<String> text, java.util.function.DoubleConsumer setzen) {
            super(x, y, 120, 20, Component.literal(text.get()), start);
            this.text = text;
            this.setzen = setzen;
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(text.get()));
        }

        @Override
        protected void applyValue() {
            setzen.accept(value);
        }
    }
}
