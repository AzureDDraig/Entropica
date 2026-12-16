package ddraig.net.entropica.worldgen.structure.biome48;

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
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Approved Rare Landmark Structure D Piece:
 * {@code Wayside Wind-Baffle Shelter & Milepost Cairn} ({@code 11x10x9}).
 * <ul>
 *   <li>Compact 3-walled leeward {@code Overgrown Stone}, {@code Wind-Scoured Loess}, and {@code Silver-Pine}
 *       traveler's wind-shelter opening east (leeward away from the west sand-wind) with {@code 1} tucked
 *       bench chest and supply barrel.</li>
 *   <li>Paired with a tall dry-stone heath milepost cairn lashed in {@code Tough-Fiber Rope} with
 *       {@code Silver-Pine} cross-arms.</li>
 *   <li>Strictly {@code 0} outdoor hanging lanterns, {@code 0} {@code Essence Receptacles}, and {@code 0}
 *       {@code Materia-Echo} wood!</li>
 * </ul>
 */
public class DustSiltHeathWindShelterPiece extends StructurePiece {

    public static final String PIECE_ID = "dust_silt_heath_wind_shelter_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = DustSiltHeathWindShelterPiece::new;

    public static final ResourceKey<LootTable> LOOT_KEY = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/dust_silt_heath_wind_shelter")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public DustSiltHeathWindShelterPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 5, baseY - 3, originZ - 5,
                originX + 5, baseY + 7, originZ + 5
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public DustSiltHeathWindShelterPiece(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OX", 0);
        this.baseY = tag.getIntOr("BY", 64);
        this.originZ = tag.getIntOr("OZ", 0);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, PIECE_ID))
                .orElse(FALLBACK_PIECE_TYPE);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) {
        tag.putInt("OX", this.originX);
        tag.putInt("BY", this.baseY);
        tag.putInt("OZ", this.originZ);
    }

    private static Block modBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .filter(b -> b != Blocks.AIR)
                .orElse(fallback);
    }

    private static BlockState pillar(Block b, Direction.Axis axis) {
        BlockState st = b.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private static BlockState stair(Block b, Direction facing, Half half) {
        BlockState st = b.defaultBlockState();
        if (st.hasProperty(StairBlock.FACING)) st = st.setValue(StairBlock.FACING, facing);
        if (st.hasProperty(StairBlock.HALF)) st = st.setValue(StairBlock.HALF, half);
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        return st;
    }

    private static BlockState slab(Block b, SlabType type) {
        BlockState st = b.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) st = st.setValue(SlabBlock.TYPE, type);
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        return st;
    }

    private static void put(WorldGenLevel level, BoundingBox chunkBox, int x, int y, int z, BlockState state) {
        BlockPos pos = new BlockPos(x, y, z);
        if (chunkBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void postProcess(
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox chunkBox,
            ChunkPos chunkPos,
            BlockPos pivot
    ) {
        Block overgrownStone = modBlock("overgrown_stone", Blocks.MOSSY_COBBLESTONE);
        Block loess = modBlock("wind_scoured_loess", Blocks.COARSE_DIRT);
        Block greySand = modBlock("grey_sand", Blocks.SAND);
        Block coarseGravel = modBlock("coarse_gravel", Blocks.GRAVEL);
        Block pineLog = modBlock("silver_pine_log", Blocks.SPRUCE_LOG);
        Block pinePlanks = modBlock("silver_pine_planks", Blocks.SPRUCE_PLANKS);
        Block pineStairs = modBlock("silver_pine_stairs", Blocks.SPRUCE_STAIRS);
        Block pineSlab = modBlock("silver_pine_slab", Blocks.SPRUCE_SLAB);
        Block pineBarrel = modBlock("silver_pine_barrel", Blocks.BARREL);
        Block pineChest = modBlock("silver_pine_chest", Blocks.CHEST);
        Block rope = modBlock("tough_fiber_rope", Blocks.OAK_FENCE);

        // 1. Solid barren-heath foundation & wind-drifted Grey Sand / Loess apron
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > 5.4D) {
                    continue;
                }
                for (int dy = -3; dy <= -1; dy++) {
                    put(level, chunkBox, originX + dx, baseY + dy, originZ + dz,
                            dy == -1 ? loess.defaultBlockState() : Blocks.STONE.defaultBlockState());
                }
                boolean insideShelter = (dx >= -4 && dx <= 0 && dz >= -2 && dz <= 2);
                if (insideShelter) {
                    put(level, chunkBox, originX + dx, baseY, originZ + dz, overgrownStone.defaultBlockState());
                } else {
                    BlockState apron = ((dx + dz) % 4 == 0)
                            ? greySand.defaultBlockState()
                            : (((dx * 3 + dz) % 5 == 0) ? coarseGravel.defaultBlockState() : loess.defaultBlockState());
                    put(level, chunkBox, originX + dx, baseY, originZ + dz, apron);
                }
                for (int cy = 1; cy <= 6; cy++) {
                    put(level, chunkBox, originX + dx, baseY + cy, originZ + dz, Blocks.AIR.defaultBlockState());
                }
            }
        }

        // 2. 3-Walled Leeward Wind-Baffle Shelter (dx = -4..0, dz = -2..2, open on East dx = 0!)
        for (int dx = -4; dx <= 0; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean westBack = (dx == -4);
                boolean sideWall = (dz == -2 || dz == 2);
                if (!westBack && !sideWall) {
                    continue;
                }
                boolean cornerPost = (dx == -4 || dx == 0) && sideWall;
                int wallTop = (dx == 0 && !cornerPost) ? 0 : 2;
                for (int wy = 1; wy <= (cornerPost ? 3 : wallTop); wy++) {
                    BlockState wallState = cornerPost
                            ? pillar(pineLog, Direction.Axis.Y)
                            : (wy == 1 ? overgrownStone.defaultBlockState() : loess.defaultBlockState());
                    put(level, chunkBox, originX + dx, baseY + wy, originZ + dz, wallState);
                }
            }
        }
        // Windward stone drift bank piled against west wall (dx = -5, dz = -1..1)
        for (int dz = -1; dz <= 1; dz++) {
            put(level, chunkBox, originX - 5, baseY + 1, originZ + dz,
                    dz == 0 ? Blocks.COBBLESTONE.defaultBlockState() : greySand.defaultBlockState());
        }

        // Low-pitched wind-shedding Silver-Pine lean-to roof sloping down toward the west wind!
        for (int dz = -2; dz <= 2; dz++) {
            put(level, chunkBox, originX - 4, baseY + 3, originZ + dz, stair(pineStairs, Direction.EAST, Half.BOTTOM));
            put(level, chunkBox, originX - 3, baseY + 3, originZ + dz, pinePlanks.defaultBlockState());
            put(level, chunkBox, originX - 2, baseY + 3, originZ + dz, slab(pineSlab, SlabType.TOP));
            put(level, chunkBox, originX - 1, baseY + 4, originZ + dz, slab(pineSlab, SlabType.BOTTOM));
            put(level, chunkBox, originX, baseY + 4, originZ + dz, slab(pineSlab, SlabType.BOTTOM));
        }

        // Shelter interior bench, barrel & 1 tucked Wayside Chest (0 lanterns!)
        put(level, chunkBox, originX - 3, baseY + 1, originZ + 1, slab(pineSlab, SlabType.BOTTOM));
        BlockState barrelState = pineBarrel.defaultBlockState();
        if (barrelState.hasProperty(BarrelBlock.FACING)) {
            barrelState = barrelState.setValue(BarrelBlock.FACING, Direction.UP);
        }
        put(level, chunkBox, originX - 3, baseY + 1, originZ - 1, barrelState);

        BlockPos chestPos = new BlockPos(originX - 3, baseY + 1, originZ);
        if (chunkBox.isInside(chestPos)) {
            BlockState cst = pineChest.defaultBlockState();
            if (cst.hasProperty(ChestBlock.FACING)) {
                cst = cst.setValue(ChestBlock.FACING, Direction.EAST);
            }
            level.setBlock(chestPos, cst, Block.UPDATE_CLIENTS);
            if (level.getBlockEntity(chestPos) instanceof RandomizableContainer container) {
                container.setLootTable(LOOT_KEY, random.nextLong());
            }
        }

        // 3. Tall Rope-Lashed Dry-Stone Heath Milepost Cairn (dx = 3, dz = 0, ZERO outdoor lanterns!)
        for (int cx = -1; cx <= 1; cx++) {
            for (int cz = -1; cz <= 1; cz++) {
                if (Math.abs(cx) + Math.abs(cz) <= 1) {
                    put(level, chunkBox, originX + 3 + cx, baseY + 1, originZ + cz,
                            (cx == 0 && cz == 0) ? Blocks.STONE.defaultBlockState() : overgrownStone.defaultBlockState());
                }
            }
        }
        put(level, chunkBox, originX + 3, baseY + 2, originZ, Blocks.COBBLESTONE.defaultBlockState());
        put(level, chunkBox, originX + 3, baseY + 3, originZ, Blocks.STONE.defaultBlockState());
        put(level, chunkBox, originX + 3, baseY + 4, originZ, rope.defaultBlockState());
        put(level, chunkBox, originX + 3, baseY + 5, originZ, overgrownStone.defaultBlockState());
        put(level, chunkBox, originX + 3, baseY + 4, originZ - 1, slab(pineSlab, SlabType.TOP));
        put(level, chunkBox, originX + 3, baseY + 4, originZ + 1, slab(pineSlab, SlabType.TOP));
    }
}
