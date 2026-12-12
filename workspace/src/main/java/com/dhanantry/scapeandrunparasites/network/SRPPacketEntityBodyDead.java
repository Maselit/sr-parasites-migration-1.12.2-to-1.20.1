package com.dhanantry.scapeandrunparasites.network;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Migracion de SRPPacketEntityBodyDead (1.12.2): notifica al cliente que una
 * parte del cuerpo (cabeza SIV) ha muerto.
 */
public class SRPPacketEntityBodyDead {
    private final int targetId;
    private final int partId;

    public SRPPacketEntityBodyDead(int targetId, int partId) {
        this.targetId = targetId;
        this.partId = partId;
    }

    public static void encode(SRPPacketEntityBodyDead msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.targetId);
        buf.writeVarInt(msg.partId);
    }

    public static SRPPacketEntityBodyDead decode(FriendlyByteBuf buf) {
        return new SRPPacketEntityBodyDead(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(SRPPacketEntityBodyDead msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level == null) {
                return;
            }
            Entity target = minecraft.level.getEntity(msg.targetId);
            if (target instanceof EntityBodyParts parts) {
                parts.setBodyPartDead(msg.partId);
            }
        });
        context.setPacketHandled(true);
    }
}