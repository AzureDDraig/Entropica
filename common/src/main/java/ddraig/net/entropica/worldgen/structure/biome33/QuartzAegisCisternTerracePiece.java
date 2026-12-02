package ddraig.net.entropica.worldgen.structure.biome33;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.DilutedEssenceFluidBlockEntity;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Programmatic 3D generator for Biome #33 ({@code 3.33 Blood-Stone Ridges}) Approved Structure B:
 * {@code Quartz-Striped Aegis Terrace & Cistern}
 * ({@code 26 x 24} orthogonal footprint: {@code dx = -13..+12, dy = -10..+11, dz = -12..+11}).
 *
 * <ul>
 *   <li>Sunken courtyard built in striking alternating horizontal courses of
 *       {@code entropica:sanguine_clay_bricks}, {@link Blocks#SMOOTH_QUARTZ}, and
 *       {@code entropica:aegis_plated_stone}, framed by a {@code sanguine_pine_planks} perimeter
 *       walkway, half-slab steps, and multi-block connected {@code sanguine_pine_fence} balustrades
 *       ({@code 0} outdoor lanterns!).</li>
 *   <li>Two symmetric open stone runnel channels filled with {@link Blocks#WATER} source blocks
 *       (automatically tinted {@code #5E141E} crimson by Biome #33) and topped with
 *       {@code entropica:sanguine_lily} pads.</li>
 *   <li>Central enclosed {@link Blocks#SMOOTH_QUARTZ} &amp; {@code aegis_plated_stone} skylight
 *       pavilion roofed with {@code entropica:blood_glass} &amp; {@code entropica:aegis_glass}
 *       skylights, housing an indoor {@code entropica:crimson_tide_lantern} and a recessed
 *       {@code 3x3} basin of {@link EssenceType#BLOOD}-typed
 *       {@code entropica:diluted_essence_fluid_block} charged to {@code 8}.</li>
 *   <li>Covered north alchemical study alcove with {@link Blocks#BREWING_STAND},
 *       {@link Blocks#CAULDRON}, {@code sanguine_pine_barrel} racks, indoor
 *       {@code entropica:aegis_scree_lantern}s, and {@code 2} {@code sanguine_pine_chest} loot chests.</li>
 * </ul>
 */
public class QuartzAegisCisternTerracePiece extends StructurePiece {

    private static final ResourceLocation SANGUINE_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_log");
    private static final ResourceLocation STRIPPED_SANGUINE_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_sanguine_pine_log");
    private static final ResourceLocation SANGUINE_PINE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_planks");
    private static final ResourceLocation SANGUINE_PINE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_slab");
    private static final ResourceLocation SANGUINE_PINE_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_fence");
    private static final ResourceLocation SANGUINE_PINE_DOOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_door");
    private static final ResourceLocation SANGUINE_PINE_BARREL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_barrel");
    private static final ResourceLocation SANGUINE_PINE_CHEST_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_chest");

    private static final ResourceLocation SANGUINE_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_stone");
    private static final ResourceLocation SANGUINE_CLAY_BRICKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_clay_bricks");
    private static final ResourceLocation SANGUINE_CLAY_BRICK_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_clay_brick_slab");
    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation AEGIS_QUARTZ_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_block");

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

    private static final ResourceLocation SANGUINE_LILY_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_lily");
    private static final ResourceLocation DILUTED_ESSENCE_FLUID_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "diluted_essence_fluid_block");

    private static final ResourceLocation POTTED_SANGUINE_PINE_SAPLING_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_sanguine_pine_sapling");
    private static final ResourceLocation POTTED_SANGUINE_CHALICE_BLOOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_sanguine_chalice_bloom");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/quartz_aegis_cistern_terrace")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public QuartzAegisCisternTerracePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 10,
                originZ - 12,
                originX + 12,
                baseY + 11,
                originZ + 11
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public QuartzAegisCisternTerracePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 10);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 12);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_aegis_cistern_terrace_piece"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestStudyChestPos() {
        return new BlockPos(this.originX - 7, this.baseY + 1, this.originZ - 8);
    }

    public BlockPos getEastStudyChestPos() {
        return new BlockPos(this.originX + 7, this.baseY + 1, this.originZ - 8);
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
        Block pineSlab = resolveBlock(SANGUINE_PINE_SLAB_ID, Blocks.CRIMSON_SLAB);
        Block pineFence = resolveBlock(SANGUINE_PINE_FENCE_ID, Blocks.CRIMSON_FENCE);
        Block pineDoor = resolveBlock(SANGUINE_PINE_DOOR_ID, Blocks.CRIMSON_DOOR);
        Block pineBarrel = resolveBlock(SANGUINE_PINE_BARREL_ID, Blocks.BARREL);
        Block pineChest = resolveBlock(SANGUINE_PINE_CHEST_ID, Blocks.CHEST);

        Block sanguineStoneBlock = resolveBlock(SANGUINE_STONE_ID, Blocks.RED_TERRACOTTA);
        Block clayBricksBlock = resolveBlock(SANGUINE_CLAY_BRICKS_ID, Blocks.RED_NETHER_BRICKS);
        Block clayBrickSlabBlock = resolveBlock(SANGUINE_CLAY_BRICK_SLAB_ID, Blocks.RED_NETHER_BRICK_SLAB);
        Block aegisStoneBlock = resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.POLISHED_DEEPSLATE);
        Block aegisQuartzBlock = resolveBlock(AEGIS_QUARTZ_BLOCK_ID, Blocks.QUARTZ_BLOCK);

        Block bloodGlassBlock = resolveBlock(BLOOD_GLASS_ID, Blocks.RED_STAINED_GLASS);
        Block bloodPaneBlock = resolveBlock(BLOOD_GLASS_PANE_ID, Blocks.RED_STAINED_GLASS_PANE);
        Block aegisGlassBlock = resolveBlock(AEGIS_GLASS_ID, Blocks.CYAN_STAINED_GLASS);
        Block aegisPaneBlock = resolveBlock(AEGIS_GLASS_PANE_ID, Blocks.CYAN_STAINED_GLASS_PANE);

        Block crimsonLanternBlock = resolveBlock(CRIMSON_TIDE_LANTERN_ID, Blocks.LANTERN);
        Block screeLanternBlock = resolveBlock(AEGIS_SCREE_LANTERN_ID, Blocks.SOUL_LANTERN);

        Block sanguineLilyBlock = resolveBlock(SANGUINE_LILY_ID, Blocks.LILY_PAD);
        Block essenceFluidBlock = resolveBlock(DILUTED_ESSENCE_FLUID_BLOCK_ID, Blocks.WATER);

        Block pottedSapling = resolveBlock(POTTED_SANGUINE_PINE_SAPLING_ID, Blocks.POTTED_CRIMSON_ROOTS);
        Block pottedChalice = resolveBlock(POTTED_SANGUINE_CHALICE_BLOOM_ID, Blocks.POTTED_POPPY);

        BlockState logY = axisLog(pineLog, Direction.Axis.Y);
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
        BlockState aegisQuartz = aegisQuartzBlock.defaultBlockState();
        BlockState smoothQuartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState smoothQuartzSlabBot = configureSlab(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM);
        BlockState calcite = Blocks.CALCITE.defaultBlockState();

        BlockState bloodGlass = nonWaterlogged(bloodGlassBlock.defaultBlockState());
        BlockState aegisGlass = nonWaterlogged(aegisGlassBlock.defaultBlockState());
        BlockState bloodPaneEW = configurePane(bloodPaneBlock, Direction.Axis.X);
        BlockState aegisPaneEW = configurePane(aegisPaneBlock, Direction.Axis.X);

        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState sanguineLily = nonWaterlogged(sanguineLilyBlock.defaultBlockState());
        BlockState essenceFluidState = essenceFluidBlock.defaultBlockState();

        BlockState hangingCrimsonLantern = configureLantern(crimsonLanternBlock, true);
        BlockState standingScreeLantern = configureLantern(screeLanternBlock, false);
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Clear air envelope (dy = 1..11) + grounded deep masonry plinth (dy = -10..0) across 26 x 24 footprint
        for (int dx = -13; dx <= 12; dx++) {
            for (int dz = -12; dz <= 11; dz++) {
                for (int dy = 1; dy <= 11; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }

                boolean outerSkirt = (dx == -13 || dz == -12 || dz == 11);
                for (int dy = -6; dy <= -1; dy++) {
                    BlockState deep;
                    if (outerSkirt) {
                        deep = ((dx + dz + dy) % 3 == 0) ? calcite : sanguineStone;
                    } else {
                        deep = switch (Math.floorMod(dy, 3)) {
                            case 0 -> clayBricks;
                            case 1 -> smoothQuartz;
                            default -> aegisStone;
                        };
                    }
                    setIfInChunk(level, writeBox, dx, dy, dz, deep);
                }

                fillFoundationDownward(level, writeBox, dx, -7, dz, outerSkirt ? sanguineStone : aegisStone);

                if (outerSkirt) {
                    BlockState skirtSurface = (dz == 11 && dx >= -2 && dx <= 2)
                            ? smoothQuartz
                            : (((dx + dz) % 4 == 0) ? calcite : sanguineStone);
                    setIfInChunk(level, writeBox, dx, 0, dz, skirtSurface);
                } else {
                    setIfInChunk(level, writeBox, dx, 0, dz, clayBricks);
                }
            }
        }

        // 2. Striped Horizontal Masonry Perimeter Walls (dx = -12..+12, dz = -11..+10, strictly 0 outdoor lanterns!)
        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -11; dz <= 10; dz++) {
                boolean wallN = (dz == -11);
                boolean wallS = (dz == 10);
                boolean wallW = (dx == -12);
                boolean wallE = (dx == 12);
                if (!wallN && !wallS && !wallW && !wallE) {
                    continue;
                }
                // South entrance gateway opening at dx = -1..+1, dz = 10
                if (wallS && dx >= -1 && dx <= 1) {
                    setIfInChunk(level, writeBox, dx, 0, dz, smoothQuartz);
                    continue;
                }

                boolean corner = (wallN || wallS) && (wallW || wallE);
                boolean portalPier = (wallS && (dx == -2 || dx == 2));
                boolean pilaster = corner || portalPier || (dx == -6 || dx == 0 || dx == 6) || (dz == -6 || dz == 0 || dz == 5);
                int topY = (corner || portalPier) ? 5 : (wallN ? 4 : 3);

                for (int dy = 1; dy <= topY; dy++) {
                    // Alternating horizontal masonry courses: clayBricks -> smoothQuartz -> aegisStone
                    BlockState stripe = switch (dy % 3) {
                        case 1 -> clayBricks;
                        case 2 -> smoothQuartz;
                        default -> aegisStone;
                    };
                    if (pilaster && (dy == 1 || dy == topY)) {
                        stripe = aegisStone;
                    }
                    setIfInChunk(level, writeBox, dx, dy, dz, stripe);
                }
                setIfInChunk(level, writeBox, dx, topY + 1, dz,
                        (corner || portalPier) ? smoothQuartzSlabBot : clayBrickSlabBot);
            }
        }

        // South Gateway Walkable Half-Slab Approach Steps (dx = -1..+1, dz = 11)
        for (int dx = -1; dx <= 1; dx++) {
            setIfInChunk(level, writeBox, dx, 0, 11, clayBricks);
            setIfInChunk(level, writeBox, dx, 1, 11, smoothQuartzSlabBot);
        }

        // 3. Sanguine Pine Perimeter Walkway (dy = 0) & Striped Sunken Courtyard (dy = -1)
        for (int dx = -11; dx <= 11; dx++) {
            for (int dz = -6; dz <= 9; dz++) {
                boolean walkway = (dx <= -10 || dx >= 10 || dz == -6 || dz >= 8);
                if (walkway) {
                    boolean innerCurb = (dx == -10 || dx == 10 || dz == -6 || dz == 8);
                    BlockState walkBlock = innerCurb ? ((dz == -6 || dz == 8) ? stripX : stripZ) : planks;
                    setIfInChunk(level, writeBox, dx, 0, dz, walkBlock);
                } else {
                    // Sunken Courtyard Floor at dy = -1 in striking horizontal/banded stripes
                    setIfInChunk(level, writeBox, dx, 0, dz, air);
                    BlockState courtCourse = switch (Math.floorMod(dz, 3)) {
                        case 0 -> clayBricks;
                        case 1 -> smoothQuartz;
                        default -> aegisStone;
                    };
                    setIfInChunk(level, writeBox, dx, -1, dz, courtCourse);
                }
            }
        }

        // Half-Slab Walkway Steps (dy = 0 Sanguine Pine Slab BOTTOM) descending smoothly to dy = -1 courtyard
        for (int dx = -1; dx <= 1; dx++) {
            setIfInChunk(level, writeBox, dx, 0, -5, pineSlabBot);
            setIfInChunk(level, writeBox, dx, 0, 7, pineSlabBot);
        }
        for (int dz = 0; dz <= 2; dz++) {
            setIfInChunk(level, writeBox, -9, 0, dz, pineSlabBot);
            setIfInChunk(level, writeBox, 9, 0, dz, pineSlabBot);
        }

        // Multi-Block Connected Sanguine Pine Fence Balustrades along raised walkway (dy = 1, 0 outdoor lanterns!)
        int[][] balustradePosts = {
                {-10, -6}, {-2, -6}, {2, -6}, {10, -6},
                {-10, -1}, {-10, 3}, {10, -1}, {10, 3},
                {-10, 8},  {-2, 8},  {2, 8},  {10, 8}
        };
        for (int[] bp : balustradePosts) {
            setIfInChunk(level, writeBox, bp[0], 1, bp[1], logY);
            setIfInChunk(level, writeBox, bp[0], 2, bp[1], smoothQuartzSlabBot);
        }
        for (int dx = -9; dx <= -3; dx++) {
            setIfInChunk(level, writeBox, dx, 1, -6, fence);
            setIfInChunk(level, writeBox, dx, 1, 8, fence);
        }
        for (int dx = 3; dx <= 9; dx++) {
            setIfInChunk(level, writeBox, dx, 1, -6, fence);
            setIfInChunk(level, writeBox, dx, 1, 8, fence);
        }
        for (int dz = -5; dz <= -2; dz++) {
            setIfInChunk(level, writeBox, -10, 1, dz, fence);
            setIfInChunk(level, writeBox, 10, 1, dz, fence);
        }
        for (int dz = 4; dz <= 7; dz++) {
            setIfInChunk(level, writeBox, -10, 1, dz, fence);
            setIfInChunk(level, writeBox, 10, 1, dz, fence);
        }

        // 4. OUTER TERRACE CHANNELS: Two Symmetric Recessed Open Red-Water Runnels + Sanguine Lily Pads!
        //    West Runnel Curb: dx = -8..-5, dz = -3..+5 (water: dx = -7..-6, dz = -2..+4)
        //    East Runnel Curb: dx = +5..+8, dz = -3..+5 (water: dx = +6..+7, dz = -2..+4)
        for (int sideSign : new int[]{-1, 1}) {
            int minX = (sideSign < 0) ? -8 : 5;
            int maxX = (sideSign < 0) ? -5 : 8;
            for (int dx = minX; dx <= maxX; dx++) {
                for (int dz = -3; dz <= 5; dz++) {
                    boolean rim = (dx == minX || dx == maxX || dz == -3 || dz == 5);
                    if (rim) {
                        setIfInChunk(level, writeBox, dx, -3, dz, sanguineStone);
                        setIfInChunk(level, writeBox, dx, -2, dz, clayBricks);
                        setIfInChunk(level, writeBox, dx, -1, dz,
                                ((dx + dz) & 1) == 0 ? smoothQuartz : aegisStone);
                    } else {
                        setIfInChunk(level, writeBox, dx, -3, dz,
                                ((dx + dz) & 1) == 0 ? smoothQuartz : clayBricks);
                        setIfInChunk(level, writeBox, dx, -2, dz, water);
                        setIfInChunk(level, writeBox, dx, -1, dz, air);
                        setIfInChunk(level, writeBox, dx, 0, dz, air);
                    }
                }
            }
        }
        // Place 2 Sanguine Lily pads floating on top of the open crimson-tinted water channels (dy = -1 above dy = -2 water)
        setIfInChunk(level, writeBox, -7, -1, 1, sanguineLily);
        setIfInChunk(level, writeBox, 7, -1, 1, sanguineLily);

        // 5. CENTRAL SKYLIGHT CISTERN PAVILION (dx = -3..+3, dz = -2..+4)
        //    Houses a recessed 3x3 basin (dx = -1..+1, dz = 0..+2, dy = -2) of BLOOD-typed Diluted Essence Fluid!
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -2; dz <= 4; dz++) {
                boolean outerWall = (Math.abs(dx) == 3 || dz == -2 || dz == 4);
                boolean innerRim = !outerWall && (Math.abs(dx) == 2 || dz == -1 || dz == 3);

                if (outerWall) {
                    setIfInChunk(level, writeBox, dx, -3, dz, aegisStone);
                    setIfInChunk(level, writeBox, dx, -2, dz, clayBricks);
                    setIfInChunk(level, writeBox, dx, -1, dz, aegisStone);
                } else if (innerRim) {
                    setIfInChunk(level, writeBox, dx, -3, dz, clayBricks);
                    setIfInChunk(level, writeBox, dx, -2, dz, aegisStone);
                    setIfInChunk(level, writeBox, dx, -1, dz, smoothQuartz);
                    setIfInChunk(level, writeBox, dx, 0, dz, air);
                } else {
                    // Recessed 3x3 Stone Basin (dx = -1..+1, dz = 0..+2): bed at dy = -3, Blood Essence Fluid at dy = -2
                    BlockState basinBed = (dx == 0 && dz == 1) ? aegisQuartz
                            : (((dx + dz) & 1) == 0 ? aegisStone : smoothQuartz);
                    setIfInChunk(level, writeBox, dx, -3, dz, basinBed);
                    placeBloodDilutedEssenceFluid(level, writeBox, dx, -2, dz, essenceFluidState);
                    setIfInChunk(level, writeBox, dx, -1, dz, air);
                    setIfInChunk(level, writeBox, dx, 0, dz, air);
                }
            }
        }

        // Enclosed Smooth Quartz & Aegis-Plated Stone Pavilion Walls (dy = 0..4)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -2; dz <= 4; dz++) {
                boolean wallX = (Math.abs(dx) == 3);
                boolean wallZ = (dz == -2 || dz == 4);
                if (!wallX && !wallZ) {
                    for (int dy = 1; dy <= 4; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                    continue;
                }
                boolean corner = wallX && wallZ;
                boolean southDoorway = (dz == 4 && dx == 0);
                boolean southDoorJamb = (dz == 4 && Math.abs(dx) == 1);

                for (int dy = 0; dy <= 4; dy++) {
                    if (southDoorway && dy <= 1) {
                        continue;
                    }
                    BlockState pw;
                    if (corner) {
                        pw = (dy % 2 == 0) ? aegisStone : smoothQuartz;
                    } else if (southDoorJamb && dy <= 2) {
                        pw = (dy == 1) ? smoothQuartz : aegisStone;
                    } else if (southDoorway && dy == 2) {
                        pw = smoothQuartz;
                    } else if (dy == 0) {
                        pw = clayBricks;
                    } else if (dy == 4) {
                        pw = ((dx + dz) & 1) == 0 ? smoothQuartz : aegisStone;
                    } else {
                        pw = ((dx + dy + dz) & 1) == 0 ? bloodGlass : aegisGlass;
                    }
                    setIfInChunk(level, writeBox, dx, dy, dz, pw);
                }
            }
        }
        // Seal South Cistern Pavilion Doorway (dx = 0, dy = 0..1, dz = 4)
        placeDoor(level, writeBox, pineDoor, 0, 0, 4, Direction.NORTH);

        // Pavilion Blood Glass & Aegis Glass Skylight Roof (dy = 5..6) + Solid Center Capstone
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -3; dz <= 5; dz++) {
                boolean eave = (Math.abs(dx) == 4 || dz == -3 || dz == 5);
                if (eave) {
                    setIfInChunk(level, writeBox, dx, 5, dz, smoothQuartzSlabBot);
                } else if (Math.abs(dx) == 3 || dz == -2 || dz == 4) {
                    setIfInChunk(level, writeBox, dx, 5, dz, ((dx + dz) & 1) == 0 ? aegisStone : clayBricks);
                } else if (Math.abs(dx) <= 1 && dz >= 0 && dz <= 2) {
                    // Open clerestory skylight well up to dy = 6 cap
                    setIfInChunk(level, writeBox, dx, 5, dz, air);
                } else {
                    setIfInChunk(level, writeBox, dx, 5, dz, ((dx + dz) & 1) == 0 ? bloodGlass : aegisGlass);
                }
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -1; dz <= 3; dz++) {
                boolean outerTrim = (Math.abs(dx) == 2 || dz == -1 || dz == 3);
                if (outerTrim) {
                    setIfInChunk(level, writeBox, dx, 6, dz, clayBrickSlabBot);
                } else if (dx == 0 && dz == 1) {
                    // Solid capstone directly supporting the indoor hanging Crimson Tide Lantern!
                    setIfInChunk(level, writeBox, dx, 6, dz, aegisStone);
                } else {
                    setIfInChunk(level, writeBox, dx, 6, dz, ((dx + dz) & 1) == 0 ? bloodGlass : aegisGlass);
                }
            }
        }
        // Strictly Indoor Crimson Tide Lantern hung inside the sealed pavilion beneath solid (0, 6, 1) capstone!
        setIfInChunk(level, writeBox, 0, 5, 1, hangingCrimsonLantern);

        // 6. Covered North Alchemical Study Alcove (dx = -8..+8, dz = -11..-7, dy = 0..5)
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -11; dz <= -7; dz++) {
                boolean wallX = (Math.abs(dx) == 8);
                boolean wallN = (dz == -11);
                boolean wallS = (dz == -7);
                boolean corner = wallX && (wallN || wallS);

                setIfInChunk(level, writeBox, dx, 0, dz,
                        (wallX || wallN || wallS) ? clayBricks : planks);

                for (int dy = 1; dy <= 4; dy++) {
                    if (wallS && dx == 0 && dy <= 2) {
                        continue; // Study doorway
                    }
                    if (corner) {
                        setIfInChunk(level, writeBox, dx, dy, dz, logY);
                    } else if (wallS && Math.abs(dx) == 1 && dy <= 3) {
                        setIfInChunk(level, writeBox, dx, dy, dz, logY);
                    } else if (wallS && (Math.abs(dx) == 4 || Math.abs(dx) == 5) && (dy == 2 || dy == 3)) {
                        setIfInChunk(level, writeBox, dx, dy, dz,
                                (Math.abs(dx) == 4) ? bloodPaneEW : aegisPaneEW);
                    } else if (wallN || wallS || wallX) {
                        BlockState ws = switch (dy) {
                            case 1 -> clayBricks;
                            case 2 -> smoothQuartz;
                            case 3 -> aegisStone;
                            default -> wallX ? stripZ : stripX;
                        };
                        setIfInChunk(level, writeBox, dx, dy, dz, ws);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                }

                // Covered Alchemical Study Roof at dy = 5 (skylight bays at dz = -9, solid rafters over lanterns!)
                boolean skylightBay = (dz == -9 && Math.abs(dx) >= 4 && Math.abs(dx) <= 6);
                BlockState roofBlock;
                if (wallX || wallN || wallS) {
                    roofBlock = ((dx + dz) & 1) == 0 ? clayBricks : smoothQuartz;
                } else if (skylightBay) {
                    roofBlock = (Math.abs(dx) == 5) ? bloodGlass : aegisGlass;
                } else {
                    roofBlock = (dz == -9) ? aegisStone : planks;
                }
                setIfInChunk(level, writeBox, dx, 5, dz, roofBlock);
            }
            // South eave slab overhang over north walkway
            setIfInChunk(level, writeBox, dx, 5, -6, pineSlabBot);
        }
        placeDoor(level, writeBox, pineDoor, 0, 1, -7, Direction.SOUTH);

        // Alchemical Study Furnishings, Brewing Stand / Cauldrons, Barrels, Indoor Aegis Scree Lanterns & 2 Chests
        BlockState barrelSouth = configureBarrel(pineBarrel, Direction.SOUTH);
        BlockState barrelUp = configureBarrel(pineBarrel, Direction.UP);
        setIfInChunk(level, writeBox, -7, 1, -10, barrelSouth);
        setIfInChunk(level, writeBox, -7, 2, -10, barrelUp);
        setIfInChunk(level, writeBox, -6, 1, -10, barrelSouth);

        setIfInChunk(level, writeBox, -2, 1, -10, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, -1, 1, -10, smoothQuartz);
        setIfInChunk(level, writeBox, -1, 2, -10, Blocks.BREWING_STAND.defaultBlockState());
        setIfInChunk(level, writeBox, 0, 1, -10, Blocks.CAULDRON.defaultBlockState());
        setIfInChunk(level, writeBox, 1, 1, -10, Blocks.CAULDRON.defaultBlockState());
        setIfInChunk(level, writeBox, 2, 1, -10, smoothQuartz);
        setIfInChunk(level, writeBox, 2, 2, -10, Blocks.BREWING_STAND.defaultBlockState());

        setIfInChunk(level, writeBox, 6, 1, -10, barrelSouth);
        setIfInChunk(level, writeBox, 7, 1, -10, barrelSouth);
        setIfInChunk(level, writeBox, 7, 2, -10, barrelUp);

        // Indoor potted flora
        setIfInChunk(level, writeBox, -5, 1, -10, pineSlabTop);
        setIfInChunk(level, writeBox, -5, 2, -10, pottedChalice.defaultBlockState());
        setIfInChunk(level, writeBox, 5, 1, -10, pineSlabTop);
        setIfInChunk(level, writeBox, 5, 2, -10, pottedSapling.defaultBlockState());

        // Strictly indoor Aegis Scree Lanterns under solid dy = 5 study roof!
        setIfInChunk(level, writeBox, -3, 1, -10, aegisStone);
        setIfInChunk(level, writeBox, -3, 2, -10, standingScreeLantern);
        setIfInChunk(level, writeBox, 3, 1, -10, aegisStone);
        setIfInChunk(level, writeBox, 3, 2, -10, standingScreeLantern);

        // 2 Sanguine Pine Loot Chests wired to chests/quartz_aegis_cistern_terrace
        placeLootChest(level, writeBox, random, pineChest, getWestStudyChestPos(), Direction.EAST);
        placeLootChest(level, writeBox, random, pineChest, getEastStudyChestPos(), Direction.WEST);

        // 7. Connect all Sanguine Pine walkway balustrades cleanly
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

    private void placeBloodDilutedEssenceFluid(
            WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState essenceFluidState
    ) {
        BlockPos fluidPos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (!writeBox.isInside(fluidPos)) {
            return;
        }
        level.setBlock(fluidPos, essenceFluidState, 2);
        if (level.getBlockEntity(fluidPos) instanceof DilutedEssenceFluidBlockEntity fluidBe) {
            fluidBe.setEssenceType(EssenceType.BLOOD);
            try {
                fluidBe.addCharge(8);
            } catch (Throwable ignored) {
                // Safe guard when @ExpectPlatform config is uninitialized in headless tests
            }
        }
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
