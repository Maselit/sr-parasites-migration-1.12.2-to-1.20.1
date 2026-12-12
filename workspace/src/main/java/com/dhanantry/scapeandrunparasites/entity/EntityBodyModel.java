package com.dhanantry.scapeandrunparasites.entity;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * Port 1.20.1 de EntityBodyModel (1.12.2).
 *
 * Variante de {@link EntityBody} que ademas sincroniza la "skin" para el
 * renderizado de la cabeza del Dispatcher SIV y copia los valores de animacion
 * del padre (yaw del cuerpo/cabeza, limb swing, hurt/death time).
 */
public class EntityBodyModel extends EntityBody {
    private static final EntityDataAccessor<Byte> SKIN =
            SynchedEntityData.defineId(EntityBodyModel.class, EntityDataSerializers.BYTE);

    public float prevRenderYawOffset;
    public float renderYawOffset;
    public float prevRotationYawHead;
    public float rotationYawHead;
    public float prevLimbSwingAmount;
    public float limbSwingAmount;
    public float limbSwing;
    public int hurtTime;
    public int deathTime;

    public EntityBodyModel(EntityType<? extends EntityBody> type, Level level) {
        super(type, level);
    }

    public EntityBodyModel(EntityType<? extends EntityBody> type, Level level, EntityParasiteBase parent,
                           float width, float height, float damageMultiplier, float offset, float offHeight,
                           int inverted, int partId, boolean logicSide) {
        super(type, level, parent, width, height, damageMultiplier, offset, offHeight, inverted, partId, logicSide);
    }

    public EntityBodyModel(EntityType<? extends EntityBody> type, Level level, EntityParasiteBase parent,
                           float width, float height, float damageMultiplier, float offset, float offHeight,
                           int inverted, int partId, boolean logicSide, float eyes) {
        super(type, level, parent, width, height, damageMultiplier, offset, offHeight, inverted, partId, logicSide, eyes);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SKIN, (byte) 0);
    }

    @Override
    public void tick() {
        super.tick();
        EntityParasiteBase p = this.getParent();
        if (p != null) {
            this.prevRenderYawOffset = p.yBodyRotO;
            this.renderYawOffset = p.yBodyRot;
            this.prevRotationYawHead = p.yHeadRotO;
            this.rotationYawHead = p.yHeadRot;
            this.prevLimbSwingAmount = p.walkAnimation.speed();
            this.limbSwingAmount = p.walkAnimation.speed();
            this.limbSwing = p.walkAnimation.position();
            this.hurtTime = p.hurtTime;
            this.deathTime = p.deathTime;
        }
    }

    /** La skin efectiva es la del padre cuando existe (igual que en 1.12.2). */
    public byte getSkin() {
        EntityParasiteBase p = this.getParent();
        if (p != null) {
            return (byte) p.getSkin();
        }
        return this.entityData.get(SKIN);
    }

    public void setSkin(int texture) {
        this.entityData.set(SKIN, (byte) texture);
    }
}