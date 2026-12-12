package com.dhanantry.scapeandrunparasites.world.gen;

import com.dhanantry.scapeandrunparasites.world.gen.structure.WorldGenStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;

/**
 * Migracion de WorldGenCustomStructures a 1.20.1.
 *
 * En 1.12.2 era un IWorldGenerator; en 1.20.1 el worldgen es data-driven y las
 * estructuras NBT se colocan desde las features con
 * {@link #generateInPosition}. Se conserva el helper estatico con el mismo
 * desplazamiento (pos - offset) que el original.
 */
public class WorldGenCustomStructures {
    public WorldGenCustomStructures() {
    }

    public static void generateInPosition(WorldGenStructure generator, RandomSource random,
                                          WorldGenLevel world, BlockPos pos, int offset) {
        generator.generate(world, random, new BlockPos(pos.getX() - offset, pos.getY(), pos.getZ() - offset));
    }
}