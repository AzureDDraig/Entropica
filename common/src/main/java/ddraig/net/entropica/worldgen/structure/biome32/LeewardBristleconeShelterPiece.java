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
import net.minecraft.world.level.block.TrapDoorBlock;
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
 * Programmatic 3D generator for Biome #32 ({@code 3.32 Dust-Scoured Alpine}) Approved Structure A (1 of 4):
 * {@code Leeward Bristlecone Windbreak Shelter}
 * ({@code 24 x 20} orthogonal footprint: {@code dx = -12..+11, dy = -5..+11, dz = -10..+9}).
 *
 * <ul>
 *   <li>Thick L-shaped north/west {@code entropica:aegis_plated_stone} &amp; {@link Blocks#TUFF_BRICKS}
 *       windbreak baffle wall shielding the leeward mountaineer cabin from dust gales.</li>
 *   <li>Sturdy {@code 90°} orthogonal {@code Bristlecone Pine} &amp; {@link Blocks#TUFF_BRICKS} cabin
 *       with sloped timber roof, flush {@code entropica:dust_glass} skylight strip, and
 *       {@code entropica:aegis_glass} / {@code entropica:dust_glass} alpine windows.</li>
 *   <li>Leeward south porch with {@code bristlecone_pine_slab} half-slab steps and an east connected
 *       {@code bristlecone_pine_fence} dust-break paddock ({@code 0} outdoor lanterns or torches!).</li>
 *   <li>Cozy interior featuring a mineral sifting workbench ({@link Blocks#CRAFTING_TABLE},
 *       {@link Blocks#CAULDRON}, {@code bristlecone_pine_barrel} racks), strictly indoor
 *       {@code entropica:wind_baffle_lantern} lighting, and {@code 2}
 *       {@code entropica:bristlecone_pine_chest} loot chests.</li>
 * </ul>
 */
public class LeewardBristleconeShelterPiece extends StructurePiece {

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
    private static final ResourceLocation BRISTLECONE_TRAPDOOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_trapdoor");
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
    private static final ResourceLocation WIND_BAFFLE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_baffle_lantern");

    private static final ResourceLocation POTTED_BRISTLECONE_SAPLING_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_bristlecone_pine_sapling");
    private static final ResourceLocation POTTED_AEGIS_SPIRE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_aegis_spire_orchid");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/leeward_bristlecone_shelter")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public LeewardBristleconeShelterPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 12,
                baseY - 5,
                originZ - 10,
                originX + 11,
                baseY + 11,
                originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public LeewardBristleconeShelterPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 12);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 5);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 10);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "leeward_bristlecone_shelter_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getSiftingBenchChestPos() {
        return new BlockPos(this.originX - 6, this.baseY + 2, this.originZ + 2);
    }

    public BlockPos getBunkSupplyChestPos() {
        return new BlockPos(this.originX + 4, this.baseY + 2, this.originZ + 2);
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
        Block pineTrapdoor = resolveBlock(BRISTLECONE_TRAPDOOR_ID, Blocks.SPRUCE_TRAPDOOR);
        Block pineBarrel = resolveBlock(BRISTLECONE_BARREL_ID, Blocks.BARREL);
        Block pineChest = resolveBlock(BRISTLECONE_CHEST_ID, Blocks.CHEST);

        Block aegisStoneBlock = resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.TUFF_BRICKS);
        Block loessBlock = resolveBlock(WIND_SCOURED_LOESS_ID, Blocks.TUFF);
        Block greySandBlock = resolveBlock(GREY_SAND_ID, Blocks.GRAVEL);
        Block dustGlassBlock = resolveBlock(DUST_GLASS_ID, Blocks.LIGHT_GRAY_STAINED_GLASS);
        Block aegisGlassBlock = resolveBlock(AEGIS_GLASS_ID, Blocks.CYAN_STAINED_GLASS);
        Block windLanternBlock = resolveBlock(WIND_BAFFLE_LANTERN_ID, Blocks.LANTERN);

        Block pottedSapling = resolveBlock(POTTED_BRISTLECONE_SAPLING_ID, Blocks.POTTED_SPRUCE_SAPLING);
        Block pottedOrchid = resolveBlock(POTTED_AEGIS_SPIRE_ORCHID_ID, pottedSapling);

        BlockState logY = axisLog(pineLog, Direction.Axis.Y);
        BlockState logX = axisLog(pineLog, Direction.Axis.X);
        BlockState logZ = axisLog(pineLog, Direction.Axis.Z);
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
        BlockState aegisStone = aegisStoneBlock.defaultBlockState();
        BlockState loess = loessBlock.defaultBlockState();
        BlockState greySand = greySandBlock.defaultBlockState();
        BlockState dustGlass = nonWaterlogged(dustGlassBlock.defaultBlockState());
        BlockState aegisGlass = nonWaterlogged(aegisGlassBlock.defaultBlockState());
        BlockState indoorWindLantern = standingLantern(windLanternBlock);
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Clear air envelope (dy = 1..11) + grounded stone/loess foundation plinth (dy = -5..0) across 24 x 20 footprint
        for (int dx = -12; dx <= 11; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                for (int dy = 1; dy <= 11; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                boolean coreMasonry = (dx >= -10 && dx <= 10 && dz >= -9 && dz <= 7);
                for (int dy = -5; dy <= -1; dy++) {
                    BlockState sub = coreMasonry
                            ? ((dy >= -2 && ((dx + dz) & 1) == 0) ? tuffBricks : andesite)
                            : andesite;
                    setIfInChunk(level, writeBox, dx, dy, dz, sub);
                }

                BlockState yardSurface;
                if (dx >= -7 && dx <= 5 && dz >= -6 && dz <= 7) {
                    yardSurface = ((dx + dz) & 1) == 0 ? polishedAndesite : tuffBricks;
                } else if (dx >= 6 && dx <= 10 && dz >= -5 && dz <= 4) {
                    yardSurface = ((dx * 3 + dz) % 3 == 0) ? loess : polishedAndesite;
                } else if (dx <= -9 || dz <= -8) {
                    yardSurface = ((dx + dz) % 3 == 0) ? greySand : loess;
                } else {
                    yardSurface = ((dx + dz) & 1) == 0 ? loess : andesite;
                }
                setIfInChunk(level, writeBox, dx, 0, dz, yardSurface);
            }
        }

        // 2. Thick L-Shaped North & West Windbreak Baffle Wall (aegis_plated_stone + Tuff Bricks, 0 outdoor lanterns!)
        // North Baffle Wall: dx = -10..+9, dz = -9..-8
        for (int dx = -10; dx <= 9; dx++) {
            int wallTop = (dx <= 6) ? 6 : (dx <= 8 ? 5 : 4);
            for (int dy = 1; dy <= wallTop; dy++) {
                boolean buttress = (dx == -10 || dx == -5 || dx == 0 || dx == 5 || dx == 9);
                BlockState windwardState = (buttress || dy == 1 || dy == wallTop)
                        ? aegisStone
                        : (((dx + dy) & 1) == 0 ? tuffBricks : aegisStone);
                BlockState leewardState = (dy == wallTop) ? polishedAndesite : tuffBricks;
                setIfInChunk(level, writeBox, dx, dy, -9, windwardState);
                setIfInChunk(level, writeBox, dx, dy, -8, leewardState);
            }
            // Stepped orthogonal coping slabs along the top of the north windbreak
            setIfInChunk(level, writeBox, dx, wallTop + 1, -9,
                    (dx % 5 == 0) ? aegisStone : tuffSlabBot);
            setIfInChunk(level, writeBox, dx, wallTop + 1, -8, tuffSlabBot);
        }

        // West Baffle Wall: dx = -10..-9, dz = -9..+6
        for (int dz = -9; dz <= 6; dz++) {
            int wallTop = (dz <= 3) ? 6 : (dz <= 5 ? 5 : 4);
            for (int dy = 1; dy <= wallTop; dy++) {
                boolean buttress = (dz == -9 || dz == -4 || dz == 1 || dz == 6);
                BlockState windwardState = (buttress || dy == 1 || dy == wallTop)
                        ? aegisStone
                        : (((dz + dy) & 1) == 0 ? tuffBricks : aegisStone);
                BlockState leewardState = (dy == wallTop) ? polishedAndesite : tuffBricks;
                setIfInChunk(level, writeBox, -10, dy, dz, windwardState);
                setIfInChunk(level, writeBox, -9, dy, dz, leewardState);
            }
            setIfInChunk(level, writeBox, -10, wallTop + 1, dz,
                    (dz == -9 || dz == -4 || dz == 1) ? aegisStone : tuffSlabBot);
            setIfInChunk(level, writeBox, -9, wallTop + 1, dz, tuffSlabBot);
        }

        // Wind-scoured Calcite & Grey Sand lee-drift along the sheltered 1-block service alley (dx = -8, dz = -7)
        for (int dx = -8; dx <= 5; dx += 3) {
            setIfInChunk(level, writeBox, dx, 0, -7, calcite);
            setIfInChunk(level, writeBox, dx, 1, -7, polishedAndesiteSlabBot);
        }
        setIfInChunk(level, writeBox, -11, 0, -6, andesite);
        setIfInChunk(level, writeBox, -11, 1, -6, greySand);
        setIfInChunk(level, writeBox, -6, 0, -10, andesite);
        setIfInChunk(level, writeBox, -6, 1, -10, greySand);

        // 3. Sturdy Mountaineer Cabin (dx = -7..+5, dz = -6..+4)
        // Raised floor (dy = 1): Tuff Bricks sill rim + Bristlecone Pine Planks & Stripped Log cross-tie
        for (int dx = -7; dx <= 5; dx++) {
            for (int dz = -6; dz <= 4; dz++) {
                boolean rim = (dx == -7 || dx == 5 || dz == -6 || dz == 4);
                BlockState fl = rim ? tuffBricks : (dx == -1 ? stripZ : planks);
                setIfInChunk(level, writeBox, dx, 1, dz, fl);
            }
        }

        // Exterior Cabin Walls (dy = 2..5): Tuff Brick wainscot (dy = 2) + Bristlecone Pine Planks (dy = 3..5)
        for (int dy = 2; dy <= 5; dy++) {
            BlockState course = (dy == 2) ? tuffBricks : planks;
            for (int dx = -7; dx <= 5; dx++) {
                setIfInChunk(level, writeBox, dx, dy, -6, dy == 5 ? stripX : course);
                setIfInChunk(level, writeBox, dx, dy, 4, dy == 5 ? stripX : course);
            }
            for (int dz = -6; dz <= 4; dz++) {
                setIfInChunk(level, writeBox, -7, dy, dz, dy == 5 ? stripZ : course);
                setIfInChunk(level, writeBox, 5, dy, dz, dy == 5 ? stripZ : course);
            }
        }

        // Upright Bristlecone Log framing columns (dy = 1..5) with Aegis-Plated Stone corner plinths
        int[] cabinColXs = {-7, -1, 5};
        int[] cabinColZs = {-6, -1, 4};
        for (int cx : cabinColXs) {
            for (int dy = 2; dy <= 5; dy++) {
                setIfInChunk(level, writeBox, cx, dy, -6, (dy == 2 && (cx == -7 || cx == 5)) ? aegisStone : logY);
                setIfInChunk(level, writeBox, cx, dy, 4, (dy == 2 && (cx == -7 || cx == 5)) ? aegisStone : logY);
            }
        }
        for (int cz : cabinColZs) {
            for (int dy = 2; dy <= 5; dy++) {
                setIfInChunk(level, writeBox, -7, dy, cz, (dy == 2 && (cz == -6 || cz == 4)) ? aegisStone : logY);
                setIfInChunk(level, writeBox, 5, dy, cz, (dy == 2 && (cz == -6 || cz == 4)) ? aegisStone : logY);
            }
        }

        // Glazed Dust Glass & Aegis Glass alpine windows (strictly sealed against dust!)
        for (int dy = 3; dy <= 4; dy++) {
            // South front windows
            setIfInChunk(level, writeBox, -4, dy, 4, dustGlass);
            setIfInChunk(level, writeBox, -3, dy, 4, aegisGlass);
            setIfInChunk(level, writeBox, 1, dy, 4, aegisGlass);
            setIfInChunk(level, writeBox, 2, dy, 4, dustGlass);
            // East paddock-facing windows
            setIfInChunk(level, writeBox, 5, dy, -4, dustGlass);
            setIfInChunk(level, writeBox, 5, dy, -3, aegisGlass);
            setIfInChunk(level, writeBox, 5, dy, 1, aegisGlass);
            setIfInChunk(level, writeBox, 5, dy, 2, dustGlass);
        }
        // High sheltered north & west storm-slit windows at dy = 4
        setIfInChunk(level, writeBox, -4, 4, -6, dustGlass);
        setIfInChunk(level, writeBox, 2, 4, -6, dustGlass);
        setIfInChunk(level, writeBox, -7, 4, -3, dustGlass);
        setIfInChunk(level, writeBox, -7, 4, 1, dustGlass);

        // Leeward South Cabin Doorway (dx = -1, dz = 4): jambs at dx = -2, 0 + Bristlecone Pine Door
        for (int dy = 2; dy <= 4; dy++) {
            setIfInChunk(level, writeBox, -2, dy, 4, logY);
            setIfInChunk(level, writeBox, 0, dy, 4, logY);
        }
        placeDoor(level, writeBox, pineDoor, -1, 2, 4, Direction.NORTH);
        setIfInChunk(level, writeBox, -1, 4, 4, configureTrapdoor(pineTrapdoor, Direction.SOUTH, Half.BOTTOM, false));

        // 4. Sloped Bristlecone Pine & Tuff Brick Roof (dy = 6..8) + Flush Dust Glass Skylight Strip
        BlockState stairSouth = configureStair(pineStairs, Direction.SOUTH, Half.BOTTOM);
        BlockState stairNorth = configureStair(pineStairs, Direction.NORTH, Half.BOTTOM);
        BlockState tuffStairSouth = configureStair(Blocks.TUFF_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM);
        BlockState tuffStairNorth = configureStair(Blocks.TUFF_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM);

        // Roof Tier 1 (dy = 6): Eaves & outer stair pitch (dx = -8..+6, dz = -7..+5)
        for (int dx = -8; dx <= 6; dx++) {
            boolean gableEdge = (dx == -8 || dx == 6);
            setIfInChunk(level, writeBox, dx, 6, -7, tuffSlabBot);
            setIfInChunk(level, writeBox, dx, 6, 5, pineSlabBot);
            setIfInChunk(level, writeBox, dx, 6, -6, gableEdge ? tuffStairSouth : stairSouth);
            setIfInChunk(level, writeBox, dx, 6, 4, gableEdge ? tuffStairNorth : stairNorth);
            for (int dz = -5; dz <= 3; dz++) {
                if (gableEdge) {
                    setIfInChunk(level, writeBox, dx, 6, dz, pineSlabBot);
                } else {
                    setIfInChunk(level, writeBox, dx, 6, dz, planks);
                }
            }
        }

        // Roof Tier 2 (dy = 7): Mid slope (dx = -7..+5, dz = -5..+3)
        for (int dx = -7; dx <= 5; dx++) {
            boolean gableWall = (dx == -7 || dx == 5);
            setIfInChunk(level, writeBox, dx, 7, -5, gableWall ? tuffStairSouth : stairSouth);
            setIfInChunk(level, writeBox, dx, 7, 3, gableWall ? tuffStairNorth : stairNorth);
            setIfInChunk(level, writeBox, dx, 7, -4, stripX);
            setIfInChunk(level, writeBox, dx, 7, 2, stripX);
            for (int dz = -3; dz <= 1; dz++) {
                setIfInChunk(level, writeBox, dx, 7, dz, gableWall ? tuffBricks : planks);
            }
        }

        // Roof Tier 3 (dy = 8): Ridge beam + Flush Dust Glass Skylight Strip (dz = -1)
        for (int dx = -7; dx <= 5; dx++) {
            boolean gableCap = (dx == -7 || dx == 5);
            setIfInChunk(level, writeBox, dx, 8, -2, gableCap ? tuffSlabBot : pineSlabBot);
            setIfInChunk(level, writeBox, dx, 8, 0, gableCap ? tuffSlabBot : pineSlabBot);

            boolean skylightBay = (dx >= -5 && dx <= -2) || (dx >= 1 && dx <= 3);
            if (skylightBay) {
                // Carve open skylight shaft through dy = 6..7 and cap flush at dy = 8 with Dust Glass!
                setIfInChunk(level, writeBox, dx, 6, -1, air);
                setIfInChunk(level, writeBox, dx, 7, -1, air);
                setIfInChunk(level, writeBox, dx, 8, -1, dustGlass);
            } else {
                // Solid structural ridge rafters (including dx = -1..0 directly above indoor lantern!)
                setIfInChunk(level, writeBox, dx, 8, -1, gableCap ? aegisStone : logX);
            }
        }

        // 5. Leeward South Porch, Half-Slab Steps & East Connected Bristlecone Fence Dust-Break Enclosure
        // South Porch deck (dx = -3..+1, dz = 5..6, dy = 1) + Half-Slab Porch Steps (dz = 7, dy = 1)
        for (int dx = -3; dx <= 1; dx++) {
            for (int dz = 5; dz <= 6; dz++) {
                setIfInChunk(level, writeBox, dx, 0, dz, tuffBricks);
                setIfInChunk(level, writeBox, dx, 1, dz, planks);
            }
        }
        setIfInChunk(level, writeBox, -3, 2, 6, logY);
        setIfInChunk(level, writeBox, 1, 2, 6, logY);
        setIfInChunk(level, writeBox, -3, 2, 5, fence);
        setIfInChunk(level, writeBox, 1, 2, 5, fence);

        for (int dx = -2; dx <= 0; dx++) {
            setIfInChunk(level, writeBox, dx, 0, 7, polishedAndesite);
            setIfInChunk(level, writeBox, dx, 1, 7, pineSlabBot);
            setIfInChunk(level, writeBox, dx, 0, 8, polishedAndesite);
        }

        // East Connected Bristlecone Fence Dust-Break Enclosure (dx = 6..10, dz = -5..+4, 0 outdoor lanterns!)
        int[][] paddockPosts = {{6, -5}, {10, -5}, {10, 0}, {10, 4}, {6, 4}};
        for (int[] pp : paddockPosts) {
            setIfInChunk(level, writeBox, pp[0], 0, pp[1], tuffBricks);
            setIfInChunk(level, writeBox, pp[0], 1, pp[1], logY);
            setIfInChunk(level, writeBox, pp[0], 2, pp[1], logY);
            setIfInChunk(level, writeBox, pp[0], 3, pp[1], pineSlabBot);
        }
        for (int dx = 7; dx <= 9; dx++) {
            // North double-height wind-slat fence screen
            setIfInChunk(level, writeBox, dx, 1, -5, fence);
            setIfInChunk(level, writeBox, dx, 2, -5, fence);
            // South fence with open threshold gap at dx = 8 stepped with a half-slab
            if (dx == 8) {
                setIfInChunk(level, writeBox, dx, 0, 4, polishedAndesite);
                setIfInChunk(level, writeBox, dx, 0, 5, polishedAndesite);
                setIfInChunk(level, writeBox, dx, 1, 4, pineSlabBot);
            } else {
                setIfInChunk(level, writeBox, dx, 1, 4, fence);
            }
        }
        for (int dz = -4; dz <= 3; dz++) {
            if (dz != 0) {
                setIfInChunk(level, writeBox, 10, 1, dz, fence);
                if (dz < 0) {
                    setIfInChunk(level, writeBox, 10, 2, dz, fence);
                }
            }
        }
        // Sheltered fodder/cargo barrels tucked against cabin wall inside paddock (unlit!)
        setIfInChunk(level, writeBox, 6, 1, -2, configureBarrel(pineBarrel, Direction.EAST));
        setIfInChunk(level, writeBox, 6, 1, -1, configureBarrel(pineBarrel, Direction.UP));

        // 6. Cozy Interior: Sifting Workbench, Indoor Wind-Baffle Lanterns & 2 Bristlecone Loot Chests
        // North-West Sifting Workbench Station (dx = -6..-3, dz = -5)
        BlockState barrelSouth = configureBarrel(pineBarrel, Direction.SOUTH);
        BlockState barrelUp = configureBarrel(pineBarrel, Direction.UP);
        setIfInChunk(level, writeBox, -6, 2, -5, barrelSouth);
        setIfInChunk(level, writeBox, -6, 3, -5, barrelUp);
        setIfInChunk(level, writeBox, -5, 2, -5, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, -4, 2, -5, Blocks.CAULDRON.defaultBlockState());
        setIfInChunk(level, writeBox, -3, 2, -5, barrelUp);

        // North-East Prospector Bunk & Specimen Shelf
        setIfInChunk(level, writeBox, 1, 2, -5, barrelSouth);
        setIfInChunk(level, writeBox, 2, 2, -5, pineSlabBot);
        setIfInChunk(level, writeBox, 3, 2, -5, configureStair(pineStairs, Direction.EAST, Half.BOTTOM));

        // Potted alpine flora on interior side counters
        setIfInChunk(level, writeBox, -6, 2, -2, pineSlabTop);
        setIfInChunk(level, writeBox, -6, 3, -2, pottedSapling.defaultBlockState());
        setIfInChunk(level, writeBox, 4, 2, -2, pineSlabTop);
        setIfInChunk(level, writeBox, 4, 3, -2, pottedOrchid.defaultBlockState());

        // Strictly Indoor Wind-Baffle Lanterns (under solid cabin roof & ridge rafters — 0 outdoor lights!)
        setIfInChunk(level, writeBox, -1, 2, -1, polishedAndesite);
        setIfInChunk(level, writeBox, -1, 3, -1, indoorWindLantern);
        setIfInChunk(level, writeBox, 4, 2, -5, tuffBricks);
        setIfInChunk(level, writeBox, 4, 3, -5, indoorWindLantern);

        // 2 Bristlecone Pine Loot Chests
        placeLootChest(level, writeBox, random, pineChest, getSiftingBenchChestPos(), Direction.EAST);
        placeLootChest(level, writeBox, random, pineChest, getBunkSupplyChestPos(), Direction.WEST);

        // 7. Connect all Bristlecone Pine porch & dust-break enclosure fences cleanly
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

    private static BlockState configureTrapdoor(Block block, Direction facing, Half half, boolean open) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(TrapDoorBlock.FACING)) {
            st = st.setValue(TrapDoorBlock.FACING, facing);
        }
        if (st.hasProperty(TrapDoorBlock.HALF)) {
            st = st.setValue(TrapDoorBlock.HALF, half);
        }
        if (st.hasProperty(TrapDoorBlock.OPEN)) {
            st = st.setValue(TrapDoorBlock.OPEN, open);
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
