package com.dhanantry.scapeandrunparasites.network;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Migracion de SRPPacketEntityBodyHit (1.12.2): el cliente envia este paquete
 * cuando golpea una parte del cuerpo (cabeza SIV) y el servidor aplica el dano
 * al padre a traves de {@link EntityBodyParts#attackEntityBodyFrom}.
 */
public class SRPPacketEntityBodyHit {
    private final int targetId;
    private final int partId;

    public SRPPacketEntityBodyHit(int targetId, int partId) {
        this.targetId = targetId;
        this.partId = partId;
    }

    public static void encode(SRPPacketEntityBodyHit msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.targetId);
        buf.writeVarInt(msg.partId);
    }

    public static SRPPacketEntityBodyHit decode(FriendlyByteBuf buf) {
        return new SRPPacketEntityBodyHit(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(SRPPacketEntityBodyHit msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            Entity target = player.serverLevel().getEntity(msg.targetId);
            if (!(target instanceof EntityBodyParts parts)) {
                return;
            }
            float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float cooled = player.getAttackStrengthScale(0.0F) * damage;
            parts.attackEntityBodyFrom(player.damageSources().playerAttack(player), cooled, msg.partId, true);
        });
        context.setPacketHandled(true);
    }
}