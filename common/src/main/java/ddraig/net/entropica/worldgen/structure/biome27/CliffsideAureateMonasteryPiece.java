package ddraig.net.entropica.worldgen.structure.biome27;

import ddraig.net.entropica.Entropica;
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
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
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
 * Programmatic 3D generator for Biome #27 ({@code 3.27 Luminous Crags}) Structure C (3 of 4):
 * {@code Cliffside Aureate Monastery} ({@code 32 x 28} footprint
 * {@code dx = -16..+15, dz = -14..+13, dy = -10..+18}).
 *
 * <p>Matches the approved {@code OPTION C — Cliffside Aureate Monastery} architectural design —
 * strictly {@code 0} Cores, {@code 0} Anchors, {@code 0} keys, {@code 0} portcullises, and {@code 0} censers:</p>
 * <ul>
 *   <li><b>1. Deep {@code Aureate Calcite} Retaining Foundations &amp; Cantilevered Timber Cliff Walkways ({@code dy = -10..+3})</b>:
 *       Stepped {@code Aureate Calcite}, {@code Calcite}, and {@code Aegis-Plated Stone} retaining terrace walls
 *       descending into solid crag rock so zero corners ever float, paired with West and East cantilevered wooden
 *       cliff balconies ({@code Silver-Pine Planks} / {@code Spruce Planks} &amp; slabs, connected {@code Spruce Fence}
 *       railings, angled timber knee-brace supports underneath, and hanging {@code entropica:luminous_crag_lantern}s
 *       suspended beneath protruding horizontal balcony beams).</li>
 *   <li><b>2. Terraced Cloister Garden Courtyard ({@code dy = 0..+4})</b>:
 *       Stepped lower ({@code dy = 0}) and mid ({@code dy = +2}) courtyard terraces enclosed by crenelated low
 *       {@code Aureate Calcite} parapet walls, containing {@code 4} lush planter beds ({@code Grass Block} /
 *       {@code Moss Block}) planted with BOTH {@code 1-tall} ({@code aegis_rose}, {@code vitae_orchid}) and
 *       {@code 2-tall} ({@code tall_aegis_rose}, {@code tall_vitae_orchid} with {@code LOWER} + {@code UPPER}) blooms
 *       above a concealed {@link Biome27FeatureHelper#isProtectedStructureBlock(BlockState)} guard subfloor so wild
 *       crag trees never pierce the monastery.</li>
 *   <li><b>3. Three Interconnected Stepped Abbey Wings ({@code West Hall}, {@code East Apothecary Gables}, &amp;
 *       {@code Upper Rear Sanctuary Chapel})</b>:
 *       {@code Aureate Calcite} &amp; {@code Calcite} walls framed by {@code entropica:silver_pine_log} timber posts,
 *       topped by steep pitched roofs of {@code Aegis-Plated Stone} &amp; dark slate stairs trimmed along the gable
 *       edges with {@code Spruce Stairs} / {@code Silver-Pine} timber eaves; connected walkable interiors with
 *       internal stairs, {@code Brewing Stand} apothecary counter, {@code Bookshelf} + {@code Lectern} scriptorium,
 *       warm {@code Luminous Crag Lantern}s, {@code 3} loot chests ({@code entropica:chests/cliffside_aureate_monastery}),
 *       and {@code 1} persistent <b>Gilded Aegis Ovis</b> ({@code entropica:rime_back_ovis} with {@code setVariant(2)}).</li>
 * </ul>
 */
public class CliffsideAureateMonasteryPiece extends StructurePiece {

    private static final ResourceLocation RIME_BACK_OVIS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rime_back_ovis");
    private static final ResourceLocation SILVER_PINE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_planks");
    private static final ResourceLocation SILVER_PINE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_slab");
    private static final ResourceLocation SILVER_PINE_STAIRS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_stairs");
    private static final ResourceLocation POTTED_VITAE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_vitae_orchid");
    private static final ResourceLocation POTTED_AEGIS_ROSE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_aegis_rose");

    private final int originX;
    private final int baseY;
    private final int originZ;
    private final boolean southIsUpslope;
    private boolean spawnedResidentOvis;

    public CliffsideAureateMonasteryPiece(int originX, int baseY, int originZ) {
        this(originX, baseY, originZ, false);
    }

    public CliffsideAureateMonasteryPiece(int originX, int baseY, int originZ, boolean southIsUpslope) {
        // Exact 32 (X: -16..+15) x 29 (Y: -10..+18) x 28 (Z: -14..+13) bounding box
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 16,
                baseY - 10,
                originZ - 14,
                originX + 15,
                baseY + 18,
                originZ + 13
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.southIsUpslope = southIsUpslope;
        this.spawnedResidentOvis = false;
    }

    public CliffsideAureateMonasteryPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 16);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 10);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 14);
        this.southIsUpslope = tag.getBooleanOr("SouthIsUpslope", false);
        this.spawnedResidentOvis = tag.getBooleanOr("SpawnedResidentOvis", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.CLIFFSIDE_AUREATE_MONASTERY_PIECE.isPresent()) {
            return ModStructures.CLIFFSIDE_AUREATE_MONASTERY_PIECE.get();
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "cliffside_aureate_monastery_piece");
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(id).orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SouthIsUpslope", this.southIsUpslope);
        tag.putBoolean("SpawnedResidentOvis", this.spawnedResidentOvis);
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

    public boolean isSouthUpslope() {
        return this.southIsUpslope;
    }

    public BlockPos getScriptoriumChestPos() {
        return toWorld(-11, 3, -2);
    }

    public BlockPos getApothecaryChestPos() {
        return toWorld(10, 3, -3);
    }

    public BlockPos getSanctuaryChestPos() {
        return toWorld(3, 6, -11);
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
        clearMonasteryAirEnvelope(level, chunkBox);
        buildSteppedRetainingFoundationsAndCourtyard(level, chunkBox);
        buildCantileveredTimberCliffWalkways(level, chunkBox);
        buildLushCloisterGardenBeds(level, chunkBox);
        buildThreeSteppedAbbeyWingsAndRoofs(level, chunkBox);
        furnishAbbeyInteriorsLanternsChestsAndOvis(level, chunkBox, random);
    }

    private void clearMonasteryAirEnvelope(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int lx = -16; lx <= 15; lx++) {
            for (int lz = -14; lz <= 13; lz++) {
                int startDy;
                if (lx >= -7 && lx <= 6 && lz <= -6) {
                    // Upper Rear Sanctuary Chapel zone nestled into the higher crag slope
                    startDy = 5;
                } else if (lx >= -13 && lx <= 12 && lz >= -9 && lz <= 4) {
                    // Mid Cloister Terrace, West Hall, Central Crossing & East Apothecary Gables
                    startDy = 2;
                } else if (lx >= -13 && lx <= 11 && lz >= 5 && lz <= 13) {
                    // Lower Cloister Terrace & front crag trail approach
                    startDy = (lz <= 11) ? 1 : -1;
                } else if (lx <= -13 && lz >= -3 && lz <= 10) {
                    // West Cantilevered Cliff Balcony deck & air clearance
                    startDy = (lz >= 8) ? 1 : 2;
                } else if (lx >= 12 && lz >= 1 && lz <= 11) {
                    // East Cantilevered Cliff Balcony deck & air clearance
                    startDy = 2;
                } else {
                    continue;
                }
                for (int dy = startDy; dy <= 18; dy++) {
                    setRel(level, chunkBox, lx, dy, lz, air);
                }
            }
        }
    }

    private void buildSteppedRetainingFoundationsAndCourtyard(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegisPlated = Biome27FeatureHelper.aegisPlatedStone();
        BlockState springStone = Biome27FeatureHelper.vitaeSpringStone();
        // Concealed subfloor guard block recognized by Biome27FeatureHelper.isProtectedStructureBlock()
        // so wild Silver-Pines, boulders, and outcrops never pierce the monastery floors or planters
        BlockState guardSubfloor = Blocks.POLISHED_DIORITE.defaultBlockState();
        BlockState paleSlabBottom = paleSlab(SlabType.BOTTOM);
        BlockState stairNorth = paleStair(Direction.NORTH, Half.BOTTOM);

        // 1. Deep Stepped Retaining Masonry Mass (dy = -10..0) + Downward Pilings below dy = -10
        for (int lx = -13; lx <= 12; lx++) {
            for (int lz = -13; lz <= 12; lz++) {
                boolean inUpperChapel = (lx >= -6 && lx <= 5 && lz >= -13 && lz <= -6);
                boolean inWestHall = (lx >= -12 && lx <= -3 && lz >= -8 && lz <= -1);
                boolean inCrossingAndEast = (lx >= -2 && lx <= 11 && lz >= -8 && lz <= 5);
                boolean inMidTerrace = (lx >= -12 && lx <= 10 && lz >= -1 && lz <= 3);
                boolean inLowerTerrace = (lx >= -12 && lx <= 10 && lz >= 4 && lz <= 11);
                boolean inBatteredFooting = (lx >= -13 && lx <= 11 && lz >= -9 && lz <= 12)
                        && !(lx == -13 && lz == 12) && !(lx == 11 && lz == 12);

                if (!inUpperChapel && !inWestHall && !inCrossingAndEast && !inMidTerrace && !inLowerTerrace && !inBatteredFooting) {
                    continue;
                }

                // Extend solid retaining pilings below dy = -10 down into natural crag stone so zero corners ever float
                fillRetainingSupportDown(level, chunkBox, lx, -11, lz, aureate, calcite, aegisPlated);

                boolean coreFootprint = inUpperChapel || inWestHall || inCrossingAndEast || inMidTerrace || inLowerTerrace;
                int maxRetainDy;
                if (inUpperChapel) {
                    maxRetainDy = 4;
                } else if (inWestHall || inCrossingAndEast || inMidTerrace) {
                    maxRetainDy = 1;
                } else if (inLowerTerrace) {
                    maxRetainDy = -1;
                } else {
                    // Outer battered stone plinth shelf (dy = -10..-5) buttressing the cliffside retaining wall
                    maxRetainDy = -5;
                }

                for (int dy = -10; dy <= maxRetainDy; dy++) {
                    if (!coreFootprint && dy > -5) {
                        continue;
                    }
                    // Place concealed Biome27FeatureHelper guard subfloor directly beneath each walkable terrace/floor
                    if ((inLowerTerrace && dy == -1)
                            || ((inMidTerrace || inWestHall || inCrossingAndEast) && !inUpperChapel && dy == 1)
                            || (inUpperChapel && dy == 4)) {
                        boolean isOuterRetainingFace = (lx == -12 || lx == 10 || lx == 11 || lz == 11 || lz == -13);
                        if (!isOuterRetainingFace) {
                            setRel(level, chunkBox, lx, dy, lz, guardSubfloor);
                            continue;
                        }
                    }

                    BlockState wallState;
                    if (dy <= -7) {
                        wallState = (((lx + dy + lz) & 1) == 0) ? aegisPlated : aureate;
                    } else if (dy == -5 && !coreFootprint) {
                        wallState = aegisPlated;
                    } else if (dy == -4 || dy == -1 || dy == 2) {
                        wallState = (((lx + lz) % 3) == 0) ? calcite : aureate;
                    } else if (((lx * 3 + dy + lz * 5) & 3) == 0) {
                        wallState = aegisPlated;
                    } else {
                        wallState = (((lx + dy + lz) & 1) == 0) ? aureate : calcite;
                    }
                    setRel(level, chunkBox, lx, dy, lz, wallState);
                }
            }
        }

        // 2. Lower Cloister Courtyard Floor (lx = -12..+10, lz = 4..11, dy = 0)
        for (int lx = -12; lx <= 10; lx++) {
            for (int lz = 4; lz <= 11; lz++) {
                boolean border = (lx == -12 || lx == 10 || lz == 11);
                boolean centralWalk = (lx >= -2 && lx <= 1);
                BlockState tile;
                if (border) {
                    tile = aureate;
                } else if (centralWalk) {
                    tile = (lx == -1 || lx == 0) ? aureate : aegisPlated;
                } else if (((lx + lz) & 1) == 0) {
                    tile = calcite;
                } else {
                    tile = springStone;
                }
                setRel(level, chunkBox, lx, 0, lz, tile);
            }
        }

        // 3. Mid Cloister Courtyard & Abbey Plinth Floor (lx = -12..+11, lz = -8..+3, dy = 2; East Gable to lz = +5)
        for (int lx = -12; lx <= 11; lx++) {
            for (int lz = -8; lz <= 5; lz++) {
                if (lx >= -6 && lx <= 5 && lz <= -6) {
                    continue; // Upper Rear Sanctuary Chapel rises above at dy = 5
                }
                boolean validMid = (lx >= -12 && lx <= -3 && lz >= -8 && lz <= -1)
                        || (lx >= -2 && lx <= 3 && lz >= -7 && lz <= 3)
                        || (lx >= 4 && lx <= 11 && lz >= -7 && lz <= 5)
                        || (lx >= -12 && lx <= 3 && lz >= -1 && lz <= 3);
                if (!validMid) {
                    continue;
                }
                boolean isPlinthRim = (lx == -12 || lx == 11 || lz == 3 || (lx >= 4 && lz == 5));
                BlockState floorBlock;
                if (isPlinthRim) {
                    floorBlock = (((lx + lz) & 1) == 0) ? aegisPlated : aureate;
                } else if (lx >= -2 && lx <= 1 && lz >= -3 && lz <= 2) {
                    floorBlock = (lx == -1 || lx == 0) ? aureate : aegisPlated;
                } else {
                    floorBlock = (((lx + lz) & 1) == 0) ? aureate : calcite;
                }
                setRel(level, chunkBox, lx, 2, lz, floorBlock);
            }
        }

        // 4. Central Courtyard Terrace Steps (lx = -2..+1, climbing smoothly from Lower dy = 0 to Mid dy = 2)
        for (int lx = -2; lx <= 1; lx++) {
            if (lx == -2 || lx == 1) {
                // Flanking Aureate Calcite cheek curbs
                setRel(level, chunkBox, lx, 1, 4, aureate);
                setRel(level, chunkBox, lx, 2, 4, paleSlabBottom);
                setRel(level, chunkBox, lx, 2, 3, aureate);
                setRel(level, chunkBox, lx, 3, 3, paleSlabBottom);
            } else {
                // Smooth walkable steps: lz = 4 at dy = 1 (+1 -> +2), lz = 3 at dy = 2 (+2 -> +3, flush with Mid dy = 2!)
                setRel(level, chunkBox, lx, 0, 4, aureate);
                setRel(level, chunkBox, lx, 1, 4, stairNorth);
                setRel(level, chunkBox, lx, 1, 3, aureate);
                setRel(level, chunkBox, lx, 2, 3, stairNorth);
            }
        }

        // 5. Front Crag Trail Entrance Steps (lx = -1..0, lz = 12..13, descending downslope from Lower Terrace dy = 0)
        for (int step = 0; step <= 1; step++) {
            int lz = 12 + step;
            int stairDy = -step; // dy = 0 at lz = 12, dy = -1 at lz = 13
            for (int lx = -2; lx <= 1; lx++) {
                fillRetainingSupportDown(level, chunkBox, lx, stairDy - 1, lz, aureate, calcite, aegisPlated);
                if (lx == -2 || lx == 1) {
                    setRel(level, chunkBox, lx, stairDy, lz, aureate);
                    setRel(level, chunkBox, lx, stairDy + 1, lz, paleSlabBottom);
                } else {
                    setRel(level, chunkBox, lx, stairDy, lz, stairNorth);
                    for (int cy = stairDy + 1; cy <= 5; cy++) {
                        setRel(level, chunkBox, lx, cy, lz, air);
                    }
                }
            }
        }

        // 6. Crenelated / Notched Low Aureate Calcite Courtyard Parapet Walls (matching exact Option C render!)
        // Front parapet along lz = 11 (lx = -12..+10), leaving central trail entrance open at lx = -1..0
        for (int lx = -12; lx <= 10; lx++) {
            if (lx == -1 || lx == 0) {
                continue;
            }
            setRel(level, chunkBox, lx, 1, 11, (Math.abs(lx) % 3 == 0) ? aureate : calcite);
            if (lx == -12 || lx == -2 || lx == 1 || lx == 10 || Math.floorMod(lx, 3) == 0) {
                setRel(level, chunkBox, lx, 2, 11, paleSlabBottom);
            }
        }
        // West lower parapet along lx = -12 (lz = 4..10), leaving balcony gateway open at lz = 7..8
        for (int lz = 4; lz <= 10; lz++) {
            if (lz == 7 || lz == 8) {
                continue;
            }
            setRel(level, chunkBox, -12, 1, lz, ((lz & 1) == 0) ? aureate : calcite);
            if (lz == 4 || lz == 6 || lz == 9 || lz == 10) {
                setRel(level, chunkBox, -12, 2, lz, paleSlabBottom);
            }
        }
        // West mid-terrace parapet along lx = -12 (lz = 0..3)
        for (int lz = 0; lz <= 3; lz++) {
            setRel(level, chunkBox, -12, 3, lz, ((lz & 1) == 0) ? aureate : calcite);
            if (lz == 0 || lz == 3) {
                setRel(level, chunkBox, -12, 4, lz, paleSlabBottom);
            }
        }
        // East lower parapet along lx = +10 (lz = 6..10), leaving East balcony stair open at lz = 8..9
        for (int lz = 6; lz <= 10; lz++) {
            if (lz == 8 || lz == 9) {
                continue;
            }
            setRel(level, chunkBox, 10, 1, lz, ((lz & 1) == 0) ? aureate : calcite);
            if (lz == 6 || lz == 10) {
                setRel(level, chunkBox, 10, 2, lz, paleSlabBottom);
            }
        }
    }

    private void buildCantileveredTimberCliffWalkways(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState silverPlanks = silverPinePlanks();
        BlockState sprucePlanks = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState spruceSlabTop = spruceSlab(SlabType.TOP);
        BlockState logY = Biome27FeatureHelper.silverPineLogVertical();
        BlockState beamX = spruceLog(Direction.Axis.X);
        BlockState beamZ = spruceLog(Direction.Axis.Z);
        BlockState braceWest = spruceStair(Direction.EAST, Half.TOP); // Diagonal knee-brace stepping UP & WEST
        BlockState braceEast = spruceStair(Direction.WEST, Half.TOP); // Diagonal knee-brace stepping UP & EAST
        BlockState stepNorth = silverPineStair(Direction.NORTH, Half.BOTTOM);
        BlockState stepWest = silverPineStair(Direction.WEST, Half.BOTTOM);
        BlockState hangingLantern = Biome27FeatureHelper.luminousCragLantern(true);
        BlockState fencePost = spruceFence(false, false, false, false);

        // =========================================================================
        // A. WEST CANTILEVERED CLIFF WALKWAY / BALCONY (lx = -16..-13, lz = -3..+10)
        // =========================================================================
        for (int lx = -16; lx <= -13; lx++) {
            for (int lz = -3; lz <= 10; lz++) {
                int deckDy = (lz <= 6) ? 2 : 1;
                boolean isRim = (lx == -16 || lz == -3 || lz == 10);
                if (lz == 7 && lx >= -15 && lx <= -14) {
                    // Smooth step connecting upper balcony (dy = 2) to lower south overlook (dy = 1)
                    setRel(level, chunkBox, lx, 1, 7, sprucePlanks);
                    setRel(level, chunkBox, lx, 2, 7, stepNorth);
                } else {
                    setRel(level, chunkBox, lx, deckDy, lz, isRim ? sprucePlanks : silverPlanks);
                }
            }
        }
        // Connect Lower Cloister Terrace (lx = -12, dy = 0) up 1 step onto South end of West Balcony (dy = 1) at lz = 7..8
        setRel(level, chunkBox, -12, 0, 7, Biome27FeatureHelper.aureateCalcite());
        setRel(level, chunkBox, -12, 0, 8, Biome27FeatureHelper.aureateCalcite());
        setRel(level, chunkBox, -12, 1, 7, stepWest);
        setRel(level, chunkBox, -12, 1, 8, stepWest);

        // Outer fascia trim & longitudinal girder under West Balcony rim
        for (int lz = -3; lz <= 10; lz++) {
            int girderDy = (lz <= 6) ? 1 : 0;
            if (lz != -1 && lz != 4 && lz != 9) {
                setRel(level, chunkBox, -15, girderDy, lz, beamZ);
            }
        }

        // Connected Spruce Fence Railings around West Balcony perimeter
        for (int lz = -3; lz <= 10; lz++) {
            int railDy = (lz <= 6) ? 3 : 2;
            boolean connN = (lz > -3) && (lz != 7);
            boolean connS = (lz < 10) && (lz != 6);
            boolean connE = (lz == -3 || lz == 10);
            setRelNoShapeUpdate(level, chunkBox, -16, railDy, lz, spruceFence(connN, connS, false, connE));
            if (lz == 6) {
                // Step-down transition post at lz = 6..7
                setRelNoShapeUpdate(level, chunkBox, -16, 2, 7, spruceFence(true, true, false, false));
            }
        }
        for (int lx = -15; lx <= -13; lx++) {
            boolean connW = true;
            boolean connE = true; // Connects cleanly to -12 wall at lx = -13
            setRelNoShapeUpdate(level, chunkBox, lx, 3, -3, spruceFence(false, false, connW, connE));
            setRelNoShapeUpdate(level, chunkBox, lx, 2, 10, spruceFence(false, false, connW, connE));
        }

        // Three Protruding Timber Cantilever Beams, Angled Knee-Brace Supports & Hanging Luminous Crag Lanterns!
        int[] westBents = {-1, 4, 9};
        for (int bentZ : westBents) {
            int beamDy = (bentZ <= 6) ? 1 : 0;
            // Protruding horizontal timber cantilever beam (lx = -16..-13) directly beneath deck
            for (int lx = -16; lx <= -13; lx++) {
                setRel(level, chunkBox, lx, beamDy, bentZ, beamX);
            }
            // Hanging Luminous Crag Lantern suspended beneath the outer protruding beam tip (lx = -16)
            setRelAndTick(level, chunkBox, -16, beamDy - 1, bentZ, hangingLantern, 40);

            // Vertical wall timber pilaster against the retaining wall (lx = -13, dy = beamDy - 5 .. beamDy - 1)
            for (int supDy = beamDy - 5; supDy <= beamDy - 1; supDy++) {
                setRel(level, chunkBox, -13, supDy, bentZ, logY);
            }
            // Angled 45-degree timber knee-brace stepping UP & OUT from retaining wall to outer girder!
            setRel(level, chunkBox, -13, beamDy - 3, bentZ, braceWest);
            setRel(level, chunkBox, -14, beamDy - 2, bentZ, braceWest);
            setRel(level, chunkBox, -15, beamDy - 1, bentZ, braceWest);
            setRelNoShapeUpdate(level, chunkBox, -15, beamDy - 2, bentZ, fencePost);
        }

        // =========================================================================
        // B. EAST CANTILEVERED CLIFF WALKWAY / BALCONY (lx = +12..+15, lz = +1..+11)
        // =========================================================================
        for (int lx = 12; lx <= 15; lx++) {
            for (int lz = 1; lz <= 11; lz++) {
                boolean isRim = (lx == 15 || lz == 1 || lz == 11);
                setRel(level, chunkBox, lx, 2, lz, isRim ? sprucePlanks : silverPlanks);
                if (lx == 14 && lz != 2 && lz != 6 && lz != 10) {
                    setRel(level, chunkBox, 14, 1, lz, spruceSlabTop);
                }
            }
        }
        // Connect Lower Cloister Terrace (lx = +9..+10, dy = 0) up 2 steps onto East Balcony (dy = 2) at lz = 8..9
        BlockState stepEast = silverPineStair(Direction.EAST, Half.BOTTOM);
        for (int lz = 8; lz <= 9; lz++) {
            setRel(level, chunkBox, 10, 0, lz, Biome27FeatureHelper.aureateCalcite());
            setRel(level, chunkBox, 10, 1, lz, stepEast);
            setRel(level, chunkBox, 11, 1, lz, sprucePlanks);
            setRel(level, chunkBox, 11, 2, lz, stepEast);
        }

        // Connected Spruce Fence Railings around East Balcony perimeter (dy = 3)
        for (int lz = 1; lz <= 11; lz++) {
            boolean connN = (lz > 1);
            boolean connS = (lz < 11);
            boolean connW = (lz == 1 || lz == 11);
            setRelNoShapeUpdate(level, chunkBox, 15, 3, lz, spruceFence(connN, connS, connW, false));
        }
        for (int lx = 12; lx <= 14; lx++) {
            setRelNoShapeUpdate(level, chunkBox, lx, 3, 1, spruceFence(false, false, true, true));
            setRelNoShapeUpdate(level, chunkBox, lx, 3, 11, spruceFence(false, false, true, true));
        }
        // Inner guard rail along lx = 12 south of the East Apothecary wall (lz = 6..7 and lz = 10)
        setRelNoShapeUpdate(level, chunkBox, 12, 3, 6, spruceFence(true, true, false, false));
        setRelNoShapeUpdate(level, chunkBox, 12, 3, 7, spruceFence(true, false, false, false));
        setRelNoShapeUpdate(level, chunkBox, 12, 3, 10, spruceFence(false, true, false, false));

        // Three East Cantilever Timber Bents, Angled Knee-Braces & Hanging Luminous Crag Lanterns
        int[] eastBents = {2, 6, 10};
        for (int bentZ : eastBents) {
            for (int lx = 12; lx <= 15; lx++) {
                setRel(level, chunkBox, lx, 1, bentZ, beamX);
            }
            if (bentZ == 2 || bentZ == 10) {
                setRelAndTick(level, chunkBox, 15, 0, bentZ, hangingLantern, 40);
            }
            for (int supDy = -4; supDy <= 0; supDy++) {
                setRel(level, chunkBox, 11, supDy, bentZ, logY);
            }
            setRel(level, chunkBox, 12, -2, bentZ, braceEast);
            setRel(level, chunkBox, 13, -1, bentZ, braceEast);
            setRel(level, chunkBox, 14, 0, bentZ, braceEast);
            setRelNoShapeUpdate(level, chunkBox, 14, -1, bentZ, fencePost);
        }
    }

    private void buildLushCloisterGardenBeds(WorldGenLevel level, BoundingBox chunkBox) {
        // 4 Lush Garden Planter Beds (2 on Lower Cloister dy = 0, 2 on Mid Cloister dy = 2)
        // Bed #1: SW Lower Cloister Planter (lx = -10..-4, lz = 5..9, soil dy = 0)
        plantMonasteryGardenBed(level, chunkBox, -10, -4, 5, 9, 0);
        // Bed #2: SE Lower Cloister Planter (lx = 3..8, lz = 5..9, soil dy = 0)
        plantMonasteryGardenBed(level, chunkBox, 3, 8, 5, 9, 0);
        // Bed #3: NW Mid-Cloister Planter (lx = -11..-8, lz = 0..2, soil dy = 2 — leaves lx = -7..-6 portal path clear!)
        plantMonasteryGardenBed(level, chunkBox, -11, -8, 0, 2, 2);
        // Bed #4: NE Mid-Cloister Planter (lx = 1..3, lz = 0..2, soil dy = 2 — leaves lx = -1..0 central avenue clear!)
        plantMonasteryGardenBed(level, chunkBox, 1, 3, 0, 2, 2);
    }

    private void plantMonasteryGardenBed(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int minLx,
            int maxLx,
            int minLz,
            int maxLz,
            int soilDy
    ) {
        BlockState guardSubfloor = Blocks.POLISHED_DIORITE.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState mossBlock = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        BlockState shortAegisRose = Biome27FeatureHelper.aegisRose();
        BlockState shortVitaeOrchid = Biome27FeatureHelper.vitaeOrchid();
        Block tallAegisRose = Biome27FeatureHelper.tallAegisRoseBlock();
        Block tallVitaeOrchid = Biome27FeatureHelper.tallVitaeOrchidBlock();

        for (int lx = minLx; lx <= maxLx; lx++) {
            for (int lz = minLz; lz <= maxLz; lz++) {
                // Ensure Biome27FeatureHelper guard block directly underneath soil so wild crag trees never root here
                setRel(level, chunkBox, lx, soilDy - 1, lz, guardSubfloor);
                BlockState soil = (((lx + lz) & 1) == 0) ? grassBlock : mossBlock;
                setRel(level, chunkBox, lx, soilDy, lz, soil);
                setRel(level, chunkBox, lx, soilDy + 1, lz, air);
                setRel(level, chunkBox, lx, soilDy + 2, lz, air);

                int pattern = Math.floorMod(lx * 5 + lz * 3, 6);
                if (pattern == 0) {
                    placeDoubleBloom(level, chunkBox, lx, soilDy + 1, lz, tallAegisRose);
                } else if (pattern == 3) {
                    placeDoubleBloom(level, chunkBox, lx, soilDy + 1, lz, tallVitaeOrchid);
                } else if (pattern == 1 || pattern == 4) {
                    setRelNoShapeUpdate(level, chunkBox, lx, soilDy + 1, lz, shortAegisRose);
                } else {
                    setRelNoShapeUpdate(level, chunkBox, lx, soilDy + 1, lz, shortVitaeOrchid);
                }
            }
        }
    }

    private void buildThreeSteppedAbbeyWingsAndRoofs(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegisPlated = Biome27FeatureHelper.aegisPlatedStone();
        BlockState goldAegisCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState silverPlanks = silverPinePlanks();
        BlockState guardSubfloor = Blocks.POLISHED_DIORITE.defaultBlockState();

        BlockState logY = Biome27FeatureHelper.silverPineLogVertical();
        BlockState logX = Biome27FeatureHelper.silverPineLogHorizontal(Direction.Axis.X);
        BlockState logZ = Biome27FeatureHelper.silverPineLogHorizontal(Direction.Axis.Z);
        BlockState beamX = Biome27FeatureHelper.strippedSilverPineLogHorizontal(Direction.Axis.X);
        BlockState beamZ = Biome27FeatureHelper.strippedSilverPineLogHorizontal(Direction.Axis.Z);

        BlockState spruceSlabBottom = spruceSlab(SlabType.BOTTOM);
        BlockState rafterSlabTop = silverPineSlab(SlabType.TOP);

        // =========================================================================
        // 1. WING 1 — WEST HALL (Scriptorium & Cloister Hall: lx = -12..-3, lz = -8..-1, floor dy = 2)
        // =========================================================================
        for (int lx = -11; lx <= -4; lx++) {
            for (int lz = -7; lz <= -2; lz++) {
                setRel(level, chunkBox, lx, 2, lz,
                        (lx == -11 || lx == -4 || lz == -7 || lz == -2) ? aureate : silverPlanks);
                for (int dy = 3; dy <= 6; dy++) {
                    setRel(level, chunkBox, lx, dy, lz, air);
                }
            }
        }
        // West Hall Masonry Walls & Silver-Pine Timber Framing (dy = 3..6)
        for (int lx = -12; lx <= -3; lx++) {
            for (int lz = -8; lz <= -1; lz++) {
                boolean isXWall = (lx == -12 || lx == -3);
                boolean isZWall = (lz == -8 || lz == -1);
                if (!isXWall && !isZWall) {
                    continue;
                }
                boolean isTimberPost = (isXWall && isZWall) || ((lx == -8 || lx == -5) && isZWall);
                for (int dy = 3; dy <= 6; dy++) {
                    // Doorways:
                    // - Cloister courtyard double portal at lx = -7..-6, lz = -1, dy = 3..5
                    // - West Cantilevered Balcony doorway at lx = -12, lz = -4..-3, dy = 3..4
                    // - Central Crossing interior archway at lx = -3, lz = -3..-2, dy = 3..5
                    if ((lz == -1 && (lx == -7 || lx == -6) && dy <= 5)
                            || (lx == -12 && (lz == -4 || lz == -3) && dy <= 4)
                            || (lx == -3 && (lz == -3 || lz == -2) && dy <= 5)) {
                        setRel(level, chunkBox, lx, dy, lz, air);
                        continue;
                    }
                    if (dy == 6) {
                        setRel(level, chunkBox, lx, 6, lz, isXWall ? logZ : logX);
                    } else if (isTimberPost) {
                        setRel(level, chunkBox, lx, dy, lz, logY);
                    } else if (dy == 4 && ((lz == -1 && (lx == -10 || lx == -4))
                            || (lz == -8 && (lx == -10 || lx == -5)))) {
                        // Tall abbey lancet windows framed with Spruce Fence mullions
                        setRelNoShapeUpdate(level, chunkBox, lx, 4, lz, spruceFence(false, false, true, true));
                        setRelNoShapeUpdate(level, chunkBox, lx, 5, lz, spruceFence(false, false, true, true));
                    } else if (!(dy == 5 && ((lz == -1 && (lx == -10 || lx == -4))
                            || (lz == -8 && (lx == -10 || lx == -5))))) {
                        BlockState masonry = (dy == 3 && ((lx + lz) & 1) == 0) ? aegisPlated
                                : ((((lx + dy + lz) & 1) == 0) ? aureate : calcite);
                        setRel(level, chunkBox, lx, dy, lz, masonry);
                    }
                }
            }
        }
        // West Hall Gable End Triangles at lx = -12 and lx = -3 (dy = 7..9)
        for (int step = 1; step <= 3; step++) {
            int gy = 6 + step;
            int zMin = -8 + step;
            int zMax = -1 - step;
            for (int gx : new int[]{-12, -3}) {
                for (int gz = zMin; gz <= zMax; gz++) {
                    if (gx == -12 && step == 2 && (gz == -5 || gz == -4)) {
                        setRel(level, chunkBox, gx, gy, gz, goldAegisCrystal);
                    } else if (gz == zMin || gz == zMax) {
                        setRel(level, chunkBox, gx, gy, gz, logZ);
                    } else {
                        setRel(level, chunkBox, gx, gy, gz, (((gx + gy + gz) & 1) == 0) ? aureate : calcite);
                    }
                }
            }
        }
        // West Hall Steep Pitched Roof (lx = -13..-2, lz = -9..0, dy = 6..11)
        // Aegis-Plated Stone & dark slate stairs trimmed along gable edges & eaves with Spruce Stairs!
        for (int s = 0; s <= 4; s++) {
            int ry = 6 + s;
            int lzNorth = -9 + s;
            int lzSouth = -s;
            for (int lx = -13; lx <= -2; lx++) {
                boolean gableTrim = (lx == -13 || lx == -2 || s == 0);
                if (gableTrim) {
                    setRel(level, chunkBox, lx, ry, lzNorth, spruceStair(Direction.SOUTH, Half.BOTTOM));
                    setRel(level, chunkBox, lx, ry, lzSouth, spruceStair(Direction.NORTH, Half.BOTTOM));
                    if ((lx == -13 || lx == -2) && s < 4) {
                        setRel(level, chunkBox, lx, ry, lzNorth + 1, spruceStair(Direction.NORTH, Half.TOP));
                        setRel(level, chunkBox, lx, ry, lzSouth - 1, spruceStair(Direction.SOUTH, Half.TOP));
                    }
                } else {
                    // Vaulted timber rafter liner directly underneath protects Aegis-Plated Stone from wild tree spawns
                    setRel(level, chunkBox, lx, ry - 1, lzNorth, (s == 4) ? beamX : rafterSlabTop);
                    setRel(level, chunkBox, lx, ry - 1, lzSouth, (s == 4) ? beamX : rafterSlabTop);
                    BlockState northRoof = ((s & 1) == 1)
                            ? aegisPlated
                            : slateStair(Direction.SOUTH, Half.BOTTOM);
                    BlockState southRoof = ((s & 1) == 1)
                            ? aegisPlated
                            : slateStair(Direction.NORTH, Half.BOTTOM);
                    setRel(level, chunkBox, lx, ry, lzNorth, northRoof);
                    setRel(level, chunkBox, lx, ry, lzSouth, southRoof);
                }
            }
        }
        // Timber ridge crest along lz = -5..-4 at dy = 11
        for (int lx = -13; lx <= -2; lx++) {
            setRel(level, chunkBox, lx, 11, -5, spruceSlabBottom);
            setRel(level, chunkBox, lx, 11, -4, spruceSlabBottom);
        }

        // =========================================================================
        // 2. CENTRAL CROSSING FOYER & INTERNAL GRAND STAIRCASE (lx = -2..+3, lz = -6..-1)
        // =========================================================================
        for (int lx = -2; lx <= 3; lx++) {
            for (int lz = -6; lz <= -1; lz++) {
                for (int dy = 3; dy <= 9; dy++) {
                    setRel(level, chunkBox, lx, dy, lz, air);
                }
            }
        }
        // Crossing front facade at lz = -1 (lx = -2..+3, dy = 3..7) with wide open Cloister Portal at lx = -1..0
        for (int lx = -2; lx <= 3; lx++) {
            for (int dy = 3; dy <= 7; dy++) {
                if ((lx == -1 || lx == 0) && dy <= 5) {
                    setRel(level, chunkBox, lx, dy, -1, air);
                } else if (lx == -2 || lx == 1 || lx == 3) {
                    setRel(level, chunkBox, lx, dy, -1, logY);
                } else if (dy == 6) {
                    setRel(level, chunkBox, lx, dy, -1, goldAegisCrystal);
                } else {
                    setRel(level, chunkBox, lx, dy, -1, aureate);
                }
            }
        }
        // Internal 2-to-3-wide Grand Abbey Staircase climbing smoothly from Foyer (dy = 2) to Sanctuary Nave (dy = 5)
        // lz = -4: stair at dy = 3 (+3 -> +4); lz = -5: stair at dy = 4 (+4 -> +5); lz = -6: stair at dy = 5 (+5 -> +6)!
        BlockState grandStairNorth = paleStair(Direction.NORTH, Half.BOTTOM);
        for (int step = 0; step < 3; step++) {
            int lz = -4 - step;
            int stairDy = 3 + step;
            for (int lx = -2; lx <= 1; lx++) {
                for (int supY = 2; supY < stairDy; supY++) {
                    setRel(level, chunkBox, lx, supY, lz, (supY == stairDy - 1) ? guardSubfloor : aureate);
                }
                if (lx == -2 || lx == 1) {
                    setRel(level, chunkBox, lx, stairDy, lz, aureate);
                } else {
                    setRel(level, chunkBox, lx, stairDy, lz, grandStairNorth);
                }
            }
        }
        // Crossing pitched link roof (lx = -2..+3, lz = -6..0, dy = 8..10)
        for (int lx = -2; lx <= 3; lx++) {
            setRel(level, chunkBox, lx, 7, 0, spruceStair(Direction.NORTH, Half.BOTTOM));
            setRel(level, chunkBox, lx, 7, -1, rafterSlabTop);
            setRel(level, chunkBox, lx, 8, -1, aegisPlated);
            for (int lz = -5; lz <= -2; lz++) {
                setRel(level, chunkBox, lx, 8, lz, beamX);
                setRel(level, chunkBox, lx, 9, lz, ((lz & 1) == 0) ? aegisPlated : slateSlab(SlabType.BOTTOM));
            }
        }

        // =========================================================================
        // 3. WING 2 — EAST APOTHECARY GABLES (lx = +4..+11, lz = -7..+5, floor dy = 2)
        // =========================================================================
        for (int lx = 5; lx <= 10; lx++) {
            for (int lz = -6; lz <= 4; lz++) {
                setRel(level, chunkBox, lx, 2, lz,
                        (lx == 5 || lx == 10 || lz == -6 || lz == 4) ? aureate : silverPlanks);
                for (int dy = 3; dy <= 6; dy++) {
                    setRel(level, chunkBox, lx, dy, lz, air);
                }
            }
        }
        // East Apothecary Walls & Silver-Pine Timber Framing (lx = +4..+11, lz = -7..+5, dy = 3..6)
        for (int lx = 4; lx <= 11; lx++) {
            for (int lz = -7; lz <= 5; lz++) {
                boolean isXWall = (lx == 4 || lx == 11);
                boolean isZWall = (lz == -7 || lz == 5);
                if (!isXWall && !isZWall) {
                    continue;
                }
                boolean isTimberPost = (isXWall && isZWall) || (isXWall && (lz == -3 || lz == 1));
                for (int dy = 3; dy <= 6; dy++) {
                    // Doorways:
                    // - Crossing interior archway at lx = 4, lz = -3..-2, dy = 3..5
                    // - South Cloister Garden doorway at lx = 7..8, lz = 5, dy = 3..4 (matching Option C render!)
                    // - East Cantilevered Balcony doorway at lx = 11, lz = 3, dy = 3..4
                    if ((lx == 4 && (lz == -3 || lz == -2) && dy <= 5)
                            || (lz == 5 && (lx == 7 || lx == 8) && dy <= 4)
                            || (lx == 11 && lz == 3 && dy <= 4)) {
                        setRel(level, chunkBox, lx, dy, lz, air);
                        continue;
                    }
                    if (dy == 6) {
                        setRel(level, chunkBox, lx, 6, lz, isXWall ? logZ : logX);
                    } else if (isTimberPost) {
                        setRel(level, chunkBox, lx, dy, lz, logY);
                    } else if ((dy == 4 || dy == 5) && ((lx == 11 && (lz == -5 || lz == -1))
                            || (lx == 4 && lz == 2))) {
                        setRelNoShapeUpdate(level, chunkBox, lx, dy, lz, spruceFence(true, true, false, false));
                    } else {
                        BlockState masonry = (dy == 3 && ((lx + lz) & 1) == 0) ? aegisPlated
                                : ((((lx + dy + lz) & 1) == 0) ? aureate : calcite);
                        setRel(level, chunkBox, lx, dy, lz, masonry);
                    }
                }
            }
        }
        // Ensure doorway thresholds have warm Silver-Pine Planks underfoot
        setRel(level, chunkBox, 4, 2, -3, silverPlanks);
        setRel(level, chunkBox, 4, 2, -2, silverPlanks);
        setRel(level, chunkBox, 7, 2, 5, aureate);
        setRel(level, chunkBox, 8, 2, 5, aureate);
        setRel(level, chunkBox, 11, 2, 3, silverPlanks);

        // East Apothecary Gable End Triangles on North (lz = -7) & South (lz = +5) faces (dy = 7..9)
        for (int step = 1; step <= 3; step++) {
            int gy = 6 + step;
            int xMin = 4 + step;
            int xMax = 11 - step;
            for (int gz : new int[]{-7, 5}) {
                for (int gx = xMin; gx <= xMax; gx++) {
                    if (gz == 5 && step == 2 && (gx == 7 || gx == 8)) {
                        setRel(level, chunkBox, gx, gy, gz, goldAegisCrystal);
                    } else if (gx == xMin || gx == xMax) {
                        setRel(level, chunkBox, gx, gy, gz, logX);
                    } else {
                        setRel(level, chunkBox, gx, gy, gz, (((gx + gy + gz) & 1) == 0) ? aureate : calcite);
                    }
                }
            }
        }
        // East Apothecary Steep Pitched Roof (lx = +3..+12, lz = -8..+6, dy = 6..11)
        for (int s = 0; s <= 4; s++) {
            int ry = 6 + s;
            int lxWest = 3 + s;
            int lxEast = 12 - s;
            for (int lz = -8; lz <= 6; lz++) {
                boolean insideCrossingFoyer = (s == 0 && lz >= -6 && lz <= -1);
                boolean gableTrim = (lz == -8 || lz == 6 || s == 0);
                if (gableTrim) {
                    if (!insideCrossingFoyer) {
                        setRel(level, chunkBox, lxWest, ry, lz, spruceStair(Direction.EAST, Half.BOTTOM));
                    }
                    setRel(level, chunkBox, lxEast, ry, lz, spruceStair(Direction.WEST, Half.BOTTOM));
                    if ((lz == -8 || lz == 6) && s < 4) {
                        setRel(level, chunkBox, lxWest + 1, ry, lz, spruceStair(Direction.WEST, Half.TOP));
                        setRel(level, chunkBox, lxEast - 1, ry, lz, spruceStair(Direction.EAST, Half.TOP));
                    }
                } else {
                    setRel(level, chunkBox, lxWest, ry - 1, lz, (s == 4) ? beamZ : rafterSlabTop);
                    setRel(level, chunkBox, lxEast, ry - 1, lz, (s == 4) ? beamZ : rafterSlabTop);
                    BlockState westRoof = ((s & 1) == 1)
                            ? aegisPlated
                            : slateStair(Direction.EAST, Half.BOTTOM);
                    BlockState eastRoof = ((s & 1) == 1)
                            ? aegisPlated
                            : slateStair(Direction.WEST, Half.BOTTOM);
                    setRel(level, chunkBox, lxWest, ry, lz, westRoof);
                    setRel(level, chunkBox, lxEast, ry, lz, eastRoof);
                }
            }
        }
        for (int lz = -8; lz <= 6; lz++) {
            setRel(level, chunkBox, 7, 11, lz, spruceSlabBottom);
            setRel(level, chunkBox, 8, 11, lz, spruceSlabBottom);
        }

        // =========================================================================
        // 4. WING 3 — UPPER REAR SANCTUARY CHAPEL (lx = -6..+5, lz = -13..-6, floor dy = 5)
        // =========================================================================
        for (int lx = -6; lx <= 5; lx++) {
            for (int lz = -13; lz <= -6; lz++) {
                if (lz == -6 && (lx == -1 || lx == 0)) {
                    continue; // Preserve top stair at (lx = -1..0, dy = 5, lz = -6)
                }
                setRel(level, chunkBox, lx, 4, lz, guardSubfloor);
                boolean centralAisle = (lx == -1 || lx == 0);
                BlockState naveTile = centralAisle ? aureate
                        : ((((lx + lz) & 1) == 0) ? aegisPlated : calcite);
                setRel(level, chunkBox, lx, 5, lz, naveTile);
            }
        }
        // Clear Sanctuary Chapel interior volume (lx = -5..+4, lz = -12..-7, dy = 6..12)
        for (int lx = -5; lx <= 4; lx++) {
            for (int lz = -12; lz <= -7; lz++) {
                for (int dy = 6; dy <= 12; dy++) {
                    setRel(level, chunkBox, lx, dy, lz, air);
                }
            }
        }
        // Sanctuary Chapel Walls & Silver-Pine Timber Framing (lx = -6..+5, lz = -13..-6, dy = 6..11)
        for (int lx = -6; lx <= 5; lx++) {
            for (int lz = -13; lz <= -6; lz++) {
                boolean isXWall = (lx == -6 || lx == 5);
                boolean isZWall = (lz == -13 || lz == -6);
                if (!isXWall && !isZWall) {
                    continue;
                }
                boolean isTimberPost = (isXWall && isZWall)
                        || (isZWall && (lx == -2 || lx == 1))
                        || (isXWall && lz == -9);
                for (int dy = 6; dy <= 11; dy++) {
                    // Grand Sanctuary Portal opening from internal staircase at lz = -6, lx = -1..0, dy = 6..9
                    if (lz == -6 && (lx == -1 || lx == 0) && dy <= 9) {
                        setRel(level, chunkBox, lx, dy, lz, air);
                        continue;
                    }
                    if (dy == 11) {
                        setRel(level, chunkBox, lx, 11, lz, isXWall ? logZ : logX);
                    } else if (isTimberPost) {
                        setRel(level, chunkBox, lx, dy, lz, logY);
                    } else if (isXWall && (lz == -11 || lz == -8) && (dy == 8 || dy == 9)) {
                        setRelNoShapeUpdate(level, chunkBox, lx, dy, lz, spruceFence(true, true, false, false));
                    } else if (lz == -13 && (lx == -1 || lx == 0) && (dy == 8 || dy == 9 || dy == 10)) {
                        // Luminous Gold-Veined Aegis Crystal altar window in rear sanctuary wall
                        setRel(level, chunkBox, lx, dy, lz, goldAegisCrystal);
                    } else {
                        BlockState masonry = (dy == 6 && ((lx + lz) & 1) == 0) ? aegisPlated
                                : ((((lx + dy + lz) & 1) == 0) ? aureate : calcite);
                        setRel(level, chunkBox, lx, dy, lz, masonry);
                    }
                }
            }
        }
        // Sanctuary Chapel Front (lz = -6) & Rear (lz = -13) Tall Gable Triangles (dy = 12..16)
        for (int step = 1; step <= 5; step++) {
            int gy = 11 + step;
            int xMin = -6 + step;
            int xMax = 5 - step;
            for (int gz : new int[]{-13, -6}) {
                for (int gx = xMin; gx <= xMax; gx++) {
                    if ((step == 2 || step == 3) && (gx == -1 || gx == 0)) {
                        setRel(level, chunkBox, gx, gy, gz, goldAegisCrystal);
                    } else if (gx == xMin || gx == xMax) {
                        setRel(level, chunkBox, gx, gy, gz, logX);
                    } else {
                        setRel(level, chunkBox, gx, gy, gz, (((gx + gy + gz) & 1) == 0) ? aureate : calcite);
                    }
                }
            }
        }
        // Sanctuary Chapel Steep Pitched Roof (lx = -7..+6, lz = -14..-5, dy = 11..18)
        for (int s = 0; s <= 6; s++) {
            int ry = 11 + s;
            int lxWest = -7 + s;
            int lxEast = 6 - s;
            for (int lz = -14; lz <= -5; lz++) {
                boolean gableTrim = (lz == -14 || lz == -5 || s == 0);
                if (gableTrim) {
                    setRel(level, chunkBox, lxWest, ry, lz, spruceStair(Direction.EAST, Half.BOTTOM));
                    setRel(level, chunkBox, lxEast, ry, lz, spruceStair(Direction.WEST, Half.BOTTOM));
                    if ((lz == -14 || lz == -5) && s < 6) {
                        setRel(level, chunkBox, lxWest + 1, ry, lz, spruceStair(Direction.WEST, Half.TOP));
                        setRel(level, chunkBox, lxEast - 1, ry, lz, spruceStair(Direction.EAST, Half.TOP));
                    }
                } else {
                    setRel(level, chunkBox, lxWest, ry - 1, lz, (s == 6) ? beamZ : rafterSlabTop);
                    setRel(level, chunkBox, lxEast, ry - 1, lz, (s == 6) ? beamZ : rafterSlabTop);
                    BlockState westRoof = ((s & 1) == 1)
                            ? aegisPlated
                            : slateStair(Direction.EAST, Half.BOTTOM);
                    BlockState eastRoof = ((s & 1) == 1)
                            ? aegisPlated
                            : slateStair(Direction.WEST, Half.BOTTOM);
                    setRel(level, chunkBox, lxWest, ry, lz, westRoof);
                    setRel(level, chunkBox, lxEast, ry, lz, eastRoof);
                }
            }
        }
        // High Sanctuary Ridge Crest at dy = 18 (lx = -1..0, lz = -14..-5)
        for (int lz = -14; lz <= -5; lz++) {
            setRel(level, chunkBox, -1, 18, lz, spruceSlabBottom);
            setRel(level, chunkBox, 0, 18, lz, spruceSlabBottom);
        }
    }

    private void furnishAbbeyInteriorsLanternsChestsAndOvis(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random
    ) {
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegisPlated = Biome27FeatureHelper.aegisPlatedStone();
        BlockState goldAegisCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState clusterUp = Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP);
        BlockState standingLantern = Biome27FeatureHelper.luminousCragLantern(false);
        BlockState hangingLantern = Biome27FeatureHelper.luminousCragLantern(true);
        BlockState beamX = Biome27FeatureHelper.strippedSilverPineLogHorizontal(Direction.Axis.X);
        BlockState silverPlanks = silverPinePlanks();

        BlockState bookshelf = Blocks.BOOKSHELF.defaultBlockState();
        BlockState brewingStand = Blocks.BREWING_STAND.defaultBlockState();
        BlockState fullCauldron = Blocks.WATER_CAULDRON.defaultBlockState()
                .setValue(LayeredCauldronBlock.LEVEL, 3);
        BlockState lecternSouth = Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.SOUTH);
        BlockState lecternEast = Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.EAST);
        BlockState barrelUp = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
        BlockState barrelWest = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.WEST);
        BlockState pottedVitae = Biome27FeatureHelper.resolveBlock(
                POTTED_VITAE_ORCHID_ID, Blocks.POTTED_DANDELION).defaultBlockState();
        BlockState pottedAegis = Biome27FeatureHelper.resolveBlock(
                POTTED_AEGIS_ROSE_ID, Blocks.POTTED_CORNFLOWER).defaultBlockState();

        // =========================================================================
        // 1. WEST HALL SCRIPTORIUM INTERIOR (floor dy = 2, furnishings dy = 3..7)
        // =========================================================================
        // North wall monastic scriptorium bookshelves (lx = -11..-8, lz = -7, dy = 3..5)
        for (int lx = -11; lx <= -8; lx++) {
            setRel(level, chunkBox, lx, 3, -7, bookshelf);
            setRel(level, chunkBox, lx, 4, -7, bookshelf);
            if (lx == -11 || lx == -8) {
                setRel(level, chunkBox, lx, 5, -7, bookshelf);
            }
        }
        // Scriptorium Lectern, Scholar's Desk & Potted Aegis Rose
        setRel(level, chunkBox, -9, 3, -5, lecternSouth);
        setRel(level, chunkBox, -11, 3, -6, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setRel(level, chunkBox, -6, 3, -7, silverPlanks);
        setRelNoShapeUpdate(level, chunkBox, -6, 4, -7, pottedAegis);
        // Scriptorium Tie-Beam & Warm Hanging Luminous Crag Lanterns
        for (int lx = -11; lx <= -4; lx++) {
            setRel(level, chunkBox, lx, 6, -4, beamX);
        }
        setRelAndTick(level, chunkBox, -9, 5, -4, hangingLantern, 40);
        setRelAndTick(level, chunkBox, -5, 5, -4, hangingLantern, 40);
        // Chest #1: Scriptorium Reliquary Chest (-11, 3, -2) facing EAST
        setRel(level, chunkBox, -11, 3, -1, barrelUp);
        placeMonasteryChest(level, chunkBox, random, -11, 3, -2, Direction.EAST);

        // =========================================================================
        // 2. EAST APOTHECARY GABLES INTERIOR (floor dy = 2, furnishings dy = 3..7)
        // =========================================================================
        // Apothecary Brewing Counter along East wall (lx = 9..10, lz = -2..+1)
        setRel(level, chunkBox, 10, 3, -2, aureate);
        setRel(level, chunkBox, 10, 3, -1, aureate);
        setRel(level, chunkBox, 10, 3, 0, silverPlanks);
        setRel(level, chunkBox, 10, 3, 1, fullCauldron);
        setRelNoShapeUpdate(level, chunkBox, 10, 4, -2, pottedVitae);
        setRel(level, chunkBox, 10, 4, -1, brewingStand);
        setRelAndTick(level, chunkBox, 10, 4, 0, standingLantern, 40);

        // Herb storage casks & apothecary recipe desk on West/North wall
        setRel(level, chunkBox, 5, 3, -6, barrelUp);
        setRel(level, chunkBox, 6, 3, -6, barrelUp);
        setRel(level, chunkBox, 5, 4, -6, barrelWest);
        setRel(level, chunkBox, 5, 3, 0, lecternEast);
        // Apothecary Tie-Beam & Warm Hanging Luminous Crag Lanterns
        for (int lx = 5; lx <= 10; lx++) {
            setRel(level, chunkBox, lx, 6, 0, beamX);
        }
        setRelAndTick(level, chunkBox, 7, 5, 0, hangingLantern, 40);
        // Chest #2: Apothecary Supply Chest (10, 3, -3) facing WEST
        setRel(level, chunkBox, 10, 3, -5, barrelUp);
        placeMonasteryChest(level, chunkBox, random, 10, 3, -3, Direction.WEST);

        // =========================================================================
        // 3. UPPER REAR SANCTUARY CHAPEL INTERIOR (floor dy = 5, dais dy = 6, furnishings dy = 6..12)
        // =========================================================================
        // Raised Sanctuary Dais (lx = -3..+2, lz = -12..-11, dy = 6) + approach step at lz = -10
        BlockState daisStepNorth = paleStair(Direction.NORTH, Half.BOTTOM);
        for (int lx = -3; lx <= 2; lx++) {
            setRel(level, chunkBox, lx, 6, -12, ((lx == -1 || lx == 0) ? goldAegisCrystal : aureate));
            setRel(level, chunkBox, lx, 6, -11, aureate);
            if (lx >= -1 && lx <= 0) {
                setRel(level, chunkBox, lx, 6, -10, daisStepNorth);
            } else {
                setRel(level, chunkBox, lx, 6, -10, paleSlab(SlabType.BOTTOM));
            }
        }
        // Luminous Sanctuary Altar (lx = -1..0, dy = 7, lz = -12) — strictly 0 Cores, 0 Anchors, 0 censers!
        setRel(level, chunkBox, -1, 7, -12, aureate);
        setRel(level, chunkBox, 0, 7, -12, aureate);
        setRelNoShapeUpdate(level, chunkBox, -1, 8, -12, clusterUp);
        setRelAndTick(level, chunkBox, 0, 8, -12, standingLantern, 40);
        setRel(level, chunkBox, -3, 7, -12, aegisPlated);
        setRelAndTick(level, chunkBox, -3, 8, -12, standingLantern, 40);
        setRel(level, chunkBox, 2, 7, -12, aegisPlated);
        setRelAndTick(level, chunkBox, 2, 8, -12, standingLantern, 40);

        // Timber meditation pews & prayer lectern in Sanctuary Nave (dy = 6)
        BlockState pewNorth = silverPineStair(Direction.NORTH, Half.BOTTOM);
        for (int lx : new int[]{-4, -3, 2, 3}) {
            setRel(level, chunkBox, lx, 6, -8, pewNorth);
        }
        setRel(level, chunkBox, -5, 6, -11, bookshelf);
        setRel(level, chunkBox, -5, 7, -11, bookshelf);
        setRel(level, chunkBox, -4, 6, -10, lecternEast);

        // Sanctuary Collar Beam & Hanging Luminous Crag Lanterns
        for (int lx = -5; lx <= 4; lx++) {
            setRel(level, chunkBox, lx, 11, -9, beamX);
        }
        setRelAndTick(level, chunkBox, -2, 10, -9, hangingLantern, 40);
        setRelAndTick(level, chunkBox, 1, 10, -9, hangingLantern, 40);

        // Chest #3: Sanctuary Reliquary Chest (3, 6, -11) facing WEST
        setRel(level, chunkBox, 4, 6, -11, aureate);
        placeMonasteryChest(level, chunkBox, random, 3, 6, -11, Direction.WEST);

        // =========================================================================
        // 4. CLOISTER COURTYARD STANDING LANTERNS & PERSISTENT GILDED AEGIS OVIS
        // =========================================================================
        // Courtyard parapet & terrace pier lanterns matching the warm glow in the Option C render!
        setRel(level, chunkBox, -2, 2, 11, aureate);
        setRelAndTick(level, chunkBox, -2, 3, 11, standingLantern, 40);
        setRel(level, chunkBox, 1, 2, 11, aureate);
        setRelAndTick(level, chunkBox, 1, 3, 11, standingLantern, 40);

        setRel(level, chunkBox, -3, 3, 3, aureate);
        setRelAndTick(level, chunkBox, -3, 4, 3, standingLantern, 40);
        setRel(level, chunkBox, 2, 3, 3, aureate);
        setRelAndTick(level, chunkBox, 2, 4, 3, standingLantern, 40);

        // Spawn 1 persistent Gilded Aegis Ovis (entropica:rime_back_ovis with Variant = 2) in the Cloister!
        spawnResidentGildedAegisOvis(level, chunkBox);
    }

    private void placeDoubleBloom(WorldGenLevel level, BoundingBox chunkBox, int lx, int lowerDy, int lz, Block plant) {
        BlockState base = plant.defaultBlockState();
        if (!base.hasProperty(DoublePlantBlock.HALF)) {
            setRelNoShapeUpdate(level, chunkBox, lx, lowerDy, lz, base);
            return;
        }
        setRelNoShapeUpdate(level, chunkBox, lx, lowerDy, lz, base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
        setRelNoShapeUpdate(level, chunkBox, lx, lowerDy + 1, lz, base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private void placeMonasteryChest(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random,
            int lx,
            int dy,
            int lz,
            Direction localFacing
    ) {
        BlockPos pos = toWorld(lx, dy, lz);
        if (!chunkBox.isInside(pos)) {
            return;
        }
        BlockState chestState = orientState(Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, localFacing)
                .setValue(ChestBlock.WATERLOGGED, false));
        level.setBlock(pos, chestState, Block.UPDATE_CLIENTS);
        RandomizableContainer.setBlockEntityLootTable(
                level, random, pos, ModStructures.CLIFFSIDE_AUREATE_MONASTERY_CHEST_LOOT);
    }

    private void spawnResidentGildedAegisOvis(WorldGenLevel level, BoundingBox chunkBox) {
        if (this.spawnedResidentOvis) {
            return;
        }
        Optional<EntityType<?>> ovisOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(RIME_BACK_OVIS_ID);
        if (ovisOpt.isEmpty()) {
            return;
        }
        BlockPos ovisPos = toWorld(-1, 1, 7);
        if (!chunkBox.isInside(ovisPos)) {
            return;
        }
        this.spawnedResidentOvis = true;
        if (level.getLevel() == null) {
            return;
        }
        Entity entity = ovisOpt.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (entity == null) {
            return;
        }
        entity.setPos(ovisPos.getX() + 0.5D, ovisPos.getY(), ovisPos.getZ() + 0.5D);
        if (entity instanceof RimeBackOvisEntity rimeOvis) {
            rimeOvis.setVariant(2); // 2 = Gilded Aegis Ovis
        }
        if (entity instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
        level.addFreshEntityWithPassengers(entity);
    }

    private void fillRetainingSupportDown(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int lx,
            int startDy,
            int lz,
            BlockState aureate,
            BlockState calcite,
            BlockState aegisPlated
    ) {
        BlockPos topCheck = toWorld(lx, startDy, lz);
        int wx = topCheck.getX();
        int wz = topCheck.getZ();
        if (wx < chunkBox.minX() || wx > chunkBox.maxX() || wz < chunkBox.minZ() || wz > chunkBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minFillY = Math.max(level.getMinY() + 2, this.baseY - 40);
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
            } else if (((lx + wy + lz) & 1) == 0) {
                fill = aegisPlated;
            } else {
                fill = calcite;
            }
            level.setBlock(cursor, fill, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static BlockState silverPinePlanks() {
        return Biome27FeatureHelper.resolveBlock(SILVER_PINE_PLANKS_ID, Blocks.SPRUCE_PLANKS).defaultBlockState();
    }

    private static BlockState silverPineSlab(SlabType type) {
        Block slab = Biome27FeatureHelper.resolveBlock(SILVER_PINE_SLAB_ID, Blocks.SPRUCE_SLAB);
        BlockState st = slab.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, type);
        }
        if (st.hasProperty(SlabBlock.WATERLOGGED)) {
            st = st.setValue(SlabBlock.WATERLOGGED, false);
        }
        return st;
    }

    private static BlockState silverPineStair(Direction facing, Half half) {
        Block stair = Biome27FeatureHelper.resolveBlock(SILVER_PINE_STAIRS_ID, Blocks.SPRUCE_STAIRS);
        BlockState st = stair.defaultBlockState();
        if (st.hasProperty(StairBlock.FACING)) {
            st = st.setValue(StairBlock.FACING, facing);
        }
        if (st.hasProperty(StairBlock.HALF)) {
            st = st.setValue(StairBlock.HALF, half);
        }
        if (st.hasProperty(StairBlock.WATERLOGGED)) {
            st = st.setValue(StairBlock.WATERLOGGED, false);
        }
        return st;
    }

    private static BlockState spruceLog(Direction.Axis axis) {
        return Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    private static BlockState spruceStair(Direction facing, Half half) {
        return Blocks.SPRUCE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half)
                .setValue(StairBlock.WATERLOGGED, false);
    }

    private static BlockState spruceSlab(SlabType type) {
        return Blocks.SPRUCE_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type)
                .setValue(SlabBlock.WATERLOGGED, false);
    }

    private static BlockState spruceFence(boolean north, boolean south, boolean west, boolean east) {
        return Blocks.SPRUCE_FENCE.defaultBlockState()
                .setValue(CrossCollisionBlock.NORTH, north)
                .setValue(CrossCollisionBlock.SOUTH, south)
                .setValue(CrossCollisionBlock.WEST, west)
                .setValue(CrossCollisionBlock.EAST, east)
                .setValue(CrossCollisionBlock.WATERLOGGED, false);
    }

    private static BlockState slateStair(Direction facing, Half half) {
        return Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half)
                .setValue(StairBlock.WATERLOGGED, false);
    }

    private static BlockState slateSlab(SlabType type) {
        return Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type)
                .setValue(SlabBlock.WATERLOGGED, false);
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

    private BlockPos toWorld(int lx, int dy, int lz) {
        int dx = this.southIsUpslope ? (-1 - lx) : lx;
        int dz = this.southIsUpslope ? (-1 - lz) : lz;
        return new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
    }

    private BlockState orientState(BlockState state) {
        return this.southIsUpslope ? state.rotate(Rotation.CLOCKWISE_180) : state;
    }

    private void setRel(WorldGenLevel level, BoundingBox chunkBox, int lx, int dy, int lz, BlockState state) {
        BlockPos pos = toWorld(lx, dy, lz);
        if (chunkBox.isInside(pos) && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
            level.setBlock(pos, orientState(state), Block.UPDATE_CLIENTS);
        }
    }

    private void setRelNoShapeUpdate(WorldGenLevel level, BoundingBox chunkBox, int lx, int dy, int lz, BlockState state) {
        BlockPos pos = toWorld(lx, dy, lz);
        if (chunkBox.isInside(pos) && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
            level.setBlock(pos, orientState(state), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private void setRelAndTick(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int lx,
            int dy,
            int lz,
            BlockState state,
            int tickDelay
    ) {
        BlockPos pos = toWorld(lx, dy, lz);
        if (chunkBox.isInside(pos) && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
            BlockState oriented = orientState(state);
            level.setBlock(pos, oriented, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            level.scheduleTick(pos, oriented.getBlock(), tickDelay);
        }
    }
}
