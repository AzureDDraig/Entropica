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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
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
 * Programmatic 3D generator for Biome #37 ({@code 4.37 Mossy Meadow}) Landmark C:
 * {@code Vitae Meadow Spring Well} ({@code 15 x 15} footprint: {@code dx = -7..+7, dy = -6..+9, dz = -7..+7}).
 *
 * <ul>
 *   <li>Symmetrical {@code 15x15} orthogonal {@code Materia-Echo} log/plank &amp; {@code Calcite} /
 *       {@code Overgrown Stone} gazebo with a full moss-blanketed hipped roof ({@code Vitae Moss} &amp;
 *       {@code materia_echo_slab} eaves covering {@code dx = -5..+5, dz = -5..+5}).</li>
 *   <li>{@code 100%} connected {@code materia_echo_fence} balustrades between the corner &amp; gate pillars,
 *       and indoor ceiling lanterns hung strictly underneath the solid roof canopy ({@code 0} outdoor lanterns!).</li>
 *   <li>Central {@code 3x3} clear {@link Blocks#WATER} artesian spring well ({@code vitae_spring_stone} floor)
 *       flanked by {@code Vitae Orchid} &amp; {@code Auroral Buttercup} planter boxes.</li>
 *   <li>Enclosed dry under-gazebo spring vault ({@code dy = -5..-1} accessed by corner trapdoor + ladder)
 *       housing {@code 2} {@code materia_echo_chest}s ({@code entropica:chests/vitae_meadow_spring_well}).</li>
 * </ul>
 */
public class VitaeMeadowSpringWellPiece extends StructurePiece {

    public static final String PIECE_ID = "vitae_meadow_spring_well_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = VitaeMeadowSpringWellPiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/vitae_meadow_spring_well")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public VitaeMeadowSpringWellPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 8, baseY - 7, originZ - 8,
                originX + 8, baseY + 10, originZ + 8
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public VitaeMeadowSpringWellPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 8);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 7);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 8);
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

    public BlockPos getNorthSpringVaultChestPos() {
        return new BlockPos(this.originX - 4, this.baseY - 5, this.originZ - 2);
    }

    public BlockPos getSouthSpringVaultChestPos() {
        return new BlockPos(this.originX - 4, this.baseY - 5, this.originZ + 2);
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
        Block vitaeSpringStone = resolveBlock("vitae_spring_stone", Blocks.CALCITE);

        Block echoLog = resolveBlock("materia_echo_log", Blocks.OAK_LOG);
        Block strippedEchoLog = resolveBlock("stripped_materia_echo_log", Blocks.STRIPPED_OAK_LOG);
        Block echoPlanks = resolveBlock("materia_echo_planks", Blocks.OAK_PLANKS);
        Block echoStairs = resolveBlock("materia_echo_stairs", Blocks.OAK_STAIRS);
        Block echoSlab = resolveBlock("materia_echo_slab", Blocks.OAK_SLAB);
        Block echoFence = resolveBlock("materia_echo_fence", Blocks.OAK_FENCE);
        Block echoTrapdoor = resolveBlock("materia_echo_trapdoor", Blocks.OAK_TRAPDOOR);
        Block echoBarrel = resolveBlock("materia_echo_barrel", Blocks.BARREL);
        Block echoChest = resolveBlock("materia_echo_chest", Blocks.CHEST);

        Block vitaeOrchid = resolveBlock("vitae_orchid", Blocks.DANDELION);
        Block auroralButtercup = resolveBlock("auroral_buttercup", Blocks.OXEYE_DAISY);
        Block butterBell = resolveBlock("meadow_butter_bell", Blocks.DANDELION);

        Block auroralLantern = resolveBlock("auroral_lantern", Blocks.LANTERN);
        Block sunGlazedLantern = resolveBlock("sun_glazed_lantern", Blocks.LANTERN);

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState overgrown = overgrownStone.defaultBlockState();
        BlockState moss = vitaeMoss.defaultBlockState();
        BlockState planterSoil = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState springStone = vitaeSpringStone.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState mossyBricks = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState logY = axisLog(echoLog, Direction.Axis.Y);
        BlockState stripX = axisLog(strippedEchoLog, Direction.Axis.X);
        BlockState stripZ = axisLog(strippedEchoLog, Direction.Axis.Z);
        BlockState planks = echoPlanks.defaultBlockState();
        BlockState slabBottom = configureSlab(echoSlab, SlabType.BOTTOM);
        BlockState baseFence = nonWaterlogged(echoFence.defaultBlockState());

        // 1. Clear above-ground gazebo & hipped roof volume (dx = -7..+7, dz = -7..+7, dy = 1..9)
        for (int dy = 1; dy <= 9; dy++) {
            for (int dx = -7; dx <= 7; dx++) {
                for (int dz = -7; dz <= 7; dz++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
            }
        }

        // 2. Symmetrical 15x15 Meadow Gazebo Terrace & Deck (dx = -7..+7, dz = -7..+7, dy = 0)
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                BlockState floor;
                if (cheb <= 1) {
                    // Artesian spring well floor of Vitae Spring Stone
                    floor = springStone;
                } else if (cheb == 7) {
                    if (Math.abs(dx) <= 1 || Math.abs(dz) <= 1) {
                        floor = calcite;
                    } else {
                        floor = ((dx + dz) & 1) == 0 ? overgrown : moss;
                    }
                } else if (cheb == 6) {
                    if (Math.abs(dx) <= 1 || Math.abs(dz) <= 1) {
                        floor = calcite;
                    } else if ((Math.abs(dx) == 6 && Math.abs(dz) == 2) || (Math.abs(dz) == 6 && Math.abs(dx) == 2)) {
                        floor = planterSoil;
                    } else {
                        floor = overgrown;
                    }
                } else if (cheb == 5) {
                    floor = (Math.abs(dx) <= 1 || Math.abs(dz) <= 1) ? calcite : overgrown;
                } else if (Math.abs(dx) <= 1 || Math.abs(dz) <= 1) {
                    floor = calcite;
                } else {
                    floor = planks;
                }
                setIfInChunk(level, writeBox, dx, 0, dz, floor);
                fillDownwardSupport(level, writeBox, dx, -1, dz, overgrown);
            }
        }
        // Outer terrace planter blossoms flanking the 4 cardinal gazebo walkways
        setIfInChunk(level, writeBox, -6, 1, -2, vitaeOrchid.defaultBlockState());
        setIfInChunk(level, writeBox, 6, 1, -2, auroralButtercup.defaultBlockState());
        setIfInChunk(level, writeBox, -6, 1, 2, auroralButtercup.defaultBlockState());
        setIfInChunk(level, writeBox, 6, 1, 2, vitaeOrchid.defaultBlockState());
        setIfInChunk(level, writeBox, -2, 1, -6, auroralButtercup.defaultBlockState());
        setIfInChunk(level, writeBox, 2, 1, -6, vitaeOrchid.defaultBlockState());
        setIfInChunk(level, writeBox, -2, 1, 6, vitaeOrchid.defaultBlockState());
        setIfInChunk(level, writeBox, 2, 1, 6, auroralButtercup.defaultBlockState());

        // 3. Central 3x3 Clear Water Artesian Spring Well (-1..+1, dy = 1) + Planter Curb (-2..+2, dy = 1..2)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 2) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        // 4 Corner Planter Boxes flanking the artesian spring well
                        setIfInChunk(level, writeBox, dx, 1, dz, planterSoil);
                        Block flower = ((dx * dz) > 0) ? vitaeOrchid : auroralButtercup;
                        setIfInChunk(level, writeBox, dx, 2, dz, flower.defaultBlockState());
                    } else {
                        setIfInChunk(level, writeBox, dx, 1, dz, calcite);
                    }
                } else {
                    setIfInChunk(level, writeBox, dx, 1, dz, water);
                }
            }
        }

        // 4. Orthogonal Gazebo Pillars (dy = 1..4) & 100% Connected Materia-Echo Fence Balustrades (dy = 1)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                boolean edgeX = (Math.abs(dx) == 5);
                boolean edgeZ = (Math.abs(dz) == 5);
                if (!edgeX && !edgeZ) {
                    continue;
                }
                boolean isCorner = edgeX && edgeZ;
                boolean isGatePier = (edgeZ && Math.abs(dx) == 2) || (edgeX && Math.abs(dz) == 2);
                if (isCorner || isGatePier) {
                    for (int dy = 1; dy <= 4; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, logY);
                    }
                } else {
                    // Ring beam at dy = 4
                    setIfInChunk(level, writeBox, dx, 4, dz, edgeZ ? stripX : stripZ);

                    // Connected pairs of Materia-Echo Fences between gate piers (2) and corner pillars (5)
                    int span = edgeZ ? Math.abs(dx) : Math.abs(dz);
                    if (span == 3 || span == 4) {
                        setIfInChunk(level, writeBox, dx, 1, dz, baseFence);
                    }
                }
            }
        }

        // 5. Full Moss-Blanketed Hipped Roof (Vitae Moss & Materia-Echo Slab eaves covering dx = -5..+5, dz = -5..+5)
        // Eave drip skirt at dy = 5 across -6..+6 + full watertight ceiling deck across -5..+5
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 6) {
                    setIfInChunk(level, writeBox, dx, 5, dz, slabBottom);
                } else if (cheb == 5) {
                    if (Math.abs(dx) == 5 && Math.abs(dz) == 5) {
                        setIfInChunk(level, writeBox, dx, 5, dz, planks);
                    } else if (dz == -5) {
                        setIfInChunk(level, writeBox, dx, 5, dz, configureStair(echoStairs, Direction.SOUTH, Half.BOTTOM));
                    } else if (dz == 5) {
                        setIfInChunk(level, writeBox, dx, 5, dz, configureStair(echoStairs, Direction.NORTH, Half.BOTTOM));
                    } else if (dx == -5) {
                        setIfInChunk(level, writeBox, dx, 5, dz, configureStair(echoStairs, Direction.EAST, Half.BOTTOM));
                    } else {
                        setIfInChunk(level, writeBox, dx, 5, dz, configureStair(echoStairs, Direction.WEST, Half.BOTTOM));
                    }
                } else if (dx == 0 || dz == 0) {
                    setIfInChunk(level, writeBox, dx, 5, dz, dz == 0 ? stripX : stripZ);
                } else {
                    setIfInChunk(level, writeBox, dx, 5, dz, planks);
                }
            }
        }
        // Hipped Vitae Moss blanket tier 1 at dy = 6 (-4..+4) & tier 2 at dy = 7 (-2..+2) + finial at dy = 8
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                setIfInChunk(level, writeBox, dx, 6, dz, moss);
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                setIfInChunk(level, writeBox, dx, 7, dz, moss);
            }
        }
        setIfInChunk(level, writeBox, 0, 8, 0, moss);
        setIfInChunk(level, writeBox, -1, 8, 0, butterBell.defaultBlockState());
        setIfInChunk(level, writeBox, 1, 8, 0, butterBell.defaultBlockState());
        setIfInChunk(level, writeBox, 0, 8, -1, auroralButtercup.defaultBlockState());
        setIfInChunk(level, writeBox, 0, 8, 1, auroralButtercup.defaultBlockState());

        // 6. Strictly Indoor Gazebo Ceiling Lanterns (hung at dy = 4 directly beneath solid dy = 5..6 roof — 0 outdoor!)
        setIfInChunk(level, writeBox, -3, 4, -3, configureLantern(auroralLantern, true));
        setIfInChunk(level, writeBox, 3, 4, -3, configureLantern(sunGlazedLantern, true));
        setIfInChunk(level, writeBox, -3, 4, 3, configureLantern(sunGlazedLantern, true));
        setIfInChunk(level, writeBox, 3, 4, 3, configureLantern(auroralLantern, true));

        // 7. Enclosed Dry Under-Gazebo Spring Vault (dx = -5..+5, dz = -5..+5, dy = -6..-1) + SE Corner Trapdoor & Ladder
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                fillDownwardSupport(level, writeBox, dx, -7, dz, overgrown);

                boolean wall = (Math.abs(dx) == 5 || Math.abs(dz) == 5);
                // Dry vault floor at dy = -6
                BlockState vaultFloor;
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    vaultFloor = springStone;
                } else if (dx == 0 || dz == 0) {
                    vaultFloor = calcite;
                } else {
                    vaultFloor = ((dx + dz) & 1) == 0 ? mossyBricks : overgrown;
                }
                setIfInChunk(level, writeBox, dx, -6, dz, vaultFloor);

                // Solid watertight under-well ceiling at dy = -1 (except SE corner ladder shaft at dx = 4, dz = 4)
                if (!(dx == 4 && dz == 4)) {
                    BlockState vaultCeiling = (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) ? calcite : mossyBricks;
                    setIfInChunk(level, writeBox, dx, -1, dz, vaultCeiling);
                }

                // Vault perimeter walls & dry carved interior (dy = -5..-2)
                for (int dy = -5; dy <= -2; dy++) {
                    if (wall) {
                        BlockState wallBlk = (Math.abs(dx) == 5 && Math.abs(dz) == 5) ? logY : mossyBricks;
                        setIfInChunk(level, writeBox, dx, dy, dz, wallBlk);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // SE Corner Vault Access Trapdoor (dx = 4, dy = 0, dz = 4) + Ladder Shaft (dy = -5..-1, backed by East wall dx = 5)
        setIfInChunk(level, writeBox, 4, 0, 4, configureTrapdoor(echoTrapdoor, Direction.WEST, Half.TOP, false));
        BlockState ladderWest = nonWaterlogged(Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST));
        for (int dy = -5; dy <= -1; dy++) {
            setIfInChunk(level, writeBox, 4, dy, 4, ladderWest);
        }

        // Indoor spring-vault lanterns (strictly beneath solid dy = -1..0 vault ceiling & gazebo floor)
        setIfInChunk(level, writeBox, -2, -2, 0, configureLantern(auroralLantern, true));
        setIfInChunk(level, writeBox, 2, -2, 0, configureLantern(sunGlazedLantern, true));

        // Vault Furnishings & Exact 2 Materia-Echo Loot Chests
        setIfInChunk(level, writeBox, -4, -5, 0, configureBarrel(echoBarrel, Direction.EAST));
        setIfInChunk(level, writeBox, 0, -5, -4, calcite);
        setIfInChunk(level, writeBox, 0, -4, -4, Blocks.BREWING_STAND.defaultBlockState());
        setIfInChunk(level, writeBox, 2, -5, -4, Blocks.CRAFTING_TABLE.defaultBlockState());

        placeLootChest(level, writeBox, random, echoChest, getNorthSpringVaultChestPos(), Direction.EAST);
        placeLootChest(level, writeBox, random, echoChest, getSouthSpringVaultChestPos(), Direction.EAST);

        // 8. Explicitly connect all gazebo balustrades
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
        for (int dy = startDy; dy >= -7; dy--) {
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
