package com.github.alrylt.iceandfire.client.model;

import net.minecraft.util.ResourceLocation;

import com.github.alrylt.iceandfire.IceAndFireBackport;
import com.github.alrylt.iceandfire.entity.EntityFireDragon;

import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;

public class FireDragonModel extends AnimatedGeoModel<EntityFireDragon> {

    @Override
    public ResourceLocation getModelLocation(EntityFireDragon entity) {
        return new ResourceLocation(
            IceAndFireBackport.MODID,
            "geo/fire_dragon_" + (entity.isMale() ? "male" : "female") + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureLocation(EntityFireDragon entity) {
        String sleeping = entity.isSleeping() ? "_sleeping" : "";
        return new ResourceLocation(
            IceAndFireBackport.MODID,
            "textures/models/firedragon/" + entity
                .getVariantName() + "_" + entity.getTextureStage() + sleeping + ".png");
    }

    @Override
    public ResourceLocation getAnimationFileLocation(EntityFireDragon entity) {
        return new ResourceLocation(
            IceAndFireBackport.MODID,
            "animations/fire_dragon_" + (entity.isMale() ? "male" : "female") + ".animation.json");
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void setLivingAnimations(EntityFireDragon entity, Integer uniqueID, AnimationEvent animationEvent) {
        super.setLivingAnimations(entity, uniqueID, animationEvent);
        if (animationEvent.getExtraDataOfType(EntityModelData.class)
            .isEmpty()) {
            return;
        }
        EntityModelData data = (EntityModelData) animationEvent.getExtraDataOfType(EntityModelData.class)
            .get(0);
        IBone head = getAnimationProcessor().getBone("Head");
        if (head != null) {
            head.setRotationX(head.getRotationX() + (float) Math.toRadians(data.headPitch));
            head.setRotationY(head.getRotationY() + (float) Math.toRadians(data.netHeadYaw));
        }
        IBone neck = getAnimationProcessor().getBone("Neck1");
        if (neck != null) {
            neck.setRotationY(neck.getRotationY() + (float) Math.toRadians(data.netHeadYaw * 0.35F));
        }
        for (int index = 1; index <= 4; index++) {
            IBone tail = getAnimationProcessor().getBone("Tail" + index);
            if (tail != null) {
                float wave = (float) Math.sin(entity.ticksExisted * 0.08D + index * 0.7D) * 0.035F;
                tail.setRotationY(tail.getRotationY() + wave);
            }
        }
    }
}
