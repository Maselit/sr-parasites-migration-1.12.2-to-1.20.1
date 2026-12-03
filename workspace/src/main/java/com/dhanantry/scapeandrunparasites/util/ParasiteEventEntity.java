package com.dhanantry.scapeandrunparasites.util;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * STUB migrado (Fase C): esqueleto de ParasiteEventEntity. Metodos referenciados como no-op/stub.
 */
public class ParasiteEventEntity {
    public static boolean alertOthers(EntityParasiteBase self, net.minecraft.world.entity.LivingEntity target, net.minecraft.world.level.Level world, int type) { return false; }
    public static void spawnBeckon(Level world, net.minecraft.world.damagesource.DamageSource cause, EntityParasiteBase self) { }
    public static void leaveScent(Level world, net.minecraft.world.damagesource.DamageSource cause, EntityParasiteBase self) { }
    public static boolean checkEntity(LivingEntity entity, String[] list, boolean white) { return false; }
    public static boolean checkName(String name, String[] list, boolean white) { return false; }
    public static void spawnInsider(Entity entity, Level world, net.minecraft.nbt.CompoundTag tags) { }
    public static boolean convertEntity(LivingEntity entity, net.minecraft.nbt.CompoundTag tags, boolean flag, Object parasite) { return false; }
    public static boolean convertEntityFeral(LivingEntity entity, net.minecraft.nbt.CompoundTag tags, boolean flag, Object parasite) { return false; }
    public static boolean hijackEntity(LivingEntity entity, String parasite) { return false; }
    public static net.minecraft.core.BlockPos getFloor(net.minecraft.world.level.LevelAccessor world, net.minecraft.core.BlockPos pos, int max) {
        if (max <= 0) return null;
        --max;
        if (world.getBlockState(pos).isAir()) {
            if (!world.getBlockState(pos.below()).isAir()) {
                return pos;
            }
            return getFloor(world, pos.below(), max);
        }
        return getFloor(world, pos.above(), max);
    }
    public static int entityChunkCount(net.minecraft.world.level.Level world, net.minecraft.core.BlockPos pos, Class<?> cls) { return 0; }
    public static int getScentReactionBonus(byte phase) { return 0; }
    public static boolean SummonM(EntityParasiteBase self, String[] mobs, int count, double x, double y, double z, net.minecraft.world.entity.LivingEntity target, boolean flag) { return false; }
    public static void alertAllPlayerSer(String msg, Level world) { }
    public static void alertAllPlayerDim(Level world, String msg, int phase) { }
    public static boolean spawnBiomassFromBeckon(EntityParasiteBase self, int stage, net.minecraft.world.entity.LivingEntity target, boolean flag, String[] ground, String[] air) { return false; }

    /**
     * Port of the 1.12.2 helper used by nexus variants when they die and are
     * replaced by the previous stage (Venkrol SII -> Venkrol, Dod SII -> Dod...).
     */
    public static void spawnNext(Entity self, Entity next, boolean effects, boolean thunder) {
        if (self == null || next == null || self.level().isClientSide || !self.isAlive()) {
            return;
        }
        boolean burning = self.isOnFire();
        next.moveTo(self.getX(), self.getY(), self.getZ(), self.getYRot(), self.getXRot());
        if (self instanceof EntityParasiteBase in && next instanceof EntityParasiteBase out) {
            out.cannotDespawn(in.canDespawn());
        }
        if (self.hasCustomName() && next instanceof LivingEntity living) {
            living.setCustomName(self.getCustomName());
            living.setCustomNameVisible(self.isCustomNameVisible());
        }
        self.level().addFreshEntity(next);
        if (effects && next instanceof EntityParasiteBase out) {
            out.particleStatus((byte) 7);
        }
        if (thunder) {
            spawnLightning(next.level(), next.getX(), next.getY(), next.getZ());
        }
        if (burning && next instanceof LivingEntity living) {
            living.setHealth(living.getMaxHealth() * 0.5f);
            living.setSecondsOnFire(8);
        }
        self.discard();
    }

    /** Spawns a visual-only lightning bolt (1.12 EntityLightningBolt(..., true)). */
    public static void spawnLightning(Level level, double x, double y, double z) {
        if (!SRPConfig.thunderEnable || !(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return;
        }
        net.minecraft.world.entity.LightningBolt bolt =
                net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(serverLevel);
        if (bolt != null) {
            bolt.moveTo(x, y, z);
            bolt.setVisualOnly(true);
            serverLevel.addFreshEntity(bolt);
        }
    }

    public static boolean canSpawnNext = true;
}