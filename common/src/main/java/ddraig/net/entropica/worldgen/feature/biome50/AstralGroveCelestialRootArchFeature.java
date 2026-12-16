package ddraig.net.entropica.worldgen.feature.biome50;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #50 Feature #9 (SF2): Overgrown Celestial Marble Ring-Arch ({@code astral_grove_celestial_root_arch}).
 * <p>
 * Grounds both piers of a weathered {@code Astral Marble} &amp; {@code Runed Astral Marble} crescent arch
 * deep into the starlit turf ({@code 0} floating blocks!) while living {@code L2 Constellation Wood}
 * roots and glowing translucent seafoam heartwood twine across the keystone, dripping {@code Star-Dew Beard-Moss}.
 */
public class AstralGroveCelestialRootArchFeature extends Feature<NoneFeatureConfiguration> {

    public AstralGroveCelestialRootArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveCelestialRootArchFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        RandomSource random = context.random();

        boolean alongX = random.nextBoolean();
        int spanHalf = 4;
        int gyA = Biome50FeatureHelper.findGroveGroundY(level,
                origin.getX() - (alongX ? spanHalf : 0),
                origin.getZ() - (alongX ? 0 : spanHalf));
        int gyB = Biome50FeatureHelper.findGroveGroundY(level,
                origin.getX() + (alongX ? spanHalf : 0),
                origin.getZ() + (alongX ? 0 : spanHalf));
        if (gyA == Integer.MIN_VALUE || gyB == Integer.MIN_VALUE || Math.abs(gyA - gyB) > 4) {
            return false;
        }

        int baseY = Math.min(gyA, gyB);
        Direction.Axis archAxis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        BlockState marble = Biome50FeatureHelper.astralMarble();
        BlockState mossyStone = Biome50FeatureHelper.overgrownStone();
        BlockState runed = Biome50FeatureHelper.runedAstralMarble();
        BlockState rootWood = Biome50FeatureHelper.constellationWoodAllBark(archAxis);
        BlockState glowingCore = Biome50FeatureHelper.strippedConstellationWoodLog(archAxis);
        BlockState beardMoss = Biome50FeatureHelper.starDewBeardMoss();

        // Ground both arch piers down -3 blocks below baseY so neither pier ever floats!
        for (int end : new int[]{-spanHalf, spanHalf}) {
            for (int y = baseY - 3; y <= baseY + 1; y++) {
                BlockPos p = new BlockPos(
                        origin.getX() + (alongX ? end : 0),
                        y,
                        origin.getZ() + (alongX ? 0 : end));
                Biome50FeatureHelper.safeSetBlock(level, center, p, (y <= baseY) ? mossyStone : marble);
            }
        }

        // Semicircular celestial crescent arch (radius = 4.2, height = 5) wrapped by living L2 roots
        for (int i = 0; i <= 24; i++) {
            double theta = (i / 24.0D) * Math.PI;
            int offset = (int) Math.round(-Math.cos(theta) * spanHalf);
            int dy = (int) Math.round(Math.sin(theta) * 5.0D);
            int wx = origin.getX() + (alongX ? offset : 0);
            int wz = origin.getZ() + (alongX ? 0 : offset);
            BlockPos archPos = new BlockPos(wx, baseY + dy, wz);

            BlockState st = (Math.abs(offset) <= 1) ? runed : (random.nextInt(4) == 0 ? mossyStone : marble);
            Biome50FeatureHelper.safeSetBlock(level, center, archPos, st);

            // Twining L2 Constellation Wood root & glowing seafoam heartwood cresting the arch
            int sideShift = (i % 6 < 3) ? 1 : -1;
            BlockPos rootPos = alongX ? archPos.offset(0, 0, sideShift) : archPos.offset(sideShift, 0, 0);
            if (dy <= 2 || i % 3 == 0) {
                Biome50FeatureHelper.safeSetBlock(level, center, rootPos, (dy >= 4) ? glowingCore : rootWood);
            }
            if (dy >= 3 && random.nextInt(3) == 0 && level.getBlockState(archPos.below()).isAir()) {
                Biome50FeatureHelper.safeSetBlock(level, center, archPos.below(), beardMoss);
            }
            if (dy >= 4 && random.nextInt(3) == 0) {
                Biome50FeatureHelper.safeSetBlock(level, center, archPos.above(), Biome50FeatureHelper.auroralFeatherMoss());
            }
        }

        return true;
    }
}
