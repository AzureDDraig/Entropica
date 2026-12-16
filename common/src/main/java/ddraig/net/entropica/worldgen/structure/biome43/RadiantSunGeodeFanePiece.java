package ddraig.net.entropica.worldgen.structure.biome43;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome43.VitaeCoreBlock;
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
 * Pure-cube {@code Aureate Sun-Geode Fane} ({@code entropica:radiant_sun_geode_fane}):
 * Split half-dome {@code Aureate Calcite} &amp; {@code Vitae Spring Stone} crystalline shrine
 * cradling a pre-charged {@code Vitae Core} ({@code lit = true}) and an {@code Aureate Pear Chest}.
 */
public class RadiantSunGeodeFanePiece extends StructurePiece {

    public static final String PIECE_ID = "radiant_sun_geode_fane_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = RadiantSunGeodeFanePiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/radiant_sun_geode_fane")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public RadiantSunGeodeFanePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 7, baseY - 3, originZ - 7,
                originX + 7, baseY + 10, originZ + 7
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public RadiantSunGeodeFanePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 7);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 3);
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

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = RadiantPearPavilionPiece.intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState springStone = RadiantPearPavilionPiece.resolveBlock("vitae_spring_stone", Blocks.CALCITE).defaultBlockState();
        BlockState calcite = RadiantPearPavilionPiece.resolveBlock("aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState overgrownStone = RadiantPearPavilionPiece.resolveBlock("overgrown_stone", Blocks.STONE).defaultBlockState();
        BlockState gildedTurf = RadiantPearPavilionPiece.resolveBlock("gilded_vitae_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState quartzPillar = RadiantPearPavilionPiece.axisLog(Blocks.QUARTZ_PILLAR, Direction.Axis.Y);
        BlockState glowstone = Blocks.GLOWSTONE.defaultBlockState();
        BlockState yellowGlass = Blocks.YELLOW_STAINED_GLASS.defaultBlockState();
        BlockState lily = RadiantPearPavilionPiece.resolveBlock("sun_chalice_lily", Blocks.DANDELION).defaultBlockState();
        Block coreBlock = RadiantPearPavilionPiece.resolveBlock("vitae_core", Blocks.GLOWSTONE);
        BlockState litCore = coreBlock.defaultBlockState().hasProperty(VitaeCoreBlock.LIT)
                ? coreBlock.defaultBlockState().setValue(VitaeCoreBlock.LIT, true)
                : coreBlock.defaultBlockState();
        Block pearChest = RadiantPearPavilionPiece.resolveBlock("aureate_pear_chest", Blocks.CHEST);

        // 1. Circular Fane Sanctuary Platform (radius 6)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 38) {
                    continue;
                }
                fillDownwardSupport(level, writeBox, dx, -1, dz, springStone);
                for (int dy = 1; dy <= 8; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                if (distSq <= 20) {
                    setIfInChunk(level, writeBox, dx, 0, dz, distSq <= 4 ? calcite : springStone);
                } else {
                    setIfInChunk(level, writeBox, dx, 0, dz, gildedTurf);
                }
            }
        }

        // 2. Open South-Facing Crystalline Geode Half-Shell (dz <= 1, dy = 1..6)
        for (int dy = 1; dy <= 6; dy++) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 2; dz++) {
                    double r = Math.sqrt(dx * dx + dy * dy * 1.15D + dz * dz);
                    if (r >= 4.2D && r <= 5.5D && dz <= 1) {
                        BlockState shell = (r >= 4.95D) ? overgrownStone : ((dx + dy * 3) % 5 == 0 ? glowstone : calcite);
                        setIfInChunk(level, writeBox, dx, dy, dz, shell);
                    } else if (r >= 3.6D && r < 4.2D && dz <= 0 && (Math.abs(dx) + dy) % 4 == 0) {
                        setIfInChunk(level, writeBox, dx, dy, dz, yellowGlass);
                    }
                }
            }
        }

        // 3. Forecourt Sun-Pillars, Active Vitae Core Pedestal & Offering Chest
        setIfInChunk(level, writeBox, -3, 1, 3, quartzPillar);
        setIfInChunk(level, writeBox, -3, 2, 3, quartzPillar);
        setIfInChunk(level, writeBox, -3, 3, 3, calcite);
        setIfInChunk(level, writeBox, 3, 1, 3, quartzPillar);
        setIfInChunk(level, writeBox, 3, 2, 3, quartzPillar);
        setIfInChunk(level, writeBox, 3, 3, 3, calcite);

        setIfInChunk(level, writeBox, 0, 1, -1, calcite);
        setIfInChunk(level, writeBox, 0, 2, -1, litCore);
        placeChest(level, writeBox, random, pearChest, 0, 1, -3, Direction.SOUTH);

        setIfInChunk(level, writeBox, -5, 1, 2, lily);
        setIfInChunk(level, writeBox, 5, 1, 2, lily);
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
