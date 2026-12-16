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
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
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
 * Programmatic 3D generator for Biome #37 ({@code 4.37 Mossy Meadow}) Landmark D:
 * {@code Mossy Standing Stone Ring}.
 *
 * <ul>
 *   <li>Eight tall weathered standing monoliths ({@code Overgrown Stone}, {@code Calcite}, {@code Tuff},
 *       &amp; {@code Mossy Cobblestone} capped in {@code Vitae Moss} — strictly {@code 0} outdoor lanterns!)
 *       encircling a ground-flush {@code 5x5} {@code vitae_glass} skylight roof ({@code dy = 0}).</li>
 *   <li>Dry underground herbalist root-cellar ({@code dx = -6..+6, dy = -6..-1, dz = -6..+6}) accessed via
 *       a covered South stair vestibule hood ({@code dx = -2..+2, dz = 6..10}).</li>
 *   <li>{@code 100%} connected {@code materia_echo_fence} skylight &amp; cellar herb-rack trim, indoor lanterns
 *       strictly beneath the solid cellar ceiling, and {@code 2} {@code materia_echo_chest}s
 *       ({@code entropica:chests/mossy_standing_stone_ring}).</li>
 * </ul>
 */
public class MossyStandingStoneRingPiece extends StructurePiece {

    public static final String PIECE_ID = "mossy_standing_stone_ring_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = MossyStandingStoneRingPiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/mossy_standing_stone_ring")
    );

    /** Eight symmetrical standing stone centers around the 5x5 skylight & South vestibule. */
    private static final int[][] MONOLITH_CENTERS = {
            {-3, -8, 6},
            { 3, -8, 5},
            { 8, -3, 6},
            { 8,  3, 5},
            { 4,  8, 6},
            {-4,  8, 6},
            {-8,  3, 5},
            {-8, -3, 6}
    };

    private final int originX;
    private final int baseY;
    private final int originZ;

    public MossyStandingStoneRingPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 10, baseY - 8, originZ - 10,
                originX + 10, baseY + 9, originZ + 12
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public MossyStandingStoneRingPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 10);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 10);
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

    public BlockPos getWestCellarChestPos() {
        return new BlockPos(this.originX - 5, this.baseY - 5, this.originZ + 2);
    }

    public BlockPos getEastCellarChestPos() {
        return new BlockPos(this.originX + 5, this.baseY - 5, this.originZ + 2);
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
        Block vitaeGlass = resolveVitaeGlass();

        Block echoLog = resolveBlock("materia_echo_log", Blocks.OAK_LOG);
        Block strippedEchoLog = resolveBlock("stripped_materia_echo_log", Blocks.STRIPPED_OAK_LOG);
        Block echoPlanks = resolveBlock("materia_echo_planks", Blocks.OAK_PLANKS);
        Block echoSlab = resolveBlock("materia_echo_slab", Blocks.OAK_SLAB);
        Block echoFence = resolveBlock("materia_echo_fence", Blocks.OAK_FENCE);
        Block echoBarrel = resolveBlock("materia_echo_barrel", Blocks.BARREL);
        Block echoChest = resolveBlock("materia_echo_chest", Blocks.CHEST);

        Block butterBell = resolveBlock("meadow_butter_bell", Blocks.DANDELION);
        Block sunDewClover = resolveBlock("sun_dew_clover", Blocks.SHORT_GRASS);
        Block pottedOrchid = resolveBlock("potted_vitae_orchid", Blocks.POTTED_OXEYE_DAISY);
        Block pottedButtercup = resolveBlock("potted_auroral_buttercup", Blocks.POTTED_DANDELION);

        Block auroralLantern = resolveBlock("auroral_lantern", Blocks.LANTERN);
        Block sunGlazedLantern = resolveBlock("sun_glazed_lantern", Blocks.LANTERN);

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState overgrown = overgrownStone.defaultBlockState();
        BlockState moss = vitaeMoss.defaultBlockState();
        BlockState springStone = vitaeSpringStone.defaultBlockState();
        BlockState skylightGlass = nonWaterlogged(vitaeGlass.defaultBlockState());
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState mossyBricks = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState logY = axisLog(echoLog, Direction.Axis.Y);
        BlockState stripX = axisLog(strippedEchoLog, Direction.Axis.X);
        BlockState planks = echoPlanks.defaultBlockState();
        BlockState slabBottom = configureSlab(echoSlab, SlabType.BOTTOM);
        BlockState baseFence = nonWaterlogged(echoFence.defaultBlockState());

        // 1. Clear above-ground standing stone ring & vestibule volume (dx = -9..+9, dz = -9..+11, dy = 1..8)
        for (int dy = 1; dy <= 8; dy++) {
            for (int dx = -9; dx <= 9; dx++) {
                for (int dz = -9; dz <= 11; dz++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
            }
        }

        // 2. Meadow Mound Terrace (dx = -9..+9, dz = -9..+10, dy = 0) + Ground-Flush 5x5 Vitae Glass Skylight (-2..+2)
        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 10; dz++) {
                int distSq = dx * dx + dz * dz;
                boolean inVestibuleApron = (Math.abs(dx) <= 3 && dz >= 6 && dz <= 10);
                if (distSq > 88 && !inVestibuleApron) {
                    continue;
                }
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                BlockState ground;
                if (cheb <= 2) {
                    ground = skylightGlass;
                } else if (cheb == 3) {
                    ground = ((dx + dz) & 1) == 0 ? calcite : overgrown;
                } else if (distSq >= 49 && distSq <= 68 && ((dx + dz) & 1) == 0) {
                    ground = calcite;
                } else if ((dx * 3 + dz) % 4 == 0) {
                    ground = mossyCobble;
                } else {
                    ground = ((dx + dz) & 1) == 0 ? moss : overgrown;
                }
                setIfInChunk(level, writeBox, dx, 0, dz, ground);
                fillDownwardSupport(level, writeBox, dx, -1, dz, overgrown);
            }
        }
        // South pathway threshold stone at dz = 11 (dx = -1..+1)
        for (int dx = -1; dx <= 1; dx++) {
            setIfInChunk(level, writeBox, dx, 0, 11, dx == 0 ? calcite : overgrown);
            fillDownwardSupport(level, writeBox, dx, -1, 11, overgrown);
        }

        // 3. Connected Materia-Echo Fence Skylight Guard Trim (dy = 1 along |dx|==3 / dz==-3, anchored to 4 stone bollards)
        setIfInChunk(level, writeBox, -3, 1, -3, overgrown);
        setIfInChunk(level, writeBox, 3, 1, -3, overgrown);
        setIfInChunk(level, writeBox, -3, 1, 3, overgrown);
        setIfInChunk(level, writeBox, 3, 1, 3, overgrown);
        for (int dx = -2; dx <= 2; dx++) {
            setIfInChunk(level, writeBox, dx, 1, -3, baseFence);
        }
        for (int dz : new int[]{-2, -1, 1, 2}) {
            setIfInChunk(level, writeBox, -3, 1, dz, baseFence);
            setIfInChunk(level, writeBox, 3, 1, dz, baseFence);
        }

        // 4. Eight Tall Weathered Standing Monoliths capped in Vitae Moss (strictly 0 outdoor lanterns!)
        for (int i = 0; i < MONOLITH_CENTERS.length; i++) {
            int mx = MONOLITH_CENTERS[i][0];
            int mz = MONOLITH_CENTERS[i][1];
            int topDy = MONOLITH_CENTERS[i][2];
            buildStandingMonolith(level, writeBox, mx, mz, topDy, i, overgrown, calcite, tuff, mossyCobble, moss);
        }

        // 5. Dry Underground Herbalist Root-Cellar (dx = -6..+6, dy = -6..-1, dz = -6..+6)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                setIfInChunk(level, writeBox, dx, -7, dz, overgrown);
                fillDownwardSupport(level, writeBox, dx, -8, dz, overgrown);

                boolean wall = (Math.abs(dx) == 6 || Math.abs(dz) == 6);
                // Cellar floor at dy = -6
                BlockState cellarFloor;
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    cellarFloor = (dx == 0 && dz == 0) ? springStone : calcite;
                } else if (wall) {
                    cellarFloor = mossyBricks;
                } else if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    cellarFloor = mossyBricks;
                } else {
                    cellarFloor = planks;
                }
                setIfInChunk(level, writeBox, dx, -6, dz, cellarFloor);

                // Cellar ceiling at dy = -1: open under 5x5 Vitae Glass skylight (-2..+2), solid masonry/timber elsewhere
                if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
                    setIfInChunk(level, writeBox, dx, -1, dz, air);
                } else {
                    BlockState ceiling = (Math.abs(dx) == 3 || Math.abs(dz) == 3) ? stripX : mossyBricks;
                    setIfInChunk(level, writeBox, dx, -1, dz, ceiling);
                }

                // Cellar walls & carved interior (dy = -5..-2)
                for (int dy = -5; dy <= -2; dy++) {
                    if (wall) {
                        BlockState wallBlk;
                        if (Math.abs(dx) == 6 && Math.abs(dz) == 6) {
                            wallBlk = logY;
                        } else if (Math.abs(dx) == 3 || Math.abs(dz) == 3) {
                            wallBlk = logY;
                        } else if ((dx + dy + dz) % 3 == 0) {
                            wallBlk = tuff;
                        } else {
                            wallBlk = ((dx + dy) & 1) == 0 ? overgrown : mossyCobble;
                        }
                        setIfInChunk(level, writeBox, dx, dy, dz, wallBlk);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Connected Cellar Herb-Drying Fence Racks (dx = +-5, dy = -3, dz = -4..-2) anchored between solid log posts
        for (int sideX : new int[]{-5, 5}) {
            for (int dy = -5; dy <= -2; dy++) {
                setIfInChunk(level, writeBox, sideX, dy, -5, logY);
                setIfInChunk(level, writeBox, sideX, dy, -1, logY);
            }
            for (int dz = -4; dz <= -2; dz++) {
                setIfInChunk(level, writeBox, sideX, -3, dz, baseFence);
            }
        }

        // 6. Covered South Stair Vestibule Hood (dx = -2..+2, dz = 4..10) descending cleanly to dy = -6 floor
        for (int dz = 6; dz <= 10; dz++) {
            int hoodTopY = (dz >= 9) ? 4 : (dz >= 7 ? 3 : 2);
            for (int sideX : new int[]{-2, 2}) {
                for (int dy = -6; dy < hoodTopY; dy++) {
                    BlockState vestWall = (dz == 10 && dy >= 1) ? logY
                            : (((dy + dz) & 1) == 0 ? overgrown : mossyBricks);
                    setIfInChunk(level, writeBox, sideX, dy, dz, vestWall);
                }
                setIfInChunk(level, writeBox, sideX, hoodTopY, dz, slabBottom);
            }
            // Solid vestibule hood roof across dx = -1..+1
            for (int dx = -1; dx <= 1; dx++) {
                setIfInChunk(level, writeBox, dx, hoodTopY, dz, (dz == 10) ? slabBottom : moss);
                if (hoodTopY - 1 >= 1 && dz < 10) {
                    setIfInChunk(level, writeBox, dx, hoodTopY - 1, dz, planks);
                }
            }
        }
        // Carve descending stairwell (dz = 9 down to dz = 4) with >=3 blocks headroom under vestibule hood & cellar ceiling
        BlockState stairDownNorth = configureStair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM);
        for (int step = 0; step < 6; step++) {
            int sz = 9 - step;     // dz = 9, 8, 7, 6, 5, 4
            int sy = -step;        // dy = 0, -1, -2, -3, -4, -5
            int clearTopY = (sz >= 9) ? 3 : (sz >= 7 ? 1 : (sz == 6 ? 0 : -2));
            for (int dx = -1; dx <= 1; dx++) {
                for (int underY = -6; underY < sy; underY++) {
                    setIfInChunk(level, writeBox, dx, underY, sz, mossyBricks);
                }
                setIfInChunk(level, writeBox, dx, sy, sz, stairDownNorth);
                for (int airY = sy + 1; airY <= clearTopY; airY++) {
                    setIfInChunk(level, writeBox, dx, airY, sz, air);
                }
            }
        }

        // 7. Strictly Indoor Root-Cellar Lanterns (hung at dy = -2 beneath solid dy = -1..0 ceiling — 0 outdoor!)
        setIfInChunk(level, writeBox, -4, -2, -4, configureLantern(auroralLantern, true));
        setIfInChunk(level, writeBox, 4, -2, -4, configureLantern(sunGlazedLantern, true));
        setIfInChunk(level, writeBox, -4, -2, 3, configureLantern(sunGlazedLantern, true));
        setIfInChunk(level, writeBox, 4, -2, 3, configureLantern(auroralLantern, true));

        // 8. Herbalist Root-Cellar Furnishings & Exact 2 Materia-Echo Loot Chests
        setIfInChunk(level, writeBox, -5, -5, 0, calcite);
        setIfInChunk(level, writeBox, -5, -4, 0, Blocks.BREWING_STAND.defaultBlockState());
        setIfInChunk(level, writeBox, 5, -5, 0, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 5, -5, -3,
                Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
        setIfInChunk(level, writeBox, -5, -5, -3, configureBarrel(echoBarrel, Direction.EAST));
        setIfInChunk(level, writeBox, -3, -5, -5, configureBarrel(echoBarrel, Direction.UP));
        setIfInChunk(level, writeBox, -3, -4, -5, pottedOrchid.defaultBlockState());
        setIfInChunk(level, writeBox, 3, -5, -5, configureBarrel(echoBarrel, Direction.UP));
        setIfInChunk(level, writeBox, 3, -4, -5, pottedButtercup.defaultBlockState());

        // Skylight-lit subterranean herb beds directly beneath the 5x5 Vitae Glass roof
        setIfInChunk(level, writeBox, -1, -5, -1, moss);
        setIfInChunk(level, writeBox, -1, -4, -1, butterBell.defaultBlockState());
        setIfInChunk(level, writeBox, 1, -5, -1, moss);
        setIfInChunk(level, writeBox, 1, -4, -1, sunDewClover.defaultBlockState());

        placeLootChest(level, writeBox, random, echoChest, getWestCellarChestPos(), Direction.EAST);
        placeLootChest(level, writeBox, random, echoChest, getEastCellarChestPos(), Direction.WEST);

        // 9. Explicitly connect all skylight & root-cellar Materia-Echo Fences
        connectAllFences(level, writeBox);
    }

    private void buildStandingMonolith(WorldGenLevel level, BoundingBox writeBox,
                                       int mx, int mz, int topDy, int index,
                                       BlockState overgrown, BlockState calcite,
                                       BlockState tuff, BlockState mossyCobble, BlockState moss) {
        // Ensure ground support under monolith & basal buttresses
        setIfInChunk(level, writeBox, mx, 0, mz, overgrown);
        fillDownwardSupport(level, writeBox, mx, -1, mz, overgrown);

        for (int dy = 1; dy <= topDy - 1; dy++) {
            BlockState shaftBlk;
            if (dy == 1) {
                shaftBlk = mossyCobble;
            } else if (dy == 2) {
                shaftBlk = tuff;
            } else if (dy == 3) {
                shaftBlk = calcite;
            } else if (dy == 4) {
                shaftBlk = overgrown;
            } else {
                shaftBlk = ((index + dy) & 1) == 0 ? tuff : calcite;
            }
            setIfInChunk(level, writeBox, mx, dy, mz, shaftBlk);
        }
        // Vitae Moss monolith cap (strictly 0 outdoor lanterns!)
        setIfInChunk(level, writeBox, mx, topDy, mz, moss);

        // Weathered basal shoulder stones + Vitae Moss shoulder tufts along tangential directions
        boolean widerAlongX = Math.abs(mz) >= Math.abs(mx);
        int sx = widerAlongX ? 1 : 0;
        int sz = widerAlongX ? 0 : 1;
        for (int sign : new int[]{-1, 1}) {
            int bx = mx + sign * sx;
            int bz = mz + sign * sz;
            setIfInChunk(level, writeBox, bx, 0, bz, overgrown);
            fillDownwardSupport(level, writeBox, bx, -1, bz, overgrown);
            setIfInChunk(level, writeBox, bx, 1, bz, sign < 0 ? mossyCobble : tuff);
            if (sign < 0 || (index & 1) == 0) {
                setIfInChunk(level, writeBox, bx, 2, bz, overgrown);
                setIfInChunk(level, writeBox, bx, 3, bz, moss);
            } else {
                setIfInChunk(level, writeBox, bx, 2, bz, moss);
            }
        }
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
        for (int dy = startDy; dy >= -8; dy--) {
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

    private static Block resolveVitaeGlass() {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_glass"))
                .or(() -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_essence_enriched_glass")))
                .or(() -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "essence_enriched_glass_vitae")))
                .orElse(Blocks.LIME_STAINED_GLASS);
    }

    private static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
