package com.dhanantry.scapeandrunparasites.client.renderer.entity.misc;

import com.dhanantry.scapeandrunparasites.entity.EntityBody;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * Port 1.20.1 de RenderEntityBodyModel (1.12.2).
 *
 * Por ahora usa el renderer base con la textura de la cabeza del Dispatcher SIV;
 * el modelo (ModelDodSIVH) se conectara cuando se migre su geometria.
 */
public class RenderEntityBodyModel extends EntityRenderer<EntityBody> {
    public static final ResourceLocation TDODSIVH =
            new ResourceLocation("srparasites", "textures/entity/monster/dodsivh.png");
    public static final ResourceLocation STEXTURE =
            new ResourceLocation("srparasites", "textures/entity/monster/sdodivhead.png");

    public RenderEntityBodyModel(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityBody entity) {
        return TDODSIVH;
    }
}