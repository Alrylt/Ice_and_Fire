package com.github.alrylt.iceandfire.item;

import net.minecraft.item.ItemFood;

public class ItemDragonMeal extends ItemFood {

    public ItemDragonMeal() {
        super(8, 0.8F, false);
        setAlwaysEdible();
    }
}
