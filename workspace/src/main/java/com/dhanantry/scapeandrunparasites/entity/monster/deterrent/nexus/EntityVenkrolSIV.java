package com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.dhanantry.scapeandrunparasites.entity.ai.EntityAIVenkrolSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.EntityTendril;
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
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Beckon SIV (stage 4 nexus / mini-boss). Ported from EntityVenkrolSIV (1.12.2).
 *
 * The physical head entity (EntityBody) is not migrated yet, so the head is
 * created lazily as null and all accesses are guarded. Everything else
 * (thunder strikes, parasite upgrades, biome heart placement and boss bar)
 * is ported.
 */
public class EntityVenkrolSIV extends EntityPStationaryArchitect implements EntityBodyParts {
    private int count;
    private int tCount;
    private int ticksss;
    private com.dhanantry.scapeandrunparasites.entity.EntityBody head;

    private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    public EntityVenkrolSIV(EntityType<? extends EntityVenkrolSIV> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            this.head = new com.dhanantry.scapeandrunparasites.entity.EntityBody(
                    com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYBODY.get(), level,
                    this, 1.9F, 1.9F, 1.0F, 0.0F, 7.0F, -1, 1, false, 0.2F);
        }
        this.bodyCap = 0.5f;
        this.particleInterval = 0; // SIV does not emit the top particles
        this.totalP = SRPConfigMobs.venkrolsivTotalActiveMobs;
        this.mobID = new int[this.totalP + SRPConfigMobs.venkrolsivlimit];
        this.mobPT = new int[this.totalP + SRPConfigMobs.venkrolsivlimit];
        this.stage = 4;
        this.xpReward = (int) (SRPAttributes.XP_ADAPTED * 4);
        for (int i = 0; i < this.mobID.length; ++i) {
            this.mobID[i] = -777;
        }
        this.setBODY(1.0f);
        this.summonV = new EntityAIVenkrolSummon(this, SRPConfigMobs.venkrolsivlimit,
                20 * SRPConfigMobs.venkrolsivCooldown, 4,
                SRPConfigMobs.venkrolsivCAMinimumV, SRPConfigMobs.venkrolsivCAExtraM);
        this.goalSelector.addGoal(2, this.summonV);
        this.damageCap = SRPConfig.nexussivCap;
        this.count = 200;
        this.tCount = 300;
        this.ticksss = 0;
        this.pointCap = SRPConfig.nexussivPointCap;
        this.pointReduction = SRPConfig.nexussivPointRed;
        this.chanceLearn = SRPConfig.nexussivChanceLe;
        this.chanceLearnFire = SRPConfig.nexussivChanceLeFire;
        this.DamageTypeCap = SRPConfig.nexussivPointDamCap;
        this.valueEvDeath = SRPConfig.nexussivLoosingEPValue;
    }

    public void setSkillBreakBlocksValues(float hardness, int heightIn, int rangeIn) {
        this.blockH = hardness;
        this.BGheight = heightIn + 2;
        this.BGrange = rangeIn;
    }

    @Override
    public int getParasiteIDRegister() {
        return 41;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.VENKROLSIV_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.VENKROLSIV_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VENKROLSIV_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussivFollow);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.head != null && !this.level().isClientSide && !this.head.isAddedToWorld()) {
            this.level().addFreshEntity(this.head);
        }
        --this.count;
        --this.tCount;
        this.spawnThunder();
        this.placeBiome();
    }

    private void spawnThunder() {
        if (this.level().isClientSide || this.getRandom().nextDouble() >= 0.015) {
            return;
        }
        if (this.tCount > 0) {
            return;
        }
        if (this.count < 0 && this.upgradeParasites()) {
            this.tCount = 300;
            this.count = 300;
            return;
        }
        int range = 64;
        double randomX = this.getRandom().nextInt(range);
        double randomZ = this.getRandom().nextInt(range);
        if (this.getRandom().nextInt(2) == 0) {
            randomX *= -1.0;
        }
        if (this.getRandom().nextInt(2) == 0) {
            randomZ *= -1.0;
        }
        BlockPos ray = ParasiteEventEntity.getFloor(this.level(),
                BlockPos.containing(this.getX() + randomX, this.getY(), this.getZ() + randomZ), 5);
        if (ray != null) {
            if (SRPConfig.thunderEnable) {
                ParasiteEventEntity.spawnLightning(this.level(), ray.getX(), ray.getY(), ray.getZ());
            }
            this.tCount = 200;
        }
    }

    /**
     * Original upgradeParasites(): resets nearby beacon timers and thunder-upgrades
     * nearby parasites. The migrated infected/primitive base classes are currently
     * unused, so the closest equivalent is to operate on every parasite in range.
     */
    private boolean upgradeParasites() {
        int count = 3;
        int current = 0;
        AABB area = new AABB(this.getX(), this.getY(), this.getZ(),
                this.getX() + 1.0, this.getY() + 1.0, this.getZ() + 1.0).inflate(48.0, 34.0, 48.0);
        List<EntityParasiteBase> mobList = this.level().getEntitiesOfClass(EntityParasiteBase.class, area);
        for (EntityParasiteBase mob : mobList) {
            if (mob instanceof EntityPStationaryArchitect architect) {
                int id = architect.getParasiteIDRegister();
                if (id == 16 || id == 18 || id == 19) {
                    architect.setActualT(0);
                }
            }
        }
        if (mobList.size() > SRPConfig.nexussivCapUpgrade) {
            return true;
        }
        for (EntityParasiteBase mob : mobList) {
            if (!mob.isAlive() || mob == this || mob instanceof EntityPStationaryArchitect) {
                continue;
            }
            if (mob.getParasiteIDRegister() == 64) {
                continue;
            }
            this.thunderParasite(mob, 1);
            if (++current >= count) {
                return true;
            }
        }
        for (EntityParasiteBase mob : mobList) {
            if (!mob.isAlive() || mob == this || mob instanceof EntityPStationaryArchitect) {
                continue;
            }
            this.thunderParasite(mob, 2);
            if (++current >= count) {
                return true;
            }
        }
        return false;
    }

    private void thunderParasite(EntityParasiteBase in, int type) {
        if (!ParasiteEventEntity.canSpawnNext) {
            return;
        }
        if (type == 1) {
            EntityParasiteBase out = new EntityTendril(SRPEntities.ENTITYTENDRIL.get(), in.level());
            switch (this.getRandom().nextInt(7)) {
                case 0:
                    if (SRPConfigMobs.emanaEnabled) out = SRPEntities.ENTITYEMANA.get().create(in.level());
                    break;
                case 1:
                    if (SRPConfigMobs.canraEnabled) out = SRPEntities.ENTITYCANRA.get().create(in.level());
                    break;
                case 2:
                    if (SRPConfigMobs.zetmoEnabled) out = SRPEntities.ENTITYBANO.get().create(in.level());
                    break;
                case 3:
                    if (SRPConfigMobs.shycoEnabled) out = SRPEntities.ENTITYSHYCO.get().create(in.level());
                    break;
                case 4:
                    if (SRPConfigMobs.arachnidaEnabled) out = SRPEntities.ENTITYRANRAC.get().create(in.level());
                    break;
                case 5:
                    if (SRPConfigMobs.noglaEnabled) out = SRPEntities.ENTITYNOGLA.get().create(in.level());
                    break;
                case 6:
                    if (SRPConfigMobs.hullEnabled) out = SRPEntities.ENTITYHULL.get().create(in.level());
                    break;
                default:
                    break;
            }
            if (out == null) {
                out = new EntityTendril(SRPEntities.ENTITYTENDRIL.get(), in.level());
            }
            if (SRPConfig.thunderEnable) {
                ParasiteEventEntity.spawnLightning(in.level(), in.getX(), in.getY(), in.getZ());
            }
            ParasiteEventEntity.spawnNext(in, out, true, true);
        } else if (type == 2) {
            if (SRPConfig.thunderEnable) {
                ParasiteEventEntity.spawnLightning(in.level(), in.getX(), in.getY(), in.getZ());
            }
            in.setKillC(in.getKillC() + 1000.0);
        }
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

    /** Called by the (not yet migrated) EntityBody hitbox. */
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
        return 8.1f;
    }

    private void placeBiome() {
        if (this.tickCount < 1200 || this.level().isClientSide) {
            return;
        }
        ++this.ticksss;
        if (this.ticksss < 20) {
            return;
        }
        this.ticksss = 0;
        if (ParasiteEventWorld.canBiomeStillExist(this.level(), this.blockPosition(), true) >= 1) {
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
            if (ParasiteEventWorld.placeHeartInWorld(this.level(), pos) == 1) {
                this.ticksss = -1000;
                return;
            }
        }
        this.ticksss = -100;
    }

    @Override
    public boolean canDespawn() {
        return SRPConfig.rsDespawn;
    }

    @Override
    public float getBombDamage() {
        return (float) SRPAttributes.VENKROLSIV_ATTACK_DAMAGE;
    }

    @Override
    public void die(DamageSource cause) {
        if (!this.level().isClientSide && (SRPConfigWorld.coloniesActivated || this.canChangeVariant)
                && (ParasiteEventWorld.numberofColonies(this.level()) >= 1 || this.canChangeVariant)) {
            ParasiteEventEntity.checkColony(this.level(), cause, this);
            ParasiteEventEntity.spawnNext(this,
                    new EntityVenkrolSIII(SRPEntities.ENTITYVENKROLSIII.get(), this.level()), true, false);
            return;
        }
        super.die(cause);
    }
}
