package ddraig.net.entropica.worldgen.feature.biome18;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #18 Large Cliff Overhang #3: {@code Undercut Ice-Brow Shelter Grotto & Alcove}.
 *
 * <p>Welds {@code 6} blocks deep into a verified mountain cliff wall and projects an {@code 8-11}-block
 * overhanging glacier brow over a sheltered cliff-face grotto housing a {@code Wind-Baffle Lantern},
 * {@code Aura-Drift Sedge}, and {@code Zephyr-Glass Grass}.</p>
 */
public class UndercutIceBrowAlcoveFeature extends Feature<NoneFeatureConfiguration> {

    public UndercutIceBrowAlcoveFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        Biome18FeatureHelper.CliffAnchor cliff = Biome18FeatureHelper.findVerifiedCliffEdge(
                level, rawOrigin, random, 6, 12);
        if (cliff == null) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState mirageIce = Biome18FeatureHelper.mirageIce();
        BlockState zephyrIce = Biome18FeatureHelper.zephyrIce();
        BlockState lantern = Biome18FeatureHelper.windBaffleLantern();

        int floorY = cliff.lipY() - 3;
        int browReach = 8 + random.nextInt(3); // u = -6..+8..+10 (overhanging 8..10 blocks beyond cliff face!)
        int placed = 0;

        for (int u = -6; u <= browReach; u++) {
            for (int w = -7; w <= 7; w++) {
                double distW = Math.abs(w);
                int wx = cliff.worldX(u, w);
                int wz = cliff.worldZ(u, w);

                // 1. Sheltered cliff-ledge alcove floor (u = -6..+3, |w| <= 6.5) welded deep into the cliff
                if (u <= 3 && distW <= 6.5D) {
                    for (int dy = -4; dy <= 0; dy++) {
                        BlockState floorState;
                        if (dy < -1) {
                            floorState = stone;
                        } else if (dy == 0) {
                            floorState = (u == 2 && w == -2) ? snow
                                    : ((u == 1 && w == 3) ? zephyrIce
                                    : ((((u + w) & 1) == 0) ? calcite : blueIce));
                        } else {
                            floorState = packedIce;
                        }
                        if (Biome18FeatureHelper.safeSetBlock(
                                level, rawOrigin, centerChunk, cursor, wx, floorY + dy, wz, floorState, Block.UPDATE_CLIENTS)) {
                            placed++;
                        }
                    }
                }

                // 2. Solid back cliff wall (u <= -3) + twin side ice buttresses (|w| >= 5 && u <= 2)
                boolean isBackWall = (u <= -3 && distW <= 6.8D);
                boolean isSideButtress = (distW >= 5.0D && distW <= 6.8D && u <= 2);
                if (isBackWall || isSideButtress) {
                    for (int dy = 1; dy <= 7; dy++) {
                        BlockState wallState = (((u + dy + w) & 1) == 0) ? blueIce : packedIce;
                        if (Biome18FeatureHelper.safeSetBlock(
                                level, rawOrigin, centerChunk, cursor, wx, floorY + dy, wz, wallState, Block.UPDATE_CLIENTS)) {
                            placed++;
                        }
                    }
                } else if (u >= -2 && u <= 3 && distW < 5.0D) {
                    // Carve sheltered alcove interior headroom (dy = 1..6)
                    for (int dy = 1; dy <= 6; dy++) {
                        Biome18FeatureHelper.safeSetBlock(
                                level, rawOrigin, centerChunk, cursor, wx, floorY + dy, wz, air, Block.UPDATE_CLIENTS);
                    }
                }

                // 3. Massive overhanging Ice-Brow roof jutting 8-10 blocks out over the cliff alcove & chasm!
                double maxRoofU = browReach - Math.pow(distW, 1.5D) * 0.28D;
                if (u <= maxRoofU && distW <= 6.8D) {
                    int botRoof = (u < 2) ? 7 : 8;
                    int topRoof = (u < 1) ? 11 : ((u < 5) ? 10 : 9);
                    for (int dy = botRoof; dy <= topRoof; dy++) {
                        BlockState roofState;
                        if (dy == topRoof) {
                            roofState = (u < 4) ? snow : mirageIce;
                        } else if (dy == botRoof) {
                            roofState = (((u + w) & 1) == 0) ? mirageIce : zephyrIce;
                        } else {
                            roofState = blueIce;
                        }
                        if (Biome18FeatureHelper.safeSetBlock(
                                level, rawOrigin, centerChunk, cursor, wx, floorY + dy, wz, roofState, Block.UPDATE_CLIENTS)) {
                            placed++;
                        }
                    }

                    // Hanging Glacial Heart-Root curtains along the outer ice-brow lip
                    if (u >= 3 && Math.floorMod(u * 3 + w * 5, 7) == 0) {
                        placed += Biome18FeatureHelper.placeHeartRootCurtain(
                                level, rawOrigin, centerChunk, cursor, wx, floorY + botRoof - 1, wz, 4 + random.nextInt(3));
                    }
                }
            }
        }

        // 4. Sheltered alcove Wind-Baffle Lantern + Aura-Drift Sedge & Zephyr-Glass Grass
        int lx = cliff.worldX(-1, 0);
        int lz = cliff.worldZ(-1, 0);
        if (Biome18FeatureHelper.safeSetBlock(
                level, rawOrigin, centerChunk, cursor, lx, floorY + 1, lz, lantern, Block.UPDATE_CLIENTS)) {
            BlockPos lanternPos = new BlockPos(lx, floorY + 1, lz);
            level.scheduleTick(lanternPos, lantern.getBlock(), 40);
        }

        Biome18FeatureHelper.tryPlaceFlora(
                level, rawOrigin, centerChunk, cursor,
                cliff.worldX(2, -2), floorY + 1, cliff.worldZ(2, -2),
                Biome18FeatureHelper.AURA_DRIFT_SEDGE_ID);
        Biome18FeatureHelper.tryPlaceFlora(
                level, rawOrigin, centerChunk, cursor,
                cliff.worldX(1, 3), floorY + 1, cliff.worldZ(1, 3),
                Biome18FeatureHelper.ZEPHYR_GLASS_GRASS_ID);

        return placed >= 48;
    }
}
