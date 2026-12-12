package com.dhanantry.scapeandrunparasites.world.gen.feature;

import com.dhanantry.scapeandrunparasites.block.BlockColonyCore;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.dhanantry.scapeandrunparasites.block.BlockParasiteStain;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Migracion de WorldGenParasiteColonyCore a 1.20.1 (Feature).
 */
public class WorldGenParasiteColonyCore extends WorldGenParasiteColonyBase {
    public WorldGenParasiteColonyCore() {
        super();
    }

    public WorldGenParasiteColonyCore(boolean notify) {
        super(notify, 1);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource rand = context.random();
        BlockPos position = context.origin();
        int core = 1;
        switch (core) {
            case 1: {
                this.placeDirt(level, position.below());
                this.placeCore(level, position, core);
                BlockPos helper = position;
                for (int i = 0; i <= 3; ++i) {
                    int o;
                    helper = this.directionToGrow(position, i, false);
                    if (!level.getBlockState(helper.below()).isCollisionShapeFullBlock(level, helper.below())) {
                        this.placeTrunk(level, helper.below());
                    }
                    this.placeTrunk(level, helper);
                    BlockPos rootH = helper;
                    for (o = 0; o < 2; ++o) {
                        helper = o == 0 ? this.directionToGrow(rootH, (i + 1) % 4, false) : this.directionToGrow(rootH, (i + 3) % 4, false);
                        if (!level.getBlockState(helper.below()).isCollisionShapeFullBlock(level, helper.below())) {
                            this.placeTrunk(level, helper.below());
                        }
                        this.placeTrunk(level, helper);
                    }
                    helper = this.directionToGrow(rootH, i, false);
                    if (!level.getBlockState(helper.below()).isCollisionShapeFullBlock(level, helper.below())) {
                        this.placeTrunk(level, helper.below());
                    }
                    this.placeTrunk(level, helper);
                    rootH = helper;
                    for (o = 0; o < 2; ++o) {
                        helper = o == 0 ? this.directionToGrow(rootH, (i + 1) % 4, false) : this.directionToGrow(rootH, (i + 3) % 4, false);
                        if (!level.getBlockState(helper.below()).isCollisionShapeFullBlock(level, helper.below())) {
                            this.placeTrunk(level, helper.below());
                        }
                        this.placeTrunk(level, helper);
                    }
                    helper = this.directionToGrow(rootH, i, false);
                    if (!level.getBlockState(helper.below()).isCollisionShapeFullBlock(level, helper.below())) {
                        this.placeTrunk(level, helper.below());
                    }
                    this.placeTrunk(level, helper);
                }
                position = position.above();
                this.placeTrunk(level, position);
                this.placePeri(level, position);
                position = position.above();
                this.placeTrunk(level, position);
                break;
            }
            case 2: {
                break;
            }
            case 3: {
                break;
            }
        }
        return true;
    }

    private void placeTen(WorldGenLevel worldIn, BlockPos pos) {
        worldIn.setBlock(pos, SRPBlocks.ParasiteStain.get().defaultBlockState()
                .setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER), 3);
    }

    private void placeTrunk(WorldGenLevel worldIn, BlockPos pos) {
        worldIn.setBlock(pos, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState()
                .setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.COLONY), 3);
    }

    private void placeCore(WorldGenLevel worldIn, BlockPos pos, int stage) {
        worldIn.setBlock(pos, SRPBlocks.ColonyHeart.get().defaultBlockState()
                .setValue(BlockColonyCore.ACTIVE, stage), 3);
    }

    private void placeDirt(WorldGenLevel worldIn, BlockPos pos) {
        worldIn.setBlock(pos, SRPBlocks.ParasiteStain.get().defaultBlockState(), 3);
    }

    private void placeLiquid(WorldGenLevel worldIn, BlockPos pos) {
        worldIn.setBlock(pos, SRPBlocks.DeadBlood.get().defaultBlockState(), 3);
    }

    protected BlockPos getDirectionRoot(BlockPos center, int direction, int times) {
        switch (direction) {
            case 0: return center.north(times);
            case 1: return center.east(times);
            case 2: return center.south(times);
            default: return center.west(times);
        }
    }

    private BlockPos placeColumn(WorldGenLevel worldIn, BlockPos pos, int in, RandomSource rand, double extraChance) {
        int current;
        int atm = current = pos.getY();
        int times = 0;
        BlockPos newPos = pos;
        while (current < atm + in) {
            this.placeTen(worldIn, newPos);
            newPos = newPos.below();
            ++current;
            ++times;
        }
        this.placeTen(worldIn, newPos);
        return newPos;
    }

    private void placePeri(WorldGenLevel worldIn, BlockPos position) {
        BlockPos helper = position;
        for (int i = 0; i <= 3; ++i) {
            helper = this.directionToGrow(position, i, false);
            if (!worldIn.getBlockState(helper.below()).isCollisionShapeFullBlock(worldIn, helper.below())) {
                this.placeTrunk(worldIn, helper.below());
            }
            this.placeTrunk(worldIn, helper);
            BlockPos rootH = helper;
            for (int o = 0; o < 2; ++o) {
                helper = o == 0 ? this.directionToGrow(rootH, (i + 1) % 4, false) : this.directionToGrow(rootH, (i + 3) % 4, false);
                if (!worldIn.getBlockState(helper.below()).isCollisionShapeFullBlock(worldIn, helper.below())) {
                    this.placeTrunk(worldIn, helper.below());
                }
                this.placeTrunk(worldIn, helper);
            }
        }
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

    private void positionSides(int choice) {
    }
}
