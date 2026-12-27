package com.github.alrylt.iceandfire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import net.minecraft.entity.SharedMonsterAttributes;

import org.junit.jupiter.api.Test;

import com.github.alrylt.iceandfire.entity.EntityFireDragon;

public class EntityFireDragonTest {

    @Test
    public void constructsWithAllAttributes() {
        EntityFireDragon dragon = new EntityFireDragon(null);

        assertNotNull(dragon.getEntityAttribute(SharedMonsterAttributes.attackDamage));
        assertEquals(
            10.0D,
            dragon.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                .getBaseValue());
        assertEquals(120.0F, dragon.getMaxHealth());
    }
}
