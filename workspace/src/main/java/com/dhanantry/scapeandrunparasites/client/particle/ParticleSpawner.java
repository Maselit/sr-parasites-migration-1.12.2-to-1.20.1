package com.dhanantry.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

import java.util.Random;

/**
 * Migracion de ParticleSpawner (1.12.2) a 1.20.1.
 *
 * 1.12.2 registraba particulas propias (ParticleFog, ParticleRGBSmoke,
 * ParticleMultipleGore...) en el EffectRenderer. El registro de particulas
 * custom queda fuera de este lote, asi que aqui se usan los proveedores
 * vanilla mas cercanos a cada una de las particulas del mod.
 *
 * IMPORTANTE: esta clase es de cliente. Solo debe invocarse desde codigo que
 * corre en el cliente (SRPPacketParticle lo hace dentro de DistExecutor / Dist.CLIENT).
 */
public final class ParticleSpawner {

    private static final float DUST_SCALE = 1.5f;

    private ParticleSpawner() {
    }

    /**
     * Resuelve el proveedor vanilla equivalente a la particula del mod.
     *
     * @param r,g,b color RGB (0-255) usado por GCLOUD; (0,0,0) significa "sin color".
     */
    public static ParticleOptions getParticleOptions(SRPEnumParticle type, int r, int g, int b) {
        if (type == null) {
            return null;
        }
        switch (type) {
            case GCLOUD:
                if (r != 0 || g != 0 || b != 0) {
                    // Polvo coloreado: sustituto del ParticleRGBSmoke original.
                    return new DustParticleOptions(new Vector3f(
                            clamp01(r / 255.0f), clamp01(g / 255.0f), clamp01(b / 255.0f)), DUST_SCALE);
                }
                return ParticleTypes.CLOUD;
            case GSPLASH:
                return ParticleTypes.SPLASH;
            case RHAPPY:
                return ParticleTypes.HAPPY_VILLAGER;
            case BIOMASS:
                return ParticleTypes.CRIT;
            case FOG:
                return ParticleTypes.CAMPFIRE_COSY_SMOKE;
            case SPORE:
                return ParticleTypes.SPORE_BLOSSOM_AIR;
            case EEN:
                return ParticleTypes.END_ROD;
            default:
                return null;
        }
    }

    /** Variante segura para el servidor dedicado: no hace nada si el nivel no es de cliente. */
    public static void spawnParticle(Level level, SRPEnumParticle type, double x, double y, double z,
                                     double mx, double my, double mz, int... args) {
        if (level == null || type == null || !level.isClientSide) {
            return;
        }
        int r = args != null && args.length > 0 ? args[0] : 0;
        int g = args != null && args.length > 1 ? args[1] : 0;
        int b = args != null && args.length > 2 ? args[2] : 0;
        ParticleOptions options = getParticleOptions(type, r, g, b);
        if (options == null) {
            return;
        }
        level.addParticle(options, x, y, z, mx, my, mz);
    }

    /**
     * Variante historica (entidad): emite una particula con un pequeno spread
     * aleatorio dentro de la hitbox de la entidad.
     */
    public static void spawnParticle(SRPEnumParticle type, Random rand, Entity entity) {
        if (entity == null) {
            return;
        }
        Random rnd = rand != null ? rand : new Random();
        float width = entity.getBbWidth();
        float height = entity.getBbHeight();
        double x = entity.getX() + (double) (rnd.nextFloat() * width * 2.0f) - (double) width;
        double y = entity.getY() + 0.5 + (double) (rnd.nextFloat() * height);
        double z = entity.getZ() + (double) (rnd.nextFloat() * width * 2.0f) - (double) width;
        spawnParticle(entity.level(), type, x, y, z, 0.0, 0.0, 0.0);
    }

    /**
     * Variante historica (xyz). Resuelve el nivel del cliente de forma perezosa;
     * nunca se invoca en el servidor dedicado (ver SRPPacketParticle).
     */
    public static void spawnParticle(SRPEnumParticle type, double x, double y, double z,
                                     double mx, double my, double mz, int... args) {
        spawnParticle(clientLevel(), type, x, y, z, mx, my, mz, args);
    }

    private static Level clientLevel() {
        Minecraft mc = Minecraft.getInstance();
        return mc == null ? null : mc.level;
    }

    private static float clamp01(float value) {
        if (value < 0.0f) {
            return 0.0f;
        }
        return value > 1.0f ? 1.0f : value;
    }
}
