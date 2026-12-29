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
        mesh.getRoot().addOrReplaceChild("kueken", CubeListBuilder.create()
                // Körper und Schnabel
                .texOffs(0, 0).addBox(-2, -6, -2, 4, 4, 4)
                .texOffs(10, 8).addBox(-1, -4, -3, 2, 1, 1)
                // Beine und Füße
                .texOffs(0, 2).addBox(-1.5F, -2, 0.5F, 1, 2, 0)
                .texOffs(0, 0).addBox(-1.5F, 0, -0.5F, 1, 0, 1)
                .texOffs(2, 2).addBox(0.5F, -2, 0.5F, 1, 2, 0)
                .texOffs(0, 1).addBox(0.5F, 0, -0.5F, 1, 0, 1)
                // Flügel
                .texOffs(4, 8).addBox(-3, -4, -1, 1, 0, 2)
                .texOffs(6, 8).addBox(2, -4, -1, 1, 0, 2),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16).bakeRoot().getChild("kueken");
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int licht, AvatarRenderState state,
                       float yRot, float xRot) {
        var spieler = Minecraft.getInstance().player;
        var textur = Texturen.IDS[Schulterkueken.variante];
        if (Schulterkueken.seite == 2 || textur == null || spieler == null
                || state.id != spieler.getId() || state.isInvisible) return;

        boolean links = Schulterkueken.seite == 1;
        ModelPart arm = links ? getParentModel().leftArm : getParentModel().rightArm;
        float hoehe = arm.y - 2.0F;                        // Oberkante der Schulter (auch beim Ducken)
        if (!state.chestEquipment.isEmpty()) hoehe -= 1.0F; // über der Rüstung sitzen

        pose.pushPose();
        pose.translate((links ? 6.0F : -6.0F) / 16.0F, hoehe / 16.0F, 0.0F);
        // Spieler werden mit 0,9375 gezeichnet: ausgleichen, damit das Küken 1:1 groß ist
        pose.scale(1.0F / 0.9375F, 1.0F / 0.9375F, 1.0F / 0.9375F);
        collector.submitModelPart(kueken, pose, RenderTypes.entityCutoutNoCull(textur),
                licht, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
    }
}
