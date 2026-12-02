package ddraig.net.entropica.worldgen.structure.biome27;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.feature.biome27.Biome27FeatureHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import java.util.Optional;

/**
 * Programmatic 3D generator for Biome #27 ({@code 3.27 Luminous Crags}) Structure A (1 of 4):
 * {@code Gilded Aegis Solarium} ({@code 26 x 26} footprint {@code dx = -13..+12, dz = -13..+12, dy = -8..+12}).
 *
 * <p>Strictly {@code 0} Cores, {@code 0} Anchors, {@code 0} keys, {@code 0} portcullises, and {@code 0} censers:</p>
 * <ul>
 *   <li><b>1. Downward Terrain Skirt / Foundation ({@code dy = -8..0})</b>:
 *       Tapered {@code Calcite}, {@code Aureate Calcite}, and {@code Aegis-Plated Stone} masonry plinth
 *       extending down into solid mountain rock so the terrace never floats on steep slopes, paired with
 *       four cardinal stone stair approaches.</li>
 *   <li><b>2. Courtyard Floor &amp; Central Steaming Vitae Spring Pool ({@code dy = 0..1})</b>:
 *       Patterned {@code Aegis-Plated Stone} &amp; {@code Aureate Calcite} courtyard framing a sunken
 *       {@code 5x5} warm spring basin ({@code Vitae Spring Stone} &amp; {@code Gold-Veined Aegis Crystal}
 *       floor under {@code Water}), rimmed by a raised {@code 7x7} {@code Aureate Calcite} coping curb.</li>
 *   <li><b>3. Four Lush Flowerbeds ({@code 1-Tall} &amp; {@code 2-Tall} {@code Aegis Rose} + {@code Vitae Orchid})</b>:
 *       Recessed {@code Grass Block} &amp; {@code Moss Block} quadrant garden beds ringing the central pool
 *       ({@code |dx| <= 5, |dz| <= 5} outside the {@code 7x7} curb), planted with both {@code 1-tall}
 *       ({@code aegis_rose}, {@code vitae_orchid}) and {@code 2-tall} ({@code tall_aegis_rose},
 *       {@code tall_vitae_orchid} with {@code LOWER} at {@code dy = 1} and {@code UPPER} at {@code dy = 2}) blooms.</li>
 *   <li><b>4. Open-Air Arched Colonnade ({@code dy = 1..10}, finials to {@code dy = 12})</b>:
 *       Tall {@code Aureate Calcite} &amp; {@code Calcite} perimeter columns connected by stepped pale stone
 *       arches with {@code Aureate Calcite} keystones and {@code Gold-Veined Aegis Cluster} accents.</li>
 *   <li><b>5. Corner {@code Luminous Crag Lantern} Pedestals, {@code 2} Sanctuary Chests &amp; Resident {@code Crystalline Qilin}</b>:
 *       Four {@code Aureate Calcite} pedestals ({@code dy = 1..2}) topped with standing
 *       {@code entropica:luminous_crag_lantern} ({@code dy = 3}), two sanctuary chests populated from
 *       {@link ModStructures#GILDED_AEGIS_SOLARIUM_CHEST_LOOT}, and one persistent resident
 *       {@code entropica:crystalline_qilin}.</li>
 * </ul>
 */
public class GildedAegisSolariumPiece extends StructurePiece {

    private static final ResourceLocation CRYSTALLINE_QILIN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crystalline_qilin");

    private static final int[] ARCH_CENTERS = {-6, 0, 6};
    private static final int[] SIDE_PILLAR_OFFSETS = {-9, -3, 3, 9};
    private static final int[][] CORNER_LANTERN_PEDESTALS = {
            {-7, -7}, {7, -7}, {-7, 7}, {7, 7}
    };
    private static final int[][] QUADRANT_SIGNS = {
            {-1, -1}, {1, -1}, {-1, 1}, {1, 1}
    };

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedResidentQilin;

    public GildedAegisSolariumPiece(int originX, int baseY, int originZ) {
        // Exact 26 (X: -13..+12) x 21 (Y: -8..+12) x 26 (Z: -13..+12) bounding box
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 8,
                originZ - 13,
                originX + 12,
                baseY + 12,
                originZ + 12
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.spawnedResidentQilin = false;
    }

    public GildedAegisSolariumPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 13);
        this.spawnedResidentQilin = tag.getBooleanOr("SpawnedResidentQilin", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.GILDED_AEGIS_SOLARIUM_PIECE.isPresent()) {
            return ModStructures.GILDED_AEGIS_SOLARIUM_PIECE.get();
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "gilded_aegis_solarium_piece");
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(id).orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedResidentQilin", this.spawnedResidentQilin);
    }

    public int getOriginX() {
        return this.originX;
    }

    public int getBaseY() {
        return this.baseY;
    }

    public int getOriginZ() {
        return this.originZ;
    }

    public BlockPos getWestSanctuaryChestPos() {
        return toWorld(-8, 1, -6);
    }

    public BlockPos getEastSanctuaryChestPos() {
        return toWorld(8, 1, 6);
    }

    @Override
    public void postProcess(
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox chunkBox,
            ChunkPos chunkPos,
            BlockPos pivot
    ) {
        clearSolariumAirEnvelope(level, chunkBox);
        buildTaperedPlinthAndCardinalStairs(level, chunkBox);
        buildCourtyardPoolAndLushFlowerbeds(level, chunkBox);
        buildOpenAirArchedColonnade(level, chunkBox);
        buildCornerLanternsSanctuaryChestsAndQilin(level, chunkBox, random);
    }

    private void clearSolariumAirEnvelope(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -13; dx <= 12; dx++) {
            for (int dz = -13; dz <= 12; dz++) {
                double cx = Math.abs(dx + 0.5D);
                double cz = Math.abs(dz + 0.5D);
                if (cx + cz > 22.5D) {
                    continue;
                }
                int maxCoord = Math.max(Math.abs(dx), Math.abs(dz));
                int clearStartDy;
                if (maxCoord <= 10) {
                    clearStartDy = 1;
                } else if (maxCoord == 11) {
                    clearStartDy = 0;
                } else if (maxCoord == 12) {
                    clearStartDy = -1;
                } else {
                    clearStartDy = -2;
                }
                for (int dy = clearStartDy; dy <= 12; dy++) {
                    setRel(level, chunkBox, dx, dy, dz, air);
                }
            }
        }
    }

    private void buildTaperedPlinthAndCardinalStairs(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegisPlated = Biome27FeatureHelper.aegisPlatedStone();
        BlockState subfloor = Blocks.POLISHED_DIORITE.defaultBlockState();
        BlockState paleSlabBottom = paleSlab(SlabType.BOTTOM);

        // 1. Tapered 26x26 Masonry Plinth (dx = -13..+12, dz = -13..+12, dy = -8..0) + deep rock skirt below dy = -8
        for (int dx = -13; dx <= 12; dx++) {
            for (int dz = -13; dz <= 12; dz++) {
                double manhattan = Math.abs(dx + 0.5D) + Math.abs(dz + 0.5D);
                if (manhattan > 22.5D) {
                    continue;
                }

                // Anchor every plinth column down into solid mountain bedrock/crag rock so it never floats
                fillPlinthSupportDown(level, chunkBox, dx, -9, dz, calcite, aegisPlated, aureate);

                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                int maxD = Math.max(ax, az);
                int sumD = ax + az;

                for (int dy = -8; dy <= -1; dy++) {
                    int allowedMax;
                    int allowedSum;
                    if (dy <= -6) {
                        allowedMax = 13;
                        allowedSum = 23;
                    } else if (dy <= -4) {
                        allowedMax = 12;
                        allowedSum = 21;
                    } else if (dy <= -2) {
                        allowedMax = 11;
                        allowedSum = 19;
                    } else {
                        allowedMax = 10;
                        allowedSum = 17;
                    }

                    if (maxD <= allowedMax && sumD <= allowedSum) {
                        if (dy == -1 && ax <= 8 && az <= 8 && !(ax <= 2 && az <= 2)) {
                            // Concealed architectural subfloor beneath courtyard so wild crag trees never root inside
                            setRel(level, chunkBox, dx, -1, dz, subfloor);
                        } else {
                            boolean isEdge = (maxD == allowedMax || sumD == allowedSum);
                            BlockState masonry;
                            if (dy == -6 || dy == -3) {
                                masonry = isEdge ? aureate : calcite;
                            } else if (dy == -8 || dy == -5 || dy == -2) {
                                masonry = (((dx + dz) & 1) == 0) ? aegisPlated : calcite;
                            } else {
                                masonry = (isEdge && ((dx + dz) & 1) == 0) ? aegisPlated : calcite;
                            }
                            setRel(level, chunkBox, dx, dy, dz, masonry);
                        }
                    }
                }

                // 2. Main 19x19 Courtyard Floor & Colonnade Stylobate (|dx| <= 9, |dz| <= 9, dy = 0)
                if (ax <= 9 && az <= 9) {
                    BlockState floorTile;
                    if (ax == 9 || az == 9) {
                        // Colonnade perimeter stylobate
                        boolean pillarSpot = (ax == 9 && (az == 9 || az == 3))
                                || (az == 9 && (ax == 9 || ax == 3));
                        floorTile = pillarSpot ? aureate : ((((dx + dz) & 1) == 0) ? aegisPlated : aureate);
                    } else if (ax <= 1 || az <= 1) {
                        // Four cardinal sun-avenue walkways leading to the central Vitae Spring
                        floorTile = (dx == 0 || dz == 0) ? aureate : aegisPlated;
                    } else if (ax == az) {
                        // Diagonal gilded solar rays across the courtyard ambulatory
                        floorTile = aureate;
                    } else if (((dx + dz) & 1) == 0) {
                        floorTile = aegisPlated;
                    } else {
                        floorTile = calcite;
                    }
                    setRel(level, chunkBox, dx, 0, dz, floorTile);
                }
            }
        }

        // 3. Four Classical Split-Wing Cardinal Stone Stair Approaches (North -Z, South +Z, West -X, East +X)
        for (Direction outDir : Direction.Plane.HORIZONTAL) {
            Direction inDir = outDir.getOpposite();
            Direction sideDir = outDir.getClockWise();
            BlockState stairInward = paleStair(inDir, Half.BOTTOM);

            // Upper central stair flight (dist = 10 at dy = 0, dist = 11 at dy = -1) & belvedere landing (dist = 12 at dy = -2)
            for (int step = 1; step <= 3; step++) {
                int dist = 9 + step; // 10, 11, 12
                int stairDy = -(step - 1); // 0, -1, -2

                for (int w = -2; w <= 2; w++) {
                    int sx = outDir.getStepX() * dist + sideDir.getStepX() * w;
                    int sz = outDir.getStepZ() * dist + sideDir.getStepZ() * w;

                    for (int supY = -8; supY < stairDy; supY++) {
                        setRel(level, chunkBox, sx, supY, sz, (Math.floorMod(supY, 3) == 0) ? aureate : aegisPlated);
                    }

                    if (Math.abs(w) <= 1) {
                        BlockState tread = (step < 3) ? stairInward : ((w == 0) ? aureate : aegisPlated);
                        setRel(level, chunkBox, sx, stairDy, sz, tread);
                        for (int clearY = stairDy + 1; clearY <= 12; clearY++) {
                            setRel(level, chunkBox, sx, clearY, sz, air);
                        }
                    } else if (step < 3) {
                        // Stepped gilded cheek walls flanking upper flight
                        BlockState cheek = (step == 1) ? aureate : aegisPlated;
                        setRel(level, chunkBox, sx, stairDy, sz, cheek);
                        setRel(level, chunkBox, sx, stairDy + 1, sz, paleSlabBottom);
                        for (int clearY = stairDy + 2; clearY <= 12; clearY++) {
                            setRel(level, chunkBox, sx, clearY, sz, air);
                        }
                    }
                }
            }

            // Twin lateral split-wing flights along dist = 12 descending smoothly from dy = -2 down to dy = -8
            for (int wingSign : new int[]{-1, 1}) {
                Direction towardLanding = (wingSign > 0) ? sideDir.getOpposite() : sideDir;
                BlockState wingStair = paleStair(towardLanding, Half.BOTTOM);
                for (int absW = 2; absW <= 8; absW++) {
                    int w = absW * wingSign;
                    int wingDy = -absW; // -2 at absW=2 down to -8 at absW=8
                    int sx = outDir.getStepX() * 12 + sideDir.getStepX() * w;
                    int sz = outDir.getStepZ() * 12 + sideDir.getStepZ() * w;

                    for (int supY = -8; supY < wingDy; supY++) {
                        setRel(level, chunkBox, sx, supY, sz, (Math.floorMod(supY, 3) == 0) ? aureate : calcite);
                    }
                    BlockState stepBlock = (absW < 8) ? wingStair : aureate;
                    setRel(level, chunkBox, sx, wingDy, sz, stepBlock);
                    for (int clearY = wingDy + 1; clearY <= wingDy + 5 && clearY <= 12; clearY++) {
                        setRel(level, chunkBox, sx, clearY, sz, air);
                    }
                }
            }
        }
    }

    private void buildCourtyardPoolAndLushFlowerbeds(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegisPlated = Biome27FeatureHelper.aegisPlatedStone();
        BlockState springStone = Biome27FeatureHelper.vitaeSpringStone();
        BlockState goldAegisCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState mossBlock = Blocks.MOSS_BLOCK.defaultBlockState();

        BlockState shortAegisRose = Biome27FeatureHelper.aegisRose();
        BlockState shortVitaeOrchid = Biome27FeatureHelper.vitaeOrchid();
        Block tallAegisRose = Biome27FeatureHelper.tallAegisRoseBlock();
        Block tallVitaeOrchid = Biome27FeatureHelper.tallVitaeOrchidBlock();

        // 1. Sunken 5x5 Central Warm Vitae Spring Basin (|dx| <= 2, |dz| <= 2) + Raised 7x7 Aureate Calcite Curb
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                if (ax <= 2 && az <= 2) {
                    setRel(level, chunkBox, dx, -2, dz, aegisPlated);
                    boolean crystalInlay = (dx == 0 && dz == 0)
                            || (ax == 2 && az == 2)
                            || (ax + az == 1);
                    setRel(level, chunkBox, dx, -1, dz, crystalInlay ? goldAegisCrystal : springStone);
                    setRel(level, chunkBox, dx, 0, dz, water);
                    setRel(level, chunkBox, dx, 1, dz, air);
                    setRel(level, chunkBox, dx, 2, dz, air);
                } else {
                    // Watertight 7x7 containment wall at dy = 0 + raised 7x7 Aureate Calcite coping curb at dy = 1
                    setRel(level, chunkBox, dx, -1, dz, calcite);
                    setRel(level, chunkBox, dx, 0, dz, springStone);
                    setRel(level, chunkBox, dx, 1, dz, aureate);
                    setRel(level, chunkBox, dx, 2, dz, air);
                }
            }
        }

        // 2. Four Recessed Lush Quadrant Flowerbeds (|dx| <= 5, |dz| <= 5 outside the 7x7 curb & cardinal avenues)
        for (int[] sign : QUADRANT_SIGNS) {
            int sx = sign[0];
            int sz = sign[1];
            for (int ux = 2; ux <= 5; ux++) {
                for (int uz = 2; uz <= 5; uz++) {
                    if (ux <= 3 && uz <= 3) {
                        continue; // Inside the 7x7 central pool & curb
                    }
                    int dx = ux * sx;
                    int dz = uz * sz;

                    // Recessed Grass Block & Moss Block garden bed at dy = 0
                    BlockState bedSoil = (((ux + uz) & 1) == 0) ? grassBlock : mossBlock;
                    setRel(level, chunkBox, dx, 0, dz, bedSoil);
                    setRel(level, chunkBox, dx, 1, dz, air);
                    setRel(level, chunkBox, dx, 2, dz, air);

                    // Mix of 2-tall (LOWER at dy = 1, UPPER at dy = 2) and 1-tall Aegis Rose + Vitae Orchid blooms
                    if ((ux == 4 && uz == 4) || (ux == 5 && uz == 5)) {
                        placeDoubleBloom(level, chunkBox, dx, 1, dz, tallVitaeOrchid);
                    } else if ((ux == 5 && uz == 3) || (ux == 3 && uz == 5)) {
                        placeDoubleBloom(level, chunkBox, dx, 1, dz, tallAegisRose);
                    } else if ((ux == 4 && uz == 2) || (ux == 2 && uz == 4)
                            || (ux == 5 && uz == 4) || (ux == 4 && uz == 5)) {
                        setRelNoShapeUpdate(level, chunkBox, dx, 1, dz, shortVitaeOrchid);
                    } else {
                        setRelNoShapeUpdate(level, chunkBox, dx, 1, dz, shortAegisRose);
                    }
                }
            }
        }
    }

    private void buildOpenAirArchedColonnade(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegisPlated = Biome27FeatureHelper.aegisPlatedStone();
        BlockState goldAegisCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState clusterUp = Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP);
        BlockState clusterDown = Biome27FeatureHelper.goldVeinedAegisCluster(Direction.DOWN);
        BlockState paleSlabBottom = paleSlab(SlabType.BOTTOM);

        // 1. Twelve Perimeter Columns along |dx| = 9 / |dz| = 9 (4 corner piers + 8 portal/arcade columns)
        for (int a : SIDE_PILLAR_OFFSETS) {
            for (int b : SIDE_PILLAR_OFFSETS) {
                if (Math.abs(a) != 9 && Math.abs(b) != 9) {
                    continue;
                }
                boolean isCorner = (Math.abs(a) == 9 && Math.abs(b) == 9);
                buildColonnadeColumn(level, chunkBox, a, b, isCorner, calcite, aureate, aegisPlated, goldAegisCrystal, clusterUp);
            }
        }

        // 2. Twelve Graceful Stepped Stone Arches (3 x 5-block spans along North, South, West, and East)
        for (int center : ARCH_CENTERS) {
            // North (dz = -9) & South (dz = +9) arches running along X
            buildEastWestArchSpan(level, chunkBox, center, -9, calcite, aureate, aegisPlated,
                    goldAegisCrystal, paleSlabBottom, clusterUp, clusterDown);
            buildEastWestArchSpan(level, chunkBox, center, 9, calcite, aureate, aegisPlated,
                    goldAegisCrystal, paleSlabBottom, clusterUp, clusterDown);

            // West (dx = -9) & East (dx = +9) arches running along Z
            buildNorthSouthArchSpan(level, chunkBox, -9, center, calcite, aureate, aegisPlated,
                    goldAegisCrystal, paleSlabBottom, clusterUp, clusterDown);
            buildNorthSouthArchSpan(level, chunkBox, 9, center, calcite, aureate, aegisPlated,
                    goldAegisCrystal, paleSlabBottom, clusterUp, clusterDown);
        }
    }

    private void buildColonnadeColumn(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int dx,
            int dz,
            boolean isCorner,
            BlockState calcite,
            BlockState aureate,
            BlockState aegisPlated,
            BlockState goldAegisCrystal,
            BlockState clusterUp
    ) {
        setRel(level, chunkBox, dx, 1, dz, aegisPlated);
        setRel(level, chunkBox, dx, 2, dz, aureate);
        setRel(level, chunkBox, dx, 3, dz, calcite);
        setRel(level, chunkBox, dx, 4, dz, calcite);
        setRel(level, chunkBox, dx, 5, dz, aureate);
        setRel(level, chunkBox, dx, 6, dz, calcite);
        setRel(level, chunkBox, dx, 7, dz, aureate);
        setRel(level, chunkBox, dx, 8, dz, calcite);
        setRel(level, chunkBox, dx, 9, dz, aureate);

        if (isCorner) {
            setRel(level, chunkBox, dx, 10, dz, goldAegisCrystal);
            setRel(level, chunkBox, dx, 11, dz, aureate);
            setRelNoShapeUpdate(level, chunkBox, dx, 12, dz, clusterUp);
        } else {
            setRel(level, chunkBox, dx, 10, dz, aureate);
            setRelNoShapeUpdate(level, chunkBox, dx, 11, dz, clusterUp);
        }
    }

    private void buildEastWestArchSpan(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int centerX,
            int fixedZ,
            BlockState calcite,
            BlockState aureate,
            BlockState aegisPlated,
            BlockState goldAegisCrystal,
            BlockState paleSlabBottom,
            BlockState clusterUp,
            BlockState clusterDown
    ) {
        boolean isPortal = (centerX == 0);
        BlockState soffitWest = paleStair(Direction.WEST, Half.TOP);
        BlockState soffitEast = paleStair(Direction.EAST, Half.TOP);

        // Low mountain-overlook balustrade along side bays (keeping central cardinal portal 100% open!)
        if (!isPortal) {
            for (int ox = -2; ox <= 2; ox++) {
                setRel(level, chunkBox, centerX + ox, 1, fixedZ, (ox == 0) ? aureate : paleSlabBottom);
            }
        }

        // Arch springing (dy = 6) & haunches (dy = 7)
        setRel(level, chunkBox, centerX - 2, 6, fixedZ, soffitWest);
        setRel(level, chunkBox, centerX + 2, 6, fixedZ, soffitEast);

        setRel(level, chunkBox, centerX - 2, 7, fixedZ, calcite);
        setRel(level, chunkBox, centerX - 1, 7, fixedZ, soffitWest);
        setRel(level, chunkBox, centerX + 1, 7, fixedZ, soffitEast);
        setRel(level, chunkBox, centerX + 2, 7, fixedZ, calcite);

        // Arch crown & Aureate Calcite keystone (dy = 8) + pendant Gold-Veined Aegis Cluster (dy = 7)
        setRel(level, chunkBox, centerX - 2, 8, fixedZ, calcite);
        setRel(level, chunkBox, centerX - 1, 8, fixedZ, aureate);
        setRel(level, chunkBox, centerX, 8, fixedZ, aureate);
        setRel(level, chunkBox, centerX + 1, 8, fixedZ, aureate);
        setRel(level, chunkBox, centerX + 2, 8, fixedZ, calcite);
        setRelNoShapeUpdate(level, chunkBox, centerX, 7, fixedZ, clusterDown);

        // Continuous frieze (dy = 9) & stepped pediment / cornice (dy = 10..12)
        for (int ox = -2; ox <= 2; ox++) {
            BlockState frieze = (ox == 0) ? goldAegisCrystal : ((Math.abs(ox) == 1) ? aegisPlated : calcite);
            setRel(level, chunkBox, centerX + ox, 9, fixedZ, frieze);
        }

        if (isPortal) {
            setRel(level, chunkBox, centerX - 2, 10, fixedZ, paleStair(Direction.EAST, Half.BOTTOM));
            setRel(level, chunkBox, centerX - 1, 10, fixedZ, aureate);
            setRel(level, chunkBox, centerX, 10, fixedZ, goldAegisCrystal);
            setRel(level, chunkBox, centerX + 1, 10, fixedZ, aureate);
            setRel(level, chunkBox, centerX + 2, 10, fixedZ, paleStair(Direction.WEST, Half.BOTTOM));

            setRel(level, chunkBox, centerX - 1, 11, fixedZ, paleSlabBottom);
            setRel(level, chunkBox, centerX, 11, fixedZ, aureate);
            setRel(level, chunkBox, centerX + 1, 11, fixedZ, paleSlabBottom);
            setRelNoShapeUpdate(level, chunkBox, centerX, 12, fixedZ, clusterUp);
        } else {
            for (int ox = -2; ox <= 2; ox++) {
                setRel(level, chunkBox, centerX + ox, 10, fixedZ, (ox == 0) ? aureate : paleSlabBottom);
            }
        }
    }

    private void buildNorthSouthArchSpan(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int fixedX,
            int centerZ,
            BlockState calcite,
            BlockState aureate,
            BlockState aegisPlated,
            BlockState goldAegisCrystal,
            BlockState paleSlabBottom,
            BlockState clusterUp,
            BlockState clusterDown
    ) {
        boolean isPortal = (centerZ == 0);
        BlockState soffitNorth = paleStair(Direction.NORTH, Half.TOP);
        BlockState soffitSouth = paleStair(Direction.SOUTH, Half.TOP);

        // Low mountain-overlook balustrade along side bays (keeping central cardinal portal 100% open!)
        if (!isPortal) {
            for (int oz = -2; oz <= 2; oz++) {
                setRel(level, chunkBox, fixedX, 1, centerZ + oz, (oz == 0) ? aureate : paleSlabBottom);
            }
        }

        // Arch springing (dy = 6) & haunches (dy = 7)
        setRel(level, chunkBox, fixedX, 6, centerZ - 2, soffitNorth);
        setRel(level, chunkBox, fixedX, 6, centerZ + 2, soffitSouth);

        setRel(level, chunkBox, fixedX, 7, centerZ - 2, calcite);
        setRel(level, chunkBox, fixedX, 7, centerZ - 1, soffitNorth);
        setRel(level, chunkBox, fixedX, 7, centerZ + 1, soffitSouth);
        setRel(level, chunkBox, fixedX, 7, centerZ + 2, calcite);

        // Arch crown & Aureate Calcite keystone (dy = 8) + pendant Gold-Veined Aegis Cluster (dy = 7)
        setRel(level, chunkBox, fixedX, 8, centerZ - 2, calcite);
        setRel(level, chunkBox, fixedX, 8, centerZ - 1, aureate);
        setRel(level, chunkBox, fixedX, 8, centerZ, aureate);
        setRel(level, chunkBox, fixedX, 8, centerZ + 1, aureate);
        setRel(level, chunkBox, fixedX, 8, centerZ + 2, calcite);
        setRelNoShapeUpdate(level, chunkBox, fixedX, 7, centerZ, clusterDown);

        // Continuous frieze (dy = 9) & stepped pediment / cornice (dy = 10..12)
        for (int oz = -2; oz <= 2; oz++) {
            BlockState frieze = (oz == 0) ? goldAegisCrystal : ((Math.abs(oz) == 1) ? aegisPlated : calcite);
            setRel(level, chunkBox, fixedX, 9, centerZ + oz, frieze);
        }

        if (isPortal) {
            setRel(level, chunkBox, fixedX, 10, centerZ - 2, paleStair(Direction.SOUTH, Half.BOTTOM));
            setRel(level, chunkBox, fixedX, 10, centerZ - 1, aureate);
            setRel(level, chunkBox, fixedX, 10, centerZ, goldAegisCrystal);
            setRel(level, chunkBox, fixedX, 10, centerZ + 1, aureate);
            setRel(level, chunkBox, fixedX, 10, centerZ + 2, paleStair(Direction.NORTH, Half.BOTTOM));

            setRel(level, chunkBox, fixedX, 11, centerZ - 1, paleSlabBottom);
            setRel(level, chunkBox, fixedX, 11, centerZ, aureate);
            setRel(level, chunkBox, fixedX, 11, centerZ + 1, paleSlabBottom);
            setRelNoShapeUpdate(level, chunkBox, fixedX, 12, centerZ, clusterUp);
        } else {
            for (int oz = -2; oz <= 2; oz++) {
                setRel(level, chunkBox, fixedX, 10, centerZ + oz, (oz == 0) ? aureate : paleSlabBottom);
            }
        }
    }

    private void buildCornerLanternsSanctuaryChestsAndQilin(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random
    ) {
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState standingLantern = Biome27FeatureHelper.luminousCragLantern(false);
        BlockState clusterUp = Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP);

        // 1. Four Aureate Calcite Corner Pedestals (dy = 1..2) topped with standing Luminous Crag Lanterns (dy = 3)
        for (int[] ped : CORNER_LANTERN_PEDESTALS) {
            setRel(level, chunkBox, ped[0], 1, ped[1], aureate);
            setRel(level, chunkBox, ped[0], 2, ped[1], aureate);
            setRelAndTick(level, chunkBox, ped[0], 3, ped[1], standingLantern, 40);
        }

        // 2. Two Sanctuary Chests populated from entropica:chests/gilded_aegis_solarium
        setRel(level, chunkBox, -8, 1, -7, aureate);
        setRel(level, chunkBox, -8, 1, -5, aureate);
        setRelNoShapeUpdate(level, chunkBox, -8, 2, -5, clusterUp);
        placeSolariumChest(level, chunkBox, random, -8, 1, -6, Direction.EAST);

        setRel(level, chunkBox, 8, 1, 5, aureate);
        setRel(level, chunkBox, 8, 1, 7, aureate);
        setRelNoShapeUpdate(level, chunkBox, 8, 2, 5, clusterUp);
        placeSolariumChest(level, chunkBox, random, 8, 1, 6, Direction.WEST);

        // 3. One Persistent Resident Crystalline Qilin inside the sunlit Solarium courtyard
        spawnResidentCourtyardQilin(level, chunkBox);
    }

    private void placeDoubleBloom(WorldGenLevel level, BoundingBox chunkBox, int dx, int lowerDy, int dz, Block plant) {
        BlockState base = plant.defaultBlockState();
        if (!base.hasProperty(DoublePlantBlock.HALF)) {
            setRelNoShapeUpdate(level, chunkBox, dx, lowerDy, dz, base);
            return;
        }
        setRelNoShapeUpdate(level, chunkBox, dx, lowerDy, dz, base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
        setRelNoShapeUpdate(level, chunkBox, dx, lowerDy + 1, dz, base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private void placeSolariumChest(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random,
            int dx,
            int dy,
            int dz,
            Direction facing
    ) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (!chunkBox.isInside(pos)) {
            return;
        }
        BlockState chestState = Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, facing)
                .setValue(ChestBlock.WATERLOGGED, false);
        level.setBlock(pos, chestState, Block.UPDATE_CLIENTS);
        RandomizableContainer.setBlockEntityLootTable(
                level, random, pos, ModStructures.GILDED_AEGIS_SOLARIUM_CHEST_LOOT);
    }

    private void spawnResidentCourtyardQilin(WorldGenLevel level, BoundingBox chunkBox) {
        if (this.spawnedResidentQilin) {
            return;
        }
        Optional<EntityType<?>> qilinOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(CRYSTALLINE_QILIN_ID);
        if (qilinOpt.isEmpty()) {
            return;
        }
        BlockPos qilinPos = toWorld(0, 1, 6);
        if (!chunkBox.isInside(qilinPos)) {
            return;
        }
        this.spawnedResidentQilin = true;
        if (level.getLevel() == null) {
            return;
        }
        Entity entity = qilinOpt.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (entity == null) {
            return;
        }
        entity.setPos(qilinPos.getX() + 0.5D, qilinPos.getY(), qilinPos.getZ() + 0.5D);
        if (entity instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
        level.addFreshEntityWithPassengers(entity);
    }

    private void fillPlinthSupportDown(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int dx,
            int startDy,
            int dz,
            BlockState calcite,
            BlockState aegisPlated,
            BlockState aureate
    ) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < chunkBox.minX() || wx > chunkBox.maxX() || wz < chunkBox.minZ() || wz > chunkBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minFillY = Math.max(level.getMinY() + 2, this.baseY - 30);
        for (int wy = this.baseY + startDy; wy >= minFillY; wy--) {
            cursor.set(wx, wy, wz);
            BlockState existing = level.getBlockState(cursor);
            if ((Biome27FeatureHelper.isNaturalCragGround(existing) && existing.getFluidState().isEmpty())
                    || existing.is(Blocks.BEDROCK)) {
                break;
            }
            BlockState fill;
            if (Math.floorMod(wy, 5) == 0) {
                fill = aureate;
            } else if (((dx + wy + dz) & 1) == 0) {
                fill = aegisPlated;
            } else {
                fill = calcite;
            }
            level.setBlock(cursor, fill, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static BlockState paleStair(Direction facing, Half half) {
        return Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half)
                .setValue(StairBlock.WATERLOGGED, false);
    }

    private static BlockState paleSlab(SlabType type) {
        return Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type)
                .setValue(SlabBlock.WATERLOGGED, false);
    }

    private BlockPos toWorld(int dx, int dy, int dz) {
        return new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
    }

    private void setRel(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (chunkBox.isInside(pos) && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    private void setRelNoShapeUpdate(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (chunkBox.isInside(pos) && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private void setRelAndTick(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int dx,
            int dy,
            int dz,
            BlockState state,
            int tickDelay
    ) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (chunkBox.isInside(pos) && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, state.getBlock(), tickDelay);
        }
    }
}
