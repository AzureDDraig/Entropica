package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.MateriaEchoFruitBlock;
import ddraig.net.entropica.block.RubberLogBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Shared pure-cube sapling/worldgen tree builder for the 9 classic Entropica wood families:
 * Rubber, Amber, Astral-Veil Willow, Void-Blight Mangrove, Pyre-Ash Cedar,
 * Abyssal Spore-Cypress, Starlight Aether-Birch, Blood-Root Iron-Oak, and Materia-Echo.
 * Supports both 1x1 ({@code mega = false}) and 2x2 ({@code mega = true}) growth forms.
 */
public class LegacySpeciesTreeFeature extends Feature<NoneFeatureConfiguration> {

    public enum Species {
        RUBBER("rubber_log", "rubber_wood", "rubber_leaves", 9, 13, false),
        AMBER("amber_log", "amber_wood", "amber_leaves", 8, 12, true),
        ASTRAL_VEIL_WILLOW("astral_veil_willow_log", "astral_veil_willow_wood", "astral_veil_willow_leaves", 8, 11, false),
        VOID_BLIGHT_MANGROVE("void_blight_mangrove_log", "void_blight_mangrove_wood", "void_blight_mangrove_leaves", 8, 12, false),
        PYRE_ASH_CEDAR("pyre_ash_cedar_log", "pyre_ash_cedar_wood", "pyre_ash_cedar_leaves", 10, 14, true),
        ABYSSAL_SPORE_CYPRESS("abyssal_spore_cypress_log", "abyssal_spore_cypress_wood", "abyssal_spore_cypress_leaves", 10, 15, true),
        STARLIGHT_AETHER_BIRCH("starlight_aether_birch_log", "starlight_aether_birch_wood", "starlight_aether_birch_leaves", 9, 13, false),
        BLOOD_ROOT_IRON_OAK("blood_root_iron_oak_log", "blood_root_iron_oak_wood", "blood_root_iron_oak_leaves", 8, 12, true),
        MATERIA_ECHO("materia_echo_log", "materia_echo_wood", "materia_echo_leaves", 9, 13, true);

        final String logId;
        final String woodId;
        final String leavesId;
        final int baseHeight1x1;
        final int baseHeight2x2;
        final boolean buttressed;

        Species(String logId, String woodId, String leavesId, int baseHeight1x1, int baseHeight2x2, boolean buttressed) {
            this.logId = logId;
            this.woodId = woodId;
            this.leavesId = leavesId;
            this.baseHeight1x1 = baseHeight1x1;
            this.baseHeight2x2 = baseHeight2x2;
            this.buttressed = buttressed;
        }
    }

    private final Species species;
    private final boolean mega;

    public LegacySpeciesTreeFeature(Codec<NoneFeatureConfiguration> codec, Species species, boolean mega) {
        super(codec);
        this.species = species;
        this.mega = mega;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();

        int height = (mega ? species.baseHeight2x2 : species.baseHeight1x1) + random.nextInt(4);
        if (oy <= level.getMinY() + 2 || oy + height + 4 >= level.getMaxY() - 1) {
            return false;
        }

        // Verify soil below, zero overhead worldgen tree stacking, and headroom above
        int span = mega ? 1 : 0;
        boolean isSaplingGrowth = level instanceof net.minecraft.server.level.ServerLevel;
        net.minecraft.world.level.ChunkPos centerChunk = new net.minecraft.world.level.ChunkPos(origin);
        BlockPos.MutableBlockPos scratch = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx <= span; dx++) {
            for (int dz = 0; dz <= span; dz++) {
                BlockState below = level.getBlockState(new BlockPos(ox + dx, oy - 1, oz + dz));
                if (!isValidSoil(below)) {
                    return false;
                }
                if (!isSaplingGrowth
                        && PonderosaSpireAmberPineFeature.hasWorldgenTreeConflictOverhead(level, centerChunk, scratch, ox + dx, oy - 1, oz + dz)) {
                    return false;
                }
                for (int y = 0; y <= height; y++) {
                    BlockState cur = level.getBlockState(new BlockPos(ox + dx, oy + y, oz + dz));
                    if (!isTreeReplaceable(cur) || (!isSaplingGrowth && PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(cur))) {
                        return false;
                    }
                }
            }
        }

        Block logBlock = resolve(species.logId, Blocks.OAK_LOG);
        Block woodBlock = resolve(species.woodId, logBlock);
        Block leavesBlock = resolve(species.leavesId, Blocks.OAK_LEAVES);

        BlockState logY = axisState(logBlock, Direction.Axis.Y);
        BlockState woodY = axisState(woodBlock, Direction.Axis.Y);
        BlockState leaves = leavesBlock.defaultBlockState();

        // Optional mangrove prop-roots or buttress flares
        if (species == Species.VOID_BLIGHT_MANGROVE) {
            Block rootBlock = resolve("void_blight_mangrove_root", woodBlock);
            BlockState rootState = rootBlock.defaultBlockState();
            int[][] props = mega ? new int[][]{{-1, 0}, {2, 1}, {0, -1}, {1, 2}} : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] p : props) {
                if (random.nextFloat() < 0.85F) {
                    setIfReplaceable(level, new BlockPos(ox + p[0], oy, oz + p[1]), rootState);
                    if (mega || random.nextBoolean()) {
                        setIfReplaceable(level, new BlockPos(ox + p[0], oy + 1, oz + p[1]), rootState);
                    }
                }
            }
        } else if (species.buttressed && (mega || species == Species.ABYSSAL_SPORE_CYPRESS || species == Species.BLOOD_ROOT_IRON_OAK)) {
            int[][] knees = mega ? new int[][]{{-1, 0}, {2, 1}, {0, -1}, {1, 2}} : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] k : knees) {
                if (random.nextFloat() < 0.70F) {
                    setIfReplaceable(level, new BlockPos(ox + k[0], oy, oz + k[1]), woodY);
                }
            }
        }

        // Main trunk
        for (int y = 0; y < height; y++) {
            for (int dx = 0; dx <= span; dx++) {
                for (int dz = 0; dz <= span; dz++) {
                    BlockState trunk = logY;
                    if (species == Species.RUBBER && trunk.hasProperty(RubberLogBlock.HAS_RESIN) && y >= 1 && y <= height - 3 && random.nextInt(4) == 0) {
                        Direction face = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                        trunk = trunk.setValue(RubberLogBlock.HAS_RESIN, true).setValue(RubberLogBlock.RESIN_FACING, face);
                    }
                    level.setBlock(new BlockPos(ox + dx, oy + y, oz + dz), trunk, 3);
                }
            }
        }

        // Species-shaped canopy
        if (species == Species.PYRE_ASH_CEDAR || species == Species.ABYSSAL_SPORE_CYPRESS) {
            placeTieredConiferCanopy(level, ox, oy, oz, height, span, leaves);
        } else if (species == Species.STARLIGHT_AETHER_BIRCH || species == Species.RUBBER) {
            placeSlenderSpireCanopy(level, ox, oy, oz, height, span, leaves);
        } else {
            placeBroadDomedCanopy(level, random, ox, oy, oz, height, span, logBlock, leaves);
        }

        // Species-specific hanging accents (Astral-Veil Willow vines & Materia-Echo fruit)
        if (species == Species.ASTRAL_VEIL_WILLOW) {
            Block vineBlock = resolve("astral_veil_willow_vines", null);
            if (vineBlock != null) {
                int r = mega ? 4 : 3;
                int rimY = oy + height - 2;
                for (int dx = -r; dx <= r + span; dx++) {
                    for (int dz = -r; dz <= r + span; dz++) {
                        double cx = dx - (span * 0.5D);
                        double cz = dz - (span * 0.5D);
                        double d2 = cx * cx + cz * cz;
                        if (d2 >= (r - 1) * (r - 1) && d2 <= r * r + 1.5D && random.nextFloat() < 0.55F) {
                            int vLen = 1 + random.nextInt(3);
                            BlockState vineState = vineBlock.defaultBlockState();
                            for (int v = 1; v <= vLen; v++) {
                                BlockPos vp = new BlockPos(ox + dx, rimY - v, oz + dz);
                                if (level.getBlockState(vp).isAir() && vineState.canSurvive(level, vp)) {
                                    level.setBlock(vp, vineState, 3);
                                } else {
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        } else if (species == Species.MATERIA_ECHO) {
            Block fruitBlock = resolve("materia_echo_fruit", null);
            if (fruitBlock != null) {
                int r = mega ? 3 : 2;
                int baseLeafY = oy + height - 2;
                for (int dx = -r; dx <= r + span; dx++) {
                    for (int dz = -r; dz <= r + span; dz++) {
                        if ((dx == 0 || dx == span) && (dz == 0 || dz == span)) continue;
                        BlockPos leafCheck = new BlockPos(ox + dx, baseLeafY, oz + dz);
                        BlockPos belowLeaf = leafCheck.below();
                        if (level.getBlockState(leafCheck).is(leavesBlock) && level.getBlockState(belowLeaf).isAir() && random.nextInt(6) == 0) {
                            BlockState fruitState = fruitBlock.defaultBlockState();
                            if (fruitState.hasProperty(MateriaEchoFruitBlock.AGE)) {
                                fruitState = fruitState.setValue(MateriaEchoFruitBlock.AGE, random.nextInt(3));
                            }
                            level.setBlock(belowLeaf, fruitState, 3);
                        }
                    }
                }
            }
        } else {
            ddraig.net.entropica.block.trees.EchoFruitingLeavesHelper.tryPlaceRareWorldgenEchoFruit(
                    level, new BlockPos(ox, oy + height - 2, oz), random, mega ? 20 : 32);
        }

        return true;
    }

    private static void placeTieredConiferCanopy(WorldGenLevel level, int ox, int oy, int oz, int height, int span, BlockState leaves) {
        int start = Math.max(5, height / 2 - 1);
        for (int y = start; y <= height + 2; y++) {
            int r = (y >= height + 1) ? 1 : (y >= height - 1 ? 2 : ((y % 2 == 0) ? (2 + span) : (1 + span)));
            for (int dx = -r; dx <= r + span; dx++) {
                for (int dz = -r; dz <= r + span; dz++) {
                    double cx = dx - span * 0.5D;
                    double cz = dz - span * 0.5D;
                    if (cx * cx + cz * cz <= (r + 0.35D) * (r + 0.35D)) {
                        setLeafIfAir(level, new BlockPos(ox + dx, oy + y, oz + dz), leaves);
                    }
                }
            }
        }
    }

    private static void placeSlenderSpireCanopy(WorldGenLevel level, int ox, int oy, int oz, int height, int span, BlockState leaves) {
        int start = Math.max(5, height - 5);
        for (int y = start; y <= height + 1; y++) {
            int r = (y >= height) ? 1 : (2 + span - ((y == start) ? 1 : 0));
            for (int dx = -r; dx <= r + span; dx++) {
                for (int dz = -r; dz <= r + span; dz++) {
                    double cx = dx - span * 0.5D;
                    double cz = dz - span * 0.5D;
                    if (cx * cx + cz * cz <= (r + 0.25D) * (r + 0.25D)) {
                        setLeafIfAir(level, new BlockPos(ox + dx, oy + y, oz + dz), leaves);
                    }
                }
            }
        }
    }

    private static void placeBroadDomedCanopy(WorldGenLevel level, RandomSource random, int ox, int oy, int oz, int height, int span, Block logBlock, BlockState leaves) {
        // Short upper boughs on larger trees
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (span > 0 || random.nextBoolean()) {
                int bx = ox + (dir.getStepX() > 0 ? span + 1 : (dir.getStepX() < 0 ? -1 : 0));
                int bz = oz + (dir.getStepZ() > 0 ? span + 1 : (dir.getStepZ() < 0 ? -1 : 0));
                setIfReplaceable(level, new BlockPos(bx, oy + height - 2, bz), axisState(logBlock, dir.getAxis()));
            }
        }
        int baseR = span > 0 ? 4 : 3;
        for (int dy = -2; dy <= 1; dy++) {
            int r = (dy == 1) ? (baseR - 2) : (dy == 0 ? (baseR - 1) : baseR);
            for (int dx = -r; dx <= r + span; dx++) {
                for (int dz = -r; dz <= r + span; dz++) {
                    double cx = dx - span * 0.5D;
                    double cz = dz - span * 0.5D;
                    if (cx * cx + cz * cz <= (r + 0.35D) * (r + 0.35D)) {
                        setLeafIfAir(level, new BlockPos(ox + dx, oy + height + dy, oz + dz), leaves);
                    }
                }
            }
        }
    }

    private static boolean isValidSoil(BlockState state) {
        return state.is(BlockTags.DIRT)
                || state.is(Blocks.FARMLAND)
                || state.is(Blocks.MUD)
                || state.is(Blocks.CLAY)
                || CandelabraSoulfireAshFeature.isVolcanicOrSoil(state)
                || PonderosaSpireAmberPineFeature.isSoilOrRockBase(state);
    }

    private static boolean isTreeReplaceable(BlockState state) {
        return state.isAir()
                || state.canBeReplaced()
                || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.LEAVES);
    }

    private static void setIfReplaceable(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (isTreeReplaceable(level.getBlockState(pos))) {
            level.setBlock(pos, state, 3);
        }
    }

    private static void setLeafIfAir(WorldGenLevel level, BlockPos pos, BlockState leaves) {
        BlockState cur = level.getBlockState(pos);
        if (cur.isAir() || cur.canBeReplaced()) {
            level.setBlock(pos, leaves, 3);
        }
    }

    private static Block resolve(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path)).orElse(fallback);
    }

    private static BlockState axisState(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }
}
