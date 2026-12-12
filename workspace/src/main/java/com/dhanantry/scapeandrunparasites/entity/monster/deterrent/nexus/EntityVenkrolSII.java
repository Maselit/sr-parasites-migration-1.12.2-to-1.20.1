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
 * Beckon SII (stage 2 nexus). Ported from EntityVenkrolSII (1.12.2).
 */
public class EntityVenkrolSII extends EntityPStationaryArchitect {

    public EntityVenkrolSII(EntityType<? extends EntityVenkrolSII> type, Level level) {
        super(type, level);
        this.buriedT = 4.4;
        this.bodyCap = 0.5f;
        this.particleInterval = 5;
        this.particleCount = 3;
        this.totalP = SRPConfigMobs.venkrolsiiTotalActiveMobs;
        this.mobID = new int[this.totalP + SRPConfigMobs.venkrolsiilimit];
        this.mobPT = new int[this.totalP + SRPConfigMobs.venkrolsiilimit];
        this.stage = 2;
        this.xpReward = (int) (SRPAttributes.XP_PRIMITIVE * 2);
        if (SRPAttributes.rsBlockI) {
            this.goalSelector.addGoal(3, new EntityAIBlockInfest(this, 2));
        }
        for (int i = 0; i < this.mobID.length; ++i) {
            this.mobID[i] = -777;
        }
        this.setBODY(1.0f);
        this.summonV = new EntityAIVenkrolSummon(this, SRPConfigMobs.venkrolsiilimit,
                20 * SRPConfigMobs.venkrolsiiCooldown, 2,
                SRPConfigMobs.venkrolsiiCAMinimumV, SRPConfigMobs.venkrolsiiCAExtraM);
        this.goalSelector.addGoal(2, this.summonV);
        this.damageCap = SRPConfig.nexussiiCap;
        this.pointCap = SRPConfig.nexussiiPointCap;
        this.pointReduction = SRPConfig.nexussiiPointRed;
        this.chanceLearn = SRPConfig.nexussiiChanceLe;
        this.chanceLearnFire = SRPConfig.nexussiiChanceLeFire;
        this.DamageTypeCap = SRPConfig.nexussiiPointDamCap;
        this.neededTime = this.setGT(SRPConfig.nexussiiMinGrowTime, SRPConfig.nexussiiMaxGrowTime);
        this.valueEvDeath = SRPConfig.nexussiiLoosingEPValue;
    }

    @Override
    public int getParasiteIDRegister() {
        return 18;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this));
        this.goalSelector.addGoal(4, new EntityAINexusGrow(this, 2));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.VENKROLSII_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.VENKROLSII_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VENKROLSII_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussiiFollow);
    }

    @Override
    public float getEyeHeight(Pose pose) {
        return 2.7f;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SRPSounds.VENKROLSII_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        if (this.getRandom().nextBoolean() && this.getHitStatus() > 0) {
            return SRPSounds.MOBSILENCE.get();
        }
        return SRPSounds.VENKROLSII_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.VENKROLSII_DEATH.get();
    }

    @Override
    public float getBombDamage() {
        return (float) SRPAttributes.VENKROLSII_ATTACK_DAMAGE;
    }

    @Override
    public void die(DamageSource cause) {
        if (!this.level().isClientSide && (SRPConfigWorld.coloniesActivated || this.canChangeVariant)
                && (ParasiteEventWorld.numberofColonies(this.level()) >= 1 || this.canChangeVariant)) {
            ParasiteEventEntity.checkColony(this.level(), cause, this);
            ParasiteEventEntity.spawnNext(this,
                    new EntityVenkrol(SRPEntities.ENTITYVENKROL.get(), this.level()), true, false);
            return;
        }
        super.die(cause);
    }
}
