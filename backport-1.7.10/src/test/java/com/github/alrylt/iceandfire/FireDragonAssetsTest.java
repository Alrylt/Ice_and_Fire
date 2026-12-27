package com.github.alrylt.iceandfire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.File;
import java.util.List;

import net.minecraft.util.ResourceLocation;

import org.junit.jupiter.api.Test;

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
        File file = new File("src/main/resources/assets/iceandfire/animations/fire_dragon.animation.json");
        ResourceLocation location = new ResourceLocation(
            IceAndFireBackport.MODID,
            "animations/fire_dragon.animation.json");
        AnimationFile animations = AnimationFileLoader.getInstance()
            .loadAllAnimations(MolangRegistrar.getParser(), file, location);
        assertEquals(
            22,
            animations.getAllAnimations()
                .size());
        assertNotNull(animations.getAnimation("animation.fire_dragon.walk"));
        assertNotNull(animations.getAnimation("animation.fire_dragon.fly"));
        assertNotNull(animations.getAnimation("animation.fire_dragon.stream"));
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
