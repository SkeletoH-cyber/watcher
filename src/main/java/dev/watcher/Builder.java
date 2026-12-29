package dev.watcher;

import com.mojang.datafixers.util.Pair;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;

/** Builds the hut and the mine in a dark forest. Door faces south. */
public final class Builder {
    public static BlockPos build(ServerWorld w) {
        BlockPos origin = w.getSpawnPos();
        Pair<BlockPos, RegistryEntry<Biome>> found =
                w.locateBiome(b -> b.matchesKey(BiomeKeys.DARK_FOREST), origin, 6400, 32, 64);
        BlockPos at = found != null ? found.getFirst() : origin;
        w.getChunk(at.getX() >> 4, at.getZ() >> 4);
        BlockPos c = new BlockPos(at.getX(), ground(w, at.getX(), at.getZ()), at.getZ());

        // clearing: flat floor, the forest stays all around
        for (int x = -11; x <= 15; x++) for (int z = -9; z <= 12; z++) {
            for (int y = 1; y <= 14; y++) set(w, c.add(x, y, z), Blocks.AIR);
            for (int y = -4; y < 0; y++) set(w, c.add(x, y, z), Blocks.DIRT);
            set(w, c.add(x, 0, z), w.random.nextInt(4) == 0 ? Blocks.COARSE_DIRT : Blocks.PODZOL);
        }
        hut(w, c);
        mine(w, c.add(9, 0, 3));
        for (int z = 4; z <= 9; z++) set(w, c.add(0, 0, z), Blocks.DIRT_PATH);
        return c;
    }

    private static void hut(ServerWorld w, BlockPos c) {
        for (int x = -4; x <= 4; x++) for (int z = -3; z <= 3; z++) {
            set(w, c.add(x, 0, z), Blocks.SPRUCE_PLANKS);
            boolean edge = Math.abs(x) == 4 || Math.abs(z) == 3;
            boolean corner = Math.abs(x) == 4 && Math.abs(z) == 3;
            for (int y = 1; y <= 4; y++) {
                if (corner) set(w, c.add(x, y, z), Blocks.STRIPPED_SPRUCE_LOG);
                else if (edge) set(w, c.add(x, y, z), Blocks.SPRUCE_PLANKS);
            }
        }
        // windows
        for (int x : new int[]{-2, 2}) { set(w, c.add(x, 2, 3), Blocks.GLASS); set(w, c.add(x, 2, -3), Blocks.GLASS); }
        set(w, c.add(-4, 2, 0), Blocks.GLASS);
        // gable roof
        for (int i = 0; i <= 4; i++) {
            for (int x = -5; x <= 5; x++) {
                stair(w, c.add(x, 4 + i, 4 - i), Direction.NORTH);
                stair(w, c.add(x, 4 + i, -4 + i), Direction.SOUTH);
            }
            for (int z = -3 + i; z <= 3 - i; z++) { set(w, c.add(-4, 4 + i, z), Blocks.SPRUCE_PLANKS); set(w, c.add(4, 4 + i, z), Blocks.SPRUCE_PLANKS); }
        }
        for (int x = -5; x <= 5; x++) set(w, c.add(x, 8, 0), Blocks.SPRUCE_PLANKS);
        BlockState door = Blocks.SPRUCE_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.NORTH);
        w.setBlockState(c.add(0, 1, 3), door.with(DoorBlock.HALF, DoubleBlockHalf.LOWER), 18);
        w.setBlockState(c.add(0, 2, 3), door.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), 18);
        set(w, c.add(-3, 1, -2), Blocks.CRAFTING_TABLE);
        set(w, c.add(-2, 1, -2), Blocks.FURNACE);
        set(w, c.add(3, 1, -2), Blocks.BOOKSHELF);
        set(w, c.add(3, 2, -2), Blocks.LANTERN);
        set(w, c.add(1, 1, 5), Blocks.SPRUCE_FENCE);
        set(w, c.add(1, 2, 5), Blocks.LANTERN);
        chest(w, c.add(2, 1, -2), new ItemStack(Items.TORCH, 24), new ItemStack(Items.LANTERN, 2),
                new ItemStack(Items.BREAD, 12), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_AXE),
                new ItemStack(Items.RED_BED));
    }

    /** Framed entrance, stairs going south-to-north underground, then a tall gallery (it fits there too). */
    private static void mine(ServerWorld w, BlockPos m) {
        for (int i = 0; i <= 14; i++) {
            BlockPos s = m.add(0, -i, -i);
            for (int x = -2; x <= 2; x++) for (int y = 0; y <= 5; y++) {
                boolean wall = Math.abs(x) == 2 || y == 0 || y == 5;
                if (wall && !(i < 3 && y == 5)) set(w, s.add(x, y, 0), w.random.nextInt(3) == 0 ? Blocks.COBBLESTONE : Blocks.STONE);
                else set(w, s.add(x, y, 0), Blocks.AIR);
            }
            for (int x = -1; x <= 1; x++) stair(w, s.add(x, 0, 0), Direction.SOUTH);
        }
        for (int y = 1; y <= 4; y++) { set(w, m.add(-2, y, 1), Blocks.OAK_LOG); set(w, m.add(2, y, 1), Blocks.OAK_LOG); }
        for (int x = -2; x <= 2; x++) set(w, m.add(x, 5, 1), Blocks.OAK_PLANKS);
        set(w, m.add(-3, 1, 1), Blocks.OAK_FENCE);
        set(w, m.add(-3, 2, 1), Blocks.LANTERN);

        BlockPos g = m.add(0, -14, -15);
        for (int i = 0; i <= 28; i++) {
            BlockPos s = g.add(0, 0, -i);
            for (int x = -3; x <= 3; x++) for (int y = 0; y <= 5; y++) {
                boolean wall = Math.abs(x) == 3 || y == 0 || y == 5 || i == 28;
                Block b = Blocks.AIR;
                if (wall) {
                    int r = w.random.nextInt(20);
                    b = r == 0 ? Blocks.IRON_ORE : r < 3 ? Blocks.COAL_ORE : r < 8 ? Blocks.COBBLESTONE : Blocks.STONE;
                }
                set(w, s.add(x, y, 0), b);
            }
            if (i % 7 == 3) {
                for (int y = 1; y <= 4; y++) { set(w, s.add(-2, y, 0), Blocks.OAK_FENCE); set(w, s.add(2, y, 0), Blocks.OAK_FENCE); }
                for (int x = -2; x <= 2; x++) set(w, s.add(x, 4, 0), Blocks.OAK_PLANKS);
                set(w, s.add(-1, 1, 0), Blocks.TORCH);
            }
            if (w.random.nextInt(6) == 0) set(w, s.add(2, 4, 0), Blocks.COBWEB);
        }
        chest(w, g.add(1, 1, -26), new ItemStack(Items.IRON_INGOT, 7), new ItemStack(Items.TORCH, 16),
                new ItemStack(Items.GOLDEN_APPLE, 2), new ItemStack(Items.BONE, 3));
    }

    public static int ground(ServerWorld w, int x, int z) {
        BlockPos.Mutable p = new BlockPos.Mutable(x, w.getTopY(Heightmap.Type.WORLD_SURFACE, x, z), z);
        while (p.getY() > w.getBottomY() + 5) {
            BlockState s = w.getBlockState(p);
            boolean skip = s.isAir() || s.isReplaceable() && s.getFluidState().isEmpty() || s.isIn(BlockTags.LEAVES)
                    || s.isIn(BlockTags.LOGS) || s.isOf(Blocks.RED_MUSHROOM_BLOCK) || s.isOf(Blocks.BROWN_MUSHROOM_BLOCK)
                    || s.isOf(Blocks.MUSHROOM_STEM);
            if (!skip) break;
            p.move(Direction.DOWN);
        }
        return p.getY();
    }

    private static void chest(ServerWorld w, BlockPos pos, ItemStack... items) {
        set(w, pos, Blocks.CHEST);
        if (w.getBlockEntity(pos) instanceof ChestBlockEntity chest)
            for (int i = 0; i < items.length; i++) chest.setStack(i * 3 + 1, items[i]);
    }

    private static void stair(ServerWorld w, BlockPos pos, Direction facing) {
        w.setBlockState(pos, Blocks.SPRUCE_STAIRS.getDefaultState().with(StairsBlock.FACING, facing), 2);
    }

    private static void set(ServerWorld w, BlockPos pos, Block b) {
        w.setBlockState(pos, b.getDefaultState(), 2);
    }
}
