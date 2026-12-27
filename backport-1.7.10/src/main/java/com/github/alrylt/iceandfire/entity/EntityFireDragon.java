package com.github.alrylt.iceandfire.entity;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.github.alrylt.iceandfire.item.IafItems;

import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.IAnimationTickable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

public class EntityFireDragon extends EntityTameable implements IAnimatable, IAnimationTickable {

    public static final String[] VARIANTS = { "red", "green", "bronze", "gray" };
    private static final int GENDER_ID = 20;
    private static final int VARIANT_ID = 21;
    private static final int SLEEPING_ID = 22;
    private static final int FLYING_ID = 23;
    private static final int HOVERING_ID = 24;
    private static final int BREATHING_ID = 25;
    private static final int HUNGER_ID = 26;
    private static final int ANIMATION_ID = 27;
    private static final int ANIMATION_TICKS_ID = 28;
    private static final int AGE_TICKS_ID = 29;
    private static final DamageSource DRAGON_FIRE = new DamageSource("dragonFire").setFireDamage();
    private static final float[] RENDER_SCALES = { 0.35F, 0.5F, 0.65F, 0.82F, 1.0F };

    private final AnimationFactory factory = new AnimationFactory(this);

    public EntityFireDragon(World world) {
        super(world);
        setSize(2.8F, 2.4F);
        this.ignoreFrustumCheck = true;
        this.isImmuneToFire = true;
        this.experienceValue = 50;
        setAgeTicks(48000);
        setScale(getRenderScale());
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, this.aiSit);
        this.tasks.addTask(2, new EntityAIMate(this, 0.8D));
        this.tasks.addTask(3, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0D, false) {

            @Override
            public boolean shouldExecute() {
                return !EntityFireDragon.this.isTamed() && !EntityFireDragon.this.isSitting() && super.shouldExecute();
            }
        });
        this.tasks.addTask(5, new EntityAIWander(this, 0.7D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 16.0F));
        this.tasks.addTask(7, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(GENDER_ID, Byte.valueOf((byte) 1));
        this.dataWatcher.addObject(VARIANT_ID, Integer.valueOf(0));
        this.dataWatcher.addObject(SLEEPING_ID, Byte.valueOf((byte) 0));
        this.dataWatcher.addObject(FLYING_ID, Byte.valueOf((byte) 0));
        this.dataWatcher.addObject(HOVERING_ID, Byte.valueOf((byte) 0));
        this.dataWatcher.addObject(BREATHING_ID, Byte.valueOf((byte) 0));
        this.dataWatcher.addObject(HUNGER_ID, Integer.valueOf(100));
        this.dataWatcher.addObject(ANIMATION_ID, "ground");
        this.dataWatcher.addObject(ANIMATION_TICKS_ID, Integer.valueOf(0));
        this.dataWatcher.addObject(AGE_TICKS_ID, Integer.valueOf(48000));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(120.0D);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35D);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(10.0D);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(48.0D);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(0.8D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote) {
            setAgeTicks(getAgeTicks() + 1);
            if (this.ticksExisted % 200 == 0) {
                setHunger(Math.max(0, getHunger() - 1));
            }
            if (getAnimationTicks() > 0) {
                setAnimationTicks(getAnimationTicks() - 1);
            }
        }
        if (this.ticksExisted % 20 == 0) {
            setScale(getRenderScale());
        }
        if (isFlying()) {
            if (!this.worldObj.isRemote && this.ticksExisted % 80 == 0) {
                this.worldObj
                    .playSoundAtEntity(this, "iceandfire:mobs.dragon.flight_" + this.rand.nextInt(4), 2.0F, 1.0F);
            }
            this.fallDistance = 0.0F;
            this.motionY = isHovering() ? 0.0D : 0.12D;
            if (isInWater()) {
                this.motionY = 0.08D;
            }
            if (this.posY > 220.0D) {
                setFlying(false);
            }
        }
        if (this.riddenByEntity instanceof EntityPlayer) {
            updateRiddenDragon((EntityPlayer) this.riddenByEntity);
        }
        if (isBreathingFire()) {
            if (!this.worldObj.isRemote && this.ticksExisted % 40 == 0) {
                this.worldObj.playSoundAtEntity(this, "iceandfire:mobs.dragon.fire.breath", 2.0F, 1.0F);
            }
            breatheFire();
        }
    }

    private void updateRiddenDragon(EntityPlayer rider) {
        this.rotationYaw = rider.rotationYaw;
        this.rotationPitch = rider.rotationPitch * 0.5F;
        this.renderYawOffset = rider.rotationYaw;
        Vec3 look = rider.getLookVec();
        double speed = isFlying() ? 0.9D : 0.45D;
        this.motionX = look.xCoord * speed;
        this.motionZ = look.zCoord * speed;
        if (isFlying()) {
            this.motionY = look.yCoord * speed + (isHovering() ? 0.0D : 0.08D);
        }
        setBreathingFire(rider.isSneaking());
    }

    private void breatheFire() {
        Vec3 look = getLookVec();
        for (int step = 2; step <= 10; step += 2) {
            double x = this.posX + look.xCoord * step;
            double y = this.posY + getEyeHeight() + look.yCoord * step;
            double z = this.posZ + look.zCoord * step;
            this.worldObj.spawnParticle("flame", x, y, z, 0.0D, 0.0D, 0.0D);
            if (!this.worldObj.isRemote && this.ticksExisted % 5 == 0 && step % 4 == 0) {
                AxisAlignedBB area = AxisAlignedBB
                    .getBoundingBox(x - 1.0D, y - 1.0D, z - 1.0D, x + 1.0D, y + 1.0D, z + 1.0D);
                List targets = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area);
                for (Object target : targets) {
                    EntityLivingBase entity = (EntityLivingBase) target;
                    if (entity != this && entity != this.riddenByEntity) {
                        entity.attackEntityFrom(DRAGON_FIRE, 6.0F);
                        entity.setFire(8);
                    }
                }
            }
        }
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack held = player.inventory.getCurrentItem();
        if (held != null && held.getItem() == IafItems.dragonMeal && !isTamed()) {
            if (!this.worldObj.isRemote) {
                boolean tamed = this.rand.nextInt(3) == 0;
                consumeItem(player, held);
                this.worldObj.setEntityState(this, (byte) (tamed ? 7 : 6));
                if (tamed) {
                    setTamed(true);
                    func_152115_b(
                        player.getUniqueID()
                            .toString());
                    func_110163_bv();
                    setAnimation("roar", 15);
                }
            }
            return true;
        }
        if (super.interact(player)) {
            return true;
        }
        if (!func_152114_e(player)) {
            return false;
        }
        if (held != null && held.getItem() == IafItems.dragonStickFire) {
            if (player.isSneaking()) {
                setHovering(!isHovering());
            } else {
                setFlying(!isFlying());
            }
            updateSitting(false);
            return true;
        }
        if (held != null && held.getItem() == IafItems.dragonFlute) {
            setBreathingFire(!isBreathingFire());
            if (isBreathingFire()) {
                setAnimation("stream", 60);
            }
            return true;
        }
        if (held != null && held.getItem() == Items.saddle) {
            if (player.ridingEntity == this) {
                player.mountEntity(null);
            } else if (player.ridingEntity == null) {
                player.mountEntity(this);
                updateSitting(false);
                setSleeping(false);
            }
            return true;
        }
        if (held == null) {
            if (player.isSneaking()) {
                setSleeping(!isSleeping());
            } else {
                updateSitting(!isSitting());
            }
            return true;
        }
        return false;
    }

    private void consumeItem(EntityPlayer player, ItemStack stack) {
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
            if (stack.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
        }
    }

    private void updateSitting(boolean sitting) {
        setSitting(sitting);
        this.aiSit.setSitting(sitting);
        if (sitting) {
            setFlying(false);
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        boolean attacked = super.attackEntityAsMob(target);
        if (attacked) {
            target.setFire(5);
            setAnimation("bite", 15);
        }
        return attacked;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source.isFireDamage()) {
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        EntityFireDragon child = new EntityFireDragon(this.worldObj);
        child.setAgeTicks(0);
        child.setMale(this.rand.nextBoolean());
        if (other instanceof EntityFireDragon) {
            EntityFireDragon partner = (EntityFireDragon) other;
            child.setVariant(this.rand.nextBoolean() ? getVariant() : partner.getVariant());
            if (isTamed() && partner.isTamed()) {
                child.setTamed(true);
                child.func_152115_b(func_152113_b());
            }
        } else {
            child.setVariant(getVariant());
        }
        return child;
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && stack.getItem() == IafItems.dragonMeal;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Male", isMale());
        tag.setInteger("Variant", getVariant());
        tag.setBoolean("DragonSleeping", isSleeping());
        tag.setBoolean("DragonFlying", isFlying());
        tag.setBoolean("DragonHovering", isHovering());
        tag.setBoolean("DragonBreathing", isBreathingFire());
        tag.setInteger("Hunger", getHunger());
        tag.setInteger("AgeTicks", getAgeTicks());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        setMale(tag.getBoolean("Male"));
        setVariant(tag.getInteger("Variant"));
        setSleeping(tag.getBoolean("DragonSleeping"));
        setFlying(tag.getBoolean("DragonFlying"));
        setHovering(tag.getBoolean("DragonHovering"));
        setBreathingFire(tag.getBoolean("DragonBreathing"));
        setHunger(tag.getInteger("Hunger"));
        setAgeTicks(tag.getInteger("AgeTicks"));
        setScale(getRenderScale());
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        setAnimation("dead", 100);
        setBreathingFire(false);
        setFlying(false);
    }

    @Override
    protected boolean canDespawn() {
        return !isTamed() && !isNoDespawnRequired();
    }

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        return 20 + this.worldObj.rand.nextInt(21);
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected boolean isAIEnabled() {
        return this.riddenByEntity == null && super.isAIEnabled();
    }

    @Override
    public double getMountedYOffset() {
        return this.height * 0.9D + 0.2D;
    }

    @Override
    public void updateRiderPosition() {
        if (this.riddenByEntity != null) {
            Vec3 look = getLookVec();
            this.riddenByEntity.setPosition(
                this.posX + look.xCoord * 0.5D,
                this.posY + getMountedYOffset() + this.riddenByEntity.getYOffset(),
                this.posZ + look.zCoord * 0.5D);
        }
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.85F;
    }

    @Override
    protected String getLivingSound() {
        return "iceandfire:mobs.dragon.fire.adult_idle_" + this.rand.nextInt(4);
    }

    @Override
    protected String getHurtSound() {
        return "iceandfire:mobs.dragon.fire.adult_hurt_" + this.rand.nextInt(3);
    }

    @Override
    protected String getDeathSound() {
        return "iceandfire:mobs.dragon.fire.adult_die_0";
    }

    @Override
    protected float getSoundVolume() {
        return 2.0F;
    }

    @Override
    protected float getSoundPitch() {
        return isChild() ? 1.5F : 0.8F;
    }

    public boolean isMale() {
        return this.dataWatcher.getWatchableObjectByte(GENDER_ID) != 0;
    }

    public void setMale(boolean male) {
        this.dataWatcher.updateObject(GENDER_ID, Byte.valueOf((byte) (male ? 1 : 0)));
    }

    public int getVariant() {
        return this.dataWatcher.getWatchableObjectInt(VARIANT_ID);
    }

    public void setVariant(int variant) {
        this.dataWatcher.updateObject(VARIANT_ID, Integer.valueOf(Math.max(0, Math.min(VARIANTS.length - 1, variant))));
    }

    public String getVariantName() {
        return VARIANTS[getVariant()];
    }

    public boolean isSleeping() {
        return this.dataWatcher.getWatchableObjectByte(SLEEPING_ID) != 0;
    }

    public void setSleeping(boolean sleeping) {
        this.dataWatcher.updateObject(SLEEPING_ID, Byte.valueOf((byte) (sleeping ? 1 : 0)));
        if (sleeping) {
            setBreathingFire(false);
            setFlying(false);
            updateSitting(false);
        }
    }

    public boolean isFlying() {
        return this.dataWatcher.getWatchableObjectByte(FLYING_ID) != 0;
    }

    public void setFlying(boolean flying) {
        this.dataWatcher.updateObject(FLYING_ID, Byte.valueOf((byte) (flying ? 1 : 0)));
        if (!flying) {
            setHovering(false);
            setBreathingFire(false);
        }
    }

    public boolean isHovering() {
        return this.dataWatcher.getWatchableObjectByte(HOVERING_ID) != 0;
    }

    public void setHovering(boolean hovering) {
        this.dataWatcher.updateObject(HOVERING_ID, Byte.valueOf((byte) (hovering ? 1 : 0)));
        if (hovering) {
            setFlying(true);
        }
    }

    public boolean isBreathingFire() {
        return this.dataWatcher.getWatchableObjectByte(BREATHING_ID) != 0;
    }

    public void setBreathingFire(boolean breathing) {
        this.dataWatcher.updateObject(BREATHING_ID, Byte.valueOf((byte) (breathing ? 1 : 0)));
    }

    public int getHunger() {
        return this.dataWatcher.getWatchableObjectInt(HUNGER_ID);
    }

    public void setHunger(int hunger) {
        this.dataWatcher.updateObject(HUNGER_ID, Integer.valueOf(Math.max(0, Math.min(100, hunger))));
    }

    public int getAgeTicks() {
        return this.dataWatcher.getWatchableObjectInt(AGE_TICKS_ID);
    }

    public void setAgeTicks(int ageTicks) {
        this.dataWatcher.updateObject(AGE_TICKS_ID, Integer.valueOf(Math.max(0, ageTicks)));
    }

    public int getTextureStage() {
        return Math.min(5, 1 + getAgeTicks() / 12000);
    }

    public float getRenderScale() {
        return RENDER_SCALES[getTextureStage() - 1];
    }

    public String getAnimationName() {
        return this.dataWatcher.getWatchableObjectString(ANIMATION_ID);
    }

    public int getAnimationTicks() {
        return this.dataWatcher.getWatchableObjectInt(ANIMATION_TICKS_ID);
    }

    public void setAnimationTicks(int ticks) {
        this.dataWatcher.updateObject(ANIMATION_TICKS_ID, Integer.valueOf(Math.max(0, ticks)));
    }

    public void setAnimation(String name, int ticks) {
        this.dataWatcher.updateObject(ANIMATION_ID, name);
        setAnimationTicks(ticks);
    }

    private <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> event) {
        String animation = "ground";
        boolean loop = true;
        if (getAnimationTicks() > 0) {
            animation = getAnimationName();
            loop = false;
        } else if (this.deathTime > 0) {
            animation = "dead";
            loop = false;
        } else if (isBreathingFire()) {
            animation = "stream";
        } else if (isSleeping()) {
            animation = "sleeping";
        } else if (isSitting()) {
            animation = "sitting";
        } else if (isFlying()) {
            animation = isHovering() ? "hovering" : "fly";
        } else if (isInWater()) {
            animation = "swim";
        } else if (event.isMoving()) {
            animation = "walk";
        } else {
            animation = isMale() ? "ground_male" : "ground_female";
        }
        event.getController()
            .setAnimation(new AnimationBuilder().addAnimation("animation.fire_dragon." + animation, loop));
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimationData data) {
        data.addAnimationController(new AnimationController<>(this, "controller", 5, this::animationPredicate));
    }

    @Override
    public AnimationFactory getFactory() {
        return this.factory;
    }

    @Override
    public int tickTimer() {
        return this.ticksExisted;
    }
}
