package de.schulterkueken;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

class ExtrasLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier GLINT = eigene("glint");
    private static final Identifier WEISS = eigene("fluegel_weiss");
    private static final Identifier SCHWARZ = eigene("fluegel_schwarz");
    private static final Identifier LACHS = Identifier.withDefaultNamespace("textures/entity/fish/salmon.png");
    static final Identifier[] CAPES = {
            eigene("cape_abendsee"), eigene("cape_kirschnacht"), eigene("cape_tiefsee"),
            eigene("cape_gluehwald"), eigene("cape_regenstadt")};
    static final int CAPE_BILDER = 64; // Raster aus 8 x 8 Bildern
    private static final String[] TUECHER = {"weiss", "schwarz", "rot", "rosa", "blau"};
    private static final Identifier[] BANDANAS = {
            eigene("bandana_weiss"), eigene("bandana_schwarz"), eigene("bandana_rot"),
            eigene("bandana_rosa"), eigene("bandana_blau")};
    private final ModelPart lachs;

    ExtrasLayer(RenderLayerParent<AvatarRenderState, PlayerModel> eltern, ModelPart lachs) {
        super(eltern);
        this.lachs = lachs;
    }

    private static Identifier eigene(String name) {
        return Identifier.fromNamespaceAndPath("schulterkueken", "textures/" + name + ".png");
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int licht, AvatarRenderState state,
                       float yRot, float xRot) {
        var spieler = Minecraft.getInstance().player;
        if (spieler == null || state.id != spieler.getId() || state.isInvisible) return;

        if (Einstellungen.glint) {
            int farbe = Einstellungen.regenbogen
                    ? java.awt.Color.HSBtoRGB(state.ageInTicks / 100.0F, 0.9F, 1.0F)
                    : 0xFF000000 | Einstellungen.rot << 16 | Einstellungen.gruen << 8 | Einstellungen.blau;
            float lauf = (state.ageInTicks * 0.008F) % 1.0F;
            // Der Glint leuchtet additiv: dunklere Farbe = schwächer, mehrere Durchgänge = stärker
            float rest = Einstellungen.glintStaerke;
            for (int i = 1; rest > 0.001F; i++, rest -= 1.0F) {
                collector.order(i).submitModel(getParentModel(), state, pose, RenderTypes.energySwirl(GLINT, lauf, lauf),
                        licht, OverlayTexture.NO_OVERLAY, dimmen(farbe, Math.min(1.0F, rest)), null,
                        state.outlineColor, null);
            }
        }

        if (Einstellungen.bandana > 0 && state.headEquipment.isEmpty()) {
            if (Einstellungen.bandanaStil == 0) stirnband(pose, collector, licht);
            else bandana(pose, collector, licht);
        }

        if (Einstellungen.cape > 0 && !state.chestEquipment.is(Items.ELYTRA)) {
            cape(pose, collector, licht, state);
        }

        if (Einstellungen.fluegel && !state.chestEquipment.is(Items.ELYTRA)) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose); // macht Ducken mit
            float schlag = (float) Math.sin(state.ageInTicks * 0.12F * Einstellungen.tempo);
            fluegel(pose, collector, licht, -1, Einstellungen.tauschen ? WEISS : SCHWARZ, schlag);
            fluegel(pose, collector, licht, 1, Einstellungen.tauschen ? SCHWARZ : WEISS, schlag);
            pose.popPose();
        }

        if (Einstellungen.lachs != 2) {
            boolean links = Einstellungen.lachs == 1;
            ModelPart arm = links ? getParentModel().leftArm : getParentModel().rightArm;
            float hoehe = arm.y - 2.0F - (state.chestEquipment.isEmpty() ? 0.0F : 1.0F);
            if (lachs.hasChild("body_back")) {
                lachs.getChild("body_back").yRot = Einstellungen.zappeln
                        ? (float) Math.sin(state.ageInTicks * 0.6F) * 0.4F : 0.0F;
            }
            pose.pushPose();
            pose.translate((links ? 7.0F : -7.0F) / 16.0F, hoehe / 16.0F, 0.0F);
            pose.scale(0.55F, 0.55F, 0.55F);
            pose.translate(0.0F, -22.5F / 16.0F, 0.0F); // Bauch liegt auf der Schulter
            collector.submitModelPart(lachs, pose, RenderTypes.entityCutoutNoCull(LACHS),
                    licht, OverlayTexture.NO_OVERLAY, null);
            pose.popPose();
        }
    }

    /** Cape mit Bildfolge: die Textur ist ein Raster aus 8 x 8 Bildern zu je 200 x 320 Pixeln. */
    private void cape(PoseStack pose, SubmitNodeCollector collector, int licht, AvatarRenderState state) {
        int bild = (int) (state.ageInTicks / 4.0F) % CAPE_BILDER; // langsame Schleife, knapp 13 Sekunden
        float u = (bild % 8) / 8.0F;
        float u2 = u + 1.0F / 8.0F;
        float v = (bild / 8) / 8.0F;
        float v2 = v + 1.0F / 8.0F;
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        pose.translate(0.0F, 0.0F, (state.chestEquipment.isEmpty() ? 2.15F : 3.15F) / 16.0F);
        // Schwingt wie das normale Cape beim Laufen und Springen
        pose.mulPose(Axis.XP.rotationDegrees(6.0F + state.capeLean / 2.0F + state.capeFlap));
        pose.mulPose(Axis.ZP.rotationDegrees(state.capeLean2 / 2.0F));
        float b = 5.0F / 16.0F;
        float h = 16.0F / 16.0F;
        collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(CAPES[Einstellungen.cape - 1]), (p, puffer) -> {
            punkt(puffer, p, b, 0, 0, u, v, licht);
            punkt(puffer, p, b, h, 0, u, v2, licht);
            punkt(puffer, p, -b, h, 0, u2, v2, licht);
            punkt(puffer, p, -b, 0, 0, u2, v, licht);
        });
        pose.popPose();
    }

    /** Dickes, gefaltetes Stirnband mit Knoten, Anstecker und zwei Enden hinten. */
    private void stirnband(PoseStack pose, SubmitNodeCollector collector, int licht) {
        Identifier stoff = eigene("stirnband_" + TUECHER[Einstellungen.bandana - 1]);
        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(stoff), (p, puffer) -> {
            // Ring: innen knapp an der Hut-Ebene des Skins, oben schmaler, unten eine dickere Falte
            ring(puffer, p, licht, 4.5F, 5.05F, -7.7F, -6.4F, 0.0F, 0.2F);
            ring(puffer, p, licht, 4.5F, 5.4F, -6.4F, -5.4F, 0.2F, 0.5F);
            // Knoten
            quader(puffer, p, licht, -1.5F, -7.5F, 5.0F, 1.5F, -5.2F, 6.3F, 0, 0.5F, 0.25F, 1);
            // Zwei schräg fallende Enden
            zipfel(puffer, p, licht, -0.7F, -2.9F, -1.7F);
            zipfel(puffer, p, licht, 0.7F, 2.4F, -2.2F);
        });
        collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(eigene("stirnband_anstecker")),
                (p, puffer) -> flaeche(puffer, p, licht, new float[]{
                        1.0F, -7.35F, 6.32F, -1.0F, -7.35F, 6.32F, -1.0F, -5.35F, 6.32F, 1.0F, -5.35F, 6.32F},
                        0, 0, 1, 1));
        pose.popPose();
    }

    private static void ring(VertexConsumer puffer, PoseStack.Pose p, int licht, float i, float a,
                             float oben, float unten, float v, float v2) {
        quader(puffer, p, licht, -a, oben, -a, a, unten, -i, 0, v, 1, v2); // vorne
        quader(puffer, p, licht, -a, oben, i, a, unten, a, 0, v, 1, v2);   // hinten
        quader(puffer, p, licht, -a, oben, -i, -i, unten, i, 0, v, 1, v2); // links und rechts
        quader(puffer, p, licht, i, oben, -i, a, unten, i, 0, v, 1, v2);
    }

    private static void zipfel(VertexConsumer puffer, PoseStack.Pose p, int licht, float x, float x2, float y2) {
        flaeche(puffer, p, licht, new float[]{
                x - 0.7F, -5.6F, 5.6F, x + 0.7F, -5.6F, 5.6F,
                x2 + 0.9F, y2 - 0.5F, 6.0F, x2 - 0.9F, y2 + 0.3F, 6.0F}, 0.3F, 0.5F, 0.55F, 1);
    }

    private static void quader(VertexConsumer puffer, PoseStack.Pose p, int licht, float x, float y, float z,
                               float x2, float y2, float z2, float u, float v, float u2, float v2) {
        flaeche(puffer, p, licht, new float[]{x, y, z, x2, y, z, x2, y2, z, x, y2, z}, u, v, u2, v2);
        flaeche(puffer, p, licht, new float[]{x2, y, z2, x, y, z2, x, y2, z2, x2, y2, z2}, u, v, u2, v2);
        flaeche(puffer, p, licht, new float[]{x, y, z2, x, y, z, x, y2, z, x, y2, z2}, u, v, u2, v2);
        flaeche(puffer, p, licht, new float[]{x2, y, z, x2, y, z2, x2, y2, z2, x2, y2, z}, u, v, u2, v2);
        float m = v + (v2 - v) * 0.35F;
        flaeche(puffer, p, licht, new float[]{x, y, z2, x2, y, z2, x2, y, z, x, y, z}, u, v, u2, m);
        flaeche(puffer, p, licht, new float[]{x, y2, z, x2, y2, z, x2, y2, z2, x, y2, z2}, u, m, u2, v2);
    }

    /** Viereck aus 4 Ecken in Skin-Pixeln: oben links, oben rechts, unten rechts, unten links. */
    private static void flaeche(VertexConsumer puffer, PoseStack.Pose p, int licht, float[] e,
                                float u, float v, float u2, float v2) {
        punkt(puffer, p, e[0] / 16, e[1] / 16, e[2] / 16, u, v, licht);
        punkt(puffer, p, e[3] / 16, e[4] / 16, e[5] / 16, u2, v, licht);
        punkt(puffer, p, e[6] / 16, e[7] / 16, e[8] / 16, u2, v2, licht);
        punkt(puffer, p, e[9] / 16, e[10] / 16, e[11] / 16, u, v2, licht);
    }

    /** Stoffband um den Kopf mit Knoten und zwei kurzen Enden hinten. */
    private void bandana(PoseStack pose, SubmitNodeCollector collector, int licht) {
        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(BANDANAS[Einstellungen.bandana - 1]),
                (p, puffer) -> {
                    float r = 4.65F, o = -7.5F, u = -5.4F; // etwas größer als die Hut-Ebene des Skins
                    band(puffer, p, licht, -r, -r, r, -r, o, u); // vorne
                    band(puffer, p, licht, r, -r, r, r, o, u);
                    band(puffer, p, licht, r, r, -r, r, o, u); // hinten
                    band(puffer, p, licht, -r, r, -r, -r, o, u);
                    // Knoten
                    float z = r + 0.7F;
                    band(puffer, p, licht, -1.1F, z, 1.1F, z, o + 0.1F, u + 0.2F);
                    band(puffer, p, licht, -1.1F, r, -1.1F, z, o + 0.1F, u + 0.2F);
                    band(puffer, p, licht, 1.1F, z, 1.1F, r, o + 0.1F, u + 0.2F);
                    // Enden
                    ende(puffer, p, licht, -0.8F, -2.6F, z - 0.2F, u);
                    ende(puffer, p, licht, 0.8F, 2.2F, z - 0.1F, u);
                });
        pose.popPose();
    }

    private static void band(VertexConsumer puffer, PoseStack.Pose p, int licht, float x1, float z1,
                             float x2, float z2, float o, float u) {
        punkt(puffer, p, x1 / 16, o / 16, z1 / 16, 0, 0, licht);
        punkt(puffer, p, x1 / 16, u / 16, z1 / 16, 0, 1, licht);
        punkt(puffer, p, x2 / 16, u / 16, z2 / 16, 1, 1, licht);
        punkt(puffer, p, x2 / 16, o / 16, z2 / 16, 1, 0, licht);
    }

    private static void ende(VertexConsumer puffer, PoseStack.Pose p, int licht, float oben, float unten,
                             float z, float y) {
        float y2 = y + 3.0F;
        punkt(puffer, p, (oben - 0.6F) / 16, (y - 0.3F) / 16, z / 16, 0, 0, licht);
        punkt(puffer, p, (unten - 0.8F) / 16, y2 / 16, (z + 0.3F) / 16, 0, 1, licht);
        punkt(puffer, p, (unten + 0.8F) / 16, (y2 - 0.5F) / 16, (z + 0.3F) / 16, 0.4F, 1, licht);
        punkt(puffer, p, (oben + 0.6F) / 16, (y - 0.3F) / 16, z / 16, 0.4F, 0, licht);
    }

    private static int dimmen(int farbe, float anteil) {
        int r = (int) ((farbe >> 16 & 255) * anteil);
        int g = (int) ((farbe >> 8 & 255) * anteil);
        int b = (int) ((farbe & 255) * anteil);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** Ein Flügel aus 10 Streifen, die sich nach außen immer stärker biegen. */
    private void fluegel(PoseStack pose, SubmitNodeCollector collector, int licht, int seite,
                         Identifier textur, float schlag) {
        float breite = 16.0F * Einstellungen.groesse / 16.0F;
        collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(textur), (p, puffer) -> {
            float x = seite / 16.0F;
            float z = (Einstellungen.cape > 0 ? 3.4F : 2.4F) / 16.0F; // vor dem Cape bleiben
            float oben = 3.0F / 16.0F - breite * 0.56F; // Ansatz am oberen Rücken
            for (int i = 0; i < 10; i++) {
                float winkel = 0.35F + schlag * (0.1F + 0.25F * i / 10.0F);
                float x2 = x + seite * (float) Math.cos(winkel) * breite / 10.0F;
                float z2 = z + (float) Math.sin(winkel) * breite / 10.0F;
                float u = i / 10.0F;
                float u2 = (i + 1) / 10.0F;
                punkt(puffer, p, x, oben, z, u, 0, licht);
                punkt(puffer, p, x, oben + breite, z, u, 1, licht);
                punkt(puffer, p, x2, oben + breite, z2, u2, 1, licht);
                punkt(puffer, p, x2, oben, z2, u2, 0, licht);
                x = x2;
                z = z2;
            }
        });
    }

    private static void punkt(VertexConsumer puffer, PoseStack.Pose p, float x, float y, float z,
                              float u, float v, int licht) {
        puffer.addVertex(p, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(licht).setNormal(p, 0.0F, 0.0F, 1.0F);
    }
}
