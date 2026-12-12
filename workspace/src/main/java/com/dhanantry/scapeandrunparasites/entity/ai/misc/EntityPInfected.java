package com.dhanantry.scapeandrunparasites.entity.ai.misc;

/**
 * Migracion de EntityPInfected a 1.20.1.
 *
 * Base de las formas infectadas. Se anaden los ganchos usados por la conversion
 * COTH (1.12.2): la forma feral asociada y el mob anfitrion original.
 */
public abstract class EntityPInfected extends com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase {
    private String host = "";

    public EntityPInfected(net.minecraft.world.level.Level level) {
        super(level);
    }

    public EntityPInfected(net.minecraft.world.entity.EntityType<? extends EntityPInfected> type,
                           net.minecraft.world.level.Level level) {
        super(type, level);
    }

    /** Forma feral correspondiente, o null si esta especie no tiene una. */
    public EntityPFeral getFeral() {
        return null;
    }

    public String getHost() {
        return this.host;
    }

    public void setHost(String host) {
        this.host = host == null ? "" : host;
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!this.host.isEmpty()) {
            tag.putString("srphost", this.host);
        }
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("srphost")) {
            this.host = tag.getString("srphost");
        }
    }
}