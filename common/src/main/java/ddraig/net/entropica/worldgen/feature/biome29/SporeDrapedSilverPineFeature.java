package ddraig.net.entropica.worldgen.feature.biome29;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.block.EntropicaFloraGroundHelper;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Biome #29 Natural Feature #1: Spore-Draped Silver Pine ({@code spore_wood_alpine_draped_silver_pine}).
 * Tall {@code 11-17} block {@code Silver-Pine Log} conifer with layered snow-dusted {@code Silver-Pine Leaves},
 * horizontal {@code Golden Spore Polypore Slab} trunk brackets, and {@code 1-3} block hanging
 * {@code Golden Pine-Beard} strands beneath the lower boughs.
 */
public class SporeDrapedSilverPineFeature extends Feature<NoneFeatureConfiguration> {

    public SporeDrapedSilverPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int tx = origin.getX();
        int tz = origin.getZ();
        int groundY = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, tx, origin.getY(), tz, 5, 10);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        cursor.set(tx, groundY, tz);
        BlockState groundState = level.getBlockState(cursor);
        if (EntropicaFloraGroundHelper.isIceOrSnowLayer(groundState)
                || !SporePodTaigaFloraMosaicFeature.isSoilOrMossSubstrate(groundState)) {
            return false;
        }

        int height = 11 + random.nextInt(7); // 11..17 blocks tall
        if (groundY + height + 3 >= level.getMaxY() - 1) {
            return false;
        }
        if (!SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, tx - 4, tz - 4)
                || !SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, tx + 4, tz + 4)) {
            return false;
        }

        // Verify trunk & mid-canopy clearance
        int crownStart = Math.max(4, (int) (height * 0.30F));
        for (int dy = 1; dy <= height + 2; dy++) {
            int checkRad = (dy >= crownStart && dy <= height) ? 1 : 0;
            for (int dx = -checkRad; dx <= checkRad; dx++) {
                for (int dz = -checkRad; dz <= checkRad; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!SporePodTaigaFloraMosaicFeature.isCanopyOrFoliagePassThrough(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState logY = SporePodTaigaFloraMosaicFeature.silverPineLog(Direction.Axis.Y);
        BlockState barkWood = SporePodTaigaFloraMosaicFeature.silverPineWood(Direction.Axis.Y);
        BlockState leaves = SporePodTaigaFloraMosaicFeature.silverPineLeavesPersistent();
        BlockState polyporeTop = SporePodTaigaFloraMosaicFeature.goldenSporePolyporeSlab(SlabType.TOP);
        BlockState polyporeBot = SporePodTaigaFloraMosaicFeature.goldenSporePolyporeSlab(SlabType.BOTTOM);
        BlockState loam = SporePodTaigaFloraMosaicFeature.mycelialTaigaLoam();
        BlockState needleCarpet = SporePodTaigaFloraMosaicFeature.silverNeedleCarpet();
        BlockState mossCarpet = SporePodTaigaFloraMosaicFeature.frozenSporeMossCarpet();

        // 1. Rooted soil anchor + subtle Silver-Pine root flares
        SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, tx, groundY, tz, Blocks.STONE.defaultBlockState(), loam, 4);

        for (Direction dir : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            if (random.nextFloat() < 0.65F) {
                int rx = tx + dir.getStepX();
                int rz = tz + dir.getStepZ();
                int rgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, rx, groundY, rz, 1, 2);
                if (rgy != Integer.MIN_VALUE && Math.abs(rgy - groundY) <= 1) {
                    cursor.set(rx, rgy, rz);
                    if (!EntropicaFloraGroundHelper.isIceOrSnowLayer(level.getBlockState(cursor))) {
                        SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                                level, centerChunk, cursor, rx, rgy, rz,
                                Blocks.STONE.defaultBlockState(), level.getBlockState(cursor), 3);
                        SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(
                                level, centerChunk, cursor, rx, rgy + 1, rz, barkWood);
                    }
                }
            }
        }

        // 2. Vertical 11..17 block Silver-Pine trunk
        for (int dy = 1; dy <= height - 1; dy++) {
            SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, tx, groundY + dy, tz, logY);
        }

        // 3. Layered snow-dusted Silver-Pine conifer whorls
        List<BlockPos> lowerBoughTips = new ArrayList<>();
        List<BlockPos> snowCapLeaves = new ArrayList<>();

        for (int dy = crownStart; dy <= height; dy++) {
            double prog = (dy - crownStart) / (double) Math.max(1, height - crownStart);
            double whorlScale = ((dy - crownStart) % 2 == 0) ? 1.0D : 0.62D;
            double maxRad = (3.15D * (1.0D - Math.pow(prog, 0.88D)) + 0.55D) * whorlScale;
            int bound = (int) Math.ceil(maxRad);

            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    if (dx == 0 && dz == 0 && dy <= height - 1) {
                        continue;
                    }
                    double dist = Math.hypot(dx, dz);
                    if (dist <= maxRad) {
                        int lx = tx + dx;
                        int ly = groundY + dy;
                        int lz = tz + dz;
                        if (SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(
                                level, centerChunk, cursor, lx, ly, lz, leaves)) {
                            if (dist >= 1.4D && dy <= crownStart + 3) {
                                lowerBoughTips.add(new BlockPos(lx, ly, lz));
                            }
                            if (dist >= maxRad * 0.55D) {
                                snowCapLeaves.add(new BlockPos(lx, ly, lz));
                            }
                        }
                    }
                }
            }
        }

        // Conifer leader spire tip
        SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(level, centerChunk, cursor, tx, groundY + height, tz, leaves);
        SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(level, centerChunk, cursor, tx, groundY + height + 1, tz, leaves);
        if (height >= 13) {
            SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(level, centerChunk, cursor, tx, groundY + height + 2, tz, leaves);
            SporePodTaigaFloraMosaicFeature.tryDustWithSnow(level, centerChunk, cursor, tx, groundY + height + 3, tz);
        } else {
            SporePodTaigaFloraMosaicFeature.tryDustWithSnow(level, centerChunk, cursor, tx, groundY + height + 2, tz);
        }

        // Light snow dusting across exposed bough tips
        for (BlockPos leafPos : snowCapLeaves) {
            if (random.nextFloat() < 0.34F) {
                SporePodTaigaFloraMosaicFeature.tryDustWithSnow(
                        level, centerChunk, cursor, leafPos.getX(), leafPos.getY() + 1, leafPos.getZ());
            }
        }

        // 4. Horizontal Golden Spore Polypore Slab trunk brackets along the lower & mid trunk
        int targetBrackets = 2 + random.nextInt(4); // 2..5 brackets
        int bracketsPlaced = 0;
        int maxBracketDy = Math.min(height - 3, crownStart + 3);
        for (int attempt = 0; attempt < 12 && bracketsPlaced < targetBrackets; attempt++) {
            int bDy = 2 + random.nextInt(Math.max(1, maxBracketDy - 1));
            Direction outward = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int bx = tx + outward.getStepX();
            int by = groundY + bDy;
            int bz = tz + outward.getStepZ();
            cursor.set(bx, by, bz);
            if (level.getBlockState(cursor).isAir()) {
                BlockState bracket = random.nextFloat() < 0.65F ? polyporeTop : polyporeBot;
                SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, bx, by, bz, bracket);
                bracketsPlaced++;
            }
        }

        // 5. 1..3 block hanging Golden Pine-Beard strands draped under the lower boughs
        if (!lowerBoughTips.isEmpty()) {
            Collections.shuffle(lowerBoughTips, new java.util.Random(random.nextLong()));
            int targetBeards = 4 + random.nextInt(4); // 4..7 strands
            int beardsPlaced = 0;
            for (BlockPos tip : lowerBoughTips) {
                if (beardsPlaced >= targetBeards) {
                    break;
                }
                int strandLen = 1 + random.nextInt(3); // 1..3 blocks
                if (SporePodTaigaFloraMosaicFeature.placeHangingPineBeardStrand(
                        level, centerChunk, cursor, tip.getX(), tip.getY() - 1, tip.getZ(), strandLen) > 0) {
                    beardsPlaced++;
                }
            }
        }

        // 6. Basal Silver Needle & Frozen Spore Moss carpet ring (strictly never on bare ice)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if ((dx == 0 && dz == 0) || dx * dx + dz * dz > 5 || random.nextFloat() >= 0.58F) {
                    continue;
                }
                int cx = tx + dx;
                int cz = tz + dz;
                int cgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, cx, groundY, cz, 2, 2);
                if (cgy != Integer.MIN_VALUE) {
                    BlockState carpet = random.nextFloat() < 0.72F ? needleCarpet : mossCarpet;
                    SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                            level, centerChunk, cursor, cx, cgy + 1, cz, carpet);
                }
            }
        }

        return true;
    }
}
