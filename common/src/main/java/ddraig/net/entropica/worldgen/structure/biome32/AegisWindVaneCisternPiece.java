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
 * Programmatic 3D generator for Biome #32 ({@code 3.32 Dust-Scoured Alpine}) Approved Structure B (2 of 4):
 * {@code Aegis Wind-Vane Cistern & Sifting Court}
 * ({@code 26 x 24} orthogonal footprint: {@code dx = -13..+12, dy = -6..+11, dz = -12..+11}).
 *
 * <ul>
 *   <li>Sunken rectangular {@link Blocks#TUFF_BRICKS}, {@link Blocks#POLISHED_ANDESITE}, and
 *       {@code entropica:aegis_plated_stone} courtyard shielded from alpine dust gales by stepped
 *       stone wind-baffle perimeter walls and an orthogonal {@link Blocks#SMOOTH_QUARTZ} &amp;
 *       {@code aegis_plated_stone} wind-vane crest ({@code 0} outdoor lanterns!).</li>
 *   <li>{@code bristlecone_pine_planks} perimeter boardwalk with connected
 *       {@code bristlecone_pine_fence} railings and {@code bristlecone_pine_slab} half-slab steps.</li>
 *   <li>Central stone mineral-catchment cistern basin topped by a sealed, enclosed
 *       {@code entropica:aegis_glass} skylight pavilion housing a strictly indoor
 *       {@code entropica:aegis_scree_lantern} beneath a solid capstone.</li>
 *   <li>Covered north sifting alcove with {@link Blocks#CRAFTING_TABLE}, {@link Blocks#CAULDRON},
 *       {@code bristlecone_pine_barrel} racks, indoor {@code entropica:wind_baffle_lantern}, and
 *       {@code 2} {@code entropica:bristlecone_pine_chest} loot chests.</li>
 * </ul>
 */
public class AegisWindVaneCisternPiece extends StructurePiece {

    private static final ResourceLocation BRISTLECONE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_log");
    private static final ResourceLocation STRIPPED_BRISTLECONE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_bristlecone_pine_log");
    private static final ResourceLocation BRISTLECONE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_planks");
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
    private static final ResourceLocation AEGIS_SCREE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_scree_lantern");
    private static final ResourceLocation WIND_BAFFLE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_baffle_lantern");

    private static final ResourceLocation POTTED_BRISTLECONE_SAPLING_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_bristlecone_pine_sapling");
    private static final ResourceLocation POTTED_AEGIS_SPIRE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_aegis_spire_orchid");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/aegis_wind_vane_cistern")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public AegisWindVaneCisternPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 6,
                originZ - 12,
                originX + 12,
                baseY + 11,
                originZ + 11
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public AegisWindVaneCisternPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 6);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 12);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_wind_vane_cistern_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestSiftingChestPos() {
        return new BlockPos(this.originX - 7, this.baseY + 1, this.originZ - 8);
    }

    public BlockPos getEastCisternChestPos() {
        return new BlockPos(this.originX + 6, this.baseY + 1, this.originZ - 8);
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
        Block screeLanternBlock = resolveBlock(AEGIS_SCREE_LANTERN_ID, Blocks.SOUL_LANTERN);
        Block windLanternBlock = resolveBlock(WIND_BAFFLE_LANTERN_ID, Blocks.LANTERN);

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
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState indoorScreeLantern = standingLantern(screeLanternBlock);
        BlockState indoorWindLantern = standingLantern(windLanternBlock);
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Clear air envelope (dy = 1..11) + grounded deep masonry plinth (dy = -6..0) across 26 x 24 footprint
        for (int dx = -13; dx <= 12; dx++) {
            for (int dz = -12; dz <= 11; dz++) {
                for (int dy = 1; dy <= 11; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                boolean outerSkirt = (dx == -13 || dx == 12 || dz == -12 || dz == 11);
                for (int dy = -6; dy <= -1; dy++) {
                    BlockState deep = outerSkirt
                            ? (dy >= -2 ? loess : andesite)
                            : (((dx + dy + dz) & 1) == 0 ? tuffBricks : andesite);
                    setIfInChunk(level, writeBox, dx, dy, dz, deep);
                }
                if (outerSkirt) {
                    BlockState skirtTop = (dz == 11 && dx >= -2 && dx <= 1)
                            ? polishedAndesite
                            : (((dx + dz) % 3 == 0) ? greySand : loess);
                    setIfInChunk(level, writeBox, dx, 0, dz, skirtTop);
                } else {
                    setIfInChunk(level, writeBox, dx, 0, dz, tuffBricks);
                }
            }
        }

        // 2. Stepped Stone Wind-Baffle Perimeter Walls (dx = -12..+11, dz = -11..+10, strictly 0 outdoor lanterns!)
        for (int dx = -12; dx <= 11; dx++) {
            for (int dz = -11; dz <= 10; dz++) {
                boolean wallN = (dz == -11);
                boolean wallS = (dz == 10);
                boolean wallW = (dx == -12);
                boolean wallE = (dx == 11);
                if (!wallN && !wallS && !wallW && !wallE) {
                    continue;
                }
                // South leeward entrance gateway opening at dx = -2..+1, dz = 10
                if (wallS && dx >= -2 && dx <= 1) {
                    setIfInChunk(level, writeBox, dx, 0, dz, polishedAndesite);
                    continue;
                }

                boolean corner = (wallN || wallS) && (wallW || wallE);
                boolean pilaster = corner || (dx == -6 || dx == -3 || dx == 2 || dx == 5)
                        || (dz == -6 || dz == -1 || dz == 4);
                int topY = corner ? 5 : (wallN ? 4 : (wallS ? 3 : 4));

                for (int dy = 1; dy <= topY; dy++) {
                    BlockState st;
                    if (pilaster) {
                        st = (dy == 1 || dy == topY) ? aegisStone : polishedAndesite;
                    } else {
                        st = ((dx + dy + dz) & 1) == 0 ? tuffBricks : polishedAndesite;
                    }
                    setIfInChunk(level, writeBox, dx, dy, dz, st);
                }
                setIfInChunk(level, writeBox, dx, topY + 1, dz, corner ? aegisStone : tuffSlabBot);
            }
        }

        // Orthogonal Smooth Quartz & Aegis-Plated Stone Wind-Vane Fin atop North Baffle Wall (dx = -2..+1, dz = -11, dy = 5..8)
        for (int dx = -2; dx <= 1; dx++) {
            setIfInChunk(level, writeBox, dx, 5, -11, aegisStone);
            if (dx == -1 || dx == 0) {
                setIfInChunk(level, writeBox, dx, 6, -11, smoothQuartz);
                setIfInChunk(level, writeBox, dx, 7, -11, smoothQuartz);
                setIfInChunk(level, writeBox, dx, 8, -11, tuffSlabBot);
            } else {
                setIfInChunk(level, writeBox, dx, 6, -11, configureStair(
                        Blocks.TUFF_BRICK_STAIRS, dx < 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM));
            }
        }
        // Orthogonal N-S directional wind-vane blade fin (dx = 0, dz = -12..-10, dy = 7, 0 lanterns!)
        setIfInChunk(level, writeBox, 0, 7, -12, aegisStone);
        setIfInChunk(level, writeBox, 0, 7, -10, aegisStone);

        // South Gateway Portal Pillars & Half-Slab Approach Step (dz = 11)
        for (int dy = 1; dy <= 4; dy++) {
            setIfInChunk(level, writeBox, -3, dy, 10, dy == 4 ? aegisStone : tuffBricks);
            setIfInChunk(level, writeBox, 2, dy, 10, dy == 4 ? aegisStone : tuffBricks);
        }
        for (int dx = -2; dx <= 1; dx++) {
            setIfInChunk(level, writeBox, dx, 0, 11, andesite);
            setIfInChunk(level, writeBox, dx, 1, 11, polishedAndesiteSlabBot);
        }

        // 3. Bristlecone Pine Perimeter Boardwalk (dy = 0) & Sunken Sifting Court (dy = -1)
        // Carve sunken court floor at dy = -1 across dx = -9..+8, dz = -5..+7
        for (int dx = -11; dx <= 10; dx++) {
            for (int dz = -6; dz <= 9; dz++) {
                boolean boardwalk = (dx <= -10 || dx >= 9 || dz == -6 || dz >= 8);
                if (boardwalk) {
                    boolean edgeBeam = (dx == -10 || dx == 9 || dz == -6 || dz == 8);
                    setIfInChunk(level, writeBox, dx, 0, dz, edgeBeam ? (dz == -6 || dz == 8 ? stripX : stripZ) : planks);
                } else {
                    // Sunken Courtyard Floor at dy = -1, air at dy = 0
                    setIfInChunk(level, writeBox, dx, 0, dz, air);
                    boolean siftingTrough = (Math.abs(dx) >= 6 && Math.abs(dx) <= 7 && dz >= -2 && dz <= 3);
                    BlockState courtTile;
                    if (siftingTrough) {
                        courtTile = ((dx + dz) & 1) == 0 ? greySand : loess;
                    } else if (dx == -5 || dx == 4 || dz == -4 || dz == 5) {
                        courtTile = aegisStone;
                    } else {
                        courtTile = ((dx + dz) & 1) == 0 ? tuffBricks : polishedAndesite;
                    }
                    setIfInChunk(level, writeBox, dx, -1, dz, courtTile);
                }
            }
        }

        // Half-Slab Boardwalk Steps (dy = 0 Bristlecone Pine Slab BOTTOM) descending smoothly to dy = -1 sunken court
        for (int dx = -2; dx <= 1; dx++) {
            setIfInChunk(level, writeBox, dx, 0, -5, pineSlabBot);
            setIfInChunk(level, writeBox, dx, 0, 7, pineSlabBot);
        }
        for (int dz = 0; dz <= 1; dz++) {
            setIfInChunk(level, writeBox, -9, 0, dz, pineSlabBot);
            setIfInChunk(level, writeBox, 8, 0, dz, pineSlabBot);
        }

        // Connected Bristlecone Pine Fence Railings along the raised perimeter boardwalk (0 outdoor lanterns!)
        int[][] boardwalkPosts = {
                {-10, -6}, {-3, -6}, {2, -6}, {9, -6},
                {-10, -1}, {-10, 2}, {9, -1}, {9, 2},
                {-10, 8}, {-3, 8}, {2, 8}, {9, 8}
        };
        for (int[] bp : boardwalkPosts) {
            setIfInChunk(level, writeBox, bp[0], 1, bp[1], logY);
        }
        for (int dx = -9; dx <= -4; dx++) {
            setIfInChunk(level, writeBox, dx, 1, -6, fence);
            setIfInChunk(level, writeBox, dx, 1, 8, fence);
        }
        for (int dx = 3; dx <= 8; dx++) {
            setIfInChunk(level, writeBox, dx, 1, -6, fence);
            setIfInChunk(level, writeBox, dx, 1, 8, fence);
        }
        for (int dz = -5; dz <= -2; dz++) {
            setIfInChunk(level, writeBox, -10, 1, dz, fence);
            setIfInChunk(level, writeBox, 9, 1, dz, fence);
        }
        for (int dz = 3; dz <= 7; dz++) {
            setIfInChunk(level, writeBox, -10, 1, dz, fence);
            setIfInChunk(level, writeBox, 9, 1, dz, fence);
        }

        // 4. Central Stone Mineral-Catchment Cistern Basin & Enclosed Aegis Glass Skylight Pavilion
        //    Footprint: dx = -4..+3, dz = -3..+4 (8 x 8)
        for (int dx = -4; dx <= 3; dx++) {
            for (int dz = -3; dz <= 4; dz++) {
                boolean rim = (dx == -4 || dx == 3 || dz == -3 || dz == 4);
                boolean corePillar = (dx >= -1 && dx <= 0 && dz >= 0 && dz <= 1);
                boolean southBridge = (dx == 0 && (dz == 2 || dz == 3));

                if (rim) {
                    setIfInChunk(level, writeBox, dx, -3, dz, tuffBricks);
                    setIfInChunk(level, writeBox, dx, -2, dz, tuffBricks);
                    setIfInChunk(level, writeBox, dx, -1, dz, aegisStone);
                } else if (corePillar) {
                    setIfInChunk(level, writeBox, dx, -3, dz, aegisStone);
                    setIfInChunk(level, writeBox, dx, -2, dz, aegisStone);
                    setIfInChunk(level, writeBox, dx, -1, dz, smoothQuartz);
                    setIfInChunk(level, writeBox, dx, 0, dz, smoothQuartz);
                } else {
                    // Mineral-catchment water basin at dy = -2 over Calcite & Smooth Quartz bed at dy = -3
                    setIfInChunk(level, writeBox, dx, -3, dz, ((dx + dz) & 1) == 0 ? calcite : smoothQuartz);
                    setIfInChunk(level, writeBox, dx, -2, dz, water);
                    setIfInChunk(level, writeBox, dx, -1, dz, southBridge ? smoothQuartz : air);
                    setIfInChunk(level, writeBox, dx, 0, dz, air);
                }
            }
        }

        // Enclosed Aegis Glass Skylight Pavilion Walls (dy = 0..4)
        for (int dx = -4; dx <= 3; dx++) {
            for (int dz = -3; dz <= 4; dz++) {
                boolean wallX = (dx == -4 || dx == 3);
                boolean wallZ = (dz == -3 || dz == 4);
                if (!wallX && !wallZ) {
                    continue;
                }
                boolean corner = wallX && wallZ;
                boolean southDoorway = (dz == 4 && dx == 0);
                boolean southDoorJamb = (dz == 4 && (dx == -1 || dx == 1));

                for (int dy = 0; dy <= 4; dy++) {
                    if (southDoorway && dy <= 1) {
                        continue;
                    }
                    BlockState wallState;
                    if (corner) {
                        wallState = (dy == 0 || dy == 4) ? aegisStone : logY;
                    } else if (southDoorJamb && dy <= 2) {
                        wallState = logY;
                    } else if (dy == 0) {
                        wallState = tuffBricks;
                    } else if (dy == 4) {
                        wallState = wallZ ? stripX : stripZ;
                    } else if (southDoorway && dy == 2) {
                        wallState = tuffBricks;
                    } else {
                        wallState = ((dx + dy + dz) % 3 == 0) ? dustGlass : aegisGlass;
                    }
                    setIfInChunk(level, writeBox, dx, dy, dz, wallState);
                }
            }
        }
        // Seal south cistern pavilion doorway with Bristlecone Pine Door (dy = 0..1 above dy = -1 threshold)
        placeDoor(level, writeBox, pineDoor, 0, 0, 4, Direction.NORTH);

        // Enclosed Aegis Glass Skylight Pavilion Roof (dy = 5..6)
        for (int dx = -5; dx <= 4; dx++) {
            for (int dz = -4; dz <= 5; dz++) {
                boolean eave = (dx == -5 || dx == 4 || dz == -4 || dz == 5);
                if (eave) {
                    setIfInChunk(level, writeBox, dx, 5, dz, tuffSlabBot);
                } else if (dx == -4 || dx == 3 || dz == -3 || dz == 4) {
                    setIfInChunk(level, writeBox, dx, 5, dz, tuffBricks);
                } else if (dx >= -1 && dx <= 0 && dz >= 0 && dz <= 1) {
                    // Open skylight lantern well up to dy = 6 capstone
                    setIfInChunk(level, writeBox, dx, 5, dz, air);
                } else {
                    setIfInChunk(level, writeBox, dx, 5, dz, aegisGlass);
                }
            }
        }
        for (int dx = -2; dx <= 1; dx++) {
            for (int dz = -1; dz <= 2; dz++) {
                boolean centerCap = (dx >= -1 && dx <= 0 && dz >= 0 && dz <= 1);
                setIfInChunk(level, writeBox, dx, 6, dz, centerCap ? aegisStone : aegisGlass);
            }
        }

        // Strictly Indoor Aegis Scree Lantern sealed inside the cistern chamber beneath solid dy = 6 capstone!
        setIfInChunk(level, writeBox, 0, 1, 0, indoorScreeLantern);

        // 5. Covered North Sifting Alcove House (dx = -8..+7, dz = -11..-7, dy = 0..5)
        for (int dx = -8; dx <= 7; dx++) {
            for (int dz = -11; dz <= -7; dz++) {
                boolean wallX = (dx == -8 || dx == 7);
                boolean wallN = (dz == -11);
                boolean wallS = (dz == -7);
                boolean corner = (wallX && (wallN || wallS));

                setIfInChunk(level, writeBox, dx, 0, dz,
                        (wallX || wallN || wallS) ? tuffBricks : planks);

                for (int dy = 1; dy <= 4; dy++) {
                    if (wallS && dx == 0 && dy <= 2) {
                        continue; // Alcove doorway
                    }
                    if (corner) {
                        setIfInChunk(level, writeBox, dx, dy, dz, logY);
                    } else if (wallS && (dx == -1 || dx == 1) && dy <= 3) {
                        setIfInChunk(level, writeBox, dx, dy, dz, logY);
                    } else if (wallS && ((dx >= -5 && dx <= -4) || (dx >= 3 && dx <= 4)) && (dy == 2 || dy == 3)) {
                        setIfInChunk(level, writeBox, dx, dy, dz, (dx == -4 || dx == 3) ? aegisGlass : dustGlass);
                    } else if (wallN || wallS || wallX) {
                        BlockState ws = (dy == 1 || wallN) ? tuffBricks : (dy == 4 ? (wallX ? stripZ : stripX) : planks);
                        setIfInChunk(level, writeBox, dx, dy, dz, ws);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                }
                // Solid covered roof at dy = 5
                setIfInChunk(level, writeBox, dx, 5, dz, (wallX || wallN || wallS) ? tuffBricks : planks);
            }
            // Overhanging south eave slab over boardwalk at dz = -6, dy = 5
            setIfInChunk(level, writeBox, dx, 5, -6, pineSlabBot);
        }
        placeDoor(level, writeBox, pineDoor, 0, 1, -7, Direction.SOUTH);

        // Covered Sifting Alcove Interior Furnishings, Indoor Wind-Baffle Lantern & 2 Bristlecone Loot Chests
        BlockState barrelSouth = configureBarrel(pineBarrel, Direction.SOUTH);
        BlockState barrelUp = configureBarrel(pineBarrel, Direction.UP);
        setIfInChunk(level, writeBox, -7, 1, -10, barrelSouth);
        setIfInChunk(level, writeBox, -7, 2, -10, barrelUp);
        setIfInChunk(level, writeBox, -6, 1, -10, barrelSouth);
        setIfInChunk(level, writeBox, -2, 1, -10, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, -1, 1, -10, Blocks.CAULDRON.defaultBlockState());
        setIfInChunk(level, writeBox, 1, 1, -10, Blocks.CAULDRON.defaultBlockState());
        setIfInChunk(level, writeBox, 2, 1, -10, greySand);
        setIfInChunk(level, writeBox, 5, 1, -10, barrelSouth);
        setIfInChunk(level, writeBox, 6, 1, -10, barrelSouth);
        setIfInChunk(level, writeBox, 6, 2, -10, barrelUp);

        // Indoor potted alpine saplings/orchids
        setIfInChunk(level, writeBox, -5, 1, -10, pineSlabTop);
        setIfInChunk(level, writeBox, -5, 2, -10, pottedSapling.defaultBlockState());
        setIfInChunk(level, writeBox, 4, 1, -10, pineSlabTop);
        setIfInChunk(level, writeBox, 4, 2, -10, pottedOrchid.defaultBlockState());

        // Strictly indoor Wind-Baffle Lantern inside the covered sifting alcove (under solid dy = 5 roof!)
        setIfInChunk(level, writeBox, -3, 1, -10, tuffBricks);
        setIfInChunk(level, writeBox, -3, 2, -10, indoorWindLantern);
        setIfInChunk(level, writeBox, 3, 1, -10, tuffBricks);
        setIfInChunk(level, writeBox, 3, 2, -10, indoorWindLantern);

        // 2 Bristlecone Pine Loot Chests
        placeLootChest(level, writeBox, random, pineChest, getWestSiftingChestPos(), Direction.EAST);
        placeLootChest(level, writeBox, random, pineChest, getEastCisternChestPos(), Direction.WEST);

        // 6. Connect all Bristlecone Pine boardwalk fences cleanly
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

    private static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }
}
