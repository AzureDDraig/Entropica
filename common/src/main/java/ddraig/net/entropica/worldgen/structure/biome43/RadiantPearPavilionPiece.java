package ddraig.net.entropica.worldgen.structure.biome43;

import ddraig.net.entropica.Entropica;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LeavesBlock;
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
 * Pure-cube {@code Aureate Pear-Keeper's Apiary & Blossom Pavilion} ({@code entropica:radiant_pear_pavilion}):
 * <ul>
 *   <li>Strictly zero checkerboards, zero {@code materia_echo} wood, zero unique fluids.</li>
 *   <li>Open-air {@code Aureate Pear} &amp; {@code Vitae Spring Stone} apiary pavilion surrounded by
 *       {@code Beehive} stands, {@code Sun-Chalice Lily} flowerbeds on {@code Gilded Spring-Turf},
 *       {@code Aureate Pear Barrel} honey casks, and an {@code Aureate Pear Chest}.</li>
 * </ul>
 */
public class RadiantPearPavilionPiece extends StructurePiece {

    public static final String PIECE_ID = "radiant_pear_pavilion_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = RadiantPearPavilionPiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/radiant_pear_pavilion")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public RadiantPearPavilionPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 8, baseY - 3, originZ - 8,
                originX + 8, baseY + 11, originZ + 8
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public RadiantPearPavilionPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 8);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 3);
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

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState gildedTurf = resolveBlock("gilded_vitae_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState springStone = resolveBlock("vitae_spring_stone", Blocks.CALCITE).defaultBlockState();
        BlockState calcite = resolveBlock("aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState vitaeMoss = resolveBlock("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState pearLogY = axisLog(resolveBlock("aureate_pear_log", Blocks.OAK_LOG), Direction.Axis.Y);
        BlockState pearLogX = axisLog(resolveBlock("aureate_pear_log", Blocks.OAK_LOG), Direction.Axis.X);
        BlockState pearLogZ = axisLog(resolveBlock("aureate_pear_log", Blocks.OAK_LOG), Direction.Axis.Z);
        BlockState pearPlanks = resolveBlock("aureate_pear_planks", Blocks.OAK_PLANKS).defaultBlockState();
        BlockState pearLeaves = persistentLeaves(resolveBlock("aureate_pear_leaves", Blocks.AZALEA_LEAVES));
        BlockState lily = resolveBlock("sun_chalice_lily", Blocks.DANDELION).defaultBlockState();
        BlockState lantern = hangingLantern(resolveBlock("luminous_crag_lantern", Blocks.LANTERN));
        BlockState barrel = uprightBarrel(resolveBlock("aureate_pear_barrel", Blocks.BARREL));
        BlockState beehive = Blocks.BEEHIVE.defaultBlockState();
        Block pearChest = resolveBlock("aureate_pear_chest", Blocks.CHEST);

        // 1. Terrace foundation & flower collar (dy = 0)
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb > 7) {
                    continue;
                }
                fillDownwardSupport(level, writeBox, dx, -1, dz, springStone);
                for (int dy = 1; dy <= 10; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                if (cheb <= 4) {
                    BlockState floor = (cheb == 4) ? calcite : ((Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? pearPlanks : springStone);
                    setIfInChunk(level, writeBox, dx, 0, dz, floor);
                } else {
                    setIfInChunk(level, writeBox, dx, 0, dz, (dx * 17 + dz * 31) % 5 == 0 ? vitaeMoss : gildedTurf);
                }
            }
        }

        // 2. Corner Aureate Pear Timber Pillars (dy = 1..5) & Trellis Beams
        int[][] pillars = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
        for (int[] p : pillars) {
            for (int dy = 1; dy <= 5; dy++) {
                setIfInChunk(level, writeBox, p[0], dy, p[1], pearLogY);
            }
        }
        for (int c = -3; c <= 3; c++) {
            setIfInChunk(level, writeBox, c, 5, -4, pearLogX);
            setIfInChunk(level, writeBox, c, 5, 4, pearLogX);
            setIfInChunk(level, writeBox, -4, 5, c, pearLogZ);
            setIfInChunk(level, writeBox, 4, 5, c, pearLogZ);
        }

        // 3. Blossoming Aureate Pear Canopy Roof (dy = 6..8) + Hanging Lantern
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 5 && (Math.abs(dx) + Math.abs(dz) <= 8)) {
                    setIfInChunk(level, writeBox, dx, 5, dz, pearLeaves);
                } else if (cheb <= 4) {
                    setIfInChunk(level, writeBox, dx, 6, dz, cheb == 0 ? calcite : (cheb <= 2 ? pearPlanks : pearLeaves));
                }
                if (cheb <= 2) {
                    setIfInChunk(level, writeBox, dx, 7, dz, cheb == 0 ? calcite : pearLeaves);
                }
            }
        }
        setIfInChunk(level, writeBox, 0, 5, 0, lantern);

        // 4. Apiary Beehives, Honey Barrels, Sun-Chalice Lilies & Pear-Keeper's Chest
        int[][] hiveStands = {{-6, -2}, {-6, 2}, {6, -2}, {6, 2}};
        for (int[] hs : hiveStands) {
            setIfInChunk(level, writeBox, hs[0], 1, hs[1], pearLogY);
            setIfInChunk(level, writeBox, hs[0], 2, hs[1], beehive);
        }
        int[][] lilySpots = {{-5, -4}, {-5, 0}, {-5, 4}, {5, -4}, {5, 0}, {5, 4}, {0, -6}, {0, 6}};
        for (int[] ls : lilySpots) {
            setIfInChunk(level, writeBox, ls[0], 1, ls[1], lily);
        }

        setIfInChunk(level, writeBox, -2, 1, -3, barrel);
        setIfInChunk(level, writeBox, 2, 1, -3, barrel);
        placeChest(level, writeBox, random, pearChest, 0, 1, -3, Direction.SOUTH);
    }

    private void placeChest(WorldGenLevel level, BoundingBox writeBox, RandomSource random,
                            Block chestBlock, int dx, int dy, int dz, Direction facing) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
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
            container.setLootTable(CHEST_LOOT, random.nextLong());
        } else {
            RandomizableContainer.setBlockEntityLootTable(level, random, pos, CHEST_LOOT);
        }
    }

    private void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState fill) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < writeBox.minX() || wx > writeBox.maxX() || wz < writeBox.minZ() || wz > writeBox.maxZ()) {
            return;
        }
        int minY = Math.max(level.getMinY() + 1, writeBox.minY());
        for (int y = this.baseY + startDy; y >= minY; y--) {
            BlockPos pos = new BlockPos(wx, y, wz);
            BlockState existing = level.getBlockState(pos);
            if (!existing.isAir() && !existing.canBeReplaced() && existing.getFluidState().isEmpty()) {
                break;
            }
            level.setBlock(pos, fill, Block.UPDATE_CLIENTS);
        }
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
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

    static BlockState persistentLeaves(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    static BlockState hangingLantern(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HANGING)) {
            st = st.setValue(BlockStateProperties.HANGING, true);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    static BlockState uprightBarrel(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.FACING)) {
            st = st.setValue(BlockStateProperties.FACING, Direction.UP);
        }
        return st;
    }

    static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
