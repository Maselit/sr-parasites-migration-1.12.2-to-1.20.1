package com.dhanantry.scapeandrunparasites.entity.ai.misc;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import java.util.ArrayList;

/**
 * Migracion de EntityParasiteBase a 1.20.1 (Lote 1: estructura + atributos + data params).
 * La logica compleja (onLivingUpdate, combate, NBT, spawn) se migra en lotes posteriores.
 */
public abstract class EntityParasiteBase extends Monster {
    protected double killcount = 0.0;
    public com.dhanantry.scapeandrunparasites.entity.ai.EntityAIVenkrolSummon summonV = null;
    public int countNeraby(int id) { return 1; }
    public void setNearbyNonConted(int id) { }
    public void setNerabyLocked(int id) { }
    public void setNearbyFree(int id) { }
    public boolean onlyPeek = false;
    public double buried = 0.0;
    public double buriedT = 0.0;
    protected boolean canD = true;
    private int waitInt;
    private boolean canWorkTask;
    protected EntityParasiteBase owner;
    protected EntityParasiteBase notOwner;
    public boolean canChangeVariant = false;
    private static final EntityDataAccessor<Byte> SPECIAL = SynchedEntityData.defineId(EntityParasiteBase.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> SELFE = SynchedEntityData.defineId(EntityParasiteBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> SKIN = SynchedEntityData.defineId(EntityParasiteBase.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> COLD_L = SynchedEntityData.defineId(EntityParasiteBase.class, EntityDataSerializers.BOOLEAN);
    protected int srpTicks;
    protected int lastActiveTime;
    protected int timeSinceIgnited;
    protected int fuseTime = 40;
    protected byte canModRender = 0;
    protected int attackCooldown;
    private byte madeRng = (byte) -1;
    private boolean spawnedByColo;
    /**
     * Resistencias aprendidas por tipo de dano (1.12.2: EntityPMalleable.resistanceS/I).
     * En esta migracion las entidades concretas heredan directamente de
     * EntityParasiteBase (la jerarquia original se aplano), por eso el estado vive aqui.
     */
    protected ArrayList<String> resistanceS = new ArrayList<>();
    protected ArrayList<Integer> resistanceI = new ArrayList<>();
    /** True si la entidad nacio de una colonia (1.12.2: EntityPMalleable.colonySpawned). */
    public boolean colonySpawned = false;
    /* Adaptacion (1.12.2 EntityPMalleable): parametros por especie + estado. */
    protected float pointReduction = 0.1f;
    protected int pointCap = 10;
    protected int DamageTypeCap = 5;
    protected double chanceLearn = 0.5;
    protected double chanceLearnFire = 0.0;
    protected float adaptationCap = 1.0f;
    protected int newDamageCooldown = 0;
    protected int onFireA = 0;
    protected byte type = 0;
    protected int damageCap = 1;
    protected float MiniDamage = 0.0f;
    protected float miniCap;
    protected boolean miniCapA = false;
    protected byte phaseCreated;
    protected int oneMindDeathValue = 1;
    protected float foodSteal = 0.001f;
    private byte madeRng2 = (byte) -1;
    private ArrayList<String> inbBlockName = new ArrayList();
    private int inbBlockNumber_dummy;
    private float aniticks;
    private boolean still;
    private int stillTicks;
    private int canBeStored;
    private int dodFatherID = 0;
    public boolean canSpawnSpawn = true;
    protected int valueEvDeath;
    protected int liquidLeap;
    protected float blockH;
    protected int BGheight;
    protected int BGrange;
    protected boolean SkillBGflag;
    protected int attacking;
    protected double targetX;
    protected double targetZ;
    protected float leapMotionY;
    protected double jumpSpeed;
    protected int jumpR;
    protected boolean SkillLeapFlag;
    protected int attacking2;

    public EntityParasiteBase(EntityType<? extends EntityParasiteBase> type, Level level) {
        super(type, level);
        this.canBeStored = 0;
        this.attackCooldown = 0;
        this.canWorkTask = true;
        this.srpTicks = 0;
        this.madeRng = (byte) -1;
        this.foodSteal = 0.001f;
        this.spawnedByColo = false;
        this.SkillBGflag = false;
        this.SkillLeapFlag = false;
        this.canChangeVariant = false;
        this.oneMindDeathValue = 1;
        this.canSpawnSpawn = true;
        this.still = false;
        this.miniCap = SRPConfig.miniminiCap;
    }

    public EntityParasiteBase(Level level) {
        this((EntityType) EntityType.ZOMBIE, level);
    }

    public abstract int getParasiteIDRegister();

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SPECIAL, (byte) 0);
        this.entityData.define(SELFE, -1);
        this.entityData.define(SKIN, (byte) 0);
        this.entityData.define(COLD_L, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes();
    }

    // Getters / setters basicos
    public void setCreatedPhase(byte in) { this.phaseCreated = in; }
    public byte getPhaseCreated() { return this.phaseCreated; }
    public int getSkin() { return this.entityData.get(SKIN); }
    public void setSkin(int texture) { this.entityData.set(SKIN, (byte) texture); }
    public boolean getColdL() { return this.entityData.get(COLD_L); }
    public byte getParasiteStatus() { return this.entityData.get(SPECIAL); }
    public void setPeek(boolean in) { this.onlyPeek = in; }
    public void setBuried() { this.setParasiteStatus(3); this.buried = this.buriedT; }
    public void particleStatus(byte id) { try { this.level().broadcastEntityEvent(this, id); } catch (Exception e) {} }
    public boolean getStillAni() { return this.still; }
    public void setParasiteStatus(int state) { this.entityData.set(SPECIAL, (byte) state); }
    public int getSelfeState() { return this.entityData.get(SELFE); }
    public void setSelfeState(int state) { this.entityData.set(SELFE, state); }
    public int getWait() { return this.waitInt; }
    public void setWait(int in) { this.waitInt = in; }
    public double getKillC() { return this.killcount; }
    public void setKillC(double i) { this.killcount = i; }
    public byte getParasiteType() { return this.type; }
    public int canBeStored() { return this.canBeStored; }
    public boolean shouldWorkTask() { return this.canWorkTask; }
    public void setWorkTask(boolean in) { this.canWorkTask = in; }
    public int getIdleTime() { return this.noActionTime; }
    public int getAttackCooldownAni() { return this.attackCooldown; }
    public void setAttackCooldownAni(int i) { this.attackCooldown = i; }

    // Animation accessors used by the 1.20.1 entity models.
    public float getLeft() { return 0.0f; }
    public float getRight() { return 0.0f; }
    public float getAttackTimer() { return (float) this.attackCooldown; }
    public float getAttackTimerM() { return (float) this.attackCooldown; }
    public float getAttackTimerR() { return (float) this.attackCooldown; }
    public boolean getBack() { return false; }
    public float getBurrowTimer() { return 0.0f; }
    public boolean getBurrowed() { return this.getParasiteStatus() == 3; }
    public boolean getOpen() { return false; }
    public float getHead() { return 0.0f; }
    public boolean getFlyingState() { return false; }
    public float getaaa() { return 0.0f; }
    public int shakingC() { return 0; }
    public net.minecraft.world.entity.Entity getTargetedEntity() { return this.getTarget(); }
    public float getMiniDamage() { return this.MiniDamage; }
    public int getLLeap() { return this.liquidLeap; }
    public void doSpecialSkill(byte id) { /* TODO */ }
    public boolean getFinished(byte id) { return false; }
    public void setFinished(byte id, boolean val) { /* TODO */ }
    public EntityParasiteBase getParasiteFollowing() {
        if (this.owner != null) {
            if (this.owner.isAlive()) {
                return this.owner;
            }
            this.owner = null;
        }
        return null;
    }
    public void setParasiteToFollow(EntityParasiteBase in) { this.owner = in; }
    public boolean canDespawn() { return this.canD; }
    public void cannotDespawn(boolean in) { this.canD = in; }
    public boolean getApplyColonyB() { return this.spawnedByColo; }
    public void setApplyColonyB(boolean in) { this.spawnedByColo = in; }

    // --- Adaptacion / resistencias (port de EntityPMalleable 1.12.2) ---

    /** Resistencia mas comun de la entidad, o null si no tiene / tiene RES_E. */
    public String getMostCommonDamage() {
        if (this.hasEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.RES_E.get())) {
            return null;
        }
        String atm = null;
        int times = 0;
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            if (this.resistanceI.get(i) <= times) continue;
            times = this.resistanceI.get(i);
            atm = this.resistanceS.get(i);
        }
        return atm;
    }

    /** Resta puntos de una resistencia concreta; elimina la entrada si llega a 0. */
    public void removeCommonDamage(String damage, int times) {
        if (damage == null) {
            return;
        }
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            if (!this.resistanceS.get(i).equals(damage)) continue;
            int neww = this.resistanceI.get(i) - times;
            if (neww <= 0) {
                this.resistanceS.remove(i);
                this.resistanceI.remove(i);
                --i;
                continue;
            }
            this.resistanceI.set(i, neww);
        }
    }

    /** Sube un punto todas las resistencias (usado por SRPEffectBase). */
    public void increaseAllResistances() {
        for (int i = 0; i < this.resistanceI.size(); ++i) {
            this.resistanceI.set(i, this.resistanceI.get(i) + 1);
        }
    }

    /** Registra o refuerza una resistencia (1.12.2: EntityPMalleable.addResistance). */
    public void addResistance(String damage) {
        if (damage == null || damage.isEmpty()) {
            return;
        }
        if (this.onFireA > 0 || this.newDamageCooldown > 0) {
            return;
        }
        boolean added = true;
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            if (!this.resistanceS.get(i).equals(damage)) continue;
            int value = this.resistanceI.get(i) + 1;
            this.resistanceI.set(i, value);
            added = false;
            if (value > this.pointCap) {
                break;
            }
            this.particleStatus((byte) 5);
            break;
        }
        if (added) {
            if (this.resistanceS.size() >= this.DamageTypeCap) {
                return;
            }
            this.resistanceS.add(damage);
            this.resistanceI.add(1);
            this.particleStatus((byte) 5);
        }
        this.newDamageCooldown = com.dhanantry.scapeandrunparasites.util.config.SRPConfig.adaptationNewDamageCooldon;
    }

    /** Suma {@code points} puntos a una resistencia (herencia de colonia). */
    public void addResistance(String damage, int points) {
        if (damage == null || damage.isEmpty() || points <= 0) {
            return;
        }
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            if (!this.resistanceS.get(i).equals(damage)) continue;
            this.resistanceI.set(i, Math.min(this.resistanceI.get(i) + points, this.pointCap));
            return;
        }
        if (this.resistanceS.size() < this.DamageTypeCap) {
            this.resistanceS.add(damage);
            this.resistanceI.add(Math.min(points, this.pointCap));
        }
    }

    /**
     * Port de EntityPMalleable.hasResistance: devuelve los puntos de resistencia
     * efectivos para ese tipo de dano (aprende con probabilidad chanceLearn) y
     * marca la entidad como adaptada para las particulas/sonidos.
     */
    public int hasResistance(String damage, byte type) {
        if (damage == null || damage.isEmpty()) {
            return 0;
        }
        if (this.hasEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.RES_E.get()) || this.isDeadOrDying()) {
            return 0;
        }
        if (this.DamageTypeCap <= 0) {
            return 0;
        }
        if (this.getRandom().nextDouble() < this.getChanceLearn()) {
            this.addResistance(damage);
        }
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            if (!this.resistanceS.get(i).equals(damage)) continue;
            int value = this.resistanceI.get(i);
            this.madeRng2 = (byte) (value <= this.pointCap ? 1 : 2);
            return Math.min(value, this.pointCap);
        }
        return 0;
    }

    /** Probabilidad de aprender, con bonus por dimension (SRPConfig.adaptationDimStrong). */
    private double getChanceLearn() {
        double bonus = 0.0;
        if (com.dhanantry.scapeandrunparasites.util.config.SRPConfig.adaptationDimStrong.length > 0) {
            int dim = com.dhanantry.scapeandrunparasites.world.SRPSaveData.dimensionId(this.level());
            String[] here;
            for (int i = 0; i < com.dhanantry.scapeandrunparasites.util.config.SRPConfig.adaptationDimStrong.length; ++i) {
                here = com.dhanantry.scapeandrunparasites.util.config.SRPConfig.adaptationDimStrong[i].split(";");
                if (here.length < 2) continue;
                try {
                    if (Integer.parseInt(here[0]) != dim) continue;
                    bonus = Double.parseDouble(here[1]);
                } catch (NumberFormatException ignored) {
                    continue;
                }
                break;
            }
        }
        return this.chanceLearn + this.chanceLearn * bonus;
    }

    /** Elimina {@code value} puntos de todas las resistencias (1.12.2: removeAllResistance). */
    public void removeAllResistance(int value) {
        for (int i = 0; i < this.resistanceI.size(); ++i) {
            int remaining = this.resistanceI.get(i) - value;
            if (remaining <= 0) {
                this.resistanceI.remove(i);
                this.resistanceS.remove(i);
                --i;
                continue;
            }
            this.resistanceI.set(i, remaining);
        }
    }

    public ArrayList<String> getResistanceS() { return this.resistanceS; }
    public ArrayList<Integer> getResistanceI() { return this.resistanceI; }

    /** Rooter (Leem) al que se redirige el dano PIVOT (1.12.2: SetRooter). */
    public void setRooter(EntityParasiteBase rooter) { this.notOwner = rooter; }
    public EntityParasiteBase getRooter() { return this.notOwner; }

    // Stubs para logica compleja (se migran en lotes posteriores)
    @Override
    public void tick() {
        super.tick();
        if (this.newDamageCooldown > 0) {
            --this.newDamageCooldown;
        }
        if (this.onFireA > 0) {
            --this.onFireA;
        }
    }
    public void onLivingUpdate() {
        ++this.srpTicks;
        if (this.isNoAi()) {
            return;
        }
        if (this.getWait() > 0) {
            int j1 = this.getWait() - 1;
            if (j1 == 0) {
                this.setParasiteStatus(0);
            }
            this.setWait(j1);
        } else {
            super.aiStep();
        }
        if (!this.level().isClientSide) {
            byte k = this.getParasiteStatus();
            if (this.getAttackCooldownAni() != 0 || k == 1 || k == 2) {
                if (this.getAttackCooldownAni() != 0) {
                    int i = this.getAttackCooldownAni() - 1;
                    this.setAttackCooldownAni(i);
                }
                if (k == 1 || k == 2) {
                    net.minecraft.world.entity.LivingEntity target = this.getTarget();
                    if (target != null) {
                        if (!target.isAlive()) {
                            this.setTarget(null);
                            this.setParasiteStatus(0);
                        }
                    } else {
                        this.setParasiteStatus(0);
                        this.setTarget(null);
                    }
                }
            }
            if (this.srpTicks % 15 == 0 && this.level().getBlockState(this.blockPosition()).getBlock() instanceof net.minecraft.world.level.block.LiquidBlock && this.getTarget() != null) {
                ++this.liquidLeap;
                if (this.liquidLeap > 4) {
                    this.liquidLeap = 4;
                }
            }
            if (this.srpTicks > 20) {
                this.srpTicks = 0;
                if (!this.inbBlockName.isEmpty() && this.getRandom().nextInt(50) == 0) {
                    this.spawnCyst();
                }
                net.minecraft.world.entity.LivingEntity atkTarget = this.getTarget();
                if (atkTarget instanceof net.minecraft.world.entity.player.Player) {
                    this.fearPlayer(atkTarget);
                }
                if (SRPConfigSystems.useEvolution && this.killcount >= 0.0) {
                    switch (this.phaseCreated) {
                        case 1: this.killcount += SRPConfigSystems.phaseKillCountPlusOne; break;
                        case 2: this.killcount += SRPConfigSystems.phaseKillCountPlusTwo; break;
                        case 3: this.killcount += SRPConfigSystems.phaseKillCountPlusThree; break;
                        case 4: this.killcount += SRPConfigSystems.phaseKillCountPlusFour; break;
                        case 5: this.killcount += SRPConfigSystems.phaseKillCountPlusFive; break;
                        case 6: this.killcount += SRPConfigSystems.phaseKillCountPlusSix; break;
                        case 7: this.killcount += SRPConfigSystems.phaseKillCountPlusSeven; break;
                        case 8: this.killcount += SRPConfigSystems.phaseKillCountPlusEight; break;
                        default: break;
                    }
                } else if (this.level().getDifficulty() == net.minecraft.world.Difficulty.HARD && this.killcount >= 0.0) {
                    this.killcount += SRPConfig.killcountplus;
                }
                this.placeNidus();
            }
            if (this.liquidLeap >= 1) {
                double h = 0.1;
                double str = 0.5;
                this.getNavigation().stop();
                net.minecraft.world.entity.LivingEntity entitylivingbase = this.getTarget();
                if (entitylivingbase != null) {
                    net.minecraft.world.level.block.state.BlockState bl = this.level().getBlockState(this.blockPosition());
                    if (!bl.isAir()) {
                        h = 0.3;
                        str = 1.0;
                    }
                    --this.liquidLeap;
                    double dd0 = entitylivingbase.getX() - this.getX();
                    double dd1 = entitylivingbase.getZ() - this.getZ();
                    float f = (float) Math.sqrt(dd0 * dd0 + dd1 * dd1);
                    this.setDeltaMovement(this.getDeltaMovement().x + dd0 / (double) f * str * 0.8 + this.getDeltaMovement().x * 0.2,
                            h,
                            this.getDeltaMovement().z + dd1 / (double) f * str * 0.8 + this.getDeltaMovement().z * 0.2);
                    this.getLookControl().setLookAt(entitylivingbase.getX(), entitylivingbase.getY() + (double) entitylivingbase.getEyeHeight(), entitylivingbase.getZ(), 10.0f, 40.0f);
                }
            }
        } else if (this.srpTicks > 20) {
            this.srpTicks = 0;
        }
        if (this.getX() == this.xOld && this.getZ() == this.zOld) {
            ++this.stillTicks;
        } else {
            this.canBeStored = 55;
            this.stillTicks = 0;
            this.still = false;
        }
        if (this.stillTicks > 25) {
            this.still = true;
        }
        this.aniticks = this.still ? (this.aniticks += 0.0012f) : 0.0f;
        if (this.canBeStored > 0) {
            --this.canBeStored;
        }
    }
    protected void fearPlayer(net.minecraft.world.entity.LivingEntity player) { /* stub: vacio en original */ }
    protected void placeNidus() {
        if (SRPConfigSystems.useEvolution && this.phaseCreated <= 0) {
            return;
        }
        if (this.getRandom().nextInt(350) != 0 || this.type < 11) {
            return;
        }
        if (this.killcount < 10.0) {
            return;
        }
        net.minecraft.world.phys.AABB axisalignedbb = new net.minecraft.world.phys.AABB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0, this.getY() + 1.0, this.getZ() + 1.0).inflate(SRPConfig.nexussivFollow);
        java.util.List<com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase> moblist = this.level().getEntitiesOfClass(com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase.class, axisalignedbb);
        int collec = 0;
        for (com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase mob : moblist) {
            int idP = mob.getParasiteIDRegister();
            if (idP == 73 || idP == 77 || idP == 78 || idP == 79) {
                return;
            }
            collec = (int) ((double) collec + mob.getKillC());
        }
        if (collec < SRPConfig.reinforcerNidusStart) {
            return;
        }
        double d0 = (float) this.getX() + this.getRandom().nextFloat();
        double d1 = (float) this.getY() + this.getRandom().nextFloat();
        double d2 = (float) this.getZ() + this.getRandom().nextFloat();
        double d3 = d0 - this.getX();
        double d4 = d1 - this.getY();
        double d5 = d2 - this.getZ();
        double d6 = Math.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
        d3 /= d6;
        d4 /= d6;
        d5 /= d6;
        double d7 = 0.5 / (d6 / 4.0 + 0.1);
        d4 = d4 * d7 * 2.0;
        // EntityGore spawn (TODO: migrar EntityGore logic)
        // com.dhanantry...EntityGore bomb = new ...; ... spawn
    }

    protected void updateAITasks() {
        if (this.getWait() > 0) {
            int j1 = this.getWait() - 1;
            if (j1 == 0) {
                this.setParasiteStatus(0);
            }
            this.setWait(j1);
        }
    }
    public void skillBreakBlocks() { /* TODO */ }

    @Override
    public boolean isAffectedByPotions() { return true; }

    public boolean isPotionApplicable(net.minecraft.world.effect.MobEffectInstance potioneffectIn) {
        net.minecraft.world.effect.MobEffect potion = potioneffectIn.getEffect();
        if (potion == net.minecraft.world.effect.MobEffects.POISON || potion == com.dhanantry.scapeandrunparasites.init.SRPPotions.COTH_E.get() || potion == com.dhanantry.scapeandrunparasites.init.SRPPotions.VIRA_E.get() || potion == com.dhanantry.scapeandrunparasites.init.SRPPotions.CORRO_E.get() || potion == com.dhanantry.scapeandrunparasites.init.SRPPotions.DLER_E.get()) {
            return false;
        }
        return super.isAffectedByPotions();
    }

    public void applyBonuses(int colony, int node, byte phase) {
        if (this.spawnedByColo) {
            return;
        }
        this.phaseCreated = phase;
        this.setColonyBonus(colony);
        this.setNodeBonus(node);
        this.spawnedByColo = true;
    }

    protected void setColonyBonus(int totalColonyPoints) {
        if (totalColonyPoints == 0) {
            return;
        }
        double bonus = (double) totalColonyPoints / SRPConfigWorld.colonyExtraHealthPoint * SRPConfigWorld.colonyExtraHealthValue;
        double currentV = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).getBaseValue();
        this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(currentV + currentV * bonus);
        this.setHealth((float) this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).getBaseValue());
        bonus = (double) totalColonyPoints / SRPConfigWorld.colonyExtraArmorPoint * SRPConfigWorld.colonyExtraArmorValue;
        currentV = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).getBaseValue();
        this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(currentV + currentV * bonus);
        bonus = (double) totalColonyPoints / SRPConfigWorld.colonyExtraDamagePoint * SRPConfigWorld.colonyExtraDamageValue;
        currentV = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getBaseValue();
        this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).setBaseValue(currentV + currentV * bonus);
        bonus = (double) totalColonyPoints / SRPConfigWorld.colonyExtraKDResPoint * SRPConfigWorld.colonyExtraKDResValue;
        currentV = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).getBaseValue();
        this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(currentV + currentV * bonus);
        bonus = (double) totalColonyPoints / SRPConfigWorld.colonyDamageCapPoint * SRPConfigWorld.colonyDamageCapValue;
        this.damageCap = (int) ((double) this.damageCap + (double) this.damageCap * bonus);
    }

    protected void setNodeBonus(int totalPoints) {
        if (totalPoints == 0) {
            return;
        }
        for (String i : SRPConfigWorld.potionEffectForNodes) {
            String[] here = i.split(";");
            int level = Integer.parseInt(here[0]);
            if (totalPoints < level) continue;
            int amp = Integer.parseInt(here[2]);
            net.minecraft.world.effect.MobEffect potion = net.minecraft.world.effect.MobEffect.byId(Integer.parseInt(here[1]));
            if (potion == null) continue;
            this.addEffect(new net.minecraft.world.effect.MobEffectInstance(potion, 7777, amp));
        }
    }

    public boolean getCanSpawnHere() {
        if (SRPConfigSystems.useEvolution) {
            net.minecraft.world.level.block.state.BlockState iblockstate = this.level().getBlockState(this.blockPosition().below());
            return iblockstate.canOcclude() && this.level().getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && SRPConfig.spawnDays <= (int) this.level().getGameTime();
        }
        net.minecraft.world.level.block.state.BlockState iblockstate = this.level().getBlockState(this.blockPosition().below());
        return iblockstate.canOcclude() && this.level().getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && SRPConfig.spawnDays <= (int) this.level().getGameTime();
    }

    protected boolean isValidLightLevelOne() {
        net.minecraft.core.BlockPos blockpos = net.minecraft.core.BlockPos.containing(this.getX(), this.getBoundingBox().minY, this.getZ());
        int i = this.level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, blockpos);
        return i <= this.getRandom().nextInt(8);
    }

    protected boolean isValidLightLevelTwo() {
        net.minecraft.core.BlockPos blockpos = net.minecraft.core.BlockPos.containing(this.getX(), this.getBoundingBox().minY, this.getZ());
        int light = this.level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, blockpos);
        if (light > this.getRandom().nextInt(1000) || light > 7) {
            return false;
        }
        return this.getRandom().nextInt(8) == 0;
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("srpTicks", this.srpTicks);
        tag.putInt("phaseCreated", this.phaseCreated);
        tag.putDouble("killcount", this.killcount);
        tag.putByte("type", this.type);
        tag.putInt("damageCap", this.damageCap);
        tag.putBoolean("paracolony", this.colonySpawned);
        net.minecraft.nbt.ListTag resS = new net.minecraft.nbt.ListTag();
        net.minecraft.nbt.ListTag resI = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag();
            t.putString("resistance" + i, this.resistanceS.get(i));
            resS.add(t);
            net.minecraft.nbt.CompoundTag u = new net.minecraft.nbt.CompoundTag();
            u.putInt("resistance" + i, this.resistanceI.get(i));
            resI.add(u);
        }
        tag.put("sprresistances", resS);
        tag.put("sprresistancei", resI);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("srpTicks")) this.srpTicks = tag.getInt("srpTicks");
        if (tag.contains("phaseCreated")) this.phaseCreated = (byte) tag.getInt("phaseCreated");
        if (tag.contains("killcount")) this.killcount = tag.getDouble("killcount");
        if (tag.contains("type")) this.type = tag.getByte("type");
        if (tag.contains("damageCap")) this.damageCap = tag.getInt("damageCap");
        if (tag.contains("paracolony")) this.colonySpawned = tag.getBoolean("paracolony");
        if (tag.contains("sprresistances")) {
            net.minecraft.nbt.ListTag resS = tag.getList("sprresistances", net.minecraft.nbt.Tag.TAG_COMPOUND);
            net.minecraft.nbt.ListTag resI = tag.getList("sprresistancei", net.minecraft.nbt.Tag.TAG_COMPOUND);
            if (resS.size() == resI.size()) {
                this.resistanceS.clear();
                this.resistanceI.clear();
                for (int i = 0; i < resS.size(); ++i) {
                    this.resistanceS.add(resS.getCompound(i).getString("resistance" + i));
                    this.resistanceI.add(resI.getCompound(i).getInt("resistance" + i));
                }
            }
        }
    }

    protected void storeBefDes() { /* TODO */ }
    public double getMountedYOffset() { return this.getBbHeight() * 0.5; }
    public float getEyeHeight(net.minecraft.world.entity.Pose pose) { return 0.8f; }
    public boolean isPushedByFluid() { return true; }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(
            net.minecraft.world.level.ServerLevelAccessor levelAccessor,
            net.minecraft.world.DifficultyInstance difficulty,
            net.minecraft.world.entity.MobSpawnType reason,
            @javax.annotation.Nullable net.minecraft.world.entity.SpawnGroupData spawnData,
            @javax.annotation.Nullable net.minecraft.nbt.CompoundTag dataTag) {
        net.minecraft.world.entity.SpawnGroupData data =
                super.finalizeSpawn(levelAccessor, difficulty, reason, spawnData, dataTag);
        // Herencia de adaptacion: los parasitos que nacen dentro de una colonia
        // arrancan con las resistencias globales aprendidas por esa colonia.
        if (!this.level().isClientSide
                && com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld.coloniesActivated
                && com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld.numberofColonies(this.level()) > 0
                && com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld.rangeOfColony(this.level(), this.blockPosition(), true) != null) {
            this.colonySpawned = true;
            com.dhanantry.scapeandrunparasites.world.SRPWorldData worldData =
                    com.dhanantry.scapeandrunparasites.world.SRPWorldData.get(this.level());
            java.util.ArrayList<String> types = worldData.getAdaptationS();
            java.util.ArrayList<Integer> points = worldData.getAdaptationI();
            int inherited = Math.min(types.size(), points.size());
            for (int i = 0; i < inherited; ++i) {
                this.addResistance(types.get(i), points.get(i));
            }
        }
        return data;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (this.level().isClientSide) {
            return false;
        }
        this.canBeStored = 55;
        if (this.madeRng == -1) {
            this.madeRng = (byte) this.getRandom().nextInt(2);
            if (this.madeRng == 0) {
                this.level().broadcastEntityEvent(this, (byte) 40);
            }
        }
        if (source == this.damageSources().fellOutOfWorld()) {
            return super.hurt(source, amount);
        }
        if (source == this.damageSources().inWall()) {
            this.skillBreakBlocks();
        }
        net.minecraft.world.entity.LivingEntity attacker = source.getEntity() instanceof net.minecraft.world.entity.LivingEntity ? (net.minecraft.world.entity.LivingEntity) source.getEntity() : null;
        if (attacker != null && attacker.getMainHandItem().getItem() instanceof com.dhanantry.scapeandrunparasites.item.tool.WeaponToolMeleeBase) {
            super.hurt(source, amount);
        }
        if (source == this.damageSources().inFire() || source == this.damageSources().onFire()) {
            if (this.getRandom().nextDouble() < this.chanceLearnFire) {
                this.onFireA = SRPConfig.fireTickWindow;
            }
            if (!this.isInvulnerableTo(source)) {
                if (this.getRandom().nextInt(5) == 0 && !this.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)) {
                    this.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.dhanantry.scapeandrunparasites.init.SRPPotions.RAGE_E.get(), 200, 1));
                }
                super.hurt(source, this.getSkin() == 120 ? amount * (SRPConfig.firemultyplier - SRPConfig.firemultyplier / 2.0f) : amount * SRPConfig.firemultyplier);
            } else {
                return false;
            }
        }
        if (this.notOwner != null) {
            if (this.notOwner.isAlive()) {
                if (this.hasEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.PIVOT_E.get())) {
                    net.minecraft.world.effect.MobEffectInstance pe = this.getEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.PIVOT_E.get());
                    this.notOwner.hurt(source, amount * (float) (pe.getAmplifier() + 1) * SRPConfigSystems.pivotDamageRHost);
                    return super.hurt(source, amount * SRPConfigSystems.pivotDamageRNotHost);
                }
                this.removeEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.PIVOT_E.get());
                this.notOwner = null;
            } else {
                this.notOwner = null;
            }
        }
        boolean flagWeak = SRPConfig.parasiteWeakToMobs.length > 0 || SRPConfig.parasiteWeakToItems.length > 0 || SRPConfig.parasiteWeakToElse.length > 0;
        boolean flagCap = this.damageCap > 1;
        String damageName = "";
        int naniDesu = 0;
        if (source.getEntity() instanceof net.minecraft.world.entity.player.Player) {
            damageName = attacker != null ? attacker.getMainHandItem().getItem().toString() : "";
            naniDesu = 1;
        } else if (source.getEntity() instanceof net.minecraft.world.entity.LivingEntity) {
            damageName = source.getEntity() != null ? source.getEntity().getType().toString() : "";
            naniDesu = 2;
        } else {
            damageName = source.getMsgId();
            naniDesu = 3;
        }
        // 1.12.2 EntityPMalleable.hasResistance: aprende (chanceLearn) y devuelve
        // los puntos de resistencia del tipo de dano recibido.
        float resistancePoints = 0.0f;
        if (!damageName.isEmpty()) {
            resistancePoints = this.hasResistance(damageName, (byte) naniDesu);
        }
        if (flagWeak) {
            switch (naniDesu) {
                case 1:
                    for (int i = 0; i < SRPConfig.parasiteWeakToItems.length; ++i) {
                        String[] here;
                        if (SRPConfig.parasiteWeakToItems[i] == null || !(here = SRPConfig.parasiteWeakToItems[i].split(";"))[0].equals(damageName)) continue;
                        amount *= Float.parseFloat(here[1]);
                    }
                    break;
                case 2:
                    for (int i = 0; i < SRPConfig.parasiteWeakToMobs.length; ++i) {
                        String[] here;
                        if (SRPConfig.parasiteWeakToMobs[i] == null || !(here = SRPConfig.parasiteWeakToMobs[i].split(";"))[0].equals(damageName)) continue;
                        amount *= Float.parseFloat(here[1]);
                    }
                    break;
                case 3:
                    for (int i = 0; i < SRPConfig.parasiteWeakToElse.length; ++i) {
                        String[] here;
                        if (SRPConfig.parasiteWeakToElse[i] == null || !(here = SRPConfig.parasiteWeakToElse[i].split(";"))[0].equals(damageName)) continue;
                        amount *= Float.parseFloat(here[1]);
                    }
                    break;
            }
        }
        if (resistancePoints > 0.0f) {
            float adaptationBonus = resistancePoints * this.pointReduction * amount;
            amount = Math.max(amount - adaptationBonus * this.adaptationCap, 0.0f);
            if (adaptationBonus != 0.0f && amount != 0.0f) {
                this.particleStatus((byte) 9);
            }
        }
        if (flagCap) {
            switch (naniDesu) {
                case 1:
                    if (ParasiteEventEntity.checkName(damageName, SRPConfig.damageCapBlackListItem, SRPConfig.damageCapBlackListWhite)) {
                        return super.hurt(source, amount);
                    }
                    break;
                case 2:
                    if (ParasiteEventEntity.checkName(damageName, SRPConfig.damageCapBlackListMob, SRPConfig.damageCapBlackListWhite)) {
                        return super.hurt(source, amount);
                    }
                    break;
                case 3:
                    if (ParasiteEventEntity.checkName(damageName, SRPConfig.damageCapBlackListElse, SRPConfig.damageCapBlackListWhite)) {
                        return super.hurt(source, amount);
                    }
                    break;
            }
            float damage = this.getMaxHealth() / (float) this.damageCap + this.getMaxHealth() % (float) this.damageCap * 0.5f;
            if (amount >= damage) {
                if (!this.hasEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.RAGE_E.get())) {
                    this.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.dhanantry.scapeandrunparasites.init.SRPPotions.RAGE_E.get(), 200, 1));
                }
            }
            return super.hurt(source, Math.min(amount, damage));
        }
        if (SRPConfigSystems.useOneMind && attacker != null && this.getTarget() == attacker) {
            ParasiteEventEntity.alertOthers(this, attacker, this.level(), 3);
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        if (this.level().isClientSide) {
            return false;
        }
        this.canBeStored = 55;
        boolean green = target instanceof net.minecraft.world.entity.LivingEntity;
        if (green) {
            this.attackEntityAsMobMinimum((net.minecraft.world.entity.LivingEntity) target);
        }
        boolean flag = super.doHurtTarget(target);
        if (flag) {
            if (this.getSkin() == 120) {
                net.minecraft.world.entity.LivingEntity le = (net.minecraft.world.entity.LivingEntity) target;
                le.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            }
            if (green) {
                this.setAttackCooldownAni(100);
                if (SRPConfigSystems.useOneMind) {
                    ParasiteEventEntity.alertOthers(this, (net.minecraft.world.entity.LivingEntity) target, this.level(), 3);
                }
            }
        }
        return flag;
    }

    public boolean attackEntityAsMobMinimum(net.minecraft.world.entity.LivingEntity target) {
        if (this.MiniDamage == 0.0f) {
            return false;
        }
        float f1 = target.getHealth();
        if (f1 <= 0.0f) {
            return false;
        }
        if (target instanceof net.minecraft.world.entity.player.Player) {
            net.minecraft.world.entity.player.Player player = (net.minecraft.world.entity.player.Player) target;
            if (player.isCreative()) {
                return false;
            }
            player.causeFoodExhaustion(this.foodSteal);
        }
        net.minecraft.world.damagesource.DamageSource s = this.damageSources().mobAttack(this);
        float damage = this.MiniDamage;
        if (target.hasEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.VIRA_E.get())) {
            net.minecraft.world.effect.MobEffectInstance vira = target.getEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.VIRA_E.get());
            damage = this.MiniDamage * (float) (vira.getAmplifier() + 1);
        }
        damage += this.MiniDamage;
        try {
            // combat tracker API differs in 1.20.1; skip
        } catch (Exception ignored) { }
        if (target.getAbsorptionAmount() > 0.0f) {
            target.setHealth(f1 - damage / 2.0f);
            target.setAbsorptionAmount(target.getAbsorptionAmount() - damage / 2.0f);
        } else {
            target.setHealth(f1 - damage);
        }
        this.level().broadcastEntityEvent(target, (byte) 2);
        if (target.getHealth() <= 0.0f) {
            target.die(s);
            this.killcount += 1.0;
        }
        return true;
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource cause) {
        super.die(cause);
        if (!this.level().isClientSide) {
            this.spawnCyst();
            ParasiteEventEntity.spawnBeckon(this.level(), cause, this);
            ParasiteEventEntity.leaveScent(this.level(), cause, this);
            // 1.12.2: EntityPMalleable.onDeath -> checkColony. En esta migracion las
            // entidades concretas heredan de EntityParasiteBase, asi que se engancha aqui.
            ParasiteEventEntity.checkColony(this.level(), cause, this);
            if (SRPConfigSystems.useEvolution && !this.hasEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.DEBAR_E.get())) {
                com.dhanantry.scapeandrunparasites.world.SRPSaveData.get(this.level()).setTotalKills(this.level().dimension().location().hashCode(), -this.valueEvDeath, true, this.level(), false);
            }
            if (cause.getEntity() instanceof net.minecraft.world.entity.player.Player) {
                this.checkWeapon((net.minecraft.world.entity.player.Player) cause.getEntity());
            }
        }
    }

    private void checkWeapon(net.minecraft.world.entity.player.Player playerIn) {
        if (!SRPConfigSystems.useScent) {
            return;
        }
        net.minecraft.world.item.ItemStack ga = playerIn.getMainHandItem();
        if ((ga.getItem() instanceof com.dhanantry.scapeandrunparasites.item.tool.WeaponToolMeleeBase || ga.getItem() instanceof com.dhanantry.scapeandrunparasites.item.tool.WeaponToolRangeBase) && this.getRandom().nextInt(10) == 0) {
            playerIn.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.dhanantry.scapeandrunparasites.init.SRPPotions.PREY_E.get(), 600, 0));
        }
    }

    public void onKillEntity(net.minecraft.world.entity.LivingEntity entityLivingIn) {
        if (this.level().isClientSide) {
            return;
        }
        if (this.killcount >= 0.0) {
            if (this.getSkin() != 120) {
                this.killcount += 1.0;
            } else if (this.getRandom().nextInt(3) == 0) {
                this.killcount += 1.0;
            }
        }
        if (SRPConfigSystems.useEvolution) {
            if (this.hasEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.PIVOT_E.get())) {
                net.minecraft.world.effect.MobEffectInstance amp = this.getEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.PIVOT_E.get());
                com.dhanantry.scapeandrunparasites.world.SRPSaveData.get(this.level()).setTotalKills(this.level().dimension().location().hashCode(), SRPConfigSystems.valueKill * (SRPConfigSystems.pivotPointMultiplier * (amp.getAmplifier() + 1)), true, this.level(), true);
            } else {
                com.dhanantry.scapeandrunparasites.world.SRPSaveData.get(this.level()).setTotalKills(this.level().dimension().location().hashCode(), SRPConfigSystems.valueKill, true, this.level(), true);
            }
        }
        if (entityLivingIn.hasEffect(com.dhanantry.scapeandrunparasites.init.SRPPotions.COTH_E.get()) && this.getRandom().nextDouble() < (double) SRPConfigSystems.cothConvert) {
            ParasiteEventEntity.convertEntity(entityLivingIn, entityLivingIn.getPersistentData(), true, SRPConfigSystems.COTHVictimParasite);
        }
        this.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 80, 0));
        this.setWait(10);
    }
    protected void spawnCyst() { /* TODO */ }
    protected void spawnGore() { /* TODO */ }
    protected void selfExplode() {
        if (this.level().isClientSide) {
            // spawnEffectsGore (TODO)
        }
        if (!this.level().isClientSide) {
            // spawnGore (TODO)
            this.playSound(com.dhanantry.scapeandrunparasites.init.SRPSounds.MOBEXPLOTION.get(), 1.0f, 1.0f);
            // EntityToxicCloud spawn (TODO: migrar EntityToxicCloud)
            this.discard();
        }
    }
    protected void dyingBurst(boolean fromDeath, int value) {
        this.timeSinceIgnited += value;
        if (this.timeSinceIgnited >= this.fuseTime) {
            this.timeSinceIgnited = this.fuseTime;
            this.selfExplode();
        }
    }
    public void OnDeathHelper() { /* TODO: XP drop */ }
    protected void onDeathUpdate() { /* TODO */ }
    public boolean canAttackClass(Class<? extends net.minecraft.world.entity.LivingEntity> cls) {
        if (cls == net.minecraft.world.entity.player.Player.class) {
            return true;
        }
        return !SRPConfig.mobAttackingFull;
    }
    protected boolean processInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        if (!this.level().isClientSide) {
            net.minecraft.world.item.ItemStack wea = player.getMainHandItem();
            if (wea.getItem() == com.dhanantry.scapeandrunparasites.init.SRPItems.itemEvolve.get()) {
                this.killcount += 1.0E9;
            } else if (wea.getItem() == com.dhanantry.scapeandrunparasites.init.SRPItems.itemDevolve.get()) {
                this.canChangeVariant = true;
                this.die(this.damageSources().generic());
                this.discard();
            } else if (wea.getItem() == com.dhanantry.scapeandrunparasites.init.SRPItems.itemVariant.get()) {
                this.canChangeVariant = true;
                this.canChangeVariant = false;
            }
        }
        return false;
    }
    protected boolean applyColdBiome() { return false; }
    public boolean isCreatureType(net.minecraft.world.entity.MobCategory type, boolean forSpawnCount) {
        if (forSpawnCount) {
            return false;
        }
        return type == net.minecraft.world.entity.MobCategory.MONSTER;
    }
    // fall, getMountedYOffset, getEyeHeight already defined above (Lote 5)
}


