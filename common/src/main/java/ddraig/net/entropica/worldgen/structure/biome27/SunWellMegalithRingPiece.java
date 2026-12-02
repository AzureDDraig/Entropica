package ddraig.net.entropica.worldgen.structure.biome27;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.amber_weeping_stag.AmberStagVariant;
import ddraig.net.entropica.entity.amber_weeping_stag.AmberWeepingStagEntity;
import ddraig.net.entropica.entity.ovis.RimeBackOvisEntity;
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
 * Programmatic 3D generator for Biome #27 ({@code 3.27 Luminous Crags}) Structure D (4 of 4):
 * {@code Sun-Well Megalith Ring} ({@code 26 x 26} footprint {@code dx = -13..+12, dz = -13..+12, dy = -11..+14}).
 *
 * <p>Matches the approved {@code OPTION D — Sun-Well Megalith Ring} architectural render —
 * strictly {@code 0} Cores, {@code 0} Anchors, {@code 0} keys, {@code 0} portcullises, and {@code 0} censers:</p>
 * <ul>
 *   <li><b>1. Stepped {@code Aureate Calcite} &amp; {@code Calcite} Summit Plinth ({@code dy = -11..0})</b>:
 *       Natural stepped {@code Aureate Calcite}, {@code Calcite}, and {@code Aegis-Plated Stone} terraced mound
 *       anchored solidly down into the mountain summit so zero blocks ever float, with split stone staircases
 *       on the South front flanking the recessed underground cellar descent.</li>
 *   <li><b>2. Ring of {@code 9} Towering Weathered Standing Monoliths ({@code dy = 1..13}, apex finial {@code dy = 14})</b>:
 *       Asymmetric, jagged ancient standing stones ({@code 6} to {@code 13} blocks tall) built of
 *       {@code Aegis-Plated Stone} and {@code Aureate Calcite}, inlaid with glowing vertical seams of
 *       {@code Block of Raw Gold} and {@code Gold-Veined Aegis Crystal}, and ringed by jutting basal clusters of
 *       {@code Block of Kintsugi Sapphire} and {@code Gold-Veined Aegis Cluster}s.</li>
 *   <li><b>3. Paved {@code Aegis-Plated Stone} Dais &amp; Central Steaming Golden Sun-Well ({@code dy = 0..1})</b>:
 *       Circular/octagonal {@code Aegis-Plated Stone} &amp; {@code Aureate Calcite} summit deck framing a {@code 5x5}
 *       sunken golden spring well ({@code Vitae Spring Stone} + {@code Gold-Veined Aegis Crystal} + {@code Raw Gold Block}
 *       bed under steaming {@code Water}, rimmed in {@code Aureate Calcite}), protected against wild crag tree intrusion
 *       via {@link Biome27FeatureHelper#isProtectedStructureBlock(BlockState)}.</li>
 *   <li><b>4. Sunken Underground Sun-Root Cellar ({@code dy = -8..-2})</b>:
 *       Stone steps descending between the front flanking stairs into a cozy vaulted {@code Aureate Calcite} &amp;
 *       {@code Aegis-Plated Stone} subterranean sanctuary chamber lit by {@code Luminous Crag Lantern}s, containing
 *       {@code 2} sanctuary chests ({@code entropica:chests/sun_well_megalith_ring}) and {@code 1} peaceful resident
 *       {@code Solar Amber-Weeping Stag} or {@code Gilded Aegis Ovis} on the summit terrace.</li>
 * </ul>
 */
public class SunWellMegalithRingPiece extends StructurePiece {

    public static final ResourceLocation PIECE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sun_well_megalith_ring_piece");

    private static final ResourceLocation KINTSUGI_SAPPHIRE_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "kintsugi_sapphire_block");
    private static final ResourceLocation AMBER_WEEPING_STAG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_weeping_stag");
    private static final ResourceLocation RIME_BACK_OVIS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rime_back_ovis");

    /**
     * 9 asymmetric weathered standing monoliths circling the Sun-Well dais:
     * {anchorDx, anchorDz, height (6..13), inwardSeamStepX, inwardSeamStepZ, sapphireOffsetX, sapphireOffsetZ}
     */
    private static final int[][] MONOLITH_RING_SPECS = {
            {-6,  4,  9,  1, -1, -1,  1}, // 0: SW Portal Menhir (frames left front staircase)
            { 5,  4, 10, -1, -1,  2,  1}, // 1: SE Portal Menhir (frames right front staircase)
            {-8,  0,  6,  1,  0, -1,  1}, // 2: WSW Weathered Fang (6 blocks tall)
            { 7,  0,  8, -1,  0,  2,  1}, // 3: ESE Weathered Fang (8 blocks tall)
            {-7, -4, 11,  1,  1, -1, -1}, // 4: WNW Sovereign Pillar (11 blocks tall)
            { 6, -4,  9, -1,  1,  2, -1}, // 5: ENE Sovereign Pillar (9 blocks tall)
            {-4, -7, 12,  0,  1, -1, -1}, // 6: NW Crown Obelisk (12 blocks tall)
            { 3, -7, 11,  1,  1,  2, -1}, // 7: NE Crown Obelisk (11 blocks tall)
            {-1, -8, 13,  0,  1,  0, -1}  // 8: True North Meridian Sun-Monolith (13 blocks tall + dy=14 crystal finial)
    };

    private static final int[][] TERRACE_FLORA_POCKETS = {
            {-5,  1, 1}, { 5,  2, 0}, {-5, -2, 2}, { 5, -2, 3},
            {-3, -5, 0}, { 3, -5, 2}, {-6, -1, 3}, { 6, -1, 1}
    };

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedResidentGuardian;

    public SunWellMegalithRingPiece(int originX, int baseY, int originZ) {
        // Exact 26 (X: -13..+12) x 26 (Y: -11..+14) x 26 (Z: -13..+12) bounding box
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 11,
                originZ - 13,
                originX + 12,
                baseY + 14,
                originZ + 12
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.spawnedResidentGuardian = false;
    }

    public SunWellMegalithRingPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 11);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 13);
        this.spawnedResidentGuardian = tag.getBooleanOr("SpawnedResidentGuardian", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.SUN_WELL_MEGALITH_RING_PIECE.isPresent()) {
            return ModStructures.SUN_WELL_MEGALITH_RING_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(PIECE_ID).orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedResidentGuardian", this.spawnedResidentGuardian);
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

    public BlockPos getWestCellarChestPos() {
        return toWorld(-4, -7, 0);
    }

    public BlockPos getEastCellarChestPos() {
        return toWorld(4, -7, 0);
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
        clearRingAirEnvelope(level, chunkBox);
        buildSteppedSummitPlinthAndDualFrontStairs(level, chunkBox);
        buildSunkenSunRootCellarAndDescent(level, chunkBox, random);
        buildCentralSunWellAndTerraceCurbs(level, chunkBox);
        buildStandingMonolithRingFloraAndGuardian(level, chunkBox);
    }

    private void clearRingAirEnvelope(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -13; dx <= 12; dx++) {
            for (int dz = -13; dz <= 12; dz++) {
                double r = Math.hypot(dx + 0.5D, dz + 0.5D);
                boolean inSouthFrontApron = (dz >= 6 && dz <= 12 && Math.abs(dx) <= 6);
                if (r > 13.3D && !inSouthFrontApron) {
                    continue;
                }
                int clearStartDy;
                if (r <= 9.5D && !(dz >= 6 && Math.abs(dx) <= 5)) {
                    clearStartDy = 1;
                } else if (inSouthFrontApron) {
                    clearStartDy = (dz >= 10) ? -3 : -2;
                } else if (r <= 10.6D) {
                    clearStartDy = -1;
                } else if (r <= 11.8D) {
                    clearStartDy = -4;
                } else {
                    clearStartDy = -7;
                }
                for (int dy = clearStartDy; dy <= 14; dy++) {
                    setRel(level, chunkBox, dx, dy, dz, air);
                }
            }
        }
    }

    private void buildSteppedSummitPlinthAndDualFrontStairs(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegisPlated = Biome27FeatureHelper.aegisPlatedStone();
        BlockState guardSubfloor = Blocks.POLISHED_DIORITE.defaultBlockState();
        BlockState paleSlabBottom = paleSlab(SlabType.BOTTOM);
        BlockState standingLantern = Biome27FeatureHelper.luminousCragLantern(false);

        // 1. Stepped Natural-Masonry Summit Mound (dy = -11..0) + Deep Mountain Rock Anchoring below dy = -11
        for (int dx = -13; dx <= 12; dx++) {
            for (int dz = -13; dz <= 12; dz++) {
                double cx = dx + 0.5D;
                double cz = dz + 0.5D;
                double r = Math.hypot(cx, cz);
                boolean inFrontApron = (dz >= 6 && dz <= 12 && Math.abs(dx) <= 6);
                if (r > 12.9D && !inFrontApron) {
                    continue;
                }

                // Anchor every plinth column solidly down into natural crag stone / bedrock so zero blocks float
                fillPlinthSupportDown(level, chunkBox, dx, -12, dz, aureate, calcite, aegisPlated);

                for (int dy = -11; dy <= -1; dy++) {
                    double tierRadius;
                    if (dy <= -9) {
                        tierRadius = 12.9D;
                    } else if (dy <= -6) {
                        tierRadius = 11.9D;
                    } else if (dy <= -3) {
                        tierRadius = 10.9D;
                    } else {
                        tierRadius = 10.0D;
                    }

                    boolean insideMound = (r <= tierRadius) || (inFrontApron && dy <= -5);
                    if (!insideMound) {
                        continue;
                    }

                    if (dy == -1 && r <= 8.6D && !(Math.abs(dx) <= 2 && Math.abs(dz) <= 2)) {
                        // Concealed Biome27FeatureHelper guard subfloor beneath walkable summit dais
                        setRel(level, chunkBox, dx, -1, dz, guardSubfloor);
                    } else {
                        boolean isOuterShelf = (r > tierRadius - 1.05D);
                        BlockState plinthBlock;
                        if (dy == -9 || dy == -6 || dy == -3) {
                            plinthBlock = isOuterShelf ? aureate : calcite;
                        } else if (((dx + dy + dz) & 1) == 0) {
                            plinthBlock = aegisPlated;
                        } else {
                            plinthBlock = isOuterShelf ? aureate : calcite;
                        }
                        setRel(level, chunkBox, dx, dy, dz, plinthBlock);
                    }
                }

                // 2. Paved Aegis-Plated Stone & Aureate Calcite Summit Dais (dy = 0, r <= 9.35D)
                if (r <= 9.35D && !(dz >= 6 && Math.abs(dx) <= 5)) {
                    BlockState daisTile;
                    if (r > 8.45D) {
                        // Outer weathered megalith ring curb
                        daisTile = (((dx + dz) & 1) == 0) ? aureate : aegisPlated;
                    } else if (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz)) {
                        // Eight solar meridian inlays radiating out from the central Sun-Well
                        daisTile = aureate;
                    } else if (((dx * 3 + dz * 5) & 3) == 0) {
                        daisTile = calcite;
                    } else {
                        daisTile = aegisPlated;
                    }
                    setRel(level, chunkBox, dx, 0, dz, daisTile);
                }
            }
        }

        // 3. South Front Forecourt Landing (dz = 10..11, dx = -6..+6, floor dy = -4) & Lower Trail Steps (dz = 12)
        BlockState stairNorth = paleStair(Direction.NORTH, Half.BOTTOM);
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = 10; dz <= 11; dz++) {
                setRel(level, chunkBox, dx, -5, dz, guardSubfloor);
                boolean rim = (Math.abs(dx) == 6 || dz == 11);
                BlockState landingTile = rim ? aureate : ((Math.abs(dx) <= 1) ? aureate : aegisPlated);
                setRel(level, chunkBox, dx, -4, dz, landingTile);
                for (int cy = -3; cy <= 10; cy++) {
                    setRel(level, chunkBox, dx, cy, dz, air);
                }
            }
            // Front approach step along dz = 12 climbing from dy = -5 onto the dy = -4 forecourt
            setRel(level, chunkBox, dx, -6, 12, aegisPlated);
            if (Math.abs(dx) == 6) {
                setRel(level, chunkBox, dx, -5, 12, aureate);
                setRel(level, chunkBox, dx, -4, 12, paleSlabBottom);
            } else {
                setRel(level, chunkBox, dx, -5, 12, stairNorth);
            }
            for (int cy = -3; cy <= 8; cy++) {
                setRel(level, chunkBox, dx, cy, 12, air);
            }
        }
        // Forecourt corner lantern piers flanking the dual staircases & central cellar mouth
        for (int sideSign : new int[]{-1, 1}) {
            int px = 6 * sideSign;
            setRel(level, chunkBox, px, -3, 11, aureate);
            setRel(level, chunkBox, px, -2, 11, aureate);
            setRelAndTick(level, chunkBox, px, -1, 11, standingLantern, 40);
        }

        // 4. Dual Split Flanking Stone Staircases (Left dx = -5..-3 & Right dx = +3..+5, dz = 9 -> 6, dy = -3 -> 0)
        //    Flanking the recessed central cellar descent (dx = -1..+1) just like the Option D render!
        for (int sideSign : new int[]{-1, 1}) {
            int minX = (sideSign < 0) ? -5 : 3;
            int maxX = (sideSign < 0) ? -3 : 5;
            int outerCheekX = 6 * sideSign;

            for (int step = 0; step < 4; step++) {
                int dz = 9 - step;      // 9, 8, 7, 6
                int stairDy = -3 + step; // -3, -2, -1, 0
                for (int sx = minX; sx <= maxX; sx++) {
                    for (int supY = -8; supY < stairDy; supY++) {
                        setRel(level, chunkBox, sx, supY, dz, (supY == stairDy - 1) ? guardSubfloor : aegisPlated);
                    }
                    setRel(level, chunkBox, sx, stairDy, dz, stairNorth);
                    for (int cy = stairDy + 1; cy <= 12; cy++) {
                        setRel(level, chunkBox, sx, cy, dz, air);
                    }
                }
                // Stepped outer Aureate Calcite cheek wall along |dx| = 6
                for (int supY = -8; supY <= stairDy; supY++) {
                    setRel(level, chunkBox, outerCheekX, supY, dz, ((supY & 1) == 0) ? aureate : aegisPlated);
                }
                setRel(level, chunkBox, outerCheekX, stairDy + 1, dz, paleSlabBottom);
            }

            // Smooth summit dais threshold behind each side stair at dz = 5 (dy = 0)
            for (int sx = minX; sx <= maxX; sx++) {
                setRel(level, chunkBox, sx, -1, 5, guardSubfloor);
                setRel(level, chunkBox, sx, 0, 5, (sx == -4 || sx == 4) ? aureate : aegisPlated);
            }
        }

        // 5. Secondary Stepped Crag Trail Approaches on North (-Z), West (-X), and East (+X) Plinth Sides
        buildSecondaryPlinthTrailSteps(level, chunkBox, 0, -1, -9, stairStateForInward(Direction.SOUTH), aureate, aegisPlated);
        buildSecondaryPlinthTrailSteps(level, chunkBox, -1, 0, -9, stairStateForInward(Direction.EAST), aureate, aegisPlated);
        buildSecondaryPlinthTrailSteps(level, chunkBox, 1, 0, 8, stairStateForInward(Direction.WEST), aureate, aegisPlated);
    }

    private void buildSecondaryPlinthTrailSteps(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int dirX,
            int dirZ,
            int startDist,
            BlockState inwardStair,
            BlockState aureate,
            BlockState aegisPlated
    ) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int s = 0; s < 3; s++) {
            int dist = Math.abs(startDist) + s + 1;
            int dy = -s; // 0, -1, -2
            for (int w = -1; w <= 1; w++) {
                int dx = (dirX != 0) ? (dirX * dist) : w;
                int dz = (dirZ != 0) ? (dirZ * dist) : w;
                if (dx < -13 || dx > 12 || dz < -13 || dz > 12) {
                    continue;
                }
                setRel(level, chunkBox, dx, dy - 1, dz, (s == 1) ? aureate : aegisPlated);
                setRel(level, chunkBox, dx, dy, dz, (w == 0) ? inwardStair : aureate);
                for (int cy = dy + 1; cy <= dy + 4 && cy <= 12; cy++) {
                    setRel(level, chunkBox, dx, cy, dz, air);
                }
            }
        }
    }

    private void buildSunkenSunRootCellarAndDescent(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random
    ) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegisPlated = Biome27FeatureHelper.aegisPlatedStone();
        BlockState springStone = Biome27FeatureHelper.vitaeSpringStone();
        BlockState goldAegisCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState rawGoldBlock = Blocks.RAW_GOLD_BLOCK.defaultBlockState();
        BlockState kintsugiBlock = Biome27FeatureHelper.resolveBlock(
                KINTSUGI_SAPPHIRE_BLOCK_ID, Blocks.LAPIS_BLOCK).defaultBlockState();
        BlockState guardSubfloor = Blocks.POLISHED_DIORITE.defaultBlockState();
        BlockState stairDescentSouth = paleStair(Direction.SOUTH, Half.BOTTOM);
        BlockState hangingLantern = Biome27FeatureHelper.luminousCragLantern(true);
        BlockState standingLantern = Biome27FeatureHelper.luminousCragLantern(false);
        BlockState clusterDown = Biome27FeatureHelper.goldVeinedAegisCluster(Direction.DOWN);
        BlockState clusterUp = Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP);

        // 1. Vaulted Octagonal Underground Sun-Root Cellar Shell (dx = -5..+5, dz = -5..+5, dy = -9..-2)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                int manhattan = ax + az;
                if (manhattan > 8) {
                    continue;
                }

                // Solid guard subfloor beneath cellar floor
                setRel(level, chunkBox, dx, -9, dz, guardSubfloor);

                boolean isPerimeterWall = (ax == 5 || az == 5 || manhattan == 8);
                boolean isSouthDoorway = (dz == 5 && ax <= 1);

                if (isPerimeterWall && !isSouthDoorway) {
                    // Ribbed Aureate Calcite & Aegis-Plated Stone cellar walls inlaid with Raw Gold & Gold-Veined Aegis veins
                    for (int dy = -8; dy <= -3; dy++) {
                        BlockState wallMat;
                        if ((dx == 0 || dz == 0) && (dy == -6 || dy == -5)) {
                            wallMat = goldAegisCrystal;
                        } else if ((ax == 3 && az == 5) || (ax == 5 && az == 3)) {
                            wallMat = (dy == -6) ? rawGoldBlock : aegisPlated;
                        } else if (dy == -8 || dy == -3) {
                            wallMat = aegisPlated;
                        } else {
                            wallMat = (((dx + dy + dz) & 1) == 0) ? aureate : calcite;
                        }
                        setRel(level, chunkBox, dx, dy, dz, wallMat);
                    }
                    continue;
                }

                // Patterned Cellar Sanctuary Floor at dy = -8
                BlockState floorTile;
                if (dx == 0 && dz == 0) {
                    floorTile = goldAegisCrystal;
                } else if (ax <= 1 && az <= 1) {
                    floorTile = springStone;
                } else if (dx == 0 || dz == 0) {
                    floorTile = aureate;
                } else if (((dx + dz) & 1) == 0) {
                    floorTile = aegisPlated;
                } else {
                    floorTile = calcite;
                }
                setRel(level, chunkBox, dx, -8, dz, floorTile);

                // Clear 4-block-tall walkable cellar interior (dy = -7..-4)
                for (int dy = -7; dy <= -4; dy++) {
                    setRel(level, chunkBox, dx, dy, dz, air);
                }

                // Vaulted Sun-Root Ceiling at dy = -3 (sealed below the watertight dy = -2 Sun-Well subfloor)
                BlockState ceilingBlock;
                if ((dx == 0 && dz == 0) || (ax == 2 && dz == 0) || (dx == 0 && az == 2)) {
                    ceilingBlock = goldAegisCrystal;
                } else if (ax == 1 && az == 1) {
                    ceilingBlock = rawGoldBlock;
                } else if (ax == 4 || az == 4 || manhattan == 7) {
                    ceilingBlock = aegisPlated;
                } else {
                    ceilingBlock = aureate;
                }
                setRel(level, chunkBox, dx, -3, dz, ceilingBlock);
                setRel(level, chunkBox, dx, -2, dz, guardSubfloor);
            }
        }

        // 2. Recessed Central Cellar Stairwell Descent (dx = -2..+2, dz = +5..+9) between the Dual Front Stairs
        for (int dz = 5; dz <= 9; dz++) {
            // Flanking stone retaining walls at dx = -2 and dx = +2 rising up to form a safe summit curb (dy = +1)
            for (int sideX : new int[]{-2, 2}) {
                for (int dy = -8; dy <= 0; dy++) {
                    BlockState wall = (dy == -5 && (dz == 7 || dz == 8))
                            ? rawGoldBlock
                            : (((dy + dz) & 1) == 0 ? aureate : aegisPlated);
                    setRel(level, chunkBox, sideX, dy, dz, wall);
                }
                if (dz <= 8) {
                    setRel(level, chunkBox, sideX, 1, dz, (dz == 6 || dz == 8) ? aureate : paleSlab(SlabType.BOTTOM));
                }
            }

            // Walkable central stair steps (dx = -1..+1):
            // dz = 9 -> dy = -4 landing; dz = 8 -> dy = -5 stair; dz = 7 -> dy = -6 stair;
            // dz = 6 -> dy = -7 stair; dz = 5 -> dy = -8 vestibule floor!
            int stepFloorDy = -8 + (dz - 5);
            for (int dx = -1; dx <= 1; dx++) {
                setRel(level, chunkBox, dx, stepFloorDy - 1, dz, guardSubfloor);
                BlockState tread = (dz >= 6 && dz <= 8)
                        ? stairDescentSouth
                        : ((dx == 0) ? aureate : aegisPlated);
                setRel(level, chunkBox, dx, stepFloorDy, dz, tread);

                int clearTopDy = (dz <= 6) ? -3 : 12;
                for (int cy = stepFloorDy + 1; cy <= clearTopDy; cy++) {
                    setRel(level, chunkBox, dx, cy, dz, air);
                }
            }
        }

        // Carved Megalithic Lintel Bridge at dz = 5..6 (dy = -2..+1) crowning the recessed cellar portal!
        for (int dx = -2; dx <= 2; dx++) {
            setRel(level, chunkBox, dx, -2, 6, aegisPlated);
            setRel(level, chunkBox, dx, -1, 6, (dx == 0) ? goldAegisCrystal : aureate);
            setRel(level, chunkBox, dx, 0, 6, (Math.abs(dx) <= 1) ? aureate : aegisPlated);
            setRel(level, chunkBox, dx, 1, 6, (dx == 0) ? goldAegisCrystal : aureate);

            // Walkable dais bridge behind the parapet curb at dz = 5 (dy = 0)
            setRel(level, chunkBox, dx, -2, 5, guardSubfloor);
            setRel(level, chunkBox, dx, -1, 5, guardSubfloor);
            setRel(level, chunkBox, dx, 0, 5, (dx == 0) ? aureate : aegisPlated);
        }
        // Twin portal lanterns flanking the recessed cellar entrance at dz = 9
        setRelAndTick(level, chunkBox, -2, 0, 9, standingLantern, 40);
        setRelAndTick(level, chunkBox, 2, 0, 9, standingLantern, 40);

        // 3. Cellar Sanctuary Shrine, Hanging Luminous Crag Lanterns, Sun-Root Clusters & 2 Loot Chests
        // North Sun-Root Shrine (dz = -4)
        setRel(level, chunkBox, -1, -7, -4, aureate);
        setRel(level, chunkBox, 0, -7, -4, kintsugiBlock);
        setRel(level, chunkBox, 1, -7, -4, aureate);
        setRelNoShapeUpdate(level, chunkBox, 0, -6, -4, clusterUp);

        // Pendant Gold-Veined Aegis Clusters hanging from the Sun-Well root vault (dy = -4)
        for (int[] cPos : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
            setRelNoShapeUpdate(level, chunkBox, cPos[0], -4, cPos[1], clusterDown);
        }

        // Four Hanging Luminous Crag Lanterns lighting the vaulted cellar & stair threshold
        setRelAndTick(level, chunkBox, -3, -4, 0, hangingLantern, 40);
        setRelAndTick(level, chunkBox, 3, -4, 0, hangingLantern, 40);
        setRelAndTick(level, chunkBox, 0, -4, -3, hangingLantern, 40);
        setRelAndTick(level, chunkBox, 0, -4, 4, hangingLantern, 40);

        // West & East Sanctuary Chests (entropica:chests/sun_well_megalith_ring)
        setRel(level, chunkBox, -4, -7, -1, aureate);
        setRel(level, chunkBox, -4, -7, 1, aureate);
        placeSunWellChest(level, chunkBox, random, -4, -7, 0, Direction.EAST);

        setRel(level, chunkBox, 4, -7, -1, aureate);
        setRel(level, chunkBox, 4, -7, 1, aureate);
        placeSunWellChest(level, chunkBox, random, 4, -7, 0, Direction.WEST);
    }

    private void buildCentralSunWellAndTerraceCurbs(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegisPlated = Biome27FeatureHelper.aegisPlatedStone();
        BlockState springStone = Biome27FeatureHelper.vitaeSpringStone();
        BlockState goldAegisCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState rawGoldBlock = Blocks.RAW_GOLD_BLOCK.defaultBlockState();
        BlockState guardSubfloor = Blocks.POLISHED_DIORITE.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState paleSlabBottom = paleSlab(SlabType.BOTTOM);
        BlockState standingLantern = Biome27FeatureHelper.luminousCragLantern(false);

        // Sunken 5x5 Golden Spring Well (|dx| <= 2, |dz| <= 2) + Raised 7x7 Aureate Calcite Rim (|dx| == 3 || |dz| == 3)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                setRel(level, chunkBox, dx, -2, dz, guardSubfloor);

                if (ax <= 2 && az <= 2) {
                    BlockState wellBed;
                    if ((dx == 0 && dz == 0) || (ax == 2 && az == 2)) {
                        wellBed = goldAegisCrystal;
                    } else if (ax + az == 1) {
                        wellBed = rawGoldBlock;
                    } else {
                        wellBed = springStone;
                    }
                    setRel(level, chunkBox, dx, -1, dz, wellBed);
                    setRel(level, chunkBox, dx, 0, dz, water);
                    setRel(level, chunkBox, dx, 1, dz, air);
                    setRel(level, chunkBox, dx, 2, dz, air);
                } else {
                    // Watertight 7x7 spring wall at dy = 0 + Aureate Calcite coping curb at dy = 1
                    setRel(level, chunkBox, dx, -1, dz, aegisPlated);
                    setRel(level, chunkBox, dx, 0, dz, springStone);
                    if (dx == 0 || dz == 0) {
                        setRel(level, chunkBox, dx, 1, dz, paleSlabBottom);
                    } else {
                        setRel(level, chunkBox, dx, 1, dz, aureate);
                    }
                    if (ax == 3 && az == 3) {
                        setRelAndTick(level, chunkBox, dx, 2, dz, standingLantern, 40);
                    } else {
                        setRel(level, chunkBox, dx, 2, dz, air);
                    }
                }
            }
        }
    }

    private void buildStandingMonolithRingFloraAndGuardian(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegisPlated = Biome27FeatureHelper.aegisPlatedStone();
        BlockState goldAegisCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState rawGoldBlock = Blocks.RAW_GOLD_BLOCK.defaultBlockState();
        BlockState kintsugiBlock = Biome27FeatureHelper.resolveBlock(
                KINTSUGI_SAPPHIRE_BLOCK_ID, Blocks.LAPIS_BLOCK).defaultBlockState();
        BlockState guardSubfloor = Blocks.POLISHED_DIORITE.defaultBlockState();
        BlockState mossBlock = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState clusterUp = Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP);

        BlockState shortVitaeOrchid = Biome27FeatureHelper.vitaeOrchid();
        BlockState shortAegisRose = Biome27FeatureHelper.aegisRose();
        Block tallVitaeOrchid = Biome27FeatureHelper.tallVitaeOrchidBlock();
        Block tallAegisRose = Biome27FeatureHelper.tallAegisRoseBlock();

        // 1. Nine Towering Weathered Standing Monoliths (heights 6..13, apex crystal finial at dy = 14)
        for (int idx = 0; idx < MONOLITH_RING_SPECS.length; idx++) {
            int[] spec = MONOLITH_RING_SPECS[idx];
            buildWeatheredStandingMonolith(
                    level, chunkBox,
                    spec[0], spec[1], spec[2],
                    spec[3], spec[4],
                    spec[5], spec[6],
                    (idx == MONOLITH_RING_SPECS.length - 1),
                    aegisPlated, aureate, calcite,
                    rawGoldBlock, goldAegisCrystal, kintsugiBlock, clusterUp
            );
        }

        // 2. Alpine Moss & Sunlit Bloom Pockets nestled between the Monoliths and Central Sun-Well
        for (int[] pocket : TERRACE_FLORA_POCKETS) {
            int fx = pocket[0];
            int fz = pocket[1];
            int kind = pocket[2];
            setRel(level, chunkBox, fx, -1, fz, guardSubfloor);
            setRel(level, chunkBox, fx, 0, fz, mossBlock);
            if (kind == 0) {
                placeDoubleBloom(level, chunkBox, fx, 1, fz, tallVitaeOrchid);
            } else if (kind == 1) {
                placeDoubleBloom(level, chunkBox, fx, 1, fz, tallAegisRose);
            } else if (kind == 2) {
                setRelNoShapeUpdate(level, chunkBox, fx, 1, fz, shortVitaeOrchid);
            } else {
                setRelNoShapeUpdate(level, chunkBox, fx, 1, fz, shortAegisRose);
            }
        }

        // 3. Peaceful Resident Terrace Guardian (Solar Amber-Weeping Stag OR Gilded Aegis Ovis)
        spawnResidentTerraceGuardian(level, chunkBox);
    }

    private void buildWeatheredStandingMonolith(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int mx,
            int mz,
            int height,
            int seamStepX,
            int seamStepZ,
            int sapOffX,
            int sapOffZ,
            boolean apexFinial,
            BlockState aegisPlated,
            BlockState aureate,
            BlockState calcite,
            BlockState rawGoldBlock,
            BlockState goldAegisCrystal,
            BlockState kintsugiBlock,
            BlockState clusterUp
    ) {
        int midTaperingDy = Math.max(3, (height * 2) / 3);
        int innerX = mx + (seamStepX > 0 ? 1 : 0);
        int innerZ = mz + (seamStepZ > 0 ? 1 : 0);

        // 2x2 weathered megalith shaft tapering asymmetrically toward a jagged peak
        for (int ox = 0; ox <= 1; ox++) {
            for (int oz = 0; oz <= 1; oz++) {
                int bx = mx + ox;
                int bz = mz + oz;
                if (bx < -12 || bx > 11 || bz < -12 || bz > 11) {
                    continue;
                }

                // Stagger column heights across the 2x2 footprint for a jagged ancient standing-stone silhouette
                int colMaxDy;
                if (bx == innerX && bz == innerZ) {
                    colMaxDy = height - 1;
                } else if (ox == 0 && oz == 0) {
                    colMaxDy = height;
                } else if (ox == 1 && oz == 1) {
                    colMaxDy = midTaperingDy;
                } else {
                    colMaxDy = Math.max(4, height - 2);
                }

                for (int dy = 1; dy <= colMaxDy; dy++) {
                    boolean isInlaidSeamCol = (bx == innerX && bz == innerZ);
                    BlockState stone;
                    if (isInlaidSeamCol && dy >= 2 && dy <= colMaxDy - 1) {
                        // Glowing vertical seam of Raw Gold Block & Gold-Veined Aegis Crystal!
                        stone = ((dy & 1) == 0) ? goldAegisCrystal : rawGoldBlock;
                    } else if (dy == 1 || dy == colMaxDy) {
                        stone = (((bx + dy + bz) & 1) == 0) ? aegisPlated : aureate;
                    } else if (((bx + dy + bz) % 4) == 0) {
                        stone = calcite;
                    } else {
                        stone = (((dy + ox + oz) & 1) == 0) ? aegisPlated : aureate;
                    }
                    setRel(level, chunkBox, bx, dy, bz, stone);
                }

                // Crown shoulder or sovereign apex with a Gold-Veined Aegis Cluster
                if (ox == 1 && oz == 1 && colMaxDy + 1 <= 14) {
                    setRelNoShapeUpdate(level, chunkBox, bx, colMaxDy + 1, bz, clusterUp);
                }
                if (apexFinial && ox == 0 && oz == 0 && colMaxDy + 1 <= 14) {
                    setRelNoShapeUpdate(level, chunkBox, bx, colMaxDy + 1, bz, clusterUp);
                }
            }
        }

        // Jutting Basal Outcrop of Block of Kintsugi Sapphire + Gold-Veined Aegis Cluster at the monolith's foot!
        int sx = mx + sapOffX;
        int sz = mz + sapOffZ;
        if (sx >= -12 && sx <= 11 && sz >= -12 && sz <= 11) {
            setRel(level, chunkBox, sx, 1, sz, kintsugiBlock);
            if (height >= 9) {
                setRel(level, chunkBox, sx, 2, sz, kintsugiBlock);
                setRelNoShapeUpdate(level, chunkBox, sx, 3, sz, clusterUp);
            } else {
                setRelNoShapeUpdate(level, chunkBox, sx, 2, sz, clusterUp);
            }
        }

        // Secondary directional side crystal cluster jutting from the lower monolith flank
        Direction outwardDir = (Math.abs(mx) >= Math.abs(mz))
                ? (mx < 0 ? Direction.WEST : Direction.EAST)
                : (mz < 0 ? Direction.NORTH : Direction.SOUTH);
        int cx = (outwardDir == Direction.WEST) ? (mx - 1) : (outwardDir == Direction.EAST ? (mx + 2) : mx);
        int cz = (outwardDir == Direction.NORTH) ? (mz - 1) : (outwardDir == Direction.SOUTH ? (mz + 2) : mz);
        if (cx >= -12 && cx <= 11 && cz >= -12 && cz <= 11 && !(cz >= 5 && Math.abs(cx) <= 6)) {
            setRelNoShapeUpdate(level, chunkBox, cx, 2, cz, Biome27FeatureHelper.goldVeinedAegisCluster(outwardDir));
        }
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

    private void placeSunWellChest(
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
                level, random, pos, ModStructures.SUN_WELL_MEGALITH_RING_CHEST_LOOT);
    }

    private void spawnResidentTerraceGuardian(WorldGenLevel level, BoundingBox chunkBox) {
        if (this.spawnedResidentGuardian) {
            return;
        }
        BlockPos spawnPos = toWorld(0, 1, -5);
        if (!chunkBox.isInside(spawnPos)) {
            return;
        }

        boolean preferSolarStag = (((this.originX >> 4) + (this.originZ >> 4)) & 1) == 0;
        Optional<EntityType<?>> stagOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(AMBER_WEEPING_STAG_ID);
        Optional<EntityType<?>> ovisOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(RIME_BACK_OVIS_ID);
        Optional<EntityType<?>> chosen = preferSolarStag
                ? (stagOpt.isPresent() ? stagOpt : ovisOpt)
                : (ovisOpt.isPresent() ? ovisOpt : stagOpt);

        if (chosen.isEmpty()) {
            return;
        }
        this.spawnedResidentGuardian = true;
        if (level.getLevel() == null) {
            return;
        }

        Entity entity = chosen.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (entity == null) {
            return;
        }
        entity.setPos(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
        if (entity instanceof AmberWeepingStagEntity stag) {
            stag.setVariant(AmberStagVariant.SOLAR);
        } else if (entity instanceof RimeBackOvisEntity rimeOvis) {
            rimeOvis.setVariant(2); // 2 = Gilded Aegis Ovis
        }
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
            BlockState aureate,
            BlockState calcite,
            BlockState aegisPlated
    ) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < chunkBox.minX() || wx > chunkBox.maxX() || wz < chunkBox.minZ() || wz > chunkBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minFillY = Math.max(level.getMinY() + 2, this.baseY - 36);
        for (int wy = this.baseY + startDy; wy >= minFillY; wy--) {
            cursor.set(wx, wy, wz);
            BlockState existing = level.getBlockState(cursor);
            if ((Biome27FeatureHelper.isNaturalCragGround(existing) && existing.getFluidState().isEmpty())
                    || existing.is(Blocks.BEDROCK)) {
                break;
            }
            BlockState fill;
            if (Math.floorMod(wy, 4) == 0) {
                fill = aureate;
            } else if (((dx + wy + dz) & 1) == 0) {
                fill = aegisPlated;
            } else {
                fill = calcite;
            }
            level.setBlock(cursor, fill, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static BlockState stairStateForInward(Direction inwardFacing) {
        return paleStair(inwardFacing, Half.BOTTOM);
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
