package com.github.alrylt.iceandfire.client.render;

import net.geckominecraft.client.renderer.GlStateManager;

import com.github.alrylt.iceandfire.client.model.FireDragonModel;
import com.github.alrylt.iceandfire.entity.EntityFireDragon;

import software.bernie.geckolib3.core.util.Color;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

public class RenderFireDragon extends GeoEntityRenderer<EntityFireDragon> {

    public RenderFireDragon() {
        super(new FireDragonModel());
    }

    @Override
    public void renderEarly(GeoModel model, EntityFireDragon entity, float partialTicks, float red, float green,
        float blue, float alpha) {
        float scale = entity.getRenderScale();
        GlStateManager.scale(scale, scale, scale);
    }

    @Override
    public Color getRenderColor(EntityFireDragon entity, float partialTicks) {
        if (entity.hurtTime > 0 || entity.deathTime > 0) {
            return Color.ofRGBA(255, 153, 153, 255);
        }
        return Color.ofRGBA(255, 255, 255, 255);
    }
}
