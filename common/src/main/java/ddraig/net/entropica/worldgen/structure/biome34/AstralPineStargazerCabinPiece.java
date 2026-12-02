package ddraig.net.entropica.worldgen.structure.biome34;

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
 * Programmatic 3D generator for Biome #34 Approved Structure A:
 * {@code Astral-Pine Stargazer Cabin} ({@code 20 x 18} footprint: {@code dx = -10..+9, dy = -8..+12, dz = -9..+8}).
 * Strictly {@code 0} outdoor lanterns; all lanterns hang inside under solid rafters!
 */
public class AstralPineStargazerCabinPiece extends StructurePiece {

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/astral_pine_stargazer_cabin")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public AstralPineStargazerCabinPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 10, baseY - 8, originZ - 9,
                originX + 9, baseY + 13, originZ + 8
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public AstralPineStargazerCabinPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 10);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 9);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_pine_stargazer_cabin_piece"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestStargazerChestPos() {
        return new BlockPos(this.originX - 4, this.baseY + 2, this.originZ + 3);
    }

    public BlockPos getEastSupplyChestPos() {
        return new BlockPos(this.originX + 4, this.baseY + 2, this.originZ - 3);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        Block pineLog = resolveBlock("astral_pine_log", Blocks.SPRUCE_LOG);
        Block strippedLog = resolveBlock("stripped_astral_pine_log", Blocks.STRIPPED_SPRUCE_LOG);
        Block pinePlanks = resolveBlock("astral_pine_planks", Blocks.SPRUCE_PLANKS);
        Block pineStairs = resolveBlock("astral_pine_stairs", Blocks.SPRUCE_STAIRS);
        Block pineSlab = resolveBlock("astral_pine_slab", Blocks.SPRUCE_SLAB);
        Block pineFence = resolveBlock("astral_pine_fence", Blocks.SPRUCE_FENCE);
        Block pineDoor = resolveBlock("astral_pine_door", Blocks.SPRUCE_DOOR);
        Block pineBarrel = resolveBlock("astral_pine_barrel", Blocks.BARREL);
        Block pineChest = resolveBlock("astral_pine_chest", Blocks.CHEST);

        Block marbleBricks = resolveBlock("astral_marble_bricks", Blocks.QUARTZ_BRICKS);
        Block chiseledMarble = resolveBlock("chiseled_astral_marble", Blocks.CHISELED_QUARTZ_BLOCK);
        Block impactite = resolveBlock("astral_impactite", Blocks.DEEPSLATE_BRICKS);
        Block engravedSlate = resolveBlock("engraved_astral_slate", Blocks.LODESTONE);

        Block astralGlass = resolveBlock("astral_glass", Blocks.PURPLE_STAINED_GLASS);
        Block astralPane = resolveBlock("astral_glass_pane", Blocks.PURPLE_STAINED_GLASS_PANE);
        Block taigaPane = resolveBlock("taiga_glass_pane", Blocks.CYAN_STAINED_GLASS_PANE);

        Block orreryLantern = resolveBlock("celestial_orrery_lantern", Blocks.SOUL_LANTERN);
        Block silverLantern = resolveBlock("silver_pine_lantern", Blocks.LANTERN);

        Block pottedLupine = resolveBlock("potted_astral_lupine", Blocks.POTTED_ALLIUM);
        Block pottedSapling = resolveBlock("potted_astral_pine_sapling", Blocks.POTTED_SPRUCE_SAPLING);

        // 1. Clear interior + deck volume (dy = 2..11)
        for (int dy = 2; dy <= 11; dy++) {
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -7; dz <= 7; dz++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                }
            }
        }

        // 2. Foundation plinth + downward slope support (-8..+8 x -7..+7)
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                boolean isCabinFoot = (dx >= -6 && dx <= 6 && dz >= -5 && dz <= 5);
                BlockState cap = isCabinFoot ? pinePlanks.defaultBlockState()
                        : ((Math.abs(dx) == 8 || Math.abs(dz) == 7) ? marbleBricks.defaultBlockState() : pinePlanks.defaultBlockState());
                if (dx == 0 && dz == 0) {
                    cap = engravedSlate.defaultBlockState();
                }
                setIfInChunk(level, writeBox, dx, 1, dz, cap);
                BlockState foundationFill = (Math.abs(dx) == 8 || Math.abs(dz) == 7) ? impactite.defaultBlockState() : marbleBricks.defaultBlockState();
                setIfInChunk(level, writeBox, dx, 0, dz, foundationFill);
                for (int dy = -1; dy >= -8; dy--) {
                    BlockPos p = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
                    if (writeBox.isInside(p)) {
                        BlockState existing = level.getBlockState(p);
                        if (existing.isAir() || existing.canBeReplaced() || !existing.getFluidState().isEmpty()) {
                            level.setBlock(p, impactite.defaultBlockState(), Block.UPDATE_CLIENTS);
                        } else {
                            break;
                        }
                    }
                }
            }
        }

        // Front South half-slab porch steps (dz = -8, dx = -1..+1)
        for (int dx = -1; dx <= 1; dx++) {
            setIfInChunk(level, writeBox, dx, 0, -8, marbleBricks.defaultBlockState());
            setIfInChunk(level, writeBox, dx, 1, -8, configureSlab(pineSlab, SlabType.BOTTOM));
            for (int dy = -1; dy >= -6; dy--) {
                BlockPos p = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ - 8);
                if (writeBox.isInside(p) && (level.getBlockState(p).isAir() || level.getBlockState(p).canBeReplaced())) {
                    level.setBlock(p, impactite.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }

        // 3. Wraparound Porch Connected Fence Railings (dy = 2 along outer perimeter, open at entry dx = -1..+1, dz = -7)
        for (int dx = -8; dx <= 8; dx++) {
            if (Math.abs(dx) > 1) {
                setIfInChunk(level, writeBox, dx, 2, -7, nonWaterlogged(pineFence.defaultBlockState()));
            }
            setIfInChunk(level, writeBox, dx, 2, 7, nonWaterlogged(pineFence.defaultBlockState()));
        }
        for (int dz = -6; dz <= 6; dz++) {
            setIfInChunk(level, writeBox, -8, 2, dz, nonWaterlogged(pineFence.defaultBlockState()));
            setIfInChunk(level, writeBox, 8, 2, dz, nonWaterlogged(pineFence.defaultBlockState()));
        }

        // 4. Cabin Walls (dx = -6..+6, dz = -5..+5, dy = 2..5)
        for (int dy = 2; dy <= 5; dy++) {
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    boolean edgeX = (Math.abs(dx) == 6);
                    boolean edgeZ = (Math.abs(dz) == 5);
                    if (!edgeX && !edgeZ) {
                        continue;
                    }
                    if (edgeX && edgeZ) {
                        setIfInChunk(level, writeBox, dx, dy, dz, axisLog(pineLog, Direction.Axis.Y));
                    } else if (dy == 5) {
                        setIfInChunk(level, writeBox, dx, dy, dz, axisLog(strippedLog, edgeZ ? Direction.Axis.X : Direction.Axis.Z));
                    } else if (dz == -5 && dx == 0 && (dy == 2 || dy == 3)) {
                        // Door opening handled below
                    } else if ((dy == 3 || dy == 4) && edgeZ && (Math.abs(dx) == 3)) {
                        setIfInChunk(level, writeBox, dx, dy, dz, configurePane(astralPane, Direction.Axis.X));
                    } else if ((dy == 3 || dy == 4) && edgeX && (Math.abs(dz) == 2)) {
                        setIfInChunk(level, writeBox, dx, dy, dz, configurePane(taigaPane, Direction.Axis.Z));
                    } else {
                        Block wallBlk = (dy == 2) ? marbleBricks : ((dy == 4 && (dx + dz) % 4 == 0) ? chiseledMarble : marbleBricks);
                        setIfInChunk(level, writeBox, dx, dy, dz, wallBlk.defaultBlockState());
                    }
                }
            }
        }
        placeDoor(level, writeBox, pineDoor, 0, 2, -5, Direction.SOUTH);

        // 5. Steep Gabled Roof + Astral Glass Stargazer Skylights (sloping in Z: dz = -6..+6 across dx = -7..+7)
        for (int step = 0; step <= 6; step++) {
            int ry = 5 + step;
            int zNeg = -6 + step;
            int zPos = 6 - step;
            for (int dx = -7; dx <= 7; dx++) {
                boolean skylightCol = (dx == -2 || dx == 2) && step >= 2 && step <= 4 && Math.abs(dx) <= 5;
                if (zNeg == zPos) {
                    // Ridge beam at ry = 11, dz = 0 + cap at ry = 12, dz = 0
                    BlockState cap = (Math.abs(dx) <= 4 && dx != 0)
                            ? astralGlass.defaultBlockState()
                            : configureSlab(pineSlab, SlabType.BOTTOM);
                    setIfInChunk(level, writeBox, dx, ry + 1, 0, cap);
                    setIfInChunk(level, writeBox, dx, ry, 0, axisLog(strippedLog, Direction.Axis.X));
                } else {
                    BlockState southSlope = skylightCol ? astralGlass.defaultBlockState()
                            : configureStair(pineStairs, Direction.SOUTH, Half.BOTTOM);
                    BlockState northSlope = skylightCol ? astralGlass.defaultBlockState()
                            : configureStair(pineStairs, Direction.NORTH, Half.BOTTOM);
                    setIfInChunk(level, writeBox, dx, ry, zNeg, southSlope);
                    setIfInChunk(level, writeBox, dx, ry, zPos, northSlope);

                    // Fill gable end triangles at dx = -6 and dx = +6
                    if (Math.abs(dx) == 6 && zNeg + 1 <= zPos - 1) {
                        for (int gz = zNeg + 1; gz <= zPos - 1; gz++) {
                            BlockState gBlk = (gz == 0 && step <= 3)
                                    ? astralGlass.defaultBlockState()
                                    : pinePlanks.defaultBlockState();
                            setIfInChunk(level, writeBox, dx, ry, gz, gBlk);
                        }
                    }
                }
            }
        }

        // 6. Strictly Indoor Rafters, Lanterns & Furnishings (0 outdoor lanterns!)
        setIfInChunk(level, writeBox, 0, 10, 0, configureLantern(orreryLantern, true));
        setIfInChunk(level, writeBox, -4, 5, 0, axisLog(strippedLog, Direction.Axis.Z));
        setIfInChunk(level, writeBox, 4, 5, 0, axisLog(strippedLog, Direction.Axis.Z));
        setIfInChunk(level, writeBox, -4, 4, 0, configureLantern(silverLantern, true));
        setIfInChunk(level, writeBox, 4, 4, 0, configureLantern(silverLantern, true));

        setIfInChunk(level, writeBox, -5, 2, -4, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 5, 2, -4, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, -5, 2, 4, configureBarrel(pineBarrel, Direction.UP));
        setIfInChunk(level, writeBox, 5, 2, 4, configureBarrel(pineBarrel, Direction.UP));
        setIfInChunk(level, writeBox, -5, 3, 4, pottedLupine.defaultBlockState());
        setIfInChunk(level, writeBox, 5, 3, 4, pottedSapling.defaultBlockState());

        placeLootChest(level, writeBox, random, pineChest, getWestStargazerChestPos(), Direction.SOUTH);
        placeLootChest(level, writeBox, random, pineChest, getEastSupplyChestPos(), Direction.SOUTH);

        FenceConnectionHelper.connectFencesInBox(level, writeBox);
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
