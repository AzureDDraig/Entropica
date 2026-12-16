package ddraig.net.entropica.worldgen.structure.biome37;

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
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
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
 * Programmatic 3D generator for Biome #37 ({@code 4.37 Mossy Meadow}) Landmark B:
 * {@code Mossy Meadow Shepherd Cote}.
 *
 * <ul>
 *   <li>Pastoral {@code Overgrown Stone}, {@code Calcite}, &amp; {@code Materia-Echo} cottage
 *       ({@code dx = -6..+4, dz = -5..+5}) with a thick stepped living turf roof of {@code Vitae Moss}
 *       topped with {@code meadow_butter_bell} &amp; {@code auroral_buttercup}.</li>
 *   <li>Attached {@code 100%} connected rectangular {@code materia_echo_fence} sheep paddock
 *       ({@code dx = -6..+4, dz = 6..10}) anchored directly into the cottage's South stone/timber wall
 *       at {@code dz = 5}.</li>
 *   <li>Roofed side wooden apiary overhang ({@code dx = 5..8, dz = -3..+2}) sheltering {@code 2}
 *       {@link Blocks#BEEHIVE} blocks ({@code 0} outdoor lanterns!).</li>
 *   <li>Warm indoor lanterns strictly inside the roofed cottage + {@code 2} {@code materia_echo_chest}s
 *       ({@code entropica:chests/mossy_meadow_shepherd_cote}).</li>
 * </ul>
 */
public class MossyMeadowShepherdCotePiece extends StructurePiece {

    public static final String PIECE_ID = "mossy_meadow_shepherd_cote_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = MossyMeadowShepherdCotePiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/mossy_meadow_shepherd_cote")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public MossyMeadowShepherdCotePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 8, baseY - 6, originZ - 7,
                originX + 10, baseY + 10, originZ + 12
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public MossyMeadowShepherdCotePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 8);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 6);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 7);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, PIECE_ID))
                .orElse(FALLBACK_PIECE_TYPE);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestShepherdChestPos() {
        return new BlockPos(this.originX - 5, this.baseY + 1, this.originZ);
    }

    public BlockPos getEastApiarySupplyChestPos() {
        return new BlockPos(this.originX + 3, this.baseY + 1, this.originZ + 2);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        Block overgrownStone = resolveBlock("overgrown_stone", Blocks.MOSS_BLOCK);
        Block vitaeMoss = resolveBlock("vitae_moss", Blocks.MOSS_BLOCK);

        Block echoLog = resolveBlock("materia_echo_log", Blocks.OAK_LOG);
        Block strippedEchoLog = resolveBlock("stripped_materia_echo_log", Blocks.STRIPPED_OAK_LOG);
        Block echoPlanks = resolveBlock("materia_echo_planks", Blocks.OAK_PLANKS);
        Block echoStairs = resolveBlock("materia_echo_stairs", Blocks.OAK_STAIRS);
        Block echoSlab = resolveBlock("materia_echo_slab", Blocks.OAK_SLAB);
        Block echoFence = resolveBlock("materia_echo_fence", Blocks.OAK_FENCE);
        Block echoDoor = resolveBlock("materia_echo_door", Blocks.OAK_DOOR);
        Block echoBarrel = resolveBlock("materia_echo_barrel", Blocks.BARREL);
        Block echoChest = resolveBlock("materia_echo_chest", Blocks.CHEST);

        Block vitaePane = resolveBlock("vitae_glass_pane", Blocks.LIME_STAINED_GLASS_PANE);
        Block butterBell = resolveBlock("meadow_butter_bell", Blocks.DANDELION);
        Block auroralButtercup = resolveBlock("auroral_buttercup", Blocks.OXEYE_DAISY);
        Block sunDewClover = resolveBlock("sun_dew_clover", Blocks.SHORT_GRASS);
        Block pottedButtercup = resolveBlock("potted_auroral_buttercup", Blocks.POTTED_OXEYE_DAISY);
        Block pottedOrchid = resolveBlock("potted_vitae_orchid", Blocks.POTTED_DANDELION);

        Block auroralLantern = resolveBlock("auroral_lantern", Blocks.LANTERN);
        Block sunGlazedLantern = resolveBlock("sun_glazed_lantern", Blocks.LANTERN);

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState overgrown = overgrownStone.defaultBlockState();
        BlockState moss = vitaeMoss.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState logY = axisLog(echoLog, Direction.Axis.Y);
        BlockState stripX = axisLog(strippedEchoLog, Direction.Axis.X);
        BlockState stripZ = axisLog(strippedEchoLog, Direction.Axis.Z);
        BlockState planks = echoPlanks.defaultBlockState();
        BlockState slabBottom = configureSlab(echoSlab, SlabType.BOTTOM);
        BlockState baseFence = nonWaterlogged(echoFence.defaultBlockState());

        // 1. Clear cottage, paddock, and apiary air volume (dx = -7..+9, dz = -6..+11, dy = 1..9)
        for (int dy = 1; dy <= 9; dy++) {
            for (int dx = -7; dx <= 9; dx++) {
                for (int dz = -6; dz <= 11; dz++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
            }
        }

        // 2. Cottage Foundation & Floor (dx = -6..+4, dz = -5..+5, dy = 0) + North doorstep
        for (int dx = -6; dx <= 4; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                boolean wallRing = (dx == -6 || dx == 4 || dz == -5 || dz == 5);
                BlockState floor;
                if (wallRing) {
                    floor = ((dx + dz) & 1) == 0 ? overgrown : mossyCobble;
                } else if (dx >= -2 && dx <= 0 && dz >= -1 && dz <= 1) {
                    floor = calcite;
                } else {
                    floor = planks;
                }
                setIfInChunk(level, writeBox, dx, 0, dz, floor);
                fillDownwardSupport(level, writeBox, dx, -1, dz, overgrown);
            }
        }
        // North entry step at dx = -2..0, dz = -6
        for (int dx = -2; dx <= 0; dx++) {
            setIfInChunk(level, writeBox, dx, -1, -6, overgrown);
            setIfInChunk(level, writeBox, dx, 0, -6, dx == -1 ? slabBottom : overgrown);
            fillDownwardSupport(level, writeBox, dx, -2, -6, overgrown);
        }

        // 3. Sheep Paddock Pasture Ground (dx = -6..+4, dz = 6..10, dy = 0) + Paddock Hay & Trough
        for (int dx = -6; dx <= 4; dx++) {
            for (int dz = 6; dz <= 10; dz++) {
                boolean rim = (dx == -6 || dx == 4 || dz == 10);
                BlockState turf = rim
                        ? (((dx + dz) & 1) == 0 ? overgrown : moss)
                        : (((dx * 3 + dz) % 4 == 0) ? overgrown : moss);
                setIfInChunk(level, writeBox, dx, 0, dz, turf);
                fillDownwardSupport(level, writeBox, dx, -1, dz, overgrown);
            }
        }
        // Attached 100% Connected Rectangular Materia-Echo Fence Sheep Paddock (dx = -6..+4, dz = 6..10, dy = 1)
        // Anchored directly at (-6, 1, 6) and (4, 1, 6) into cottage South corner logs (-6, 1, 5) and (4, 1, 5)
        for (int dz = 6; dz <= 10; dz++) {
            setIfInChunk(level, writeBox, -6, 1, dz, baseFence);
            setIfInChunk(level, writeBox, 4, 1, dz, baseFence);
        }
        for (int dx = -5; dx <= 3; dx++) {
            setIfInChunk(level, writeBox, dx, 1, 10, baseFence);
        }
        // Paddock water trough, hay bales & meadow grazing tufts
        BlockState fullWaterCauldron = Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
        setIfInChunk(level, writeBox, -4, 1, 8, fullWaterCauldron);
        setIfInChunk(level, writeBox, -3, 1, 8, fullWaterCauldron);
        BlockState hayY = axisLog(Blocks.HAY_BLOCK, Direction.Axis.Y);
        setIfInChunk(level, writeBox, -5, 1, 9, hayY);
        setIfInChunk(level, writeBox, -4, 1, 9, hayY);
        setIfInChunk(level, writeBox, -5, 2, 9, hayY);
        setIfInChunk(level, writeBox, 2, 1, 7, sunDewClover.defaultBlockState());
        setIfInChunk(level, writeBox, 1, 1, 8, butterBell.defaultBlockState());

        // 4. Cottage Walls (dx = -6..+4, dz = -5..+5, dy = 1..4)
        for (int dy = 1; dy <= 4; dy++) {
            for (int dx = -6; dx <= 4; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    boolean edgeX = (dx == -6 || dx == 4);
                    boolean edgeZ = (dz == -5 || dz == 5);
                    if (!edgeX && !edgeZ) {
                        continue;
                    }
                    boolean isCorner = edgeX && edgeZ;
                    boolean isFramePost = (edgeZ && (dx == -3 || dx == 1))
                            || (edgeX && (dz == -3 || dz == 2));
                    if (isCorner || isFramePost) {
                        setIfInChunk(level, writeBox, dx, dy, dz, logY);
                    } else if (dy == 4) {
                        setIfInChunk(level, writeBox, dx, dy, dz, edgeZ ? stripX : stripZ);
                    } else if (edgeZ && dx == -1 && (dy == 1 || dy == 2)) {
                        // North front door & South paddock door placed below
                    } else if ((dy == 2 || dy == 3) && edgeZ && (dx == -4 || dx == 2)) {
                        setIfInChunk(level, writeBox, dx, dy, dz, configurePane(vitaePane, Direction.Axis.X));
                    } else if ((dy == 2 || dy == 3) && dx == -6 && (dz == -1 || dz == 0)) {
                        setIfInChunk(level, writeBox, dx, dy, dz, configurePane(vitaePane, Direction.Axis.Z));
                    } else if ((dy == 2 || dy == 3) && dx == 4 && (dz == -1 || dz == 0)) {
                        setIfInChunk(level, writeBox, dx, dy, dz, configurePane(vitaePane, Direction.Axis.Z));
                    } else if (dy == 1) {
                        setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dz) & 1) == 0 ? overgrown : calcite);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dy + dz) % 2 == 0) ? calcite : planks);
                    }
                }
            }
        }
        placeDoor(level, writeBox, echoDoor, -1, 1, -5, Direction.SOUTH);
        placeDoor(level, writeBox, echoDoor, -1, 1, 5, Direction.NORTH);

        // 5. Thick Stepped Living Turf Roof of Vitae Moss & Wildflowers (dx = -7..+5, dz = -6..+6, dy = 5..8)
        for (int dx = -7; dx <= 5; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                boolean outerEave = (dx == -7 || dx == 5 || dz == -6 || dz == 6);
                if (outerEave) {
                    if ((dx == -7 || dx == 5) && (dz == -6 || dz == 6)) {
                        setIfInChunk(level, writeBox, dx, 5, dz, slabBottom);
                    } else if (dz == -6) {
                        setIfInChunk(level, writeBox, dx, 5, dz, configureStair(echoStairs, Direction.SOUTH, Half.BOTTOM));
                    } else if (dz == 6) {
                        setIfInChunk(level, writeBox, dx, 5, dz, configureStair(echoStairs, Direction.NORTH, Half.BOTTOM));
                    } else if (dx == -7) {
                        setIfInChunk(level, writeBox, dx, 5, dz, configureStair(echoStairs, Direction.EAST, Half.BOTTOM));
                    } else {
                        setIfInChunk(level, writeBox, dx, 5, dz, configureStair(echoStairs, Direction.WEST, Half.BOTTOM));
                    }
                } else {
                    // Solid watertight cottage ceiling deck at dy = 5 across dx = -6..+4, dz = -5..+5
                    boolean wallTop = (dx == -6 || dx == 4 || dz == -5 || dz == 5);
                    setIfInChunk(level, writeBox, dx, 5, dz, wallTop ? overgrown : planks);
                }
            }
        }
        // Living Vitae Moss turf mantle tier 1 at dy = 6 (dx = -6..+4, dz = -5..+5)
        for (int dx = -6; dx <= 4; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                boolean cornerCurb = (dx == -6 || dx == 4) && (dz == -5 || dz == 5);
                setIfInChunk(level, writeBox, dx, 6, dz, cornerCurb ? overgrown : moss);
            }
        }
        // Living Vitae Moss turf ridge tier 2 at dy = 7 (dx = -4..+2, dz = -3..+3) + wildflower blooms
        for (int dx = -4; dx <= 2; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                setIfInChunk(level, writeBox, dx, 7, dz, moss);
            }
        }
        setIfInChunk(level, writeBox, -5, 7, -3, butterBell.defaultBlockState());
        setIfInChunk(level, writeBox, 3, 7, 2, auroralButtercup.defaultBlockState());
        setIfInChunk(level, writeBox, -2, 8, -1, butterBell.defaultBlockState());
        setIfInChunk(level, writeBox, 0, 8, 1, auroralButtercup.defaultBlockState());
        setIfInChunk(level, writeBox, -3, 8, 2, sunDewClover.defaultBlockState());
        setIfInChunk(level, writeBox, 1, 8, -2, butterBell.defaultBlockState());

        // 6. Roofed Side Wooden Apiary Overhang (dx = 5..8, dz = -3..+2) sheltering 2 Beehives (0 outdoor lanterns!)
        for (int dx = 5; dx <= 8; dx++) {
            for (int dz = -3; dz <= 2; dz++) {
                BlockState apiaryFloor = (dx == 8 || dz == -3 || dz == 2) ? overgrown : planks;
                setIfInChunk(level, writeBox, dx, 0, dz, apiaryFloor);
                fillDownwardSupport(level, writeBox, dx, -1, dz, overgrown);
            }
        }
        // East corner timber posts (dx = 8, dz = -3 and dz = 2) + connected side fence rails (dx = 5..7)
        for (int dy = 1; dy <= 3; dy++) {
            setIfInChunk(level, writeBox, 8, dy, -3, logY);
            setIfInChunk(level, writeBox, 8, dy, 2, logY);
        }
        // Solid stone anchor blocks on cottage East wall at (4, 1, -3) and (4, 1, 2) are already logY!
        for (int dx = 5; dx <= 7; dx++) {
            setIfInChunk(level, writeBox, dx, 1, -3, baseFence);
            setIfInChunk(level, writeBox, dx, 1, 2, baseFence);
        }
        // Sloped Apiary Overhang Roof (dx = 5..8, dz = -3..+2, dy = 4)
        for (int dz = -3; dz <= 2; dz++) {
            setIfInChunk(level, writeBox, 5, 4, dz, planks);
            setIfInChunk(level, writeBox, 6, 4, dz, configureStair(echoStairs, Direction.WEST, Half.BOTTOM));
            setIfInChunk(level, writeBox, 7, 4, dz, slabBottom);
            setIfInChunk(level, writeBox, 8, 4, dz, slabBottom);
            setIfInChunk(level, writeBox, 5, 5, dz, moss);
        }
        // 2 Sheltered Beehives facing East toward meadow wildflowers
        BlockState beehiveEast = Blocks.BEEHIVE.defaultBlockState().setValue(BeehiveBlock.FACING, Direction.EAST);
        setIfInChunk(level, writeBox, 5, 1, -2, stripY(strippedEchoLog));
        setIfInChunk(level, writeBox, 5, 2, -2, beehiveEast);
        setIfInChunk(level, writeBox, 5, 1, 1, stripY(strippedEchoLog));
        setIfInChunk(level, writeBox, 5, 2, 1, beehiveEast);
        setIfInChunk(level, writeBox, 7, 1, -2, moss);
        setIfInChunk(level, writeBox, 7, 2, -2, butterBell.defaultBlockState());
        setIfInChunk(level, writeBox, 7, 1, 1, moss);
        setIfInChunk(level, writeBox, 7, 2, 1, auroralButtercup.defaultBlockState());

        // 7. Strictly Indoor Cottage Lanterns (4 hanging lanterns under solid dy = 5..7 cottage roof — 0 outdoor!)
        setIfInChunk(level, writeBox, -3, 4, -2, configureLantern(sunGlazedLantern, true));
        setIfInChunk(level, writeBox, 1, 4, -2, configureLantern(auroralLantern, true));
        setIfInChunk(level, writeBox, -3, 4, 2, configureLantern(auroralLantern, true));
        setIfInChunk(level, writeBox, 1, 4, 2, configureLantern(sunGlazedLantern, true));

        // 8. Indoor Shepherd Furnishings & Exact 2 Materia-Echo Loot Chests
        setIfInChunk(level, writeBox, -5, 1, -4, Blocks.LOOM.defaultBlockState());
        setIfInChunk(level, writeBox, -5, 1, 4, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 3, 1, -4, configureBarrel(echoBarrel, Direction.UP));
        setIfInChunk(level, writeBox, 3, 2, -4, pottedButtercup.defaultBlockState());
        setIfInChunk(level, writeBox, 3, 1, 4, configureBarrel(echoBarrel, Direction.UP));
        setIfInChunk(level, writeBox, 3, 2, 4, pottedOrchid.defaultBlockState());

        placeLootChest(level, writeBox, random, echoChest, getWestShepherdChestPos(), Direction.EAST);
        placeLootChest(level, writeBox, random, echoChest, getEastApiarySupplyChestPos(), Direction.WEST);

        // 9. Explicitly connect all paddock & apiary fences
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

    private static BlockState stripY(Block block) {
        return axisLog(block, Direction.Axis.Y);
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
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
