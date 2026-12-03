package com.dhanantry.scapeandrunparasites.util;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.EntityBiomass;
import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityDropPod;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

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
    public static boolean SummonM(EntityParasiteBase self, String[] mobs, int count, double x, double y, double z, net.minecraft.world.entity.LivingEntity target, boolean pod) {
        if (self == null || self.level().isClientSide || mobs == null || mobs.length == 0) {
            return false;
        }
        Level world = self.level();
        int range = Math.max(count, 1);
        double randomx = world.random.nextInt(range);
        double randomz = world.random.nextInt(range);
        if (world.random.nextBoolean()) {
            randomx *= -1.0;
        }
        if (world.random.nextBoolean()) {
            randomz *= -1.0;
        }
        int index = world.random.nextInt(mobs.length);
        int limit = 0;
        while (true) {
            if (index >= mobs.length) {
                index = 0;
                ++limit;
            }
            if (limit == 2) {
                return false;
            }
            String entry = mobs[index];
            if (entry == null || entry.isEmpty()) {
                ++index;
                continue;
            }
            String[] entityC = entry.split(";");
            if (entityC.length < 2) {
                ++index;
                continue;
            }
            double chance;
            try {
                chance = Double.parseDouble(entityC[1]);
            } catch (NumberFormatException e) {
                ++index;
                continue;
            }
            if (world.random.nextDouble() <= chance) {
                BlockPos pos = BlockPos.containing(x + randomx, y, z + randomz);
                boolean air = world.getBlockState(pos).isAir();
                boolean floor = !world.getBlockState(pos.below()).isAir();
                if ((air && floor) || pod) {
                    if (pod) {
                        EntityDropPod entityout2 = new EntityDropPod(world);
                        entityout2.moveTo(x + randomx, y, z + randomz, self.getYRot(), self.getXRot());
                        entityout2.setOwner(self.getParasiteType());
                        world.addFreshEntity(entityout2);
                        return true;
                    }
                    LivingEntity entityout = createEntityFromName(world, entityC[0]);
                    if (entityout == null) {
                        return false;
                    }
                    var follow = entityout.getAttribute(Attributes.FOLLOW_RANGE);
                    if (follow != null) {
                        follow.setBaseValue(16.0);
                    }
                    entityout.moveTo(x + randomx, y, z + randomz, self.getYRot(), self.getXRot());
                    if (world instanceof ServerLevel serverLevel && entityout instanceof Mob mob) {
                        mob.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
                    }
                    if (self instanceof EntityCanSummon father) {
                        // Las listas de DropPod (oroncoMobList) solo traen "id;chance";
                        // en ese caso el coste es 0 (el original fallaba con AIOOBE).
                        int points = 0;
                        if (entityC.length > 2) {
                            try {
                                points = Integer.parseInt(entityC[2]);
                            } catch (NumberFormatException e) {
                                points = 0;
                            }
                        }
                        if (father.getTotalParasites() - father.getActualParasites() < points) {
                            ++index;
                            continue;
                        }
                        father.setActualParasites(points);
                        father.addID(entityout.getId(), points);
                    }
                    if (entityout instanceof EntityVenkrol) {
                        if (world.getBlockState(entityout.blockPosition().below()).getBlock() == SRPBlocks.InfestedStain.get()) {
                            return false;
                        }
                        if (self.getParasiteIDRegister() == 41 && entityout instanceof EntityPStationaryArchitect architect) {
                            architect.setCanGrowTo(false);
                        }
                    }
                    world.addFreshEntity(entityout);
                    if (target != null && entityout instanceof Mob mob) {
                        mob.setTarget(target);
                    }
                    if (entityout instanceof EntityParasiteBase eOut) {
                        eOut.setParasiteToFollow(self);
                    }
                    return true;
                }
                randomx = world.random.nextInt(range);
                randomz = world.random.nextInt(range);
                if (world.random.nextBoolean()) {
                    randomx *= -1.0;
                }
                if (world.random.nextBoolean()) {
                    randomz *= -1.0;
                }
            }
            ++index;
        }
    }

    /**
     * Port 1.20.1 de spawnM: crea 1..N entidades de una lista
     * "modid:entity;max;min" en la posicion del invocador.
     * Las listas con solo "id;chance" (oroncoMobList) crean una entidad.
     */
    public static void spawnM(EntityParasiteBase self, String[] out, int particle, boolean cannotDespawn, String name) {
        if (self == null || self.level().isClientSide || out == null) {
            return;
        }
        Level world = self.level();
        double x = self.getX();
        double y = self.getY();
        double z = self.getZ();
        for (String s : out) {
            if (s == null || s.isEmpty()) {
                continue;
            }
            String[] entityC = s.split(";");
            int min;
            int max;
            if (entityC.length >= 3) {
                try {
                    max = Integer.parseInt(entityC[1]);
                    min = Integer.parseInt(entityC[2]);
                } catch (NumberFormatException e) {
                    continue;
                }
            } else {
                max = 1;
                min = 1;
            }
            int total = min == max ? min : world.random.nextInt(max - min + 1) + min;
            for (int i = 0; i < total; ++i) {
                LivingEntity entityout = createEntityFromName(world, entityC[0]);
                if (entityout == null) {
                    return;
                }
                entityout.moveTo(x, y + (double) (self.getBbHeight() / 2.0f) + 0.5, z, self.getYRot(), self.getXRot());
                if (world instanceof ServerLevel serverLevel && entityout instanceof Mob mob) {
                    mob.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(entityout.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
                }
                if (entityout instanceof EntityParasiteBase parasite && cannotDespawn) {
                    parasite.cannotDespawn(SRPConfig.convertedDespawn);
                }
                world.addFreshEntity(entityout);
            }
        }
    }

    private static LivingEntity createEntityFromName(Level world, String id) {
        EntityType<?> type;
        try {
            type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(id));
        } catch (Exception e) {
            return null;
        }
        if (type == null) {
            return null;
        }
        Entity created = type.create(world);
        return created instanceof LivingEntity living ? living : null;
    }

    /**
     * Equivalente 1.20.1 de World#createExplosion(entity, x, y, z, strength, isSmoking).
     * El booleano 1.12 era "con fuego"; aqui se mantiene y la destruccion de
     * bloques la controla la game rule mobGriefing (interaccion MOB).
     */
    public static void createExplosion(Level world, Entity source, double x, double y, double z, float strength, boolean isSmoking) {
        if (world.isClientSide) {
            return;
        }
        world.explode(source, x, y, z, strength, isSmoking, Level.ExplosionInteraction.MOB);
    }

    public static boolean spawnBiomassFromBeckon(EntityParasiteBase self, int stage, net.minecraft.world.entity.LivingEntity target, boolean payfather, String[] ground, String[] air) {
        if (self == null || self.level().isClientSide || target == null) {
            return false;
        }
        Level world = self.level();
        String[] mobListG = ground;
        if (self.getY() + 3.0 <= target.getY()) {
            if (stage == 1) {
                return false;
            }
            mobListG = air != null ? air : ground;
        }
        if (mobListG == null || mobListG.length == 0) {
            return false;
        }
        int index = world.random.nextInt(mobListG.length);
        int limit = 0;
        while (true) {
            if (index >= mobListG.length) {
                index = 0;
                ++limit;
            }
            if (limit == 2) {
                return false;
            }
            String entry = mobListG[index];
            if (entry == null || entry.isEmpty()) {
                ++index;
                continue;
            }
            String[] entityC = entry.split(";");
            if (entityC.length < 3) {
                ++index;
                continue;
            }
            double chance;
            int points;
            try {
                chance = Double.parseDouble(entityC[1]);
                points = Integer.parseInt(entityC[2]);
            } catch (NumberFormatException e) {
                ++index;
                continue;
            }
            if (world.random.nextDouble() <= chance) {
                if (payfather && self instanceof EntityCanSummon father) {
                    if (father.getTotalParasites() - father.getActualParasites() < points) {
                        ++index;
                        continue;
                    }
                }
                double b = stage == 3 ? 0.5 : 0.0;
                EntityBiomass entityout = new EntityBiomass(world, self, stage, target, payfather);
                entityout.moveTo(self.getX(), self.getY() + (double) self.getEyeHeight() + b, self.getZ(), self.getYRot(), self.getXRot());
                double d0 = (float) self.getX() + world.random.nextFloat();
                double d1 = (float) self.getY() + self.getEyeHeight() + world.random.nextFloat();
                double d2 = (float) self.getZ() + world.random.nextFloat();
                double d3 = d0 - self.getX();
                double d4 = d1 - self.getY();
                double d5 = d2 - self.getZ();
                double d6 = Math.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
                d3 /= d6;
                d4 /= d6;
                d5 /= d6;
                double d7 = 0.5 / (d6 / 4.0 + 0.1);
                d7 *= (double) (world.random.nextFloat() * world.random.nextFloat() + 1.7f);
                double k = stage == 3 ? 5.0 : 3.0;
                entityout.setMotion(d3 * d7 * k, d4 * d7 * 2.0, d5 * d7 * k, 0.4, 0.5);
                entityout.setFuse(80);
                entityout.setParasite(entityC[0], points);
                entityout.setSkin(stage);
                if (self.isOnFire()) {
                    entityout.setSecondsOnFire(8);
                }
                world.addFreshEntity(entityout);
                if (payfather && self instanceof EntityCanSummon father) {
                    father.setActualParasites(points);
                    father.addID(entityout.getId(), points);
                }
                return true;
            }
            ++index;
        }
    }

    public static void alertAllPlayerSer(String msg, Level world) { }
    public static void alertAllPlayerDim(Level world, String msg, int phase) { }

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