package com.dhanantry.scapeandrunparasites.network;

import com.dhanantry.scapeandrunparasites.client.particle.ParticleSpawner;
import com.dhanantry.scapeandrunparasites.client.particle.SRPEnumParticle;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.Random;
import java.util.function.Supplier;

/**
 * Migracion de SRPPacketParticle (1.12.2 SimpleNetworkWrapper -> 1.20.1 SimpleChannel).
 *
 * El servidor envia posicion + hitbox + un "tipo" de efecto; el cliente expande
 * ese tipo en un lote de particulas (ver {@link #spawnClientParticles()}).
 *
 * Tipos portados del original:
 *  1  -> 1x GSPLASH
 *  2  -> 4x GCLOUD
 *  3  -> 6x RHAPPY
 *  4  -> 24x GCLOUD con color (125,227,118)  (marcador de colonia)
 *  5  -> sin efecto
 *  10 -> 3x GSPLASH + gore GSPLASH + GCLOUD(127,0,0)
 *  11 -> gore GSPLASH + GCLOUD(127,0,0) (mas denso)
 */
public class SRPPacketParticle {
    private final double x;
    private final double y;
    private final double z;
    private final float width;
    private final float height;
    private final byte type;
    private final int[] args;

    public SRPPacketParticle(double x, double y, double z, float width, float height, int type) {
        this(x, y, z, width, height, type, new int[0]);
    }

    public SRPPacketParticle(double x, double y, double z, float width, float height, int type, int... args) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.width = width;
        this.height = height;
        this.type = (byte) type;
        this.args = args == null ? new int[0] : args;
    }

    public double getX() { return this.x; }
    public double getY() { return this.y; }
    public double getZ() { return this.z; }
    public float getWidth() { return this.width; }
    public float getHeight() { return this.height; }
    public byte getType() { return this.type; }
    public int[] getArgs() { return this.args; }

    public static void encode(SRPPacketParticle msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeFloat(msg.width);
        buf.writeFloat(msg.height);
        buf.writeByte(msg.type);
        buf.writeVarInt(msg.args.length);
        for (int arg : msg.args) {
            buf.writeInt(arg);
        }
    }

    public static SRPPacketParticle decode(FriendlyByteBuf buf) {
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        float width = buf.readFloat();
        float height = buf.readFloat();
        byte type = buf.readByte();
        int count = buf.readVarInt();
        int[] args = new int[Math.max(0, Math.min(count, 64))];
        for (int i = 0; i < args.length; i++) {
            args[i] = buf.readInt();
        }
        return new SRPPacketParticle(x, y, z, width, height, type, args);
    }

    public static void handle(SRPPacketParticle msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        // Este paquete es servidor -> cliente: en el servidor dedicado no debe
        // tocarse ninguna clase de cliente (ParticleSpawner/Minecraft).
        if (context.getDirection().getReceptionSide().isClient()) {
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> msg.spawnClientParticles()));
        }
        context.setPacketHandled(true);
    }

    /** Expansion del tipo de paquete en particulas. Solo se ejecuta en el cliente. */
    private void spawnClientParticles() {
        Random rand = new Random();
        switch (this.type) {
            case 1:
                this.spawnParticles(SRPEnumParticle.GSPLASH, rand, 0, 0, 0);
                break;
            case 2:
                for (int i = 0; i <= 3; ++i) {
                    this.spawnParticles(SRPEnumParticle.GCLOUD, rand, 0, 0, 0);
                }
                break;
            case 3:
                for (int i = 0; i <= 5; ++i) {
                    this.spawnParticles(SRPEnumParticle.RHAPPY, rand, 0, 0, 0);
                }
                break;
            case 4:
                for (int i = 0; i <= 23; ++i) {
                    this.spawnParticles(SRPEnumParticle.GCLOUD, rand, 125, 227, 118);
                }
                break;
            case 5:
                break;
            case 10:
                this.spawnParticles(SRPEnumParticle.GSPLASH, rand, 0, 0, 0);
                this.spawnParticles(SRPEnumParticle.GSPLASH, rand, 0, 0, 0);
                this.spawnParticles(SRPEnumParticle.GSPLASH, rand, 0, 0, 0);
                for (int i = 0; i <= 20; ++i) {
                    if (i % 5 != 0) {
                        continue;
                    }
                    this.spawnParticlesGore(rand, SRPEnumParticle.GSPLASH, 0, -1, -1);
                }
                for (int i = 0; i <= 20; ++i) {
                    if (i % 5 != 0) {
                        continue;
                    }
                    this.spawnParticles(SRPEnumParticle.GCLOUD, rand, 127, 0, 0);
                }
                break;
            case 11:
                for (int i = 0; i <= 160; ++i) {
                    if (i % 5 != 0) {
                        continue;
                    }
                    this.spawnParticlesGore(rand, SRPEnumParticle.GSPLASH, 0, -1, -1);
                }
                for (int i = 0; i <= 60; ++i) {
                    if (i % 5 != 0) {
                        continue;
                    }
                    this.spawnParticles(SRPEnumParticle.GCLOUD, rand, 127, 0, 0);
                }
                break;
            default:
                break;
        }
    }

    private void spawnParticles(SRPEnumParticle particleType, Random rand, int r, int g, int b) {
        double d0 = rand.nextGaussian() * 0.02;
        double d1 = rand.nextGaussian() * 0.02;
        double d2 = rand.nextGaussian() * 0.02;
        ParticleSpawner.spawnParticle(particleType,
                this.x + (double) (rand.nextFloat() * this.width * 2.0f) - (double) this.width,
                this.y + 0.5 + (double) (rand.nextFloat() * this.height),
                this.z + (double) (rand.nextFloat() * this.width * 2.0f) - (double) this.width,
                d0, d1, d2, r, g, b);
    }

    private void spawnParticlesGore(Random ran, SRPEnumParticle particleType, int r, int g, int b) {
        this.spawnParticlesGore(ran, particleType, r, g, b, 1.0, 4.0);
    }

    private void spawnParticlesGore(Random ran, SRPEnumParticle particleType, int r, int g, int b,
                                    double xF, double yF) {
        Random rand = new Random();
        double d0 = (float) this.x + rand.nextFloat();
        double d1 = (float) this.y + rand.nextFloat();
        double d2 = (float) this.z + rand.nextFloat();
        double d3 = d0 - this.x;
        double d4 = d1 - this.y;
        double d5 = d2 - this.z;
        double d6 = Mth.sqrt((float) (d3 * d3 + d4 * d4 + d5 * d5));
        d3 /= d6;
        d4 /= d6;
        d5 /= d6;
        double d7 = 0.5 / (d6 / 4.0 + 0.1);
        d7 *= (double) (rand.nextFloat() * rand.nextFloat() + 0.3f);
        d3 = d3 * d7 * xF;
        d4 = d4 * d7 * yF;
        d5 = d5 * d7 * xF;
        d3 = Math.min(d3, 0.2) * (Math.random() * 2.0 - 1.0);
        d4 = Math.min(d4, 0.6) * (Math.random() * 2.0 - 1.0);
        d5 = Math.min(d5, 0.2) * (Math.random() * 2.0 - 1.0);
        ParticleSpawner.spawnParticle(particleType, this.x, this.y + 0.2 + 1.0, this.z, d3, d4, d5, r, g, b);
    }
}
