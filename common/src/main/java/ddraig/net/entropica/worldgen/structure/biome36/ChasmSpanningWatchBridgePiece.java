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
import net.minecraft.world.level.block.MultifaceBlock;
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
 * Programmatic 3D generator for Biome #36 ({@code 3.36 Cold Abyssal Chasm}) Approved Structure C:
 * {@code Chasm-Spanning Watch-Bridge} ({@code 21 x 9 x 13} superstructure:
 * {@code dx = -10..+10, dy = -3..+9, dz = -4..+4}, plus deep downward {@code Deep-Sea Slate} piers
 * to {@code dy = -14} and soft beveled bridgehead cave clearances).
 *
 * <ul>
 *   <li>Deep downward {@code Deep-Sea Slate}, {@code Deepslate Bricks}, &amp; {@code Polished Basalt}
 *       chasm piers ({@code dx = -7..-5} and {@code +5..+7}) spanning a flooded abyssal cleft.</li>
 *   <li>Connected {@code barrow_pine_fence} approach parapets and flanking exterior side walkways
 *       ({@code 0} disconnected fence posts, {@code 0} outdoor lanterns!).</li>
 *   <li>Central enclosed {@code Deep-Sea Slate} &amp; {@code Barrow Black-Pine} watch-room
 *       ({@code dx = -4..+4, dz = -2..+2}) with {@code Abyss Glass} chasm windows, strictly indoor
 *       lanterns, and {@code 2} {@code barrow_pine_chest} loot chests.</li>
 * </ul>
 */
public class ChasmSpanningWatchBridgePiece extends StructurePiece {

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/chasm_spanning_watch_bridge")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public ChasmSpanningWatchBridgePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 12, baseY - 14, originZ - 6,
                originX + 12, baseY + 10, originZ + 6
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public ChasmSpanningWatchBridgePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 12);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 14);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 6);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.CHASM_SPANNING_WATCH_BRIDGE_PIECE.isPresent()) {
            return ModStructures.CHASM_SPANNING_WATCH_BRIDGE_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chasm_spanning_watch_bridge_piece"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getNorthWestWatchChestPos() {
        return new BlockPos(this.originX - 3, this.baseY + 2, this.originZ - 1);
    }

    public BlockPos getSouthEastWatchChestPos() {
        return new BlockPos(this.originX + 3, this.baseY + 2, this.originZ + 1);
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
        Block pineChest = resolveBlock("barrow_pine_chest", Blocks.CHEST);
        Block pineBarrel = resolveBlock("barrow_pine_barrel", Blocks.BARREL);
        Block abyssGlass = resolveAbyssGlass();
        Block gillBlock = resolveBlock("abyssal_lantern_cap_gill_block", Blocks.SEA_LANTERN);
        Block abyssalLichen = resolveBlock("abyssal_lichen", Blocks.GLOW_LICHEN);
        Block rimeCap = resolveBlock("rime_cap_mushroom", Blocks.BROWN_MUSHROOM);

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
        BlockState glass = nonWaterlogged(abyssGlass.defaultBlockState());
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Carve clean cavern pocket & West/East bridgehead approaches with soft beveled ceiling transition
        for (int dy = 1; dy <= 10; dy++) {
            for (int dx = -12; dx <= 12; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    double nx = dx / 12.5D;
                    double nz = dz / 6.5D;
                    double ny = Math.max(0.0D, (dy - 4.0D) / 6.5D);
                    if (nx * nx + nz * nz + ny * ny <= 1.12D) {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    } else if (nx * nx + nz * nz + ny * ny <= 1.28D && dy >= 7) {
                        setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dy + dz) % 4 == 0) ? moss : slate);
                    }
                }
            }
        }

        // Carve under-arch chasm cleft (dx = -4..+4, dz = -4..+4, dy = -3..0) with cold trench water pool at dy = -3
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                setIfInChunk(level, writeBox, dx, -4, dz, ((dx + dz) % 3 == 0) ? blueIce : slate);
                setIfInChunk(level, writeBox, dx, -3, dz,
                        (Math.abs(dz) == 4) ? blueIce : Blocks.WATER.defaultBlockState());
                for (int dy = -2; dy <= 0; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
            }
        }

        // 2. West & East Bridgehead Stone Abutments (dx = -10..-9 and +9..+10, dz = -3..+3) + Half-Slab Steps
        for (int sideSign : new int[]{-1, 1}) {
            int outerX = sideSign * 10;
            int innerX = sideSign * 9;
            for (int dz = -3; dz <= 3; dz++) {
                setIfInChunk(level, writeBox, outerX, 0, dz, ((dz & 1) == 0) ? slate : moss);
                fillDownwardPier(level, writeBox, outerX, -1, dz, slate);
                if (Math.abs(dz) <= 2) {
                    setIfInChunk(level, writeBox, outerX, 1, dz, slabBottom);
                } else {
                    setIfInChunk(level, writeBox, outerX, 1, dz, slateBricks);
                    if (Math.abs(dz) == 3) {
                        setIfInChunk(level, writeBox, outerX, 1, dz, moss);
                        setIfInChunk(level, writeBox, outerX, 2, dz, rimeCap.defaultBlockState());
                    }
                }

                setIfInChunk(level, writeBox, innerX, 0, dz, slateBricks);
                fillDownwardPier(level, writeBox, innerX, -1, dz, slate);
            }
        }

        // 3. Deep Downward Deep-Sea Slate & Polished Basalt Bridge Piers (dx = -7..-5 & +5..+7, dz = -3..+3)
        for (int sideSign : new int[]{-1, 1}) {
            int minX = (sideSign < 0) ? -7 : 5;
            int maxX = (sideSign < 0) ? -5 : 7;
            for (int dx = minX; dx <= maxX; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    boolean cornerRib = (dx == minX || dx == maxX) && Math.abs(dz) == 3;
                    BlockState pierBlock = cornerRib ? basaltY
                            : (((dx + dz) & 1) == 0 ? slate : slateBricks);
                    for (int dy = 0; dy >= -3; dy--) {
                        BlockState course = (dy == -3 && Math.abs(dz) == 3) ? blueIce : pierBlock;
                        setIfInChunk(level, writeBox, dx, dy, dz, course);
                    }
                    fillDownwardPier(level, writeBox, dx, -4, dz, cornerRib ? basaltY : slate);
                }
            }
            // Natural Abyssal Lichen on inner chasm-facing pier walls at dy = -2
            int chasmFaceX = (sideSign < 0) ? -4 : 4;
            Direction attachDir = (sideSign < 0) ? Direction.WEST : Direction.EAST;
            setIfInChunk(level, writeBox, chasmFaceX, -2, -2, configureLichen(abyssalLichen, attachDir, false));
            setIfInChunk(level, writeBox, chasmFaceX, -2, 2, configureLichen(abyssalLichen, attachDir, false));
        }

        // Under-deck arch ribs spanning between piers across dx = -4..+4 (dy = -1..0)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz : new int[]{-2, 0, 2}) {
                if (Math.abs(dx) == 4) {
                    setIfInChunk(level, writeBox, dx, -1, dz, slateBricks);
                    setIfInChunk(level, writeBox, dx, 0, dz, slateBricks);
                } else if (Math.abs(dx) == 3) {
                    Direction archFace = (dx < 0) ? Direction.WEST : Direction.EAST;
                    setIfInChunk(level, writeBox, dx, 0, dz, configureStair(pineStairs, archFace, Half.TOP));
                } else {
                    setIfInChunk(level, writeBox, dx, 0, dz, stripX);
                }
            }
            // Cantilevered corbels supporting the dz = +-3..+-4 exterior side walkways
            for (int zSign : new int[]{-1, 1}) {
                Direction corbelFace = (zSign < 0) ? Direction.SOUTH : Direction.NORTH;
                setIfInChunk(level, writeBox, dx, 0, zSign * 3, slateBricks);
                setIfInChunk(level, writeBox, dx, 0, zSign * 4, configureStair(pineStairs, corbelFace, Half.TOP));
            }
        }

        // 4. Bridge Roadway Deck (dx = -9..+9, dy = 1) + Exterior Flanking Side Walkways (dx = -4..+4, dz = +-3..+-4)
        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockState deckTile;
                if (Math.abs(dx) <= 4 && Math.abs(dz) <= 2) {
                    // Enclosed Watch-Room floor
                    boolean wallSill = (Math.abs(dx) == 4 || Math.abs(dz) == 2);
                    deckTile = wallSill ? slateBricks : planks;
                } else if (Math.abs(dz) == 3 && Math.abs(dx) >= 5) {
                    deckTile = stripX;
                } else {
                    deckTile = planks;
                }
                setIfInChunk(level, writeBox, dx, 1, dz, deckTile);
            }
        }
        for (int dx = -4; dx <= 4; dx++) {
            setIfInChunk(level, writeBox, dx, 1, -4, stripX);
            setIfInChunk(level, writeBox, dx, 1, 4, stripX);
        }

        // 5. Connected Barrow-Pine Fence Parapet & Side-Walkway Railings (dy = 2 — 0 outdoor lanterns!)
        BlockState baseFence = nonWaterlogged(pineFence.defaultBlockState());
        for (int zSign : new int[]{-1, 1}) {
            int approachRailZ = zSign * 3;
            int bypassRailZ = zSign * 4;

            // Approach span unlit end posts at |dx| = 9 and |dx| = 5 + 3 contiguous fences between them
            setIfInChunk(level, writeBox, -9, 2, approachRailZ, logY);
            setIfInChunk(level, writeBox, -5, 2, approachRailZ, logY);
            for (int dx = -8; dx <= -6; dx++) {
                setIfInChunk(level, writeBox, dx, 2, approachRailZ, baseFence);
            }

            setIfInChunk(level, writeBox, 5, 2, approachRailZ, logY);
            setIfInChunk(level, writeBox, 9, 2, approachRailZ, logY);
            for (int dx = 6; dx <= 8; dx++) {
                setIfInChunk(level, writeBox, dx, 2, approachRailZ, baseFence);
            }

            // Side-walkway unlit corner posts at |dx| = 4 + 7 contiguous fences along dx = -3..+3
            setIfInChunk(level, writeBox, -4, 2, bypassRailZ, logY);
            setIfInChunk(level, writeBox, 4, 2, bypassRailZ, logY);
            for (int dx = -3; dx <= 3; dx++) {
                setIfInChunk(level, writeBox, dx, 2, bypassRailZ, baseFence);
            }
        }

        // 6. Central Enclosed Watch-Room Walls (dx = -4..+4, dz = -2..+2, dy = 2..6) + Abyss Glass Windows
        for (int dy = 2; dy <= 6; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    boolean edgeX = (Math.abs(dx) == 4);
                    boolean edgeZ = (Math.abs(dz) == 2);
                    if (!edgeX && !edgeZ) {
                        continue;
                    }
                    if (edgeX && edgeZ) {
                        setIfInChunk(level, writeBox, dx, dy, dz, (dy == 2) ? slateBricks : logY);
                    } else if (dy == 6) {
                        setIfInChunk(level, writeBox, dx, dy, dz, edgeZ ? stripX : stripZ);
                    } else if (edgeX && dz == 0 && (dy == 2 || dy == 3)) {
                        // West & East bridge doors placed below
                    } else if ((dy == 3 || dy == 4) && edgeZ && Math.abs(dx) <= 2) {
                        // North & South Abyss Glass chasm lookout windows (20 blocks total)
                        setIfInChunk(level, writeBox, dx, dy, dz, glass);
                    } else if (dy == 2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dz) & 1) == 0 ? slate : slateBricks);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, planks);
                    }
                }
            }
        }
        placeDoor(level, writeBox, pineDoor, -4, 2, 0, Direction.EAST);
        placeDoor(level, writeBox, pineDoor, 4, 2, 0, Direction.WEST);

        // 7. Solid Pitched Watch-Room Roof (dx = -5..+5, dz = -3..+3, dy = 7..9)
        for (int dx = -5; dx <= 5; dx++) {
            // dy = 7: eave stairs at |dz| == 3 + solid planks ceiling over dz = -2..+2
            setIfInChunk(level, writeBox, dx, 7, -3, configureStair(pineStairs, Direction.SOUTH, Half.BOTTOM));
            setIfInChunk(level, writeBox, dx, 7, 3, configureStair(pineStairs, Direction.NORTH, Half.BOTTOM));
            for (int dz = -2; dz <= 2; dz++) {
                setIfInChunk(level, writeBox, dx, 7, dz, planks);
            }

            // dy = 8: mid roof slopes at |dz| == 2 + solid core dz = -1..+1
            setIfInChunk(level, writeBox, dx, 8, -2, configureStair(pineStairs, Direction.SOUTH, Half.BOTTOM));
            setIfInChunk(level, writeBox, dx, 8, 2, configureStair(pineStairs, Direction.NORTH, Half.BOTTOM));
            for (int dz = -1; dz <= 1; dz++) {
                setIfInChunk(level, writeBox, dx, 8, dz, (dz == 0) ? stripX : planks);
            }

            // dy = 9: ridge cap
            setIfInChunk(level, writeBox, dx, 9, -1, slabBottom);
            setIfInChunk(level, writeBox, dx, 9, 1, slabBottom);
            setIfInChunk(level, writeBox, dx, 9, 0, (Math.abs(dx) == 5) ? slateBricks : slabBottom);
        }

        // 8. Strictly Indoor Watch-Room Lanterns & Furnishings (0 outdoor lanterns!)
        setIfInChunk(level, writeBox, -2, 6, 0, stripZ);
        setIfInChunk(level, writeBox, 2, 6, 0, stripZ);
        setIfInChunk(level, writeBox, 0, 6, 0, gillBlock.defaultBlockState());
        setIfInChunk(level, writeBox, -2, 5, 0, configureLantern(sporeLantern, true));
        setIfInChunk(level, writeBox, 2, 5, 0, configureLantern(cryptLantern, true));

        setIfInChunk(level, writeBox, 0, 2, -1, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 0, 2, 1, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 3, 2, -1, configureBarrel(pineBarrel, Direction.UP));
        setIfInChunk(level, writeBox, -3, 2, 1, configureBarrel(pineBarrel, Direction.UP));

        placeLootChest(level, writeBox, random, pineChest, getNorthWestWatchChestPos(), Direction.SOUTH);
        placeLootChest(level, writeBox, random, pineChest, getSouthEastWatchChestPos(), Direction.NORTH);

        // 9. Compute and set FenceBlock NORTH/SOUTH/EAST/WEST boolean connections on all bridge railings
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
                    if (st.getBlock() instanceof FenceBlock) {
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

    private void fillDownwardPier(WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState fill) {
        for (int dy = startDy; dy >= -14; dy--) {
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
