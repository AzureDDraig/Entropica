package ddraig.net.entropica.worldgen.feature.biome26;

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
 * Biome #26 Feature 6: {@code void_cracked_alpine_natural_rift_arch}
 * Natural alpine crag arch sculpted from {@code aegis_plated_stone}, {@code Deepslate},
 * {@code Cobbled Deepslate}, and {@code Obsidian} — strictly zero cut masonry!
 */
public class NaturalObsidianRiftArchFeature extends Feature<NoneFeatureConfiguration> {

    public NaturalObsidianRiftArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 16) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        Direction spanDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction thickDir = spanDir.getClockWise();
        int halfSpan = 4 + random.nextInt(2); // 9..11 block total span
        int archHeight = 6 + random.nextInt(3); // 6..8 blocks crown height

        int ax1 = cx - spanDir.getStepX() * halfSpan;
        int az1 = cz - spanDir.getStepZ() * halfSpan;
        int ax2 = cx + spanDir.getStepX() * halfSpan;
        int az2 = cz + spanDir.getStepZ() * halfSpan;

        int gy1 = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, ax1, rawOrigin.getY(), az1, 5, 7);
        int gy2 = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, ax2, rawOrigin.getY(), az2, 5, 7);
        if (gy1 == Integer.MIN_VALUE || gy2 == Integer.MIN_VALUE || Math.abs(gy1 - gy2) > 6) {
            return false;
        }
        if (Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, (gy1 + gy2) / 2, cz, 10)) {
            return false;
        }

        BlockState aegisStone = Biome26FeatureHelper.aegisPlatedStone();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();

        // Root both abutment piers firmly into the crag
        for (int endSign : new int[]{-1, 1}) {
            int baseGy = endSign < 0 ? gy1 : gy2;
            int px = cx + spanDir.getStepX() * halfSpan * endSign;
            int pz = cz + spanDir.getStepZ() * halfSpan * endSign;
            for (int ds = -1; ds <= 1; ds++) {
                for (int dt = -1; dt <= 1; dt++) {
                    int fx = px + spanDir.getStepX() * ds + thickDir.getStepX() * dt;
                    int fz = pz + spanDir.getStepZ() * ds + thickDir.getStepZ() * dt;
                    Biome26FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, fx, baseGy + 1, fz, cobbledDeep, aegisStone, 6);
                }
            }
        }

        // Sweep parabolic crag arch rib across span
        int steps = halfSpan * 4;
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / (double) steps; // 0..1
            double u = t * 2.0D - 1.0D; // -1..+1
            double baseLineY = Mth.lerp(t, gy1, gy2);
            double archCurveY = baseLineY + (1.0D - u * u) * archHeight;
            int wxCenter = Mth.floor(cx + u * halfSpan * spanDir.getStepX());
            int wzCenter = Mth.floor(cz + u * halfSpan * spanDir.getStepZ());
            int wyCenter = Mth.floor(archCurveY);

            int halfThick = (Math.abs(u) > 0.65D) ? 1 : 0;
            int vertThick = (Math.abs(u) > 0.72D) ? 2 : 1;

            for (int dt = -halfThick; dt <= halfThick; dt++) {
                int wx = wxCenter + thickDir.getStepX() * dt;
                int wz = wzCenter + thickDir.getStepZ() * dt;
                for (int dy = 0; dy <= vertThick; dy++) {
                    int wy = wyCenter + dy;
                    int roll = Math.floorMod(wx * 13 + wy * 29 + wz * 17, 10);
                    BlockState mat = (roll < 4) ? aegisStone : ((roll < 7) ? deepslate : obsidian);
                    Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, wy, wz, mat);
                }
            }

            if (Math.abs(u) <= 0.35D && i % 3 == 0) {
                Biome26FeatureHelper.tryPlaceCrystalCluster(
                        level, centerChunk, cursor, wxCenter, wyCenter - 1, wzCenter, Direction.DOWN, false);
            }
        }

        return true;
    }
}
