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
        super(Component.literal("Cosmetics"));
    }

    @Override
    protected void init() {
        int links = 8;
        int rechts = width - 128;

        // Links: Aussehen
        knopf(links, 30, () -> "Schulter: " + SEITEN[Einstellungen.seite],
                () -> Einstellungen.seite = (Einstellungen.seite + 1) % 3);
        knopf(links, 54, () -> "Farbe: " + FARBEN[Einstellungen.farbe],
                () -> Einstellungen.farbe = (Einstellungen.farbe + 1) % 3);
        addRenderableWidget(new Regler(links, 78, (Einstellungen.abstand - 6.0F) / 4.0F,
                () -> "Abstand: " + Einstellungen.abstand,
                wert -> Einstellungen.abstand = 6.0F + Math.round(wert * 8) / 2.0F));
        knopf(links, 102, () -> "Blick folgen: " + anAus(Einstellungen.blickFolgen),
                () -> Einstellungen.blickFolgen = !Einstellungen.blickFolgen);

        // Rechts: Bewegungen
        addRenderableWidget(new Regler(rechts, 30, (Einstellungen.pause - 2) / 28.0,
                () -> "Alle " + Einstellungen.pause + " Sek.",
                wert -> Einstellungen.pause = 2 + (int) Math.round(wert * 28)));
        for (int i = 0; i < BEWEGUNGEN.length; i++) {
            int nr = i;
            knopf(rechts, 54 + i * 24, () -> BEWEGUNGEN[nr] + ": " + anAus(Einstellungen.bewegung[nr]),
                    () -> Einstellungen.bewegung[nr] = !Einstellungen.bewegung[nr]);
        }

        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(width / 2 - 60, height - 28, 120, 20).build());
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
