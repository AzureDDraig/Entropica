package ddraig.net.entropica.block.biome37;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;
import org.jetbrains.annotations.Nullable;

/**
 * Shared {@code GrassBlock}/{@code SpreadingSnowyDirtBlock}-equivalent spreading and light-survival
 * rules for all Entropica Overgrown turf-on-rock blocks:
 * <ul>
 *   <li>{@link Blocks#STONE} &rarr; {@code entropica:overgrown_stone}</li>
 *   <li>{@code entropica:aureate_calcite} &rarr; {@code entropica:overgrown_aureate_calcite}</li>
 *   <li>{@link Blocks#CALCITE} &rarr; {@code entropica:overgrown_calcite}</li>
 *   <li>{@link Blocks#DIORITE} &rarr; {@code entropica:overgrown_diorite}</li>
 *   <li>{@link Blocks#GRANITE} &rarr; {@code entropica:overgrown_granite}</li>
 *   <li>{@link Blocks#DEEPSLATE} &rarr; {@code entropica:overgrown_deepslate} (rolling {@link DeepMossType}:
 *       {@code Normal}, {@code 5} Deep Moss colors, or {@code 5} Glowing Deep Moss variants!)</li>
 * </ul>
 */
public final class OvergrownSpreadHelper {

    public static final ResourceLocation AUREATE_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aureate_calcite");
    public static final ResourceLocation OVERGROWN_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_stone");
    public static final ResourceLocation OVERGROWN_AUREATE_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_aureate_calcite");
    public static final ResourceLocation OVERGROWN_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_calcite");
    public static final ResourceLocation OVERGROWN_DIORITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_diorite");
    public static final ResourceLocation OVERGROWN_GRANITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_granite");
    public static final ResourceLocation OVERGROWN_DEEPSLATE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_deepslate");

    private OvergrownSpreadHelper() {
    }

    public static boolean canBeOvergrown(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        BlockState aboveState = level.getBlockState(abovePos);
        if (aboveState.is(Blocks.SNOW) && aboveState.getValue(SnowLayerBlock.LAYERS) == 1) {
            return true;
        }
        if (aboveState.getFluidState().getAmount() == 8) {
            return false;
        }
        int lightBlocked = LightEngine.getLightBlockInto(state, aboveState, Direction.UP, aboveState.getLightBlock());
        return lightBlocked < 15;
    }

    public static boolean canPropagate(BlockState targetOvergrownState, LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        return canBeOvergrown(targetOvergrownState, level, pos) && !level.getFluidState(abovePos).is(FluidTags.WATER);
    }

    @Nullable
    public static BlockState getOvergrownStateForRock(BlockState rockState) {
        return getOvergrownStateForRock(rockState, null, BlockPos.ZERO, 15, null);
    }

    @Nullable
    public static BlockState getOvergrownStateForRock(
            BlockState rockState,
            @Nullable RandomSource random,
            BlockPos targetPos,
            int brightness,
            @Nullable DeepMossType sourceStrain
    ) {
        if (rockState == null || rockState.isAir()) {
            return null;
        }
        if (rockState.is(Blocks.DEEPSLATE)) {
            BlockState base = resolveDefaultState(OVERGROWN_DEEPSLATE_ID);
            if (base != null && base.hasProperty(OvergrownDeepslateBlock.MOSS_TYPE)) {
                DeepMossType propagated = DeepMossType.chooseRandomGrowthForDeepslate(random, targetPos, brightness, sourceStrain);
                return base.setValue(OvergrownDeepslateBlock.MOSS_TYPE, propagated);
            }
            return base;
        }
        // Specialized colored & glowing Deep Moss colonies only colonize Deepslate so they never spawn green Overgrown Stone/Granite inside colored caves
        if (sourceStrain != null && sourceStrain != DeepMossType.NORMAL) {
            return null;
        }
        if (rockState.is(Blocks.STONE)) {
            return resolveDefaultState(OVERGROWN_STONE_ID);
        }
        if (rockState.is(Blocks.CALCITE)) {
            return resolveDefaultState(OVERGROWN_CALCITE_ID);
        }
        if (rockState.is(Blocks.DIORITE)) {
            return resolveDefaultState(OVERGROWN_DIORITE_ID);
        }
        if (rockState.is(Blocks.GRANITE)) {
            return resolveDefaultState(OVERGROWN_GRANITE_ID);
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(rockState.getBlock());
        if (AUREATE_CALCITE_ID.equals(key)) {
            return resolveDefaultState(OVERGROWN_AUREATE_CALCITE_ID);
        }
        return null;
    }

    public static boolean isOvergrownTurfBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!Entropica.MODID.equals(key.getNamespace())) {
            return false;
        }
        String path = key.getPath();
        return "overgrown_stone".equals(path)
                || "overgrown_aureate_calcite".equals(path)
                || "overgrown_calcite".equals(path)
                || "overgrown_diorite".equals(path)
                || "overgrown_granite".equals(path)
                || "overgrown_deepslate".equals(path)
                || "lagoon_overgrown_stone".equals(path)
                || "abyssal_root_stone".equals(path);
    }

    public static void randomTickOvergrown(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random,
            BlockState baseRockState
    ) {
        randomTickOvergrown(state, level, pos, random, baseRockState, 9, null);
    }

    public static void randomTickOvergrown(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random,
            BlockState baseRockState,
            int minBrightness
    ) {
        randomTickOvergrown(state, level, pos, random, baseRockState, minBrightness, null);
    }

    public static void randomTickOvergrown(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random,
            BlockState baseRockState,
            int minBrightness,
            @Nullable DeepMossType sourceStrain
    ) {
        if (!canBeOvergrown(state, level, pos)) {
            level.setBlockAndUpdate(pos, baseRockState);
            return;
        }
        int brightness = level.getMaxLocalRawBrightness(pos.above());
        if (brightness >= Math.min(minBrightness, 5)) {
            for (int i = 0; i < 4; i++) {
                BlockPos targetPos = pos.offset(
                        random.nextInt(3) - 1,
                        random.nextInt(5) - 3,
                        random.nextInt(3) - 1
                );
                BlockState targetRock = level.getBlockState(targetPos);
                int requiredLight = targetRock.is(Blocks.DEEPSLATE) ? Math.min(minBrightness, 5) : minBrightness;
                if (brightness < requiredLight) {
                    continue;
                }
                int targetBrightness = level.getMaxLocalRawBrightness(targetPos.above());
                BlockState overgrownTarget = getOvergrownStateForRock(targetRock, random, targetPos, targetBrightness, sourceStrain);
                if (overgrownTarget != null && canPropagate(overgrownTarget, level, targetPos)) {
                    level.setBlockAndUpdate(targetPos, overgrownTarget);
                }
            }
        }
    }

    @Nullable
    private static BlockState resolveDefaultState(ResourceLocation id) {
        return BuiltInRegistries.BLOCK.getOptional(id)
                .map(Block::defaultBlockState)
                .orElse(null);
    }
}
