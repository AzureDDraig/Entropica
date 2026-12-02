package ddraig.net.entropica.worldgen.feature.biome25;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #25 Feature 10: {@code frost_tomb_barrow_siphon_waymarker_post}
 * Ancient rough-stone trail cairn ({@code Cobbled Deepslate}, {@code Tuff}, {@code Basalt Column},
 * &amp; sideways {@code Silver-Pine} crossarm) suspending a glowing {@code Crypt-Siphon Lantern}
 * that wards a {@code 14}-block zone against {@code Necrotic Cold} undead empowerment!
 */
public class BarrowWaymarkerCairnFeature extends Feature<NoneFeatureConfiguration> {

    public BarrowWaymarkerCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 60 || rawOrigin.getY() >= level.getMaxY() - 9) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 3, centerChunk.getMaxBlockX() - 3);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 3, centerChunk.getMaxBlockZ() - 3);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 2, 3);
        if (gy == Integer.MIN_VALUE || Biome25FeatureHelper.isNearCatacombsStructure(level, centerChunk, cursor, cx, gy, cz, 8)) {
            return false;
        }

        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        Biome25FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, cx, gy, cz, tuff, cobbledDeep, 3);

        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (random.nextBoolean()) {
                int bx = cx + d.getStepX();
                int bz = cz + d.getStepZ();
                int bGy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, bx, gy, bz, 1, 2);
                if (bGy != Integer.MIN_VALUE && Math.abs(bGy - gy) <= 1) {
                    Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, bGy + 1, bz, cobbledDeep);
                }
            }
        }

        Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 1, cz, cobbledDeep);
        Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 2, cz,
                Biome25FeatureHelper.basaltColumn(Direction.Axis.Y));
        Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 3, cz,
                Biome25FeatureHelper.basaltColumn(Direction.Axis.Y));
        Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 4, cz,
                Biome25FeatureHelper.aegisPlatedStone());

        Direction armDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int ax = cx + armDir.getStepX();
        int az = cz + armDir.getStepZ();
        Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, ax, gy + 4, az,
                Biome25FeatureHelper.silverPineWood(armDir.getAxis()));
        Biome25FeatureHelper.safeSetAirOrLeaves(level, centerChunk, cursor, ax, gy + 3, az,
                Biome25FeatureHelper.cryptSiphonLantern(true));
        return true;
    }
}
