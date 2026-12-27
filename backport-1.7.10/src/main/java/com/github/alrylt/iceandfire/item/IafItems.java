package com.github.alrylt.iceandfire.item;

import net.minecraft.item.Item;

import com.github.alrylt.iceandfire.IceAndFireBackport;

import cpw.mods.fml.common.registry.GameRegistry;

public final class IafItems {

    public static Item fireDragonEggRed;
    public static Item fireDragonEggGreen;
    public static Item fireDragonEggBronze;
    public static Item fireDragonEggGray;
    public static Item dragonMeal;
    public static Item dragonStickFire;
    public static Item dragonFlute;

    private IafItems() {}

    public static void register() {
        fireDragonEggRed = register(new ItemFireDragonEgg(0), "fire_dragon_egg_red", "fire_dragon_egg_red", 16);
        fireDragonEggGreen = register(new ItemFireDragonEgg(1), "fire_dragon_egg_green", "fire_dragon_egg_green", 16);
        fireDragonEggBronze = register(
            new ItemFireDragonEgg(2),
            "fire_dragon_egg_bronze",
            "fire_dragon_egg_bronze",
            16);
        fireDragonEggGray = register(new ItemFireDragonEgg(3), "fire_dragon_egg_gray", "fire_dragon_egg_gray", 16);
        dragonMeal = register(new ItemDragonMeal(), "dragon_meal", "dragon_meal", 64);
        dragonStickFire = register(new Item(), "dragon_stick_fire", "dragon_stick_fire", 1);
        dragonFlute = register(new Item(), "dragon_flute", "dragon_flute", 1);
    }

    private static Item register(Item item, String registryName, String textureName, int maxStackSize) {
        item.setUnlocalizedName(IceAndFireBackport.MODID + "." + registryName)
            .setTextureName(IceAndFireBackport.MODID + ":" + textureName)
            .setCreativeTab(IceAndFireBackport.CREATIVE_TAB)
            .setMaxStackSize(maxStackSize);
        GameRegistry.registerItem(item, registryName);
        return item;
    }
}
