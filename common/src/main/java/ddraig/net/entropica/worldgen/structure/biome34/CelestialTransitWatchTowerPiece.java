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
import net.minecraft.world.level.block.LadderBlock;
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
 * Programmatic 3D generator for Biome #34 Approved Structure C:
 * {@code Celestial Transit Watch-Tower} ({@code 16 x 16} footprint: {@code dx = -8..+7, dy = -8..+17, dz = -8..+7}).
 * Strictly {@code 0} outdoor lanterns; sealed Astral Glass observatory dome lit from within!
 */
public class CelestialTransitWatchTowerPiece extends StructurePiece {

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/celestial_transit_watch_tower")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public CelestialTransitWatchTowerPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 8, baseY - 8, originZ - 8,
                originX + 7, baseY + 17, originZ + 7
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public CelestialTransitWatchTowerPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 8);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 8);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "celestial_transit_watch_tower_piece"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getGroundChartChestPos() {
        return new BlockPos(this.originX - 2, this.baseY + 2, this.originZ + 2);
    }

    public BlockPos getDomeTransitChestPos() {
        return new BlockPos(this.originX + 2, this.baseY + 12, this.originZ - 2);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        Block pineLog = resolveBlock("astral_pine_log", Blocks.SPRUCE_LOG);
        Block pinePlanks = resolveBlock("astral_pine_planks", Blocks.SPRUCE_PLANKS);
        Block pineSlab = resolveBlock("astral_pine_slab", Blocks.SPRUCE_SLAB);
        Block pineFence = resolveBlock("astral_pine_fence", Blocks.SPRUCE_FENCE);
        Block pineDoor = resolveBlock("astral_pine_door", Blocks.SPRUCE_DOOR);
        Block pineBarrel = resolveBlock("astral_pine_barrel", Blocks.BARREL);
        Block pineChest = resolveBlock("astral_pine_chest", Blocks.CHEST);

        Block marbleBricks = resolveBlock("astral_marble_bricks", Blocks.QUARTZ_BRICKS);
        Block chiseledMarble = resolveBlock("chiseled_astral_marble", Blocks.CHISELED_QUARTZ_BLOCK);
        Block starlightPillar = resolveBlock("starlight_pillar", Blocks.QUARTZ_PILLAR);
        Block impactite = resolveBlock("astral_impactite", Blocks.DEEPSLATE_BRICKS);
        Block engravedSlate = resolveBlock("engraved_astral_slate", Blocks.LODESTONE);

        Block astralGlass = resolveBlock("astral_glass", Blocks.PURPLE_STAINED_GLASS);
        Block taigaGlass = resolveBlock("taiga_glass", Blocks.CYAN_STAINED_GLASS);
        Block astralPane = resolveBlock("astral_glass_pane", Blocks.PURPLE_STAINED_GLASS_PANE);

        Block orreryLantern = resolveBlock("celestial_orrery_lantern", Blocks.SOUL_LANTERN);
        Block silverLantern = resolveBlock("silver_pine_lantern", Blocks.LANTERN);

        Block pottedFern = resolveBlock("potted_silver_star_fern", Blocks.POTTED_FERN);
        Block pottedLupine = resolveBlock("potted_astral_lupine", Blocks.POTTED_ALLIUM);

        // 1. Clear tower & balcony air volume (dy = 2..16)
        for (int dy = 2; dy <= 16; dy++) {
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                }
            }
        }

        // 2. Stepped foundation plinth (dx = -5..+5, dz = -5..+5)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                boolean inner = Math.abs(dx) <= 3 && Math.abs(dz) <= 3;
                BlockState floor = inner ? pinePlanks.defaultBlockState() : marbleBricks.defaultBlockState();
                if (dx == 0 && dz == 0) floor = engravedSlate.defaultBlockState();
                setIfInChunk(level, writeBox, dx, 1, dz, floor);
                setIfInChunk(level, writeBox, dx, 0, dz, impactite.defaultBlockState());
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

        // South entry steps (dz = -6, dx = -1..+1)
        for (int dx = -1; dx <= 1; dx++) {
            setIfInChunk(level, writeBox, dx, 0, -6, impactite.defaultBlockState());
            setIfInChunk(level, writeBox, dx, 1, -6, configureSlab(pineSlab, SlabType.BOTTOM));
        }

        // 3. Tower Masonry & Corner Pillars (dx = -4..+4, dz = -4..+4, dy = 2..11)
        for (int dy = 2; dy <= 11; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    boolean edgeX = Math.abs(dx) == 4;
                    boolean edgeZ = Math.abs(dz) == 4;
                    if (!edgeX && !edgeZ) {
                        // Intermediate floors at dy = 6 and dy = 11 (leave ladder shaft at dx=0, dz=3!)
                        if ((dy == 6 || dy == 11) && !(dx == 0 && dz == 3)) {
                            BlockState fl = (dx == 0 && dz == 0) ? engravedSlate.defaultBlockState() : pinePlanks.defaultBlockState();
                            setIfInChunk(level, writeBox, dx, dy, dz, fl);
                        }
                        continue;
                    }
                    if (edgeX && edgeZ) {
                        setIfInChunk(level, writeBox, dx, dy, dz, axisLog(starlightPillar, Direction.Axis.Y));
                    } else if (dy == 6 || dy == 11) {
                        setIfInChunk(level, writeBox, dx, dy, dz, impactite.defaultBlockState());
                    } else if (dz == -4 && dx == 0 && (dy == 2 || dy == 3)) {
                        // Ground door opening
                    } else if (dz == -4 && dx == 0 && (dy == 7 || dy == 8)) {
                        // Mid-level balcony doorway
                    } else if ((dy == 3 || dy == 4 || dy == 8 || dy == 9) && edgeX && dz == 0) {
                        setIfInChunk(level, writeBox, dx, dy, dz, configurePane(astralPane, Direction.Axis.Z));
                    } else if ((dy == 3 || dy == 4 || dy == 8 || dy == 9) && dz == 4 && Math.abs(dx) == 2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, configurePane(astralPane, Direction.Axis.X));
                    } else {
                        Block wb = (dy == 5 || dy == 10) ? chiseledMarble : marbleBricks;
                        setIfInChunk(level, writeBox, dx, dy, dz, wb.defaultBlockState());
                    }
                }
            }
        }
        placeDoor(level, writeBox, pineDoor, 0, 2, -4, Direction.SOUTH);
        placeDoor(level, writeBox, pineDoor, 0, 7, -4, Direction.SOUTH);

        // 4. Mid-level Wraparound Balcony at dy = 6..7 (dx = -5..+5, dz = -5..+5 outside walls)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                if (Math.abs(dx) == 5 || Math.abs(dz) == 5) {
                    setIfInChunk(level, writeBox, dx, 6, dz, pinePlanks.defaultBlockState());
                    setIfInChunk(level, writeBox, dx, 7, dz, nonWaterlogged(pineFence.defaultBlockState()));
                }
            }
        }

        // 5. Sealed Top Astral-Glass Observatory Dome (dy = 12..16, dx = -3..+3, dz = -3..+3)
        // Rim collar around dy = 12 at |dx|==4 or |dz|==4 (uncovered stone parapet, 0 outdoor lanterns!)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (Math.abs(dx) == 4 || Math.abs(dz) == 4) {
                    setIfInChunk(level, writeBox, dx, 12, dz, impactite.defaultBlockState());
                }
            }
        }
        for (int dy = 12; dy <= 14; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (Math.abs(dx) == 3 || Math.abs(dz) == 3) {
                        Block g = (Math.abs(dx) == 3 && Math.abs(dz) == 3) ? pineLog : astralGlass;
                        BlockState gs = (g == pineLog) ? axisLog(pineLog, Direction.Axis.Y) : g.defaultBlockState();
                        setIfInChunk(level, writeBox, dx, dy, dz, gs);
                    }
                }
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockState domeRoof = (dx == 0 && dz == 0) ? chiseledMarble.defaultBlockState()
                        : ((Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? taigaGlass.defaultBlockState() : astralGlass.defaultBlockState());
                setIfInChunk(level, writeBox, dx, 15, dz, domeRoof);
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setIfInChunk(level, writeBox, dx, 16, dz, taigaGlass.defaultBlockState());
            }
        }

        // 6. Interior Ladder Shaft (dx = 0, dz = 3, attached to dz = 4 solid north wall -> facing SOUTH)
        BlockState ladder = Blocks.LADDER.defaultBlockState();
        if (ladder.hasProperty(LadderBlock.FACING)) {
            ladder = ladder.setValue(LadderBlock.FACING, Direction.NORTH);
        }
        ladder = nonWaterlogged(ladder);
        for (int dy = 2; dy <= 11; dy++) {
            setIfInChunk(level, writeBox, 0, dy, 3, ladder);
        }

        // 7. Strictly Indoor Lanterns & Furnishings (0 outdoor lanterns!)
        setIfInChunk(level, writeBox, 0, 5, 0, configureLantern(silverLantern, true));
        setIfInChunk(level, writeBox, 0, 10, 0, configureLantern(silverLantern, true));
        setIfInChunk(level, writeBox, 0, 14, 0, configureLantern(orreryLantern, true));

        setIfInChunk(level, writeBox, 2, 2, 2, configureBarrel(pineBarrel, Direction.UP));
        setIfInChunk(level, writeBox, 2, 3, 2, pottedFern.defaultBlockState());
        setIfInChunk(level, writeBox, -2, 7, -2, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 2, 7, 2, Blocks.LECTERN.defaultBlockState());
        setIfInChunk(level, writeBox, -2, 12, 2, pottedLupine.defaultBlockState());

        placeLootChest(level, writeBox, random, pineChest, getGroundChartChestPos(), Direction.SOUTH);
        placeLootChest(level, writeBox, random, pineChest, getDomeTransitChestPos(), Direction.SOUTH);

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
