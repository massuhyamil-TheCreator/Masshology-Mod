package com.massh.masshology.client.renderer;

import com.massh.masshology.ModEntities;
import com.massh.masshology.entity.cabrunu.CabrunuEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public class CabrunuRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<CabrunuEntity, R> {
    public CabrunuRenderer(EntityRendererProvider.Context context) {
        super(context, ModEntities.CABRUNU.get());
    }
    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0.0F;
    }
}