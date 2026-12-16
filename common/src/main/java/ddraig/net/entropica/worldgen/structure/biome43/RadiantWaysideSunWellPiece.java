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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Pure-cube {@code Wayside Sun-Well Gazebo} ({@code entropica:radiant_wayside_sun_well}):
 * Welcoming 4-pillar {@code Aureate Pear} &amp; {@code Aureate Calcite} meadow gazebo sheltering
 * a clear regular {@code minecraft:water} spring wellhead (`0` unique fluids!) and traveler chest.
 */
public class RadiantWaysideSunWellPiece extends StructurePiece {

    public static final String PIECE_ID = "radiant_wayside_sun_well_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = RadiantWaysideSunWellPiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/radiant_wayside_sun_well")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public RadiantWaysideSunWellPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 5, baseY - 3, originZ - 5,
                originX + 5, baseY + 8, originZ + 5
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public RadiantWaysideSunWellPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 5);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 3);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 5);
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
        BoundingBox writeBox = RadiantPearPavilionPiece.intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState springStone = RadiantPearPavilionPiece.resolveBlock("vitae_spring_stone", Blocks.CALCITE).defaultBlockState();
        BlockState calcite = RadiantPearPavilionPiece.resolveBlock("aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState gildedTurf = RadiantPearPavilionPiece.resolveBlock("gilded_vitae_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState pearLogY = RadiantPearPavilionPiece.axisLog(
                RadiantPearPavilionPiece.resolveBlock("aureate_pear_log", Blocks.OAK_LOG), Direction.Axis.Y);
        BlockState pearPlanks = RadiantPearPavilionPiece.resolveBlock("aureate_pear_planks", Blocks.OAK_PLANKS).defaultBlockState();
        BlockState lantern = RadiantPearPavilionPiece.hangingLantern(
                RadiantPearPavilionPiece.resolveBlock("luminous_crag_lantern", Blocks.LANTERN));
        BlockState lily = RadiantPearPavilionPiece.resolveBlock("sun_chalice_lily", Blocks.DANDELION).defaultBlockState();
        Block pearChest = RadiantPearPavilionPiece.resolveBlock("aureate_pear_chest", Blocks.CHEST);

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                fillDownwardSupport(level, writeBox, dx, -2, dz, springStone);
                for (int dy = 1; dy <= 7; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                if (cheb <= 1) {
                    // Watertight regular `minecraft:water` well basin (dy = -2 calcite bed, dy = -1..0 clear water!)
                    setIfInChunk(level, writeBox, dx, -2, dz, calcite);
                    setIfInChunk(level, writeBox, dx, -1, dz, water);
                    setIfInChunk(level, writeBox, dx, 0, dz, water);
                } else if (cheb == 2) {
                    setIfInChunk(level, writeBox, dx, -1, dz, springStone);
                    setIfInChunk(level, writeBox, dx, 0, dz, calcite);
                } else if (cheb == 3) {
                    setIfInChunk(level, writeBox, dx, 0, dz, springStone);
                } else {
                    setIfInChunk(level, writeBox, dx, 0, dz, gildedTurf);
                }
            }
        }

        // 4 Corner Gazebo Posts & Stepped Pure-Cube Canopy Roof
        int[][] posts = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
        for (int[] p : posts) {
            for (int dy = 1; dy <= 4; dy++) {
                setIfInChunk(level, writeBox, p[0], dy, p[1], pearLogY);
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 3) {
                    setIfInChunk(level, writeBox, dx, 5, dz, pearPlanks);
                } else if (cheb <= 2) {
                    setIfInChunk(level, writeBox, dx, 6, dz, cheb == 0 ? calcite : pearPlanks);
                }
            }
        }
        setIfInChunk(level, writeBox, 0, 5, 0, lantern);
        placeChest(level, writeBox, random, pearChest, 0, 1, -3, Direction.SOUTH);

        setIfInChunk(level, writeBox, -4, 1, 0, lily);
        setIfInChunk(level, writeBox, 4, 1, 0, lily);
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
}
