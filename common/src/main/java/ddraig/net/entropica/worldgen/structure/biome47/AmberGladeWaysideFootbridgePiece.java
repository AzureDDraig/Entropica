package ddraig.net.entropica.worldgen.structure.biome47;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.util.FenceConnectionHelper;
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
 * Biome #47 ({@code 4.47 Amber Glade}) Approved Structure D Piece (NO Dew-Well!):
 * {@code Wayside Amber-Spring Footbridge} ({@code 13x11x10}).
 * <ul>
 *   <li>Pure covered {@code Amber-Wood} &amp; {@code Overgrown Stone} timber arch-footbridge spanning
 *       a watertight clear-water {@code Vitae Spring Stone} rill dotted with {@code Mist-Veil Marshmallows},
 *       {@code Amber Nectar Blossoms}, and {@code Amber-Tear Orchids}.</li>
 *   <li>Topped by a gabled {@code Amber-Wood} shingle roof with a {@code 2x2} {@code Oasis Glass} roof-peak
 *       oculus and {@code 1} stone-abutment loot chest.</li>
 *   <li><b>Strictly ZERO Dew-Well / {@code oasis_dew_basin}</b>, {@code 0} outdoor hanging lanterns,
 *       {@code 0} {@code Essence Receptacles}, and {@code 0} {@code Materia-Echo} wood!</li>
 * </ul>
 */
public class AmberGladeWaysideFootbridgePiece extends StructurePiece {

    public static final String PIECE_ID = "amber_glade_wayside_footbridge_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = AmberGladeWaysideFootbridgePiece::new;

    public static final ResourceKey<LootTable> LOOT_KEY = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/amber_glade_wayside_footbridge")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public AmberGladeWaysideFootbridgePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 6, baseY - 4, originZ - 5,
                originX + 6, baseY + 9, originZ + 5
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public AmberGladeWaysideFootbridgePiece(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OX", this.boundingBox.minX() + 6);
        this.baseY = tag.getIntOr("BY", this.boundingBox.minY() + 4);
        this.originZ = tag.getIntOr("OZ", this.boundingBox.minZ() + 5);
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
        Block springStone = modBlock("vitae_spring_stone", Blocks.CALCITE);
        Block vitaeMoss = modBlock("vitae_moss", Blocks.MOSS_BLOCK);
        Block amberLog = modBlock("amber_log", Blocks.OAK_LOG);
        Block amberPlanks = modBlock("amber_planks", Blocks.OAK_PLANKS);
        Block amberStairs = modBlock("amber_stairs", Blocks.OAK_STAIRS);
        Block amberSlab = modBlock("amber_slab", Blocks.OAK_SLAB);
        Block amberFence = modBlock("amber_fence", Blocks.OAK_FENCE);
        Block oasisGlass = modBlock("oasis_glass", Blocks.GLASS);
        Block marshmallow = modBlock("mist_veil_marshmallow", Blocks.LILY_PAD);
        Block nectarBlossom = modBlock("amber_nectar_blossom", Blocks.ORANGE_TULIP);
        Block tearOrchid = modBlock("amber_tear_orchid", Blocks.ORANGE_TULIP);
        Block chestBlock = modBlock("amber_chest", Blocks.CHEST);

        // 1. Solid foundation + Watertight clear-water Vitae Spring Stone rill running North-South (dx = -2..2)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = -3; dy <= -1; dy++) {
                    put(level, chunkBox, originX + dx, baseY + dy, originZ + dz,
                            Math.abs(dx) <= 3 ? springStone.defaultBlockState() : Blocks.STONE.defaultBlockState());
                }
                for (int cy = 1; cy <= 8; cy++) {
                    put(level, chunkBox, originX + dx, baseY + cy, originZ + dz, Blocks.AIR.defaultBlockState());
                }

                boolean outerSeal = (Math.abs(dz) == 5);
                if (Math.abs(dx) <= 1 && !outerSeal) {
                    // Clear regular Water channel (Glowstone sealed under Oasis Glass beneath bridge center!)
                    if (dx == 0 && Math.abs(dz) <= 1) {
                        put(level, chunkBox, originX + dx, baseY - 2, originZ + dz, Blocks.GLOWSTONE.defaultBlockState());
                        put(level, chunkBox, originX + dx, baseY - 1, originZ + dz, oasisGlass.defaultBlockState());
                    } else {
                        put(level, chunkBox, originX + dx, baseY - 1, originZ + dz, springStone.defaultBlockState());
                    }
                    put(level, chunkBox, originX + dx, baseY, originZ + dz, Blocks.WATER.defaultBlockState());
                    if (Math.abs(dz) >= 3 && (dx + dz) % 2 == 0) {
                        put(level, chunkBox, originX + dx, baseY + 1, originZ + dz, marshmallow.defaultBlockState());
                    }
                } else if (Math.abs(dx) == 2 || (Math.abs(dx) <= 1 && outerSeal)) {
                    put(level, chunkBox, originX + dx, baseY, originZ + dz, springStone.defaultBlockState());
                    if (Math.abs(dz) >= 3) {
                        put(level, chunkBox, originX + dx, baseY + 1, originZ + dz,
                                (dz % 2 == 0) ? nectarBlossom.defaultBlockState() : tearOrchid.defaultBlockState());
                    }
                } else {
                    put(level, chunkBox, originX + dx, baseY, originZ + dz,
                            (dx + dz) % 3 == 0 ? vitaeMoss.defaultBlockState() : overgrownStone.defaultBlockState());
                }
            }
        }

        // 2. Stepped Overgrown Stone Bridge Abutments & Clear Walk-Through Timber Arch Deck (NO Dew-Well!)
        for (int dz = -2; dz <= 2; dz++) {
            // West & East stepped stone approaches (dx = +/-5, +/-4, +/-3)
            put(level, chunkBox, originX - 5, baseY + 1, originZ + dz, slab(Blocks.MOSSY_STONE_BRICK_SLAB, SlabType.BOTTOM));
            put(level, chunkBox, originX + 5, baseY + 1, originZ + dz, slab(Blocks.MOSSY_STONE_BRICK_SLAB, SlabType.BOTTOM));
            put(level, chunkBox, originX - 4, baseY + 1, originZ + dz, overgrownStone.defaultBlockState());
            put(level, chunkBox, originX + 4, baseY + 1, originZ + dz, overgrownStone.defaultBlockState());
            put(level, chunkBox, originX - 3, baseY + 1, originZ + dz, overgrownStone.defaultBlockState());
            put(level, chunkBox, originX + 3, baseY + 1, originZ + dz, overgrownStone.defaultBlockState());
            put(level, chunkBox, originX - 3, baseY + 2, originZ + dz, slab(amberSlab, SlabType.BOTTOM));
            put(level, chunkBox, originX + 3, baseY + 2, originZ + dz, slab(amberSlab, SlabType.BOTTOM));

            // Clear unobstructed timber walkway across dx = -2..2 (strictly open walkway, NO dew-well!)
            for (int dx = -2; dx <= 2; dx++) {
                put(level, chunkBox, originX + dx, baseY + 2, originZ + dz,
                        Math.abs(dz) == 2 ? amberPlanks.defaultBlockState() : slab(amberSlab, SlabType.TOP));
            }
        }

        // 3. Bridge Railings (dz = +/-2, dx = -2..2) & 4 Corner Timber Roof Posts (dx = +/-2, dz = +/-2)
        for (int dx = -2; dx <= 2; dx++) {
            for (int rz : new int[]{-2, 2}) {
                if (Math.abs(dx) == 2) {
                    for (int py = 3; py <= 5; py++) {
                        put(level, chunkBox, originX + dx, baseY + py, originZ + rz, pillar(amberLog, Direction.Axis.Y));
                    }
                } else {
                    BlockPos fPos = new BlockPos(originX + dx, baseY + 3, originZ + rz);
                    put(level, chunkBox, fPos.getX(), fPos.getY(), fPos.getZ(), amberFence.defaultBlockState());
                }
            }
        }
        // Connect fence railings cleanly
        FenceConnectionHelper.connectFencesInBox(level, new BoundingBox(
                originX - 2, baseY + 3, originZ - 2,
                originX + 2, baseY + 3, originZ + 2
        ));

        // 4. Covered Gable Shingle Roof with Oasis Glass Skylight Oculus (NO outdoor lanterns!)
        for (int dx = -3; dx <= 3; dx++) {
            put(level, chunkBox, originX + dx, baseY + 5, originZ - 3, stair(amberStairs, Direction.SOUTH, Half.BOTTOM));
            put(level, chunkBox, originX + dx, baseY + 5, originZ + 3, stair(amberStairs, Direction.NORTH, Half.BOTTOM));
            put(level, chunkBox, originX + dx, baseY + 6, originZ - 2, stair(amberStairs, Direction.SOUTH, Half.BOTTOM));
            put(level, chunkBox, originX + dx, baseY + 6, originZ + 2, stair(amberStairs, Direction.NORTH, Half.BOTTOM));
            boolean oculus = Math.abs(dx) <= 1;
            put(level, chunkBox, originX + dx, baseY + 7, originZ - 1,
                    oculus ? oasisGlass.defaultBlockState() : stair(amberStairs, Direction.SOUTH, Half.BOTTOM));
            put(level, chunkBox, originX + dx, baseY + 7, originZ + 1,
                    oculus ? oasisGlass.defaultBlockState() : stair(amberStairs, Direction.NORTH, Half.BOTTOM));
            put(level, chunkBox, originX + dx, baseY + 7, originZ,
                    oculus ? oasisGlass.defaultBlockState() : slab(amberSlab, SlabType.TOP));
        }

        // 5. 1 Tucked Wayside Abutment Chest (dx = 4, y = baseY + 2, dz = 2)
        BlockPos chestPos = new BlockPos(originX + 4, baseY + 2, originZ + 2);
        if (chunkBox.isInside(chestPos)) {
            BlockState cst = chestBlock.defaultBlockState();
            if (cst.hasProperty(ChestBlock.FACING)) {
                cst = cst.setValue(ChestBlock.FACING, Direction.SOUTH);
            }
            level.setBlock(chestPos, cst, Block.UPDATE_CLIENTS);
            if (level.getBlockEntity(chestPos) instanceof RandomizableContainer container) {
                container.setLootTable(LOOT_KEY, random.nextLong());
            }
        }
    }
}
