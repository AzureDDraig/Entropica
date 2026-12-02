package ddraig.net.entropica.worldgen.structure.biome32;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.util.FenceConnectionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Programmatic 3D generator for Biome #32 ({@code 3.32 Dust-Scoured Alpine}) Approved Structure C (3 of 4):
 * {@code Scoured Yardang Watch-Post}
 * ({@code 22 x 22} orthogonal footprint, {@code 24} tall above ground:
 * {@code dx = -11..+10, dy = -5..+24, dz = -11..+10}).
 *
 * <ul>
 *   <li>Tall natural full-cube {@link Blocks#ANDESITE} &amp; {@link Blocks#CALCITE} wind-carved
 *       yardang stone fin shielding the north-west flank of the watch-post.</li>
 *   <li>Square {@code 90°} orthogonal {@link Blocks#TUFF_BRICKS}, {@code entropica:aegis_plated_stone}
 *       corner pilasters, and {@code Bristlecone Pine} timber lookout tower rising to {@code dy = +24}.</li>
 *   <li>Half-slab {@link Blocks#POLISHED_ANDESITE_SLAB} south approach steps with connected
 *       {@code bristlecone_pine_fence} railings ({@code 0} outdoor lanterns!).</li>
 *   <li>4-story interior connected by {@link Blocks#LADDER} and {@code entropica:tough_fiber_rope},
 *       crowned by an enclosed {@code entropica:aegis_glass} &amp; {@code entropica:dust_glass}
 *       upper watch room, strictly indoor {@code entropica:wind_baffle_lantern} &amp;
 *       {@code entropica:aegis_scree_lantern} lighting, and {@code 2}
 *       {@code entropica:bristlecone_pine_chest} loot chests.</li>
 * </ul>
 */
public class ScouredYardangWatchPostPiece extends StructurePiece {

    private static final ResourceLocation BRISTLECONE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_log");
    private static final ResourceLocation STRIPPED_BRISTLECONE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_bristlecone_pine_log");
    private static final ResourceLocation BRISTLECONE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_planks");
    private static final ResourceLocation BRISTLECONE_STAIRS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_stairs");
    private static final ResourceLocation BRISTLECONE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_slab");
    private static final ResourceLocation BRISTLECONE_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_fence");
    private static final ResourceLocation BRISTLECONE_DOOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_door");
    private static final ResourceLocation BRISTLECONE_BARREL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_barrel");
    private static final ResourceLocation BRISTLECONE_CHEST_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_chest");

    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation WIND_SCOURED_LOESS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_scoured_loess");
    private static final ResourceLocation GREY_SAND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "grey_sand");
    private static final ResourceLocation DUST_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "dust_glass");
    private static final ResourceLocation AEGIS_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_glass");
    private static final ResourceLocation TOUGH_FIBER_ROPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tough_fiber_rope");
    private static final ResourceLocation WIND_BAFFLE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_baffle_lantern");
    private static final ResourceLocation AEGIS_SCREE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_scree_lantern");

    private static final ResourceLocation POTTED_BRISTLECONE_SAPLING_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_bristlecone_pine_sapling");
    private static final ResourceLocation POTTED_AEGIS_SPIRE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_aegis_spire_orchid");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/scoured_yardang_watch_post")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public ScouredYardangWatchPostPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 11,
                baseY - 5,
                originZ - 11,
                originX + 10,
                baseY + 24,
                originZ + 10
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public ScouredYardangWatchPostPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 11);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 5);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 11);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "scoured_yardang_watch_post_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getGroundProvisionChestPos() {
        return new BlockPos(this.originX - 1, this.baseY + 2, this.originZ + 2);
    }

    public BlockPos getUpperWatchChestPos() {
        return new BlockPos(this.originX - 1, this.baseY + 17, this.originZ + 2);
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
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        Block pineLog = resolveBlock(BRISTLECONE_LOG_ID, Blocks.SPRUCE_LOG);
        Block strippedLog = resolveBlock(STRIPPED_BRISTLECONE_LOG_ID, Blocks.STRIPPED_SPRUCE_LOG);
        Block pinePlanks = resolveBlock(BRISTLECONE_PLANKS_ID, Blocks.SPRUCE_PLANKS);
        Block pineStairs = resolveBlock(BRISTLECONE_STAIRS_ID, Blocks.SPRUCE_STAIRS);
        Block pineSlab = resolveBlock(BRISTLECONE_SLAB_ID, Blocks.SPRUCE_SLAB);
        Block pineFence = resolveBlock(BRISTLECONE_FENCE_ID, Blocks.SPRUCE_FENCE);
        Block pineDoor = resolveBlock(BRISTLECONE_DOOR_ID, Blocks.SPRUCE_DOOR);
        Block pineBarrel = resolveBlock(BRISTLECONE_BARREL_ID, Blocks.BARREL);
        Block pineChest = resolveBlock(BRISTLECONE_CHEST_ID, Blocks.CHEST);

        Block aegisStoneBlock = resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.TUFF_BRICKS);
        Block loessBlock = resolveBlock(WIND_SCOURED_LOESS_ID, Blocks.TUFF);
        Block greySandBlock = resolveBlock(GREY_SAND_ID, Blocks.GRAVEL);
        Block dustGlassBlock = resolveBlock(DUST_GLASS_ID, Blocks.LIGHT_GRAY_STAINED_GLASS);
        Block aegisGlassBlock = resolveBlock(AEGIS_GLASS_ID, Blocks.CYAN_STAINED_GLASS);
        Block ropeBlock = resolveBlock(TOUGH_FIBER_ROPE_ID, Blocks.AIR);
        Block windLanternBlock = resolveBlock(WIND_BAFFLE_LANTERN_ID, Blocks.LANTERN);
        Block screeLanternBlock = resolveBlock(AEGIS_SCREE_LANTERN_ID, Blocks.SOUL_LANTERN);

        Block pottedSapling = resolveBlock(POTTED_BRISTLECONE_SAPLING_ID, Blocks.POTTED_SPRUCE_SAPLING);
        Block pottedOrchid = resolveBlock(POTTED_AEGIS_SPIRE_ORCHID_ID, pottedSapling);

        BlockState logY = axisLog(pineLog, Direction.Axis.Y);
        BlockState stripX = axisLog(strippedLog, Direction.Axis.X);
        BlockState stripZ = axisLog(strippedLog, Direction.Axis.Z);
        BlockState planks = pinePlanks.defaultBlockState();
        BlockState pineSlabBot = configureSlab(pineSlab, SlabType.BOTTOM);
        BlockState pineSlabTop = configureSlab(pineSlab, SlabType.TOP);
        BlockState fence = nonWaterlogged(pineFence.defaultBlockState());

        BlockState tuffBricks = Blocks.TUFF_BRICKS.defaultBlockState();
        BlockState tuffSlabBot = configureSlab(Blocks.TUFF_BRICK_SLAB, SlabType.BOTTOM);
        BlockState polishedAndesite = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState polishedAndesiteSlabBot = configureSlab(Blocks.POLISHED_ANDESITE_SLAB, SlabType.BOTTOM);
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState smoothQuartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState aegisStone = aegisStoneBlock.defaultBlockState();
        BlockState loess = loessBlock.defaultBlockState();
        BlockState greySand = greySandBlock.defaultBlockState();
        BlockState dustGlass = nonWaterlogged(dustGlassBlock.defaultBlockState());
        BlockState aegisGlass = nonWaterlogged(aegisGlassBlock.defaultBlockState());
        BlockState ladderWest = configureLadder(Direction.WEST);
        BlockState ropeState = ropeBlock != Blocks.AIR ? nonWaterlogged(ropeBlock.defaultBlockState()) : air();
        BlockState indoorWindLantern = standingLantern(windLanternBlock);
        BlockState indoorScreeLantern = standingLantern(screeLanternBlock);
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Clear air column (dy = 1..24) + grounded alpine stone/loess plinth (dy = -5..0) across 22 x 22 footprint
        for (int dx = -11; dx <= 10; dx++) {
            for (int dz = -11; dz <= 10; dz++) {
                for (int dy = 1; dy <= 24; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                boolean underTower = (dx >= -3 && dx <= 7 && dz >= -4 && dz <= 8);
                for (int dy = -5; dy <= -1; dy++) {
                    BlockState sub = underTower
                            ? (((dx + dy + dz) & 1) == 0 ? tuffBricks : andesite)
                            : andesite;
                    setIfInChunk(level, writeBox, dx, dy, dz, sub);
                }
                BlockState yardCap;
                if (dx >= -2 && dx <= 6 && dz >= -3 && dz <= 8) {
                    yardCap = ((dx + dz) & 1) == 0 ? polishedAndesite : tuffBricks;
                } else if ((dx + dz * 2) % 4 == 0) {
                    yardCap = calcite;
                } else if (dx <= -7 || dz <= -8) {
                    yardCap = ((dx + dz) % 3 == 0) ? greySand : loess;
                } else {
                    yardCap = ((dx + dz) & 1) == 0 ? loess : andesite;
                }
                setIfInChunk(level, writeBox, dx, 0, dz, yardCap);
            }
        }

        // 2. Tall Natural Full-Cube Andesite & Calcite Yardang Stone Fin (dx = -9..-1, dz = -10..+5, up to dy = 22)
        for (int dz = -10; dz <= 5; dz++) {
            double spineX = -5.0D + (dz + 3) * 0.16D;
            double halfWidth = 3.7D - Math.abs(dz + 3) * 0.28D;
            if (halfWidth < 0.8D) {
                continue;
            }
            for (int dx = -9; dx <= -1; dx++) {
                double lat = Math.abs(dx - spineX);
                if (lat > halfWidth) {
                    continue;
                }
                double profile = 1.0D - Math.pow(lat / (halfWidth + 0.55D), 1.55D);
                int finTop = (int) Math.round(22.0D * profile - Math.abs(dz + 4) * 1.25D);
                if (finTop < 1) {
                    continue;
                }
                for (int dy = 1; dy <= finTop; dy++) {
                    boolean calciteBand = ((dy + (dz & 1)) % 4 == 2);
                    BlockState rock = (dy == 1 && lat > halfWidth - 0.9D)
                            ? loess
                            : (calciteBand ? calcite : andesite);
                    setIfInChunk(level, writeBox, dx, dy, dz, rock);
                }
            }
        }

        // 3. Square Tuff Brick, Aegis-Plated Stone Pilaster & Bristlecone Timber Lookout Tower
        //    Footprint: dx = -2..+6, dz = -3..+5 (9 x 9 square anchored directly into the yardang fin!)
        for (int dy = 1; dy <= 20; dy++) {
            boolean floorDeck = (dy == 1 || dy == 6 || dy == 11 || dy == 16);
            boolean watchRoom = (dy >= 16);

            for (int dx = -2; dx <= 6; dx++) {
                for (int dz = -3; dz <= 5; dz++) {
                    boolean wallX = (dx == -2 || dx == 6);
                    boolean wallZ = (dz == -3 || dz == 5);
                    boolean corner = wallX && wallZ;

                    if (corner) {
                        BlockState pilaster;
                        if (watchRoom) {
                            pilaster = (dy == 16 || dy == 20) ? aegisStone : logY;
                        } else {
                            pilaster = (dy % 5 == 1) ? aegisStone : ((dy & 1) == 0 ? tuffBricks : aegisStone);
                        }
                        setIfInChunk(level, writeBox, dx, dy, dz, pilaster);
                    } else if (wallX || wallZ) {
                        BlockState wallState;
                        if (floorDeck) {
                            wallState = (dy == 1) ? tuffBricks : (wallZ ? stripX : stripZ);
                        } else if (watchRoom) {
                            if (dy == 17) {
                                wallState = tuffBricks;
                            } else if (dy == 20) {
                                wallState = wallZ ? stripX : stripZ;
                            } else {
                                // dy = 18..19: Mullions + Enclosed Aegis Glass & Dust Glass observation windows!
                                boolean mullion = (wallZ && (dx == 0 || dx == 4)) || (wallX && (dz == -1 || dz == 3));
                                if (mullion) {
                                    wallState = logY;
                                } else {
                                    boolean centerPane = (wallZ && dx == 2) || (wallX && dz == 1);
                                    wallState = centerPane ? aegisGlass : dustGlass;
                                }
                            }
                        } else {
                            // Lower & Mid Tower Masonry Walls (dy = 2..15)
                            boolean eastSlit = (dx == 6 && dz == 1 && (dy == 3 || dy == 4 || dy == 8 || dy == 9 || dy == 13 || dy == 14));
                            boolean southSlit = (dz == 5 && (dx == 0 || dx == 4) && (dy == 8 || dy == 9 || dy == 13 || dy == 14));
                            boolean highNorthWestSlit = ((dz == -3 && dx == 2) || (dx == -2 && dz == 1)) && (dy == 13 || dy == 14);
                            if (eastSlit || southSlit || highNorthWestSlit) {
                                wallState = (dy == 13 || dy == 14) ? aegisGlass : dustGlass;
                            } else {
                                wallState = ((dx + dy + dz) % 4 == 0) ? polishedAndesite : tuffBricks;
                            }
                        }
                        setIfInChunk(level, writeBox, dx, dy, dz, wallState);
                    } else {
                        // Interior volume (dx = -1..+5, dz = -2..+4)
                        if (floorDeck) {
                            BlockState deckTile = (dy == 1)
                                    ? (((dx + dz) & 1) == 0 ? tuffBricks : polishedAndesite)
                                    : ((dx == 2 || dz == 1) ? (dx == 2 ? stripZ : stripX) : planks);
                            setIfInChunk(level, writeBox, dx, dy, dz, deckTile);
                        } else if (dx == -1 && dz == -2 && dy <= 10) {
                            // Exposed natural Andesite & Calcite yardang bedrock keyed into NW tower interior corner
                            setIfInChunk(level, writeBox, dx, dy, dz, (dy % 3 == 0) ? calcite : andesite);
                        } else {
                            setIfInChunk(level, writeBox, dx, dy, dz, air);
                        }
                    }
                }
            }
        }

        // Ground-Floor South Entrance Doorway (dx = 2, dz = 5, dy = 2..3) + Timber Jambs
        for (int dy = 2; dy <= 4; dy++) {
            setIfInChunk(level, writeBox, 1, dy, 5, logY);
            setIfInChunk(level, writeBox, 3, dy, 5, logY);
        }
        placeDoor(level, writeBox, pineDoor, 2, 2, 5, Direction.NORTH);

        // 4. Stepped Pyramid Watch-Tower Roof & Summit Weather-Fin Pinnacle (dy = 21..24, 0 outdoor lanterns!)
        BlockState stairSouth = configureStair(pineStairs, Direction.SOUTH, Half.BOTTOM);
        BlockState stairNorth = configureStair(pineStairs, Direction.NORTH, Half.BOTTOM);
        BlockState stairEast = configureStair(pineStairs, Direction.EAST, Half.BOTTOM);
        BlockState stairWest = configureStair(pineStairs, Direction.WEST, Half.BOTTOM);

        // dy = 21: Overhanging eaves (dx = -3..+7, dz = -4..+6) + solid ceiling deck
        for (int dx = -3; dx <= 7; dx++) {
            for (int dz = -4; dz <= 6; dz++) {
                boolean eave = (dx == -3 || dx == 7 || dz == -4 || dz == 6);
                boolean cornerEave = (dx == -3 || dx == 7) && (dz == -4 || dz == 6);
                if (eave) {
                    setIfInChunk(level, writeBox, dx, 21, dz, cornerEave ? tuffSlabBot : pineSlabBot);
                } else {
                    setIfInChunk(level, writeBox, dx, 21, dz,
                            (dx == -2 || dx == 6 || dz == -3 || dz == 5) ? tuffBricks : planks);
                }
            }
        }
        // dy = 22: Orthogonal pitched Bristlecone Stairs & solid Tuff Brick core (dx = -2..+6, dz = -3..+5)
        for (int dx = -2; dx <= 6; dx++) {
            for (int dz = -3; dz <= 5; dz++) {
                boolean rimN = (dz == -3);
                boolean rimS = (dz == 5);
                boolean rimW = (dx == -2);
                boolean rimE = (dx == 6);
                if ((rimN || rimS) && (rimW || rimE)) {
                    setIfInChunk(level, writeBox, dx, 22, dz, aegisStone);
                } else if (rimN) {
                    setIfInChunk(level, writeBox, dx, 22, dz, stairSouth);
                } else if (rimS) {
                    setIfInChunk(level, writeBox, dx, 22, dz, stairNorth);
                } else if (rimW) {
                    setIfInChunk(level, writeBox, dx, 22, dz, stairEast);
                } else if (rimE) {
                    setIfInChunk(level, writeBox, dx, 22, dz, stairWest);
                } else {
                    setIfInChunk(level, writeBox, dx, 22, dz, tuffBricks);
                }
            }
        }
        // dy = 23: Stepped Tuff Brick & Aegis-Plated Stone crown (dx = 0..+4, dz = -1..+3)
        for (int dx = 0; dx <= 4; dx++) {
            for (int dz = -1; dz <= 3; dz++) {
                boolean outer = (dx == 0 || dx == 4 || dz == -1 || dz == 3);
                setIfInChunk(level, writeBox, dx, 23, dz, outer ? tuffSlabBot : aegisStone);
            }
        }
        // dy = 24: Orthogonal Smooth Quartz & Aegis-Plated Stone summit weather-fin (exact height 24!)
        setIfInChunk(level, writeBox, 2, 24, 0, aegisStone);
        setIfInChunk(level, writeBox, 2, 24, 1, smoothQuartz);
        setIfInChunk(level, writeBox, 2, 24, 2, aegisStone);
        setIfInChunk(level, writeBox, 1, 24, 1, tuffSlabBot);
        setIfInChunk(level, writeBox, 3, 24, 1, tuffSlabBot);

        // 5. Half-Slab Polished Andesite South Approach Steps & Connected Bristlecone Fence Forecourt
        // Porch landing (dx = 0..+4, dz = 6, dy = 1)
        for (int dx = 0; dx <= 4; dx++) {
            setIfInChunk(level, writeBox, dx, 0, 6, tuffBricks);
            setIfInChunk(level, writeBox, dx, 1, 6, polishedAndesite);
        }
        // Half-slab step at dz = 7 (dy = 1 Polished Andesite Slab BOTTOM) + lower Polished Andesite apron (dz = 8..9)
        for (int dx = 1; dx <= 3; dx++) {
            setIfInChunk(level, writeBox, dx, 0, 7, polishedAndesite);
            setIfInChunk(level, writeBox, dx, 1, 7, polishedAndesiteSlabBot);
            setIfInChunk(level, writeBox, dx, 0, 8, polishedAndesite);
            setIfInChunk(level, writeBox, dx, 0, 9, polishedAndesite);
        }
        // Connected Bristlecone Pine Fence forecourt railings (2-block connected runs dz = 7..8, 0 outdoor lanterns!)
        setIfInChunk(level, writeBox, 0, 2, 6, logY);
        setIfInChunk(level, writeBox, 4, 2, 6, logY);
        for (int fz = 7; fz <= 8; fz++) {
            setIfInChunk(level, writeBox, 0, 0, fz, tuffBricks);
            setIfInChunk(level, writeBox, 4, 0, fz, tuffBricks);
            setIfInChunk(level, writeBox, 0, 1, fz, tuffBricks);
            setIfInChunk(level, writeBox, 4, 1, fz, tuffBricks);
            setIfInChunk(level, writeBox, 0, 2, fz, fence);
            setIfInChunk(level, writeBox, 4, 2, fz, fence);
        }
        setIfInChunk(level, writeBox, 0, 0, 9, tuffBricks);
        setIfInChunk(level, writeBox, 4, 0, 9, tuffBricks);
        setIfInChunk(level, writeBox, 0, 1, 9, tuffBricks);
        setIfInChunk(level, writeBox, 4, 1, 9, tuffBricks);
        setIfInChunk(level, writeBox, 0, 2, 9, logY);
        setIfInChunk(level, writeBox, 4, 2, 9, logY);

        // 6. Multi-Floor Climbing Shaft (Ladder + Tough-Fiber Rope)
        // Solid Tuff Brick backing spine at (5, dy, -2) + continuous Ladder facing WEST at (4, dy, -2)
        for (int dy = 2; dy <= 17; dy++) {
            setIfInChunk(level, writeBox, 5, dy, -2, tuffBricks);
            if (dy <= 16) {
                setIfInChunk(level, writeBox, 4, dy, -2, ladderWest);
            }
        }
        // Indoor Tough-Fiber Rope line hanging top-down from solid dy = 16 ceiling joist at (0, 16, 3)
        setIfInChunk(level, writeBox, 0, 16, 3, stripX);
        if (ropeBlock != Blocks.AIR) {
            for (int dy = 15; dy >= 2; dy--) {
                setIfInChunk(level, writeBox, 0, dy, 3, ropeState);
            }
        }

        // 7. Interior Furnishings, Strictly Indoor Lanterns & 2 Bristlecone Pine Loot Chests
        BlockState barrelUp = configureBarrel(pineBarrel, Direction.UP);
        BlockState barrelWest = configureBarrel(pineBarrel, Direction.WEST);
        BlockState barrelNorth = configureBarrel(pineBarrel, Direction.NORTH);

        // Floor 1 (dy = 2): Ground Provisioning Room + Chest 1 + Indoor Wind-Baffle Lantern
        setIfInChunk(level, writeBox, 5, 2, 3, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 5, 2, 4, barrelWest);
        setIfInChunk(level, writeBox, 5, 3, 4, barrelUp);
        setIfInChunk(level, writeBox, -1, 2, 4, barrelNorth);
        setIfInChunk(level, writeBox, 2, 2, 1, polishedAndesite);
        setIfInChunk(level, writeBox, 2, 3, 1, indoorWindLantern);
        placeLootChest(level, writeBox, random, pineChest, getGroundProvisionChestPos(), Direction.EAST);

        // Floor 2 (dy = 7): Mid-Tower Tackle Room + Indoor Aegis Scree Lantern
        setIfInChunk(level, writeBox, 5, 7, 3, barrelWest);
        setIfInChunk(level, writeBox, 5, 7, 4, barrelUp);
        setIfInChunk(level, writeBox, -1, 7, 1, pineSlabTop);
        setIfInChunk(level, writeBox, -1, 8, 1, pottedSapling.defaultBlockState());
        setIfInChunk(level, writeBox, 2, 7, 1, tuffBricks);
        setIfInChunk(level, writeBox, 2, 8, 1, indoorScreeLantern);

        // Floor 3 (dy = 12): Baffle Relay Room + Indoor Wind-Baffle Lantern
        setIfInChunk(level, writeBox, 2, 12, 1, smoothQuartz);
        setIfInChunk(level, writeBox, 2, 13, 1, indoorWindLantern);
        setIfInChunk(level, writeBox, -1, 12, 1, barrelUp);

        // Floor 4 (dy = 17): Enclosed Upper Watch Room + Chest 2 + Indoor Aegis Scree Lantern
        setIfInChunk(level, writeBox, 5, 17, 3, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 5, 17, 2, pineSlabTop);
        setIfInChunk(level, writeBox, 5, 18, 2, pottedOrchid.defaultBlockState());
        setIfInChunk(level, writeBox, 5, 17, 4, barrelWest);
        setIfInChunk(level, writeBox, 2, 17, 1, smoothQuartz);
        setIfInChunk(level, writeBox, 2, 18, 1, indoorScreeLantern);
        placeLootChest(level, writeBox, random, pineChest, getUpperWatchChestPos(), Direction.EAST);

        // 8. Connect all Bristlecone Pine approach fences cleanly
        BoundingBox connectBox = new BoundingBox(
                Math.max(this.boundingBox.minX(), writeBox.minX() - 1),
                this.boundingBox.minY(),
                Math.max(this.boundingBox.minZ(), writeBox.minZ() - 1),
                Math.min(this.boundingBox.maxX(), writeBox.maxX() + 1),
                this.boundingBox.maxY(),
                Math.min(this.boundingBox.maxZ(), writeBox.maxZ() + 1)
        );
        FenceConnectionHelper.connectFencesInBox(level, connectBox);
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    private void placeDoor(WorldGenLevel level, BoundingBox writeBox, Block doorBlock, int dx, int dy, int dz, Direction facing) {
        BlockState base = doorBlock.defaultBlockState();
        if (base.hasProperty(DoorBlock.FACING)) {
            base = base.setValue(DoorBlock.FACING, facing);
        }
        if (base.hasProperty(DoorBlock.HINGE)) {
            base = base.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT);
        }
        if (base.hasProperty(DoorBlock.OPEN)) {
            base = base.setValue(DoorBlock.OPEN, false);
        }
        if (base.hasProperty(DoorBlock.POWERED)) {
            base = base.setValue(DoorBlock.POWERED, false);
        }
        BlockState lower = base.hasProperty(DoorBlock.HALF) ? base.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER) : base;
        BlockState upper = base.hasProperty(DoorBlock.HALF) ? base.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER) : base;
        setIfInChunk(level, writeBox, dx, dy, dz, lower);
        setIfInChunk(level, writeBox, dx, dy + 1, dz, upper);
    }

    private void placeLootChest(
            WorldGenLevel level, BoundingBox writeBox, RandomSource random,
            Block chestBlock, BlockPos pos, Direction facing
    ) {
        if (!writeBox.isInside(pos)) {
            return;
        }
        BlockState chestState = chestBlock.defaultBlockState();
        if (chestState.hasProperty(ChestBlock.FACING)) {
            chestState = chestState.setValue(ChestBlock.FACING, facing);
        }
        chestState = nonWaterlogged(chestState);
        level.setBlock(pos, chestState, Block.UPDATE_CLIENTS);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, CHEST_LOOT);
    }

    private static BoundingBox intersectBoxes(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX());
        int minY = Math.max(a.minY(), b.minY());
        int minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX());
        int maxY = Math.min(a.maxY(), b.maxY());
        int maxZ = Math.min(a.maxZ(), b.maxZ());
        if (minX > maxX || minY > maxY || minZ > maxZ) {
            return null;
        }
        return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static BlockState axisLog(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            st = st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return st;
    }

    private static BlockState configureSlab(Block block, SlabType type) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, type);
        }
        return nonWaterlogged(st);
    }

    private static BlockState configureStair(Block block, Direction facing, Half half) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(StairBlock.FACING)) {
            st = st.setValue(StairBlock.FACING, facing);
        }
        if (st.hasProperty(StairBlock.HALF)) {
            st = st.setValue(StairBlock.HALF, half);
        }
        if (st.hasProperty(StairBlock.SHAPE)) {
            st = st.setValue(StairBlock.SHAPE, StairsShape.STRAIGHT);
        }
        return nonWaterlogged(st);
    }

    private static BlockState configureBarrel(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BarrelBlock.FACING)) {
            st = st.setValue(BarrelBlock.FACING, facing);
        }
        return nonWaterlogged(st);
    }

    private static BlockState configureLadder(Direction facing) {
        BlockState st = Blocks.LADDER.defaultBlockState();
        if (st.hasProperty(LadderBlock.FACING)) {
            st = st.setValue(LadderBlock.FACING, facing);
        }
        return nonWaterlogged(st);
    }

    private static BlockState standingLantern(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HANGING)) {
            st = st.setValue(BlockStateProperties.HANGING, false);
        }
        return nonWaterlogged(st);
    }

    private static BlockState nonWaterlogged(BlockState state) {
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    private static BlockState air() {
        return Blocks.AIR.defaultBlockState();
    }

    private static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }
}
