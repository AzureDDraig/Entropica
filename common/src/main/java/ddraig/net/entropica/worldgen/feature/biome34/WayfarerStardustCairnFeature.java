package ddraig.net.entropica.worldgen.feature.biome34;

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
 * Biome #34 Feature #11: Wayfarer Stardust Cairn ({@code astral_valleys_wayfarer_stardust_cairn}).
 * Pure-cube uncarved Astral Marble & Astral Impactite trail marker topped with a Stardust Crystal Cluster.
 * Strictly 0 stairs, slabs, fences, bricks, or lanterns!
 */
public class WayfarerStardustCairnFeature extends Feature<NoneFeatureConfiguration> {

    public WayfarerStardustCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), 4, 6);
        if (gy == Integer.MIN_VALUE || gy + 7 >= level.getMaxY() - 2) {
            return false;
        }

        BlockState marble = AstralValleysFeatureHelper.astralMarble();
        BlockState impactite = AstralValleysFeatureHelper.astralImpactite();
        BlockState crystal = AstralValleysFeatureHelper.stardustCrystalBlock();

        // 3x3 cross base
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 2) {
                    BlockState b = ((dx + dz) % 2 == 0) ? marble : impactite;
                    AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, origin.getX() + dx, gy, origin.getZ() + dz, impactite, b, 3);
                    if (Math.abs(dx) + Math.abs(dz) <= 1) {
                        AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, origin.getX() + dx, gy + 1, origin.getZ() + dz, b);
                    }
                }
            }
        }
        AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, origin.getX(), gy + 2, origin.getZ(), marble);
        AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, origin.getX(), gy + 3, origin.getZ(), crystal);
        cursor.set(origin.getX(), gy + 4, origin.getZ());
        if (AstralValleysFeatureHelper.isWithinWriteWindow(center, origin.getX(), origin.getZ()) && level.getBlockState(cursor).isAir()) {
            level.setBlock(cursor, AstralValleysFeatureHelper.stardustCrystalCluster(Direction.UP), 2);
        }
        return true;
    }
}
