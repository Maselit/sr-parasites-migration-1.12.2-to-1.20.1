package com.dhanantry.scapeandrunparasites.entity.ai.misc;

import com.dhanantry.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base nexus/architect entity (Beckon family).
 *
 * Ported common behaviour from EntityPStationaryArchitect (1.12.2):
 * - body "breathing" animation driven by the parasite status
 * - top particle emission while the summoning animation is active
 * - freeDead() bookkeeping for RS-spawned architects
 *
 * The variants configure {@link #bodyCap}, {@link #particleInterval} and
 * {@link #particleCount} to reproduce their original per-stage values.
 */
public class EntityPStationaryArchitect extends EntityPDispatcher {
    /** Maximum value of the body animation for this architect (0.6 default, 0.5 for SII/SIV/SV). */
    protected float bodyCap = 0.6f;
    /** Ticks between particle emissions, 0 disables them. */
    protected int particleInterval = 10;
    /** Particles emitted per cycle. */
    protected int particleCount = 2;

    public EntityPStationaryArchitect(EntityType<? extends EntityPStationaryArchitect> type, Level level) {
        super(type, level);
    }

    public EntityPStationaryArchitect(Level level) {
        super(level);
    }

    @Override
    public int getParasiteIDRegister() {
        return 0;
    }

    @Override
    public void tick() {
        super.tick();
        this.freeDead();
        if (this.level().isClientSide && this.topParticles > 0 && this.particleInterval > 0
                && this.tickCount % this.particleInterval == 0) {
            for (int i = 0; i < this.particleCount; ++i) {
                this.spawnParticlesTop(SRPEnumParticle.BIOMASS, 0, 0, 0);
            }
        }
        if (this.getParasiteStatus() == 0) {
            this.setBODY(0.04f);
        } else {
            this.setBODY(-0.04f);
        }
    }

    public void setBODY(float in) {
        in += this.getBODY();
        if (in > this.bodyCap) {
            in = this.bodyCap;
        }
        if (in < 0.0f) {
            in = 0.0f;
        }
        this.body = in;
    }

    /**
     * 1.12.2 freeDead(): when a RS-spawned architect dies it releases the
     * current venkrol slot. The block revert part of the original is tied to
     * the infested stain rework and is intentionally left out here.
     */
    protected void freeDead() {
        if (!this.level().isClientSide && this.isDeadOrDying()) {
            if (this.rsSpawned) {
                SRPWorldData data = SRPWorldData.get(this.level());
                data.setCurrentV(-1);
            }
        }
    }

    @Override
    public boolean getCanSpawnHere() {
        BlockState below = this.level().getBlockState(BlockPos.containing(this.getX(), this.getBoundingBox().minY, this.getZ()).below());
        return below.canOcclude() && this.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public float getBombDamage() {
        return 0.0f;
    }
}
