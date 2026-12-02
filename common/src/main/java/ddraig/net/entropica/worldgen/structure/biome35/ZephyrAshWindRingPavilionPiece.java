package ddraig.net.entropica.worldgen.structure.biome35;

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
 * Programmatic 3D generator for Biome #35 Approved Structure A:
 * {@code Zephyr-Ash Wind-Ring Pavilion} ({@code 19 x 19} footprint: {@code dx = -9..+9, dy = -8..+12, dz = -9..+9}).
 * Strictly {@code 0} outdoor lanterns and {@code 0} cores/anchors/portcullises; all lanterns sit indoors under solid roofs!
 */
public class ZephyrAshWindRingPavilionPiece extends StructurePiece {

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/zephyr_ash_wind_ring_pavilion")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public ZephyrAshWindRingPavilionPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 10, baseY - 8, originZ - 10,
                originX + 10, baseY + 13, originZ + 10
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public ZephyrAshWindRingPavilionPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 10);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 10);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ash_wind_ring_pavilion_piece"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestPavilionChestPos() {
        return new BlockPos(this.originX - 4, this.baseY + 2, this.originZ);
    }

    public BlockPos getEastPavilionChestPos() {
        return new BlockPos(this.originX + 4, this.baseY + 2, this.originZ);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        Block ashLog = resolveBlock("zephyr_ash_log", Blocks.BIRCH_LOG);
        Block strippedAshLog = resolveBlock("stripped_zephyr_ash_log", Blocks.STRIPPED_BIRCH_LOG);
        Block ashPlanks = resolveBlock("zephyr_ash_planks", Blocks.BIRCH_PLANKS);
        Block ashStairs = resolveBlock("zephyr_ash_stairs", Blocks.BIRCH_STAIRS);
        Block ashSlab = resolveBlock("zephyr_ash_slab", Blocks.BIRCH_SLAB);
        Block ashFence = resolveBlock("zephyr_ash_fence", Blocks.BIRCH_FENCE);
        Block ashDoor = resolveBlock("zephyr_ash_door", Blocks.BIRCH_DOOR);
        Block ashBarrel = resolveBlock("zephyr_ash_barrel", Blocks.BARREL);
        Block ashChest = resolveBlock("zephyr_ash_chest", Blocks.CHEST);

        Block calcite = Blocks.CALCITE;
        Block aegisStone = resolveBlock("aegis_plated_stone", Blocks.TUFF);
        Block aegisQuartz = resolveBlock("aegis_quartz_block", Blocks.QUARTZ_BLOCK);

        Block auraGlass = resolveBlock("aura_glass", Blocks.LIGHT_BLUE_STAINED_GLASS);
        Block aegisGlass = resolveBlock("aegis_glass", Blocks.CYAN_STAINED_GLASS);
        Block auraPane = resolveBlock("aura_glass_pane", Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
        Block aegisPane = resolveBlock("aegis_glass_pane", Blocks.CYAN_STAINED_GLASS_PANE);

        Block windBaffleLantern = resolveBlock("wind_baffle_lantern", Blocks.LANTERN);
        Block aegisScreeLantern = resolveBlock("aegis_scree_lantern", Blocks.SOUL_LANTERN);

        Block pottedEdelweiss = resolveBlock("potted_alpine_edelweiss", Blocks.POTTED_OXEYE_DAISY);
        Block pottedWindBell = resolveBlock("potted_aura_wind_bell", Blocks.POTTED_AZURE_BLUET);

        // 1. Clear interior, porch, and cupola volume (dy = 2..12 across -9..+9)
        for (int dy = 2; dy <= 12; dy++) {
            for (int dx = -9; dx <= 9; dx++) {
                for (int dz = -9; dz <= 9; dz++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                }
            }
        }

        // 2. Orthogonal 17x17 Foundation Plinth (-8..+8 x -8..+8) + downward slope support
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                boolean outerRim = (Math.abs(dx) == 8 || Math.abs(dz) == 8);
                boolean wallRing = (Math.abs(dx) == 6 && Math.abs(dz) <= 6)
                        || (Math.abs(dz) == 6 && Math.abs(dx) <= 6);
                BlockState cap;
                if (dx == 0 && dz == 0) {
                    cap = aegisQuartz.defaultBlockState();
                } else if (Math.abs(dx) + Math.abs(dz) == 1 || (Math.abs(dx) == 2 && Math.abs(dz) == 2)) {
                    cap = calcite.defaultBlockState();
                } else if (outerRim) {
                    cap = ((dx + dz) & 1) == 0 ? calcite.defaultBlockState() : aegisStone.defaultBlockState();
                } else if (wallRing) {
                    cap = calcite.defaultBlockState();
                } else {
                    cap = ashPlanks.defaultBlockState();
                }
                setIfInChunk(level, writeBox, dx, 1, dz, cap);

                BlockState subFill = outerRim ? aegisStone.defaultBlockState() : calcite.defaultBlockState();
                setIfInChunk(level, writeBox, dx, 0, dz, subFill);
                fillDownwardSupport(level, writeBox, dx, -1, dz, aegisStone.defaultBlockState());
            }
        }

        // North & South Calcite + Zephyr-Ash Slab Entry Steps (dz = -9 and dz = +9, dx = -1..+1)
        for (int sign : new int[]{-1, 1}) {
            int stepZ = sign * 9;
            for (int dx = -1; dx <= 1; dx++) {
                setIfInChunk(level, writeBox, dx, 0, stepZ, calcite.defaultBlockState());
                setIfInChunk(level, writeBox, dx, 1, stepZ, configureSlab(ashSlab, SlabType.BOTTOM));
                fillDownwardSupport(level, writeBox, dx, -1, stepZ, aegisStone.defaultBlockState());
            }
        }

        // 3. Connected Wraparound Zephyr-Ash Fence Porch Railings (dy = 2 along |dx|==8 or |dz|==8, open at N/S steps)
        for (int dx = -8; dx <= 8; dx++) {
            if (Math.abs(dx) > 1) {
                setIfInChunk(level, writeBox, dx, 2, -8, nonWaterlogged(ashFence.defaultBlockState()));
                setIfInChunk(level, writeBox, dx, 2, 8, nonWaterlogged(ashFence.defaultBlockState()));
            }
        }
        for (int dz = -7; dz <= 7; dz++) {
            setIfInChunk(level, writeBox, -8, 2, dz, nonWaterlogged(ashFence.defaultBlockState()));
            setIfInChunk(level, writeBox, 8, 2, dz, nonWaterlogged(ashFence.defaultBlockState()));
        }

        // 4. Orthogonal 13x13 Pavilion Walls (dx = -6..+6, dz = -6..+6, dy = 2..5)
        for (int dy = 2; dy <= 5; dy++) {
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    boolean edgeX = (Math.abs(dx) == 6);
                    boolean edgeZ = (Math.abs(dz) == 6);
                    if (!edgeX && !edgeZ) {
                        continue;
                    }
                    if (edgeX && edgeZ) {
                        setIfInChunk(level, writeBox, dx, dy, dz, axisLog(ashLog, Direction.Axis.Y));
                    } else if ((edgeZ && Math.abs(dx) == 2) || (edgeX && Math.abs(dz) == 2)) {
                        setIfInChunk(level, writeBox, dx, dy, dz, axisLog(ashLog, Direction.Axis.Y));
                    } else if (dy == 5) {
                        setIfInChunk(level, writeBox, dx, dy, dz,
                                axisLog(strippedAshLog, edgeZ ? Direction.Axis.X : Direction.Axis.Z));
                    } else if (edgeZ && dx == 0 && (dy == 2 || dy == 3)) {
                        // North & South doorway openings placed below
                    } else if ((dy == 3 || dy == 4) && edgeZ && Math.abs(dx) == 4) {
                        setIfInChunk(level, writeBox, dx, dy, dz, configurePane(auraPane, Direction.Axis.X));
                    } else if ((dy == 3 || dy == 4) && edgeX && (dz == 0 || Math.abs(dz) == 4)) {
                        Block paneBlk = (dz == 0) ? aegisPane : auraPane;
                        setIfInChunk(level, writeBox, dx, dy, dz, configurePane(paneBlk, Direction.Axis.Z));
                    } else if (dy == 2) {
                        Block wainscot = ((dx + dz) & 1) == 0 ? calcite : aegisStone;
                        setIfInChunk(level, writeBox, dx, dy, dz, wainscot.defaultBlockState());
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, ashPlanks.defaultBlockState());
                    }
                }
            }
        }
        placeDoor(level, writeBox, ashDoor, 0, 2, -6, Direction.SOUTH);
        placeDoor(level, writeBox, ashDoor, 0, 2, 6, Direction.NORTH);

        // 5. Tiered Orthogonal Pavilion Roof (dy = 6..7) + Central Aura/Aegis Glass Skylight Cupola (dy = 8..10)
        // Lower eave skirt at dy = 6 (-7..+7)
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 7) {
                    if (Math.abs(dx) == 7 && Math.abs(dz) == 7) {
                        setIfInChunk(level, writeBox, dx, 6, dz, configureSlab(ashSlab, SlabType.BOTTOM));
                    } else if (dz == -7) {
                        setIfInChunk(level, writeBox, dx, 6, dz, configureStair(ashStairs, Direction.SOUTH, Half.BOTTOM));
                    } else if (dz == 7) {
                        setIfInChunk(level, writeBox, dx, 6, dz, configureStair(ashStairs, Direction.NORTH, Half.BOTTOM));
                    } else if (dx == -7) {
                        setIfInChunk(level, writeBox, dx, 6, dz, configureStair(ashStairs, Direction.EAST, Half.BOTTOM));
                    } else {
                        setIfInChunk(level, writeBox, dx, 6, dz, configureStair(ashStairs, Direction.WEST, Half.BOTTOM));
                    }
                } else if (cheb == 6) {
                    setIfInChunk(level, writeBox, dx, 6, dz, ashPlanks.defaultBlockState());
                }
            }
        }

        // Solid mid-roof deck at dy = 7 (-5..+5, open inside -2..+2 for skylight cupola shaft)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb <= 1) {
                    continue;
                }
                if (cheb == 5) {
                    if (Math.abs(dx) == 5 && Math.abs(dz) == 5) {
                        setIfInChunk(level, writeBox, dx, 7, dz, calcite.defaultBlockState());
                    } else if (dz == -5) {
                        setIfInChunk(level, writeBox, dx, 7, dz, configureStair(ashStairs, Direction.SOUTH, Half.BOTTOM));
                    } else if (dz == 5) {
                        setIfInChunk(level, writeBox, dx, 7, dz, configureStair(ashStairs, Direction.NORTH, Half.BOTTOM));
                    } else if (dx == -5) {
                        setIfInChunk(level, writeBox, dx, 7, dz, configureStair(ashStairs, Direction.EAST, Half.BOTTOM));
                    } else {
                        setIfInChunk(level, writeBox, dx, 7, dz, configureStair(ashStairs, Direction.WEST, Half.BOTTOM));
                    }
                } else if (dx == 0 || dz == 0) {
                    setIfInChunk(level, writeBox, dx, 7, dz,
                            axisLog(strippedAshLog, dz == 0 ? Direction.Axis.X : Direction.Axis.Z));
                } else {
                    setIfInChunk(level, writeBox, dx, 7, dz, ashPlanks.defaultBlockState());
                }
            }
        }

        // Upper roof collar at dy = 8 (-3..+3) & Central Wind-Ring Skylight Cupola (-2..+2, dy = 8..10)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) == 3) {
                    setIfInChunk(level, writeBox, dx, 8, dz, configureSlab(ashSlab, SlabType.BOTTOM));
                }
            }
        }
        for (int dy = 8; dy <= 9; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != 2) {
                        continue;
                    }
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, axisLog(ashLog, Direction.Axis.Y));
                    } else {
                        Block cupolaGlass = (dy == 8) ? auraGlass : aegisGlass;
                        setIfInChunk(level, writeBox, dx, dy, dz, cupolaGlass.defaultBlockState());
                    }
                }
            }
        }
        // Skylight Cupola Crown Dome at dy = 10 (-2..+2)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) == 2) {
                    setIfInChunk(level, writeBox, dx, 10, dz, configureSlab(ashSlab, SlabType.BOTTOM));
                } else {
                    Block domeGlass = ((dx + dz) & 1) == 0 ? auraGlass : aegisGlass;
                    setIfInChunk(level, writeBox, dx, 10, dz, domeGlass.defaultBlockState());
                }
            }
        }

        // 6. Strictly Indoor Lanterns (4 indoor lanterns directly under solid roof blocks — 0 outdoor lanterns!)
        setIfInChunk(level, writeBox, -4, 2, -4, calcite.defaultBlockState());
        setIfInChunk(level, writeBox, -4, 3, -4, configureLantern(windBaffleLantern, false));
        setIfInChunk(level, writeBox, 4, 2, 4, calcite.defaultBlockState());
        setIfInChunk(level, writeBox, 4, 3, 4, configureLantern(windBaffleLantern, false));

        setIfInChunk(level, writeBox, -3, 6, 0, configureLantern(aegisScreeLantern, true));
        setIfInChunk(level, writeBox, 3, 6, 0, configureLantern(aegisScreeLantern, true));

        // 7. Indoor Mountaineer Furnishings & 2 Loot Chests
        setIfInChunk(level, writeBox, -5, 2, -5, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 5, 2, -5, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, -5, 2, 5, configureBarrel(ashBarrel, Direction.UP));
        setIfInChunk(level, writeBox, 5, 2, 5, configureBarrel(ashBarrel, Direction.UP));
        setIfInChunk(level, writeBox, -5, 3, 5, pottedEdelweiss.defaultBlockState());
        setIfInChunk(level, writeBox, 5, 3, 5, pottedWindBell.defaultBlockState());

        placeLootChest(level, writeBox, random, ashChest, getWestPavilionChestPos(), Direction.EAST);
        placeLootChest(level, writeBox, random, ashChest, getEastPavilionChestPos(), Direction.WEST);

        FenceConnectionHelper.connectFencesInBox(level, writeBox);
    }

    private void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState fill) {
        for (int dy = startDy; dy >= -8; dy--) {
            BlockPos p = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
            if (writeBox.isInside(p)) {
                BlockState existing = level.getBlockState(p);
                if (existing.isAir() || existing.canBeReplaced() || !existing.getFluidState().isEmpty()) {
                    level.setBlock(p, fill, Block.UPDATE_CLIENTS);
                } else {
                    break;
                }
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
        if (!writeBox.isInside(pos)) return;
        BlockState st = chestBlock.defaultBlockState();
        if (st.hasProperty(ChestBlock.FACING)) st = st.setValue(ChestBlock.FACING, facing);
        st = nonWaterlogged(st);
        level.setBlock(pos, st, Block.UPDATE_CLIENTS);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, CHEST_LOOT);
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

    private static BlockState configurePane(Block block, Direction.Axis wallAxis) {
        BlockState st = nonWaterlogged(block.defaultBlockState());
        if (wallAxis == Direction.Axis.X) {
            if (st.hasProperty(CrossCollisionBlock.EAST)) st = st.setValue(CrossCollisionBlock.EAST, true);
            if (st.hasProperty(CrossCollisionBlock.WEST)) st = st.setValue(CrossCollisionBlock.WEST, true);
        } else {
            if (st.hasProperty(CrossCollisionBlock.NORTH)) st = st.setValue(CrossCollisionBlock.NORTH, true);
            if (st.hasProperty(CrossCollisionBlock.SOUTH)) st = st.setValue(CrossCollisionBlock.SOUTH, true);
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

    private static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path)).orElse(fallback);
    }
}
