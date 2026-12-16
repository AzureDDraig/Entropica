package ddraig.net.entropica.worldgen.structure.biome49;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome49.SanguineSapPressBlock;
import ddraig.net.entropica.block.entity.SanguineSapPressBlockEntity;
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
import net.minecraft.world.level.block.LanternBlock;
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
 * Biome #49 ({@code 4.49 Crimson Orchard}) Approved Structure A Piece:
 * {@code Crimson Cider & Sap-Press Lodge} ({@code 13x10x11}).
 * <ul>
 *   <li>Open-veranda {@code Blood-Root Iron-Oak} &amp; {@code Sanguine Clay Brick} orchardist's press-house
 *       anchored on a solid {@code Sanguine Stone} foundation surrounded by {@code Sinew-Blade Turf} and
 *       {@code Red Algae}-crowned {@code Sanguine Stone}.</li>
 *   <li>Features an indoor charged {@code Sanguine Sap-Press}, stacked {@code Blood-Root Iron-Oak Barrels},
 *       potted {@code Sanguine Lily}, an outdoor harmless red-water sap tub, strictly indoor ceiling
 *       {@code Crimson Tide Lantern} ({@code 0} outdoor hanging lanterns, {@code 0} {@code Essence Receptacles},
 *       {@code 0} {@code Materia-Echo} wood), and {@code 2} {@code Blood-Root Iron-Oak Chests}.</li>
 * </ul>
 */
public class CrimsonOrchardSapPressLodgePiece extends StructurePiece {

    public static final String PIECE_ID = "crimson_orchard_sap_press_lodge_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = CrimsonOrchardSapPressLodgePiece::new;

    public static final ResourceKey<LootTable> LOOT_KEY = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/crimson_orchard_sap_press_lodge")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public CrimsonOrchardSapPressLodgePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 6, baseY - 4, originZ - 5,
                originX + 6, baseY + 9, originZ + 5
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public CrimsonOrchardSapPressLodgePiece(StructurePieceSerializationContext ctx, CompoundTag tag) {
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

    private static void placeChest(WorldGenLevel level, BoundingBox chunkBox, RandomSource random, int x, int y, int z, Direction facing) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!chunkBox.isInside(pos)) {
            return;
        }
        Block chestBlock = modBlock("blood_root_iron_oak_chest", Blocks.CHEST);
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
        Block sanguineStone = modBlock("sanguine_stone", Blocks.STONE);
        Block sinewTurf = modBlock("sinew_blade_turf", Blocks.GRASS_BLOCK);
        Block sanguineBricks = modBlock("sanguine_clay_bricks", Blocks.BRICKS);
        Block brickStairs = modBlock("sanguine_clay_brick_stairs", Blocks.BRICK_STAIRS);
        Block brickSlab = modBlock("sanguine_clay_brick_slab", Blocks.BRICK_SLAB);
        Block oakLog = modBlock("blood_root_iron_oak_log", Blocks.DARK_OAK_LOG);
        Block oakPlanks = modBlock("blood_root_iron_oak_planks", Blocks.DARK_OAK_PLANKS);
        Block oakStairs = modBlock("blood_root_iron_oak_stairs", Blocks.DARK_OAK_STAIRS);
        Block oakSlab = modBlock("blood_root_iron_oak_slab", Blocks.DARK_OAK_SLAB);
        Block oakFence = modBlock("blood_root_iron_oak_fence", Blocks.DARK_OAK_FENCE);
        Block oakBarrel = modBlock("blood_root_iron_oak_barrel", Blocks.BARREL);
        Block sapPress = modBlock("sanguine_sap_press", Blocks.CAULDRON);
        Block tideLantern = modBlock("crimson_tide_lantern", Blocks.LANTERN);
        Block pottedLily = modBlock("potted_sanguine_lily", Blocks.POTTED_RED_TULIP);
        Block redAlgae = modBlock("red_algae", Blocks.MOSS_CARPET);

        // 1. Solid Sanguine Stone foundation & Sinew-Blade Turf / Sanguine Brick lodge floor (-6..+6, -5..+5)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                boolean lodgeFloor = (dx >= -4 && dx <= 4 && dz >= -3 && dz <= 3);
                for (int dy = -4; dy <= -1; dy++) {
                    put(level, chunkBox, originX + dx, baseY + dy, originZ + dz, sanguineStone.defaultBlockState());
                }
                if (lodgeFloor) {
                    boolean rim = (dx == -4 || dx == 4 || dz == -3 || dz == 3);
                    put(level, chunkBox, originX + dx, baseY, originZ + dz,
                            rim ? sanguineBricks.defaultBlockState() : oakPlanks.defaultBlockState());
                } else {
                    boolean stoneStep = ((dx + dz) & 3) == 0;
                    put(level, chunkBox, originX + dx, baseY, originZ + dz,
                            stoneStep ? sanguineStone.defaultBlockState() : sinewTurf.defaultBlockState());
                }
                for (int cy = 1; cy <= 8; cy++) {
                    put(level, chunkBox, originX + dx, baseY + cy, originZ + dz, Blocks.AIR.defaultBlockState());
                }
                if (!lodgeFloor && ((dx + dz) & 3) == 0 && (Math.abs(dx) == 6 || Math.abs(dz) == 5)) {
                    BlockState algaeSt = redAlgae.defaultBlockState();
                    if (algaeSt.hasProperty(BlockStateProperties.WATERLOGGED)) {
                        algaeSt = algaeSt.setValue(BlockStateProperties.WATERLOGGED, false);
                    }
                    put(level, chunkBox, originX + dx, baseY + 1, originZ + dz, algaeSt);
                }
            }
        }

        // 2. Corner Blood-Root Iron-Oak pillars, Sanguine Brick + Plank back/right walls, and open veranda archway!
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean isCorner = (dx == -4 || dx == 4) && (dz == -3 || dz == 3);
                boolean isBackOrEastWall = (dz == 3) || (dx == 4);
                boolean isWestHalfWall = (dx == -4 && dz >= 0);
                boolean isFrontRail = (dz == -3 && (dx == -3 || dx == 3));

                if (isCorner) {
                    for (int dy = 1; dy <= 4; dy++) {
                        put(level, chunkBox, originX + dx, baseY + dy, originZ + dz, pillar(oakLog, Direction.Axis.Y));
                    }
                } else if (isBackOrEastWall) {
                    put(level, chunkBox, originX + dx, baseY + 1, originZ + dz, sanguineBricks.defaultBlockState());
                    boolean window = (dz == 3 && dx == 0) || (dx == 4 && dz == 0);
                    BlockState midWall = window ? oakFence.defaultBlockState() : oakPlanks.defaultBlockState();
                    put(level, chunkBox, originX + dx, baseY + 2, originZ + dz, midWall);
                    put(level, chunkBox, originX + dx, baseY + 3, originZ + dz, oakPlanks.defaultBlockState());
                    put(level, chunkBox, originX + dx, baseY + 4, originZ + dz,
                            pillar(oakLog, dz == 3 ? Direction.Axis.X : Direction.Axis.Z));
                } else if (isWestHalfWall) {
                    put(level, chunkBox, originX + dx, baseY + 1, originZ + dz, sanguineBricks.defaultBlockState());
                    put(level, chunkBox, originX + dx, baseY + 2, originZ + dz, oakFence.defaultBlockState());
                    put(level, chunkBox, originX + dx, baseY + 4, originZ + dz, pillar(oakLog, Direction.Axis.Z));
                } else if (isFrontRail) {
                    put(level, chunkBox, originX + dx, baseY + 1, originZ + dz, sanguineBricks.defaultBlockState());
                    put(level, chunkBox, originX + dx, baseY + 4, originZ + dz, pillar(oakLog, Direction.Axis.X));
                } else if (dz == -3 || dx == -4) {
                    put(level, chunkBox, originX + dx, baseY + 4, originZ + dz,
                            pillar(oakLog, dz == -3 ? Direction.Axis.X : Direction.Axis.Z));
                }
            }
        }

        // 3. Steep Pitched Blood-Root Iron-Oak & Sanguine Clay Brick Gable Roof (0 outdoor hanging lanterns!)
        for (int dz = -4; dz <= 4; dz++) {
            boolean gableTrim = (dz == -4 || dz == 4);
            Block stairB = gableTrim ? brickStairs : oakStairs;
            Block slabB = gableTrim ? brickSlab : oakSlab;

            put(level, chunkBox, originX - 5, baseY + 4, originZ + dz, stair(stairB, Direction.EAST, Half.BOTTOM));
            put(level, chunkBox, originX + 5, baseY + 4, originZ + dz, stair(stairB, Direction.WEST, Half.BOTTOM));

            put(level, chunkBox, originX - 4, baseY + 5, originZ + dz, stair(stairB, Direction.EAST, Half.BOTTOM));
            put(level, chunkBox, originX + 4, baseY + 5, originZ + dz, stair(stairB, Direction.WEST, Half.BOTTOM));

            put(level, chunkBox, originX - 3, baseY + 6, originZ + dz, stair(stairB, Direction.EAST, Half.BOTTOM));
            put(level, chunkBox, originX + 3, baseY + 6, originZ + dz, stair(stairB, Direction.WEST, Half.BOTTOM));

            put(level, chunkBox, originX - 2, baseY + 6, originZ + dz, slab(slabB, SlabType.TOP));
            put(level, chunkBox, originX + 2, baseY + 6, originZ + dz, slab(slabB, SlabType.TOP));
            put(level, chunkBox, originX - 1, baseY + 7, originZ + dz, slab(slabB, SlabType.BOTTOM));
            put(level, chunkBox, originX + 1, baseY + 7, originZ + dz, slab(slabB, SlabType.BOTTOM));
            put(level, chunkBox, originX, baseY + 7, originZ + dz, pillar(oakLog, Direction.Axis.Z));
        }
        // Solid indoor ceiling ridge beam at (x = 0, y = baseY + 5, z = -2..2) to anchor the strictly indoor lantern
        for (int dz = -2; dz <= 2; dz++) {
            put(level, chunkBox, originX, baseY + 5, originZ + dz, pillar(oakLog, Direction.Axis.Z));
        }

        // 4. Indoor Charged Sanguine Sap-Press, Cider Barrels, Potted Sanguine Lily, Strictly Indoor Ceiling Lantern & 2 Chests!
        BlockPos pressPos = new BlockPos(originX, baseY + 1, originZ);
        if (chunkBox.isInside(pressPos)) {
            BlockState pressSt = sapPress.defaultBlockState();
            if (pressSt.hasProperty(SanguineSapPressBlock.CHARGE_LEVEL)) {
                pressSt = pressSt.setValue(SanguineSapPressBlock.CHARGE_LEVEL, 3);
            }
            level.setBlock(pressPos, pressSt, Block.UPDATE_CLIENTS);
            if (level.getBlockEntity(pressPos) instanceof SanguineSapPressBlockEntity pressBe) {
                pressBe.setStoredMateria(120);
            }
        }

        BlockState barrelUp = oakBarrel.defaultBlockState();
        if (barrelUp.hasProperty(BarrelBlock.FACING)) {
            barrelUp = barrelUp.setValue(BarrelBlock.FACING, Direction.WEST);
        }
        put(level, chunkBox, originX + 3, baseY + 1, originZ + 1, barrelUp);
        put(level, chunkBox, originX + 3, baseY + 2, originZ + 1, barrelUp);
        put(level, chunkBox, originX + 3, baseY + 1, originZ - 1, sanguineBricks.defaultBlockState());
        put(level, chunkBox, originX + 3, baseY + 2, originZ - 1, pottedLily.defaultBlockState());

        // Strictly INDOOR ceiling Crimson Tide Lantern directly under the interior ridge beam (x=0, y=baseY+4, z=1)
        BlockState indoorLantern = tideLantern.defaultBlockState();
        if (indoorLantern.hasProperty(LanternBlock.HANGING)) {
            indoorLantern = indoorLantern.setValue(LanternBlock.HANGING, true);
        }
        if (indoorLantern.hasProperty(BlockStateProperties.WATERLOGGED)) {
            indoorLantern = indoorLantern.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        put(level, chunkBox, originX, baseY + 4, originZ + 1, indoorLantern);

        // 2 Blood-Root Iron-Oak Chests indoors against the north wall
        placeChest(level, chunkBox, random, originX + 1, baseY + 1, originZ + 2, Direction.SOUTH);
        placeChest(level, chunkBox, random, originX - 2, baseY + 1, originZ + 2, Direction.SOUTH);

        // 5. Outdoor Harmless Red-Water Sap-Soaking Tub on the west patio (x = -5, z = -2..-1) framed by Sanguine Clay Bricks
        for (int tx = -6; tx <= -4; tx++) {
            for (int tz = -3; tz <= 0; tz++) {
                boolean waterCell = (tx == -5 && (tz == -2 || tz == -1));
                if (waterCell) {
                    put(level, chunkBox, originX + tx, baseY, originZ + tz, Blocks.WATER.defaultBlockState());
                } else if (tx <= -5 || tz == -3 || tz == 0) {
                    put(level, chunkBox, originX + tx, baseY, originZ + tz, sanguineBricks.defaultBlockState());
                }
            }
        }
    }
}
