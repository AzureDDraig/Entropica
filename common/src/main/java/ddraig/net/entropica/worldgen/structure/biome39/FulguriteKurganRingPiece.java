package ddraig.net.entropica.worldgen.structure.biome39;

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
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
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
 * Pure-cube 3D generator for Biome #39 Landmark D: {@code Fulgurite Kurgan Ring}.
 * 100% pure cubes ONLY (0 stairs/slabs/fences, 0 fake furniture, 0 outdoor lanterns) +
 * 8 Fulgurite/Basalt monoliths, 3x3 {@code Lightning Glass} skylight mound, full-cube side stair
 * descent, and underground vault stocked with exact 2 {@code zephyr_ash_chest}s.
 */
public class FulguriteKurganRingPiece extends StructurePiece {

    public static final String PIECE_ID = "fulgurite_kurgan_ring_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = FulguriteKurganRingPiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/fulgurite_kurgan_ring")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public FulguriteKurganRingPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 8, baseY - 6, originZ - 8,
                originX + 8, baseY + 6, originZ + 8
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public FulguriteKurganRingPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 8);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 6);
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

        Block turfBlock = resolveBlock("steppe_turf_stone", Blocks.GRASS_BLOCK);
        Block shatteredFulgBlock = resolveBlock("shattered_fulgurite", Blocks.BASALT);
        Block gravelGlassBlock = resolveBlock("fulgurite_gravel_glass", Blocks.GRAVEL);
        Block chargedFulgBlock = resolveBlock("charged_fulgurite", Blocks.RAW_COPPER_BLOCK);
        Block ashBarrelBlock = resolveBlock("zephyr_ash_barrel", Blocks.BARREL);
        Block ashChestBlock = resolveBlock("zephyr_ash_chest", Blocks.CHEST);
        Block condMatBlock = resolveBlock("static_conductive_mat", Blocks.COPPER_BLOCK);
        Block capacitorBlock = resolveBlock("biomass_capacitor", Blocks.OXIDIZED_COPPER);
        Block lightningGlassBlock = resolveBlock("lightning_glass", Blocks.YELLOW_STAINED_GLASS);

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState turf = turfBlock.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basalt = axisLog(Blocks.BASALT, Direction.Axis.Y);
        BlockState polBasalt = axisLog(Blocks.POLISHED_BASALT, Direction.Axis.Y);
        BlockState shatteredFulg = shatteredFulgBlock.defaultBlockState();
        BlockState gravelGlass = gravelGlassBlock.defaultBlockState();
        BlockState chargedFulg = chargedFulgBlock.defaultBlockState();
        BlockState condMat = condMatBlock.defaultBlockState();
        BlockState capacitor = capacitorBlock.defaultBlockState();
        BlockState lightningGlass = lightningGlassBlock.defaultBlockState();

        // Surface y = 6 in voxel blueprint maps to dy = 0; vault floor y = 1 maps to dy = -5!
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                setIfInChunk(level, writeBox, dx, -6, dz, deepslate);
                fillDownwardSupport(level, writeBox, dx, -7, dz, stone);
                for (int dy = -5; dy <= -1; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, stone);
                }
                setIfInChunk(level, writeBox, dx, 0, dz, turf);
                for (int clearY = 1; clearY <= 6; clearY++) {
                    setIfInChunk(level, writeBox, dx, clearY, dz, air);
                }
            }
        }

        // 1. Kurgan Mound + 3x3 Lightning-Glass Skylight (dx, dz in -5..+5)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int d = Math.max(Math.abs(dx), Math.abs(dz));
                if (d <= 4) {
                    setIfInChunk(level, writeBox, dx, 1, dz, turf);
                }
                if (d <= 2) {
                    setIfInChunk(level, writeBox, dx, 2, dz, d <= 1 ? lightningGlass : polBasalt);
                }
            }
        }

        // 2. Underground Barrow Chamber (dx, dz in -5..+5, dy = -5..0)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                setIfInChunk(level, writeBox, dx, -5, dz,
                        ((Math.abs(dx) + Math.abs(dz)) % 2 == 0) ? condMat : deepslate);
                for (int dy = -4; dy <= 1; dy++) {
                    if (dy >= 0 && Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                        setIfInChunk(level, writeBox, dx, dy, dz, air); // Open shaft under 3x3 Lightning Glass skylight
                        continue;
                    }
                    if (Math.abs(dx) == 5 || Math.abs(dz) == 5) {
                        if (dy <= -1) {
                            setIfInChunk(level, writeBox, dx, dy, dz,
                                    (dy == -2 && (dx == 0 || dz == 0)) ? shatteredFulg : basalt);
                        }
                    } else if (dy < 0) {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Full-cube dromos stair descent on South side (dx = 0, dz = 3..7) into the barrow vault
        for (int s = 0; s < 5; s++) {
            int sz = 7 - s;
            int sy = -s;
            setIfInChunk(level, writeBox, 0, sy, sz, polBasalt);
            for (int clearDy = sy + 1; clearDy <= sy + 3; clearDy++) {
                setIfInChunk(level, writeBox, 0, clearDy, sz, air);
            }
        }

        // Barrow Ritual Core + exact 2 Zephyr-Ash Chests
        setIfInChunk(level, writeBox, 0, -4, 0, chargedFulg);
        setIfInChunk(level, writeBox, -4, -4, 1, configureBarrel(ashBarrelBlock, Direction.UP));
        setIfInChunk(level, writeBox, 1, -4, -4, gravelGlass);
        setIfInChunk(level, writeBox, -4, -4, -1, capacitor);

        placeLootChest(level, writeBox, random, ashChestBlock,
                new BlockPos(this.originX - 4, this.baseY - 4, this.originZ - 3), Direction.EAST);
        placeLootChest(level, writeBox, random, ashChestBlock,
                new BlockPos(this.originX - 3, this.baseY - 4, this.originZ - 4), Direction.SOUTH);

        // 3. 8 Pure-Cube Standing Monoliths Ringing the Kurgan
        int[][] monoliths = {
                {0, -7}, {0, 7}, {-7, 0}, {7, 0},
                {-6, -6}, {6, -6}, {-6, 6}, {6, 6}
        };
        for (int mi = 0; mi < monoliths.length; mi++) {
            int mx = monoliths[mi][0];
            int mz = monoliths[mi][1];
            if (mx == 0 && mz == 7) {
                mx = 2; // Offset south portal monolith cleanly beside dromos entrance
            }
            int h = (mi < 4) ? 5 : 4;
            for (int dy = 1; dy <= h; dy++) {
                if (dy == 1) {
                    setIfInChunk(level, writeBox, mx, dy, mz, turf);
                } else if (dy == h) {
                    setIfInChunk(level, writeBox, mx, dy, mz, (mi % 2 == 0) ? chargedFulg : shatteredFulg);
                } else {
                    setIfInChunk(level, writeBox, mx, dy, mz, basalt);
                }
            }
        }
    }

    private void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState fill) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < writeBox.minX() || wx > writeBox.maxX() || wz < writeBox.minZ() || wz > writeBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = startDy; dy >= -14; dy--) {
            int wy = this.baseY + dy;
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

    private static BoundingBox intersectBoxes(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX()), minY = Math.max(a.minY(), b.minY()), minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX()), maxY = Math.min(a.maxY(), b.maxY()), maxZ = Math.min(a.maxZ(), b.maxZ());
        return (minX > maxX || minY > maxY || minZ > maxZ) ? null : new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static BlockState axisLog(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private static BlockState configureBarrel(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BarrelBlock.FACING)) {
            st = st.setValue(BarrelBlock.FACING, facing);
        }
        return st;
    }

    private static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
