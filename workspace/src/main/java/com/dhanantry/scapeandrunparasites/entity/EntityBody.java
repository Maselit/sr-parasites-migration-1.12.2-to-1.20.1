package com.dhanantry.scapeandrunparasites.entity;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.network.SRPPacketEntityBodyHit;
import com.dhanantry.scapeandrunparasites.network.SRPNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Port 1.20.1 de EntityBody (1.12.2).
 *
 * Entidad auxiliar sin vida propia que sigue al padre y actua como hitbox de
 * una parte del cuerpo (la cabeza de los nexus SIV). El dano recibido se
 * redirige al padre mediante {@link EntityBodyParts#attackEntityBodyFrom}.
 *
 * En 1.20.1 la entidad debe estar registrada y anadida al mundo para que el
 * cliente la vea y las colisiones funcionen; el padre se resuelve por id
 * sincronizado (y por UUID tras recargar el chunk).
 */
public class EntityBody extends Entity {
    private static final EntityDataAccessor<Integer> PARENT_ID =
            SynchedEntityData.defineId(EntityBody.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PART_ID =
            SynchedEntityData.defineId(EntityBody.class, EntityDataSerializers.INT);

    protected EntityParasiteBase parent;
    protected float damageMultiplier = 1.0F;
    private float bodyWidth = 0.9F;
    private float bodyHeight = 0.9F;
    private float eye = 0.72F;
    private float offx;
    private float offy;
    private float offz;
    private int inverted;
    private boolean logicSide;
    private int resolveTicks;
    private boolean parentLinkResolved;

    public EntityBody(EntityType<? extends EntityBody> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    public EntityBody(EntityType<? extends EntityBody> type, Level level, EntityParasiteBase parent,
                      float width, float height, float damageMultiplier, float offset, float offHeight,
                      int inverted, int partId, boolean logicSide) {
        this(type, level, parent, width, height, damageMultiplier, offset, offHeight, inverted, partId,
                logicSide, height * 0.8F);
    }

    public EntityBody(EntityType<? extends EntityBody> type, Level level, EntityParasiteBase parent,
                      float width, float height, float damageMultiplier, float offset, float offHeight,
                      int inverted, int partId, boolean logicSide, float eyes) {
        this(type, level);
        this.configure(parent, width, height, damageMultiplier, offset, offHeight, inverted, partId, logicSide, eyes);
    }

    protected void configure(EntityParasiteBase parent, float width, float height, float damageMultiplier,
                             float offset, float offHeight, int inverted, int partId, boolean logicSide, float eyes) {
        this.parent = parent;
        this.bodyWidth = width;
        this.bodyHeight = height;
        this.damageMultiplier = damageMultiplier;
        this.eye = eyes;
        this.offx = offset;
        this.offz = offset;
        this.offy = offHeight;
        this.inverted = inverted;
        this.logicSide = logicSide;
        this.entityData.set(PART_ID, partId);
        if (parent != null) {
            this.entityData.set(PARENT_ID, parent.getId());
        }
        this.refreshDimensions();
        if (parent != null) {
            this.setPos(parent.getX(), parent.getY() + offHeight, parent.getZ());
        }
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(PARENT_ID, 0);
        this.entityData.define(PART_ID, 0);
    }

    /* ------------------------------------------------------------------ */
    /* Parent binding                                                      */
    /* ------------------------------------------------------------------ */

    public EntityParasiteBase getParent() {
        if (this.parent != null && !this.parent.isRemoved() && this.parent.isAlive()) {
            return this.parent;
        }
        int id = this.entityData.get(PARENT_ID);
        if (id != 0 && this.level().getEntity(id) instanceof EntityParasiteBase found) {
            this.parent = found;
            return found;
        }
        return null;
    }

    public int getPartId() {
        return this.entityData.get(PART_ID);
    }

    public float getEye() {
        return this.eye;
    }

    public float getDamageMultiplier() {
        return this.damageMultiplier;
    }

    /* ------------------------------------------------------------------ */
    /* Movement                                                            */
    /* ------------------------------------------------------------------ */

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(this.bodyWidth, this.bodyHeight);
    }

    @Override
    public void tick() {
        EntityParasiteBase p = this.getParent();
        if (p == null) {
            if (!this.level().isClientSide && ++this.resolveTicks > 10) {
                this.discard();
                return;
            }
        } else if (p.isRemoved() || !p.isAlive()) {
            this.discard();
            return;
        } else {
            this.resolveTicks = 0;
            this.updatePosition(p);
        }
        super.tick();
    }

    private void updatePosition(EntityParasiteBase p) {
        this.setYRot(p.getYRot());
        if (this.logicSide) {
            float yaw = p.getYRot() * Mth.DEG_TO_RAD;
            float sin = Mth.sin(yaw);
            float cos = Mth.cos(yaw);
            this.setPos(p.getX() + (double) this.inverted * (double) (cos * this.offx),
                    p.getY() + (double) this.offy,
                    p.getZ() + (double) this.inverted * (double) (sin * this.offz));
        } else {
            float yawVelocity = p.getYRot() - p.yRotO;
            float angle = p.getYRot() * Mth.DEG_TO_RAD - yawVelocity * 0.01F;
            float sin = Mth.sin(angle);
            float cos = Mth.cos(angle);
            float tilt = Mth.cos(0.17453292F);
            this.setPos(p.getX() + (double) this.inverted * (double) (sin * this.offx * tilt),
                    p.getY() + (double) this.offy,
                    p.getZ() - (double) this.inverted * (double) (cos * this.offx * tilt));
        }
    }

    /* ------------------------------------------------------------------ */
    /* Damage routing                                                      */
    /* ------------------------------------------------------------------ */

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide) {
            if (source.getDirectEntity() instanceof Player) {
                SRPNetwork.CHANNEL.sendToServer(new SRPPacketEntityBodyHit(this.entityData.get(PARENT_ID), this.getPartId()));
            }
            return false;
        }
        EntityParasiteBase p = this.getParent();
        if (p instanceof EntityBodyParts parts) {
            return parts.attackEntityBodyFrom(source, amount * this.damageMultiplier, this.getPartId(), false);
        }
        return false;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    /* ------------------------------------------------------------------ */
    /* Persistence                                                         */
    /* ------------------------------------------------------------------ */

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("ParentId", this.entityData.get(PARENT_ID));
        tag.putInt("PartId", this.getPartId());
        tag.putFloat("BodyWidth", this.bodyWidth);
        tag.putFloat("BodyHeight", this.bodyHeight);
        tag.putFloat("DamageMultiplier", this.damageMultiplier);
        tag.putFloat("Offset", this.offx);
        tag.putFloat("OffHeight", this.offy);
        tag.putInt("Inverted", this.inverted);
        tag.putBoolean("LogicSide", this.logicSide);
        tag.putFloat("Eyes", this.eye);
        EntityParasiteBase p = this.getParent();
        if (p != null) {
            tag.putUUID("ParentUUID", p.getUUID());
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(PARENT_ID, tag.getInt("ParentId"));
        this.entityData.set(PART_ID, tag.getInt("PartId"));
        this.bodyWidth = tag.contains("BodyWidth") ? tag.getFloat("BodyWidth") : this.bodyWidth;
        this.bodyHeight = tag.contains("BodyHeight") ? tag.getFloat("BodyHeight") : this.bodyHeight;
        this.damageMultiplier = tag.contains("DamageMultiplier") ? tag.getFloat("DamageMultiplier") : this.damageMultiplier;
        this.offx = tag.getFloat("Offset");
        this.offz = this.offx;
        this.offy = tag.getFloat("OffHeight");
        this.inverted = tag.getInt("Inverted");
        this.logicSide = tag.getBoolean("LogicSide");
        this.eye = tag.contains("Eyes") ? tag.getFloat("Eyes") : this.eye;
        if (tag.hasUUID("ParentUUID") && this.level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(tag.getUUID("ParentUUID"));
            if (entity instanceof EntityParasiteBase found) {
                this.parent = found;
                this.entityData.set(PARENT_ID, found.getId());
                this.parentLinkResolved = true;
            }
        }
    }

    public boolean isParentLinkResolved() {
        return this.parentLinkResolved;
    }
}