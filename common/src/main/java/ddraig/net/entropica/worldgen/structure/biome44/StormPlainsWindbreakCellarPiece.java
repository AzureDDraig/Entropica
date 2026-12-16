package ddraig.net.entropica.worldgen.structure.biome44;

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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Biome #44 ({@code 4.44 Storm-Swept Plains}) Approved Structure C:
 * {@code Leeward Drover's Storm-Cellar & Windbreak} ({@code entropica:storm_plains_windbreak_cellar}):
 * <ul>
 *   <li>Surface L-shaped {@code Andesite} &amp; {@code Overgrown Stone} windbreak wall ({@code 3} blocks high)
 *       with a living {@code Grass Block} / {@code Overgrown Stone} sod lean-to roof.</li>
 *   <li>{@code Zephyr-Ash Fence} horse hitching post &amp; {@code Water Cauldron} trough on the sheltered leeward yard.</li>
 *   <li>Sheltered {@code Zephyr-Ash Trapdoor} and ladder descending {@code 4} blocks underground into a dry, cozy
 *       {@code 7x7} {@code Polished Andesite} &amp; {@code Zephyr-Ash Planks} storm cellar furnished with
 *       {@code 2x Zephyr-Ash Barrel}, {@code Crafting Table}, indoor {@code Storm-Ridge Lantern}, and {@code Zephyr-Ash Chest}.</li>
 * </ul>
 */
public class StormPlainsWindbreakCellarPiece extends StructurePiece {

    public static final String PIECE_ID = "storm_plains_windbreak_cellar_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = StormPlainsWindbreakCellarPiece::new;

    public static final ResourceKey<LootTable> STORM_PLAINS_WINDBREAK_CELLAR_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/storm_plains_windbreak_cellar")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public StormPlainsWindbreakCellarPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 6, baseY - 6, originZ - 6,
                originX + 6, baseY + 6, originZ + 6
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public StormPlainsWindbreakCellarPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 6);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 6);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 6);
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
        BoundingBox writeBox = ZephyrGaleObeliskPiece.intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState polishedAndesite = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState craftingTable = Blocks.CRAFTING_TABLE.defaultBlockState();
        BlockState waterTrough = Blocks.WATER_CAULDRON.defaultBlockState()
                .setValue(LayeredCauldronBlock.LEVEL, 3);
        BlockState ladderSouth = Blocks.LADDER.defaultBlockState()
                .setValue(LadderBlock.FACING, Direction.SOUTH)
                .setValue(LadderBlock.WATERLOGGED, false);

        BlockState overgrownStone = ZephyrGaleObeliskPiece.resolveBlock("overgrown_stone", Blocks.STONE).defaultBlockState();
        Block overgrownSlabBlock = ZephyrGaleObeliskPiece.resolveBlock("overgrown_stone_slab", Blocks.ANDESITE_SLAB);
        BlockState bottomOvergrownSlab = overgrownSlabBlock.defaultBlockState().hasProperty(SlabBlock.TYPE)
                ? overgrownSlabBlock.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM)
                : overgrownSlabBlock.defaultBlockState();

        Block ashLogBlock = ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_log", Blocks.BIRCH_LOG);
        BlockState ashLogY = ZephyrGaleObeliskPiece.axisLog(ashLogBlock, Direction.Axis.Y);
        BlockState ashLogX = ZephyrGaleObeliskPiece.axisLog(ashLogBlock, Direction.Axis.X);
        BlockState ashPlanks = ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_planks", Blocks.BIRCH_PLANKS).defaultBlockState();
        Block ashStairBlock = ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_stairs", Blocks.BIRCH_STAIRS);
        BlockState ashBench = ZephyrGaleObeliskPiece.stair(ashStairBlock, Direction.EAST, Half.BOTTOM);
        BlockState ashFence = ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_fence", Blocks.BIRCH_FENCE).defaultBlockState();
        Block trapdoorBlock = ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_trapdoor", Blocks.BIRCH_TRAPDOOR);
        BlockState hatchTrapdoor = trapdoorBlock.defaultBlockState();
        if (hatchTrapdoor.hasProperty(TrapDoorBlock.FACING)) {
            hatchTrapdoor = hatchTrapdoor.setValue(TrapDoorBlock.FACING, Direction.SOUTH);
        }
        if (hatchTrapdoor.hasProperty(TrapDoorBlock.HALF)) {
            hatchTrapdoor = hatchTrapdoor.setValue(TrapDoorBlock.HALF, Half.BOTTOM);
        }
        if (hatchTrapdoor.hasProperty(TrapDoorBlock.OPEN)) {
            hatchTrapdoor = hatchTrapdoor.setValue(TrapDoorBlock.OPEN, false);
        }
        if (hatchTrapdoor.hasProperty(TrapDoorBlock.WATERLOGGED)) {
            hatchTrapdoor = hatchTrapdoor.setValue(TrapDoorBlock.WATERLOGGED, false);
        }

        BlockState ashBarrel = ZephyrGaleObeliskPiece.uprightBarrel(
                ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_barrel", Blocks.BARREL));
        Block ashChest = ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_chest", Blocks.CHEST);
        BlockState indoorLantern = ZephyrGaleObeliskPiece.hangingLantern(
                ZephyrGaleObeliskPiece.resolveBlock("storm_ridge_lantern", Blocks.LANTERN));
        BlockState zephyrGlassGrass = ZephyrGaleObeliskPiece.resolveBlock("zephyr_glass_grass", Blocks.FERN).defaultBlockState();

        // 1. Surface clearing (dy = 0..5) & sealed subterranean masonry envelope around the cellar
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 5 && Math.abs(dx) == 5 && Math.abs(dz) == 5) {
                    continue;
                }
                for (int dy = 1; dy <= 5; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                if (cheb <= 4) {
                    for (int dy = -6; dy <= -1; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, andesite);
                    }
                } else {
                    ZephyrGaleObeliskPiece.fillDownwardSupport(
                            level, writeBox, this.originX, this.baseY, this.originZ,
                            dx, -1, dz, overgrownStone);
                }

                boolean pavedYard = (dx >= -3 && dx <= 1 && dz >= -3 && dz <= 0);
                BlockState yardSurface = pavedYard
                        ? (((dx + dz) & 1) == 0 ? overgrownStone : polishedAndesite)
                        : (((dx * 5 + dz * 11) & 3) == 0 ? overgrownStone : grassBlock);
                setIfInChunk(level, writeBox, dx, 0, dz, yardSurface);
            }
        }

        // 2. Surface L-Shaped Andesite & Overgrown Stone Windbreak Wall (3 blocks high: dy = 1..3)
        //    North arm: dz = -4, dx = -4..3; West arm: dx = -4, dz = -4..3
        for (int dx = -4; dx <= 4; dx++) {
            int maxH = (dx == 4) ? 2 : 3;
            for (int dy = 1; dy <= maxH; dy++) {
                BlockState wallBlock = (dy == 1 || ((dx + dy) % 3 == 0))
                        ? overgrownStone
                        : ((dy == 3 && dx % 2 == 0) ? polishedAndesite : andesite);
                setIfInChunk(level, writeBox, dx, dy, -4, wallBlock);
            }
        }
        for (int dz = -3; dz <= 4; dz++) {
            int maxH = (dz == 4) ? 2 : 3;
            for (int dy = 1; dy <= maxH; dy++) {
                BlockState wallBlock = (dy == 1 || ((dz + dy) % 3 == 0))
                        ? overgrownStone
                        : ((dy == 3 && dz % 2 == 0) ? polishedAndesite : andesite);
                setIfInChunk(level, writeBox, -4, dy, dz, wallBlock);
            }
        }

        // 3. Living Grass Block / Overgrown Stone Sod Lean-To Roof (dx = -3..1, dz = -3..1)
        //    Timber support posts on the leeward corners
        int[][] posts = {{1, -3}, {-3, 1}, {1, 1}};
        for (int[] p : posts) {
            setIfInChunk(level, writeBox, p[0], 1, p[1], ashLogY);
            setIfInChunk(level, writeBox, p[0], 2, p[1], ashLogY);
        }
        for (int dx = -3; dx <= 1; dx++) {
            for (int dz = -3; dz <= 1; dz++) {
                boolean upperCrest = (dx == -3 || dz == -3);
                boolean outerEave = (dx == 1 || dz == 1) && !upperCrest;
                if (upperCrest) {
                    setIfInChunk(level, writeBox, dx, 3, dz, ashPlanks);
                    BlockState sod = ((dx + dz) & 1) == 0 ? grassBlock : overgrownStone;
                    setIfInChunk(level, writeBox, dx, 4, dz, sod);
                    if (sod == grassBlock && ((dx * 3 + dz) & 1) == 0) {
                        setIfInChunk(level, writeBox, dx, 5, dz, zephyrGlassGrass);
                    }
                } else if (outerEave) {
                    setIfInChunk(level, writeBox, dx, 3, dz, bottomOvergrownSlab);
                } else {
                    BlockState sod = (dx == 0 && dz == 0) ? overgrownStone : grassBlock;
                    setIfInChunk(level, writeBox, dx, 3, dz, sod);
                    if (sod == grassBlock) {
                        setIfInChunk(level, writeBox, dx, 4, dz, zephyrGlassGrass);
                    }
                }
            }
        }

        // 4. Zephyr-Ash Fence Horse Hitching Post & Water Trough on the Sheltered Leeward Yard
        setIfInChunk(level, writeBox, 3, 1, -2, ashFence);
        setIfInChunk(level, writeBox, 3, 2, -2, ashFence);
        setIfInChunk(level, writeBox, 3, 1, -1, ashFence);
        setIfInChunk(level, writeBox, 3, 1, 0, waterTrough);
        setIfInChunk(level, writeBox, 3, 1, 1, waterTrough);

        // 5. Dry, Cozy 7x7 Polished Andesite & Zephyr-Ash Planks Storm Cellar (dx = -3..3, dz = -3..3, dy = -5..-1)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean wall = (Math.abs(dx) == 3 || Math.abs(dz) == 3);
                boolean corner = (Math.abs(dx) == 3 && Math.abs(dz) == 3);

                // Cellar floor at dy = -5
                setIfInChunk(level, writeBox, dx, -5, dz, wall ? polishedAndesite : ashPlanks);

                // Cellar ceiling at dy = -1
                setIfInChunk(level, writeBox, dx, -1, dz,
                        wall ? polishedAndesite : ((dz == 0) ? ashLogX : ashPlanks));

                // Cellar walls & interior room (dy = -4..-2)
                for (int dy = -4; dy <= -2; dy++) {
                    if (corner || (dx == 0 && dz == -3)) {
                        // Solid Polished Andesite corner piers + North ladder backing column!
                        setIfInChunk(level, writeBox, dx, dy, dz, polishedAndesite);
                    } else if (wall) {
                        setIfInChunk(level, writeBox, dx, dy, dz, (dy == -4) ? polishedAndesite : ashPlanks);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // 6. Sheltered Zephyr-Ash Trapdoor & Ladder Descending 4 Blocks Underground (dx = 0, dz = -2, dy = 1..-4)
        setIfInChunk(level, writeBox, 0, 0, -3, polishedAndesite);
        setIfInChunk(level, writeBox, -1, 0, -2, polishedAndesite);
        setIfInChunk(level, writeBox, 1, 0, -2, polishedAndesite);
        setIfInChunk(level, writeBox, 0, 1, -2, hatchTrapdoor);
        for (int dy = 0; dy >= -4; dy--) {
            setIfInChunk(level, writeBox, 0, dy, -2, ladderSouth);
        }

        // 7. Storm Cellar Furnishings: 2x Zephyr-Ash Barrel, Crafting Table, Indoor Storm-Ridge Lantern & Zephyr-Ash Chest
        setIfInChunk(level, writeBox, -2, -4, 2, ashBarrel);
        setIfInChunk(level, writeBox, -1, -4, 2, ashBarrel);
        setIfInChunk(level, writeBox, 2, -4, 2, craftingTable);
        setIfInChunk(level, writeBox, -2, -4, -1, ashBench);
        setIfInChunk(level, writeBox, -2, -4, 0, ashBench);
        setIfInChunk(level, writeBox, 0, -2, 0, indoorLantern);

        ZephyrGaleObeliskPiece.placeChest(
                level, writeBox, random, ashChest,
                this.originX, this.baseY, this.originZ,
                2, -4, 0, Direction.WEST, STORM_PLAINS_WINDBREAK_CELLAR_LOOT);

        FenceConnectionHelper.connectFencesInBox(level, writeBox);
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
