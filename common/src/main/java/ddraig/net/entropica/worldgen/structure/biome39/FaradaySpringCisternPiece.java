package ddraig.net.entropica.worldgen.structure.biome39;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.entity.DilutedEssenceFluidBlockEntity;
import ddraig.net.entropica.api.EssenceType;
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
 * Pure-cube 3D generator for Biome #39 Landmark C: {@code Faraday Spring Cistern}.
 * 100% pure cubes ONLY (0 stairs/slabs/fences, 0 fake furniture, 0 outdoor lanterns) +
 * {@code EssenceType.LIGHTNING} {@code Diluted Essence Fluid} tank viewed from an underground
 * accumulator basement through {@code lightning_glass} windows, stocked with exact 2 {@code zephyr_ash_chest}s.
 */
public class FaradaySpringCisternPiece extends StructurePiece {

    public static final String PIECE_ID = "faraday_spring_cistern_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = FaradaySpringCisternPiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/faraday_spring_cistern")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public FaradaySpringCisternPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 9, baseY - 8, originZ - 9,
                originX + 9, baseY + 11, originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public FaradaySpringCisternPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 9);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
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
        Block shatteredFulgBlock = resolveBlock("shattered_fulgurite", Blocks.BASALT);
        Block chargedFulgBlock = resolveBlock("charged_fulgurite", Blocks.RAW_COPPER_BLOCK);
        Block ashLogBlock = resolveBlock("zephyr_ash_log", Blocks.BIRCH_LOG);
        Block stripAshBlock = resolveBlock("stripped_zephyr_ash_log", Blocks.STRIPPED_BIRCH_LOG);
        Block ashPlanksBlock = resolveBlock("zephyr_ash_planks", Blocks.BIRCH_PLANKS);
        Block ashBarrelBlock = resolveBlock("zephyr_ash_barrel", Blocks.BARREL);
        Block ashChestBlock = resolveBlock("zephyr_ash_chest", Blocks.CHEST);
        Block condMatBlock = resolveBlock("static_conductive_mat", Blocks.COPPER_BLOCK);
        Block couplerBlock = resolveBlock("static_redstone_coupler", Blocks.REDSTONE_BLOCK);
        Block capacitorBlock = resolveBlock("biomass_capacitor", Blocks.OXIDIZED_COPPER);
        Block lightningGlassBlock = resolveBlock("lightning_glass", Blocks.YELLOW_STAINED_GLASS);
        Block essenceFluidBlock = resolveBlock("diluted_essence_fluid_block", Blocks.WATER);

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState turf = turfBlock.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basalt = axisLog(Blocks.BASALT, Direction.Axis.Y);
        BlockState polBasalt = axisLog(Blocks.POLISHED_BASALT, Direction.Axis.Y);
        BlockState oxiCopper = Blocks.OXIDIZED_CUT_COPPER.defaultBlockState();
        BlockState weaCopper = Blocks.WEATHERED_CUT_COPPER.defaultBlockState();
        BlockState shatteredFulg = shatteredFulgBlock.defaultBlockState();
        BlockState chargedFulg = chargedFulgBlock.defaultBlockState();
        BlockState ashLogY = axisLog(ashLogBlock, Direction.Axis.Y);
        BlockState stripAshY = axisLog(stripAshBlock, Direction.Axis.Y);
        BlockState ashPlanks = ashPlanksBlock.defaultBlockState();
        BlockState condMat = condMatBlock.defaultBlockState();
        BlockState coupler = couplerBlock.defaultBlockState();
        BlockState capacitor = capacitorBlock.defaultBlockState();
        BlockState lightningGlass = lightningGlassBlock.defaultBlockState();
        BlockState essenceState = essenceFluidBlock.defaultBlockState();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();

        // Surface y = 8 in voxel blueprint maps to dy = 0; basement floor y = 1 maps to dy = -7!
        for (int x = 0; x < 18; x++) {
            for (int z = 0; z < 18; z++) {
                int dx = x - 9;
                int dz = z - 9;
                setIfInChunk(level, writeBox, dx, -8, dz, deepslate);
                fillDownwardSupport(level, writeBox, dx, -9, dz, stone);
                for (int dy = -7; dy <= -1; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, stone);
                }
                setIfInChunk(level, writeBox, dx, 0, dz, turf);
                for (int clearY = 1; clearY <= 11; clearY++) {
                    setIfInChunk(level, writeBox, dx, clearY, dz, air);
                }
            }
        }

        // 1. Lightning Diluted Essence Fluid Cistern (x, z in 3..9, dy = -6..0)
        for (int x = 3; x <= 9; x++) {
            for (int z = 3; z <= 9; z++) {
                int dx = x - 9;
                int dz = z - 9;
                for (int dy = -6; dy <= 0; dy++) {
                    boolean rim = (x == 3 || x == 9 || z == 3 || z == 9);
                    if (dy == -6) {
                        setIfInChunk(level, writeBox, dx, dy, dz,
                                (x >= 5 && x <= 7 && z >= 5 && z <= 7) ? chargedFulg : basalt);
                    } else if (rim) {
                        setIfInChunk(level, writeBox, dx, dy, dz, dy == 0 ? polBasalt : basalt);
                    } else {
                        placeLightningEssenceFluid(level, writeBox, dx, dy, dz, essenceState);
                    }
                }
            }
        }

        // 2. Two-Chamber Underground Accumulator Vault (x, z in 3..15, dy = -7..-2)
        for (int x = 3; x <= 15; x++) {
            for (int z = 3; z <= 15; z++) {
                if (x <= 9 && z <= 9) {
                    continue;
                }
                int dx = x - 9;
                int dz = z - 9;
                setIfInChunk(level, writeBox, dx, -7, dz, ((x + z) % 2 == 0) ? condMat : polBasalt);
                boolean outer = (x == 3 || x == 15 || z == 3 || z == 15);
                for (int dy = -6; dy <= -2; dy++) {
                    if (outer) {
                        setIfInChunk(level, writeBox, dx, dy, dz,
                                (dy == -2 || (x + z) % 4 == 0) ? oxiCopper : basalt);
                    } else if (dy == -2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, polBasalt);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Watertight Lightning Glass viewing windows into the Lightning Essence tank
        for (int x = 5; x <= 7; x++) {
            for (int dy = -5; dy <= -3; dy++) {
                setIfInChunk(level, writeBox, x - 9, dy, 9 - 9, lightningGlass);
            }
        }
        for (int z = 5; z <= 7; z++) {
            for (int dy = -5; dy <= -3; dy++) {
                setIfInChunk(level, writeBox, 9 - 9, dy, z - 9, lightningGlass);
            }
        }

        // Full-cube Polished Basalt steps descending into basement (x = 11, z = 4..10)
        for (int sI = 0; sI < 7; sI++) {
            int dx = 11 - 9;
            int dz = (4 + sI) - 9;
            int sy = -sI;
            setIfInChunk(level, writeBox, dx, sy, dz, polBasalt);
            for (int fy = -6; fy < sy; fy++) {
                setIfInChunk(level, writeBox, dx, fy, dz, basalt);
            }
            for (int cy = sy + 1; cy <= 1; cy++) {
                setIfInChunk(level, writeBox, dx, cy, dz, air);
            }
        }

        // Underground Accumulator Vault equipment + exact 2 Zephyr-Ash Chests
        setIfInChunk(level, writeBox, 4 - 9, -6, 11 - 9, capacitor);
        setIfInChunk(level, writeBox, 4 - 9, -5, 11 - 9, coupler);
        setIfInChunk(level, writeBox, 4 - 9, -6, 13 - 9, capacitor);
        setIfInChunk(level, writeBox, 4 - 9, -5, 13 - 9, coupler);
        setIfInChunk(level, writeBox, 13 - 9, -6, 4 - 9, shatteredFulg);
        setIfInChunk(level, writeBox, 13 - 9, -6, 9 - 9, configureBarrel(ashBarrelBlock, Direction.UP));
        setIfInChunk(level, writeBox, 12 - 9, -3, 6 - 9, seaLantern);
        setIfInChunk(level, writeBox, 7 - 9, -3, 12 - 9, seaLantern);

        placeLootChest(level, writeBox, random, ashChestBlock,
                new BlockPos(this.originX + (13 - 9), this.baseY - 6, this.originZ + (5 - 9)), Direction.WEST);
        placeLootChest(level, writeBox, random, ashChestBlock,
                new BlockPos(this.originX + (13 - 9), this.baseY - 6, this.originZ + (7 - 9)), Direction.WEST);

        // 3. Above-Ground Pure-Cube Pavilion Deck, 6-Tall Pillars & Stepped Copper Roof
        for (int x = 2; x <= 14; x++) {
            for (int z = 2; z <= 14; z++) {
                if (x >= 3 && x <= 9 && z >= 3 && z <= 9) {
                    continue;
                }
                if (x == 11 && z >= 4 && z <= 10) {
                    continue;
                }
                int dx = x - 9;
                int dz = z - 9;
                setIfInChunk(level, writeBox, dx, 0, dz, ashPlanks);
                if (x == 2 || x == 14 || z == 2 || z == 14) {
                    if ((x == 14 && (z == 7 || z == 8)) || (z == 14 && (x == 7 || x == 8))) {
                        continue; // Walk-in pavilion entrances
                    }
                    setIfInChunk(level, writeBox, dx, 1, dz, ((x + z) % 2 == 0) ? stripAshY : oxiCopper);
                }
            }
        }

        int[][] pillars = {{2, 2}, {14, 2}, {2, 14}, {14, 14}};
        for (int[] p : pillars) {
            for (int dy = 1; dy <= 6; dy++) {
                setIfInChunk(level, writeBox, p[0] - 9, dy, p[1] - 9, ashLogY);
            }
        }

        int[] margins = {0, 2, 4, 6};
        for (int tier = 0; tier < margins.length; tier++) {
            int m = margins[tier];
            int dy = 7 + tier;
            BlockState roofCube = (tier % 2 == 0) ? oxiCopper : weaCopper;
            for (int x = 2 + m; x <= 14 - m; x++) {
                for (int z = 2 + m; z <= 14 - m; z++) {
                    setIfInChunk(level, writeBox, x - 9, dy, z - 9, roofCube);
                }
            }
        }
    }

    private void placeLightningEssenceFluid(WorldGenLevel level, BoundingBox writeBox,
                                            int dx, int dy, int dz, BlockState essenceState) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (!writeBox.isInside(pos)) {
            return;
        }
        level.setBlock(pos, essenceState, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof DilutedEssenceFluidBlockEntity be) {
            be.setEssenceType(EssenceType.LIGHTNING);
            be.addCharge(64);
        }
    }

    private void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState fill) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < writeBox.minX() || wx > writeBox.maxX() || wz < writeBox.minZ() || wz > writeBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = startDy; dy >= -15; dy--) {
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
