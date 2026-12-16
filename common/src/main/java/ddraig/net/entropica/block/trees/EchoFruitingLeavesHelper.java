package ddraig.net.entropica.block.trees;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.MateriaEchoFruitBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared helper enabling ANY implemented Entropica tree species to very rarely sprout
 * a hanging {@link MateriaEchoFruitBlock} ({@code entropica:materia_echo_fruit}) beneath
 * an open leaf block — unlocking {@code Echo Fruit + Any Sapling -> Materia-Echo Sapling}
 * progression organically across the world.
 */
public final class EchoFruitingLeavesHelper {

    /** Very rare random-tick chance (1 in 1200 per leaf random tick) on non-Materia-Echo trees. */
    public static final int RARE_ECHO_SPROUT_RANDOM_TICK_ODDS = 1200;

    private static final ResourceLocation MATERIA_ECHO_FRUIT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "materia_echo_fruit");

    private EchoFruitingLeavesHelper() {
    }

    public static boolean isImplementedEntropicaHostLeaves(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        if (Entropica.MODID.equals(key.getNamespace()) && key.getPath().endsWith("_leaves")) {
            return true;
        }
        if (block instanceof LeavesBlock) {
            return true;
        }
        try {
            if (state.is(BlockTags.LEAVES)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return false;
    }

    public static void tryRareRandomTickEchoFruit(ServerLevel level, BlockPos leafPos, RandomSource random) {
        var fruitOpt = BuiltInRegistries.BLOCK.getOptional(MATERIA_ECHO_FRUIT_ID);
        if (fruitOpt.isEmpty()) {
            return;
        }
        if (random.nextInt(RARE_ECHO_SPROUT_RANDOM_TICK_ODDS) != 0) {
            return;
        }
        BlockPos below = leafPos.below();
        if (!level.isEmptyBlock(below)) {
            return;
        }
        // Keep rare: at most 1 wild Echo Fruit within a 6-block radius on non-Materia-Echo trees!
        if (hasNearbyEchoFruit(level, below, 6)) {
            return;
        }
        BlockState fruitState = fruitOpt.get().defaultBlockState();
        if (fruitState.hasProperty(MateriaEchoFruitBlock.AGE)) {
            fruitState = fruitState.setValue(MateriaEchoFruitBlock.AGE, 0);
        }
        level.setBlock(below, fruitState, 2);
    }

    public static boolean hasNearbyEchoFruit(LevelReader level, BlockPos center, int radius) {
        var fruitOpt = BuiltInRegistries.BLOCK.getOptional(MATERIA_ECHO_FRUIT_ID);
        if (fruitOpt.isEmpty()) {
            return false;
        }
        Block fruitBlock = fruitOpt.get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (level.getBlockState(cursor).is(fruitBlock)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Optional worldgen hook: gives newly generated Entropica trees a very rare chance
     * (e.g. {@code 1 in odds}) to spawn with 1 hanging {@code materia_echo_fruit} bud/berry.
     */
    public static boolean tryPlaceRareWorldgenEchoFruit(WorldGenLevel level, BlockPos trunkTop, RandomSource random, int odds) {
        var fruitOpt = BuiltInRegistries.BLOCK.getOptional(MATERIA_ECHO_FRUIT_ID);
        if (fruitOpt.isEmpty() || odds <= 0 || random.nextInt(odds) != 0) {
            return false;
        }
        ChunkPos center = new ChunkPos(trunkTop);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < 16; attempt++) {
            int dx = random.nextInt(7) - 3;
            int dy = random.nextInt(5) - 2;
            int dz = random.nextInt(7) - 3;
            int x = trunkTop.getX() + dx;
            int y = trunkTop.getY() + dy;
            int z = trunkTop.getZ() + dz;
            if (!canWriteInRegion(level, center, x, y - 1, z)) {
                continue;
            }
            cursor.set(x, y, z);
            BlockState leaf = level.getBlockState(cursor);
            if (!isImplementedEntropicaHostLeaves(leaf)) {
                continue;
            }
            BlockPos below = cursor.below();
            if (level.getBlockState(below).isAir()) {
                int age = random.nextInt(3);
                BlockState fruitState = fruitOpt.get().defaultBlockState();
                if (fruitState.hasProperty(MateriaEchoFruitBlock.AGE)) {
                    fruitState = fruitState.setValue(MateriaEchoFruitBlock.AGE, age);
                }
                level.setBlock(below, fruitState, 2);
                return true;
            }
        }
        return false;
    }

    private static boolean canWriteInRegion(WorldGenLevel level, ChunkPos center, int x, int y, int z) {
        if (y <= level.getMinY() + 1 || y >= level.getMaxY() - 2) {
            return false;
        }
        int minX = (center.x << 4) - 14;
        int maxX = (center.x << 4) + 29;
        int minZ = (center.z << 4) - 14;
        int maxZ = (center.z << 4) + 29;
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }
}
