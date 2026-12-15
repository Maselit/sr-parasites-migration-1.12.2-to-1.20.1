package com.dhanantry.scapeandrunparasites.client.renderer.entity.misc;

import com.dhanantry.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelDodSIVH;
import com.dhanantry.scapeandrunparasites.entity.EntityBody;
import com.dhanantry.scapeandrunparasites.entity.EntityBodyModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Port 1.20.1 de RenderEntityBodyModel (1.12.2).
 *
 * Renderiza la cabeza del Dispatcher SIV (ModelDodSIVH) para EntityBody/EntityBodyModel.
 * La matematica de transformacion reproduce doRender/renderLivingAt/applyRotations/prepareScale
 * de 1.12.2 usando PoseStack.
 */
public class RenderEntityBodyModel extends EntityRenderer<EntityBody> {
    public static final ResourceLocation TDODSIVH =
            new ResourceLocation("srparasites", "textures/entity/monster/dodsivh.png");
    public static final ResourceLocation STEXTURE =
            new ResourceLocation("srparasites", "textures/entity/monster/sdodivhead.png");

    private final ModelDodSIVH model;

    public RenderEntityBodyModel(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ModelDodSIVH(context.bakeLayer(ModelDodSIVH.LAYER_LOCATION));
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(EntityBody entity) {
        int skin = entity instanceof EntityBodyModel m ? m.getSkin() : 0;
        if (skin == 120) {
            return STEXTURE;
        }
        return TDODSIVH;
    }

    @Override
    public void render(EntityBody entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        EntityBodyModel body = entity instanceof EntityBodyModel m ? m : null;

        float yBodyRot = body != null
                ? Mth.rotLerp(partialTicks, body.prevRenderYawOffset, body.renderYawOffset)
                : entity.getYRot();
        float yHeadRot = body != null
                ? Mth.rotLerp(partialTicks, body.prevRotationYawHead, body.rotationYawHead)
                : yBodyRot;
        float netHeadYaw = yHeadRot - yBodyRot;
        float ageInTicks = (float) entity.tickCount + partialTicks;

        float limbSwingAmount = 0.0F;
        float limbSwing = 0.0F;
        int hurtTime = 0;
        int deathTime = 0;
        if (body != null) {
            limbSwingAmount = Mth.lerp(partialTicks, body.prevLimbSwingAmount, body.limbSwingAmount);
            limbSwing = body.limbSwing - body.limbSwingAmount * (1.0F - partialTicks);
            hurtTime = body.hurtTime;
            deathTime = body.deathTime;
        }

        poseStack.pushPose();
        // renderLivingAt: el despachador de renderizado ya traslada a (x, y, z).
        // applyRotations
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yBodyRot));
        Component name = entity.getName();
        String s = name != null ? name.getString() : null;
        if (s != null && ("Dinnerbone".equals(s) || "Grumm".equals(s))) {
            poseStack.translate(0.0F, entity.getBbHeight() + 0.1F, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        }
        // prepareScale
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, 0.0F);

        float red = 1.0F;
        float green = 1.0F;
        float blue = 1.0F;
        if (hurtTime > 0 || deathTime > 0) {
            // Aproximacion al brillo rojo (1, 0, 0, 0.3) del brightnessBuffer de 1.12.2.
            green = 0.7F;
            blue = 0.7F;
        }
        this.model.renderToBuffer(poseStack, buffer.getBuffer(this.model.renderType(this.getTextureLocation(entity))),
                packedLight, OverlayTexture.NO_OVERLAY, red, green, blue, 1.0F);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}
