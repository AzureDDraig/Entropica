package ddraig.net.entropica.worldgen.structure.biome47;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome47.AmberSapCondenserBlock;
import ddraig.net.entropica.block.entity.AmberSapCondenserBlockEntity;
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
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Biome #47 ({@code 4.47 Amber Glade}) Structure B Piece:
 * {@code Glade Resin-Tapper's & Apiary Pavilion} ({@code 15x13x12}).
 * <ul>
 *   <li>Built from {@code Overgrown Stone}, {@code Vitae Spring Stone}, {@code Amber-Wood} logs/planks/stairs/slabs,
 *       {@code Aureate Pear} trim, and a vaulted {@code Oasis Glass} skylight roof beside an ancient tapped
 *       {@code Amber-Wood} oak trunk with sap {@code Barrels} and eave-sheltered {@code Beehives}.</li>
 *   <li>Furnished indoors with a stone resin-boiling hearth &amp; chimney, bottling counter, potted
 *       {@code Amber-Tear Orchid}, an indoor {@code Amber Sap-Condenser}, indoor warm lantern light ONLY
 *       ({@code 0} outdoor hanging lanterns!), {@code 0} {@code Essence Receptacles}, {@code 0} {@code Materia-Echo}
 *       wood, and {@code 2} loot chests.</li>
 * </ul>
 */
public class AmberGladeResinTapperPavilionPiece extends StructurePiece {

    public static final String PIECE_ID = "amber_glade_resin_tapper_pavilion_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = AmberGladeResinTapperPavilionPiece::new;

    public static final ResourceKey<LootTable> LOOT_KEY = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/amber_glade_resin_tapper_pavilion")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public AmberGladeResinTapperPavilionPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 8, baseY - 5, originZ - 6,
                originX + 7, baseY + 11, originZ + 6
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public AmberGladeResinTapperPavilionPiece(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OX", this.boundingBox.minX() + 8);
        this.baseY = tag.getIntOr("BY", this.boundingBox.minY() + 5);
        this.originZ = tag.getIntOr("OZ", this.boundingBox.minZ() + 6);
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

    private static void placeChest(WorldGenLevel level, BoundingBox chunkBox, RandomSource random, int x, int y, int z, Direction facing) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!chunkBox.isInside(pos)) {
            return;
        }
        Block chestBlock = modBlock("amber_chest", Blocks.CHEST);
        BlockState st = chestBlock.defaultBlockState();
        if (st.hasProperty(ChestBlock.FACING)) {
            st = st.setValue(ChestBlock.FACING, facing);
        }
        level.setBlock(pos, st, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof RandomizableContainer container) {
            container.setLootTable(LOOT_KEY, random.nextLong());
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
        Block amberBarrel = modBlock("amber_barrel", Blocks.BARREL);
        Block pearPlanks = modBlock("aureate_pear_planks", Blocks.BIRCH_PLANKS);
        Block oasisGlass = modBlock("oasis_glass", Blocks.GLASS);
        Block amberLeaves = modBlock("amber_leaves", Blocks.OAK_LEAVES);
        Block amberResin = modBlock("amber_resin_block", Blocks.HONEYCOMB_BLOCK);
        Block pottedOrchid = modBlock("potted_amber_tear_orchid", Blocks.POTTED_ORANGE_TULIP);
        Block sapCondenser = modBlock("amber_sap_condenser", Blocks.BEEHIVE);

        // 1. Solid deep foundation under cabin (-4..+4, -4..+4) & tapped oak yard (-7..-5)
        for (int dx = -7; dx <= 6; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                boolean cabin = (dx >= -3 && dx <= 5 && dz >= -4 && dz <= 4);
                for (int dy = -4; dy <= -1; dy++) {
                    put(level, chunkBox, originX + dx, baseY + dy, originZ + dz,
                            dy == -1 ? overgrownStone.defaultBlockState() : Blocks.STONE.defaultBlockState());
                }
                if (cabin) {
                    boolean border = (dx == -3 || dx == 5 || dz == -4 || dz == 4);
                    put(level, chunkBox, originX + dx, baseY, originZ + dz,
                            border ? overgrownStone.defaultBlockState() : pearPlanks.defaultBlockState());
                } else {
                    put(level, chunkBox, originX + dx, baseY, originZ + dz,
                            (dx + dz) % 3 == 0 ? vitaeMoss.defaultBlockState() : overgrownStone.defaultBlockState());
                }
                for (int cy = 1; cy <= 9; cy++) {
                    put(level, chunkBox, originX + dx, baseY + cy, originZ + dz, Blocks.AIR.defaultBlockState());
                }
            }
        }

        // 2. Cabin Walls (dx = -3..5, dz = -4..4, y = baseY+1..baseY+4)
        for (int dx = -3; dx <= 5; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                boolean xEdge = (dx == -3 || dx == 5);
                boolean zEdge = (dz == -4 || dz == 4);
                if (!xEdge && !zEdge) {
                    continue;
                }
                if (xEdge && zEdge) {
                    for (int dy = 1; dy <= 4; dy++) {
                        put(level, chunkBox, originX + dx, baseY + dy, originZ + dz, pillar(amberLog, Direction.Axis.Y));
                    }
                    continue;
                }
                // South front doorway at dx = 1, dz = 4
                if (dz == 4 && dx == 1) {
                    BlockState lowerDoor = Blocks.SPRUCE_DOOR.defaultBlockState()
                            .setValue(DoorBlock.FACING, Direction.NORTH)
                            .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
                    BlockState upperDoor = lowerDoor.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
                    put(level, chunkBox, originX + dx, baseY + 1, originZ + dz, lowerDoor);
                    put(level, chunkBox, originX + dx, baseY + 2, originZ + dz, upperDoor);
                    put(level, chunkBox, originX + dx, baseY + 3, originZ + dz, amberPlanks.defaultBlockState());
                    put(level, chunkBox, originX + dx, baseY + 4, originZ + dz, pillar(amberLog, Direction.Axis.X));
                    continue;
                }
                put(level, chunkBox, originX + dx, baseY + 1, originZ + dz, overgrownStone.defaultBlockState());
                boolean window = (dz == -4 && (dx == -1 || dx == 3)) || (dx == -3 && dz == 0);
                put(level, chunkBox, originX + dx, baseY + 2, originZ + dz,
                        window ? oasisGlass.defaultBlockState() : amberPlanks.defaultBlockState());
                put(level, chunkBox, originX + dx, baseY + 3, originZ + dz,
                        window ? oasisGlass.defaultBlockState() : amberPlanks.defaultBlockState());
                put(level, chunkBox, originX + dx, baseY + 4, originZ + dz,
                        pillar(amberLog, zEdge ? Direction.Axis.X : Direction.Axis.Z));
            }
        }

        // 3. Vaulted Gable Roof with Oasis Glass Skylight (NO outdoor lanterns!)
        for (int dx = -4; dx <= 6; dx++) {
            put(level, chunkBox, originX + dx, baseY + 4, originZ - 5, stair(amberStairs, Direction.SOUTH, Half.BOTTOM));
            put(level, chunkBox, originX + dx, baseY + 4, originZ + 5, stair(amberStairs, Direction.NORTH, Half.BOTTOM));
            put(level, chunkBox, originX + dx, baseY + 5, originZ - 4, stair(amberStairs, Direction.SOUTH, Half.BOTTOM));
            put(level, chunkBox, originX + dx, baseY + 5, originZ + 4, stair(amberStairs, Direction.NORTH, Half.BOTTOM));

            boolean skylightSpan = (dx >= -1 && dx <= 3);
            BlockState slopeN = skylightSpan ? oasisGlass.defaultBlockState() : stair(amberStairs, Direction.SOUTH, Half.BOTTOM);
            BlockState slopeS = skylightSpan ? oasisGlass.defaultBlockState() : stair(amberStairs, Direction.NORTH, Half.BOTTOM);
            put(level, chunkBox, originX + dx, baseY + 6, originZ - 3, slopeN);
            put(level, chunkBox, originX + dx, baseY + 6, originZ + 3, slopeS);
            put(level, chunkBox, originX + dx, baseY + 7, originZ - 2, slopeN);
            put(level, chunkBox, originX + dx, baseY + 7, originZ + 2, slopeS);
            put(level, chunkBox, originX + dx, baseY + 7, originZ - 1,
                    skylightSpan ? oasisGlass.defaultBlockState() : slab(amberSlab, SlabType.TOP));
            put(level, chunkBox, originX + dx, baseY + 7, originZ + 1,
                    skylightSpan ? oasisGlass.defaultBlockState() : slab(amberSlab, SlabType.TOP));
            put(level, chunkBox, originX + dx, baseY + 8, originZ,
                    skylightSpan ? oasisGlass.defaultBlockState() : slab(amberSlab, SlabType.BOTTOM));

            if (dx == -3 || dx == 5) {
                for (int gz = -3; gz <= 3; gz++) {
                    put(level, chunkBox, originX + dx, baseY + 5, originZ + gz, pearPlanks.defaultBlockState());
                }
                for (int gz = -2; gz <= 2; gz++) {
                    put(level, chunkBox, originX + dx, baseY + 6, originZ + gz, pearPlanks.defaultBlockState());
                }
                put(level, chunkBox, originX + dx, baseY + 7, originZ, amberResin.defaultBlockState());
            }
        }

        // 4. Stone Resin-Boiling Hearth & Chimney on East Wall (dx = 4..5, dz = -1..1)
        for (int hy = 1; hy <= 9; hy++) {
            put(level, chunkBox, originX + 5, baseY + hy, originZ, springStone.defaultBlockState());
        }
        BlockState furnace = Blocks.FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.FACING, Direction.WEST);
        put(level, chunkBox, originX + 4, baseY + 1, originZ, furnace);
        put(level, chunkBox, originX + 4, baseY + 2, originZ, springStone.defaultBlockState());

        // 5. Eave-Sheltered Apiary Beehives along East Exterior Eave (dx = 6, dz = -2..2, NO outdoor lanterns!)
        for (int bz = -2; bz <= 2; bz++) {
            put(level, chunkBox, originX + 6, baseY + 3, originZ + bz, slab(amberSlab, SlabType.TOP));
        }
        for (int bz : new int[]{-2, 2}) {
            BlockState hive = Blocks.BEEHIVE.defaultBlockState().setValue(BeehiveBlock.FACING, Direction.EAST);
            put(level, chunkBox, originX + 6, baseY + 1, originZ + bz, hive);
        }

        // 6. Ancient Tapped Amber-Wood Oak & Sap Barrels on West Side (dx = -6, dz = 0)
        for (int ty = 1; ty <= 6; ty++) {
            put(level, chunkBox, originX - 6, baseY + ty, originZ, pillar(amberLog, Direction.Axis.Y));
        }
        put(level, chunkBox, originX - 5, baseY + 2, originZ, amberResin.defaultBlockState());
        BlockState barrelUp = amberBarrel.defaultBlockState();
        if (barrelUp.hasProperty(BarrelBlock.FACING)) {
            barrelUp = barrelUp.setValue(BarrelBlock.FACING, Direction.UP);
        }
        put(level, chunkBox, originX - 5, baseY + 1, originZ, barrelUp);
        put(level, chunkBox, originX - 6, baseY + 1, originZ + 1, barrelUp);
        BlockState leaf = amberLeaves.defaultBlockState();
        if (leaf.hasProperty(LeavesBlock.PERSISTENT)) leaf = leaf.setValue(LeavesBlock.PERSISTENT, true);
        for (int lx = -8; lx <= -4; lx++) {
            for (int lz = -2; lz <= 2; lz++) {
                for (int ly = 5; ly <= 7; ly++) {
                    if (Math.abs(lx + 6) == 2 && Math.abs(lz) == 2 && ly == 7) continue;
                    if (lx >= -3) continue; // keep off cabin wall
                    put(level, chunkBox, originX + lx, baseY + ly, originZ + lz, leaf);
                }
            }
        }

        // 7. Indoor Workshop Furnishings, Indoor Lanterns ONLY, Potted Amber-Tear Orchid, Sap-Condenser & 2 Chests
        put(level, chunkBox, originX - 2, baseY + 1, originZ - 3, Blocks.CRAFTING_TABLE.defaultBlockState());
        put(level, chunkBox, originX - 1, baseY + 1, originZ - 3, pearPlanks.defaultBlockState());
        put(level, chunkBox, originX - 1, baseY + 2, originZ - 3, Blocks.BREWING_STAND.defaultBlockState());
        put(level, chunkBox, originX, baseY + 1, originZ - 3, pearPlanks.defaultBlockState());
        put(level, chunkBox, originX, baseY + 2, originZ - 3, pottedOrchid.defaultBlockState());
        put(level, chunkBox, originX - 2, baseY + 1, originZ + 3, barrelUp);

        // Indoor Amber Sap-Condenser pre-charged to Stage 3 (120 Oasis Materia)
        BlockPos condenserPos = new BlockPos(originX + 1, baseY + 1, originZ - 1);
        if (chunkBox.isInside(condenserPos)) {
            BlockState cState = sapCondenser.defaultBlockState();
            if (cState.hasProperty(AmberSapCondenserBlock.CHARGE_LEVEL)) {
                cState = cState.setValue(AmberSapCondenserBlock.CHARGE_LEVEL, 3);
            }
            level.setBlock(condenserPos, cState, Block.UPDATE_CLIENTS);
            if (level.getBlockEntity(condenserPos) instanceof AmberSapCondenserBlockEntity be) {
                be.setStoredMateria(120);
            }
        }

        // Strictly INDOOR warm lantern hung from interior ridge beam (0 outdoor lanterns!)
        BlockState indoorLantern = Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true);
        put(level, chunkBox, originX + 1, baseY + 6, originZ, amberPlanks.defaultBlockState());
        put(level, chunkBox, originX + 1, baseY + 5, originZ, indoorLantern);

        // 2 Loot Chests inside the pavilion
        placeChest(level, chunkBox, random, originX + 3, baseY + 1, originZ - 3, Direction.SOUTH);
        placeChest(level, chunkBox, random, originX + 3, baseY + 1, originZ + 3, Direction.NORTH);
    }
}
