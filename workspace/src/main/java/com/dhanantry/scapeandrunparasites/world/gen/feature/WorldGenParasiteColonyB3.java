package com.dhanantry.scapeandrunparasites.world.gen.feature;

import com.dhanantry.scapeandrunparasites.block.BlockParasiteRubble;
import com.dhanantry.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Migracion de WorldGenParasiteColonyB3 a 1.20.1 (Feature).
 */
public class WorldGenParasiteColonyB3 extends WorldGenParasiteColonyBase {
    public WorldGenParasiteColonyB3() {
        super();
    }

    public WorldGenParasiteColonyB3(boolean notify, int stage) {
        super(notify, stage);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource rand = context.random();
        BlockPos position = context.origin();
        this.placeWallsTopOut(level, position.below(3), 3, rand, 1, this.floorColony);
        this.addFloor(level, position.below(1), 10, true);
        BlockPos helper = position;
        int ll1 = 9;
        helper = this.placeWallsBottomS(level, helper, ll1, rand, this.wall, position.getY());
        int ll2 = 5;
        helper = this.placeWallsTopInS(level, helper, ll2, true, rand, 12, this.wall);
        int hei = 12;
        helper = this.placeWallsBottom(level, helper, hei, rand, this.wall, helper.getY());
        this.addFloor(level, helper.below(hei), 10, false);
        int l1 = 3;
        helper = this.placeWallsTopIn(level, helper, l1, true, rand, 35, this.wall);
        int l2 = 4;
        helper = this.placeWallsTopOut(level, helper, l2, rand, 15, this.wall);
        int l3 = 3;
        helper = this.placeWallsTopIn(level, helper, l3, false, rand, 40, this.wall);
        this.addFloor(level, helper.below(l3 + l2 + l1), 10, false);
        if (rand.nextInt(5) == 0) {
            // empty if block
        }
        this.placeBlock(level, helper, this.floor);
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
        this.replaceLayer(level, position.above(0), 10, this.wall,
                SRPBlocks.ParasiteRubble.get().defaultBlockState()
                        .setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
        this.replaceLayer(level, position.above(hei - 1), 10, this.wall,
                SRPBlocks.ParasiteRubble.get().defaultBlockState()
                        .setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
        this.replaceLayer(level, position.above(hei), 10, this.wall,
                SRPBlocks.ParasiteRubble.get().defaultBlockState()
                        .setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
        this.addFloor(level, position.above(hei + 2), 10, false);
        this.replaceLayer(level, position.above(hei + l1), 10, this.wall,
                SRPBlocks.ParasiteRubble.get().defaultBlockState()
                        .setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
        this.replaceLayer(level, position.above(hei + l1 + l2 - 1), 10, this.wall,
                SRPBlocks.ParasiteRubble.get().defaultBlockState()
                        .setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
        return true;
    }

    private BlockPos placeWallsBottom(WorldGenLevel worldIn, BlockPos position, int loop, RandomSource rand, BlockState state, int oY) {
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
                    for (times = 1; times <= 2; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times + 2) : this.getDirectionRoot(rootH, (i + 3) % 4, times + 2);
                        if (!worldIn.getBlockState(helper.below()).isCollisionShapeFullBlock(worldIn, helper.below())) {
                            this.placeBlock(worldIn, helper.below(), state);
                        }
                        this.placeBlock(worldIn, helper, state);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 2; ++times) {
                        int llimitO;
                        int llimit;
                        BlockPos trunk;
                        int llimitO2;
                        BlockPos atm;
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times);
                            if (current == 5 && times != 1 && rand.nextInt(2) == 0) {
                                atm = helper;
                                atm = this.directionToGrow(atm, i, false);
                                this.placeBlock(worldIn, atm, this.tacle);
                                while (!worldIn.getBlockState(atm.below()).isCollisionShapeFullBlock(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                    atm = rand.nextInt(1) == 0 ? this.directionToGrow(atm, i * 10, true) : this.directionToGrow(atm, i, false);
                                    int llimit2 = atm.getY() < oY ? 5 : 2;
                                    llimitO2 = atm.getY() < oY ? 4 : 0;
                                    atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit2) + (2 + llimitO2), rand, 0.0, this.tacle);
                                }
                                this.placeBlock(worldIn, atm.below(), this.tacle);
                            }
                            if (current == loop - 2 && times != 1) {
                                trunk = helper;
                                if (worldIn.getBlockState((trunk = this.directionToGrow(trunk, i, false)).below(5)).getBlock() == Blocks.AIR) {
                                    BlockPos atm2 = helper;
                                    atm2 = this.directionToGrow(atm2, i, false);
                                    this.placeBlock(worldIn, atm2, this.tacle);
                                    while (!worldIn.getBlockState(atm2.below()).isCollisionShapeFullBlock(worldIn, atm2.below()) && atm2.below().getY() >= 1) {
                                        atm2 = rand.nextInt(1) == 0 ? this.directionToGrow(atm2, i * 10, true) : this.directionToGrow(atm2, i, false);
                                        llimit = atm2.getY() < oY ? 5 : 2;
                                        llimitO = atm2.getY() < oY ? 4 : 0;
                                        atm2 = this.placeColumn(worldIn, atm2, rand.nextInt(llimit) + (2 + llimitO), rand, 0.0, this.tacle);
                                    }
                                    this.placeBlock(worldIn, atm2.below(), this.tacle);
                                }
                            }
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times);
                            if (current == 5 && times != 1 && rand.nextInt(2) == 0) {
                                atm = helper;
                                atm = this.directionToGrow(atm, i, false);
                                this.placeBlock(worldIn, atm, this.tacle);
                                while (!worldIn.getBlockState(atm.below()).isCollisionShapeFullBlock(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                    atm = rand.nextInt(1) == 0 ? this.directionToGrow(atm, i * 10 + 1, true) : this.directionToGrow(atm, i, false);
                                    int llimit3 = atm.getY() < oY ? 5 : 2;
                                    llimitO2 = atm.getY() < oY ? 4 : 0;
                                    atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit3) + (2 + llimitO2), rand, 0.0, this.tacle);
                                }
                                this.placeBlock(worldIn, atm.below(), this.tacle);
                            }
                            if (current == loop - 2 && times != 1) {
                                trunk = helper;
                                if (worldIn.getBlockState((trunk = this.directionToGrow(trunk, i, false)).below(5)).getBlock() == Blocks.AIR) {
                                    BlockPos atm3 = helper;
                                    atm3 = this.directionToGrow(atm3, i, false);
                                    this.placeBlock(worldIn, atm3, this.tacle);
                                    while (!worldIn.getBlockState(atm3.below()).isCollisionShapeFullBlock(worldIn, atm3.below()) && atm3.below().getY() >= 1) {
                                        atm3 = rand.nextInt(1) == 0 ? this.directionToGrow(atm3, i * 10 + 1, true) : this.directionToGrow(atm3, i, false);
                                        llimit = atm3.getY() < oY ? 5 : 2;
                                        llimitO = atm3.getY() < oY ? 4 : 0;
                                        atm3 = this.placeColumn(worldIn, atm3, rand.nextInt(llimit) + (2 + llimitO), rand, 0.0, this.tacle);
                                    }
                                    this.placeBlock(worldIn, atm3.below(), this.tacle);
                                }
                            }
                        }
                        if (!worldIn.getBlockState(helper.below()).isCollisionShapeFullBlock(worldIn, helper.below())) {
                            this.placeBlock(worldIn, helper.below(), state);
                        }
                        this.placeBlock(worldIn, helper, state);
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                if (!worldIn.getBlockState(helper.below()).isCollisionShapeFullBlock(worldIn, helper.below())) {
                    this.placeBlock(worldIn, helper.below(), state);
                }
                this.placeBlock(worldIn, helper, state);
            }
            ++current;
            currentP = currentP.above();
        }
        return currentP;
    }

    private BlockPos placeWallsTopIn(WorldGenLevel worldIn, BlockPos position, int loop, boolean vine, RandomSource rand, int longer, BlockState state) {
        BlockPos currentP = position;
        int current = 0;
        while (current < loop) {
            BlockPos helpRoot = currentP;
            BlockPos helper = currentP;
            for (int i = 0; i <= 3; ++i) {
                int times;
                int o;
                BlockPos rootH = helper = this.getDirectionRoot(helpRoot, i, 5);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 1; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times + 4) : this.getDirectionRoot(rootH, (i + 3) % 4, times + 4);
                        this.placeBlock(worldIn, helper, state);
                        if (!vine || current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 2; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times + 2) : this.getDirectionRoot(rootH, (i + 3) % 4, times + 2);
                        this.placeBlock(worldIn, helper, state);
                        if (!vine || current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 2; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        this.placeBlock(worldIn, helper, state);
                        if (!vine || current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                this.placeBlock(worldIn, helper, state);
                if (!vine || current != 0 || !rand.nextBoolean()) continue;
                this.addVines(worldIn, helper.below(), rand, longer);
            }
            ++current;
            currentP = currentP.above();
        }
        return currentP;
    }

    private BlockPos placeWallsTopOut(WorldGenLevel worldIn, BlockPos position, int loop, RandomSource rand, int longer, BlockState state) {
        BlockPos currentP = position;
        int current = 0;
        while (current < loop) {
            BlockPos helpRoot = currentP;
            BlockPos helper = currentP;
            for (int i = 0; i <= 3; ++i) {
                int times;
                int o;
                BlockPos rootH = helper = this.getDirectionRoot(helpRoot, i, 6);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 1; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times + 4) : this.getDirectionRoot(rootH, (i + 3) % 4, times + 4);
                        this.placeBlock(worldIn, helper, state);
                        if (current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 2; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times + 2) : this.getDirectionRoot(rootH, (i + 3) % 4, times + 2);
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
                if (current != 0 || !rand.nextBoolean()) continue;
                this.addVines(worldIn, helper.below(), rand, longer);
            }
            ++current;
            currentP = currentP.above();
        }
        return currentP;
    }

    private void addEntrance(WorldGenLevel worldIn, BlockPos position, RandomSource rand, BlockState state) {
        BlockPos helper2 = position;
        int chance = 1;
        for (int i = 0; i <= 3; ++i) {
            if (rand.nextInt(chance) != 0) continue;
            BlockPos root = helper2 = this.getDirectionRoot(position, i, 5);
            for (int door = 0; door < 5; ++door) {
                worldIn.setBlock(this.getDirectionRoot(helper2.above(door), i, 1), Blocks.AIR.defaultBlockState(), 3);
                if (door == 4) {
                    this.addVines(worldIn, this.getDirectionRoot(helper2.above(door), i, 1), rand, rand.nextInt(4) + 2);
                }
                if (door != 4) continue;
                BlockPos atmd = this.getDirectionRoot(helper2.above(door), i, 1);
                for (int o = 0; o < 2; ++o) {
                    helper2 = o == 0 ? this.getDirectionRoot(atmd, (i + 1) % 4, 1) : this.getDirectionRoot(atmd, (i + 3) % 4, 1);
                    this.placeBlock(worldIn, helper2, state);
                    this.addVines(worldIn, helper2.below(), rand, rand.nextInt(4) + 2);
                }
            }
            for (int o = 0; o < 2; ++o) {
                for (int times = 1; times <= 2; ++times) {
                    int door;
                    helper2 = o == 0 ? this.getDirectionRoot(root, (i + 1) % 4, times) : this.getDirectionRoot(root, (i + 3) % 4, times);
                    if (times == 2) {
                        helper2 = this.getDirectionRoot(helper2, i, 1);
                        this.placeColumn(worldIn, helper2.above(3), 3, rand, 0.0, this.wall);
                        helper2 = this.getDirectionRoot(helper2, i, 1);
                        this.placeBlock(worldIn, helper2, state);
                        for (door = 0; door < 1; ++door) {
                            helper2 = o == 0 ? this.getDirectionRoot(root, (i + 1) % 4, 3) : this.getDirectionRoot(root, (i + 3) % 4, 3);
                            this.placeBlock(worldIn, helper2, state);
                            helper2 = this.getDirectionRoot(helper2, i, 1);
                            this.placeBlock(worldIn, helper2, state);
                        }
                        continue;
                    }
                    for (door = 0; door < 4; ++door) {
                        worldIn.setBlock(helper2.above(door), Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
            chance += 2 + i;
        }
    }

    private BlockPos placeWallsBottomS(WorldGenLevel worldIn, BlockPos position, int loop, RandomSource rand, BlockState state, int oY) {
        BlockPos currentP = position;
        int current = 0;
        while (current < loop) {
            BlockPos helpRoot = currentP;
            BlockPos helper = currentP;
            for (int i = 0; i <= 3; ++i) {
                int times;
                int o;
                BlockPos rootH = helper = this.getDirectionRoot(helpRoot, i, 2);
                for (o = 0; o < 1; ++o) {
                    for (times = 1; times <= 1; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times + 1) : this.getDirectionRoot(rootH, (i + 3) % 4, times + 1);
                        if (!worldIn.getBlockState(helper.below()).isCollisionShapeFullBlock(worldIn, helper.below())) {
                            this.placeBlock(worldIn, helper.below(), state);
                        }
                        this.placeBlock(worldIn, helper, state);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 1; ++times) {
                        int llimitO;
                        int llimit;
                        BlockPos trunk;
                        int llimitO2;
                        BlockPos atm;
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times);
                            if (current == 2 && rand.nextInt(2) == 0) {
                                atm = helper;
                                atm = this.directionToGrow(atm, i, false);
                                this.placeBlock(worldIn, atm, this.tacle);
                                while (!worldIn.getBlockState(atm.below()).isCollisionShapeFullBlock(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                    atm = rand.nextInt(1) == 0 ? this.directionToGrow(atm, i * 10, true) : this.directionToGrow(atm, i, false);
                                    int llimit2 = atm.getY() < oY ? 5 : 2;
                                    llimitO2 = atm.getY() < oY ? 4 : 0;
                                    atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit2) + (2 + llimitO2), rand, 0.0, this.tacle);
                                }
                                this.placeBlock(worldIn, atm.below(), this.tacle);
                            }
                            if (current == loop - 3) {
                                trunk = helper;
                                if (worldIn.getBlockState((trunk = this.directionToGrow(trunk, i, false)).below(4)).getBlock() == Blocks.AIR) {
                                    BlockPos atm2 = helper;
                                    atm2 = this.directionToGrow(atm2, i, false);
                                    this.placeBlock(worldIn, atm2, this.tacle);
                                    while (!worldIn.getBlockState(atm2.below()).isCollisionShapeFullBlock(worldIn, atm2.below()) && atm2.below().getY() >= 1) {
                                        atm2 = rand.nextInt(1) == 0 ? this.directionToGrow(atm2, i * 10, true) : this.directionToGrow(atm2, i, false);
                                        llimit = atm2.getY() < oY ? 5 : 2;
                                        llimitO = atm2.getY() < oY ? 4 : 0;
                                        atm2 = this.placeColumn(worldIn, atm2, rand.nextInt(llimit) + (2 + llimitO), rand, 0.0, this.tacle);
                                    }
                                    this.placeBlock(worldIn, atm2.below(), this.tacle);
                                }
                            }
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times);
                            if (current == 5 && times != 1 && rand.nextInt(2) == 0) {
                                atm = helper;
                                atm = this.directionToGrow(atm, i, false);
                                this.placeBlock(worldIn, atm, this.tacle);
                                while (!worldIn.getBlockState(atm.below()).isCollisionShapeFullBlock(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                    atm = rand.nextInt(1) == 0 ? this.directionToGrow(atm, i * 10 + 1, true) : this.directionToGrow(atm, i, false);
                                    int llimit3 = atm.getY() < oY ? 5 : 2;
                                    llimitO2 = atm.getY() < oY ? 4 : 0;
                                    atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit3) + (2 + llimitO2), rand, 0.0, this.tacle);
                                }
                                this.placeBlock(worldIn, atm.below(), this.tacle);
                            }
                            if (current == loop - 2 && times != 1) {
                                trunk = helper;
                                if (worldIn.getBlockState((trunk = this.directionToGrow(trunk, i, false)).below(5)).getBlock() == Blocks.AIR) {
                                    BlockPos atm3 = helper;
                                    atm3 = this.directionToGrow(atm3, i, false);
                                    this.placeBlock(worldIn, atm3, this.tacle);
                                    while (!worldIn.getBlockState(atm3.below()).isCollisionShapeFullBlock(worldIn, atm3.below()) && atm3.below().getY() >= 1) {
                                        atm3 = rand.nextInt(1) == 0 ? this.directionToGrow(atm3, i * 10 + 1, true) : this.directionToGrow(atm3, i, false);
                                        llimit = atm3.getY() < oY ? 5 : 2;
                                        llimitO = atm3.getY() < oY ? 4 : 0;
                                        atm3 = this.placeColumn(worldIn, atm3, rand.nextInt(llimit) + (2 + llimitO), rand, 0.0, this.tacle);
                                    }
                                    this.placeBlock(worldIn, atm3.below(), this.tacle);
                                }
                            }
                        }
                        if (!worldIn.getBlockState(helper.below()).isCollisionShapeFullBlock(worldIn, helper.below())) {
                            this.placeBlock(worldIn, helper.below(), state);
                        }
                        this.placeBlock(worldIn, helper, state);
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 0);
                if (!worldIn.getBlockState(helper.below()).isCollisionShapeFullBlock(worldIn, helper.below())) {
                    this.placeBlock(worldIn, helper.below(), state);
                }
                this.placeBlock(worldIn, helper, state);
            }
            ++current;
            currentP = currentP.above();
        }
        return currentP;
    }

    private BlockPos placeWallsTopInS(WorldGenLevel worldIn, BlockPos position, int loop, boolean vine, RandomSource rand, int longer, BlockState state) {
        BlockPos currentP = position;
        int current = 0;
        while (current < loop) {
            BlockPos helpRoot = currentP;
            BlockPos helper = currentP;
            for (int i = 0; i <= 3; ++i) {
                int times;
                int o;
                BlockPos rootH = helper = this.getDirectionRoot(helpRoot, i, 3);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 1; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times + 1) : this.getDirectionRoot(rootH, (i + 3) % 4, times + 1);
                        this.placeBlock(worldIn, helper, state);
                        if (!vine || current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                rootH = helper = this.getDirectionRoot(rootH, i, 1);
                for (o = 0; o < 2; ++o) {
                    for (times = 1; times <= 1; ++times) {
                        helper = o == 0 ? this.getDirectionRoot(rootH, (i + 1) % 4, times) : this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        this.placeBlock(worldIn, helper, state);
                        if (!vine || current != 0 || !rand.nextBoolean()) continue;
                        this.addVines(worldIn, helper.below(), rand, longer);
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 0);
                this.placeBlock(worldIn, helper, state);
                if (!vine || current != 0 || !rand.nextBoolean()) continue;
                this.addVines(worldIn, helper.below(), rand, longer);
            }
            ++current;
            currentP = currentP.above();
        }
        return currentP;
    }
}
