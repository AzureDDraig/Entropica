package ddraig.net.entropica.worldgen.feature.biome29;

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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Biome #29 Natural Feature #3: Giant Frozen Glaze-Cap ({@code spore_wood_alpine_giant_glaze_cap}).
 * Towering {@code 7-11} block {@code Mushroom Stem} toadstool crowned by a wide {@code 5x5} to {@code 7x7}
 * stepped dome of {@code Glaze-Cap Mushroom Block} dusted with {@code Snow} on top and hanging
 * {@code Golden Pine-Beard} strands beneath the cap rim.
 */
public class GiantFrozenGlazeCapFeature extends Feature<NoneFeatureConfiguration> {

    public GiantFrozenGlazeCapFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int baseX = origin.getX();
        int baseZ = origin.getZ();
        int groundY = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, baseX, origin.getY(), baseZ, 5, 10);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        int stalkHeight = 7 + random.nextInt(5); // 7..11 blocks tall
        int capRadius = (stalkHeight >= 9 || random.nextBoolean()) ? 3 : 2; // 5x5 (r=2) or 7x7 (r=3)
        int baseY = groundY + 1;

        if (baseY + stalkHeight + 3 >= level.getMaxY() - 1) {
            return false;
        }
        if (!SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, baseX - (capRadius + 2), baseZ - (capRadius + 2))
                || !SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, baseX + (capRadius + 2), baseZ + (capRadius + 2))) {
            return false;
        }

        boolean curvedStalk = stalkHeight >= 8 && random.nextFloat() < 0.65F;
        Direction curveDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int bendIndex = stalkHeight / 2;

        // Verify stalk & wide umbrella dome headroom
        for (int dy = 0; dy <= stalkHeight + 1; dy++) {
            int cx = baseX + (curvedStalk && dy >= bendIndex ? curveDir.getStepX() : 0);
            int cz = baseZ + (curvedStalk && dy >= bendIndex ? curveDir.getStepZ() : 0);
            int r = (dy >= stalkHeight - 2) ? capRadius : 0;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    cursor.set(cx + dx, baseY + dy, cz + dz);
                    if (!SporePodTaigaFloraMosaicFeature.isCanopyOrFoliagePassThrough(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState stemState = Blocks.MUSHROOM_STEM.defaultBlockState();
        BlockState capState = SporePodTaigaFloraMosaicFeature.glazeCapMushroomBlock();
        BlockState polyporeBracket = SporePodTaigaFloraMosaicFeature.goldenSporePolyporeSlab(SlabType.TOP);
        BlockState loam = SporePodTaigaFloraMosaicFeature.mycelialTaigaLoam();
        BlockState sporeMoss = SporePodTaigaFloraMosaicFeature.frozenSporeMoss();

        // 1. Grounded Mycelial Taiga Loam & Frozen Spore Moss pad + flared Blocks.MUSHROOM_STEM root buttresses
        SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, baseX, groundY, baseZ, Blocks.STONE.defaultBlockState(), loam, 4);

        List<Direction> rootDirs = Direction.Plane.HORIZONTAL.shuffledCopy(random);
        int rootCount = 2 + random.nextInt(3); // 2..4 root buttresses
        for (int i = 0; i < rootCount && i < rootDirs.size(); i++) {
            Direction rDir = rootDirs.get(i);
            int rx = baseX + rDir.getStepX();
            int rz = baseZ + rDir.getStepZ();
            int rgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, rx, groundY, rz, 1, 2);
            if (rgy != Integer.MIN_VALUE && Math.abs(rgy - groundY) <= 1) {
                SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, rx, rgy, rz,
                        Blocks.STONE.defaultBlockState(), random.nextBoolean() ? sporeMoss : loam, 3);
                SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(level, centerChunk, cursor, rx, rgy + 1, rz, stemState);
                if (i == 0 && stalkHeight >= 9) {
                    SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(level, centerChunk, cursor, rx, rgy + 2, rz, stemState);
                }
            }
        }

        // 2. Towering 7..11 block Blocks.MUSHROOM_STEM stalk
        List<BlockPos> stemNodes = new ArrayList<>();
        int capCenterX = baseX;
        int capCenterZ = baseZ;
        for (int h = 0; h < stalkHeight; h++) {
            if (curvedStalk && h == bendIndex) {
                SporePodTaigaFloraMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor, capCenterX, baseY + h, capCenterZ, stemState);
                capCenterX += curveDir.getStepX();
                capCenterZ += curveDir.getStepZ();
            }
            int sy = baseY + h;
            SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, capCenterX, sy, capCenterZ, stemState);
            if (h >= 2 && h <= stalkHeight - 3) {
                stemNodes.add(new BlockPos(capCenterX, sy, capCenterZ));
            }
        }

        int stalkTopY = baseY + stalkHeight - 1;
        int capApexY = stalkTopY + 1;
        int droopY = stalkTopY - 1;

        List<BlockPos> capTopPositions = new ArrayList<>();
        List<BlockPos> rimUndersidePositions = new ArrayList<>();

        // 3. Stepped 5x5 (r=2) to 7x7 (r=3) dome of Glaze-Cap Mushroom Block
        // Tier A (capApexY): Upper rounded crown (radius = capRadius - 1)
        int innerR = capRadius - 1;
        for (int dx = -innerR; dx <= innerR; dx++) {
            for (int dz = -innerR; dz <= innerR; dz++) {
                if (innerR >= 2 && Math.abs(dx) == innerR && Math.abs(dz) == innerR) {
                    continue;
                }
                int x = capCenterX + dx;
                int z = capCenterZ + dz;
                SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, capApexY, z, capState);
                capTopPositions.add(new BlockPos(x, capApexY, z));
            }
        }

        // Tier B (stalkTopY): Wide outer dome bell shoulder (keeping under-bell hollow around central stem)
        for (int dx = -capRadius; dx <= capRadius; dx++) {
            for (int dz = -capRadius; dz <= capRadius; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                int maxAxis = Math.max(Math.abs(dx), Math.abs(dz));
                boolean extremeCorner = Math.abs(dx) == capRadius && Math.abs(dz) == capRadius;
                boolean placeShoulder = (maxAxis == capRadius && !extremeCorner)
                        || (capRadius == 3 && Math.abs(dx) == 2 && Math.abs(dz) == 2);
                if (placeShoulder) {
                    int x = capCenterX + dx;
                    int z = capCenterZ + dz;
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, stalkTopY, z, capState);
                    capTopPositions.add(new BlockPos(x, stalkTopY, z));
                    rimUndersidePositions.add(new BlockPos(x, stalkTopY, z));
                }
            }
        }

        // Tier C (droopY = stalkTopY - 1): Stepped drooping rim eaves & scalloped corners
        for (int dx = -capRadius; dx <= capRadius; dx++) {
            for (int dz = -capRadius; dz <= capRadius; dz++) {
                int maxAxis = Math.max(Math.abs(dx), Math.abs(dz));
                boolean extremeCorner = Math.abs(dx) == capRadius && Math.abs(dz) == capRadius;
                boolean droopCorner = (capRadius == 2 && extremeCorner)
                        || (capRadius == 3 && ((Math.abs(dx) == 3 && Math.abs(dz) == 2)
                        || (Math.abs(dx) == 2 && Math.abs(dz) == 3)));
                boolean cardinalLip = (dx == 0 && Math.abs(dz) == capRadius)
                        || (dz == 0 && Math.abs(dx) == capRadius);
                if (droopCorner || (cardinalLip && random.nextFloat() < 0.75F)
                        || (maxAxis == capRadius && !extremeCorner && random.nextFloat() < 0.35F)) {
                    int x = capCenterX + dx;
                    int z = capCenterZ + dz;
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, droopY, z, capState);
                    rimUndersidePositions.add(new BlockPos(x, droopY, z));
                }
            }
        }

        // 4. Dust top of the stepped dome with Snow layers
        for (BlockPos topPos : capTopPositions) {
            if (random.nextFloat() < 0.72F) {
                SporePodTaigaFloraMosaicFeature.tryDustWithSnow(
                        level, centerChunk, cursor, topPos.getX(), topPos.getY() + 1, topPos.getZ());
            }
        }

        // 5. 1..2 Golden Spore Polypore Slab stem brackets
        if (!stemNodes.isEmpty()) {
            Collections.shuffle(stemNodes, new java.util.Random(random.nextLong()));
            int brackets = 1 + random.nextInt(2);
            int placed = 0;
            for (BlockPos node : stemNodes) {
                if (placed >= brackets) {
                    break;
                }
                for (Direction out : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
                    int bx = node.getX() + out.getStepX();
                    int bz = node.getZ() + out.getStepZ();
                    cursor.set(bx, node.getY(), bz);
                    if (level.getBlockState(cursor).isAir()) {
                        SporePodTaigaFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, bx, node.getY(), bz, polyporeBracket);
                        placed++;
                        break;
                    }
                }
            }
        }

        // 6. Hanging Golden Pine-Beard strands (1..3 blocks) under the cap rim
        if (!rimUndersidePositions.isEmpty()) {
            Collections.shuffle(rimUndersidePositions, new java.util.Random(random.nextLong()));
            int beardTarget = 4 + random.nextInt(4); // 4..7 rim strands
            int beardsPlaced = 0;
            for (BlockPos rimBlock : rimUndersidePositions) {
                if (beardsPlaced >= beardTarget) {
                    break;
                }
                int strandLen = 1 + random.nextInt(3);
                if (SporePodTaigaFloraMosaicFeature.placeHangingPineBeardStrand(
                        level, centerChunk, cursor,
                        rimBlock.getX(), rimBlock.getY() - 1, rimBlock.getZ(), strandLen) > 0) {
                    beardsPlaced++;
                }
            }
        }

        return true;
    }
}
