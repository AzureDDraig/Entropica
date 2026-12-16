package ddraig.net.entropica.worldgen.feature.biome50;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #50 Feature #1: Modular Jigsaw Starlight Parallax River ({@code astral_grove_starlight_jigsaw_river}).
 * <p>
 * Assembles the 12 non-repeating modular {@code mossy_meadow_buttercup_brook/*.nbt} Jigsaw stream/river templates,
 * reskinning every bank, boulder, riverbed, and bloom into {@code Astral Marble}, {@code Runed Astral Marble},
 * {@code Overgrown Stone}, {@code Auroral Feather-Moss}, {@code Vitae Moss}, {@code Auroral Lily Pads},
 * {@code Stardust Bells}, and {@code Astral Lupines} ({@code 0} {@code Astral Mirror} blocks!), and widens
 * a natural river bend pool around the origin so {@code WaterOpticalMode.STARLIGHT_PARALLAX} gleams across
 * broad starlit water!
 */
public class AstralGroveJigsawRiverFeature extends Feature<NoneFeatureConfiguration> {

    public AstralGroveJigsawRiverFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveJigsawRiverFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos center = new ChunkPos(context.origin());
        RandomSource random = context.random();

        boolean placedJigsaw = Biome46FeatureHelper.assembleAndPlaceReskinnedBrook(
                level,
                center,
                random,
                context.origin(),
                Biome46FeatureHelper.BUTTERCUP_BROOK_FOLDER,
                AstralGroveJigsawRiverFeature::reskinToAstralGroveRiver
        );

        // Also sculpt a wider natural river-bend reach at the Jigsaw hub if solid terrain is present,
        // giving Starlight Nautiluses & the 3D STARLIGHT_PARALLAX cosmos renderer a broad crystal-clear river basin!
        boolean carvedBend = carveWidenedStarlightRiverBend(level, center, context.origin(), random);
        return placedJigsaw || carvedBend;
    }

    public static BlockState reskinToAstralGroveRiver(BlockState state, RandomSource random) {
        if (state == null || state.isAir()) {
            return Blocks.AIR.defaultBlockState();
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return switch (path) {
            case "vitae_spring_stone", "calcite" -> random.nextInt(100) < 18
                    ? Biome50FeatureHelper.runedAstralMarble()
                    : Biome50FeatureHelper.astralMarble();
            case "clay", "gravel" -> random.nextInt(100) < 60
                    ? Biome50FeatureHelper.astralMarble()
                    : Biome50FeatureHelper.starlitLoam();
            case "auroral_lily_pad", "lily_pad" -> Biome50FeatureHelper.auroralLilyPad();
            case "auroral_buttercup", "meadow_butter_bell", "sun_dew_clover" -> pickAstralRiverBloom(random);
            case "overgrown_stone" -> random.nextInt(100) < 40
                    ? Biome50FeatureHelper.auroralFeatherMoss()
                    : Biome50FeatureHelper.overgrownStone();
            case "vitae_moss", "moss_block" -> random.nextBoolean()
                    ? Biome50FeatureHelper.auroralFeatherMoss()
                    : Biome50FeatureHelper.vitaeMoss();
            case "water" -> Blocks.WATER.defaultBlockState();
            default -> state;
        };
    }

    private static BlockState pickAstralRiverBloom(RandomSource random) {
        int roll = random.nextInt(3);
        if (roll == 0) {
            return Biome50FeatureHelper.stardustBell();
        }
        if (roll == 1) {
            return Biome50FeatureHelper.astralLupine();
        }
        return Biome50FeatureHelper.silverStarFern();
    }

    private static boolean carveWidenedStarlightRiverBend(WorldGenLevel level, ChunkPos center, BlockPos origin, RandomSource random) {
        int gy = Biome50FeatureHelper.findGroveGroundY(level, origin.getX(), origin.getZ());
        if (gy == Integer.MIN_VALUE || gy < level.getSeaLevel() - 2) {
            return false;
        }
        // Check perimeter bank stability so water never spills off a cliff!
        for (int dx = -6; dx <= 6; dx += 3) {
            for (int dz = -6; dz <= 6; dz += 3) {
                int py = Biome50FeatureHelper.findGroveGroundY(level, origin.getX() + dx, origin.getZ() + dz);
                if (py == Integer.MIN_VALUE || py < gy - 1) {
                    return false;
                }
            }
        }

        double angle = random.nextDouble() * Math.PI;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        int placed = 0;

        for (int t = -9; t <= 9; t++) {
            double bendOffset = Math.sin(t * 0.34D) * 2.2D;
            double cx = origin.getX() + t * cos - bendOffset * sin;
            double cz = origin.getZ() + t * sin + bendOffset * cos;

            for (int ox = -4; ox <= 4; ox++) {
                for (int oz = -4; oz <= 4; oz++) {
                    double d = Math.hypot(ox, oz);
                    if (d > 3.8D) {
                        continue;
                    }
                    int wx = (int) Math.round(cx + ox);
                    int wz = (int) Math.round(cz + oz);
                    BlockPos surfPos = new BlockPos(wx, gy, wz);
                    if (d <= 2.3D) {
                        int depth = d <= 1.3D ? 2 : 1;
                        for (int dy = 1; dy <= 3; dy++) {
                            Biome50FeatureHelper.safeSetBlock(level, center, surfPos.above(dy), Blocks.AIR.defaultBlockState());
                        }
                        for (int dy = 0; dy > -depth; dy--) {
                            Biome50FeatureHelper.safeSetBlock(level, center, surfPos.offset(0, dy, 0), Blocks.WATER.defaultBlockState());
                            placed++;
                        }
                        BlockState bed = (random.nextInt(7) == 0)
                                ? Biome50FeatureHelper.runedAstralMarble()
                                : Biome50FeatureHelper.astralMarble();
                        Biome50FeatureHelper.safeSetBlock(level, center, surfPos.below(depth), bed);
                    } else {
                        BlockState bank = (random.nextInt(3) == 0)
                                ? Biome50FeatureHelper.astralMarble()
                                : (random.nextBoolean() ? Biome50FeatureHelper.auroralFeatherMoss() : Biome50FeatureHelper.vitaeMoss());
                        Biome50FeatureHelper.safeSetBlock(level, center, surfPos, bank);
                        Biome50FeatureHelper.safeSetBlock(level, center, surfPos.below(), Biome50FeatureHelper.astralMarble());
                        if (level.getBlockState(surfPos.above()).isAir() && random.nextInt(5) == 0) {
                            Biome50FeatureHelper.placePlantSafe(level, center, surfPos.above(), pickAstralRiverBloom(random));
                        }
                    }
                }
            }
        }
        return placed > 0;
    }
}
