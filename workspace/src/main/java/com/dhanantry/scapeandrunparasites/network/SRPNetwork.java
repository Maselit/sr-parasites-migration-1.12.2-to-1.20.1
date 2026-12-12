package com.dhanantry.scapeandrunparasites.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import com.dhanantry.scapeandrunparasites.SRPMain;
import net.minecraft.server.level.ServerLevel;

/**
 * Migracion de SRPPacketHandler (SimpleNetworkWrapper -&gt; SimpleChannel).
 */
public class SRPNetwork
{
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
        .named(new ResourceLocation(SRPMain.MODID, "main"))
        .networkProtocolVersion(() -> PROTOCOL)
        .clientAcceptedVersions(PROTOCOL::equals)
        .serverAcceptedVersions(PROTOCOL::equals)
        .simpleChannel();

    private static int id = 0;

    public static void register() {
        CHANNEL.registerMessage(id++, SRPPacketBiomeChange.class,
            SRPPacketBiomeChange::encode,
            SRPPacketBiomeChange::decode,
            SRPPacketBiomeChange::handle);
        CHANNEL.registerMessage(id++, SRPPacketCompass.class,
            SRPPacketCompass::encode,
            SRPPacketCompass::decode,
            SRPPacketCompass::handle);
        CHANNEL.registerMessage(id++, SRPPacketEntityBodyHit.class,
            SRPPacketEntityBodyHit::encode,
            SRPPacketEntityBodyHit::decode,
            SRPPacketEntityBodyHit::handle);
        CHANNEL.registerMessage(id++, SRPPacketEntityBodyDead.class,
            SRPPacketEntityBodyDead::encode,
            SRPPacketEntityBodyDead::decode,
            SRPPacketEntityBodyDead::handle);
        CHANNEL.registerMessage(id++, SRPPacketParticle.class,
            SRPPacketParticle::encode,
            SRPPacketParticle::decode,
            SRPPacketParticle::handle);
    }

    public static void toDimension(ServerLevel level, SRPPacketBiomeChange msg) {
        CHANNEL.send(PacketDistributor.DIMENSION.with(() -> level.dimension()), msg);
    }

    /** Equivalente a SRPMain.network.sendToAll(...) de 1.12.2. */
    public static void toAll(SRPPacketParticle msg) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), msg);
    }

    /** Envia el efecto de particulas solo a los jugadores de esa dimension. */
    public static void toDimension(ServerLevel level, SRPPacketParticle msg) {
        CHANNEL.send(PacketDistributor.DIMENSION.with(() -> level.dimension()), msg);
    }
}
