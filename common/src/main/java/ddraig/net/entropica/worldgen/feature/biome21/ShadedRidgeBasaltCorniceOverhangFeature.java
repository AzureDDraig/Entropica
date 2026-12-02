package ddraig.net.entropica.worldgen.feature.biome21;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #21 Feature #3: {@code Cliff-Welded Basalt Cornice Overhang}
 * ({@code 6-7}-block deep cliff-anchor root, {@code 8-11}-block overhanging brow).
 *
 * <p>Strictly requires a verified real mountain cliff edge via {@link Biome21FeatureHelper#findVerifiedCliffEdge}
 * (zero floating sky islands!). Welds a massive {@code Basalt Column}, {@code Chiseled Eclipse Basalt},
 * {@code Void Quartz Block}, and {@code Budding Void Quartz} cornice brow deep into the uphill rock wall,
 * creating a dark shaded undercut ({@code <= 4} light) carpeted underneath with {@code Shadowed Eclipse Moss}
 * and {@code Aegis-Spire Orchids}, while all 4 Void Quartz crystal stages hang from the cornice ceiling.</p>
 */
public class ShadedRidgeBasaltCorniceOverhangFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeBasaltCorniceOverhangFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        Biome21FeatureHelper.CliffAnchor cliff = Biome21FeatureHelper.findVerifiedCliffEdge(
                level, rawOrigin, random, 6, 8);
        if (cliff == null) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basaltCol = Biome21FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState polBasalt = Biome21FeatureHelper.polishedBasalt(Direction.Axis.Y);
        BlockState chisEclipse = Biome21FeatureHelper.chiseledEclipseBasalt();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState buddingVoidQuartz = Biome21FeatureHelper.buddingVoidQuartz();
        BlockState blueCarpet = Biome21FeatureHelper.blueFrozenMossCarpet();
        BlockState deepslateSlab = Biome21FeatureHelper.cobbledDeepslateSlab(SlabType.BOTTOM);
        BlockState eclipseMoss = Biome21FeatureHelper.shadowedEclipseMoss();
        BlockState orchid = Biome21FeatureHelper.aegisSpireOrchid();

        int floorY = cliff.lipY() - 4;
        int browReach = 7 + random.nextInt(3); // overhangs u = +1..+7..+9 (up to 9-11 blocks from back wall!)

        for (int u = -6; u <= browReach; u++) {
            for (int w = -5; w <= 5; w++) {
                double absW = Math.abs(w);
                int wx = cliff.worldX(u, w);
                int wz = cliff.worldZ(u, w);
                if (!Biome21FeatureHelper.canWrite(level, centerChunk, wx, floorY, wz)) {
                    continue;
                }

                // 1. Grounded cliff-undercut shelf floor (u = -6..+2, |w| <= 4.5) welded into solid cliff rock
                if (u <= 2 && absW <= 4.5D) {
                    Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, floorY - 3, wz, deepslate, basalt, 10);
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, floorY - 2, wz, deepslate);
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, floorY - 1, wz, basalt);
                    BlockState topFloor = (u == 0 && w == 0) ? buddingVoidQuartz
                            : ((u == 1 && Math.abs(w) == 1) ? voidQuartz
                            : ((((u + w) & 1) == 0) ? basalt : deepslate));
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, floorY, wz, topFloor);
                }

                // 2. Deep cliff-anchor root wall (u <= -3) + lateral basalt corbel ribs (|w| >= 4 && u <= 1)
                boolean isAnchorRoot = (u <= -3 && absW <= 4.8D);
                boolean isSideCorbel = (absW >= 4.0D && absW <= 4.8D && u <= 1);
                if (isAnchorRoot || isSideCorbel) {
                    Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, floorY - 1, wz, deepslate, basalt, 10);
                    for (int dy = 1; dy <= 5; dy++) {
                        BlockState wallBlk = (((u + dy + w) & 1) == 0) ? basaltCol : deepslate;
                        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, floorY + dy, wz, wallBlk);
                    }
                } else if (u >= -2 && u <= 2 && absW < 4.0D) {
                    // Sheltered dark undercut grotto air pocket (dy = 1..4)
                    for (int dy = 1; dy <= 4; dy++) {
                        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, floorY + dy, wz, air);
                    }
                }

                // 3. Cantilevered Basalt & Void-Quartz Cornice Brow (dy = 5..7) welded continuously from u = -6..browReach
                double maxCorniceU = browReach - Math.pow(absW, 1.45D) * 0.42D;
                if (u <= maxCorniceU && absW <= 4.8D) {
                    int botRoof = (u <= 2) ? 5 : 6;
                    int topRoof = (u <= 1) ? 7 : 6;
                    for (int dy = botRoof; dy <= topRoof; dy++) {
                        BlockState roofBlk;
                        if (dy == botRoof && (Math.abs(w) <= 1) && (u == 0 || u == 2 || u == 4)) {
                            roofBlk = (u == 2 && w == 0) ? buddingVoidQuartz : voidQuartz;
                        } else if (dy == topRoof) {
                            roofBlk = (((u + w) & 1) == 0) ? basaltCol : chisEclipse;
                        } else {
                            roofBlk = polBasalt;
                        }
                        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, floorY + dy, wz, roofBlk);
                    }

                    // Frost-moss & deepslate slab dusting atop inner cornice brow
                    if (u >= -2 && u <= 2 && absW <= 3.0D && ((u + w) & 1) == 0) {
                        BlockState cap = (Math.floorMod(u * 3 + w, 3) == 0) ? blueCarpet : deepslateSlab;
                        cursor.set(wx, floorY + topRoof + 1, wz);
                        if (Biome21FeatureHelper.canWrite(level, centerChunk, wx, floorY + topRoof + 1, wz)
                                && level.getBlockState(cursor).isAir()) {
                            Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, floorY + topRoof + 1, wz, cap);
                        }
                    }

                    // Hanging 4-stage Void Quartz crystals welded directly underneath the cornice ceiling!
                    if (u >= -1 && u <= maxCorniceU - 0.5D && absW <= 3.0D && Math.floorMod(u * 3 + w * 5, 4) == 0) {
                        int stage = 1 + Math.floorMod(u + Math.abs(w), 4); // stages 1..4 (Small, Medium, Large, Cluster)
                        Biome21FeatureHelper.tryPlaceCrystalOnFace(
                                level, centerChunk, cursor, wx, floorY + botRoof, wz, Direction.DOWN, stage);
                    }
                }
            }
        }

        // 4. Shaded undercut floor: Shadowed Eclipse Moss carpet, Aegis-Spire Orchid, & upright Void Quartz stages
        Biome21FeatureHelper.tryPlaceCrystalOnFace(
                level, centerChunk, cursor, cliff.worldX(0, 0), floorY, cliff.worldZ(0, 0), Direction.UP, 4);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(
                level, centerChunk, cursor, cliff.worldX(1, 1), floorY, cliff.worldZ(1, 1), Direction.UP, 3);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(
                level, centerChunk, cursor, cliff.worldX(1, -1), floorY, cliff.worldZ(1, -1), Direction.UP, 2);

        for (int u = -2; u <= 2; u++) {
            for (int w = -3; w <= 3; w++) {
                if ((u == 0 && w == 0) || (u == 1 && Math.abs(w) == 1)) {
                    continue;
                }
                int fx = cliff.worldX(u, w);
                int fz = cliff.worldZ(u, w);
                BlockState flora = (u == -1 && (w == -2 || w == 2)) ? orchid : eclipseMoss;
                Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, fx, floorY + 1, fz, flora);
            }
        }

        return true;
    }
}
