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
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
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
 * Programmatic 3D generator for Biome #33 ({@code 3.33 Blood-Stone Ridges}) Approved Structure D:
 * {@code Sunken Sanguine-Quartz Reliquary & Monolith Ring}
 * ({@code 26 x 26} orthogonal footprint: {@code dx = -13..+12, dy = -10..+9, dz = -13..+12}).
 *
 * <ul>
 *   <li>Surface ({@code dy = 0..8}): Unlit ring of {@code 8} orthogonal standing monolith pillars
 *       built of striped {@link Blocks#SMOOTH_QUARTZ}, {@link Blocks#CALCITE},
 *       {@code entropica:sanguine_stone}, and {@code entropica:aegis_plated_stone} ({@code 0}
 *       outdoor lanterns!) framing a flush {@code 5x5} {@code entropica:blood_glass} &amp;
 *       {@code entropica:aegis_glass} skylight court and a covered stairwell entrance with
 *       walkable half-slab steps descending underground.</li>
 *   <li>Underground ({@code dy = -8..-1}): Fully excavated ({@code air}-cleared!) {@code 3}-room
 *       underground reliquary vault (central skylight sanctum + west sanguine archive + east aegis
 *       ward chamber) built of {@code entropica:sanguine_clay_bricks}, {@link Blocks#SMOOTH_QUARTZ},
 *       {@code entropica:aegis_plated_stone}, and {@code sanguine_pine_planks}/{@code sanguine_pine_log}
 *       beams, connected {@code sanguine_pine_fence} gallery rails, strictly indoor
 *       {@code crimson_tide_lantern} &amp; {@code aegis_scree_lantern} lighting,
 *       {@code entropica:aegis_quartz_cluster} accents, {@code sanguine_pine_door} doorways, and
 *       {@code 2} {@code sanguine_pine_chest} loot chests.</li>
 * </ul>
 */
public class SunkenSanguineReliquaryPiece extends StructurePiece {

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
    private static final ResourceLocation AEGIS_QUARTZ_CLUSTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_cluster");

    private static final ResourceLocation BLOOD_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blood_glass");
    private static final ResourceLocation AEGIS_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_glass");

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
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_sanguine_reliquary")
    );

    /** Symmetric 8-pillar orthogonal monolith ring (dx, dz, shaftHeight) — strictly 0 outdoor lanterns! */
    private static final int[][] STANDING_MONOLITHS = {
            {-4, -9, 6}, {4, -9, 6},
            {9, -4, 5},  {9, 4, 5},
            {4, 9, 5},   {-4, 9, 5},
            {-9, 4, 5},  {-9, -4, 6}
    };

    private final int originX;
    private final int baseY;
    private final int originZ;

    public SunkenSanguineReliquaryPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 10,
                originZ - 13,
                originX + 12,
                baseY + 9,
                originZ + 12
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public SunkenSanguineReliquaryPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 10);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 13);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_sanguine_reliquary_piece"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestArchiveChestPos() {
        return new BlockPos(this.originX - 9, this.baseY - 5, this.originZ);
    }

    public BlockPos getEastWardChestPos() {
        return new BlockPos(this.originX + 9, this.baseY - 5, this.originZ);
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
        Block aegisQuartzClusterBlock = resolveBlock(AEGIS_QUARTZ_CLUSTER_ID, Blocks.AMETHYST_CLUSTER);

        Block bloodGlassBlock = resolveBlock(BLOOD_GLASS_ID, Blocks.RED_STAINED_GLASS);
        Block aegisGlassBlock = resolveBlock(AEGIS_GLASS_ID, Blocks.CYAN_STAINED_GLASS);

        Block crimsonLanternBlock = resolveBlock(CRIMSON_TIDE_LANTERN_ID, Blocks.LANTERN);
        Block screeLanternBlock = resolveBlock(AEGIS_SCREE_LANTERN_ID, Blocks.SOUL_LANTERN);

        Block pottedSapling = resolveBlock(POTTED_SANGUINE_PINE_SAPLING_ID, Blocks.POTTED_CRIMSON_ROOTS);
        Block pottedChalice = resolveBlock(POTTED_SANGUINE_CHALICE_BLOOM_ID, Blocks.POTTED_POPPY);

        BlockState logY = axisLog(pineLog, Direction.Axis.Y);
        BlockState logX = axisLog(pineLog, Direction.Axis.X);
        BlockState stripX = axisLog(strippedLog, Direction.Axis.X);
        BlockState stripZ = axisLog(strippedLog, Direction.Axis.Z);
        BlockState planks = pinePlanks.defaultBlockState();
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

        BlockState clusterUp = configureCluster(aegisQuartzClusterBlock, Direction.UP);
        BlockState clusterDown = configureCluster(aegisQuartzClusterBlock, Direction.DOWN);

        BlockState standingCrimsonLantern = configureLantern(crimsonLanternBlock, false);
        BlockState hangingCrimsonLantern = configureLantern(crimsonLanternBlock, true);
        BlockState standingScreeLantern = configureLantern(screeLanternBlock, false);
        BlockState hangingScreeLantern = configureLantern(screeLanternBlock, true);
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Clear surface sky envelope (dy = 1..9) + solid subterranean vault casing (dy = -10..0) across 26 x 26 footprint
        for (int dx = -13; dx <= 12; dx++) {
            for (int dz = -13; dz <= 12; dz++) {
                for (int dy = 1; dy <= 9; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }

                boolean vaultCasing = (dx >= -11 && dx <= 11 && dz >= -6 && dz <= 12);
                for (int dy = -8; dy <= -1; dy++) {
                    BlockState deep = vaultCasing
                            ? ((dy >= -2 || dy == -8) ? aegisStone : (((dx + dy + dz) & 1) == 0 ? clayBricks : sanguineStone))
                            : (((dx + dy + dz) % 3 == 0) ? calcite : sanguineStone);
                    setIfInChunk(level, writeBox, dx, dy, dz, deep);
                }
                fillFoundationDownward(level, writeBox, dx, -9, dz, vaultCasing ? aegisStone : sanguineStone);

                double r = Math.hypot(dx, dz);
                BlockState surfaceTile;
                if (Math.abs(dx) <= 4 && Math.abs(dz) <= 4) {
                    surfaceTile = ((dx + dz) & 1) == 0 ? clayBricks : smoothQuartz;
                } else if (dx >= -2 && dx <= 2 && dz >= 4 && dz <= 12) {
                    surfaceTile = ((dx + dz) & 1) == 0 ? smoothQuartz : clayBricks;
                } else if (r >= 8.5D && r <= 10.6D) {
                    surfaceTile = switch (Math.floorMod(dx + dz, 3)) {
                        case 0 -> smoothQuartz;
                        case 1 -> aegisStone;
                        default -> clayBricks;
                    };
                } else if ((dx * 3 + dz) % 4 == 0) {
                    surfaceTile = calcite;
                } else {
                    surfaceTile = sanguineStone;
                }
                setIfInChunk(level, writeBox, dx, 0, dz, surfaceTile);
            }
        }

        // 2. Fully Excavated (air-cleared!) 3-Room Underground Reliquary Vault (dy = -8..-1)
        //    - Room 1 (Central Skylight Sanctum): dx = -4..+4, dz = -5..+5
        //    - Room 2 (West Sanguine Archive):    dx = -10..-5, dz = -4..+4
        //    - Room 3 (East Aegis Ward Chamber):  dx = +5..+10, dz = -4..+4

        // Room 1: Central Skylight Sanctum (dx = -4..+4, dz = -5..+5)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                boolean wallX = (Math.abs(dx) == 4);
                boolean wallZ = (Math.abs(dz) == 5);
                boolean corner = wallX && wallZ;

                // Sub-foundation at dy = -8
                setIfInChunk(level, writeBox, dx, -8, dz, aegisStone);

                if (wallX || wallZ) {
                    setIfInChunk(level, writeBox, dx, -7, dz, aegisStone);
                    setIfInChunk(level, writeBox, dx, -6, dz, clayBricks);
                    for (int dy = -5; dy <= -1; dy++) {
                        boolean southDoorOpening = (dz == 5 && dx == 0 && dy <= -4);
                        boolean sideDoorOpening = (wallX && dz == 0 && dy <= -4);
                        boolean southDoorJamb = (dz == 5 && Math.abs(dx) == 1 && dy <= -3);
                        boolean sideDoorJamb = (wallX && Math.abs(dz) == 1 && dy <= -3);

                        if (southDoorOpening || sideDoorOpening) {
                            setIfInChunk(level, writeBox, dx, dy, dz, air);
                        } else if (corner) {
                            setIfInChunk(level, writeBox, dx, dy, dz, (dy == -1) ? aegisStone : logY);
                        } else if (southDoorJamb || (dz == 5 && dx == 0 && dy == -3)) {
                            setIfInChunk(level, writeBox, dx, dy, dz, aegisStone);
                        } else if (sideDoorJamb || (wallX && dz == 0 && dy == -3)) {
                            setIfInChunk(level, writeBox, dx, dy, dz, logY);
                        } else if (dy == -1) {
                            setIfInChunk(level, writeBox, dx, dy, dz, wallZ ? stripX : stripZ);
                        } else {
                            BlockState course = switch (Math.floorMod(dy, 3)) {
                                case 0 -> clayBricks;
                                case 1 -> smoothQuartz;
                                default -> aegisStone;
                            };
                            setIfInChunk(level, writeBox, dx, dy, dz, course);
                        }
                    }
                } else {
                    boolean sunkenSanctumWell = (Math.abs(dx) <= 2 && Math.abs(dz) <= 2);
                    if (sunkenSanctumWell) {
                        // Sunken reliquary floor at dy = -7, fully excavated air dy = -6..-1 up to flush dy = 0 skylight!
                        BlockState wellFloor;
                        if (dx == 0 && dz == 0) {
                            wellFloor = aegisStone;
                        } else if (dx == 0 || dz == 0) {
                            wellFloor = smoothQuartz;
                        } else {
                            wellFloor = ((dx + dz) & 1) == 0 ? clayBricks : aegisQuartz;
                        }
                        setIfInChunk(level, writeBox, dx, -7, dz, wellFloor);
                        for (int dy = -6; dy <= -1; dy++) {
                            setIfInChunk(level, writeBox, dx, dy, dz, air);
                        }
                    } else {
                        // Raised Sanctum Gallery Ring at dy = -6, excavated air dy = -5..-2, solid ceiling soffit dy = -1
                        setIfInChunk(level, writeBox, dx, -7, dz, clayBricks);
                        BlockState galleryFloor = (dx == 0 || dz == 0) ? smoothQuartz : planks;
                        setIfInChunk(level, writeBox, dx, -6, dz, galleryFloor);
                        for (int dy = -5; dy <= -2; dy++) {
                            setIfInChunk(level, writeBox, dx, dy, dz, air);
                        }
                        BlockState galleryCeiling = (Math.abs(dx) == 3 && Math.abs(dz) <= 3)
                                ? stripZ
                                : ((Math.abs(dz) == 3) ? stripX : clayBricks);
                        setIfInChunk(level, writeBox, dx, -1, dz, galleryCeiling);
                    }
                }
            }
        }

        // Half-Slab Sanctum Gallery Steps (dy = -6 Smooth Quartz Slab BOTTOM) into dy = -7 sunken floor
        setIfInChunk(level, writeBox, 0, -6, 2, smoothQuartzSlabBot);
        setIfInChunk(level, writeBox, 0, -6, -2, smoothQuartzSlabBot);
        setIfInChunk(level, writeBox, -2, -6, 0, smoothQuartzSlabBot);
        setIfInChunk(level, writeBox, 2, -6, 0, smoothQuartzSlabBot);

        // Connected Sanguine Pine Fence Gallery Balustrades (dy = -5, 2 contiguous fences per span + log posts!)
        int[][] galleryPosts = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
        for (int[] gp : galleryPosts) {
            setIfInChunk(level, writeBox, gp[0], -5, gp[1], logY);
        }
        setIfInChunk(level, writeBox, -2, -5, -3, fence);
        setIfInChunk(level, writeBox, -1, -5, -3, fence);
        setIfInChunk(level, writeBox, 1, -5, -3, fence);
        setIfInChunk(level, writeBox, 2, -5, -3, fence);
        setIfInChunk(level, writeBox, -2, -5, 3, fence);
        setIfInChunk(level, writeBox, -1, -5, 3, fence);
        setIfInChunk(level, writeBox, 1, -5, 3, fence);
        setIfInChunk(level, writeBox, 2, -5, 3, fence);

        // Complete 2-block Sanguine Pine Doors sealing the 3 vault portals (dy = -5..-4)
        placeDoor(level, writeBox, pineDoor, 0, -5, 5, Direction.NORTH);
        placeDoor(level, writeBox, pineDoor, -4, -5, 0, Direction.EAST);
        placeDoor(level, writeBox, pineDoor, 4, -5, 0, Direction.WEST);

        // Rooms 2 & 3: West Sanguine Archive (dx = -10..-5) & East Aegis Ward Chamber (dx = +5..+10)
        for (int sideSign : new int[]{-1, 1}) {
            int minX = (sideSign < 0) ? -10 : 5;
            int maxX = (sideSign < 0) ? -5 : 10;
            int outerWallX = sideSign * 10;

            for (int dx = minX; dx <= maxX; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    boolean isOuterX = (dx == outerWallX);
                    boolean isWallZ = (Math.abs(dz) == 4);
                    boolean corner = isOuterX && isWallZ;

                    setIfInChunk(level, writeBox, dx, -8, dz, aegisStone);
                    setIfInChunk(level, writeBox, dx, -7, dz, (sideSign < 0) ? sanguineStone : aegisStone);

                    BlockState roomFloor;
                    if (isOuterX || isWallZ) {
                        roomFloor = (sideSign < 0) ? clayBricks : aegisStone;
                    } else if (dz == 0) {
                        roomFloor = smoothQuartz;
                    } else {
                        roomFloor = planks;
                    }
                    setIfInChunk(level, writeBox, dx, -6, dz, roomFloor);

                    // Solid vault ceiling at dy = -1 with Sanguine Pine Log structural cross-beams
                    BlockState roomCeiling;
                    if (isOuterX || isWallZ) {
                        roomCeiling = (sideSign < 0) ? clayBricks : aegisStone;
                    } else if (dz == 0 || Math.abs(dz) == 2) {
                        roomCeiling = logX;
                    } else {
                        roomCeiling = (sideSign < 0) ? clayBricks : smoothQuartz;
                    }
                    setIfInChunk(level, writeBox, dx, -1, dz, roomCeiling);

                    // Excavated interior air (dy = -5..-2) & striped masonry perimeter walls
                    for (int dy = -5; dy <= -2; dy++) {
                        if (corner) {
                            setIfInChunk(level, writeBox, dx, dy, dz, logY);
                        } else if (isOuterX || isWallZ) {
                            BlockState wallStripe = switch (Math.floorMod(dy, 3)) {
                                case 0 -> clayBricks;
                                case 1 -> smoothQuartz;
                                default -> (sideSign < 0 ? sanguineStone : aegisStone);
                            };
                            setIfInChunk(level, writeBox, dx, dy, dz, wallStripe);
                        } else {
                            setIfInChunk(level, writeBox, dx, dy, dz, air);
                        }
                    }
                }
            }
        }

        // 3. Flush Surface 5x5 Blood Glass & Aegis Glass Skylight Court at dy = 0 (dx = -2..+2, dz = -2..+2)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean curb = (Math.abs(dx) == 3 || Math.abs(dz) == 3);
                boolean curbCorner = (Math.abs(dx) == 3 && Math.abs(dz) == 3);
                if (curbCorner) {
                    setIfInChunk(level, writeBox, dx, 0, dz, aegisStone);
                } else if (curb) {
                    setIfInChunk(level, writeBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? smoothQuartz : clayBricks);
                } else {
                    BlockState skylightPane = (dx == 0 || dz == 0)
                            ? bloodGlass
                            : (((dx + dz) & 1) == 0 ? aegisGlass : bloodGlass);
                    setIfInChunk(level, writeBox, dx, 0, dz, skylightPane);
                }
            }
        }

        // 4. Covered Stairwell Entrance with Walkable Half-Slab Steps (dx = -2..+2, dz = 6..11, 0 outdoor lanterns!)
        for (int step = 0; step < 6; step++) {
            int dz = 11 - step;    // dz = 11 (top) down to dz = 6 (bottom landing outside dz = 5 door)
            int fullY = -1 - step; // -1 down to -6
            for (int dx = -2; dx <= 2; dx++) {
                if (Math.abs(dx) == 2) {
                    for (int wy = -8; wy <= 0; wy++) {
                        BlockState retain = switch (Math.floorMod(wy, 3)) {
                            case 0 -> clayBricks;
                            case 1 -> smoothQuartz;
                            default -> aegisStone;
                        };
                        setIfInChunk(level, writeBox, dx, wy, dz, retain);
                    }
                } else {
                    for (int subY = -8; subY < fullY; subY++) {
                        setIfInChunk(level, writeBox, dx, subY, dz, clayBricks);
                    }
                    BlockState fullTread = (step % 2 == 0) ? smoothQuartz : clayBricks;
                    setIfInChunk(level, writeBox, dx, fullY, dz, fullTread);

                    int clearStartY = fullY + 1;
                    if (step < 5) {
                        BlockState halfTread = (step % 2 == 0) ? smoothQuartzSlabBot : clayBrickSlabBot;
                        setIfInChunk(level, writeBox, dx, fullY + 1, dz, halfTread);
                        clearStartY = fullY + 2;
                    }
                    int clearTopY = (dz <= 9) ? 2 : 8;
                    for (int cy = clearStartY; cy <= clearTopY; cy++) {
                        setIfInChunk(level, writeBox, dx, cy, dz, air);
                    }
                }
            }
        }

        // Covered Stairwell Hood (dx = -2..+2, dz = 5..9, dy = 1..4) + Portal Fence Balustrades at dz = 10..12
        for (int dz = 5; dz <= 9; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                if (dz == 5) {
                    setIfInChunk(level, writeBox, dx, 1, dz, (Math.abs(dx) == 2) ? aegisStone : clayBricks);
                    setIfInChunk(level, writeBox, dx, 2, dz, (dx == 0) ? bloodGlass : smoothQuartz);
                } else if (Math.abs(dx) == 2) {
                    setIfInChunk(level, writeBox, dx, 1, dz, clayBricks);
                    setIfInChunk(level, writeBox, dx, 2, dz, smoothQuartz);
                }
                setIfInChunk(level, writeBox, dx, 3, dz, (Math.abs(dx) == 2) ? aegisStone : clayBricks);
                if (Math.abs(dx) <= 1) {
                    setIfInChunk(level, writeBox, dx, 4, dz,
                            (dz == 5 || dz == 9) ? smoothQuartzSlabBot : clayBrickSlabBot);
                }
            }
        }
        // Stairwell South Portal Columns (dz = 12) + 2-block Contiguous Fence Balustrades (dz = 10..11)
        for (int sideX : new int[]{-2, 2}) {
            setIfInChunk(level, writeBox, sideX, 0, 12, aegisStone);
            setIfInChunk(level, writeBox, sideX, 1, 12, logY);
            setIfInChunk(level, writeBox, sideX, 2, 12, smoothQuartzSlabBot);
            setIfInChunk(level, writeBox, sideX, 1, 10, fence);
            setIfInChunk(level, writeBox, sideX, 1, 11, fence);
        }

        // 5. Unlit Surface Ring of 8 Orthogonal Striped Monolith Pillars (strictly 0 outdoor lanterns!)
        for (int[] mp : STANDING_MONOLITHS) {
            int px = mp[0];
            int pz = mp[1];
            int h = mp[2];
            setIfInChunk(level, writeBox, px, 0, pz, aegisStone);
            for (int dy = 1; dy <= h; dy++) {
                BlockState stripe = switch (dy % 4) {
                    case 1 -> sanguineStone;
                    case 2 -> smoothQuartz;
                    case 3 -> calcite;
                    default -> aegisStone;
                };
                if (dy == h) {
                    stripe = aegisStone;
                }
                setIfInChunk(level, writeBox, px, dy, pz, stripe);
            }
            setIfInChunk(level, writeBox, px, h + 1, pz, smoothQuartzSlabBot);

            // Orthogonal radial masonry foot-buttresses
            int outX = px + (px > 0 ? 1 : -1);
            int outZ = pz + (pz > 0 ? 1 : -1);
            setIfInChunk(level, writeBox, outX, 0, pz, clayBricks);
            setIfInChunk(level, writeBox, outX, 1, pz, clayBrickSlabBot);
            setIfInChunk(level, writeBox, px, 0, outZ, clayBricks);
            setIfInChunk(level, writeBox, px, 1, outZ, smoothQuartzSlabBot);
        }

        // 6. Subterranean Vault Furnishings, Indoor Lanterns, Aegis Quartz Clusters & 2 Loot Chests
        BlockState barrelUp = configureBarrel(pineBarrel, Direction.UP);
        BlockState barrelEast = configureBarrel(pineBarrel, Direction.EAST);
        BlockState barrelWest = configureBarrel(pineBarrel, Direction.WEST);

        // Room 1 (Central Skylight Sanctum): Reliquary Aegis Quartz Cluster + North Indoor Lantern Plinths
        setIfInChunk(level, writeBox, 0, -6, 0, clusterUp);
        setIfInChunk(level, writeBox, -1, -5, -4, smoothQuartz);
        setIfInChunk(level, writeBox, -1, -4, -4, standingCrimsonLantern);
        setIfInChunk(level, writeBox, 1, -5, -4, smoothQuartz);
        setIfInChunk(level, writeBox, 1, -4, -4, standingScreeLantern);
        setIfInChunk(level, writeBox, -3, -5, -4, pineSlabTop);
        setIfInChunk(level, writeBox, -3, -4, -4, pottedChalice.defaultBlockState());
        setIfInChunk(level, writeBox, 3, -5, -4, pineSlabTop);
        setIfInChunk(level, writeBox, 3, -4, -4, pottedSapling.defaultBlockState());

        // Room 2 (West Sanguine Archive): Bookshelves, Barrel Racks, Indoor Crimson Tide Lantern & Chest 1
        setIfInChunk(level, writeBox, -7, -5, -3, Blocks.BOOKSHELF.defaultBlockState());
        setIfInChunk(level, writeBox, -7, -4, -3, Blocks.BOOKSHELF.defaultBlockState());
        setIfInChunk(level, writeBox, -6, -5, -3, Blocks.BOOKSHELF.defaultBlockState());
        setIfInChunk(level, writeBox, -6, -4, -3, Blocks.BOOKSHELF.defaultBlockState());
        setIfInChunk(level, writeBox, -7, -5, 3, Blocks.BOOKSHELF.defaultBlockState());
        setIfInChunk(level, writeBox, -7, -4, 3, Blocks.BOOKSHELF.defaultBlockState());
        setIfInChunk(level, writeBox, -6, -5, 3, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());

        setIfInChunk(level, writeBox, -9, -5, -3, barrelEast);
        setIfInChunk(level, writeBox, -9, -4, -3, barrelUp);
        setIfInChunk(level, writeBox, -9, -5, -2, barrelEast);
        setIfInChunk(level, writeBox, -9, -5, 2, pineSlabTop);
        setIfInChunk(level, writeBox, -9, -4, 2, pottedChalice.defaultBlockState());
        setIfInChunk(level, writeBox, -9, -5, 3, barrelEast);
        setIfInChunk(level, writeBox, -9, -4, 3, barrelUp);

        // Strictly indoor hanging Crimson Tide Lantern beneath solid (-7, -1, 0) logX ceiling beam!
        setIfInChunk(level, writeBox, -7, -2, 0, hangingCrimsonLantern);
        placeLootChest(level, writeBox, random, pineChest, getWestArchiveChestPos(), Direction.EAST);

        // Room 3 (East Aegis Ward Chamber): Aegis Quartz Cluster Shrines, Indoor Aegis Scree Lantern & Chest 2
        setIfInChunk(level, writeBox, 9, -5, -2, aegisQuartz);
        setIfInChunk(level, writeBox, 9, -4, -2, clusterUp);
        setIfInChunk(level, writeBox, 9, -5, 2, aegisQuartz);
        setIfInChunk(level, writeBox, 9, -4, 2, clusterUp);
        setIfInChunk(level, writeBox, 7, -2, -2, clusterDown);
        setIfInChunk(level, writeBox, 7, -2, 2, clusterDown);

        setIfInChunk(level, writeBox, 6, -5, -3, Blocks.SMITHING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 7, -5, -3, Blocks.STONECUTTER.defaultBlockState());
        setIfInChunk(level, writeBox, 6, -5, 3, pineSlabTop);
        setIfInChunk(level, writeBox, 6, -4, 3, pottedSapling.defaultBlockState());
        setIfInChunk(level, writeBox, 9, -5, -3, barrelWest);
        setIfInChunk(level, writeBox, 9, -4, -3, barrelUp);
        setIfInChunk(level, writeBox, 9, -5, 3, barrelWest);
        setIfInChunk(level, writeBox, 9, -4, 3, barrelUp);

        // Strictly indoor hanging Aegis Scree Lantern beneath solid (+7, -1, 0) logX ceiling beam!
        setIfInChunk(level, writeBox, 7, -2, 0, hangingScreeLantern);
        placeLootChest(level, writeBox, random, pineChest, getEastWardChestPos(), Direction.WEST);

        // 7. Connect all Sanguine Pine gallery & stairwell fences cleanly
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

    private static BlockState configureCluster(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(AmethystClusterBlock.FACING)) {
            st = st.setValue(AmethystClusterBlock.FACING, facing);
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
