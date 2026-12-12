package com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIBlockInfest;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAINexusGrow;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIVenkrolSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.dhanantry.scapeandrunparasites.init.SRPEntities;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Beckon SIII (stage 3 nexus). Ported from EntityVenkrolSIII (1.12.2).
 */
public class EntityVenkrolSIII extends EntityPStationaryArchitect {

    public EntityVenkrolSIII(EntityType<? extends EntityVenkrolSIII> type, Level level) {
        super(type, level);
        this.buriedT = 5.8;
        this.bodyCap = 0.6f;
        this.particleInterval = 3;
        this.particleCount = 2;
        this.totalP = SRPConfigMobs.venkrolsiiiTotalActiveMobs;
        this.mobID = new int[this.totalP + SRPConfigMobs.venkrolsiiilimit];
        this.mobPT = new int[this.totalP + SRPConfigMobs.venkrolsiiilimit];
        this.stage = 3;
        this.xpReward = (int) (SRPAttributes.XP_ADAPTED * 2);
        if (SRPAttributes.rsBlockI) {
            this.goalSelector.addGoal(3, new EntityAIBlockInfest(this, 3));
        }
        for (int i = 0; i < this.mobID.length; ++i) {
            this.mobID[i] = -777;
        }
        this.setBODY(1.0f);
        this.summonV = new EntityAIVenkrolSummon(this, SRPConfigMobs.venkrolsiiilimit,
                20 * SRPConfigMobs.venkrolsiiiCooldown, 3,
                SRPConfigMobs.venkrolsiiiCAMinimumV, SRPConfigMobs.venkrolsiiiCAExtraM);
        this.goalSelector.addGoal(2, this.summonV);
        this.damageCap = SRPConfig.nexussiiiCap;
        this.pointCap = SRPConfig.nexussiiiPointCap;
        this.pointReduction = SRPConfig.nexussiiiPointRed;
        this.chanceLearn = SRPConfig.nexussiiiChanceLe;
        this.chanceLearnFire = SRPConfig.nexussiiiChanceLeFire;
        this.DamageTypeCap = SRPConfig.nexussiiiPointDamCap;
        this.neededTime = this.setGT(SRPConfig.nexussiiiMinGrowTime, SRPConfig.nexussiiiMaxGrowTime);
        this.valueEvDeath = SRPConfig.nexussiiiLoosingEPValue;
    }

    @Override
    public int getParasiteIDRegister() {
        return 19;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this));
        this.goalSelector.addGoal(4, new EntityAINexusGrow(this, 3));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.VENKROLSIII_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.VENKROLSIII_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VENKROLSIII_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussiiiFollow);
    }

    @Override
    public float getEyeHeight(Pose pose) {
        return 4.9f;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SRPSounds.VENKROLSIII_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        if (this.getRandom().nextBoolean() && this.getHitStatus() > 0) {
            return SRPSounds.MOBSILENCE.get();
        }
        return SRPSounds.VENKROLSIII_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.VENKROLSIII_DEATH.get();
    }

    @Override
    public float getBombDamage() {
        return (float) SRPAttributes.VENKROLSIII_ATTACK_DAMAGE;
    }

    @Override
    public void die(DamageSource cause) {
        if (!this.level().isClientSide && (SRPConfigWorld.coloniesActivated || this.canChangeVariant)
                && (ParasiteEventWorld.numberofColonies(this.level()) >= 1 || this.canChangeVariant)) {
            ParasiteEventEntity.checkColony(this.level(), cause, this);
            ParasiteEventEntity.spawnNext(this,
                    new EntityVenkrolSII(SRPEntities.ENTITYVENKROLSII.get(), this.level()), true, false);
            return;
        }
        super.die(cause);
    }
}
