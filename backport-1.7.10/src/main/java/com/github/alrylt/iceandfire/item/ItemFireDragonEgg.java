package com.github.alrylt.iceandfire.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.github.alrylt.iceandfire.entity.EntityFireDragon;

public class ItemFireDragonEgg extends Item {

    private final int variant;

    public ItemFireDragonEgg(int variant) {
        this.variant = variant;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            Vec3 look = player.getLookVec();
            EntityFireDragon dragon = new EntityFireDragon(world);
            dragon.setVariant(variant);
            dragon.setMale(world.rand.nextBoolean());
            dragon.setLocationAndAngles(
                player.posX + look.xCoord * 2.0D,
                player.posY + 1.0D,
                player.posZ + look.zCoord * 2.0D,
                player.rotationYaw,
                0.0F);
            world.spawnEntityInWorld(dragon);
            world.playSoundAtEntity(dragon, "iceandfire:mobs.dragon.fire.adult_roar_0", 2.0F, 1.0F);
        }
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        return stack;
    }
}
