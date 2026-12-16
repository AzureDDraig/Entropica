package ddraig.net.entropica.worldgen.structure.biome42;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.DilutedEssenceFluidBlockEntity;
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
 * Pure-cube Levitating Sod-Island Homestead ({@code entropica:void_sod_island_homestead}):
 * <ul>
 *   <li>Strictly zero checkerboards, zero {@code materia_echo} wood, zero stairs/slabs/fences/walls.</li>
 *   <li>Ground-level watertight {@code Void Stone} basin filled with {@code Null-U} {@code Diluted Essence Fluid}
 *       and a ground {@code Horizon Phase-Waystone}.</li>
 *   <li>Hovering {@code Singularity Clover-Turf} &amp; {@code Void Stone} island {@code +7} blocks up
 *       with an {@code Eclipse Ebony} shepherd cottage, {@code Void Glass} windows, paired porch
 *       {@code Horizon Phase-Waystone}, {@code Essence Receptacle}, and {@code Eclipse Ebony Chest}.</li>
 * </ul>
 */
public class VoidSodIslandHomesteadPiece extends StructurePiece {

    public static final String PIECE_ID = "void_sod_island_homestead_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = VoidSodIslandHomesteadPiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/void_sod_island_homestead")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public VoidSodIslandHomesteadPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 9, baseY - 4, originZ - 9,
                originX + 9, baseY + 16, originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public VoidSodIslandHomesteadPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 9);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 4);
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

    public BlockPos getCottageChestPos() {
        return new BlockPos(this.originX + 1, this.baseY + 8, this.originZ + 1);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState cloverTurf = resolveBlock("null_clover_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState voidStone = resolveBlock("void_stone", Blocks.DEEPSLATE).defaultBlockState();
        BlockState fissuredVoid = resolveBlock("fissured_void_rock", Blocks.CRYING_OBSIDIAN).defaultBlockState();
        BlockState voidCrystal = resolveBlock("void_crystal_block", Blocks.AMETHYST_BLOCK).defaultBlockState();
        BlockState ebonyLogY = axisLog(resolveBlock("eclipse_ebony_log", Blocks.DARK_OAK_LOG), Direction.Axis.Y);
        BlockState ebonyPlanks = resolveBlock("eclipse_ebony_planks", Blocks.DARK_OAK_PLANKS).defaultBlockState();
        BlockState voidGlass = resolveBlock("void_glass", Blocks.TINTED_GLASS).defaultBlockState();
        BlockState workbench = Blocks.CRAFTING_TABLE.defaultBlockState();
        BlockState waystone = resolveBlock("horizon_phase_waystone", Blocks.LODESTONE).defaultBlockState();
        BlockState bellflower = resolveBlock("phase_snap_bellflower", Blocks.CORNFLOWER).defaultBlockState();
        Block ebonyChest = resolveBlock("eclipse_ebony_chest", Blocks.CHEST);
        Block essenceFluid = resolveBlock("diluted_essence_fluid_block", Blocks.WATER);

        // 1. Ground-level Singularity Pool Basin & Prairie Collar (dy = -2..0)
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 68) {
                    continue;
                }
                fillDownwardSupport(level, writeBox, dx, -2, dz, dirt);
                for (int dy = 1; dy <= 15; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                if (distSq <= 10) {
                    // Watertight Void-Stone basin floor at dy=-2, Null-U Essence at dy=-1, open air at dy=0
                    setIfInChunk(level, writeBox, dx, -2, dz, distSq <= 2 ? fissuredVoid : voidStone);
                    placeNullEssence(level, writeBox, essenceFluid, dx, -1, dz);
                    setIfInChunk(level, writeBox, dx, 0, dz, air);
                } else if (distSq <= 22) {
                    setIfInChunk(level, writeBox, dx, -1, dz, voidStone);
                    setIfInChunk(level, writeBox, dx, 0, dz, ((dx * 31 + dz * 57) & 7) == 0 ? fissuredVoid : voidStone);
                } else {
                    setIfInChunk(level, writeBox, dx, -1, dz, dirt);
                    setIfInChunk(level, writeBox, dx, 0, dz, ((dx * 17 + dz * 43) & 7) == 0 ? moss : cloverTurf);
                }
            }
        }

        // Ground Rim Waystone + Hovering Drift Erratics around the pool
        setIfInChunk(level, writeBox, 0, 1, -5, waystone);
        setIfInChunk(level, writeBox, -5, 2, 2, voidStone);
        setIfInChunk(level, writeBox, 5, 3, -2, voidStone);
        setIfInChunk(level, writeBox, -6, 1, -3, bellflower);
        setIfInChunk(level, writeBox, 6, 1, 3, bellflower);

        // 2. Hovering Sod-Island (dy = +4..+7) suspended cleanly in open air above the Null-U Pool!
        setIfInChunk(level, writeBox, 0, 4, 0, voidCrystal);
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > 28) {
                    continue;
                }
                setIfInChunk(level, writeBox, dx, 7, dz, cloverTurf);
                if (d2 <= 18) {
                    setIfInChunk(level, writeBox, dx, 6, dz, dirt);
                }
                if (d2 <= 9) {
                    setIfInChunk(level, writeBox, dx, 5, dz, d2 <= 2 ? fissuredVoid : voidStone);
                }
            }
        }

        // 3. Cozy Pure-Cube Shepherd Cottage on the Floating Island (dx = -2..+2, dz = -1..+3, dy = +8..+12)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -1; dz <= 3; dz++) {
                setIfInChunk(level, writeBox, dx, 7, dz, ebonyPlanks);
                boolean corner = Math.abs(dx) == 2 && (dz == -1 || dz == 3);
                boolean wall = Math.abs(dx) == 2 || dz == -1 || dz == 3;
                for (int dy = 8; dy <= 10; dy++) {
                    if (dz == -1 && dx == 0 && (dy == 8 || dy == 9)) {
                        setIfInChunk(level, writeBox, dx, dy, dz, air); // Open North doorway onto porch!
                    } else if (corner) {
                        setIfInChunk(level, writeBox, dx, dy, dz, ebonyLogY);
                    } else if (wall) {
                        boolean window = dy == 9 && ((Math.abs(dx) == 2 && dz == 1) || (dz == 3 && dx == 0));
                        setIfInChunk(level, writeBox, dx, dy, dz, window ? voidGlass : ebonyPlanks);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Pure-cube stepped Moss & Singularity Clover-Turf cottage roof (dy = +11..+12)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -2; dz <= 4; dz++) {
                if (Math.abs(dx) == 3 && (dz == -2 || dz == 4)) {
                    continue;
                }
                setIfInChunk(level, writeBox, dx, 11, dz, moss);
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -1; dz <= 3; dz++) {
                setIfInChunk(level, writeBox, dx, 12, dz, cloverTurf);
            }
        }

        // Porch Partner Waystone + Cottage Interior Furnishings & Loot Chest!
        setIfInChunk(level, writeBox, -2, 8, -3, waystone);
        setIfInChunk(level, writeBox, -1, 8, 2, workbench);
        placeLootChest(level, writeBox, random, ebonyChest, getCottageChestPos(), Direction.NORTH);
    }

    private void placeNullEssence(WorldGenLevel level, BoundingBox writeBox, Block fluidBlock, int dx, int dy, int dz) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (!writeBox.isInside(pos)) {
            return;
        }
        level.setBlock(pos, fluidBlock.defaultBlockState(), Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof DilutedEssenceFluidBlockEntity essenceBe) {
            essenceBe.setEssenceType(EssenceType.NULL_U);
            essenceBe.addCharge(64);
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

    private static BoundingBox intersectBoxes(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX()), minY = Math.max(a.minY(), b.minY()), minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX()), maxY = Math.min(a.maxY(), b.maxY()), maxZ = Math.min(a.maxZ(), b.maxZ());
        return (minX > maxX || minY > maxY || minZ > maxZ) ? null : new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static BlockState axisLog(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
