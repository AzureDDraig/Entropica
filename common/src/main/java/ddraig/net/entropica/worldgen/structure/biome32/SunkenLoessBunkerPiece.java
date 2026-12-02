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
 * Programmatic 3D generator for Biome #32 ({@code 3.32 Dust-Scoured Alpine}) Approved Structure D (4 of 4):
 * {@code Sunken Loess-Bunker & Aegis Ring}
 * ({@code 26 x 26} orthogonal footprint: {@code dx = -13..+12, dy = -8..+8, dz = -13..+12}).
 *
 * <ul>
 *   <li>Unlit surface octagon of {@code 8} orthogonal {@code entropica:aegis_plated_stone} &amp;
 *       {@link Blocks#SMOOTH_QUARTZ} standing wind-pillars ({@code 0} outdoor lanterns!) framing a
 *       central flush {@code 5x5} {@code entropica:aegis_glass} skylight.</li>
 *   <li>Sunken {@link Blocks#TUFF_BRICKS} &amp; {@link Blocks#POLISHED_ANDESITE} half-slab stairwell
 *       with connected {@code bristlecone_pine_fence} railings descending smoothly into the sealed
 *       underground bunker entrance.</li>
 *   <li>{@code 3}-room subterranean {@code Bristlecone Pine} &amp; {@link Blocks#TUFF_BRICKS} loess
 *       bunker (central skylight atrium + east archive/storage room + west prospector bunk/sifting
 *       room), lit strictly indoors by {@code entropica:aegis_scree_lantern} &amp;
 *       {@code entropica:wind_baffle_lantern}, with {@code 2}
 *       {@code entropica:bristlecone_pine_chest} loot chests.</li>
 * </ul>
 */
public class SunkenLoessBunkerPiece extends StructurePiece {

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
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_loess_bunker")
    );

    /** Symmetric 8-pillar octagon (dx, dz, shaftHeight) around the central 5x5 skylight (0 outdoor lanterns!). */
    private static final int[][] STANDING_WIND_PILLARS = {
            {-4, -9, 6}, {4, -9, 6},
            {9, -4, 5},  {9, 4, 5},
            {4, 9, 4},   {-4, 9, 4},
            {-9, 4, 5},  {-9, -4, 6}
    };

    private final int originX;
    private final int baseY;
    private final int originZ;

    public SunkenLoessBunkerPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 8,
                originZ - 13,
                originX + 12,
                baseY + 8,
                originZ + 12
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public SunkenLoessBunkerPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 13);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_loess_bunker_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getEastArchiveChestPos() {
        return new BlockPos(this.originX + 9, this.baseY - 5, this.originZ);
    }

    public BlockPos getWestProspectorChestPos() {
        return new BlockPos(this.originX - 9, this.baseY - 5, this.originZ);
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
        BlockState indoorScreeLantern = standingLantern(screeLanternBlock);
        BlockState indoorWindLantern = standingLantern(windLanternBlock);
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Surface Alpine Loess Ring & Deep Subterranean Casing (dy = -8..0 + clear sky dy = 1..8)
        for (int dx = -13; dx <= 12; dx++) {
            for (int dz = -13; dz <= 12; dz++) {
                for (int dy = 1; dy <= 8; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                boolean bunkerEnvelope = (dx >= -11 && dx <= 11 && dz >= -6 && dz <= 11);
                for (int dy = -8; dy <= -1; dy++) {
                    BlockState deep = bunkerEnvelope
                            ? (dy >= -2 ? tuffBricks : (((dx + dy + dz) & 1) == 0 ? tuffBricks : andesite))
                            : (dy >= -2 ? loess : andesite);
                    setIfInChunk(level, writeBox, dx, dy, dz, deep);
                }

                double r = Math.hypot(dx, dz);
                BlockState surf;
                if (Math.abs(dx) <= 4 && Math.abs(dz) <= 4) {
                    surf = ((dx + dz) & 1) == 0 ? tuffBricks : polishedAndesite;
                } else if (dx >= -2 && dx <= 2 && dz >= 4 && dz <= 12) {
                    surf = polishedAndesite;
                } else if (r >= 8.6D && r <= 10.6D) {
                    surf = ((dx + dz) & 1) == 0 ? polishedAndesite : loess;
                } else if ((dx * 3 + dz) % 5 == 0) {
                    surf = calcite;
                } else if ((dx + dz) % 4 == 0) {
                    surf = greySand;
                } else {
                    surf = ((dx + dz) & 1) == 0 ? loess : andesite;
                }
                setIfInChunk(level, writeBox, dx, 0, dz, surf);
            }
        }

        // 2. Three-Room Underground Bristlecone Pine & Tuff Brick Loess Bunker (dy = -6..-1)
        //    - Room 1 (Central Skylight Atrium): dx = -4..+4, dz = -5..+5
        //    - Room 2 (East Archive & Storage Room): dx = +5..+10, dz = -4..+4
        //    - Room 3 (West Prospector Bunk & Sifting Room): dx = -10..-5, dz = -4..+4

        // Room 1: Central Skylight Atrium (dx = -4..+4, dz = -5..+5)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                boolean wallX = (Math.abs(dx) == 4);
                boolean wallZ = (Math.abs(dz) == 5);
                boolean corner = wallX && wallZ;

                BlockState atriumFloor;
                if (dx == 0 && dz == 0) {
                    atriumFloor = aegisStone;
                } else if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    atriumFloor = smoothQuartz;
                } else if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
                    atriumFloor = ((dx + dz) & 1) == 0 ? tuffBricks : polishedAndesite;
                } else {
                    atriumFloor = planks;
                }
                setIfInChunk(level, writeBox, dx, -6, dz, atriumFloor);

                for (int dy = -5; dy <= -1; dy++) {
                    if (corner) {
                        setIfInChunk(level, writeBox, dx, dy, dz, logY);
                    } else if (wallX || wallZ) {
                        boolean southDoorway = (dz == 5 && dx == 0 && dy <= -4);
                        boolean southBlastJamb = (dz == 5 && Math.abs(dx) == 1 && dy <= -3);
                        boolean sideArch = (wallX && Math.abs(dz) <= 1 && dy <= -3);
                        boolean sideArchJamb = (wallX && Math.abs(dz) == 2 && dy <= -2);
                        if (southDoorway || sideArch) {
                            setIfInChunk(level, writeBox, dx, dy, dz, air);
                        } else if (southBlastJamb || (dz == 5 && dx == 0 && dy == -3)) {
                            setIfInChunk(level, writeBox, dx, dy, dz, aegisStone);
                        } else if (sideArchJamb) {
                            setIfInChunk(level, writeBox, dx, dy, dz, logY);
                        } else if (dy == -1) {
                            setIfInChunk(level, writeBox, dx, dy, dz, wallZ ? stripX : stripZ);
                        } else if (dz == -5 && Math.abs(dx) <= 1 && (dy == -4 || dy == -3)) {
                            setIfInChunk(level, writeBox, dx, dy, dz, dx == 0 ? smoothQuartz : dustGlass);
                        } else {
                            setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dy + dz) & 1) == 0 ? tuffBricks : polishedAndesite);
                        }
                    } else {
                        // Interior atrium air or perimeter ceiling soffit at dy = -1 around the 5x5 skylight shaft
                        if (dy == -1 && (Math.abs(dx) > 2 || Math.abs(dz) > 2)) {
                            setIfInChunk(level, writeBox, dx, dy, dz,
                                    (Math.abs(dx) == 3 || Math.abs(dz) == 3) ? tuffBricks : planks);
                        } else {
                            setIfInChunk(level, writeBox, dx, dy, dz, air);
                        }
                    }
                }
            }
        }
        // Sealed Bulkhead Door at foot of stairwell (dx = 0, dy = -5..-4, dz = 5)
        placeDoor(level, writeBox, pineDoor, 0, -5, 5, Direction.NORTH);

        // Rooms 2 & 3: East Archive Room (dx = +5..+10) & West Prospector Bunk/Sifting Room (dx = -10..-5)
        for (int sideSign : new int[]{-1, 1}) {
            int minX = (sideSign < 0) ? -10 : 5;
            int maxX = (sideSign < 0) ? -5 : 10;
            int outerWallX = sideSign * 10;

            for (int dx = minX; dx <= maxX; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    boolean isOuterX = (dx == outerWallX);
                    boolean isWallZ = (Math.abs(dz) == 4);
                    boolean corner = isOuterX && isWallZ;

                    BlockState roomFloor = (isOuterX || isWallZ)
                            ? tuffBricks
                            : ((Math.abs(dx) == 7 && dz == 0) ? (sideSign > 0 ? smoothQuartz : polishedAndesite) : planks);
                    setIfInChunk(level, writeBox, dx, -6, dz, roomFloor);

                    // Solid subterranean ceiling at dy = -1 beneath surface loess
                    BlockState roomCeiling = isWallZ ? stripX : (isOuterX ? stripZ : ((dx & 1) == 0 ? tuffBricks : stripZ));
                    setIfInChunk(level, writeBox, dx, -1, dz, roomCeiling);

                    for (int dy = -5; dy <= -2; dy++) {
                        if (corner) {
                            setIfInChunk(level, writeBox, dx, dy, dz, logY);
                        } else if (isOuterX || isWallZ) {
                            if (isOuterX && dz == 0 && (dy == -4 || dy == -3)) {
                                setIfInChunk(level, writeBox, dx, dy, dz, aegisStone);
                            } else {
                                BlockState ws = ((dx + dy + dz) % 3 == 0) ? loess : tuffBricks;
                                setIfInChunk(level, writeBox, dx, dy, dz, ws);
                            }
                        } else {
                            setIfInChunk(level, writeBox, dx, dy, dz, air);
                        }
                    }
                }
            }
        }

        // 3. Central Flush 5x5 Aegis Glass Skylight at Surface Level dy = 0 (dx = -2..+2, dz = -2..+2)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean curb = (Math.abs(dx) == 3 || Math.abs(dz) == 3);
                boolean curbCorner = (Math.abs(dx) == 3 && Math.abs(dz) == 3);
                if (curbCorner) {
                    setIfInChunk(level, writeBox, dx, 0, dz, aegisStone);
                } else if (curb) {
                    setIfInChunk(level, writeBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? tuffBricks : smoothQuartz);
                } else {
                    setIfInChunk(level, writeBox, dx, 0, dz, aegisGlass);
                }
            }
        }

        // 4. Sunken Tuff Brick & Polished Andesite Half-Slab Stairwell (dx = -2..+2, dz = 6..11)
        //    Descends smoothly 0.5 blocks per step from surface dy = 0 down to bunker floor dy = -6
        setIfInChunk(level, writeBox, -1, -6, 5, polishedAndesite);
        setIfInChunk(level, writeBox, 0, -6, 5, polishedAndesite);
        setIfInChunk(level, writeBox, 1, -6, 5, polishedAndesite);

        for (int step = 0; step < 6; step++) {
            int dz = 11 - step; // dz = 11 (top) down to dz = 6 (bottom landing in front of dz = 5 door)
            int fullY = -1 - step; // -1 down to -6
            for (int dx = -2; dx <= 2; dx++) {
                if (Math.abs(dx) == 2) {
                    for (int wy = fullY; wy <= 0; wy++) {
                        BlockState retain = (wy == 0) ? tuffBricks : ((wy & 1) == 0 ? tuffBricks : polishedAndesite);
                        setIfInChunk(level, writeBox, dx, wy, dz, retain);
                    }
                    setIfInChunk(level, writeBox, dx, 1, dz, (step == 0) ? logY : fence);
                } else {
                    BlockState fullTread = (step % 2 == 0) ? tuffBricks : polishedAndesite;
                    setIfInChunk(level, writeBox, dx, fullY, dz, fullTread);
                    if (step < 5) {
                        BlockState halfTread = (step % 2 == 0) ? tuffSlabBot : polishedAndesiteSlabBot;
                        setIfInChunk(level, writeBox, dx, fullY + 1, dz, halfTread);
                    }
                    for (int clearY = fullY + (step < 5 ? 2 : 1); clearY <= 3; clearY++) {
                        setIfInChunk(level, writeBox, dx, clearY, dz, air);
                    }
                }
            }
        }
        // Anchor north end of stairwell Bristlecone Pine Fence railings cleanly to posts at dz = 5
        setIfInChunk(level, writeBox, -2, 0, 5, tuffBricks);
        setIfInChunk(level, writeBox, 2, 0, 5, tuffBricks);
        setIfInChunk(level, writeBox, -2, 1, 5, logY);
        setIfInChunk(level, writeBox, 2, 1, 5, logY);

        // 5. Unlit Surface Octagon of 8 Orthogonal Aegis-Plated Stone & Smooth Quartz Standing Wind-Pillars
        //    (Strictly 0 outdoor lanterns or exterior torches!)
        for (int[] wp : STANDING_WIND_PILLARS) {
            int px = wp[0];
            int pz = wp[1];
            int h = wp[2];
            setIfInChunk(level, writeBox, px, 0, pz, aegisStone);
            for (int dy = 1; dy <= h; dy++) {
                BlockState shaft = (dy == 1 || dy == h) ? aegisStone : ((dy & 1) == 0 ? smoothQuartz : aegisStone);
                setIfInChunk(level, writeBox, px, dy, pz, shaft);
            }
            setIfInChunk(level, writeBox, px, h + 1, pz, tuffSlabBot);

            // Orthogonal radial stone foot-buttresses (1x1x1 + half-slab step)
            int outX = px + (px > 0 ? 1 : -1);
            int outZ = pz + (pz > 0 ? 1 : -1);
            if (Math.abs(px) >= Math.abs(pz)) {
                setIfInChunk(level, writeBox, outX, 0, pz, tuffBricks);
                setIfInChunk(level, writeBox, outX, 1, pz, polishedAndesite);
                setIfInChunk(level, writeBox, px, 0, outZ, tuffBricks);
                setIfInChunk(level, writeBox, px, 1, outZ, tuffSlabBot);
            } else {
                setIfInChunk(level, writeBox, px, 0, outZ, tuffBricks);
                setIfInChunk(level, writeBox, px, 1, outZ, polishedAndesite);
                setIfInChunk(level, writeBox, outX, 0, pz, tuffBricks);
                setIfInChunk(level, writeBox, outX, 1, pz, tuffSlabBot);
            }
        }

        // 6. Subterranean Bunker Furnishings, Strictly Indoor Lanterns & 2 Bristlecone Pine Loot Chests
        BlockState barrelUp = configureBarrel(pineBarrel, Direction.UP);
        BlockState barrelWest = configureBarrel(pineBarrel, Direction.WEST);
        BlockState barrelEast = configureBarrel(pineBarrel, Direction.EAST);

        // Room 1 (Central Skylight Atrium): North plinth under solid ceiling holding Aegis Scree Lantern + Potted Flora
        setIfInChunk(level, writeBox, 0, -5, -4, smoothQuartz);
        setIfInChunk(level, writeBox, 0, -4, -4, indoorScreeLantern);
        setIfInChunk(level, writeBox, -2, -5, -4, pineSlabTop);
        setIfInChunk(level, writeBox, -2, -4, -4, pottedSapling.defaultBlockState());
        setIfInChunk(level, writeBox, 2, -5, -4, pineSlabTop);
        setIfInChunk(level, writeBox, 2, -4, -4, pottedOrchid.defaultBlockState());

        // Room 2 (East Archive & Storage Room): Archive shelves, Barrel racks, Indoor Scree Lantern & Chest 1
        setIfInChunk(level, writeBox, 9, -5, -3, barrelWest);
        setIfInChunk(level, writeBox, 9, -4, -3, barrelUp);
        setIfInChunk(level, writeBox, 9, -5, -2, barrelWest);
        setIfInChunk(level, writeBox, 9, -5, 2, barrelWest);
        setIfInChunk(level, writeBox, 9, -5, 3, barrelWest);
        setIfInChunk(level, writeBox, 9, -4, 3, barrelUp);

        setIfInChunk(level, writeBox, 6, -5, -3, Blocks.BOOKSHELF.defaultBlockState());
        setIfInChunk(level, writeBox, 6, -4, -3, Blocks.BOOKSHELF.defaultBlockState());
        setIfInChunk(level, writeBox, 7, -5, -3, Blocks.BOOKSHELF.defaultBlockState());
        setIfInChunk(level, writeBox, 7, -4, -3, Blocks.BOOKSHELF.defaultBlockState());
        setIfInChunk(level, writeBox, 7, -5, 3, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 6, -5, 3, pineSlabTop);
        setIfInChunk(level, writeBox, 6, -4, 3, pottedOrchid.defaultBlockState());

        setIfInChunk(level, writeBox, 7, -5, 0, smoothQuartz);
        setIfInChunk(level, writeBox, 7, -4, 0, indoorScreeLantern);
        placeLootChest(level, writeBox, random, pineChest, getEastArchiveChestPos(), Direction.WEST);

        // Room 3 (West Prospector Bunk & Sifting Room): Sifting workbench, Bunks, Indoor Wind-Baffle Lantern & Chest 2
        setIfInChunk(level, writeBox, -9, -5, -3, barrelEast);
        setIfInChunk(level, writeBox, -9, -4, -3, barrelUp);
        setIfInChunk(level, writeBox, -9, -5, -2, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, -9, -5, -1, Blocks.CAULDRON.defaultBlockState());
        setIfInChunk(level, writeBox, -9, -5, 1, Blocks.CAULDRON.defaultBlockState());
        setIfInChunk(level, writeBox, -9, -5, 2, greySand);
        setIfInChunk(level, writeBox, -9, -5, 3, barrelEast);
        setIfInChunk(level, writeBox, -9, -4, 3, barrelUp);

        // Two orthogonal Bristlecone Pine mountaineer bunks along north (dz = -3) & south (dz = +3) walls
        BlockState bunkHeadWest = configureStair(pineStairs, Direction.WEST, Half.BOTTOM);
        setIfInChunk(level, writeBox, -7, -5, -3, bunkHeadWest);
        setIfInChunk(level, writeBox, -6, -5, -3, pineSlabBot);
        setIfInChunk(level, writeBox, -6, -5, -2, configureTrapdoor(pineTrapdoor, Direction.SOUTH, Half.BOTTOM, true));
        setIfInChunk(level, writeBox, -7, -5, 3, bunkHeadWest);
        setIfInChunk(level, writeBox, -6, -5, 3, pineSlabBot);
        setIfInChunk(level, writeBox, -6, -5, 2, configureTrapdoor(pineTrapdoor, Direction.NORTH, Half.BOTTOM, true));

        setIfInChunk(level, writeBox, -7, -5, 0, polishedAndesite);
        setIfInChunk(level, writeBox, -7, -4, 0, indoorWindLantern);
        placeLootChest(level, writeBox, random, pineChest, getWestProspectorChestPos(), Direction.EAST);

        // 7. Connect all Bristlecone Pine stairwell fences cleanly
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
