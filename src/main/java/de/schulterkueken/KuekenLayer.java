package de.schulterkueken;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

class KuekenLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private final ModelPart kueken = bauen();

    KuekenLayer(RenderLayerParent<AvatarRenderState, PlayerModel> eltern) {
        super(eltern);
    }

    /** Maße des neuen Baby-Huhns. Füße stehen bei y = 0, oben ist negativ. */
    private static ModelPart bauen() {
        MeshDefinition mesh = new MeshDefinition();
        // Beine
        var teil = mesh.getRoot().addOrReplaceChild("kueken", CubeListBuilder.create()
                .texOffs(0, 2).addBox(-1.5F, -2, 0.5F, 1, 2, 0)
                .texOffs(0, 0).addBox(-1.5F, 0, -0.5F, 1, 0, 1)
                .texOffs(2, 2).addBox(0.5F, -2, 0.5F, 1, 2, 0)
                .texOffs(0, 1).addBox(0.5F, 0, -0.5F, 1, 0, 1),
                PartPose.ZERO);
        // Körper mit Schnabel, Drehpunkt in der Würfelmitte
        var koerper = teil.addOrReplaceChild("koerper", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2, -2, -2, 4, 4, 4)
                .texOffs(10, 8).addBox(-1, 0, -3, 2, 1, 1),
                PartPose.offset(0, -4, 0));
        koerper.addOrReplaceChild("fluegel_a", CubeListBuilder.create()
                .texOffs(4, 8).addBox(-1, 0, -1, 1, 0, 2), PartPose.offset(-2, 0, 0));
        koerper.addOrReplaceChild("fluegel_b", CubeListBuilder.create()
                .texOffs(6, 8).addBox(0, 0, -1, 1, 0, 2), PartPose.offset(2, 0, 0));
        return LayerDefinition.create(mesh, 16, 16).bakeRoot().getChild("kueken");
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int licht, AvatarRenderState state,
                       float yRot, float xRot) {
        var spieler = Minecraft.getInstance().player;
        var textur = Texturen.IDS[Einstellungen.farbe];
        if (Einstellungen.seite == 2 || textur == null || spieler == null
                || state.id != spieler.getId() || state.isInvisible) return;

        boolean links = Einstellungen.seite == 1;
        ModelPart arm = links ? getParentModel().leftArm : getParentModel().rightArm;
        float hoehe = arm.y - 2.0F;                        // Oberkante der Schulter (auch beim Ducken)
        if (!state.chestEquipment.isEmpty()) hoehe -= 1.0F; // über der Rüstung sitzen

        // Ab und zu eine Bewegung, zufällig aus den eingeschalteten
        float dauer = 24.0F;
        float laenge = Einstellungen.pause * 20.0F;
        float zeit = state.ageInTicks % laenge;
        int runde = (int) (state.ageInTicks / laenge);
        int[] an = new int[4];
        int anzahl = 0;
        for (int i = 0; i < 4; i++) {
            if (Einstellungen.bewegung[i]) an[anzahl++] = i;
        }
        int aktion = -1;
        if (anzahl > 0 && zeit < dauer) aktion = an[new java.util.Random(runde * 31L + 7).nextInt(anzahl)];
        float anteil = zeit / dauer; // 0 bis 1
        float bogen = (float) Math.sin(anteil * Math.PI);

        float sprung = aktion == 0 ? Math.abs((float) Math.sin(anteil * 2 * Math.PI)) : 0.0F;
        boolean wackeln = aktion == 1 || (aktion == 0 && Einstellungen.bewegung[1]);
        float fluegel = wackeln ? Math.abs((float) Math.sin(state.ageInTicks * 1.2F)) * 1.1F : 0.0F;
        float drehung = aktion == 2 ? anteil * (float) (2 * Math.PI) : 0.0F;
        float schief = aktion == 3 ? bogen * 0.35F : 0.0F;

        // Blickrichtung: yRot/xRot sind die Kopfdrehung des Spielers in Grad
        float blickY = Einstellungen.blickFolgen ? yRot * (float) (Math.PI / 180) : 0.0F;
        float blickX = Einstellungen.blickFolgen
                ? Math.max(-40.0F, Math.min(40.0F, xRot)) * (float) (Math.PI / 180) : 0.0F;

        kueken.yRot = blickY + drehung;
        ModelPart koerper = kueken.getChild("koerper");
        koerper.xRot = blickX;
        koerper.zRot = schief;
        koerper.getChild("fluegel_a").zRot = fluegel;
        koerper.getChild("fluegel_b").zRot = -fluegel;
        hoehe -= sprung * 2.0F; // oben ist negativ

        pose.pushPose();
        pose.translate((links ? Einstellungen.abstand : -Einstellungen.abstand) / 16.0F, hoehe / 16.0F, 0.0F);
        // Spieler werden mit 0,9375 gezeichnet: ausgleichen, damit das Küken 1:1 groß ist
        pose.scale(1.0F / 0.9375F, 1.0F / 0.9375F, 1.0F / 0.9375F);
        collector.submitModelPart(kueken, pose, RenderTypes.entityCutoutNoCull(textur),
                licht, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
    }
}
