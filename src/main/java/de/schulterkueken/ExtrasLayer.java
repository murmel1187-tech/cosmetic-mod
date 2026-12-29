package de.schulterkueken;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
            collector.order(1).submitModel(getParentModel(), state, pose, RenderTypes.energySwirl(GLINT, lauf, lauf),
                    licht, OverlayTexture.NO_OVERLAY, farbe, null, state.outlineColor, null);
        }

        if (Einstellungen.fluegel && !state.chestEquipment.is(Items.ELYTRA)) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose); // macht Ducken mit
            float schlag = (float) Math.sin(state.ageInTicks * 0.12F * Einstellungen.tempo);
            fluegel(pose, collector, licht, -1, Einstellungen.tauschen ? SCHWARZ : WEISS, schlag);
            fluegel(pose, collector, licht, 1, Einstellungen.tauschen ? WEISS : SCHWARZ, schlag);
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

    /** Ein Flügel aus 10 Streifen, die sich nach außen immer stärker biegen. */
    private void fluegel(PoseStack pose, SubmitNodeCollector collector, int licht, int seite,
                         Identifier textur, float schlag) {
        float breite = 24.0F * Einstellungen.groesse / 16.0F;
        collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(textur), (p, puffer) -> {
            float x = seite / 16.0F;
            float z = 2.7F / 16.0F;
            float oben = -breite * 0.3F;
            for (int i = 0; i < 10; i++) {
                float winkel = 0.45F + schlag * (0.2F + 0.5F * i / 10.0F);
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
