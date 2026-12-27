package com.github.alrylt.iceandfire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.File;
import java.util.List;

import net.minecraft.util.ResourceLocation;

import org.junit.jupiter.api.Test;

import com.eliotlash.mclib.math.IValue;

import software.bernie.geckolib3.core.builder.Animation;
import software.bernie.geckolib3.core.keyframe.BoneAnimation;
import software.bernie.geckolib3.core.keyframe.KeyFrame;
import software.bernie.geckolib3.file.AnimationFile;
import software.bernie.geckolib3.file.AnimationFileLoader;
import software.bernie.geckolib3.file.GeoModelLoader;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.molang.MolangRegistrar;

public class FireDragonAssetsTest {

    @Test
    public void loadsMaleAndFemaleModels() {
        assertModel("male");
        assertModel("female");
    }

    @Test
    public void loadsAllAnimations() {
        assertAnimations("male");
        assertAnimations("female");
    }

    private void assertAnimations(String gender) {
        String path = "animations/fire_dragon_" + gender + ".animation.json";
        File file = new File("src/main/resources/assets/iceandfire/" + path);
        ResourceLocation location = new ResourceLocation(IceAndFireBackport.MODID, path);
        AnimationFile animations = AnimationFileLoader.getInstance()
            .loadAllAnimations(MolangRegistrar.getParser(), file, location);
        assertEquals(
            22,
            animations.getAllAnimations()
                .size());
        assertNotNull(animations.getAnimation("animation.fire_dragon.walk"));
        assertNotNull(animations.getAnimation("animation.fire_dragon.fly"));
        assertNotNull(animations.getAnimation("animation.fire_dragon.stream"));
        assertBasePoseDeltas(animations, gender);
    }

    private void assertBasePoseDeltas(AnimationFile animations, String gender) {
        Animation animation = animations.getAnimation("animation.fire_dragon.ground_" + gender);
        assertNotNull(animation);
        for (BoneAnimation bone : animation.boneAnimations) {
            assertZeroFrames(bone.rotationKeyFrames.xKeyFrames);
            assertZeroFrames(bone.rotationKeyFrames.yKeyFrames);
            assertZeroFrames(bone.rotationKeyFrames.zKeyFrames);
        }
    }

    private void assertZeroFrames(List<KeyFrame<IValue>> frames) {
        for (KeyFrame<IValue> frame : frames) {
            assertEquals(
                0.0D,
                frame.getStartValue()
                    .get(),
                1.0E-6D);
            assertEquals(
                0.0D,
                frame.getEndValue()
                    .get(),
                1.0E-6D);
        }
    }

    private void assertModel(String gender) {
        String path = "geo/fire_dragon_" + gender + ".geo.json";
        File file = new File("src/main/resources/assets/iceandfire/" + path);
        ResourceLocation location = new ResourceLocation(IceAndFireBackport.MODID, path);
        GeoModel model = GeoModelLoader.getInstance()
            .loadModelFromFile(file, location);
        assertEquals(1, model.topLevelBones.size());
        assertEquals(105, countBones(model.topLevelBones));
        assertEquals(104, countCubes(model.topLevelBones));
    }

    private int countBones(List<GeoBone> bones) {
        int count = 0;
        for (GeoBone bone : bones) {
            count++;
            count += countBones(bone.childBones);
        }
        return count;
    }

    private int countCubes(List<GeoBone> bones) {
        int count = 0;
        for (GeoBone bone : bones) {
            count += bone.childCubes.size();
            count += countCubes(bone.childBones);
        }
        return count;
    }
}
