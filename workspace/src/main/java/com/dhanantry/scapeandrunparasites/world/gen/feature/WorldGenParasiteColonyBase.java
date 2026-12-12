package com.dhanantry.scapeandrunparasites.world.gen.feature;

import com.dhanantry.scapeandrunparasites.block.BlockBase;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteBush;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteRubble;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteStain;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Migracion de WorldGenParasiteColonyBase a 1.20.1 (abstract Feature).
 */
public abstract class WorldGenParasiteColonyBase extends Feature<NoneFeatureConfiguration> {
    protected int type;
    protected BlockState floor = SRPBlocks.ParasiteStain.get().defaultBlockState()
            .setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.DIRT);
    protected BlockState tacle = SRPBlocks.ParasiteStain.get().defaultBlockState()
            .setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER);
    protected BlockState wall = SRPBlocks.ParasiteRubbleDense.get().defaultBlockState()
            .setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL);
    protected BlockState floorColony = SRPBlocks.ParasiteRubble.get().defaultBlockState()
            .setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FLESH);

    public WorldGenParasiteColonyBase() {
        this(false, 1);
    }

    public WorldGenParasiteColonyBase(boolean notify, int stage) {
        super(NoneFeatureConfiguration.CODEC);
        this.type = stage;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return false; // abstract base; subclasses implement
    }

    protected void placeBlock(WorldGenLevel worldIn, BlockPos pos, BlockState state) {
        worldIn.setBlock(pos, state, 3);
    }

    protected void placeVine(WorldGenLevel worldIn, BlockPos pos) {
        worldIn.setBlock(pos, SRPBlocks.ParasiteBush.get().defaultBlockState()
                .setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE), 3);
    }

    protected void placeReplacement(WorldGenLevel worldIn, BlockPos pos, BlockState in) {
        worldIn.setBlock(pos, in, 3);
    }

    protected BlockPos getDirectionRoot(BlockPos center, int direction, int times) {
        switch (direction) {
            case 0: return center.north(times);
            case 1: return center.east(times);
            case 2: return center.south(times);
            default: return center.west(times);
        }
    }

    protected BlockPos placeColumn(WorldGenLevel worldIn, BlockPos pos, int in, RandomSource rand, double extraChance, BlockState state) {
        int current;
        int atm = current = pos.getY();
        int times = 0;
        BlockPos newPos = pos;
        while (current < atm + in) {
            this.placeBlock(worldIn, newPos, state);
            newPos = newPos.below();
            ++current;
            ++times;
        }
        this.placeBlock(worldIn, newPos, state);
        return newPos;
    }

    protected BlockPos directionToGrow(BlockPos atm, int choice, boolean sideCurse) {
        if (sideCurse) {
            switch (choice) {
                case 0: return atm.north().east();
                case 1: return atm.north().west();
                case 10: return atm.east().south();
                case 11: return atm.east().north();
                case 20: return atm.south().west();
                case 21: return atm.south().east();
                case 30: return atm.west().north();
                default: return atm.west().south();
            }
        }
        switch (choice) {
            case 0: return atm.north();
            case 1: return atm.east();
            case 3: return atm.west();
            default: return atm.south();
        }
    }

    protected void addVines(WorldGenLevel worldIn, BlockPos position, RandomSource rand, int longer) {
        if (worldIn.getBlockState(position).getBlock() != Blocks.AIR) {
            return;
        }
        this.placeVine(worldIn, position);
        int chance = longer;
        while (worldIn.getBlockState(position.below()).getBlock() == Blocks.AIR
                && worldIn.getBlockState(position.below(2)).getBlock() == Blocks.AIR) {
            if (rand.nextInt(chance) == 0) {
                return;
            }
            position = position.below();
            this.placeVine(worldIn, position);
            --chance;
        }
    }

    protected void replaceLayer(WorldGenLevel worldIn, BlockPos position, int range, BlockState toReplace, BlockState in) {
        int xx = position.getX();
        int zz = position.getZ();
        int yy = position.getY();
        for (int x = xx - range; x <= xx + range; ++x) {
            for (int z = zz - range; z <= zz + range; ++z) {
                BlockPos neww = new BlockPos(x, yy, z);
                if (!worldIn.getBlockState(neww).equals(toReplace)) continue;
                this.placeReplacement(worldIn, neww, in);
            }
        }
    }

    protected void addFloor(WorldGenLevel worldIn, BlockPos position, int range, boolean fill) {
        BlockPos atm;
        if (fill) {
            this.placeReplacement(worldIn, position, this.floorColony);
        }
        int offsetN = 2;
        BlockPos atm2 = position.north();
        while (!(worldIn.getBlockState(atm2).getBlock() instanceof BlockBase)) {
            this.placeReplacement(worldIn, atm2, this.floorColony);
            this.genFloorFloor(worldIn, atm2.below(), 15, fill);
            this.placeReplacement(worldIn, atm2.south(offsetN), this.floorColony);
            this.genFloorFloor(worldIn, atm2.south(offsetN).below(), 15, fill);
            atm2 = atm2.north();
            offsetN += 2;
        }
        BlockPos here = position.east(1);
        while (!(worldIn.getBlockState(here).getBlock() instanceof BlockBase)) {
            int offsetN2 = 2;
            atm = here.north();
            while (!(worldIn.getBlockState(atm).getBlock() instanceof BlockBase)) {
                this.placeReplacement(worldIn, atm, this.floorColony);
                this.genFloorFloor(worldIn, atm.below(), 15, fill);
                this.placeReplacement(worldIn, atm.south(offsetN2), this.floorColony);
                this.genFloorFloor(worldIn, atm.south(offsetN2).below(), 15, fill);
                atm = atm.north();
                offsetN2 += 2;
            }
            this.placeReplacement(worldIn, here, this.floorColony);
            this.genFloorFloor(worldIn, here.below(), 15, fill);
            here = here.east();
        }
        here = position.west(1);
        while (!(worldIn.getBlockState(here).getBlock() instanceof BlockBase)) {
            int offsetN3 = 2;
            atm = here.north();
            while (!(worldIn.getBlockState(atm).getBlock() instanceof BlockBase)) {
                this.placeReplacement(worldIn, atm, this.floorColony);
                this.genFloorFloor(worldIn, atm.below(), 15, fill);
                this.placeReplacement(worldIn, atm.south(offsetN3), this.floorColony);
                this.genFloorFloor(worldIn, atm.south(offsetN3).below(), 15, fill);
                atm = atm.north();
                offsetN3 += 2;
            }
            this.placeReplacement(worldIn, here, this.floorColony);
            this.genFloorFloor(worldIn, here.below(), 15, fill);
            here = here.west();
        }
        if (!fill) {
            this.addFloorSpace(worldIn, position);
        }
    }

    private void genFloorFloor(WorldGenLevel worldIn, BlockPos position, int range, boolean fill) {
        if (fill) {
            BlockPos filler = position;
            while ((worldIn.getBlockState(filler).getBlock() == Blocks.AIR
                    || worldIn.getBlockState(filler).getBlock() == SRPBlocks.ParasiteBush.get()
                    || worldIn.getBlockState(filler).getBlock() instanceof LeavesBlock
                    || worldIn.getBlockState(filler).getBlock() instanceof BushBlock) && range > 0) {
                this.placeReplacement(worldIn, filler, this.floor);
                filler = filler.below();
                --range;
            }
        }
    }

    private void addFloorSpace(WorldGenLevel worldIn, BlockPos position) {
        int xx = position.getX();
        int zz = position.getZ();
        int yy = position.getY();
        int range = 1;
        for (int x = xx - range; x <= xx + range; ++x) {
            for (int z = zz - range; z <= zz + range; ++z) {
                BlockPos neww = new BlockPos(x, yy, z);
                if (!worldIn.getBlockState(neww).equals(this.floorColony)) continue;
                this.placeReplacement(worldIn, neww, Blocks.AIR.defaultBlockState());
            }
        }
    }

    protected void addMobSpawner(WorldGenLevel worldIn, BlockPos position, int type, double chance) {
    }
}
