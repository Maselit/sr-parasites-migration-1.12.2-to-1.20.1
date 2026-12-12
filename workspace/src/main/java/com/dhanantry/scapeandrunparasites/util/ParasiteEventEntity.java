package com.dhanantry.scapeandrunparasites.util;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.monster.EntityBiomass;
import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.dhanantry.scapeandrunparasites.entity.monster.primitive.EntityCanra;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityDropPod;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileBiomass;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.network.SRPNetwork;
import com.dhanantry.scapeandrunparasites.network.SRPPacketParticle;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigWorld;
import com.dhanantry.scapeandrunparasites.world.SRPWorldData;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * STUB migrado (Fase C): esqueleto de ParasiteEventEntity. Metodos referenciados como no-op/stub.
 */
public class ParasiteEventEntity {
    public static boolean alertOthers(EntityParasiteBase self, net.minecraft.world.entity.LivingEntity target, net.minecraft.world.level.Level world, int type) { return false; }
    public static void spawnBeckon(Level world, net.minecraft.world.damagesource.DamageSource cause, EntityParasiteBase self) { }
    public static void leaveScent(Level world, net.minecraft.world.damagesource.DamageSource cause, EntityParasiteBase self) { }
    public static boolean checkEntity(LivingEntity entity, String[] list, boolean inverted) {
        net.minecraft.resources.ResourceLocation key =
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (key == null) {
            return false;
        }
        return checkName(key.toString(), list, inverted);
    }

    public static boolean checkName(String name, String[] list, boolean inverted) {
        boolean inv = false;
        if (list != null && list.length != 0) {
            if (inverted) {
                inv = true;
                for (String s : list) {
                    if (s != null && name.contains(s)) {
                        return false;
                    }
                }
            } else {
                for (String s : list) {
                    if (s != null && name.contains(s)) {
                        return true;
                    }
                }
            }
        }
        return inv;
    }

    /** Port 1.12.2: convierte al portador en una forma incompleta (InhooS/InhooM). */
    public static void spawnInsider(Entity entity, Level world, net.minecraft.nbt.CompoundTag tags) {
        if (!com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs.inhooSEnabled
                || !com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs.inhooMEnabled) {
            return;
        }
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        int count = 0;
        if (world instanceof ServerLevel serverLevel) {
            for (Entity other : serverLevel.getAllEntities()) {
                if (other instanceof com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityInhooS
                        || other instanceof com.dhanantry.scapeandrunparasites.entity.monster.crude.EntityInhooM) {
                    ++count;
                }
            }
        }
        if (count > SRPConfig.incompleteCap) {
            living.discard();
            return;
        }
        if (!tags.contains("srpcothimmunity")) {
            return;
        }
        int key = tags.getInt("srpcothimmunity");
        if (key == 0) {
            living.removeEffect(SRPPotions.COTH_E.get());
            return;
        }
        living.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 100, 3, false, false));
        if (!world.isClientSide) {
            SRPNetwork.toAll(new SRPPacketParticle(living.getX(), living.getY(), living.getZ(),
                    living.getBbWidth(), living.getBbHeight(), (byte) 1));
        }
        tags.putInt("srpcothimmunity", ++key);
        if (key < 3) {
            return;
        }
        float mass = living.getBbWidth() * living.getBbWidth() * living.getBbHeight();
        EntityParasiteBase out = mass > 0.517
                ? com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINHOOM.get().create(world)
                : com.dhanantry.scapeandrunparasites.init.SRPEntities.ENTITYINHOOS.get().create(world);
        if (out == null) {
            return;
        }
        out.moveTo(living.getX(), living.getY(), living.getZ(), living.getYRot(), living.getXRot());
        living.discard();
        world.addFreshEntity(out);
        world.levelEvent(1026, out.blockPosition(), 0);
        out.particleStatus((byte) 7);
        out.cannotDespawn(SRPConfig.convertedDespawn);
    }

    public static boolean convertEntity(LivingEntity entity, net.minecraft.nbt.CompoundTag tags, boolean ignoreKey, String[] list) {
        if (entity == null) {
            return false;
        }
        Level world = entity.level();
        if (!world.isClientSide) {
            byte phase = com.dhanantry.scapeandrunparasites.world.SRPSaveData.get(world)
                    .getEvolutionPhase(com.dhanantry.scapeandrunparasites.world.SRPSaveData.dimensionId(world));
            if (phase >= SRPConfigSystems.evolutionFeralNoSim && convertBody(entity, tags, true, list, true)) {
                return true;
            }
        }
        return convertBody(entity, tags, ignoreKey, list, false);
    }

    public static boolean convertEntityFeral(LivingEntity entity, net.minecraft.nbt.CompoundTag tags, boolean ignoreKey, String[] list) {
        if (entity == null) {
            return false;
        }
        return convertBody(entity, tags, ignoreKey, list, true);
    }

    /**
     * Nucleo de conversion (1.12.2 convertEntity/convertEntityFeral): aplica
     * lentitud y particula, incrementa srpcothimmunity, busca el nombre del mob
     * en la lista y sustituye la entidad por la version parasitaria/feral.
     */
    private static boolean convertBody(LivingEntity entity, net.minecraft.nbt.CompoundTag tags, boolean ignoreKey,
                                       String[] list, boolean preferFeral) {
        if (entity == null) {
            return false;
        }
        if (!tags.contains("srpcothimmunity")) {
            return false;
        }
        Level world = entity.level();
        int key = tags.getInt("srpcothimmunity");
        if (key == 0 && !ignoreKey) {
            entity.removeEffect(SRPPotions.COTH_E.get());
            return false;
        }
        entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 100, 3, false, false));
        if (!world.isClientSide) {
            SRPNetwork.toAll(new SRPPacketParticle(entity.getX(), entity.getY(), entity.getZ(),
                    entity.getBbWidth(), entity.getBbHeight(), (byte) 1));
        }
        tags.putInt("srpcothimmunity", ++key);
        if (key < 3 && !ignoreKey) {
            return false;
        }
        if (world.isClientSide || list == null || list.length == 0) {
            return false;
        }
        String mobname;
        try {
            net.minecraft.resources.ResourceLocation keyId =
                    net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            mobname = keyId == null ? "" : keyId.toString();
        } catch (Exception e) {
            spawnInsider(entity, world, tags);
            return false;
        }
        boolean flag = true;
        for (String s : list) {
            if (s == null) {
                continue;
            }
            String[] here = s.split(";");
            if (here.length < 2) {
                spawnInsider(entity, world, tags);
                return false;
            }
            if (!here[0].equals(mobname)) {
                continue;
            }
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(here[1]));
            Entity outOne = type == null ? null : type.create(world);
            if (outOne == null) {
                spawnInsider(entity, world, tags);
                return false;
            }
            if (outOne instanceof com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPInfected infected) {
                EntityParasiteBase feral = preferFeral ? infected.getFeral() : null;
                if (feral != null) {
                    infected.discard();
                    feral.moveTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
                    if (finishConverted(world, feral, entity)) {
                        entity.discard();
                    }
                    feral.particleStatus((byte) 7);
                    feral.cannotDespawn(SRPConfig.convertedDespawn);
                } else {
                    com.dhanantry.scapeandrunparasites.world.SRPSaveData.get(world)
                            .addNumberIDDataSpawn(infected.getParasiteIDRegister());
                    infected.moveTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
                    infected.setHost(mobname);
                    if (finishConverted(world, infected, entity)) {
                        entity.discard();
                    }
                    infected.particleStatus((byte) 7);
                    infected.cannotDespawn(SRPConfig.convertedDespawn);
                    if (key >= 10) {
                        infected.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                                SRPPotions.EPEL_E.get(), 600, 0, false, false));
                    }
                }
            } else if (outOne instanceof LivingEntity outLiving) {
                outLiving.moveTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
                if (finishConverted(world, outLiving, entity)) {
                    entity.discard();
                }
            }
            flag = false;
            return true;
        }
        if (flag && !ignoreKey) {
            spawnInsider(entity, world, tags);
        }
        return false;
    }

    /** Inicializa y registra la entidad convertida, copiando nombre personalizado. */
    private static boolean finishConverted(Level world, LivingEntity converted, LivingEntity source) {
        try {
            if (world instanceof ServerLevel serverLevel && converted instanceof Mob mob) {
                mob.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(converted.blockPosition()),
                        MobSpawnType.CONVERSION, null, null);
            }
            if (source.hasCustomName()) {
                converted.setCustomName(source.getCustomName());
                converted.setCustomNameVisible(source.isCustomNameVisible());
            }
            boolean added = world.addFreshEntity(converted);
            if (added) {
                world.levelEvent(1026, converted.blockPosition(), 0);
            }
            return added;
        } catch (Exception e) {
            com.dhanantry.scapeandrunparasites.SRPMain.LOGGER.error("Failed to convert entity", e);
            converted.discard();
            return false;
        }
    }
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

    /**
     * Port de spawnFromList (1.12.2): elige una entrada aleatoria
     * "modid:entidad" (o "modid:entidad;chance") y la invoca en la posicion
     * del invocador.
     */
    public static void spawnFromList(Entity entityin, String[] out, LivingEntity target) {
        if (entityin == null || out == null || out.length == 0 || entityin.level().isClientSide) {
            return;
        }
        Level world = entityin.level();
        String[] entityC = out[world.random.nextInt(out.length)].split(";");
        LivingEntity entityout = createEntityFromName(world, entityC[0]);
        if (entityout == null) {
            return;
        }
        entityout.copyPosition(entityin);
        if (world instanceof ServerLevel serverLevel && entityout instanceof Mob mob) {
            mob.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(entityout.blockPosition()),
                    MobSpawnType.MOB_SUMMONED, null, null);
        }
        world.addFreshEntity(entityout);
        if (target != null && entityout instanceof Mob mob) {
            mob.setTarget(target);
        }
    }

    /**
     * Port de spawnBiomassFromProjectile (1.12.2): paga los puntos al padre,
     * lanza un {@link EntityProjectileBiomass} hacia el centro del objetivo y
     * deja que el proyectil materialice la biomasa al impactar.
     */
    public static boolean spawnBiomassFromProjectile(EntityParasiteBase entityin, String[] out, LivingEntity target) {
        if (entityin == null || out == null || out.length == 0 || entityin.level().isClientSide) {
            return false;
        }
        if (!(entityin instanceof EntityCanSummon father)) {
            return false;
        }
        Level world = entityin.level();
        int index = world.random.nextInt(out.length);
        int limit = 0;
        while (true) {
            if (index >= out.length) {
                index = 0;
                ++limit;
            }
            if (limit == 2) {
                return false;
            }
            String entry = out[index];
            if (entry != null && !entry.isEmpty()) {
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
                    if (father.getTotalParasites() - father.getActualParasites() < points) {
                        ++index;
                        continue;
                    }
                    if (target == null) {
                        return false;
                    }
                    Vec3 look = entityin.getLookAngle();
                    double d2 = target.getX() - (entityin.getX() + look.x);
                    double d3 = target.getBoundingBox().minY + (double) (target.getBbHeight() / 2.0F)
                            - (0.5D + entityin.getY() + (double) (entityin.getBbHeight() / 2.0F));
                    double d4 = target.getZ() - (entityin.getZ() + look.z);
                    EntityProjectileBiomass entityout =
                            new EntityProjectileBiomass(world, entityin, d2, d3, d4);
                    entityout.setPos(entityin.getX() + look.x,
                            entityin.getY() + (double) entityin.getEyeHeight(Pose.STANDING) - 0.2D,
                            entityin.getZ() + look.z);
                    entityout.setParasite(entityC[0], points, 4);
                    father.setActualParasites(points);
                    father.addID(entityout.getId(), points);
                    world.addFreshEntity(entityout);
                    return true;
                }
            }
            ++index;
        }
    }

    /**
     * Port de spawnBiomassFromVomit (1.12.2): crea una {@link EntityBiomass}
     * delante del invocador, comprobando primero que el bloque destino sea aire.
     */
    public static boolean spawnBiomassFromVomit(EntityParasiteBase entityin, String[] out, LivingEntity target) {
        if (entityin == null || out == null || out.length == 0 || entityin.level().isClientSide) {
            return false;
        }
        if (!(entityin instanceof EntityCanSummon father)) {
            return false;
        }
        Level world = entityin.level();
        int index = world.random.nextInt(out.length);
        int limit = 0;
        while (true) {
            if (index >= out.length) {
                index = 0;
                ++limit;
            }
            if (limit == 2) {
                return false;
            }
            String entry = out[index];
            if (entry != null && !entry.isEmpty()) {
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
                    if (father.getTotalParasites() - father.getActualParasites() < points) {
                        ++index;
                        continue;
                    }
                    EntityBiomass entityout = new EntityBiomass(world, entityin, target);
                    entityout.moveTo(entityin.getX(), entityin.getY(), entityin.getZ(),
                            entityin.getYRot(), entityin.getXRot());
                    float yawVelocity = entityin.getYRot() - entityin.yRotO;
                    float angle = entityin.getYRot() * ((float) Math.PI / 180.0F) - yawVelocity * 0.01F;
                    float f19 = Mth.sin(angle);
                    float f16 = Mth.cos(0.17453292F);
                    float f4 = Mth.cos(angle);
                    double spawnX = entityin.getX() + -1.0D * (double) (f19 * 3.0F * f16);
                    double spawnY = entityin.getY() + (double) entityin.getEyeHeight(Pose.STANDING);
                    double spawnZ = entityin.getZ() - -1.0D * (double) (f4 * 3.0F * f16);
                    if (!world.getBlockState(BlockPos.containing(spawnX, spawnY, spawnZ)).isAir()) {
                        entityout.discard();
                        return false;
                    }
                    entityout.setPos(spawnX, spawnY, spawnZ);
                    entityout.setYRot(entityin.getYRot());
                    entityout.setFuse(80);
                    entityout.setParasite(entityC[0], points);
                    entityout.setSkin(entityin instanceof EntityCanra ? 5 : 6);
                    father.setActualParasites(points);
                    father.addID(entityout.getId(), points);
                    if (entityin.isOnFire()) {
                        entityout.setSecondsOnFire(8);
                    }
                    world.addFreshEntity(entityout);
                    return true;
                }
            }
            ++index;
        }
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
     * Port 1.20.1 de ParasiteEventEntity.checkColony (1.12.2).
     *
     * Cuando un parasito muere cerca de una colonia (o por la probabilidad que
     * otorga el efecto LINK), la colonia "aprende" el tipo de dano que mas
     * sufrio la criatura. Si la criatura nacio de una colonia, sus puntos de
     * resistencia se descuentan del contador global antes de registrar el tipo
     * mas comun, de modo que la colonia no acumula infinitamente el mismo dano.
     *
     * @param world mundo de la entidad
     * @param cause fuente de dano de la muerte (no usada por la logica original)
     * @param in    parasito que murio
     */
    public static void checkColony(Level world, DamageSource cause, EntityPMalleable in) {
        checkColony(world, cause, (EntityParasiteBase) in);
    }

    /**
     * Variante para la jerarquia aplanada de esta migracion: las entidades
     * concretas heredan directamente de {@link EntityParasiteBase}. Mantiene la
     * misma logica que la version 1.12.2.
     */
    public static void checkColony(Level world, DamageSource cause, EntityParasiteBase in) {
        if (in == null || in.isOnFire() || !SRPConfigWorld.coloniesActivated) {
            return;
        }
        if (ParasiteEventWorld.numberofColonies(world) <= 0) {
            return;
        }
        double chance = 0.0;
        if (in.hasEffect(SRPPotions.LINK_E.get())) {
            net.minecraft.world.effect.MobEffectInstance link = in.getEffect(SRPPotions.LINK_E.get());
            chance = (double) (link.getAmplifier() + 1) * SRPConfigSystems.adapsChance;
        }
        if (ParasiteEventWorld.rangeOfColony(world, in.blockPosition(), true) == null
                && world.random.nextDouble() >= chance) {
            return;
        }
        SRPWorldData data = SRPWorldData.get(world);
        if (in.colonySpawned) {
            in.removeCommonDamage(data.getMostCommonDamageS(), data.getMostCommonDamageI());
        }
        String da = in.getMostCommonDamage();
        if (da == null) {
            return;
        }
        data.addGlobalResistance(da);
        // Marcador visual de colonia (tipo 4 en SRPPacketParticle): 24 nubes
        // verdes alrededor del parasito que murio.
        if (!world.isClientSide) {
            try {
                SRPNetwork.toAll(new SRPPacketParticle(in.getX(), in.getY(), in.getZ(),
                        in.getBbWidth(), in.getBbHeight(), (byte) 4));
            } catch (Exception ignored) {
                // sin red disponible: la logica de datos ya se aplico
            }
        }
    }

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