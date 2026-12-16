package ddraig.net.entropica.worldgen.structure.biome40;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.MateriaEchoFruitBlock;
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
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Pure-cube 1-story botanical glasshouse ({@code entropica:blighted_orchard_glasshouse}):
 * <ul>
 *   <li>Zero {@code materia_echo} wood and zero {@code necrotic_soil}.</li>
 *   <li>Zero stairs, slabs, fences, walls, or outdoor lanterns (100% pure cubes + indoor ridge lantern).</li>
 *   <li>True Base/Fusion Materia glass only ({@code overgrowth_glass} + {@code blight_glass}).</li>
 *   <li>Houses raised {@code blighted_bark_mulch} &amp; {@code rotten_peat} grafting beds with
 *       {@code blight_thorn} dwarf stock, {@code blight_blossom_bell}s, grafting composter,
 *       {@code 2} {@code blight_thorn_chest}s, and {@code 1} resident {@code Blighted Groundskeeper}.</li>
 * </ul>
 */
public class BlightedOrchardGlasshousePiece extends StructurePiece {

    public static final String PIECE_ID = "blighted_orchard_glasshouse_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = BlightedOrchardGlasshousePiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/blighted_orchard_glasshouse")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public BlightedOrchardGlasshousePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 6, baseY - 3, originZ - 7,
                originX + 6, baseY + 10, originZ + 7
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public BlightedOrchardGlasshousePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 6);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 3);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 7);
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

    public BlockPos getNorthWestChestPos() {
        return new BlockPos(this.originX - 2, this.baseY + 1, this.originZ - 5);
    }

    public BlockPos getNorthEastChestPos() {
        return new BlockPos(this.originX + 2, this.baseY + 1, this.originZ - 5);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = BlightedOrchardCottagePiece.intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState tuffBricks = Blocks.TUFF_BRICKS.defaultBlockState();
        BlockState mossyBricks = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState stoneBricks = Blocks.STONE_BRICKS.defaultBlockState();

        Block thornLogBlock = BlightedOrchardCottagePiece.resolveBlock("blight_thorn_log", Blocks.DARK_OAK_LOG);
        Block strippedThornLogBlock = BlightedOrchardCottagePiece.resolveBlock("stripped_blight_thorn_log", Blocks.STRIPPED_DARK_OAK_LOG);
        Block thornLeavesBlock = BlightedOrchardCottagePiece.resolveBlock("blight_thorn_leaves", Blocks.OAK_LEAVES);
        Block thornBarrelBlock = BlightedOrchardCottagePiece.resolveBlock("blight_thorn_barrel", Blocks.BARREL);
        Block thornChestBlock = BlightedOrchardCottagePiece.resolveBlock("blight_thorn_chest", Blocks.CHEST);

        BlockState thornLogY = BlightedOrchardCottagePiece.axisLog(thornLogBlock, Direction.Axis.Y);
        BlockState strippedLogZ = BlightedOrchardCottagePiece.axisLog(strippedThornLogBlock, Direction.Axis.Z);
        BlockState thornLeaves = thornLeavesBlock.defaultBlockState();

        BlockState barkMulch = BlightedOrchardCottagePiece.resolveBlock("blighted_bark_mulch", Blocks.PODZOL).defaultBlockState();
        BlockState rottenPeat = BlightedOrchardCottagePiece.resolveBlock("rotten_peat", Blocks.MUD).defaultBlockState();
        BlockState blossomBell = BlightedOrchardCottagePiece.resolveBlock("blight_blossom_bell", Blocks.DANDELION).defaultBlockState();
        BlockState overgrowthGlass = BlightedOrchardCottagePiece.resolveBlock("overgrowth_glass", Blocks.LIME_STAINED_GLASS).defaultBlockState();
        BlockState blightGlass = BlightedOrchardCottagePiece.resolveBlock("blight_glass", Blocks.GREEN_STAINED_GLASS).defaultBlockState();
        BlockState composter = Blocks.COMPOSTER.defaultBlockState();
        Block echoFruitBlock = BlightedOrchardCottagePiece.resolveBlock("materia_echo_fruit", null);

        // Foundation & interior floor (dx = -5..+5, dz = -6..+6)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                BlightedOrchardCottagePiece.fillDownwardSupport(level, writeBox, this.originX, this.baseY, this.originZ, dx, -1, dz, dirt);
                for (int dy = 1; dy <= 9; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                if (dx >= -5 && dx <= 5 && dz >= -6 && dz <= 6) {
                    boolean border = (dx == -5 || dx == 5 || dz == -6 || dz == 6);
                    boolean bedWest = (dx >= -4 && dx <= -2 && dz >= -4 && dz <= 4);
                    boolean bedEast = (dx >= 2 && dx <= 4 && dz >= -4 && dz <= 4);
                    if (border) {
                        setIfInChunk(level, writeBox, dx, 0, dz, tuffBricks);
                    } else if (bedWest || bedEast) {
                        setIfInChunk(level, writeBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? barkMulch : rottenPeat);
                    } else {
                        setIfInChunk(level, writeBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? mossyBricks : stoneBricks);
                    }
                } else {
                    setIfInChunk(level, writeBox, dx, 0, dz, ((dx + dz) & 3) == 0 ? barkMulch : grass);
                }
            }
        }

        // Glasshouse Kneewall & Blight-Thorn Ribbed Glazing (dx = -5..+5, dz = -6..+6, dy = 1..4)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                boolean wallX = (dx == -5 || dx == 5);
                boolean wallZ = (dz == -6 || dz == 6);
                if (!wallX && !wallZ) {
                    continue;
                }
                boolean ribPost = (wallX && (dz == -6 || dz == -2 || dz == 2 || dz == 6))
                        || (wallZ && (dx == -5 || dx == -2 || dx == 2 || dx == 5));
                for (int dy = 1; dy <= 4; dy++) {
                    // South double-wide doorway at dx = -1..+1, dz = 6, dy = 1..3
                    if (dz == 6 && dx >= -1 && dx <= 1 && dy <= 3) {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                        continue;
                    }
                    if (ribPost) {
                        setIfInChunk(level, writeBox, dx, dy, dz, thornLogY);
                    } else if (dy == 1) {
                        setIfInChunk(level, writeBox, dx, dy, dz, tuffBricks);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dy + dz) & 1) == 0 ? overgrowthGlass : blightGlass);
                    }
                }
            }
        }

        // Stepped Pure-Cube Glasshouse Vault Roof (dy = 5..7)
        for (int tier = 0; tier <= 2; tier++) {
            int dy = 5 + tier;
            int minX = -4 + tier * 2;
            int maxX = 4 - tier * 2;
            for (int dx = minX; dx <= maxX; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    boolean ridge = (tier == 2 && dx == 0);
                    boolean archRib = (dz == -6 || dz == -2 || dz == 2 || dz == 6);
                    BlockState roofState = ridge ? strippedLogZ
                            : (archRib ? thornLogBlock.defaultBlockState()
                            : (((dx + dz + tier) & 1) == 0 ? overgrowthGlass : blightGlass));
                    setIfInChunk(level, writeBox, dx, dy, dz, roofState);
                }
            }
        }

        // Indoor ridge lantern under solid stripped_blight_thorn_log ridge beam (dx = 0, dy = 6, dz = 0)
        setIfInChunk(level, writeBox, 0, 6, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));

        // Central Grafting Composter + Dwarf Blight-Thorn Grafting Stock & Blight-Blossom Bells
        setIfInChunk(level, writeBox, 0, 1, -2, tuffBricks);
        setIfInChunk(level, writeBox, 0, 2, -2, composter);

        for (int bedX : new int[]{-3, 3}) {
            for (int bedZ : new int[]{-2, 2}) {
                setIfInChunk(level, writeBox, bedX, 1, bedZ, thornLogY);
                setIfInChunk(level, writeBox, bedX, 2, bedZ, thornLogY);
                setIfInChunk(level, writeBox, bedX, 3, bedZ, thornLeaves);
                setIfInChunk(level, writeBox, bedX, 2, bedZ - 1, thornLeaves);
                setIfInChunk(level, writeBox, bedX, 2, bedZ + 1, thornLeaves);
            }
            setIfInChunk(level, writeBox, bedX, 1, 0, blossomBell);
            setIfInChunk(level, writeBox, bedX, 1, 4, blossomBell);
        }

        if (echoFruitBlock != null) {
            BlockState ripeFruit = echoFruitBlock.defaultBlockState();
            if (ripeFruit.hasProperty(MateriaEchoFruitBlock.AGE)) {
                ripeFruit = ripeFruit.setValue(MateriaEchoFruitBlock.AGE, 2);
            }
            setIfInChunk(level, writeBox, -3, 1, -3, ripeFruit);
        }

        setIfInChunk(level, writeBox, -4, 1, -5, BlightedOrchardCottagePiece.configureBarrel(thornBarrelBlock, Direction.UP));
        setIfInChunk(level, writeBox, 4, 1, -5, BlightedOrchardCottagePiece.configureBarrel(thornBarrelBlock, Direction.UP));

        BlightedOrchardCottagePiece.placeLootChest(level, writeBox, random, thornChestBlock, getNorthWestChestPos(), Direction.SOUTH, CHEST_LOOT);
        BlightedOrchardCottagePiece.placeLootChest(level, writeBox, random, thornChestBlock, getNorthEastChestPos(), Direction.SOUTH, CHEST_LOOT);

        // Spawn 1 persistent Blighted Groundskeeper tending the glasshouse aisle
        BlightedOrchardCottagePiece.spawnGroundskeeper(level, chunkBox, new BlockPos(this.originX, this.baseY + 1, this.originZ + 2));
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
