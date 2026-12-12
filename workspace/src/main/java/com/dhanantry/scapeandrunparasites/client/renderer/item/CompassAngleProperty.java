package com.dhanantry.scapeandrunparasites.client.renderer.item;

import com.dhanantry.scapeandrunparasites.item.ItemNodeColonyCompass;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Port 1.20.1 del IItemPropertyGetter "angle" de ItemNodeColonyCompass (1.12.2).
 *
 * Orientacion hacia el corazon de colonia mas cercano (BlockPos estatico
 * actualizado por SRPPacketCompass), con el mismo wobble que la brujula vanilla
 * y soporte para item frames.
 */
public class CompassAngleProperty implements ClampedItemPropertyFunction {
    private double rotation;
    private double rota;
    private long lastUpdateTick;

    @Override
    public float unclampedCall(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
        boolean framed = entity == null && stack.isFramed();
        if (entity == null && !framed) {
            return 0.0F;
        }
        boolean flag = entity != null;
        Entity holder = flag ? entity : stack.getFrame();
        if (holder == null) {
            return 0.0F;
        }
        if (level == null) {
            level = holder.level() instanceof ClientLevel clientLevel ? clientLevel : null;
        }
        if (level == null) {
            return 0.0F;
        }
        double d0;
        if (level.dimension() == Level.OVERWORLD) {
            double d1 = flag ? (double) holder.getYRot() : (double) getFrameRotation((ItemFrame) holder);
            d1 = Mth.positiveModulo(d1 / 360.0D, 1.0D);
            double d2 = getSpawnToAngle(level, holder) / (Math.PI * 2);
            d0 = 0.5D - (d1 - 0.25D - d2);
        } else {
            d0 = Math.random();
        }
        if (flag) {
            d0 = this.wobble(level, d0);
        }
        return Mth.positiveModulo((float) d0, 1.0F);
    }

    private double wobble(Level level, double target) {
        if (level.getGameTime() != this.lastUpdateTick) {
            this.lastUpdateTick = level.getGameTime();
            double d0 = target - this.rotation;
            d0 = Mth.positiveModulo(d0 + 0.5D, 1.0D) - 0.5D;
            this.rota += d0 * 0.1D;
            this.rota *= 0.8D;
            this.rotation = Mth.positiveModulo(this.rotation + this.rota, 1.0D);
        }
        return this.rotation;
    }

    private static double getFrameRotation(ItemFrame frame) {
        return Mth.wrapDegrees(180 + frame.getDirection().get2DDataValue() * 90);
    }

    private static double getSpawnToAngle(Level level, Entity entity) {
        BlockPos origin = ItemNodeColonyCompass.orig;
        if (origin == null) {
            return level.random.nextDouble();
        }
        return Math.atan2((double) origin.getZ() - entity.getZ(), (double) origin.getX() - entity.getX());
    }
}