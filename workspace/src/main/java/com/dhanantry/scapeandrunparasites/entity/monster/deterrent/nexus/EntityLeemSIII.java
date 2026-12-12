package com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.dhanantry.scapeandrunparasites.entity.EntityBody;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAINexusGrow;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPRooster;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.init.SRPEntities;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Port 1.20.1 de EntityLeemSIII (1.12.2), stage 3. Incluye cabeza fisica.
 */
public class EntityLeemSIII extends EntityPRooster implements EntityBodyParts {
    private EntityBody head;

    public EntityLeemSIII(EntityType<? extends EntityLeemSIII> type, Level level) {
        super(type, level);
        this.buriedT = 2.6;
        this.buried = 0.1;
        this.xpReward = (int) (SRPAttributes.XP_INFECTED * 2);
        this.setParasiteStatus(3);
        this.damageCap = SRPConfig.nexussiCap;
        this.pointCap = SRPConfig.nexussiPointCap;
        this.pointReduction = SRPConfig.nexussiPointRed;
        this.chanceLearn = SRPConfig.nexussiChanceLe;
        this.chanceLearnFire = SRPConfig.nexussiChanceLeFire;
        this.DamageTypeCap = SRPConfig.nexussiPointDamCap;
        this.stage = 3;
        this.totalP = SRPConfigMobs.leemsiiilimit;
        this.mobID = new int[SRPConfigMobs.leemsiiilimit];
        this.mobPT = new int[SRPConfigMobs.leemsiiilimit];
        this.leemRange = SRPConfigMobs.leemsiiiRange;
        this.leemRangeEffect = SRPConfigMobs.leemsiiiRangeEffect;
        this.leemBalls = SRPConfigMobs.leemsiiilimit;
        this.leemCooldownReset = SRPConfigMobs.leemsiiiCooldown;
        for (int i = 0; i < this.mobID.length; ++i) {
            this.mobID[i] = -777;
        }
        this.neededTime = this.setGT(SRPConfig.nexusMinGrowTime, SRPConfig.nexusMaxGrowTime);
        if (!level.isClientSide) {
            this.head = new EntityBody(SRPEntities.ENTITYBODY.get(), level, this,
                    3.2f, 2.5f, 1.0f, 0.0f, 5.25f, -1, 1, false, 0.2f);
        }
        this.valueEvDeath = SRPConfig.nexussiiiLoosingEPValue;
    }

    @Override
    public int getParasiteIDRegister() {
        return 312;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(4, new EntityAINexusGrow(this, 3, (byte) 3));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.VENKROL_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.VENKROL_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VENKROL_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussiFollow);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.head != null && !this.level().isClientSide && !this.head.isAddedToWorld()) {
            this.level().addFreshEntity(this.head);
        }
    }

    @Override
    public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
        if (this.getRandom().nextBoolean()) {
            SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), this, 80, 0);
        }
        return this.hurt(source, amount * 3.0f);
    }

    @Override
    public void setBodyPartDead(int id) {
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (this.head != null) {
            this.head.discard();
        }
        super.remove(reason);
    }


    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return SRPSounds.MOBSILENCE.get();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return SRPSounds.MOBSILENCE.get();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SRPSounds.MOBSILENCE.get();
    }

    @Override
    public float getBombDamage() {
        return (float) SRPAttributes.VENKROL_ATTACK_DAMAGE;
    }
}