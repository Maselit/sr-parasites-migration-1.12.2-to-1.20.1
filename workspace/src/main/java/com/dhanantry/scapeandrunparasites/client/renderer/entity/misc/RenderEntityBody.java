package com.dhanantry.scapeandrunparasites.client.renderer.entity.misc;

import com.dhanantry.scapeandrunparasites.entity.EntityBody;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * Port 1.20.1 de RenderEntityBody (1.12.2). Hitbox sin modelo visible.
 */
public class RenderEntityBody extends EntityRenderer<EntityBody> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/illager/fangs.png");

    public RenderEntityBody(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityBody entity) {
        return TEXTURE;
    }
}