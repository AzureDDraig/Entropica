package ddraig.net.entropica.worldgen.feature.biome49;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #49 Feature #8: Ossified Sanguine &amp; Bone-Tip Root Spur ({@code crimson_orchard_bone_root_eruption}).
 * Low curving {@code Sanguine Stone} surface spur tipped with a directional {@link Blocks#BONE_BLOCK} claw,
 * echoing the larger {@code SanguineBoneTendrilCarver} tendrils across the orchard floor.
 */
public class CrimsonOrchardBoneRootEruptionFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardBoneRootEruptionFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardBoneRootEruptionFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, origin.getX(), origin.getY(), origin.getZ());
        if (gy == Integer.MIN_VALUE) {
            return false;
        }

        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockState stone = Biome49FeatureHelper.sanguineStone();
        BlockState boneTip = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, dir.getAxis());

        BlockPos base = new BlockPos(origin.getX(), gy, origin.getZ());
        Biome49FeatureHelper.setBlockSafe(level, center, base, stone);
        Biome49FeatureHelper.setBlockSafe(level, center, base.above(1), stone);
        Biome49FeatureHelper.setBlockSafe(level, center, base.above(2), stone);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextBoolean()) {
                BlockPos collar = base.relative(side);
                if (Biome49FeatureHelper.isOrchardGroundOrStone(level.getBlockState(collar))) {
                    Biome49FeatureHelper.setBlockSafe(level, center, collar, stone);
                }
            }
        }
        BlockPos lean = base.above(3).relative(dir);
        Biome49FeatureHelper.setBlockSafe(level, center, lean, stone);
        BlockPos claw = lean.relative(dir);
        Biome49FeatureHelper.setBlockSafe(level, center, claw, boneTip);
        return true;
    }
}
