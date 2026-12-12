package com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAINexusGrow;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPRooster;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Port 1.20.1 de EntityLeemSII (1.12.2), stage 2.
 */
public class EntityLeemSII extends EntityPRooster {
    public EntityLeemSII(EntityType<? extends EntityLeemSII> type, Level level) {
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
        this.stage = 2;
        this.totalP = SRPConfigMobs.leemsiilimit;
        this.mobID = new int[SRPConfigMobs.leemsiilimit];
        this.mobPT = new int[SRPConfigMobs.leemsiilimit];
        this.leemRange = SRPConfigMobs.leemsiiRange;
        this.leemRangeEffect = SRPConfigMobs.leemsiiRangeEffect;
        this.leemBalls = SRPConfigMobs.leemsiilimit;
        this.leemCooldownReset = SRPConfigMobs.leemsiiCooldown;
        for (int i = 0; i < this.mobID.length; ++i) {
            this.mobID[i] = -777;
        }
        this.neededTime = this.setGT(SRPConfig.nexusMinGrowTime, SRPConfig.nexusMaxGrowTime);
        this.valueEvDeath = SRPConfig.nexussiiLoosingEPValue;
    }

    @Override
    public int getParasiteIDRegister() {
        return 311;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(4, new EntityAINexusGrow(this, 2, (byte) 3));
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
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return SRPSounds.MOBSILENCE.get();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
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