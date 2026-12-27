package com.github.alrylt.iceandfire.client;

import com.github.alrylt.iceandfire.CommonProxy;
import com.github.alrylt.iceandfire.client.render.RenderFireDragon;
import com.github.alrylt.iceandfire.entity.EntityFireDragon;

import cpw.mods.fml.client.registry.RenderingRegistry;
import software.bernie.geckolib3.GeckoLib;

public class ClientProxy extends CommonProxy {

    @Override
    public void registerRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(EntityFireDragon.class, new RenderFireDragon());
        GeckoLib.initialize();
    }
}
