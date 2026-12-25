package com.caxar72.forestdrop.house;

import com.caxar72.forestdrop.ForestAirdrop;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ForestHouseBlock extends Block {
    public static final IntProperty LEVEL = IntProperty.of("level", 1, 4);

    public ForestHouseBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(LEVEL, 1));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack) {
        super.onPlaced(world, pos, state, placer, itemStack);
        if (!world.isClient()) build(world, pos, 1);
    }

    public static void build(World world, BlockPos origin, int level) {
        // A compact, walk-in oak cabin. The anchor block is the front-centre floor tile.
        int radius = level >= 2 ? 3 : 2;
        int back = level >= 2 ? 3 : 2;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -back; z <= back; z++) {
                put(world, origin.add(x, 0, z), Blocks.OAK_PLANKS);
                for (int y = 1; y <= 3; y++) {
                    boolean wall = Math.abs(x) == radius || Math.abs(z) == back;
                    if (wall) put(world, origin.add(x, y, z), Blocks.OAK_PLANKS);
                }
            }
        }
        // Door opening on the front side.
        put(world, origin.add(0, 1, -back), Blocks.AIR);
        put(world, origin.add(0, 2, -back), Blocks.AIR);
        put(world, origin.add(-1, 2, -back), Blocks.GLASS_PANE);
        put(world, origin.add(1, 2, -back), Blocks.GLASS_PANE);
        put(world, origin.add(-radius, 2, 0), Blocks.GLASS_PANE);
        put(world, origin.add(radius, 2, 0), Blocks.GLASS_PANE);
        // Sloped-looking stair roof with a plank ridge.
        for (int x = -radius - 1; x <= radius + 1; x++) {
            put(world, origin.add(x, 4, -back - 1), Blocks.OAK_STAIRS);
            put(world, origin.add(x, 4, back + 1), Blocks.OAK_STAIRS);
            put(world, origin.add(x, 5, 0), Blocks.OAK_PLANKS);
        }
        for (int z = -back; z <= back; z++) {
            put(world, origin.add(-radius - 1, 4, z), Blocks.OAK_STAIRS);
            put(world, origin.add(radius + 1, 4, z), Blocks.OAK_STAIRS);
        }
        if (level >= 2) {
            // Porch, windowsills and lantern-lit entrance.
            for (int x = -1; x <= 1; x++) put(world, origin.add(x, 0, -back - 1), Blocks.OAK_SLAB);
            put(world, origin.add(-2, 2, -back), Blocks.GLASS_PANE);
            put(world, origin.add(2, 2, -back), Blocks.GLASS_PANE);
            put(world, origin.add(-2, 1, -back - 1), Blocks.OAK_FENCE);
            put(world, origin.add(2, 1, -back - 1), Blocks.OAK_FENCE);
            put(world, origin.add(-1, 3, 0), Blocks.LANTERN);
            put(world, origin.add(1, 3, 0), Blocks.LANTERN);
        }
        if (level >= 3) {
            // Second storey and balcony.
            for (int x = -radius + 1; x < radius; x++) {
                put(world, origin.add(x, 5, -1), Blocks.OAK_PLANKS);
                put(world, origin.add(x, 5, 1), Blocks.OAK_PLANKS);
                put(world, origin.add(x, 6, -1), Blocks.OAK_PLANKS);
                put(world, origin.add(x, 6, 1), Blocks.OAK_PLANKS);
            }
            for (int x = -1; x <= 1; x++) put(world, origin.add(x, 1, -back - 2), Blocks.OAK_FENCE);
            put(world, origin.add(0, 6, 0), Blocks.LANTERN);
        }
        if (level >= 4) {
            // Garden details and a more decorative roofline.
            for (int x : new int[]{-radius - 1, radius + 1}) {
                put(world, origin.add(x, 5, -back), Blocks.OAK_FENCE);
                put(world, origin.add(x, 5, back), Blocks.OAK_FENCE);
            }
            for (int x = -2; x <= 2; x++) {
                put(world, origin.add(x, 0, -back - 2), Blocks.MOSS_CARPET);
                if (x % 2 == 0) put(world, origin.add(x, 1, -back - 2), Blocks.POPPY);
            }
            put(world, origin.add(-radius - 1, 5, 0), Blocks.LANTERN);
            put(world, origin.add(radius + 1, 5, 0), Blocks.LANTERN);
        }
        world.setBlockState(origin, ForestAirdrop.FOREST_HOUSE.getDefaultState().with(LEVEL, level), Block.NOTIFY_ALL);
    }

    private static void put(World world, BlockPos pos, Block block) {
        if (pos.equals(BlockPos.ORIGIN)) return;
        world.setBlockState(pos, block.getDefaultState(), Block.NOTIFY_ALL);
    }
}
