package ddraig.net.entropica.worldgen.structure.biome42;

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
 * Pure-cube Twin Phase-Arch Waystation ({@code entropica:void_twin_phase_waystation}):
 * <ul>
 *   <li>Strictly zero checkerboards, zero {@code materia_echo} wood, zero stairs/slabs/fences/walls.</li>
 *   <li>Two sculpted {@code Void Stone} &amp; {@code Void Stone Pillar} arches crowned with
 *       {@code Void Crystal} keystones and linked by paired {@code Horizon Phase-Waystones}.</li>
 *   <li>Includes an open-sided {@code Eclipse Ebony} &amp; {@code Moss} shepherd waystation shelter
 *       with an {@code Essence Receptacle} and {@code Eclipse Ebony Chest}.</li>
 * </ul>
 */
public class VoidTwinPhaseWaystationPiece extends StructurePiece {

    public static final String PIECE_ID = "void_twin_phase_waystation_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = VoidTwinPhaseWaystationPiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/void_twin_phase_waystation")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public VoidTwinPhaseWaystationPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 10, baseY - 4, originZ - 10,
                originX + 10, baseY + 10, originZ + 10
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public VoidTwinPhaseWaystationPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 10);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 4);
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

    public BlockPos getWaystationChestPos() {
        return new BlockPos(this.originX + 5, this.baseY + 1, this.originZ + 1);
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
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState cloverTurf = resolveBlock("null_clover_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState voidStone = resolveBlock("void_stone", Blocks.DEEPSLATE).defaultBlockState();
        BlockState voidPillarY = axisLog(resolveBlock("void_stone_pillar", Blocks.DEEPSLATE), Direction.Axis.Y);
        BlockState voidCrystal = resolveBlock("void_crystal_block", Blocks.AMETHYST_BLOCK).defaultBlockState();
        BlockState ebonyLogY = axisLog(resolveBlock("eclipse_ebony_log", Blocks.DARK_OAK_LOG), Direction.Axis.Y);
        BlockState ebonyPlanks = resolveBlock("eclipse_ebony_planks", Blocks.DARK_OAK_PLANKS).defaultBlockState();
        BlockState overgrowthGlass = resolveBlock("overgrowth_glass", Blocks.TINTED_GLASS).defaultBlockState();
        BlockState chiseledVoid = resolveBlock("chiseled_void_stone", Blocks.LODESTONE).defaultBlockState();
        BlockState waystone = resolveBlock("horizon_phase_waystone", Blocks.LODESTONE).defaultBlockState();
        BlockState bellflower = resolveBlock("phase_snap_bellflower", Blocks.CORNFLOWER).defaultBlockState();
        Block ebonyChest = resolveBlock("eclipse_ebony_chest", Blocks.CHEST);

        // 1. Rounded Prairie Plinth & Continuous Tuff Waystation Trail (dx = -2, dz = -7..+7 — ZERO checkerboards!)
        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 88) {
                    continue;
                }
                fillDownwardSupport(level, writeBox, dx, -1, dz, dirt);
                for (int dy = 1; dy <= 8; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                if (dx >= -3 && dx <= -1 && dz >= -7 && dz <= 7) {
                    setIfInChunk(level, writeBox, dx, 0, dz, dx == -2 ? tuff : mossyCobble);
                } else {
                    int h = (dx * 5113 + dz * 8291) & 15;
                    setIfInChunk(level, writeBox, dx, 0, dz, h < 2 ? moss : cloverTurf);
                }
            }
        }

        // 2. Twin Phase-Arches at dz = -5 and dz = +5 (spanning dx = -4..0) with Paired Horizon Phase-Waystones!
        for (int archZ : new int[]{-5, 5}) {
            for (int dy = 1; dy <= 4; dy++) {
                setIfInChunk(level, writeBox, -4, dy, archZ, voidPillarY);
                setIfInChunk(level, writeBox, 0, dy, archZ, voidPillarY);
            }
            for (int ax = -4; ax <= 0; ax++) {
                setIfInChunk(level, writeBox, ax, 5, archZ, ax == -2 ? voidCrystal : voidStone);
            }
            setIfInChunk(level, writeBox, -3, 6, archZ, moss);
            setIfInChunk(level, writeBox, -1, 6, archZ, moss);
            setIfInChunk(level, writeBox, -2, 6, archZ, voidCrystal);
            setIfInChunk(level, writeBox, -2, 1, archZ, waystone);
        }

        // 3. Shepherd Waystation Shelter on East Shoulder (dx = +2..+6, dz = -2..+2, dy = 0..5)
        for (int dx = 2; dx <= 6; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                setIfInChunk(level, writeBox, dx, 0, dz, ebonyPlanks);
                setIfInChunk(level, writeBox, dx, 4, dz, moss);
                boolean corner = (dx == 2 || dx == 6) && (dz == -2 || dz == 2);
                boolean backOrSide = dx == 6 || dz == -2 || dz == 2;
                for (int dy = 1; dy <= 3; dy++) {
                    if (corner) {
                        setIfInChunk(level, writeBox, dx, dy, dz, ebonyLogY);
                    } else if (backOrSide && dx >= 4) {
                        boolean window = (dx == 6 && dz == 0 && dy == 2);
                        setIfInChunk(level, writeBox, dx, dy, dz, window ? overgrowthGlass : voidStone);
                    }
                }
            }
        }
        for (int dx = 3; dx <= 5; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setIfInChunk(level, writeBox, dx, 5, dz, cloverTurf);
            }
        }
        setIfInChunk(level, writeBox, 5, 1, -1, chiseledVoid);
        placeLootChest(level, writeBox, random, ebonyChest, getWaystationChestPos(), Direction.WEST);
        setIfInChunk(level, writeBox, -6, 1, -2, bellflower);
        setIfInChunk(level, writeBox, -6, 1, 3, bellflower);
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
