package ddraig.net.entropica.worldgen.structure.biome36;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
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
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.MultifaceBlock;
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
 * Programmatic 3D generator for Biome #36 ({@code 3.36 Cold Abyssal Chasm}) Approved Structure A:
 * {@code Barrow-Pine Diving Bell-Lodge} ({@code 17 x 15 x 11} core footprint:
 * {@code dx = -8..+8, dy = 0..10, dz = -7..+7}, plus pool basin &amp; soft beveled cave pocket).
 *
 * <ul>
 *   <li>North-Center Enclosed Explorer Lodge ({@code dx = -6..+6, dz = -7..+2}) built of {@code 90°}
 *       {@code Barrow Black-Pine} &amp; {@code Deep-Sea Slate} with panoramic {@code Abyss Glass}
 *       trench viewing windows and an indoor moon-pool diving hatch ({@code barrow_pine_trapdoor}
 *       over {@code Water} + {@code Soul Sand} air-bubble column) linked underwater to the cavern pool.</li>
 *   <li>South {@code Blue Ice}-rimmed cavern pool ({@code dx = -8..+8, dz = 3..7}) with a wooden
 *       dock framed by connected {@code barrow_pine_fence} railings ({@code 0} disconnected posts).</li>
 *   <li>Strictly {@code 0} outdoor lanterns — all lanterns sit inside the enclosed, roofed lodge!</li>
 *   <li>{@code 2} {@code barrow_pine_chest} containers ({@code entropica:chests/barrow_pine_diving_bell_lodge}).</li>
 * </ul>
 */
public class BarrowPineDivingBellLodgePiece extends StructurePiece {

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/barrow_pine_diving_bell_lodge")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public BarrowPineDivingBellLodgePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 10, baseY - 6, originZ - 9,
                originX + 10, baseY + 11, originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public BarrowPineDivingBellLodgePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 10);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 6);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 9);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.BARROW_PINE_DIVING_BELL_LODGE_PIECE.isPresent()) {
            return ModStructures.BARROW_PINE_DIVING_BELL_LODGE_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_pine_diving_bell_lodge_piece"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestDivingGearChestPos() {
        return new BlockPos(this.originX - 5, this.baseY + 2, this.originZ - 5);
    }

    public BlockPos getEastSampleChestPos() {
        return new BlockPos(this.originX + 5, this.baseY + 2, this.originZ - 5);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        Block deepSeaSlate = resolveBlock("deep_sea_slate", Blocks.DEEPSLATE);
        Block abyssalMoss = resolveBlock("abyssal_chasm_moss", Blocks.MOSS_BLOCK);
        Block pineLog = resolveBlock("barrow_pine_log", Blocks.SPRUCE_LOG);
        Block strippedPineLog = resolveBlock("stripped_barrow_pine_log", Blocks.STRIPPED_SPRUCE_LOG);
        Block pinePlanks = resolveBlock("barrow_pine_planks", Blocks.SPRUCE_PLANKS);
        Block pineStairs = resolveBlock("barrow_pine_stairs", Blocks.SPRUCE_STAIRS);
        Block pineSlab = resolveBlock("barrow_pine_slab", Blocks.SPRUCE_SLAB);
        Block pineFence = resolveBlock("barrow_pine_fence", Blocks.SPRUCE_FENCE);
        Block pineDoor = resolveBlock("barrow_pine_door", Blocks.SPRUCE_DOOR);
        Block pineTrapdoor = resolveBlock("barrow_pine_trapdoor", Blocks.SPRUCE_TRAPDOOR);
        Block pineChest = resolveBlock("barrow_pine_chest", Blocks.CHEST);
        Block pineBarrel = resolveBlock("barrow_pine_barrel", Blocks.BARREL);
        Block abyssGlass = resolveAbyssGlass();
        Block gillBlock = resolveBlock("abyssal_lantern_cap_gill_block", Blocks.SEA_LANTERN);
        Block abyssalLichen = resolveBlock("abyssal_lichen", Blocks.GLOW_LICHEN);
        Block rimeCap = resolveBlock("rime_cap_mushroom", Blocks.BROWN_MUSHROOM);
        Block pottedRimeCap = resolveBlock("potted_rime_cap_mushroom", Blocks.POTTED_BROWN_MUSHROOM);
        Block pottedPineSapling = resolveBlock("potted_barrow_pine_sapling", Blocks.POTTED_SPRUCE_SAPLING);

        Block sporeLantern = resolveBlock("spore_warden_lantern", Blocks.SOUL_LANTERN);
        Block cryptLantern = resolveBlock("crypt_siphon_lantern", Blocks.SOUL_LANTERN);

        BlockState slate = deepSeaSlate.defaultBlockState();
        BlockState slateBricks = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState basaltY = axisLog(Blocks.POLISHED_BASALT, Direction.Axis.Y);
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState moss = abyssalMoss.defaultBlockState();
        BlockState planks = pinePlanks.defaultBlockState();
        BlockState logY = axisLog(pineLog, Direction.Axis.Y);
        BlockState stripX = axisLog(strippedPineLog, Direction.Axis.X);
        BlockState stripZ = axisLog(strippedPineLog, Direction.Axis.Z);
        BlockState slabBottom = configureSlab(pineSlab, SlabType.BOTTOM);
        BlockState slabTop = configureSlab(pineSlab, SlabType.TOP);
        BlockState glass = nonWaterlogged(abyssGlass.defaultBlockState());
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Carve clean interior/porch/pool cavern air pocket with soft beveling into surrounding cave rock
        for (int dy = 1; dy <= 11; dy++) {
            for (int dx = -10; dx <= 10; dx++) {
                for (int dz = -9; dz <= 9; dz++) {
                    double nx = dx / 10.5D;
                    double nz = dz / 9.5D;
                    double ny = Math.max(0.0D, (dy - 4.0D) / 7.5D);
                    if (nx * nx + nz * nz + ny * ny <= 1.08D) {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    } else if (nx * nx + nz * nz + ny * ny <= 1.24D && dy >= 7) {
                        // Soft natural slate/moss bevel transition into cave ceiling
                        BlockState bevel = ((dx + dy + dz) % 4 == 0) ? moss : slate;
                        setIfInChunk(level, writeBox, dx, dy, dz, bevel);
                    }
                }
            }
        }

        // 2. North-Center Lodge Plinth (-7..+7 x -7..+2) & West/East Cave Trail Approaches
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 2; dz++) {
                boolean outerWalkway = (Math.abs(dx) == 7);
                BlockState sub = outerWalkway ? slate : (((dx + dz) & 1) == 0 ? slateBricks : slate);
                setIfInChunk(level, writeBox, dx, 0, dz, sub);
                fillDownwardSupport(level, writeBox, dx, -1, dz, slate);

                boolean wallFoot = (Math.abs(dx) == 6 || dz == -7 || dz == 2) && Math.abs(dx) <= 6;
                BlockState floorTile = outerWalkway
                        ? (((dx + dz) & 1) == 0 ? slate : moss)
                        : (wallFoot ? slateBricks : planks);
                setIfInChunk(level, writeBox, dx, 1, dz, floorTile);
            }
        }

        // West & East half-slab cave trail entry steps at dx = -8 and dx = +8 (dz = -2..0)
        for (int side : new int[]{-8, 8}) {
            for (int dz = -2; dz <= 0; dz++) {
                setIfInChunk(level, writeBox, side, 0, dz, slate);
                setIfInChunk(level, writeBox, side, 1, dz, slabBottom);
                fillDownwardSupport(level, writeBox, side, -1, dz, slate);
            }
        }

        // 3. South Blue-Ice-Rimmed Cavern Pool (dx = -8..+8, dz = 3..7, dy = -4..1)
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = 3; dz <= 7; dz++) {
                boolean outerRim = (Math.abs(dx) == 8 || dz == 7
                        || (Math.abs(dx) == 7 && dz == 6));
                if (outerRim) {
                    BlockState rimTop = ((dx * 3 + dz) % 3 == 0) ? moss : blueIce;
                    setIfInChunk(level, writeBox, dx, 1, dz, rimTop);
                    setIfInChunk(level, writeBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? blueIce : slate);
                    for (int dy = -4; dy <= -1; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, slate);
                    }
                    fillDownwardSupport(level, writeBox, dx, -5, dz, slate);
                    if (rimTop == moss && Math.abs(dx) >= 6 && dz >= 6) {
                        setIfInChunk(level, writeBox, dx, 2, dz, rimeCap.defaultBlockState());
                    }
                } else {
                    // Pool basin floor at dy = -4 + water fill dy = -3..0
                    BlockState basinFloor = (Math.abs(dx) <= 1 && dz <= 4)
                            ? Blocks.SOUL_SAND.defaultBlockState()
                            : (((dx + dz) % 3 == 0) ? basaltY : slate);
                    setIfInChunk(level, writeBox, dx, -4, dz, basinFloor);
                    fillDownwardSupport(level, writeBox, dx, -5, dz, slate);
                    for (int dy = -3; dy <= 0; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, water);
                    }
                }
            }
        }

        // Submerged Abyssal Lichen along cavern pool stone walls (waterlogged natural Light 8)
        setIfInChunk(level, writeBox, -7, -1, 4, configureLichen(abyssalLichen, Direction.WEST, true));
        setIfInChunk(level, writeBox, 7, -1, 4, configureLichen(abyssalLichen, Direction.EAST, true));
        setIfInChunk(level, writeBox, -3, -2, 6, configureLichen(abyssalLichen, Direction.SOUTH, true));
        setIfInChunk(level, writeBox, 3, -2, 6, configureLichen(abyssalLichen, Direction.SOUTH, true));

        // 4. Indoor Moon-Pool Diving Basin (dx = -2..+2, dz = -3..+1) + Underwater Swim Tunnel (dz = 1..2)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -3; dz <= 2; dz++) {
                boolean basinWall = (Math.abs(dx) == 2 || dz == -3);
                if (basinWall) {
                    for (int dy = -4; dy <= 0; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, (dy == 0) ? blueIce : slateBricks);
                    }
                    if (dz <= 1) {
                        setIfInChunk(level, writeBox, dx, 1, dz, ((dx + dz) & 1) == 0 ? slateBricks : blueIce);
                    }
                } else {
                    // Soul Sand air-bubble column floor at dy = -4 + water shaft dy = -3..0
                    BlockState shaftFloor = (dz <= 0) ? Blocks.SOUL_SAND.defaultBlockState() : slateBricks;
                    setIfInChunk(level, writeBox, dx, -4, dz, shaftFloor);
                    for (int dy = -3; dy <= 0; dy++) {
                        // Keep dz = 2 at dy = 0 solid masonry sill beneath the front door
                        if (dz == 2 && dy == 0) {
                            setIfInChunk(level, writeBox, dx, 0, 2, slateBricks);
                        } else {
                            setIfInChunk(level, writeBox, dx, dy, dz, water);
                        }
                    }
                }
                fillDownwardSupport(level, writeBox, dx, -5, dz, slate);
            }
        }

        // Moon-Pool Diving Hatch at dy = 1 (dx = -1..+1, dz = -2..0): corner slate curbs + 5 Barrow-Pine Trapdoors
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -2; dz <= 0; dz++) {
                if (Math.abs(dx) == 1 && (dz == -2 || dz == 0)) {
                    setIfInChunk(level, writeBox, dx, 1, dz, slateBricks);
                } else {
                    Direction facing = (dz == -2) ? Direction.SOUTH : (dz == 0 ? Direction.NORTH : Direction.EAST);
                    setIfInChunk(level, writeBox, dx, 1, dz, configureTrapdoor(pineTrapdoor, facing, Half.TOP, false));
                }
            }
        }

        // 5. Wooden Poolside Dock (dx = -4..+4, dz = 3..5, dy = 1) + Connected Barrow-Pine Fence Railings (dy = 2)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = 3; dz <= 5; dz++) {
                boolean slipwayStep = (dz == 5 && Math.abs(dx) <= 1);
                if (slipwayStep) {
                    setIfInChunk(level, writeBox, dx, 1, dz, slabBottom);
                } else {
                    BlockState deck = (Math.abs(dx) == 4 && dz == 5) ? logY : planks;
                    setIfInChunk(level, writeBox, dx, 1, dz, deck);
                }
            }
        }
        // Dock corner log pilings extending down into pool floor + unlit dock bollards at dy = 2 (0 outdoor lanterns!)
        for (int sideX : new int[]{-4, 4}) {
            for (int dy = -3; dy <= 2; dy++) {
                setIfInChunk(level, writeBox, sideX, dy, 5, logY);
            }
        }
        // Connected Barrow-Pine Fence Dock Railings (4 pairs of 2 adjacent fences anchored to lodge wall & corner bollards!)
        BlockState baseFence = nonWaterlogged(pineFence.defaultBlockState());
        setIfInChunk(level, writeBox, -4, 2, 3, baseFence);
        setIfInChunk(level, writeBox, -4, 2, 4, baseFence);
        setIfInChunk(level, writeBox, 4, 2, 3, baseFence);
        setIfInChunk(level, writeBox, 4, 2, 4, baseFence);
        setIfInChunk(level, writeBox, -3, 2, 5, baseFence);
        setIfInChunk(level, writeBox, -2, 2, 5, baseFence);
        setIfInChunk(level, writeBox, 2, 2, 5, baseFence);
        setIfInChunk(level, writeBox, 3, 2, 5, baseFence);

        // 6. Orthogonal 90° Enclosed Lodge Walls (dx = -6..+6, dz = -7..+2, dy = 2..5) + Abyss Glass Viewing Windows
        for (int dy = 2; dy <= 5; dy++) {
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -7; dz <= 2; dz++) {
                    boolean edgeX = (Math.abs(dx) == 6);
                    boolean edgeZ = (dz == -7 || dz == 2);
                    if (!edgeX && !edgeZ) {
                        continue;
                    }
                    if (edgeX && edgeZ) {
                        setIfInChunk(level, writeBox, dx, dy, dz, logY);
                    } else if (edgeZ && Math.abs(dx) == 2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, logY);
                    } else if (edgeX && (dz == -5 || dz == -1)) {
                        setIfInChunk(level, writeBox, dx, dy, dz, logY);
                    } else if (dy == 5) {
                        setIfInChunk(level, writeBox, dx, dy, dz, edgeZ ? stripX : stripZ);
                    } else if (dz == 2 && dx == 0 && (dy == 2 || dy == 3)) {
                        // South dock doorway placed below
                    } else if ((dy == 3 || dy == 4) && dz == -7 && Math.abs(dx) <= 4 && Math.abs(dx) != 2) {
                        // North panoramic Abyss Glass trench viewing window (14 blocks)
                        setIfInChunk(level, writeBox, dx, dy, dz, glass);
                    } else if ((dy == 3 || dy == 4) && edgeX && (dz >= -4 && dz <= -2)) {
                        // West & East Abyss Glass chasm windows (12 blocks)
                        setIfInChunk(level, writeBox, dx, dy, dz, glass);
                    } else if ((dy == 3 || dy == 4) && dz == 2 && Math.abs(dx) == 4) {
                        // South pool-facing Abyss Glass windows (4 blocks)
                        setIfInChunk(level, writeBox, dx, dy, dz, glass);
                    } else if (dy == 2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dz) & 1) == 0 ? slate : slateBricks);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, planks);
                    }
                }
            }
        }
        placeDoor(level, writeBox, pineDoor, 0, 2, 2, Direction.NORTH);

        // 7. Watertight Pitched Barrow-Pine Gabled Roof over Enclosed Lodge (dx = -7..+7, dz = -8..+3, dy = 6..10)
        // Roof slopes along Z centered at dz = -2.5 (paired rows from outer eaves inward)
        int[][] roofPairs = {
                {-8, 3, 6},
                {-7, 2, 7},
                {-6, 1, 8},
                {-5, 0, 9},
                {-4, -1, 10},
                {-3, -2, 10}
        };
        for (int[] rp : roofPairs) {
            int zNorth = rp[0];
            int zSouth = rp[1];
            int ry = rp[2];
            for (int dx = -7; dx <= 7; dx++) {
                if (ry == 10) {
                    BlockState cap = (Math.abs(dx) == 7) ? slabBottom
                            : ((zNorth == -3) ? stripX : planks);
                    setIfInChunk(level, writeBox, dx, ry, zNorth, cap);
                    setIfInChunk(level, writeBox, dx, ry, zSouth, cap);
                } else {
                    setIfInChunk(level, writeBox, dx, ry, zNorth,
                            configureStair(pineStairs, Direction.SOUTH, Half.BOTTOM));
                    setIfInChunk(level, writeBox, dx, ry, zSouth,
                            configureStair(pineStairs, Direction.NORTH, Half.BOTTOM));
                    // Solid gable end walls at dx = -6 and dx = +6
                    if (Math.abs(dx) == 6 && zNorth + 1 <= zSouth - 1) {
                        for (int gz = zNorth + 1; gz <= zSouth - 1; gz++) {
                            BlockState gableBlk = (gz == -3 || gz == -2) ? logY : planks;
                            setIfInChunk(level, writeBox, dx, ry, gz, gableBlk);
                        }
                    }
                }
            }
        }

        // Interior tie-beams at dy = 6 across lodge ceiling
        for (int dz = -6; dz <= 1; dz++) {
            setIfInChunk(level, writeBox, -3, 6, dz, stripZ);
            setIfInChunk(level, writeBox, 3, 6, dz, stripZ);
        }
        // Recessed interior ceiling phosphor blocks directly beneath solid roof slopes
        setIfInChunk(level, writeBox, -2, 6, -2, gillBlock.defaultBlockState());
        setIfInChunk(level, writeBox, 2, 6, -2, gillBlock.defaultBlockState());

        // 8. Strictly Indoor Lanterns (4 indoor lanterns inside enclosed 4-walled + roofed lodge — 0 outdoor lanterns!)
        setIfInChunk(level, writeBox, -3, 5, -4, configureLantern(sporeLantern, true));
        setIfInChunk(level, writeBox, 3, 5, -4, configureLantern(sporeLantern, true));

        setIfInChunk(level, writeBox, -4, 2, -6, basaltY);
        setIfInChunk(level, writeBox, -4, 3, -6, configureLantern(cryptLantern, false));
        setIfInChunk(level, writeBox, 4, 2, -6, basaltY);
        setIfInChunk(level, writeBox, 4, 3, -6, configureLantern(cryptLantern, false));

        // 9. Explorer Diving-Lodge Furnishings & 2 Barrow-Pine Loot Chests
        setIfInChunk(level, writeBox, -5, 2, -6, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 5, 2, -6, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 0, 2, -6, Blocks.SMITHING_TABLE.defaultBlockState());

        setIfInChunk(level, writeBox, -5, 2, 1, configureBarrel(pineBarrel, Direction.UP));
        setIfInChunk(level, writeBox, -5, 3, 1, pottedRimeCap.defaultBlockState());
        setIfInChunk(level, writeBox, 5, 2, 1, configureBarrel(pineBarrel, Direction.UP));
        setIfInChunk(level, writeBox, 5, 3, 1, pottedPineSapling.defaultBlockState());
        setIfInChunk(level, writeBox, -5, 2, 0, slabTop);
        setIfInChunk(level, writeBox, 5, 2, 0, slabTop);

        placeLootChest(level, writeBox, random, pineChest, getWestDivingGearChestPos(), Direction.EAST);
        placeLootChest(level, writeBox, random, pineChest, getEastSampleChestPos(), Direction.WEST);

        // 10. Compute and set FenceBlock NORTH/SOUTH/EAST/WEST boolean connections on all dock railings
        connectAllFences(level, writeBox);
    }

    private void connectAllFences(WorldGenLevel level, BoundingBox writeBox) {
        BoundingBox connectBox = new BoundingBox(
                Math.max(this.boundingBox.minX(), writeBox.minX() - 1),
                this.boundingBox.minY(),
                Math.max(this.boundingBox.minZ(), writeBox.minZ() - 1),
                Math.min(this.boundingBox.maxX(), writeBox.maxX() + 1),
                this.boundingBox.maxY(),
                Math.min(this.boundingBox.maxZ(), writeBox.maxZ() + 1)
        );
        FenceConnectionHelper.connectFencesInBox(level, connectBox);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = connectBox.minY(); y <= connectBox.maxY(); y++) {
            for (int z = connectBox.minZ(); z <= connectBox.maxZ(); z++) {
                for (int x = connectBox.minX(); x <= connectBox.maxX(); x++) {
                    pos.set(x, y, z);
                    BlockState st = level.getBlockState(pos);
                    if (st.getBlock() instanceof FenceBlock fence) {
                        BlockState updated = st
                                .setValue(FenceBlock.NORTH, FenceConnectionHelper.canFenceConnectTo(level, pos, st, Direction.NORTH))
                                .setValue(FenceBlock.SOUTH, FenceConnectionHelper.canFenceConnectTo(level, pos, st, Direction.SOUTH))
                                .setValue(FenceBlock.EAST, FenceConnectionHelper.canFenceConnectTo(level, pos, st, Direction.EAST))
                                .setValue(FenceBlock.WEST, FenceConnectionHelper.canFenceConnectTo(level, pos, st, Direction.WEST));
                        if (updated != st) {
                            level.setBlock(pos.immutable(), updated, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
    }

    private void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState fill) {
        for (int dy = startDy; dy >= -6; dy--) {
            BlockPos p = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
            if (!writeBox.isInside(p)) {
                continue;
            }
            BlockState existing = level.getBlockState(p);
            if (existing.isAir() || existing.canBeReplaced() || !existing.getFluidState().isEmpty()) {
                level.setBlock(p, fill, Block.UPDATE_CLIENTS);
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
        if (base.hasProperty(DoorBlock.FACING)) base = base.setValue(DoorBlock.FACING, facing);
        if (base.hasProperty(DoorBlock.HINGE)) base = base.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT);
        if (base.hasProperty(DoorBlock.OPEN)) base = base.setValue(DoorBlock.OPEN, false);
        BlockState lower = base.hasProperty(DoorBlock.HALF) ? base.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER) : base;
        BlockState upper = base.hasProperty(DoorBlock.HALF) ? base.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER) : base;
        setIfInChunk(level, writeBox, dx, dy, dz, lower);
        setIfInChunk(level, writeBox, dx, dy + 1, dz, upper);
    }

    private void placeLootChest(WorldGenLevel level, BoundingBox writeBox, RandomSource random,
                                Block chestBlock, BlockPos pos, Direction facing) {
        if (!writeBox.isInside(pos)) {
            return;
        }
        BlockState st = chestBlock.defaultBlockState();
        if (st.hasProperty(ChestBlock.FACING)) {
            st = st.setValue(ChestBlock.FACING, facing);
        }
        st = nonWaterlogged(st);
        level.setBlock(pos, st, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof RandomizableContainer container) {
            container.setLootTable(CHEST_LOOT, random.nextLong());
        } else {
            RandomizableContainer.setBlockEntityLootTable(level, random, pos, CHEST_LOOT);
        }
    }

    private static BoundingBox intersectBoxes(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX()), minY = Math.max(a.minY(), b.minY()), minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX()), maxY = Math.min(a.maxY(), b.maxY()), maxZ = Math.min(a.maxZ(), b.maxZ());
        return (minX > maxX || minY > maxY || minZ > maxZ) ? null : new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static BlockState axisLog(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private static BlockState configureSlab(Block block, SlabType type) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) st = st.setValue(SlabBlock.TYPE, type);
        return nonWaterlogged(st);
    }

    private static BlockState configureStair(Block block, Direction facing, Half half) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(StairBlock.FACING)) st = st.setValue(StairBlock.FACING, facing);
        if (st.hasProperty(StairBlock.HALF)) st = st.setValue(StairBlock.HALF, half);
        if (st.hasProperty(StairBlock.SHAPE)) st = st.setValue(StairBlock.SHAPE, StairsShape.STRAIGHT);
        return nonWaterlogged(st);
    }

    private static BlockState configureTrapdoor(Block block, Direction facing, Half half, boolean open) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(HorizontalDirectionalBlock.FACING)) st = st.setValue(HorizontalDirectionalBlock.FACING, facing);
        if (st.hasProperty(TrapDoorBlock.HALF)) st = st.setValue(TrapDoorBlock.HALF, half);
        if (st.hasProperty(TrapDoorBlock.OPEN)) st = st.setValue(TrapDoorBlock.OPEN, open);
        if (st.hasProperty(TrapDoorBlock.POWERED)) st = st.setValue(TrapDoorBlock.POWERED, false);
        return nonWaterlogged(st);
    }

    private static BlockState configureLichen(Block lichenBlock, Direction attachedFace, boolean waterlogged) {
        BlockState st = lichenBlock.defaultBlockState();
        var prop = MultifaceBlock.getFaceProperty(attachedFace);
        if (st.hasProperty(prop)) {
            st = st.setValue(prop, true);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
        }
        return st;
    }

    private static BlockState configureBarrel(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BarrelBlock.FACING)) st = st.setValue(BarrelBlock.FACING, facing);
        return nonWaterlogged(st);
    }

    private static BlockState configureLantern(Block block, boolean hanging) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HANGING)) st = st.setValue(BlockStateProperties.HANGING, hanging);
        return nonWaterlogged(st);
    }

    private static BlockState nonWaterlogged(BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED)
                ? state.setValue(BlockStateProperties.WATERLOGGED, false) : state;
    }

    private static Block resolveAbyssGlass() {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "abyss_essence_enriched_glass"))
                .or(() -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "essence_enriched_glass_abyss")))
                .or(() -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "abyss_glass")))
                .orElse(Blocks.CYAN_STAINED_GLASS);
    }

    private static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path)).orElse(fallback);
    }
}
