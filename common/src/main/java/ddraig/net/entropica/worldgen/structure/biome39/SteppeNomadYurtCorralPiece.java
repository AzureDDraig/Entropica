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
 * Pure-cube 3D generator for Biome #39 Landmark B: {@code Steppe Nomad Yurt & Corral}.
 * 100% pure cubes ONLY (0 stairs, 0 slabs, 0 fences, 0 fake furniture, 0 outdoor lanterns) +
 * full underground root-cellar &amp; static-grounding basement with exact 2 {@code zephyr_ash_chest}s.
 */
public class SteppeNomadYurtCorralPiece extends StructurePiece {

    public static final String PIECE_ID = "steppe_nomad_yurt_corral_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = SteppeNomadYurtCorralPiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/steppe_nomad_yurt_corral")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public SteppeNomadYurtCorralPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 9, baseY - 7, originZ - 9,
                originX + 9, baseY + 8, originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public SteppeNomadYurtCorralPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 9);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 7);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 9);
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
        Block ashLogBlock = resolveBlock("zephyr_ash_log", Blocks.BIRCH_LOG);
        Block stripAshBlock = resolveBlock("stripped_zephyr_ash_log", Blocks.STRIPPED_BIRCH_LOG);
        Block ashPlanksBlock = resolveBlock("zephyr_ash_planks", Blocks.BIRCH_PLANKS);
        Block ashBarrelBlock = resolveBlock("zephyr_ash_barrel", Blocks.BARREL);
        Block ashChestBlock = resolveBlock("zephyr_ash_chest", Blocks.CHEST);
        Block condMatBlock = resolveBlock("static_conductive_mat", Blocks.COPPER_BLOCK);
        Block couplerBlock = resolveBlock("static_redstone_coupler", Blocks.REDSTONE_BLOCK);
        Block capacitorBlock = resolveBlock("biomass_capacitor", Blocks.OXIDIZED_COPPER);
        Block lightningGlassBlock = resolveBlock("lightning_glass", Blocks.YELLOW_STAINED_GLASS);

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState turf = turfBlock.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState polBasalt = axisLog(Blocks.POLISHED_BASALT, Direction.Axis.Y);
        BlockState ashLogY = axisLog(ashLogBlock, Direction.Axis.Y);
        BlockState stripAshX = axisLog(stripAshBlock, Direction.Axis.X);
        BlockState ashPlanks = ashPlanksBlock.defaultBlockState();
        BlockState condMat = condMatBlock.defaultBlockState();
        BlockState coupler = couplerBlock.defaultBlockState();
        BlockState capacitor = capacitorBlock.defaultBlockState();
        BlockState lightningGlass = lightningGlassBlock.defaultBlockState();
        BlockState whiteWool = Blocks.WHITE_WOOL.defaultBlockState();
        BlockState bookshelf = Blocks.BOOKSHELF.defaultBlockState();
        BlockState crafting = Blocks.CRAFTING_TABLE.defaultBlockState();
        BlockState shroomlight = Blocks.SHROOMLIGHT.defaultBlockState();

        // Map local coordinates (x = 0..17, z = 0..17) centered around (originX, originZ) via dx = x - 9, dz = z - 9
        // Surface level dy = 0 corresponds to y = 7 in voxel blueprint; basement floor dy = -6 corresponds to y = 1!
        for (int x = 0; x < 18; x++) {
            for (int z = 0; z < 18; z++) {
                int dx = x - 9;
                int dz = z - 9;
                setIfInChunk(level, writeBox, dx, -7, dz, deepslate);
                fillDownwardSupport(level, writeBox, dx, -8, dz, stone);
                setIfInChunk(level, writeBox, dx, 0, dz, turf);
                for (int clearY = 1; clearY <= 7; clearY++) {
                    setIfInChunk(level, writeBox, dx, clearY, dz, air);
                }
            }
        }

        // 1. Underground Root-Cellar & Grounding Basement (x = 2..11, z = 2..11, dy = -6..-1)
        for (int x = 2; x <= 11; x++) {
            for (int z = 2; z <= 11; z++) {
                int dx = x - 9;
                int dz = z - 9;
                BlockState floor = (x >= 4 && x <= 9 && z >= 4 && z <= 9) ? condMat : ashPlanks;
                setIfInChunk(level, writeBox, dx, -6, dz, floor);

                boolean bwall = (x == 2 || x == 11 || z == 2 || z == 11);
                for (int dy = -5; dy <= -1; dy++) {
                    if (bwall) {
                        if ((x == 2 || x == 11) && (z == 2 || z == 11)
                                || ((x == 2 || x == 11) && z == 6)
                                || ((z == 2 || z == 11) && x == 6)) {
                            setIfInChunk(level, writeBox, dx, dy, dz, ashLogY);
                        } else {
                            setIfInChunk(level, writeBox, dx, dy, dz, dy >= -2 ? turf : polBasalt);
                        }
                    } else if (dy == -1) {
                        setIfInChunk(level, writeBox, dx, dy, dz, ashPlanks);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Full-cube staircase descending into basement (x = 4..9, z = 4)
        for (int stepI = 0; stepI < 6; stepI++) {
            int sx = 4 + stepI;
            int dy = -1 - stepI;
            int dx = sx - 9;
            int dz = 4 - 9;
            setIfInChunk(level, writeBox, dx, dy, dz, stripAshX);
            for (int fillDy = -5; fillDy < dy; fillDy++) {
                setIfInChunk(level, writeBox, dx, fillDy, dz, ashPlanks);
            }
            for (int clearDy = dy + 1; clearDy <= 0; clearDy++) {
                setIfInChunk(level, writeBox, dx, clearDy, dz, air);
            }
        }

        // Real cube basement furnishings + exact 2 Zephyr-Ash Chests
        setIfInChunk(level, writeBox, 3 - 9, -5, 3 - 9, configureBarrel(ashBarrelBlock, Direction.UP));
        setIfInChunk(level, writeBox, 3 - 9, -4, 3 - 9, configureBarrel(ashBarrelBlock, Direction.UP));
        setIfInChunk(level, writeBox, 3 - 9, -5, 5 - 9, bookshelf);
        setIfInChunk(level, writeBox, 3 - 9, -4, 5 - 9, bookshelf);
        setIfInChunk(level, writeBox, 3 - 9, -5, 6 - 9, bookshelf);
        setIfInChunk(level, writeBox, 3 - 9, -4, 6 - 9, bookshelf);
        setIfInChunk(level, writeBox, 3 - 9, -5, 8 - 9, crafting);
        setIfInChunk(level, writeBox, 3 - 9, -5, 9 - 9, coupler);
        setIfInChunk(level, writeBox, 3 - 9, -5, 10 - 9, capacitor);
        setIfInChunk(level, writeBox, 6 - 9, -2, 6 - 9, shroomlight);

        placeLootChest(level, writeBox, random, ashChestBlock,
                new BlockPos(this.originX + (5 - 9), this.baseY - 5, this.originZ + (3 - 9)), Direction.SOUTH);
        placeLootChest(level, writeBox, random, ashChestBlock,
                new BlockPos(this.originX + (8 - 9), this.baseY - 5, this.originZ + (3 - 9)), Direction.SOUTH);

        // 2. Above-Ground Pure-Cube Nomad Yurt (centered at x = 6.5, z = 6.5)
        double ycx = 6.5D;
        double ycz = 6.5D;
        for (int x = 2; x <= 11; x++) {
            for (int z = 2; z <= 11; z++) {
                int dx = x - 9;
                int dz = z - 9;
                double d = Math.hypot(x - ycx, z - ycz);
                if (d <= 4.6D && !(x >= 4 && x <= 9 && z == 4)) {
                    setIfInChunk(level, writeBox, dx, 0, dz, d <= 2.6D ? condMat : ashPlanks);
                }
                if (d >= 3.6D && d <= 4.7D) {
                    for (int dy = 1; dy <= 3; dy++) {
                        if (x >= 10 && (z == 6 || z == 7) && (dy == 1 || dy == 2)) {
                            continue; // East doorway opening into corral!
                        }
                        if ((z == 2 || z == 11) && (x == 6 || x == 7) && dy == 2) {
                            setIfInChunk(level, writeBox, dx, dy, dz, lightningGlass);
                        } else {
                            setIfInChunk(level, writeBox, dx, dy, dz, ((x + z) % 2 == 0) ? ashLogY : whiteWool);
                        }
                    }
                }
                if (d <= 4.3D) {
                    if (d >= 2.8D) {
                        setIfInChunk(level, writeBox, dx, 4, dz, ((x + z) % 3 != 0) ? whiteWool : turf);
                    } else if (d >= 1.4D) {
                        setIfInChunk(level, writeBox, dx, 5, dz, ((x + z) % 2 == 0) ? turf : whiteWool);
                    } else {
                        setIfInChunk(level, writeBox, dx, 6, dz, lightningGlass);
                    }
                }
            }
        }

        // 3. Adjacent Pure-Cube Conductive Sheep Corral (x = 11..16, z = 3..12)
        for (int x = 11; x <= 16; x++) {
            for (int z = 3; z <= 12; z++) {
                int dx = x - 9;
                int dz = z - 9;
                if (x >= 12 && x <= 15 && z >= 4 && z <= 11) {
                    setIfInChunk(level, writeBox, dx, 0, dz, ((x + z) % 3 == 0) ? condMat : coarseDirt);
                }
                if (x == 16 || z == 3 || z == 12) {
                    if (x == 16 && (z == 7 || z == 8)) {
                        continue; // Walk-in corral gate gap
                    }
                    BlockState wallCube = (((x == 11 || x == 16) && (z == 3 || z == 12)) || ((x + z) % 3 == 0))
                            ? ashLogY : ashPlanks;
                    setIfInChunk(level, writeBox, dx, 1, dz, wallCube);
                }
            }
        }
        setIfInChunk(level, writeBox, 15 - 9, 1, 5 - 9, configureBarrel(ashBarrelBlock, Direction.UP));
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
