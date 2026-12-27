package com.github.alrylt.iceandfire;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.github.alrylt.iceandfire.entity.EntityFireDragon;
import com.github.alrylt.iceandfire.item.IafItems;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;

@Mod(
    modid = IceAndFireBackport.MODID,
    name = IceAndFireBackport.NAME,
    version = IceAndFireBackport.VERSION,
    dependencies = "required-after:geckolib3")
public class IceAndFireBackport {

    public static final String MODID = "iceandfire";
    public static final String NAME = "Ice and Fire - Fire Dragon Backport";
    public static final String VERSION = "0.1.0";

    @Mod.Instance(MODID)
    public static IceAndFireBackport instance;

    @SidedProxy(
        clientSide = "com.github.alrylt.iceandfire.client.ClientProxy",
        serverSide = "com.github.alrylt.iceandfire.CommonProxy")
    public static CommonProxy proxy;

    public static final CreativeTabs CREATIVE_TAB = new CreativeTabs(CreativeTabs.getNextID(), "iceandfire") {

        @Override
        public Item getTabIconItem() {
            return IafItems.fireDragonEggRed;
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        IafItems.register();
        EntityRegistry.registerModEntity(EntityFireDragon.class, "FireDragon", 0, this, 96, 3, true);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.registerRenderers();
    }
}
