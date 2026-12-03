package com.dhanantry.scapeandrunparasites.entity.monster;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPEntities;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Port 1.20.1 de EntityBiomass (1.12.2): masa que crece y al explotar convoca
 * al parasito configurado en {@link #parasite}.
 *
 * La entidad no se mueve por si misma: se le da una velocidad inicial con
 * {@link #setMotion(double, double, double, double, double)} y explota cuando
 * la mecha llega a cero. El padre (Venkrol / Dispatcher) paga los puntos de
 * invocacion mediante {@link EntityCanSummon}.
 */
public class EntityBiomass extends EntityParasiteBase {
    private static final EntityDataAccessor<Float> STAGE =
            SynchedEntityData.defineId(EntityBiomass.class, EntityDataSerializers.FLOAT);

    private int fuse = 777;
    private EntityParasiteBase entityin;
    private LivingEntity target;
    private String parasite;
    private int point;
    private boolean payfather;
    private float currentWidth = 0.98f;
    private float currentHeight = 0.98f;
    private float capWidth = 0.98f;
    private float capHeight = 0.98f;
    private float growWidth;
    private float growHeight;

    public EntityBiomass(EntityType<? extends EntityBiomass> type, Level level) {
        super(type, level);
        // La 1.12 quitaba las tareas de wander/follow. En 1.20.1 el equivalente
        // mas cercano es vaciar el goal selector (la masa no debe pasearse).
        this.goalSelector.removeAllGoals(goal -> true);
        this.fuse = 777;
        this.type = (byte) 100;
        this.setHealth(this.getMaxHealth());
    }

    /** Constructor usado por el codigo de invocacion (equivalente a new EntityBiomass(world, father, stage, target, payfather)). */
    public EntityBiomass(Level level, EntityParasiteBase father, int stage, LivingEntity target, boolean payfather) {
        this(SRPEntities.ENTITYBIOMASS.get(), level);
        this.entityin = father;
        this.setStage(stage);
        this.target = target;
        this.payfather = payfather;
    }

    /** Constructor de conveniencia (stage 1, paga al padre). */
    public EntityBiomass(Level level, EntityParasiteBase father, LivingEntity target) {
        this(level, father, 1, target, true);
    }

    public EntityBiomass(Level level, double x, double y, double z) {
        this(SRPEntities.ENTITYBIOMASS.get(), level);
        this.moveTo(x, y, z, this.getYRot(), this.getXRot());
        float f = (float) (this.getRandom().nextDouble() * (Math.PI * 2));
        this.setDeltaMovement(-Math.sin(f) * 0.02f, 0.2f, -Math.cos(f) * 0.02f);
        this.setFuse(80);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 15.0)
                .add(Attributes.ARMOR, 0.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.ATTACK_DAMAGE, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 0.0);
    }

    @Override
    public int getParasiteIDRegister() {
        return 205;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STAGE, 0.0f);
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource source) {
        if (distance >= 18.0f) {
            return super.causeFallDamage(distance, damageMultiplier, source);
        }
        return false;
    }

    // EntityParasiteBase.tick() no llama onLivingUpdate, asi que lo enlazamos
    // aqui para reproducir el ciclo de vida de 1.12.2 (onLivingUpdate cada tick).
    @Override
    public void tick() {
        super.tick();
        this.onLivingUpdate();
    }

    public void onLivingUpdate() {
        if (!this.level().isClientSide) {
            if (!this.isAlive()) {
                return;
            }
            if (this.getHealth() < this.getMaxHealth()) {
                this.setHealth(this.getHealth() + 0.1f);
            }
        }

        // TODO visual: particulas BIOMASS por stage (el helper spawnParticles
        // del original aun no existe en la base migrada).

        if (!this.level().isClientSide && this.tickCount % 10 == 0) {
            this.applyCOTH(2);
        }

        if (this.onGround()) {
            --this.fuse;
        }
        if (this.tickCount >= 200) {
            --this.fuse;
        }
        if (this.fuse <= 0) {
            this.particleStatus((byte) 7);
            this.discard();
            if (!this.level().isClientSide) {
                this.explode();
                this.level().broadcastEntityEvent(this, (byte) 18);
            }
        } else if (this.onGround()) {
            switch ((int) this.getStage()) {
                case 1:
                    this.growWidth += 0.005f;
                    this.growHeight += 0.006f;
                    this.level().broadcastEntityEvent(this, (byte) 11);
                    break;
                case 2:
                    this.growWidth += 0.007f;
                    this.growHeight += 0.009f;
                    this.level().broadcastEntityEvent(this, (byte) 12);
                    break;
                case 3:
                    this.growWidth += 0.015f;
                    this.growHeight += 0.02f;
                    this.level().broadcastEntityEvent(this, (byte) 13);
                    break;
                case 4:
                    this.growWidth += 0.007f;
                    this.growHeight += 0.009f;
                    this.level().broadcastEntityEvent(this, (byte) 15);
                    break;
                case 5:
                    this.growWidth += 0.005f;
                    this.growHeight += 0.006f;
                    this.level().broadcastEntityEvent(this, (byte) 16);
                    break;
                case 6:
                    this.growWidth += 0.007f;
                    this.growHeight += 0.009f;
                    this.level().broadcastEntityEvent(this, (byte) 17);
                    break;
                default:
                    break;
            }
        }
    }

    public void applyCOTH(int r) {
        AABB area = this.getBoundingBox().inflate(r);
        for (LivingEntity mob : this.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (mob == this || mob instanceof EntityParasiteBase) {
                continue;
            }
            mob.addEffect(new MobEffectInstance(SRPPotions.COTH_E.get(), 200, 1, false, false));
        }
    }

    private boolean explode() {
        this.applyCOTH(2);
        this.playSound(SRPSounds.FLESH_PRIMITIVE.get(), 1.0f, 1.0f);
        if (this.fuse == 777) {
            return false;
        }
        if (this.entityin == null) {
            return this.explode2();
        }

        LivingEntity entityout = this.createParasite();
        if (entityout == null) {
            return false;
        }
        this.prepareSpawned(entityout, this.entityin.getYRot(), this.entityin.getXRot());
        this.level().addFreshEntity(entityout);
        if (this.target != null && entityout instanceof Mob mob) {
            mob.setTarget(this.target);
        }
        if (this.payfather && this.entityin instanceof EntityCanSummon father) {
            father.setActualParasites(this.point);
            father.addID(entityout.getId(), this.point);
        }
        return true;
    }

    private boolean explode2() {
        if (this.fuse == 777 || this.parasite == null) {
            return false;
        }
        LivingEntity entityout = this.createParasite();
        if (entityout == null) {
            return false;
        }
        this.prepareSpawned(entityout, this.getYRot(), this.getXRot());
        this.level().addFreshEntity(entityout);
        if (this.target != null && entityout instanceof Mob mob) {
            mob.setTarget(this.target);
        }
        return true;
    }

    private LivingEntity createParasite() {
        if (this.parasite == null) {
            return null;
        }
        EntityType<?> type;
        try {
            type = BuiltInRegistries.ENTITY_TYPE.get(new ResourceLocation(this.parasite));
        } catch (Exception e) {
            return null;
        }
        if (type == null) {
            return null;
        }
        Entity created = type.create(this.level());
        return created instanceof LivingEntity living ? living : null;
    }

    private void prepareSpawned(LivingEntity entityout, float yaw, float pitch) {
        var follow = entityout.getAttribute(Attributes.FOLLOW_RANGE);
        if (follow != null) {
            follow.setBaseValue(16.0f + (this.getStage() - 1.0f) * 8.0f);
        }
        entityout.moveTo(this.getX(), this.getY(), this.getZ(), yaw, pitch);
        if (this.level() instanceof ServerLevel serverLevel && entityout instanceof Mob mob) {
            mob.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(BlockPos.containing(entityout.getX(), entityout.getY(), entityout.getZ())),
                    MobSpawnType.MOB_SUMMONED, null, null);
        }
        if (SRPConfigSystems.rageEnable) {
            entityout.addEffect(new MobEffectInstance(SRPPotions.RAGE_E.get(), 1200, 1, false, false));
        }
        entityout.addEffect(new MobEffectInstance(SRPPotions.DEBAR_E.get(), 120000, 1, false, false));
        if (this.isOnFire()) {
            entityout.setHealth(entityout.getMaxHealth() * 0.5f);
            entityout.setSecondsOnFire(8);
        }
    }

    public void setMotion(double xSpeedIn, double ySpeedIn, double zSpeedIn, double capX, double capY) {
        xSpeedIn = Math.min(xSpeedIn, capX);
        ySpeedIn = Math.min(ySpeedIn, capY);
        zSpeedIn = Math.min(zSpeedIn, capX);
        this.setDeltaMovement(xSpeedIn * (this.getRandom().nextDouble() * 2.0 - 1.0), ySpeedIn,
                zSpeedIn * (this.getRandom().nextDouble() * 2.0 - 1.0));
    }

    public void setSizeGrow(float width, float height, float capWidht, float capHeight) {
        this.currentWidth = width;
        this.currentHeight = height;
        this.capWidth = capWidht;
        this.capHeight = capHeight;
    }

    public void setFuse(int fuseIn) {
        this.fuse = fuseIn;
    }

    public int getFuse() {
        return this.fuse;
    }

    public void setParasite(String in, int points) {
        this.parasite = in;
        this.point = points;
    }

    public float getStage() {
        return this.entityData.get(STAGE);
    }

    public void setStage(float in) {
        this.entityData.set(STAGE, in);
    }

    public void setStage(int in) {
        this.setStage((float) in);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putShort("Fuse", (short) this.getFuse());
        if (this.entityin != null) {
            compound.putInt("parasitefather", this.entityin.getId());
        }
        if (this.target != null) {
            compound.putInt("parasitetarget", this.target.getId());
        }
        if (this.parasite != null) {
            compound.putString("parasiteparasite", this.parasite);
        }
        compound.putInt("parasitepoint", this.point);
        compound.putBoolean("parasitepayfather", this.payfather);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("Fuse")) {
            this.setFuse(compound.getShort("Fuse"));
        }
        if (compound.contains("parasitefather") && this.level().getEntity(compound.getInt("parasitefather")) instanceof EntityParasiteBase father) {
            this.entityin = father;
        }
        if (compound.contains("parasitetarget")) {
            Entity targetEntity = this.level().getEntity(compound.getInt("parasitetarget"));
            if (targetEntity instanceof LivingEntity living) {
                this.target = living;
            }
        }
        if (compound.contains("parasiteparasite")) {
            this.parasite = compound.getString("parasiteparasite");
        }
        if (compound.contains("parasitepoint")) {
            this.point = compound.getInt("parasitepoint");
        }
        if (compound.contains("parasitepayfather")) {
            this.payfather = compound.getBoolean("parasitepayfather");
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case 11:
                this.growWidth += 0.005f;
                this.growHeight += 0.006f;
                break;
            case 12:
                this.growWidth += 0.01f;
                this.growHeight += 0.012f;
                break;
            case 13:
                this.growWidth += 0.001f;
                this.growHeight += 0.001f;
                break;
            case 15:
                this.growWidth += 0.01f;
                this.growHeight += 0.012f;
                break;
            case 16:
                this.growWidth += 0.005f;
                this.growHeight += 0.006f;
                break;
            case 17:
                this.growWidth += 0.01f;
                this.growHeight += 0.012f;
                break;
            case 18:
                // TODO visual: particulas de explosion (explotionParticles).
                break;
            default:
                super.handleEntityEvent(id);
                break;
        }
    }
}
