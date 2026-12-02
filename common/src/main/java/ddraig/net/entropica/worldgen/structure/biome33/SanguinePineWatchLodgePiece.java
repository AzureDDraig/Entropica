package ddraig.net.entropica.worldgen.structure.biome33;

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
import net.minecraft.world.level.block.CrossCollisionBlock;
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
 * Programmatic 3D generator for Biome #33 ({@code 3.33 Blood-Stone Ridges}) Approved Structure A:
 * {@code Sanguine-Pine Ridge Watch-Lodge}
 * ({@code 24 x 20} orthogonal footprint: {@code dx = -12..+11, dy = -10..+12, dz = -10..+9}).
 *
 * <ul>
 *   <li>Raised orthogonal foundation plinth of {@link Blocks#SMOOTH_QUARTZ},
 *       {@code entropica:aegis_plated_stone}, and {@code entropica:sanguine_stone} with
 *       {@code entropica:sanguine_clay_bricks} lower masonry courses extending cleanly downward into slopes.</li>
 *   <li>Steep-gabled alpine lodge built of {@code sanguine_pine_log}, {@code stripped_sanguine_pine_log},
 *       {@code sanguine_pine_planks}, {@code sanguine_pine_stairs}, and {@code sanguine_pine_slab},
 *       crowned with glowing ruby {@code entropica:blood_glass} skylight strips along the roof ridge
 *       and {@code entropica:aegis_glass_pane} / {@code entropica:blood_glass_pane} windows.</li>
 *   <li>Wraparound cliffside timber deck with multi-block connected {@code sanguine_pine_fence}
 *       railings ({@code 0} outdoor lanterns!) and {@code sanguine_pine_slab} half-slab entry steps.</li>
 *   <li>Warm sealed interior featuring indoor {@code crimson_tide_lantern} &amp; {@code aegis_scree_lantern}
 *       hung beneath solid ridge rafters, {@link Blocks#CRAFTING_TABLE}, {@link Blocks#STONECUTTER},
 *       {@code sanguine_pine_barrel} storage, potted {@code sanguine_chalice_bloom} /
 *       {@code sanguine_pine_sapling}, and {@code 2} {@code sanguine_pine_chest} loot chests.</li>
 * </ul>
 */
public class SanguinePineWatchLodgePiece extends StructurePiece {

    private static final ResourceLocation SANGUINE_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_log");
    private static final ResourceLocation STRIPPED_SANGUINE_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_sanguine_pine_log");
    private static final ResourceLocation SANGUINE_PINE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_planks");
    private static final ResourceLocation SANGUINE_PINE_STAIRS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_stairs");
    private static final ResourceLocation SANGUINE_PINE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_slab");
    private static final ResourceLocation SANGUINE_PINE_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_fence");
    private static final ResourceLocation SANGUINE_PINE_DOOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_door");
    private static final ResourceLocation SANGUINE_PINE_TRAPDOOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_trapdoor");
    private static final ResourceLocation SANGUINE_PINE_BARREL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_barrel");
    private static final ResourceLocation SANGUINE_PINE_CHEST_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_chest");

    private static final ResourceLocation SANGUINE_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_stone");
    private static final ResourceLocation SANGUINE_CLAY_BRICKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_clay_bricks");
    private static final ResourceLocation SANGUINE_CLAY_BRICK_STAIRS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_clay_brick_stairs");
    private static final ResourceLocation SANGUINE_CLAY_BRICK_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_clay_brick_slab");
    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");

    private static final ResourceLocation BLOOD_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blood_glass");
    private static final ResourceLocation BLOOD_GLASS_PANE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blood_glass_pane");
    private static final ResourceLocation AEGIS_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_glass");
    private static final ResourceLocation AEGIS_GLASS_PANE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_glass_pane");

    private static final ResourceLocation CRIMSON_TIDE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crimson_tide_lantern");
    private static final ResourceLocation AEGIS_SCREE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_scree_lantern");

    private static final ResourceLocation POTTED_SANGUINE_PINE_SAPLING_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_sanguine_pine_sapling");
    private static final ResourceLocation POTTED_SANGUINE_CHALICE_BLOOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_sanguine_chalice_bloom");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sanguine_pine_watch_lodge")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public SanguinePineWatchLodgePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 12,
                baseY - 10,
                originZ - 10,
                originX + 11,
                baseY + 12,
                originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public SanguinePineWatchLodgePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 12);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 10);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 10);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_watch_lodge_piece"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestWatchChestPos() {
        return new BlockPos(this.originX - 6, this.baseY + 2, this.originZ + 3);
    }

    public BlockPos getEastSupplyChestPos() {
        return new BlockPos(this.originX + 4, this.baseY + 2, this.originZ - 3);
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

        Block pineLog = resolveBlock(SANGUINE_PINE_LOG_ID, Blocks.CRIMSON_STEM);
        Block strippedLog = resolveBlock(STRIPPED_SANGUINE_PINE_LOG_ID, Blocks.STRIPPED_CRIMSON_STEM);
        Block pinePlanks = resolveBlock(SANGUINE_PINE_PLANKS_ID, Blocks.CRIMSON_PLANKS);
        Block pineStairs = resolveBlock(SANGUINE_PINE_STAIRS_ID, Blocks.CRIMSON_STAIRS);
        Block pineSlab = resolveBlock(SANGUINE_PINE_SLAB_ID, Blocks.CRIMSON_SLAB);
        Block pineFence = resolveBlock(SANGUINE_PINE_FENCE_ID, Blocks.CRIMSON_FENCE);
        Block pineDoor = resolveBlock(SANGUINE_PINE_DOOR_ID, Blocks.CRIMSON_DOOR);
        Block pineTrapdoor = resolveBlock(SANGUINE_PINE_TRAPDOOR_ID, Blocks.CRIMSON_TRAPDOOR);
        Block pineBarrel = resolveBlock(SANGUINE_PINE_BARREL_ID, Blocks.BARREL);
        Block pineChest = resolveBlock(SANGUINE_PINE_CHEST_ID, Blocks.CHEST);

        Block sanguineStoneBlock = resolveBlock(SANGUINE_STONE_ID, Blocks.RED_TERRACOTTA);
        Block clayBricksBlock = resolveBlock(SANGUINE_CLAY_BRICKS_ID, Blocks.RED_NETHER_BRICKS);
        Block clayBrickStairsBlock = resolveBlock(SANGUINE_CLAY_BRICK_STAIRS_ID, Blocks.RED_NETHER_BRICK_STAIRS);
        Block clayBrickSlabBlock = resolveBlock(SANGUINE_CLAY_BRICK_SLAB_ID, Blocks.RED_NETHER_BRICK_SLAB);
        Block aegisStoneBlock = resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.POLISHED_DEEPSLATE);

        Block bloodGlassBlock = resolveBlock(BLOOD_GLASS_ID, Blocks.RED_STAINED_GLASS);
        Block bloodPaneBlock = resolveBlock(BLOOD_GLASS_PANE_ID, Blocks.RED_STAINED_GLASS_PANE);
        Block aegisGlassBlock = resolveBlock(AEGIS_GLASS_ID, Blocks.CYAN_STAINED_GLASS);
        Block aegisPaneBlock = resolveBlock(AEGIS_GLASS_PANE_ID, Blocks.CYAN_STAINED_GLASS_PANE);

        Block crimsonLanternBlock = resolveBlock(CRIMSON_TIDE_LANTERN_ID, Blocks.LANTERN);
        Block screeLanternBlock = resolveBlock(AEGIS_SCREE_LANTERN_ID, Blocks.SOUL_LANTERN);

        Block pottedSapling = resolveBlock(POTTED_SANGUINE_PINE_SAPLING_ID, Blocks.POTTED_CRIMSON_ROOTS);
        Block pottedChalice = resolveBlock(POTTED_SANGUINE_CHALICE_BLOOM_ID, Blocks.POTTED_POPPY);

        BlockState logY = axisLog(pineLog, Direction.Axis.Y);
        BlockState logX = axisLog(pineLog, Direction.Axis.X);
        BlockState stripX = axisLog(strippedLog, Direction.Axis.X);
        BlockState stripZ = axisLog(strippedLog, Direction.Axis.Z);
        BlockState planks = pinePlanks.defaultBlockState();
        BlockState pineSlabBot = configureSlab(pineSlab, SlabType.BOTTOM);
        BlockState pineSlabTop = configureSlab(pineSlab, SlabType.TOP);
        BlockState fence = nonWaterlogged(pineFence.defaultBlockState());

        BlockState sanguineStone = sanguineStoneBlock.defaultBlockState();
        BlockState clayBricks = clayBricksBlock.defaultBlockState();
        BlockState clayBrickSlabBot = configureSlab(clayBrickSlabBlock, SlabType.BOTTOM);
        BlockState aegisStone = aegisStoneBlock.defaultBlockState();
        BlockState smoothQuartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState smoothQuartzSlabBot = configureSlab(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM);
        BlockState calcite = Blocks.CALCITE.defaultBlockState();

        BlockState bloodGlass = nonWaterlogged(bloodGlassBlock.defaultBlockState());
        BlockState aegisGlass = nonWaterlogged(aegisGlassBlock.defaultBlockState());
        BlockState bloodPaneEW = configurePane(bloodPaneBlock, Direction.Axis.X);
        BlockState aegisPaneEW = configurePane(aegisPaneBlock, Direction.Axis.X);
        BlockState bloodPaneNS = configurePane(bloodPaneBlock, Direction.Axis.Z);
        BlockState aegisPaneNS = configurePane(aegisPaneBlock, Direction.Axis.Z);

        BlockState hangingCrimsonLantern = configureLantern(crimsonLanternBlock, true);
        BlockState standingCrimsonLantern = configureLantern(crimsonLanternBlock, false);
        BlockState hangingScreeLantern = configureLantern(screeLanternBlock, true);
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Clear air envelope (dy = 1..12) + grounded striped plinth foundation (dy = -10..0) across 24 x 20 footprint
        for (int dx = -12; dx <= 11; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                for (int dy = 1; dy <= 12; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }

                boolean corePlinth = (dx >= -10 && dx <= 8 && dz >= -8 && dz <= 7);
                boolean pierColumn = corePlinth && (dx == -10 || dx == -7 || dx == -1 || dx == 5 || dx == 8)
                        && (dz == -8 || dz == -6 || dz == 0 || dz == 4 || dz == 7);

                for (int dy = -6; dy <= -1; dy++) {
                    BlockState foundationState;
                    if (pierColumn) {
                        foundationState = (dy == -2) ? smoothQuartz : aegisStone;
                    } else if (corePlinth) {
                        foundationState = switch (Math.floorMod(dy, 3)) {
                            case 0 -> clayBricks;
                            case 1 -> smoothQuartz;
                            default -> sanguineStone;
                        };
                    } else {
                        foundationState = ((dx + dz + dy) % 4 == 0) ? calcite : sanguineStone;
                    }
                    setIfInChunk(level, writeBox, dx, dy, dz, foundationState);
                }

                // Extend foundation columns downward to dy = -10 so cliffside overhangs never float
                BlockState deepColumn = pierColumn ? aegisStone : (corePlinth ? sanguineStone : calcite);
                fillFoundationDownward(level, writeBox, dx, -7, dz, deepColumn);

                // Surface course at dy = 0
                BlockState dy0State;
                if (dx >= -7 && dx <= 5 && dz >= -6 && dz <= 4) {
                    dy0State = ((dx + dz) & 1) == 0 ? clayBricks : smoothQuartz;
                } else if (dx >= -10 && dx <= 8 && dz >= -6 && dz <= 7) {
                    dy0State = pierColumn ? aegisStone : ((dz & 1) == 0 ? smoothQuartz : clayBricks);
                } else if (dx >= -7 && dx <= 5 && (dz == -8 || dz == -7)) {
                    dy0State = (dz == -8) ? aegisStone : smoothQuartz;
                } else if (dx >= -2 && dx <= 0 && dz >= 8 && dz <= 9) {
                    dy0State = smoothQuartz;
                } else {
                    dy0State = ((dx * 3 + dz) % 5 == 0) ? calcite : sanguineStone;
                }
                setIfInChunk(level, writeBox, dx, 0, dz, dy0State);
            }
        }

        // 2. Raised Lodge Floor & Wraparound Cliffside Timber Deck (dy = 1) + Half-Slab Entry Steps
        // Wraparound cliffside timber deck wraps West (dx = -10..-8), South (dz = 5..7), and East (dx = 6..8)
        for (int dx = -10; dx <= 8; dx++) {
            for (int dz = -6; dz <= 7; dz++) {
                boolean insideLodgeFootprint = (dx >= -7 && dx <= 5 && dz >= -6 && dz <= 4);
                if (insideLodgeFootprint) {
                    boolean lodgeRim = (dx == -7 || dx == 5 || dz == -6 || dz == 4);
                    BlockState floorState = lodgeRim
                            ? clayBricks
                            : (dx == -1 ? stripZ : (dz == -1 ? stripX : planks));
                    setIfInChunk(level, writeBox, dx, 1, dz, floorState);
                } else {
                    boolean outerEdgeX = (dx == -10 || dx == 8);
                    boolean outerEdgeZ = (dz == -6 || dz == 7);
                    BlockState deckState;
                    if (outerEdgeX && outerEdgeZ) {
                        deckState = aegisStone;
                    } else if (outerEdgeZ) {
                        deckState = stripX;
                    } else if (outerEdgeX) {
                        deckState = stripZ;
                    } else {
                        deckState = planks;
                    }
                    setIfInChunk(level, writeBox, dx, 1, dz, deckState);
                }
            }
        }

        // North Ridge Masonry Apron & Half-Slab Steps (dx = -7..+5, dz = -8..-7)
        for (int dx = -7; dx <= 5; dx++) {
            BlockState coping = (dx == -7 || dx == -1 || dx == 5) ? aegisStone : clayBrickSlabBot;
            setIfInChunk(level, writeBox, dx, 1, -7, smoothQuartz);
            setIfInChunk(level, writeBox, dx, 1, -8, coping);
        }

        // South Walkable Half-Slab Entry Steps (dx = -2..-1, dz = 8..9) onto dy = 1 wraparound deck
        for (int dx = -3; dx <= 0; dx++) {
            boolean cheek = (dx == -3 || dx == 0);
            if (cheek) {
                setIfInChunk(level, writeBox, dx, 1, 8, clayBricks);
                setIfInChunk(level, writeBox, dx, 1, 9, smoothQuartzSlabBot);
            } else {
                setIfInChunk(level, writeBox, dx, 1, 8, pineSlabBot);
                setIfInChunk(level, writeBox, dx, 0, 9, clayBricks);
                setIfInChunk(level, writeBox, dx, 1, 9, smoothQuartzSlabBot);
            }
        }

        // Multi-Block Connected Sanguine Pine Fence Deck Railings (dy = 2, strictly 0 outdoor lanterns!)
        int[][] deckNewelPosts = {
                {-10, -6}, {-10, 0}, {-10, 7},
                {-3, 7},   {0, 7},   {8, 7},
                {8, 0},    {8, -6}
        };
        for (int[] post : deckNewelPosts) {
            setIfInChunk(level, writeBox, post[0], 2, post[1], logY);
            setIfInChunk(level, writeBox, post[0], 3, post[1], smoothQuartzSlabBot);
        }
        // South deck fence runs: dx = -9..-4 (6 contiguous) & dx = 1..7 (7 contiguous)
        for (int dx = -9; dx <= -4; dx++) {
            setIfInChunk(level, writeBox, dx, 2, 7, fence);
        }
        for (int dx = 1; dx <= 7; dx++) {
            setIfInChunk(level, writeBox, dx, 2, 7, fence);
        }
        // West & East cliffside deck fence runs: dz = -5..-1 (5 contiguous) & dz = 1..6 (6 contiguous)
        for (int dz = -5; dz <= -1; dz++) {
            setIfInChunk(level, writeBox, -10, 2, dz, fence);
            setIfInChunk(level, writeBox, 8, 2, dz, fence);
        }
        for (int dz = 1; dz <= 6; dz++) {
            setIfInChunk(level, writeBox, -10, 2, dz, fence);
            setIfInChunk(level, writeBox, 8, 2, dz, fence);
        }
        // North deck return rails: dx = -9..-8 (2 contiguous) & dx = 6..7 (2 contiguous)
        setIfInChunk(level, writeBox, -9, 2, -6, fence);
        setIfInChunk(level, writeBox, -8, 2, -6, fence);
        setIfInChunk(level, writeBox, 6, 2, -6, fence);
        setIfInChunk(level, writeBox, 7, 2, -6, fence);

        // 3. Steep-Gabled Alpine Lodge Walls (dx = -7..+5, dz = -6..+4, dy = 2..5)
        for (int dy = 2; dy <= 5; dy++) {
            for (int dx = -7; dx <= 5; dx++) {
                BlockState baseCourse = (dy == 2)
                        ? (((dx & 1) == 0) ? clayBricks : smoothQuartz)
                        : (dy == 5 ? stripX : planks);
                setIfInChunk(level, writeBox, dx, dy, -6, baseCourse);
                setIfInChunk(level, writeBox, dx, dy, 4, baseCourse);
            }
            for (int dz = -6; dz <= 4; dz++) {
                BlockState baseCourse = (dy == 2)
                        ? (((dz & 1) == 0) ? clayBricks : smoothQuartz)
                        : (dy == 5 ? stripZ : planks);
                setIfInChunk(level, writeBox, -7, dy, dz, baseCourse);
                setIfInChunk(level, writeBox, 5, dy, dz, baseCourse);
            }
        }

        // Upright Sanguine Pine Log structural columns with Aegis-Plated Stone corner plinths
        int[] cornerXs = {-7, 5};
        int[] cornerZs = {-6, 4};
        for (int cx : cornerXs) {
            for (int cz : cornerZs) {
                setIfInChunk(level, writeBox, cx, 2, cz, aegisStone);
                for (int dy = 3; dy <= 5; dy++) {
                    setIfInChunk(level, writeBox, cx, dy, cz, logY);
                }
            }
        }
        for (int dy = 2; dy <= 5; dy++) {
            setIfInChunk(level, writeBox, -1, dy, -6, logY);
            setIfInChunk(level, writeBox, -7, dy, -1, logY);
        }

        // Glazed Aegis Glass Pane & Blood Glass Pane Alpine Windows (dy = 3..4)
        for (int dy = 3; dy <= 4; dy++) {
            // South front windows
            setIfInChunk(level, writeBox, -5, dy, 4, aegisPaneEW);
            setIfInChunk(level, writeBox, -4, dy, 4, bloodPaneEW);
            setIfInChunk(level, writeBox, 2, dy, 4, bloodPaneEW);
            setIfInChunk(level, writeBox, 3, dy, 4, aegisPaneEW);
            // North ridge windows
            setIfInChunk(level, writeBox, -5, dy, -6, aegisPaneEW);
            setIfInChunk(level, writeBox, -4, dy, -6, bloodPaneEW);
            setIfInChunk(level, writeBox, 2, dy, -6, bloodPaneEW);
            setIfInChunk(level, writeBox, 3, dy, -6, aegisPaneEW);
            // West deck windows
            setIfInChunk(level, writeBox, -7, dy, -4, bloodPaneNS);
            setIfInChunk(level, writeBox, -7, dy, -3, aegisPaneNS);
            setIfInChunk(level, writeBox, -7, dy, 1, aegisPaneNS);
            setIfInChunk(level, writeBox, -7, dy, 2, bloodPaneNS);
            // East overlook windows
            setIfInChunk(level, writeBox, 5, dy, -4, aegisPaneNS);
            setIfInChunk(level, writeBox, 5, dy, -3, bloodPaneNS);
            setIfInChunk(level, writeBox, 5, dy, 1, bloodPaneNS);
            setIfInChunk(level, writeBox, 5, dy, 2, aegisPaneNS);
        }

        // Main South Lodge Door (dx = -1, dy = 2..3, dz = 4) + Side East Overlook Door (dx = 5, dy = 2..3, dz = -1)
        for (int dy = 2; dy <= 4; dy++) {
            setIfInChunk(level, writeBox, -2, dy, 4, logY);
            setIfInChunk(level, writeBox, 0, dy, 4, logY);
            setIfInChunk(level, writeBox, 5, dy, -2, logY);
            setIfInChunk(level, writeBox, 5, dy, 0, logY);
        }
        placeDoor(level, writeBox, pineDoor, -1, 2, 4, Direction.NORTH);
        setIfInChunk(level, writeBox, -1, 4, 4, configureTrapdoor(pineTrapdoor, Direction.SOUTH, Half.BOTTOM, false));
        placeDoor(level, writeBox, pineDoor, 5, 2, -1, Direction.WEST);
        setIfInChunk(level, writeBox, 5, 4, -1, configureTrapdoor(pineTrapdoor, Direction.EAST, Half.BOTTOM, false));

        // 4. Steep-Gabled Sanguine Pine Roof (dy = 6..10) + Glowing Ruby Blood Glass Ridge Skylight Strips
        BlockState pineStairSouth = configureStair(pineStairs, Direction.SOUTH, Half.BOTTOM);
        BlockState pineStairNorth = configureStair(pineStairs, Direction.NORTH, Half.BOTTOM);
        BlockState brickStairSouth = configureStair(clayBrickStairsBlock, Direction.SOUTH, Half.BOTTOM);
        BlockState brickStairNorth = configureStair(clayBrickStairsBlock, Direction.NORTH, Half.BOTTOM);

        // Eave overhang course at dy = 5 (dz = -7 & dz = +5)
        for (int dx = -8; dx <= 6; dx++) {
            boolean gableBarge = (dx == -8 || dx == 6);
            setIfInChunk(level, writeBox, dx, 5, -7, gableBarge ? clayBrickSlabBot : pineSlabTop);
            setIfInChunk(level, writeBox, dx, 5, 5, gableBarge ? clayBrickSlabBot : pineSlabTop);
        }

        // Roof Pitch Course 1 (dy = 6, span dz = -6..+4, bargeboards at dx = -8 & dx = +6)
        for (int dx = -8; dx <= 6; dx++) {
            boolean gableBarge = (dx == -8 || dx == 6);
            boolean gableWall = (dx == -7 || dx == 5);
            setIfInChunk(level, writeBox, dx, 6, -6, gableBarge ? brickStairSouth : pineStairSouth);
            setIfInChunk(level, writeBox, dx, 6, 4, gableBarge ? brickStairNorth : pineStairNorth);
            if (!gableBarge) {
                setIfInChunk(level, writeBox, dx, 6, -5, planks);
                setIfInChunk(level, writeBox, dx, 6, 3, planks);
                if (gableWall) {
                    for (int dz = -4; dz <= 2; dz++) {
                        BlockState gw = (Math.abs(dz + 1) <= 1) ? aegisGlass : planks;
                        setIfInChunk(level, writeBox, dx, 6, dz, gw);
                    }
                }
            }
        }

        // Roof Pitch Course 2 (dy = 7, span dz = -5..+3)
        for (int dx = -8; dx <= 6; dx++) {
            boolean gableBarge = (dx == -8 || dx == 6);
            boolean gableWall = (dx == -7 || dx == 5);
            setIfInChunk(level, writeBox, dx, 7, -5, gableBarge ? brickStairSouth : pineStairSouth);
            setIfInChunk(level, writeBox, dx, 7, 3, gableBarge ? brickStairNorth : pineStairNorth);
            if (!gableBarge) {
                setIfInChunk(level, writeBox, dx, 7, -4, stripX);
                setIfInChunk(level, writeBox, dx, 7, 2, stripX);
                if (gableWall) {
                    for (int dz = -3; dz <= 1; dz++) {
                        BlockState gw = (dz == -1) ? bloodGlass : planks;
                        setIfInChunk(level, writeBox, dx, 7, dz, gw);
                    }
                }
            }
        }

        // Roof Pitch Course 3 (dy = 8, span dz = -4..+2)
        for (int dx = -8; dx <= 6; dx++) {
            boolean gableBarge = (dx == -8 || dx == 6);
            boolean gableWall = (dx == -7 || dx == 5);
            setIfInChunk(level, writeBox, dx, 8, -4, gableBarge ? brickStairSouth : pineStairSouth);
            setIfInChunk(level, writeBox, dx, 8, 2, gableBarge ? brickStairNorth : pineStairNorth);
            if (!gableBarge) {
                setIfInChunk(level, writeBox, dx, 8, -3, planks);
                setIfInChunk(level, writeBox, dx, 8, 1, planks);
                if (gableWall) {
                    setIfInChunk(level, writeBox, dx, 8, -2, planks);
                    setIfInChunk(level, writeBox, dx, 8, -1, aegisGlass);
                    setIfInChunk(level, writeBox, dx, 8, 0, planks);
                }
            }
        }

        // Roof Pitch Course 4 (dy = 9, span dz = -3..+1) + Ruby Blood Glass Skylight Strips along dz = -2 & dz = 0
        for (int dx = -8; dx <= 6; dx++) {
            boolean gableBarge = (dx == -8 || dx == 6);
            boolean gableWall = (dx == -7 || dx == 5);
            boolean structuralRib = (dx == -4 || dx == -1 || dx == 2);
            setIfInChunk(level, writeBox, dx, 9, -3, gableBarge ? brickStairSouth : pineStairSouth);
            setIfInChunk(level, writeBox, dx, 9, 1, gableBarge ? brickStairNorth : pineStairNorth);
            if (!gableBarge) {
                if (gableWall) {
                    setIfInChunk(level, writeBox, dx, 9, -2, clayBricks);
                    setIfInChunk(level, writeBox, dx, 9, -1, smoothQuartz);
                    setIfInChunk(level, writeBox, dx, 9, 0, clayBricks);
                } else if (structuralRib) {
                    setIfInChunk(level, writeBox, dx, 9, -2, stripX);
                    setIfInChunk(level, writeBox, dx, 9, 0, stripX);
                } else {
                    setIfInChunk(level, writeBox, dx, 9, -2, bloodGlass);
                    setIfInChunk(level, writeBox, dx, 9, 0, bloodGlass);
                }
            }
        }

        // Roof Ridge Crest (dy = 10, dz = -1) with Ruby Blood Glass Skylight Strips & Solid Lantern Rafters
        for (int dx = -8; dx <= 6; dx++) {
            boolean gableFinial = (dx == -8 || dx == 6);
            boolean gableCap = (dx == -7 || dx == 5);
            boolean structuralRib = (dx == -4 || dx == -1 || dx == 2);
            if (gableFinial) {
                setIfInChunk(level, writeBox, dx, 10, -1, smoothQuartzSlabBot);
            } else if (gableCap) {
                setIfInChunk(level, writeBox, dx, 10, -1, aegisStone);
            } else if (structuralRib) {
                // Solid Sanguine Pine Log ridge rafters directly supporting indoor hanging lanterns!
                setIfInChunk(level, writeBox, dx, 10, -1, logX);
            } else {
                setIfInChunk(level, writeBox, dx, 10, -1, bloodGlass);
            }
        }

        // 5. Warm Sealed Interior: Indoor Lanterns, Workstations, Barrels, Potted Flora & 2 Loot Chests
        BlockState barrelSouth = configureBarrel(pineBarrel, Direction.SOUTH);
        BlockState barrelEast = configureBarrel(pineBarrel, Direction.EAST);
        BlockState barrelWest = configureBarrel(pineBarrel, Direction.WEST);
        BlockState barrelUp = configureBarrel(pineBarrel, Direction.UP);

        // North-West Mason & Timber Workbench
        setIfInChunk(level, writeBox, -6, 2, -5, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, -5, 2, -5, Blocks.STONECUTTER.defaultBlockState());
        setIfInChunk(level, writeBox, -3, 2, -5, barrelSouth);
        setIfInChunk(level, writeBox, -6, 2, -4, barrelEast);
        setIfInChunk(level, writeBox, -6, 3, -4, barrelUp);

        // North Hearth Plinth (Smooth Quartz & Aegis-Plated Stone, strictly indoor Crimson Tide Lantern!)
        setIfInChunk(level, writeBox, -2, 2, -5, aegisStone);
        setIfInChunk(level, writeBox, -1, 2, -5, smoothQuartz);
        setIfInChunk(level, writeBox, 0, 2, -5, aegisStone);
        setIfInChunk(level, writeBox, -1, 3, -5, standingCrimsonLantern);

        // North-East Watch-Bunk & Map Table
        setIfInChunk(level, writeBox, 2, 2, -5, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 3, 2, -5, pineSlabBot);
        setIfInChunk(level, writeBox, 4, 2, -5, configureStair(pineStairs, Direction.EAST, Half.BOTTOM));
        setIfInChunk(level, writeBox, 4, 2, -4, barrelWest);

        // Potted Sanguine Chalice Bloom & Sanguine Pine Sapling on indoor side counters
        setIfInChunk(level, writeBox, -6, 2, 0, pineSlabTop);
        setIfInChunk(level, writeBox, -6, 3, 0, pottedChalice.defaultBlockState());
        setIfInChunk(level, writeBox, 4, 2, 3, pineSlabTop);
        setIfInChunk(level, writeBox, 4, 3, 3, pottedSapling.defaultBlockState());

        // Strictly Indoor Hanging Lanterns under solid dy = 10 Sanguine Pine Log ridge rafters (0 outdoor lanterns!)
        setIfInChunk(level, writeBox, -4, 9, -1, hangingCrimsonLantern);
        setIfInChunk(level, writeBox, 2, 9, -1, hangingScreeLantern);

        // 2 Sanguine Pine Loot Chests wired to chests/sanguine_pine_watch_lodge
        placeLootChest(level, writeBox, random, pineChest, getWestWatchChestPos(), Direction.EAST);
        placeLootChest(level, writeBox, random, pineChest, getEastSupplyChestPos(), Direction.WEST);

        // 6. Connect all Sanguine Pine deck railings cleanly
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

    private void fillFoundationDownward(
            WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState state
    ) {
        int minDy = this.boundingBox.minY() - this.baseY;
        for (int dy = startDy; dy >= minDy; dy--) {
            BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
            if (!writeBox.isInside(pos)) {
                continue;
            }
            BlockState existing = level.getBlockState(pos);
            if (existing.isAir() || existing.canBeReplaced() || !existing.blocksMotion()) {
                level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            } else {
                break;
            }
        }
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

    private static BlockState configurePane(Block block, Direction.Axis wallAxis) {
        BlockState st = nonWaterlogged(block.defaultBlockState());
        if (wallAxis == Direction.Axis.X) {
            if (st.hasProperty(CrossCollisionBlock.EAST)) {
                st = st.setValue(CrossCollisionBlock.EAST, true);
            }
            if (st.hasProperty(CrossCollisionBlock.WEST)) {
                st = st.setValue(CrossCollisionBlock.WEST, true);
            }
        } else if (wallAxis == Direction.Axis.Z) {
            if (st.hasProperty(CrossCollisionBlock.NORTH)) {
                st = st.setValue(CrossCollisionBlock.NORTH, true);
            }
            if (st.hasProperty(CrossCollisionBlock.SOUTH)) {
                st = st.setValue(CrossCollisionBlock.SOUTH, true);
            }
        }
        return st;
    }

    private static BlockState configureBarrel(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BarrelBlock.FACING)) {
            st = st.setValue(BarrelBlock.FACING, facing);
        }
        return nonWaterlogged(st);
    }

    private static BlockState configureLantern(Block block, boolean hanging) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HANGING)) {
            st = st.setValue(BlockStateProperties.HANGING, hanging);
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
