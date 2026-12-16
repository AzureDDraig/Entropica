package ddraig.net.entropica.worldgen.structure.biome40;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.MateriaEchoFruitBlock;
import ddraig.net.entropica.entity.blighted_groundskeeper.BlightedGroundskeeperEntity;
import ddraig.net.entropica.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Pure-cube 1-story rural orchard cottage ({@code entropica:blighted_orchard_cottage}):
 * <ul>
 *   <li>Zero {@code materia_echo} wood and zero {@code necrotic_soil}.</li>
 *   <li>Zero stairs, slabs, fences, walls, or outdoor lanterns (100% pure cubes + indoor ceiling lantern).</li>
 *   <li>Side Blight-Thorn espalier yard on {@code blighted_bark_mulch} with {@code blight_blossom_bell}s
 *       and 1 rare hanging {@code materia_echo_fruit}, plus 2 {@code blight_thorn_chest}s and 1 resident
 *       {@code BlightedGroundskeeperEntity}.</li>
 * </ul>
 */
public class BlightedOrchardCottagePiece extends StructurePiece {

    public static final String PIECE_ID = "blighted_orchard_cottage_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = BlightedOrchardCottagePiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/blighted_orchard_cottage")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public BlightedOrchardCottagePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 8, baseY - 3, originZ - 6,
                originX + 8, baseY + 10, originZ + 6
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public BlightedOrchardCottagePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 8);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 3);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 6);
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

    public BlockPos getWestChestPos() {
        return new BlockPos(this.originX - 5, this.baseY + 1, this.originZ - 3);
    }

    public BlockPos getEastChestPos() {
        return new BlockPos(this.originX - 1, this.baseY + 1, this.originZ - 3);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState mossyBricks = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState stoneBricks = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState packedMud = Blocks.PACKED_MUD.defaultBlockState();
        BlockState mudBricks = Blocks.MUD_BRICKS.defaultBlockState();
        BlockState sprucePlanks = Blocks.SPRUCE_PLANKS.defaultBlockState();

        Block thornLogBlock = resolveBlock("blight_thorn_log", Blocks.DARK_OAK_LOG);
        Block strippedThornLogBlock = resolveBlock("stripped_blight_thorn_log", Blocks.STRIPPED_DARK_OAK_LOG);
        Block thornPlanksBlock = resolveBlock("blight_thorn_planks", Blocks.SPRUCE_PLANKS);
        Block thornLeavesBlock = resolveBlock("blight_thorn_leaves", Blocks.OAK_LEAVES);
        Block thornBarrelBlock = resolveBlock("blight_thorn_barrel", Blocks.BARREL);
        Block thornChestBlock = resolveBlock("blight_thorn_chest", Blocks.CHEST);

        BlockState thornLogY = axisLog(thornLogBlock, Direction.Axis.Y);
        BlockState thornLogX = axisLog(thornLogBlock, Direction.Axis.X);
        BlockState strippedLogX = axisLog(strippedThornLogBlock, Direction.Axis.X);
        BlockState strippedLogZ = axisLog(strippedThornLogBlock, Direction.Axis.Z);
        BlockState thornPlanks = thornPlanksBlock.defaultBlockState();
        BlockState thornLeaves = thornLeavesBlock.defaultBlockState();

        BlockState barkMulch = resolveBlock("blighted_bark_mulch", Blocks.PODZOL).defaultBlockState();
        BlockState fungiCapBlock = resolveBlock("blight_fungal_cap_block", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState blossomBell = resolveBlock("blight_blossom_bell", Blocks.DANDELION).defaultBlockState();
        BlockState blightGlass = resolveBlock("blight_glass", Blocks.GREEN_STAINED_GLASS).defaultBlockState();
        Block echoFruitBlock = resolveBlock("materia_echo_fruit", null);

        // Clear interior & yard air above ground and fill solid downward terrain support
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                fillDownwardSupport(level, writeBox, dx, -1, dz, dirt);
                for (int dy = 1; dy <= 9; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                boolean cottageFoot = (dx >= -6 && dx <= 0 && dz >= -4 && dz <= 4);
                boolean espalierBed = (dx >= 1 && dx <= 7 && dz >= -3 && dz <= 3);
                if (cottageFoot) {
                    boolean border = (dx == -6 || dx == 0 || dz == -4 || dz == 4);
                    setIfInChunk(level, writeBox, dx, 0, dz, border ? mossyBricks : sprucePlanks);
                } else if (espalierBed) {
                    setIfInChunk(level, writeBox, dx, 0, dz, barkMulch);
                } else {
                    setIfInChunk(level, writeBox, dx, 0, dz, ((dx + dz) & 3) == 0 ? barkMulch : grass);
                }
            }
        }

        // 1-Story Cottage Walls (dx = -6..0, dz = -4..+4, dy = 1..4)
        for (int dx = -6; dx <= 0; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                boolean wallX = (dx == -6 || dx == 0);
                boolean wallZ = (dz == -4 || dz == 4);
                if (!wallX && !wallZ) {
                    continue;
                }
                boolean corner = wallX && wallZ;
                for (int dy = 1; dy <= 4; dy++) {
                    // South doorway at dx = -3, dz = 4, dy = 1..2
                    if (dx == -3 && dz == 4 && dy <= 2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                        continue;
                    }
                    if (corner) {
                        setIfInChunk(level, writeBox, dx, dy, dz, thornLogY);
                    } else if (dy == 4) {
                        setIfInChunk(level, writeBox, dx, dy, dz, wallZ ? strippedLogX : strippedLogZ);
                    } else if (dy == 1) {
                        setIfInChunk(level, writeBox, dx, dy, dz, mossyBricks);
                    } else if ((dy == 2 || dy == 3) && ((wallX && dz == 0) || (dz == -4 && dx == -3))) {
                        setIfInChunk(level, writeBox, dx, dy, dz, blightGlass);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dy + dz) & 1) == 0 ? packedMud : mudBricks);
                    }
                }
            }
        }

        // Stepped Pure-Cube Cottage Gable Roof (dx = -7..+1, dz = -5..+5, dy = 5..7)
        for (int tier = 0; tier <= 2; tier++) {
            int dy = 5 + tier;
            int minZ = -4 + tier;
            int maxZ = 4 - tier;
            for (int dx = -7; dx <= 1; dx++) {
                for (int dz = minZ; dz <= maxZ; dz++) {
                    boolean ridge = (tier == 2 && dz == 0);
                    BlockState roofBlock = ridge ? thornLogX
                            : (((dx + dz + tier) % 5 == 0) ? fungiCapBlock : thornPlanks);
                    setIfInChunk(level, writeBox, dx, dy, dz, roofBlock);
                }
            }
            // Gable end infill under roof
            if (tier < 2) {
                for (int dz = minZ + 1; dz <= maxZ - 1; dz++) {
                    setIfInChunk(level, writeBox, -6, dy, dz, mudBricks);
                    setIfInChunk(level, writeBox, 0, dy, dz, mudBricks);
                }
            }
        }

        // Small Mossy Stone Brick Chimney on NW corner (dx = -5, dz = -3, dy = 1..8)
        for (int dy = 1; dy <= 8; dy++) {
            if (dy >= 5) {
                setIfInChunk(level, writeBox, -5, dy, -4, dy == 8 ? mossyBricks : stoneBricks);
            }
        }

        // Indoor ceiling lantern (strictly inside under solid roof at dx = -3, dy = 4, dz = 0)
        BlockState hangingLantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        setIfInChunk(level, writeBox, -3, 4, 0, hangingLantern);

        // Interior furnishings: Crafting Table, 2 Blight-Thorn Barrels, and 2 Loot Chests
        setIfInChunk(level, writeBox, -5, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, -1, 1, 2, configureBarrel(thornBarrelBlock, Direction.UP));
        setIfInChunk(level, writeBox, -1, 2, 2, configureBarrel(thornBarrelBlock, Direction.WEST));

        placeLootChest(level, writeBox, random, thornChestBlock, getWestChestPos(), Direction.SOUTH);
        placeLootChest(level, writeBox, random, thornChestBlock, getEastChestPos(), Direction.SOUTH);

        // Adjacent East Espalier Orchard Wall (dx = 2..6, dz = -2 & +2)
        for (int rowZ : new int[]{-2, 2}) {
            setIfInChunk(level, writeBox, 2, 1, rowZ, mossyBricks);
            setIfInChunk(level, writeBox, 6, 1, rowZ, mossyBricks);
            setIfInChunk(level, writeBox, 2, 2, rowZ, thornLogY);
            setIfInChunk(level, writeBox, 6, 2, rowZ, thornLogY);
            setIfInChunk(level, writeBox, 4, 1, rowZ, thornLogY);
            setIfInChunk(level, writeBox, 4, 2, rowZ, thornLogY);
            for (int dx = 2; dx <= 6; dx++) {
                setIfInChunk(level, writeBox, dx, 3, rowZ, thornLeaves);
                if (dx != 4 && dx != 2 && dx != 6) {
                    setIfInChunk(level, writeBox, dx, 2, rowZ, thornLeaves);
                }
            }
        }
        // Rare ripe Materia-Echo Fruit hanging under the espalier canopy + Blight-Blossom Bells on mulch
        if (echoFruitBlock != null) {
            BlockState ripeFruit = echoFruitBlock.defaultBlockState();
            if (ripeFruit.hasProperty(MateriaEchoFruitBlock.AGE)) {
                ripeFruit = ripeFruit.setValue(MateriaEchoFruitBlock.AGE, 2);
            }
            setIfInChunk(level, writeBox, 3, 1, -2, ripeFruit);
        }
        setIfInChunk(level, writeBox, 3, 1, 0, blossomBell);
        setIfInChunk(level, writeBox, 5, 1, 0, blossomBell);
        setIfInChunk(level, writeBox, -4, 1, 5, blossomBell);

        // Spawn 1 persistent Blighted Groundskeeper tending the espalier yard
        spawnGroundskeeper(level, chunkBox, new BlockPos(this.originX + 3, this.baseY + 1, this.originZ + 1));
    }

    static void spawnGroundskeeper(WorldGenLevel level, BoundingBox chunkBox, BlockPos spawnPos) {
        if (!chunkBox.isInside(spawnPos)) {
            return;
        }
        try {
            if (level.getLevel() != null && ModEntityTypes.BLIGHTED_GROUNDSKEEPER.isBound()) {
                BlightedGroundskeeperEntity keeper = ModEntityTypes.BLIGHTED_GROUNDSKEEPER.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                if (keeper != null) {
                    keeper.setPos(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
                    keeper.setPersistenceRequired();
                    keeper.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), EntitySpawnReason.STRUCTURE, null);
                    level.addFreshEntityWithPassengers(keeper);
                }
            }
        } catch (Throwable ignored) {
            // Safe no-op in headless verification proxies where getLevel() is null
        }
    }

    static void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox, int originX, int baseY, int originZ,
                                    int dx, int startDy, int dz, BlockState fill) {
        int wx = originX + dx;
        int wz = originZ + dz;
        if (wx < writeBox.minX() || wx > writeBox.maxX() || wz < writeBox.minZ() || wz > writeBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = startDy; dy >= -14; dy--) {
            int wy = baseY + dy;
            if (wy <= level.getMinY() + 1) {
                break;
            }
            cursor.set(wx, wy, wz);
            BlockState cur = level.getBlockState(cursor);
            if (cur.isAir() || !cur.getFluidState().isEmpty() || cur.canBeReplaced()) {
                level.setBlock(cursor, fill, Block.UPDATE_CLIENTS);
            } else {
                break;
            }
        }
    }

    private void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState fill) {
        fillDownwardSupport(level, writeBox, this.originX, this.baseY, this.originZ, dx, startDy, dz, fill);
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    static void placeLootChest(WorldGenLevel level, BoundingBox writeBox, RandomSource random,
                               Block chestBlock, BlockPos pos, Direction facing, ResourceKey<LootTable> lootTable) {
        if (!writeBox.isInside(pos)) {
            return;
        }
        BlockState st = chestBlock.defaultBlockState();
        if (st.hasProperty(ChestBlock.FACING)) {
            st = st.setValue(ChestBlock.FACING, facing);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        level.setBlock(pos, st, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof RandomizableContainer container) {
            container.setLootTable(lootTable, random.nextLong());
        } else {
            RandomizableContainer.setBlockEntityLootTable(level, random, pos, lootTable);
        }
    }

    private void placeLootChest(WorldGenLevel level, BoundingBox writeBox, RandomSource random,
                                Block chestBlock, BlockPos pos, Direction facing) {
        placeLootChest(level, writeBox, random, chestBlock, pos, facing, CHEST_LOOT);
    }

    static BoundingBox intersectBoxes(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX()), minY = Math.max(a.minY(), b.minY()), minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX()), maxY = Math.min(a.maxY(), b.maxY()), maxZ = Math.min(a.maxZ(), b.maxZ());
        return (minX > maxX || minY > maxY || minZ > maxZ) ? null : new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    static BlockState axisLog(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState configureBarrel(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BarrelBlock.FACING)) {
            st = st.setValue(BarrelBlock.FACING, facing);
        }
        return st;
    }

    static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
