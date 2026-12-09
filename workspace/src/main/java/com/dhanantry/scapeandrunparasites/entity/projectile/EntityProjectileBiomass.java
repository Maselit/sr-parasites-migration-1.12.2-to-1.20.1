package com.dhanantry.scapeandrunparasites.entity.projectile;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.EntityBiomass;
import com.dhanantry.scapeandrunparasites.init.SRPEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Port 1.20.1 de EntityProjectileBiomass (1.12.2).
 *
 * Proyectil lanzado por el Overseer (EntityAlafha): viaja en linea recta hacia
 * el objetivo y, al impactar, materializa una {@link EntityBiomass} con el
 * parasito y los puntos almacenados.
 *
 * El original extendia EntityFireball; en 1.20.1 se usa ThrowableProjectile
 * (que ya aporta movimiento, colisiones y sincronizacion) y se desactiva la
 * gravedad para conservar la trayectoria recta del fireball.
 */
public class EntityProjectileBiomass extends ThrowableProjectile {
    private static final double SPEED = 1.0D;

    private String parasite;
    private int point;
    private int kin = 4;
    private LivingEntity target;

    public EntityProjectileBiomass(EntityType<? extends EntityProjectileBiomass> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
    }

    /**
     * Constructor usado por ParasiteEventEntity.spawnBiomassFromProjectile.
     * (dx, dy, dz) es el vector desde el tirador hasta el centro del objetivo.
     */
    public EntityProjectileBiomass(Level level, LivingEntity shooter, double dx, double dy, double dz) {
        this(SRPEntities.ENTITYPROJECTILEBIOMASS.get(), level);
        this.setOwner(shooter);
        this.moveTo(shooter.getX(),
                shooter.getY() + (double) shooter.getEyeHeight(Pose.STANDING) - 0.1D,
                shooter.getZ(), shooter.getYRot(), shooter.getXRot());
        this.aimAt(dx, dy, dz);
    }

    @Override
    protected void defineSynchedData() {
    }

    private void aimAt(double dx, double dy, double dz) {
        Vec3 direction = new Vec3(dx, dy, dz);
        if (direction.lengthSqr() > 1.0E-7D) {
            Vec3 velocity = direction.normalize().scale(SPEED);
            this.setDeltaMovement(velocity);
            double horizontal = velocity.horizontalDistance();
            this.setYRot((float) (Mth.atan2(velocity.x, velocity.z) * (180.0D / Math.PI)));
            this.setXRot((float) (Mth.atan2(velocity.y, horizontal) * (180.0D / Math.PI)));
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
        }
    }

    /**
     * Guarda el parasito que se invocara al impactar. El objetivo se toma del
     * padre en el momento del lanzamiento, igual que en 1.12.2.
     */
    public void setParasite(String in, int points, int type) {
        this.parasite = in;
        this.point = points;
        this.kin = type;
        if (this.getOwner() instanceof EntityParasiteBase father) {
            this.target = father.getTarget();
        }
    }

    /** Equivalente 1.12.2: el proyectil no se puede atacar. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    /** Equivalente 1.12.2 canBeCollidedWith() == false. */
    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.spawnBiomass();
            this.discard();
        }
    }

    private void spawnBiomass() {
        if (this.parasite == null || this.parasite.isEmpty()) {
            return;
        }
        Entity owner = this.getOwner();
        if (!(owner instanceof EntityParasiteBase father) || !father.isAlive()) {
            return;
        }
        LivingEntity currentTarget = this.target;
        if (currentTarget == null) {
            currentTarget = father.getTarget();
        }
        EntityBiomass biomass = new EntityBiomass(this.level(), father, currentTarget);
        biomass.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
        biomass.setFuse(80);
        biomass.setParasite(this.parasite, this.point);
        biomass.setSkin(this.kin);
        if (father instanceof EntityCanSummon summon) {
            summon.setActualParasites(this.point);
            summon.addID(biomass.getId(), this.point);
        }
        this.level().addFreshEntity(biomass);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            // Equivalente visual a getParticleType() == EXPLOSION_NORMAL del fireball.
            if (this.tickCount % 2 == 0) {
                this.level().addParticle(ParticleTypes.SMOKE,
                        this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }
        } else if (this.tickCount > 140) {
            // El original expiraba a los 140 ticks sin invocar nada.
            this.discard();
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (this.parasite != null) {
            compound.putString("Parasite", this.parasite);
        }
        compound.putInt("Points", this.point);
        compound.putInt("Kin", this.kin);
        if (this.target != null) {
            compound.putUUID("Target", this.target.getUUID());
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("Parasite")) {
            this.parasite = compound.getString("Parasite");
        }
        if (compound.contains("Points")) {
            this.point = compound.getInt("Points");
        }
        if (compound.contains("Kin")) {
            this.kin = compound.getInt("Kin");
        }
        if (compound.hasUUID("Target") && this.level() instanceof ServerLevel serverLevel) {
            Entity saved = serverLevel.getEntity(compound.getUUID("Target"));
            if (saved instanceof LivingEntity living) {
                this.target = living;
            }
        }
    }
}
