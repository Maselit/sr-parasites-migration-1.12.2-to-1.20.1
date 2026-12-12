package com.dhanantry.scapeandrunparasites.world.gen.feature;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteRubble;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Migracion de WorldGenParasiteColonyB2 a 1.20.1 (Feature).
 */
public class WorldGenParasiteColonyB2 extends WorldGenParasiteColonyBase {
    public WorldGenParasiteColonyB2() {
        super();
    }

    public WorldGenParasiteColonyB2(boolean notify, int stage) {
        super(notify, stage);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource rand = context.random();
        BlockPos position = context.origin();
        BlockPos layer = position;
        BlockPos helper = position;
        this.placeWallsFour(level, position.below(3), 3, rand, 1, this.floorColony);
        this.addFloor(level, position.below(1), 10, true);
        this.placeBlock(level, helper.below(), this.floor);
        for (int i = 0; i <= 3; ++i) {
            BlockPos rootH = helper = this.getDirectionRoot(position, i, 1);
            this.placeBlock(level, helper, this.wall);
            for (int o = 0; o < 2; ++o) {
                for (int times = 1; times <= 1; ++times) {
                    helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                    if (!level.getBlockState(helper.below()).isCollisionShapeFullBlock(level, helper.below())) {
                        this.placeBlock(level, helper.below(), this.wall);
                    }
                    this.placeBlock(level, helper, this.wall);
                }
            }
            rootH = helper = this.getDirectionRoot(rootH, i, 1);
            this.placeBlock(level, helper, this.wall);
            for (int o = 0; o < 2; ++o) {
                for (int times = 1; times <= 1; ++times) {
                    helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                    if (!level.getBlockState(helper.below()).isCollisionShapeFullBlock(level, helper.below())) {
                        this.placeBlock(level, helper.below(), this.wall);
                    }
                    this.placeBlock(level, helper, this.wall);
                }
            }
            helper = this.getDirectionRoot(rootH, i, 1);
            this.placeBlock(level, helper, this.wall);
            helper = this.getDirectionRoot(helper, i, 1);
            this.placeBlock(level, helper, this.wall);
        }
        layer = helper = position.above(1);
        for (int i = 0; i <= 3; ++i) {
            BlockPos rootH = helper = this.getDirectionRoot(layer, i, 1);
            this.placeBlock(level, helper, this.wall);
            for (int o = 0; o < 2; ++o) {
                for (int times = 1; times <= 1; ++times) {
                    helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                    if (!level.getBlockState(helper.below()).isCollisionShapeFullBlock(level, helper.below())) {
                        this.placeBlock(level, helper.below(), this.wall);
                    }
                    this.placeBlock(level, helper, this.wall);
                }
            }
            rootH = helper = this.getDirectionRoot(rootH, i, 1);
            this.placeBlock(level, helper, this.wall);
        }
        layer = helper = layer.above(1);
        for (int i = 0; i <= 3; ++i) {
            BlockPos rootH = helper = this.getDirectionRoot(layer, i, 1);
            this.placeBlock(level, helper, this.wall);
            for (int o = 0; o < 2; ++o) {
                for (int times = 1; times <= 1; ++times) {
                    helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                    if (!level.getBlockState(helper.below()).isCollisionShapeFullBlock(level, helper.below())) {
                        this.placeBlock(level, helper.below(), this.wall);
                    }
                    this.placeBlock(level, helper, this.wall);
                }
            }
        }
        layer = helper = layer.above(1);
        int tall = 10;
        int current = 0;
        while (current <= tall) {
            ++current;
            for (int i2 = 0; i2 <= 3; ++i2) {
                this.placeBlock(level, this.getDirectionRoot(helper, i2, 1), this.wall);
            }
            helper = helper.above();
        }
        helper = this.placeWallsOne(level, helper, 2, rand, 10, this.wall, position.getY());
        helper = this.placeWallsTwo(level, helper, 1, rand, 12, this.wall);
        helper = this.placeWallsThree(level, helper, 3, rand, 13, this.wall);
        helper = this.placeWallsFour(level, helper, 5, rand, 16, this.wall);
        helper = this.placeWallsThree(level, helper, 3, rand, 21, this.wall);
        if (rand.nextInt(3) == 0) {
            helper = this.placeWallsFour(level, helper, 5, rand, 24, this.wall);
            helper = this.placeWallsThree(level, helper, 3, rand, 29, this.wall);
        }
        this.placeBlock(level, helper, this.wall);
        switch (this.type) {
            case 1: {
                break;
            }
            case 2: {
                break;
            }
            case 3: {
                break;
            }
        }
        this.replaceLayer(level, position.above(0), 8, this.wall,
                SRPBlocks.ParasiteRubble.get().defaultBlockState()
                        .setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
        this.replaceLayer(level, position.above(1), 8, this.wall,
                SRPBlocks.ParasiteRubble.get().defaultBlockState()
                        .setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
        this.replaceLayer(level, position.above(2), 8, this.wall,
                SRPBlocks.ParasiteRubble.get().defaultBlockState()
                        .setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
        this.addFloor(level, position.above(tall + 4), 10, false);
        return true;
    }

    private BlockPos placeWallsOne(WorldGenLevel worldIn, BlockPos position, int loop, RandomSource rand, int longer, BlockState state, int oY) {
        BlockPos currentP = position;
        int current = 0;
        while (current < loop) {
            BlockPos helpRoot = currentP;
            BlockPos helper = currentP;
            for (int i = 0; i <= 3; ++i) {
                int times;
                int o;
                BlockPos rootH = helper = this.getDirectionRoot(helpRoot, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 2; ++times) {
                        int llimitO;
                        int llimit;
                        BlockPos atm;
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times + 1);
                            if (times == 2 && current == 0) {
                                atm = helper.below();
                                this.placeBlock(worldIn, atm, state);
                                while (!worldIn.getBlockState(atm.below()).isCollisionShapeFullBlock(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                    atm = this.getDirectionRoot(atm, (i + 4) % 4, 1);
                                    llimit = (atm = this.getDirectionRoot(atm, (i + 3) % 4, 1)).getY() < oY ? 5 : 2;
                                    llimitO = atm.getY() < oY ? 4 : 0;
                                    atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit) + (2 + llimitO), rand, 0.0, this.tacle);
                                }
                            }
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times + 1);
                            if (times == 2 && current == 0) {
                                atm = helper.below();
                                this.placeBlock(worldIn, atm, state);
                                while (!worldIn.getBlockState(atm.below()).isCollisionShapeFullBlock(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                    atm = this.getDirectionRoot(atm, (i + 4) % 4, 1);
                                    llimit = (atm = this.getDirectionRoot(atm, (i + 1) % 4, 1)).getY() < oY ? 5 : 2;
                                    llimitO = atm.getY() < oY ? 4 : 0;
                                    atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit) + (2 + llimitO), rand, 0.0, this.tacle);
                                }
                            }
                        }
                        this.placeBlock(worldIn, helper, state);
                        if (current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 2; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        this.placeBlock(worldIn, helper, state);
                        if (current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                this.placeBlock(worldIn, helper, state);
                if (current == 0 && rand.nextBoolean()) {
                    this.addVines(worldIn, helper.below(), rand, longer);
                }
                this.placeBlock(worldIn, this.getDirectionRoot(helper, i, 1), state);
                if (current != 0 || !rand.nextBoolean()) continue;
                this.addVines(worldIn, this.getDirectionRoot(helper, i, 1).below(), rand, longer);
            }
            ++current;
            currentP = currentP.above();
        }
        return currentP;
    }

    private BlockPos placeWallsTwo(WorldGenLevel worldIn, BlockPos position, int loop, RandomSource rand, int longer, BlockState state) {
        BlockPos currentP = position;
        int current = 0;
        while (current < loop) {
            BlockPos helpRoot = currentP;
            BlockPos helper = currentP;
            for (int i = 0; i <= 3; ++i) {
                int times;
                int o;
                BlockPos rootH = helper = this.getDirectionRoot(helpRoot, i, 2);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 2; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times + 1) : this.getDirectionRoot(rootH, (i + 3) % 4, times + 1);
                        this.placeBlock(worldIn, helper, state);
                        if (current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 2; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        this.placeBlock(worldIn, helper, state);
                        if (current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 1; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        this.placeBlock(worldIn, helper, state);
                        if (current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                this.placeBlock(worldIn, helper, state);
                if (current == 0 && rand.nextBoolean()) {
                    this.addVines(worldIn, helper.below(), rand, longer);
                }
                this.placeBlock(worldIn, this.getDirectionRoot(helper, (i + 2) % 4, 1), state);
                if (current != 0 || !rand.nextBoolean()) continue;
                this.addVines(worldIn, this.getDirectionRoot(helper, (i + 2) % 4, 1).below(), rand, longer);
            }
            ++current;
            currentP = currentP.above();
        }
        return currentP;
    }

    private BlockPos placeWallsThree(WorldGenLevel worldIn, BlockPos position, int loop, RandomSource rand, int longer, BlockState state) {
        BlockPos currentP = position;
        int current = 0;
        while (current < loop) {
            BlockPos helpRoot = currentP;
            BlockPos helper = currentP;
            for (int i = 0; i <= 3; ++i) {
                int times;
                int o;
                BlockPos rootH = helper = this.getDirectionRoot(helpRoot, i, 2);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 2; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times + 1) : this.getDirectionRoot(rootH, (i + 3) % 4, times + 1);
                        this.placeBlock(worldIn, helper, state);
                        if (current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 3; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        this.placeBlock(worldIn, helper, state);
                        if (current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 1; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        this.placeBlock(worldIn, helper, state);
                        if (current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                this.placeBlock(worldIn, helper, state);
                if (current == 0 && rand.nextBoolean()) {
                    this.addVines(worldIn, helper.below(), rand, longer);
                }
                this.placeBlock(worldIn, this.getDirectionRoot(helper, (i + 2) % 4, 1), state);
                if (current != 0 || !rand.nextBoolean()) continue;
                this.addVines(worldIn, this.getDirectionRoot(helper, (i + 2) % 4, 1).below(), rand, longer);
            }
            ++current;
            currentP = currentP.above();
        }
        return currentP;
    }

    private BlockPos placeWallsFour(WorldGenLevel worldIn, BlockPos position, int loop, RandomSource rand, int longer, BlockState state) {
        BlockPos currentP = position;
        int current = 0;
        while (current < loop) {
            BlockPos helpRoot = currentP;
            BlockPos helper = currentP;
            for (int i = 0; i <= 3; ++i) {
                int times;
                int o;
                BlockPos rootH = helper = this.getDirectionRoot(helpRoot, i, 4);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 3; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        this.placeBlock(worldIn, helper, state);
                        if (current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 1; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        this.placeBlock(worldIn, helper, state);
                        if (current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                this.placeBlock(worldIn, rootH, state);
                if (current != 0 || !rand.nextBoolean()) continue;
                this.addVines(worldIn, rootH.below(), rand, longer);
            }
            ++current;
            currentP = currentP.above();
        }
        return currentP;
    }
}
