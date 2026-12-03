package com.dhanantry.scapeandrunparasites.entity.projectile;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPEntities;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * Port 1.20.1 de EntityDropPod (1.12.2). Cae desde el cielo; al tocar el suelo
 * explota, aplica {@link SRPConfigMobs#pod1Effects} a los mobs cercanos y,
 * segun {@link #owner}, invoca parasitos adicionales.
 */
public class EntityDropPod extends EntityParasiteBase {
    private byte owner;

    public EntityDropPod(EntityType<? extends EntityDropPod> type, Level level) {
        super(type, level);
        this.goalSelector.removeAllGoals(goal -> true);
        this.fuseTime = 80;
        this.type = (byte) 61;
        this.setParasiteStatus(1);
        this.killcount = -10.0;
        this.setHealth(this.getMaxHealth());
    }

    /** Constructor usado por ParasiteEventEntity.SummonM cuando pod = true. */
    public EntityDropPod(Level level) {
        this(SRPEntities.ENTITYDROPPOD.get(), level);
    }

    public EntityDropPod(Level level, LivingEntity target) {
        this(level);
        if (target != null) {
            this.setTarget(target);
        }
    }

    /** Compatibilidad con el constructor 1.12.2 (World, int points). */
    public EntityDropPod(Level level, int points) {
        this(level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, (SRPAttributes.ORONCO_HEALTH + SRPAttributes.TERLA_HEALTH) * 0.1)
                .add(Attributes.ARMOR, 5.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 2.0);
    }

    @Override
    public int getParasiteIDRegister() {
        return 34;
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }

    @Override
    public float getEyeHeight(net.minecraft.world.entity.Pose pose) {
        return 2.1f;
    }

    @Override
    public void tick() {
        super.tick();
        this.onLivingUpdate();
    }

    public void onLivingUpdate() {
        if (this.onGround()) {
            this.setParasiteStatus(0);
            this.setSelfeState(1);
            this.dyingBurst(false, 2);
        } else {
            this.particleStatus((byte) 12);
        }
    }

    @Override
    protected void selfExplode() {
        boolean flag = ForgeEventFactory.getMobGriefingEvent(this.level(), this) && SRPConfigMobs.ratholGriefing;
        ParasiteEventEntity.createExplosion(this.level(), this, this.getX(), this.getY(), this.getZ(), 4.0f, flag);
        if (this.level().isClientSide) {
            return;
        }
        this.playSound(SRPSounds.RATHOL_BOOM.get(), 1.0f, 1.0f);
        this.discard();

        AABB area = this.getBoundingBox().inflate(7.0);
        java.util.List<LivingEntity> moblist = this.level().getEntitiesOfClass(LivingEntity.class, area);
        for (String i : SRPConfigMobs.pod1Effects) {
            if (i == null) {
                continue;
            }
            String[] here = i.split(";");
            if (here.length < 3) {
                continue;
            }
            MobEffect potionE;
            try {
                potionE = BuiltInRegistries.MOB_EFFECT.get(new ResourceLocation(here[2]));
            } catch (Exception e) {
                potionE = null;
            }
            if (potionE == null) {
                continue;
            }
            int duration = Integer.parseInt(here[0]) * 20;
            int amp = Integer.parseInt(here[1]);
            for (LivingEntity mob : moblist) {
                if (mob == this || mob instanceof EntityParasiteBase) {
                    continue;
                }
                mob.addEffect(new MobEffectInstance(potionE, duration, amp, false, false));
            }
        }

        this.spawnLingeringCloud();
        switch (this.owner) {
            case 62: {
                int limit = 0;
                int cap = 0;
                while (limit < SRPConfigMobs.oroncoMaxMobPod && cap < 5) {
                    if (ParasiteEventEntity.SummonM(this, SRPConfigMobs.oroncoMobList, 1, this.getX(), this.getY(), this.getZ(), this.getTarget(), false)) {
                        ++limit;
                        continue;
                    }
                    ++cap;
                }
                break;
            }
            case 63: {
                ParasiteEventEntity.spawnM(this, SRPConfigMobs.oroncoMobList, 0, false, this.getCustomName() == null ? "" : this.getCustomName().getString());
                break;
            }
            default:
                break;
        }
    }

    private void spawnLingeringCloud() {
        AreaEffectCloud cloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
        cloud.setRadius(this.getBbWidth() * 2.0f);
        cloud.setWaitTime(5);
        cloud.setRadiusPerTick(-cloud.getRadius() / (float) cloud.getDuration());
        cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 300, 0));
        cloud.addEffect(new MobEffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
        this.level().addFreshEntity(cloud);
    }

    public void setOwner(byte in) {
        this.owner = in;
    }

    public byte getOwner() {
        return this.owner;
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("podOwner", this.owner);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("podOwner")) {
            this.owner = tag.getByte("podOwner");
        }
    }

    // La version 1.12.2 anulaba la colision con entidades; en 1.20.1 el
    // equivalente es no empujar a otras entidades.
    @Override
    public void push(Entity entityIn) {
    }
}
