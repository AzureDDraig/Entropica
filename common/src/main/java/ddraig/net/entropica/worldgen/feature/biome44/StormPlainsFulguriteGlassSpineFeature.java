package ddraig.net.entropica.worldgen.feature.biome44;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #44 Feature #8: Fulgurite Glass Spine ({@code storm_swept_plains_fulgurite_spine}).
 * Raises an angled lightning-fused {@code wind_sheared_fulgurite} and {@code charged_fulgurite}
 * glass spine erupting out of a grounded {@code fulgurite_gravel_glass} prairie seam.
 */
public class StormPlainsFulguriteGlassSpineFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsFulguriteGlassSpineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        if (!Biome44FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome44FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int anchorY = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (anchorY == Integer.MIN_VALUE || anchorY + 7 >= level.getMaxY() - 2) {
            return false;
        }

        Direction strikeDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction crossDir = strikeDir.getClockWise();
        int sx = strikeDir.getStepX();
        int sz = strikeDir.getStepZ();
        int cx = crossDir.getStepX();
        int cz = crossDir.getStepZ();

        for (int s = -2; s <= 2; s++) {
            int gy = Biome44FeatureHelper.findPrairieGroundYNear(
                    level, center, cursor, ox + sx * s, anchorY, oz + sz * s, 2, 3);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - anchorY) > 2) {
                return false;
            }
        }

        BlockState gravelGlass = Biome44FeatureHelper.fulguriteGravelGlass();
        BlockState windSheared = Biome44FeatureHelper.windShearedFulgurite();
        BlockState charged = Biome44FeatureHelper.chargedFulgurite();
        BlockState fulguriteSolid = Biome44FeatureHelper.fulguriteBlock();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();

        // 1. Grounded 5-6 block lightning-vitrified Fulgurite Gravel-Glass surface seam
        int seamLen = 5 + random.nextInt(2); // 5..6
        int start = -(seamLen / 2);
        for (int i = 0; i < seamLen; i++) {
            int step = start + i;
            int lat = (i == seamLen - 1 && random.nextBoolean()) ? 1 : 0;
            int wx = ox + sx * step + cx * lat;
            int wz = oz + sz * step + cz * lat;
            int gy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, wx, anchorY, wz, 2, 3);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }
            Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, andesite, gravelGlass, 3);

            // Narrow lateral scorched gravel-glass / coarse-dirt collar near the eruption core
            if (Math.abs(step) <= 1) {
                for (int side = -1; side <= 1; side += 2) {
                    int nx = wx + cx * side;
                    int nz = wz + cz * side;
                    int ngy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, nx, gy, nz, 1, 2);
                    if (ngy != Integer.MIN_VALUE && Math.abs(ngy - gy) <= 1) {
                        BlockState collar = (side > 0 && step == 0) ? gravelGlass : coarseDirt;
                        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, nx, ngy, nz, andesite, collar, 2);
                    }
                }
            }
        }

        // 2. Angled lightning-fused glass spine (3-5 blocks tall) stepping along strikeDir with connected pure cubes
        int spineHeight = 3 + random.nextInt(3); // 3..5 blocks tall
        int curX = ox - sx;
        int curZ = oz - sz;
        int baseGy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, curX, anchorY, curZ, 2, 3);
        if (baseGy == Integer.MIN_VALUE) {
            baseGy = anchorY;
        }

        // Low heel block anchoring the angled spine into the seam
        Biome44FeatureHelper.safeSetSoft(level, center, cursor, curX, baseGy + 1, curZ, fulguriteSolid);

        curX = ox;
        curZ = oz;
        for (int dy = 1; dy <= spineHeight; dy++) {
            if (dy == 2 || (spineHeight >= 5 && dy == 4)) {
                // Orthogonal step cube before shifting forward so the angled spine is 100% face-connected
                Biome44FeatureHelper.safeSetBlock(level, center, cursor, curX, anchorY + dy, curZ, windSheared);
                curX += sx;
                curZ += sz;
            }
            BlockState spineBlock;
            if (dy == 1) {
                spineBlock = charged; // Glowing high-voltage heart at eruption throat
            } else if (dy == spineHeight && random.nextBoolean()) {
                spineBlock = charged; // Crackling arc-fused apex
            } else {
                spineBlock = windSheared;
            }
            Biome44FeatureHelper.safeSetBlock(level, center, cursor, curX, anchorY + dy, curZ, spineBlock);
        }

        return true;
    }
}
