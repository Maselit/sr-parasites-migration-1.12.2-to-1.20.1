package com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIAncientSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIDodAttack;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPEntities;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Dispatcher SIV (stage 4 boss). Ported from EntityDodSIV (1.12.2).
 *
 * The physical head entity (EntityBodyModel) is not migrated yet, so the head
 * is kept null and guarded; colony placement, the ancient summoner and the
 * boss bar are fully ported.
 */
public class EntityDodSIV extends EntityDod implements EntityBodyParts {
    private com.dhanantry.scapeandrunparasites.entity.EntityBodyModel head;
    private int ticksss;

    private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    public EntityDodSIV(EntityType<? extends EntityDodSIV> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            this.head = new com.dhanantry.scapeandrunparasites.entity.EntityBodyModel(
                    com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYBODY.get(), level,
                    this, 1.2F, 2.5F, 1.0F, 0.0F, 6.3F, -1, 1, false, 0.2F);
            this.head.setSkin(1);
        }
        this.totalP = SRPConfigMobs.dodsivTotalActiveMobs;
        this.mobID = new int[3];
        this.mobPT = new int[3];
        this.stage = 4;
        this.xpReward = (int) (SRPAttributes.XP_INFECTED * 2);
        this.damageCap = SRPConfig.nexussivCap;
        this.pointCap = SRPConfig.nexussivPointCap;
        this.pointReduction = SRPConfig.nexussivPointRed;
        this.chanceLearn = SRPConfig.nexussivChanceLe;
        this.chanceLearnFire = SRPConfig.nexussivChanceLeFire;
        this.DamageTypeCap = SRPConfig.nexussivPointDamCap;
        for (int i = 0; i < this.mobID.length; ++i) {
            this.mobID[i] = -777;
        }
        this.valueEvDeath = SRPConfig.nexussivLoosingEPValue;
    }

    @Override
    public int getParasiteIDRegister() {
        return 79;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this));
        this.goalSelector.addGoal(2, new EntityAIDodAttack(this, 4, (byte) 52, 30.0f));
        this.goalSelector.addGoal(4, new EntityAIAncientSummon(this, 120, 4,
                new String[]{"srparasites:ancientpod;1;1"}));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.DODSIV_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.DODSIV_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.DODSIV_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussivFollow * SRPConfigMobs.dodsivFollowRangeMult);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.head != null && !this.level().isClientSide && !this.head.isAddedToWorld()) {
            this.level().addFreshEntity(this.head);
        }
        this.placeColony();
    }

    /** Called by the (not yet migrated) EntityBodyModel hitbox. */
    public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
        if (this.getRandom().nextBoolean()) {
            SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), this, 80, 0);
        }
        return this.hurt(source, amount * 3.0f);
    }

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
    public float getEyeHeight(Pose pose) {
        return 2.5f;
    }

    private void placeColony() {
        if (this.getRandom().nextInt(10) != 0) {
            return;
        }
        if (this.tickCount < 1200 || this.level().isClientSide) {
            return;
        }
        ++this.ticksss;
        if (this.ticksss < 200) {
            return;
        }
        this.ticksss = 0;
        if (ParasiteEventWorld.numberofColonies(this.level()) >= 1) {
            this.ticksss = -1000;
            return;
        }
        int range = 7;
        int attempt = 3;
        int mini = 5;
        while (attempt > 0) {
            --attempt;
            double randomX = this.getRandom().nextInt(range);
            double randomZ = this.getRandom().nextInt(range);
            randomX = this.getRandom().nextInt(2) == 0 ? randomX * -1.0 - mini : randomX + mini;
            randomZ = this.getRandom().nextInt(2) == 0 ? randomZ * -1.0 - mini : randomZ + mini;
            BlockPos pos = BlockPos.containing(this.getX() + randomX, this.getY(), this.getZ() + randomZ);
            pos = ParasiteEventEntity.getFloor(this.level(), pos, 5);
            if (pos == null) {
                continue;
            }
            if (ParasiteEventWorld.placeColonyInWorld(this.level(), pos) == 1) {
                this.ticksss = -1000;
                return;
            }
        }
        this.ticksss = -100;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    public void setCustomName(Component name) {
        super.setCustomName(name);
        this.bossInfo.setName(this.getDisplayName());
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean flag = super.hurt(source, amount);
        if (flag && source.getEntity() instanceof ServerPlayer player) {
            this.bossInfo.addPlayer(player);
        }
        return flag;
    }

    @Override
    public boolean canDespawn() {
        return SRPConfig.rsDespawn;
    }

    @Override
    public float getBombDamage() {
        return (float) SRPAttributes.DODSIV_ATTACK_DAMAGE;
    }

    @Override
    public boolean storeParasite(EntityParasiteBase in) {
        if (super.storeParasite(in)) {
            return true;
        }
        if (this.storeLodo(in, true)) {
            return true;
        }
        if (this.storeInf(in, true)) {
            return true;
        }
        if (this.storeCrude(in, true)) {
            return true;
        }
        if (this.storeMudo(in, true)) {
            return true;
        }
        if (this.storeMangler(in, true)) {
            return true;
        }
        this.storeAll(in);
        return false;
    }

    @Override
    public void die(DamageSource cause) {
        if (!this.level().isClientSide && (SRPConfigWorld.coloniesActivated || this.canChangeVariant)
                && (ParasiteEventWorld.numberofColonies(this.level()) >= 1 || this.canChangeVariant)) {
            ParasiteEventEntity.checkColony(this.level(), cause, this);
            ParasiteEventEntity.spawnNext(this,
                    new EntityDodSIII(SRPEntities.ENTITYDODSIII.get(), this.level()), true, false);
            return;
        }
        super.die(cause);
    }
}
